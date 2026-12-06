#!/usr/bin/env python3
"""Renders the Play Store graphics into docs/store/assets/.

Screens are faithful HTML renders of the app UI (same tokens, fonts and copy), NOT device captures.
Replace them with real device screenshots when you have them. Needs playwright + google-chrome.
"""
import os, sqlite3
from PIL import Image
from playwright.sync_api import sync_playwright

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUT = os.path.join(ROOT, "docs/store/assets")
FONTS = os.path.join(ROOT, "composeApp/src/commonMain/composeResources/font")
DB = os.path.join(ROOT, "composeApp/src/commonMain/composeResources/files/content.db")
os.makedirs(OUT, exist_ok=True)

LIGHT = dict(bg="#FBF4E6", surface="#FFFDF8", sunken="#F3E8D0", ink="#173F57", muted="#4A6A7B", line="#EADFC4",
             brand="#2B7A8C", onbrand="#FFFDF8", gold="#F6C65B", goldink="#8A6212", deep="#173F57", ondeep="#FFF6E6", growth="#35704F")
DARK = dict(bg="#0D2636", surface="#143A50", sunken="#0A1F2C", ink="#FFF6E6", muted="#A9C3CE", line="#245068",
            brand="#4FA3B5", onbrand="#0D2636", gold="#F6C65B", goldink="#F6C65B", deep="#143A50", ondeep="#FFF6E6", growth="#7BC096")

AR = str.maketrans("0123456789", "٠١٢٣٤٥٦٧٨٩")

def verses(book, chapter, a, b):
    db = sqlite3.connect(DB)
    return db.execute("select verse,text from verse where book_id=? and chapter=? and verse between ? and ? order by verse",
                      (book, chapter, a, b)).fetchall()

def css(c):
    return f"""
@font-face{{font-family:Cairo;src:url('file://{FONTS}/cairo.ttf');font-weight:200 1000}}
@font-face{{font-family:Amiri;src:url('file://{FONTS}/amiri_regular.ttf')}}
*{{box-sizing:border-box;margin:0;padding:0}}
html,body{{width:360px;height:640px;overflow:hidden}}
body{{direction:rtl;font-family:Cairo,sans-serif;background:{c['bg']};color:{c['ink']};position:relative}}
.status{{height:24px;display:flex;justify-content:space-between;padding:6px 18px;font-size:11px;font-weight:600}}
.page{{padding:14px 16px 0}}
h1{{font-size:26px;font-weight:800;margin:8px 0 14px}}
.row{{display:flex;align-items:center;justify-content:space-between}}
.link{{color:{c['brand']};font-size:13px;font-weight:600}}
.hero{{background:{c['deep']};color:{c['ondeep']};border-radius:30px;padding:20px 20px;margin-bottom:12px}}
.hero .l{{font-size:12px;opacity:.85}} .hero .t{{font-size:30px;font-weight:800;margin:6px 0 8px}} .hero .s{{font-size:13px;opacity:.9}}
.card{{background:{c['surface']};border:1px solid {c['line']};border-radius:22px;padding:14px 16px;margin-bottom:10px;box-shadow:0 8px 24px rgba(23,63,87,.08)}}
.label{{font-size:12px;color:{c['muted']};font-weight:600;margin-bottom:6px}}
.gl{{color:{c['goldink']}}}
.dots{{display:flex;gap:10px;margin-top:8px}} .dot{{width:26px;height:26px;border-radius:50%;background:{c['sunken']}}} .dot.on{{background:{c['growth']}}}
.btn{{display:flex;align-items:center;justify-content:center;height:50px;border-radius:999px;background:{c['gold']};color:#173F57;font-weight:700;font-size:15px;margin:6px 0}}
.btn.out{{background:transparent;border:1.5px solid {c['brand']};color:{c['brand']}}}
.tabs{{position:absolute;left:14px;right:14px;bottom:16px;height:60px;border-radius:999px;background:{c['surface']};border:1px solid {c['line']};display:flex;justify-content:space-between;align-items:center;padding:0 6px;box-shadow:0 8px 24px rgba(23,63,87,.12)}}
.tab{{display:flex;align-items:center;gap:6px;padding:10px 14px;border-radius:999px;font-size:13px;font-weight:600;color:{c['muted']};white-space:nowrap}}
.tab.on{{background:{c['brand']};color:{c['onbrand']}}}
.tab i{{width:16px;height:16px;border-radius:5px;background:currentColor;opacity:.85;display:block}}
.verse{{font-family:Amiri,serif;font-size:21px;line-height:1.95;margin-bottom:2px}}
.vn{{color:{c['goldink']};font-family:Cairo;font-size:12px;font-weight:700;margin-left:5px}}
.rec{{display:flex;flex-direction:column;align-items:center;gap:8px;padding:6px 0}}
.mic{{width:64px;height:64px;border-radius:50%;background:{c['brand']};display:flex;align-items:center;justify-content:center}}
.mic b{{width:14px;height:26px;border-radius:8px;background:{c['onbrand']};display:block}}
.plan{{border-radius:22px;padding:11px 16px;margin-bottom:8px;background:{c['sunken']}}}
.plan.on{{background:{c['brand']};color:{c['onbrand']}}}
.plan .n{{font-weight:700;font-size:14px}} .plan .d{{font-size:11px;opacity:.8}}
.play{{margin-top:8px;height:38px;font-size:13px}}
.sw{{width:40px;height:22px;border-radius:999px;background:{c['growth']};position:relative;display:inline-block}}
.sw:after{{content:'';position:absolute;top:3px;right:3px;width:16px;height:16px;border-radius:50%;background:#fff}}
"""

