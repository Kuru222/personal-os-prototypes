"""
Stage 2: Speaker Diarization
Figures out "who spoke when" - labels segments as SPEAKER_00, SPEAKER_01, etc.
This is what lets us later say "this fact belongs to the USER, not the other caller."
"""

import os
from pyannote.audio import Pipeline
from dotenv import load_dotenv

load_dotenv()


def diarize_audio(input_path: str):
    """
    Returns a list of segments like:
    [{"speaker": "SPEAKER_00", "start": 0.0, "end": 4.2}, ...]
    """
    pipeline = Pipeline.from_pretrained(
        "pyannote/speaker-diarization-3.1",
        use_auth_token=os.getenv("HUGGINGFACE_TOKEN"),
    )

    diarization = pipeline(input_path)

    segments = []
    for turn, _, speaker in diarization.itertracks(yield_label=True):
        segments.append({
            "speaker": speaker,
            "start": round(turn.start, 2),
            "end": round(turn.end, 2),
        })

    print(f"[diarization] found {len(set(s['speaker'] for s in segments))} speakers, "
          f"{len(segments)} segments")
    return segments


if __name__ == "__main__":
    segments = diarize_audio("../audio/sample_call_clean.wav")
    for s in segments:
        print(s)
