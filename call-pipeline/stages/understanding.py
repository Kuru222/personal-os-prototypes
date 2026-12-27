"""
Stage 4: Understanding (Summary / Tasks / Facts)
Uses a local Ollama model, so transcripts never leave the machine.
Sends the speaker-labeled transcript to a local LLM and asks for structured JSON output.
This is the stage that actually builds your Personal Knowledge Graph.

Requires Ollama running locally: https://ollama.com
    ollama pull llama3.1
    ollama serve   (usually starts automatically after install)
"""

import json
import requests

OLLAMA_URL = "http://localhost:11434/api/generate"
OLLAMA_MODEL = "llama3.1"  # change to "llama3.1:70b" etc if you have the hardware for it

EXTRACTION_PROMPT = """You are analyzing a phone call transcript to build a personal knowledge base about "the user" (labelled SPEAKER_00 - assume this is the user unless context clearly says otherwise).

Transcript:
{transcript}

Return ONLY valid JSON, no other text, no explanation, in exactly this shape:
{{
  "summary": "2-3 sentence summary of the call",
  "tasks": ["task or follow-up 1", "task or follow-up 2"],
  "facts": [
    {{"fact": "specific fact about the user", "confidence": "high/medium/low"}}
  ]
}}

Only include facts that are clearly about the user (SPEAKER_00), not the other party. If unsure who a fact belongs to, leave it out."""


def extract_understanding(labeled_transcript: list) -> dict:
    # flatten transcript into readable text for the prompt
    transcript_text = "\n".join(
        f"{line['speaker']}: {line['text']}" for line in labeled_transcript
    )

    prompt = EXTRACTION_PROMPT.format(transcript=transcript_text)

    response = requests.post(
        OLLAMA_URL,
        json={
            "model": OLLAMA_MODEL,
            "prompt": prompt,
            "stream": False,
            "format": "json",  # tells Ollama to constrain output to valid JSON
        },
    )
    response.raise_for_status()

    raw = response.json()["response"].strip()
    # strip markdown fences in case the model adds them anyway
    raw = raw.replace("```json", "").replace("```", "").strip()

    try:
        result = json.loads(raw)
    except json.JSONDecodeError:
        print("[understanding] WARNING: model did not return valid JSON. Raw output:")
        print(raw)
        raise

    print(f"[understanding] extracted {len(result.get('facts', []))} facts, "
          f"{len(result.get('tasks', []))} tasks (via local Ollama/{OLLAMA_MODEL})")
    return result


if __name__ == "__main__":
    from diarization import diarize_audio
    from transcription import transcribe_with_speakers

    segments = diarize_audio("../audio/sample_call_clean.wav")
    transcript = transcribe_with_speakers("../audio/sample_call_clean.wav", segments)
    result = extract_understanding(transcript)
    print(json.dumps(result, indent=2))