def status():
    return '<div class="status"><span>9:41</span><span>●●● ▮</span></div>'

def tabs(active):
    def t(k, label):
        return f'<div class="tab {"on" if k == active else ""}"><i></i>{label}</div>'
    return f'<div class="tabs">{t("today","النهارده")}{t("book","الكتاب")}{t("journey","رحلتي")}</div>'

def screen_today():
    return status() + f"""<div class="page"><div class="row"><h1>النهارده</h1><span class="link">إعدادات</span></div>
<div class="hero"><div class="l">وقفة النهارده</div><div class="t">مرقس ١: ١–٨</div><div class="s">صوت في البرية · ٢ دقايق</div></div>
<div class="card"><div class="label">أسبوعك</div><div class="dots"><span class="dot on"></span><span class="dot on"></span><span class="dot"></span><span class="dot"></span></div></div>
<div class="btn">ابدأ الوقفة</div></div>{tabs("today")}"""

def screen_reader():
    vs = verses(41, 1, 1, 6)
    body = "".join(f'<div class="verse"><span class="vn">{str(n).translate(AR)}</span>{t}</div>' for n, t in vs)
    return status() + f"""<div class="page"><div class="label gl">مرقس ١: ١–٨</div><div style="font-size:22px;font-weight:800;margin-bottom:8px">صوت في البرية</div>
<div class="card" style="padding:10px 14px"><div style="font-size:12px;color:{{muted}};line-height:1.7">مرقس بيبدأ إنجيله من غير مقدمات طويلة: بداية الخبر السار. يوحنا المعمدان بيجهّز الناس لمجيء حد أعظم منه.</div></div>
{body}</div>""".replace("{muted}", "#4A6A7B")

def screen_reflection():
    return status() + f"""<div class="page"><div class="label gl">وقفة تأمّل</div><div style="font-size:22px;font-weight:800">صوت في البرية</div>
<div style="font-size:12px;color:#4A6A7B;margin-bottom:10px">مرقس ١: ١–٨</div>
<div class="card"><div class="label">أصلّي</div><div style="font-size:13px;line-height:1.7">قول لربنا في كلمة واحدة: إيه اللي نفسك يجهّزه جواك؟</div></div>
<div class="card"><div class="label">أطبّق</div><div style="font-size:13px;line-height:1.7">اختار حاجة صغيرة النهارده تفسّح بيها مكان للهدوء.</div></div>
<div class="card"><div class="label">سجّل بصوتك</div><div class="rec"><div class="mic"><b></b></div><div style="font-size:12px;color:#4A6A7B">اضغط وابدأ. الصوت بيتحفظ على موبايلك بس.</div></div></div></div>"""

def screen_journey():
    return status() + f"""<div class="page"><h1>رحلتي</h1>
<div class="hero"><div class="l">أسابيعك اللي حققتها</div><div class="t">٣ أسابيع</div><div class="s">كمّل من حيث وقفت.</div></div>
<div class="card"><div class="label">أسبوعك</div><div class="dots"><span class="dot on"></span><span class="dot on"></span><span class="dot on"></span><span class="dot"></span></div></div>
<div class="label" style="margin:10px 2px 6px;font-size:14px;color:#173F57;font-weight:700">تأملاتي</div>
<div class="card"><div class="label gl">مرقس ١: ١–٨ · ٦ ديسمبر</div><div style="font-size:13px;line-height:1.7">أحتاج هدوء أكتر الصبح قبل ما يبدأ اليوم.</div><div class="btn out play">اسمع التسجيل</div></div></div>{tabs("journey")}"""

