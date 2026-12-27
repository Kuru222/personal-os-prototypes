"""Tests for the pipeline's own logic. The speech models and the LLM are stubbed,
so these run without a GPU, a HuggingFace token or Ollama."""

import json
import sqlite3

import numpy as np
import pytest
import soundfile as sf
from fastapi.testclient import TestClient

import app as webhook
import run_pipeline
from stages import understanding
from stages.noise_suppression import clean_audio
from stages.transcription import _find_speaker
from storage import db

RESULT = {
    "summary": "कल की meeting के बारे में बात हुई।",
    "tasks": ["Send the invoice"],
    "facts": [{"fact": "Lives in Jaipur", "confidence": "high"}],
}


class FakeResponse:
    def __init__(self, payload=None, content=b""):
        self.payload, self.content = payload, content

    def raise_for_status(self):
        pass

    def json(self):
        return self.payload


@pytest.fixture(autouse=True)
def temp_db(tmp_path, monkeypatch):
    monkeypatch.setattr(db, "DB_PATH", tmp_path / "test.db")


def rows(query):
    return sqlite3.connect(db.DB_PATH).execute(query).fetchall()


def test_speaker_is_the_one_with_most_overlap():
    segments = [
        {"speaker": "SPEAKER_00", "start": 0.0, "end": 4.0},
        {"speaker": "SPEAKER_01", "start": 6.0, "end": 9.0},
    ]
    assert _find_speaker(1.0, 3.0, segments) == "SPEAKER_00"
    # The midpoint (5.0) falls in the silence, but most speech is SPEAKER_00's
    assert _find_speaker(2.0, 7.5, segments) == "SPEAKER_00"
    assert _find_speaker(20.0, 21.0, segments) == "UNKNOWN"


def test_clean_audio_reduces_noise_and_makes_mono(tmp_path):
    rate = 16000
    noise = np.random.default_rng(0).normal(0, 0.05, (rate * 2, 2))
    source, target = tmp_path / "in.wav", tmp_path / "out.wav"
    sf.write(source, noise, rate)
    clean_audio(str(source), str(target))
    cleaned, cleaned_rate = sf.read(target)
    assert cleaned_rate == rate and cleaned.shape == (rate * 2,)
    assert cleaned.std() < noise.mean(axis=1).std()


def test_understanding_sends_labelled_transcript_and_parses_fenced_json(monkeypatch):
    sent = {}

    def fake_post(url, json=None, **kwargs):
        sent.update(json)
        return FakeResponse({"response": "```json\n" + dumps(RESULT) + "\n```"})

    dumps = json.dumps
    monkeypatch.setattr(understanding.requests, "post", fake_post)
    result = understanding.extract_understanding([{"speaker": "SPEAKER_00", "text": "हाँ, send it"}])
    assert result == RESULT
    assert "SPEAKER_00: हाँ, send it" in sent["prompt"]


@pytest.mark.parametrize("denoise", [False, True])
def test_run_saves_the_call(monkeypatch, denoise):
    used = []
    monkeypatch.setattr(run_pipeline, "clean_audio", lambda src, dst: used.append(dst))
    monkeypatch.setattr(run_pipeline, "diarize_audio", lambda path: used.append(path) or [])
    monkeypatch.setattr(run_pipeline, "transcribe_with_speakers", lambda path, segs: [])
    monkeypatch.setattr(run_pipeline, "extract_understanding", lambda transcript: RESULT)
    run_pipeline.run("call.wav", denoise=denoise)
    assert used == (["call_clean.wav"] * 2 if denoise else ["call.wav"])
    assert rows("SELECT summary FROM calls") == [(RESULT["summary"],)]
    assert rows("SELECT call_id, task FROM tasks") == [(1, "Send the invoice")]
    assert rows("SELECT call_id, fact, confidence FROM facts") == [(1, "Lives in Jaipur", "high")]


def test_webhook_downloads_and_runs(monkeypatch, tmp_path):
    monkeypatch.chdir(tmp_path)
    seen = []
    monkeypatch.setattr(webhook.requests, "get", lambda url, **kw: FakeResponse(content=b"audio"))
    monkeypatch.setattr(webhook, "run", lambda path: seen.append(open(path, "rb").read()))
    client = TestClient(webhook.app)
    assert client.post("/call-finished", json={"recording_url": "http://x/a.wav"}).json() == {"status": "processed"}
    assert seen == [b"audio"]
    assert client.post("/call-finished", json={}).json()["status"] == "error"
