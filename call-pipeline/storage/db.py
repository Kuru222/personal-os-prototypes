"""
Stage 5: Storage
Saves the summary, tasks and facts from each call in a local SQLite database.
"""

import sqlite3
from contextlib import closing
from pathlib import Path

DB_PATH = Path(__file__).resolve().parent / "personal_os.db"

SCHEMA = """
CREATE TABLE IF NOT EXISTS calls (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    summary TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    call_id INTEGER NOT NULL REFERENCES calls(id),
    task TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS facts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    call_id INTEGER NOT NULL REFERENCES calls(id),
    fact TEXT NOT NULL,
    confidence TEXT
);
"""


def init_db():
    with closing(sqlite3.connect(DB_PATH)) as conn:
        conn.executescript(SCHEMA)


def save_call_understanding(result: dict) -> int:
    """Saves one call in a single transaction and returns its id."""
    with closing(sqlite3.connect(DB_PATH)) as conn, conn:
        call_id = conn.execute(
            "INSERT INTO calls (summary) VALUES (?)", (result.get("summary", ""),)
        ).lastrowid
        conn.executemany(
            "INSERT INTO tasks (call_id, task) VALUES (?, ?)",
            [(call_id, task) for task in result.get("tasks", [])],
        )
        conn.executemany(
            "INSERT INTO facts (call_id, fact, confidence) VALUES (?, ?, ?)",
            [(call_id, f["fact"], f.get("confidence")) for f in result.get("facts", [])],
        )
    print(f"[storage] saved call {call_id} to {DB_PATH}")
    return call_id