def screen_plans():
    plans = [("إنجيل مرقس", "٦١ وقفة", True), ("إنجيل متى", "٦٣ وقفة", False), ("إنجيل لوقا", "٦٢ وقفة", False),
             ("إنجيل يوحنا", "٥٠ وقفة", False), ("قراءات الكنيسة اليومية", "من القطمارس", False)]
    items = "".join(f'<div class="plan {"on" if on else ""}"><div class="n">{n}</div><div class="d">{d}</div></div>' for n, d, on in plans)
    return status() + f"""<div class="page"><h1>الإعدادات</h1>
<div class="card"><div class="label">قراءة النهارده</div>{items}</div>
<div class="card"><div class="row"><span style="font-size:14px">التذكير اليومي</span><span class="sw"></span></div></div></div>"""

def screen_book():
    books = ["متى", "مرقس", "لوقا", "يوحنا", "أعمال الرسل", "رومية"]
    chips = "".join(f'<div class="plan {"on" if b=="يوحنا" else ""}" style="padding:12px 16px"><div class="n">{b}</div></div>' for b in books)
    return status() + f"""<div class="page"><div class="row"><h1>الكتاب</h1><span class="link">بحث</span></div>
<div class="card" style="background:transparent;border:none;box-shadow:none;padding:0">{chips}</div></div>{tabs("book")}"""

def wrap(html, c):
    return f"<!doctype html><html lang='ar' dir='rtl'><head><meta charset='utf-8'><style>{css(c)}</style></head><body>{html}</body></html>"

def feature_graphic(page):
    c = LIGHT
    html = f"""<!doctype html><html lang='ar' dir='rtl'><head><meta charset='utf-8'><style>
@font-face{{font-family:Cairo;src:url('file://{FONTS}/cairo.ttf');font-weight:200 1000}}
*{{margin:0;padding:0;box-sizing:border-box}} html,body{{width:1024px;height:500px}}
body{{background:#173F57;display:flex;align-items:center;justify-content:center;gap:56px;direction:rtl;font-family:Cairo;color:#FFF6E6}}
.t{{font-size:120px;font-weight:800;line-height:1}} .s{{font-size:34px;margin-top:18px;color:#F6C65B;font-weight:600}}
svg{{width:190px;height:270px}}
</style></head><body>
<svg viewBox="33 23 42 60"><path fill="#F6C65B" d="M50,26h8a3,3 0 0 1 3,3v34a3,3 0 0 1 -3,3h-8a3,3 0 0 1 -3,-3v-34a3,3 0 0 1 3,-3z"/>
<path fill="#F6C65B" d="M38,36h32a3,3 0 0 1 3,3v6a3,3 0 0 1 -3,3h-32a3,3 0 0 1 -3,-3v-6a3,3 0 0 1 3,-3z"/>
<path fill="#FFF6E6" d="M53,68c-5,-3 -11,-4 -18,-4v14c7,0 13,1 18,4z"/><path fill="#FFF6E6" d="M55,68c5,-3 11,-4 18,-4v14c-7,0 -13,1 -18,4z"/></svg>
<div><div class="t">خلوة</div><div class="s">وقفة قصيرة كل يوم، تقرّبك من الكلمة</div></div></body></html>"""
    page.set_viewport_size({"width": 1024, "height": 500})
    page.set_content(html); page.wait_for_timeout(400)
    page.screenshot(path=os.path.join(OUT, "feature-graphic-1024x500.png"))

def main():
    # App icon 512x512 from the iOS 1024 icon (same artwork as the Android adaptive icon).
    icon = Image.open(os.path.join(ROOT, "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/icon.png")).convert("RGBA")
    icon.resize((512, 512), Image.LANCZOS).save(os.path.join(OUT, "app-icon-512.png"))

    shots = [("01-today", screen_today, LIGHT), ("02-reader", screen_reader, LIGHT), ("03-reflection", screen_reflection, LIGHT),
             ("04-journey", screen_journey, LIGHT), ("05-plans", screen_plans, LIGHT), ("06-today-dark", screen_today, DARK)]
    with sync_playwright() as p:
        browser = p.chromium.launch(executable_path="/usr/bin/google-chrome", args=["--no-sandbox", "--allow-file-access-from-files"])
        ctx = browser.new_context(viewport={"width": 360, "height": 640}, device_scale_factor=3)
        page = ctx.new_page()
        for name, fn, c in shots:
            page.set_content(wrap(fn(), c)); page.wait_for_timeout(500)
            page.screenshot(path=os.path.join(OUT, f"phone-{name}-1080x1920.png"))
        ctx2 = browser.new_context(viewport={"width": 1024, "height": 500}, device_scale_factor=1)
        feature_graphic(ctx2.new_page())
        browser.close()
    for f in sorted(os.listdir(OUT)):
        im = Image.open(os.path.join(OUT, f)); print(f, im.size)

if __name__ == "__main__":
    main()
