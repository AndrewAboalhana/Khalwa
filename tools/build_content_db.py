#!/usr/bin/env python3
"""Build content.db (Van Dyck Arabic Bible, public domain) from eBible USFM.

Usage:
  python tools/build_content_db.py                 # downloads arb-vd_usfm.zip from ebible.org
  python tools/build_content_db.py --zip path.zip  # use a zip you already downloaded
  python tools/build_content_db.py --dir usfm_dir  # or a folder of .usfm files

Output: composeApp/src/commonMain/composeResources/files/content.db
Schema matches commonMain/sqldelight/content/Content.sq (book, verse).
Psalm titles (\\d) and section headings are skipped; diacritics are kept as-is.
"""
import argparse, io, os, re, sqlite3, sys, urllib.request, zipfile

URL = "https://ebible.org/Scriptures/arb-vd_usfm.zip"
OUT = os.path.join(os.path.dirname(__file__), "..", "composeApp", "src", "commonMain",
                   "composeResources", "files", "content.db")

CANON = ("GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA PRO ECC SNG "
         "ISA JER LAM EZK DAN HOS JOL AMO OBA JON MIC NAM HAB ZEP HAG ZEC MAL "
         "MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH 1TI 2TI TIT PHM HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV").split()
NAMES = ("التكوين|الخروج|اللاويين|العدد|التثنية|يشوع|القضاة|راعوث|صموئيل الأول|صموئيل الثاني|الملوك الأول|الملوك الثاني|"
         "أخبار الأيام الأول|أخبار الأيام الثاني|عزرا|نحميا|أستير|أيوب|المزامير|الأمثال|الجامعة|نشيد الأنشاد|"
         "إشعياء|إرميا|مراثي إرميا|حزقيال|دانيال|هوشع|يوئيل|عاموس|عوبديا|يونان|ميخا|ناحوم|حبقوق|صفنيا|حجي|زكريا|ملاخي|"
         "متى|مرقس|لوقا|يوحنا|أعمال الرسل|رومية|كورنثوس الأولى|كورنثوس الثانية|غلاطية|أفسس|فيلبي|كولوسي|"
         "تسالونيكي الأولى|تسالونيكي الثانية|تيموثاوس الأولى|تيموثاوس الثانية|تيطس|فليمون|العبرانيين|رسالة يعقوب|"
         "بطرس الأولى|بطرس الثانية|يوحنا الأولى|يوحنا الثانية|يوحنا الثالثة|يهوذا|رؤيا يوحنا اللاهوتي").split("|")
assert len(CANON) == 66 and len(NAMES) == 66

SKIP = re.compile(r"^\\(h|toc\d|mt\d?|s\d?|ms\d?|mr|r|sr|cl|cp|d|rem|ide|sts|imt\d?|is\d?|ip|ili\d?|io\d?|ie|periph)\b")

def clean(t):
    t = re.sub(r"\\f\s.*?\\f\*", "", t, flags=re.S)       # footnotes
    t = re.sub(r"\\x\s.*?\\x\*", "", t, flags=re.S)       # cross refs
    t = re.sub(r"\\w\s([^|\\]*)(\|[^\\]*)?\\w\*", r"\1", t)  # \w word|attrs\w*
    t = re.sub(r"\\[+a-zA-Z0-9]+\*?", " ", t)             # remaining markers
    return re.sub(r"\s+", " ", t).strip()

_DIAC = re.compile("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
_MAP = str.maketrans({"أ": "ا", "إ": "ا", "آ": "ا", "ٱ": "ا", "ى": "ي", "ة": "ه"})


def normalize_ar(s):
    """Search form: no diacritics, unified alef/yeh/teh-marbuta. Keep in sync with normalizeArabic() in Kotlin."""
    return _DIAC.sub("", s).translate(_MAP)


def parse(text):
    code, ch, vs, verses = None, 0, None, {}
    for raw in text.splitlines():
        line = raw.strip()
        if not line:
            continue
        m = re.match(r"\\id\s+(\w{3})", line)
        if m:
            code = m.group(1).upper(); continue
        if SKIP.match(line):
            continue
        m = re.match(r"\\c\s+(\d+)", line)
        if m:
            ch, vs = int(m.group(1)), None; continue
        m = re.match(r"\\v\s+(\d+)(?:[-–](\d+))?\s*(.*)", line)
        if m and ch:
            vs = int(m.group(1)); verses[(ch, vs)] = m.group(3); continue
        if vs is not None and ch:                         # poetry / paragraph continuation
            verses[(ch, vs)] += " " + re.sub(r"^\\\w+\s*", "", line)
    return code, {k: clean(v) for k, v in verses.items() if clean(v)}

def read_sources(args):
    files = []
    if args.dir:
        for f in sorted(os.listdir(args.dir)):
            if f.lower().endswith((".usfm", ".sfm")):
                files.append(open(os.path.join(args.dir, f), encoding="utf-8-sig").read())
        return files
    data = open(args.zip, "rb").read() if args.zip else urllib.request.urlopen(URL, timeout=120).read()
    z = zipfile.ZipFile(io.BytesIO(data))
    for n in sorted(z.namelist()):
        if n.lower().endswith((".usfm", ".sfm")):
            files.append(z.read(n).decode("utf-8-sig"))
    return files

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--zip"); ap.add_argument("--dir"); ap.add_argument("--out", default=OUT)
    args = ap.parse_args()
    books = {}
    for src in read_sources(args):
        code, verses = parse(src)
        if code in CANON and verses:
            books[code] = verses
    missing = [c for c in CANON if c not in books]
    if missing:
        print("WARNING missing books:", missing, file=sys.stderr)
    out = os.path.abspath(args.out)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    if os.path.exists(out):
        os.remove(out)
    db = sqlite3.connect(out)
    db.executescript("""
    CREATE TABLE book (id INTEGER NOT NULL PRIMARY KEY, name_ar TEXT NOT NULL, testament TEXT NOT NULL, chapters INTEGER NOT NULL, sort INTEGER NOT NULL);
    CREATE TABLE verse (book_id INTEGER NOT NULL, chapter INTEGER NOT NULL, verse INTEGER NOT NULL, text TEXT NOT NULL, text_plain TEXT NOT NULL DEFAULT '', PRIMARY KEY (book_id, chapter, verse));
    """)
    total = 0
    for i, code in enumerate(CANON, start=1):
        v = books.get(code)
        if not v:
            continue
        chapters = max(c for c, _ in v)
        db.execute("INSERT INTO book VALUES (?,?,?,?,?)", (i, NAMES[i-1], "OT" if i <= 39 else "NT", chapters, i))
        db.executemany("INSERT INTO verse VALUES (?,?,?,?,?)", [(i, c, n, t, normalize_ar(t)) for (c, n), t in sorted(v.items())])
        total += len(v)
    db.execute("PRAGMA user_version = 1")
    db.commit(); db.execute("VACUUM"); db.close()
    print(f"books={len(books)} verses={total} -> {out} ({os.path.getsize(out)//1024} KB)")
    if total and abs(total - 31102) > 300:
        print("NOTE: verse count differs from the usual ~31,102; check source/versification.", file=sys.stderr)

if __name__ == "__main__":
    main()
