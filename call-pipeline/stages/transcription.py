"""
Stage 3: Multilingual Transcription
Converts speech to text using Faster-Whisper - handles Hindi/English code-switching well.
Combines with diarization output so each line of text has a speaker label attached.
Optimized for Hindi/code-switched accuracy: large-v3 model + VAD filter + Hindi prompt hint.
"""

from faster_whisper import WhisperModel


def transcribe_with_speakers(audio_path: str, diarization_segments: list):
    """
    Runs Whisper on the whole file, then matches each transcribed chunk
    to the diarization segment it overlaps most to attach a speaker label.
    """
    # large-v3 gives noticeably better Hindi/code-switched accuracy than smaller
    # models, at the cost of being slower on CPU. Use "medium" or "tiny" instead
    # if you just need a quick test run.
    model = WhisperModel("large-v3", device="cpu", compute_type="int8")

    segments, info = model.transcribe(
        audio_path,
        beam_size=5,
        language=None,          # auto-detect (handles Hindi/English code-switching)
        vad_filter=True,        # skips silent gaps, reduces hallucinated text
        initial_prompt="यह एक हिंदी और अंग्रेज़ी में बातचीत है।",  # nudges toward Hindi-English style
    )

    print(f"[transcription] detected language: {info.language} "
          f"(confidence {info.language_probability:.2f})")
    print("[transcription] processing... (prints each line as it completes)")

    labeled_transcript = []
    for seg in segments:
        speaker = _find_speaker(seg.start, seg.end, diarization_segments)
        text = seg.text.strip()
        print(f"  [{speaker}] {text}")  # live progress, so you can see it's working
        labeled_transcript.append({
            "speaker": speaker,
            "start": round(seg.start, 2),
            "end": round(seg.end, 2),
            "text": text,
        })

    return labeled_transcript


def _find_speaker(start, end, diarization_segments):
    """Finds which diarized speaker overlaps most with this transcript chunk."""
    best_speaker, best_overlap = "UNKNOWN", 0.0
    for seg in diarization_segments:
        overlap = min(end, seg["end"]) - max(start, seg["start"])
        if overlap > best_overlap:
            best_speaker, best_overlap = seg["speaker"], overlap
    return best_speaker


if __name__ == "__main__":
    from diarization import diarize_audio

    segments = diarize_audio("../audio/sample_call_clean.wav")
    transcript = transcribe_with_speakers("../audio/sample_call_clean.wav", segments)
    for line in transcript:
        print(f"[{line['speaker']}] {line['text']}")
