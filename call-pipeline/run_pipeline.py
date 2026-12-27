"""
Run the full pipeline on a single local audio file.
This is for local testing - no webhook, no server, just:

    python run_pipeline.py audio/sample_call.wav
    python run_pipeline.py audio/sample_call.wav --denoise

Use this to make sure every stage works before deploying anything online.
"""

import argparse
import json
import os

from stages.noise_suppression import clean_audio
from stages.diarization import diarize_audio
from stages.transcription import transcribe_with_speakers
from stages.understanding import extract_understanding
from storage.db import init_db, save_call_understanding


def run(input_audio_path: str, denoise: bool = False):
    print(f"\n=== Running pipeline on {input_audio_path} ===\n")

    # Stage 1: Noise suppression (optional)
    clean_path = input_audio_path
    if denoise:
        clean_path = os.path.splitext(input_audio_path)[0] + "_clean.wav"
        clean_audio(input_audio_path, clean_path)

    # Stage 2: Diarization (who spoke when)
    diarization_segments = diarize_audio(clean_path)

    # Stage 3: Transcription (multilingual, speaker-labeled)
    transcript = transcribe_with_speakers(clean_path, diarization_segments)

    print("\n--- Transcript ---")
    for line in transcript:
        print(f"[{line['speaker']}] {line['text']}")

    # Stage 4: Understanding (summary/tasks/facts via a local LLM)
    result = extract_understanding(transcript)

    print("\n--- Extracted Understanding ---")
    print(json.dumps(result, indent=2, ensure_ascii=False))

    # Stage 5: Save to SQLite
    init_db()
    save_call_understanding(result)

    print("\n=== Done ===\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Run the pipeline on one recording")
    parser.add_argument("audio", help="path to a .wav file")
    parser.add_argument("--denoise", action="store_true", help="reduce background noise first")
    args = parser.parse_args()

    run(args.audio, denoise=args.denoise)
