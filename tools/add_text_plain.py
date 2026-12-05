#!/usr/bin/env python3
"""Adds/refreshes verse.text_plain (diacritics-free search text) in an existing content.db, in place."""
import os, re, sqlite3, sys

_DIAC = re.compile("[ً-ٰٟۖ-ۭـ]")
_MAP = str.maketrans({"أ": "ا", "إ": "ا", "آ": "ا", "ٱ": "ا", "ى": "ي", "ة": "ه"})


def normalize_ar(s):
    return _DIAC.sub("", s).translate(_MAP)


path = sys.argv[1] if len(sys.argv) > 1 else "composeApp/src/commonMain/composeResources/files/content.db"
db = sqlite3.connect(path)
cols = [r[1] for r in db.execute("PRAGMA table_info(verse)")]
if "text_plain" not in cols:
    db.execute("ALTER TABLE verse ADD COLUMN text_plain TEXT NOT NULL DEFAULT ''")
rows = db.execute("SELECT book_id, chapter, verse, text FROM verse").fetchall()
db.executemany(
    "UPDATE verse SET text_plain = ? WHERE book_id = ? AND chapter = ? AND verse = ?",
    [(normalize_ar(t), b, c, v) for b, c, v, t in rows],
)
db.commit()
empty = db.execute("SELECT COUNT(*) FROM verse WHERE text_plain = ''").fetchone()[0]
db.execute("VACUUM")
db.close()
print(f"updated {len(rows)} verses, empty text_plain: {empty}, size {os.path.getsize(path)//1024} KB")
