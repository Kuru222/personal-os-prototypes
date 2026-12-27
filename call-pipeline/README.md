# Hindi-English Call Pipeline

Turns a recorded phone call into a speaker-labelled transcript, a summary, a task list and facts about the user. It is designed for calls that mix Hindi and English, and all models run locally.

```
recording -> noise reduction (optional) -> diarization -> transcription -> LLM extraction -> SQLite
```

| Stage | File | Tool |
|---|---|---|
| Noise reduction | `stages/noise_suppression.py` | noisereduce |
| Who spoke when | `stages/diarization.py` | pyannote speaker-diarization-3.1 |
| Speech to text | `stages/transcription.py` | faster-whisper, large-v3 |
| Summary, tasks, facts | `stages/understanding.py` | Llama 3.1 through Ollama |
| Storage | `storage/db.py` | SQLite |

## How it works

- **Mixed-language speech:** Whisper detects the language itself, and a Hindi prompt steers it towards Hindi-English conversation. Voice activity detection skips silence, which reduces invented text.
- **Speaker labels:** each transcribed line gets the speaker whose diarized speech overlaps it most.
- **Structured output:** the LLM must return JSON, and is told to leave out any fact it can't tie to the user.

Example of the output format (illustrative, not from a real call):

```json
{
  "summary": "The user agreed to send the revised quote before Friday.",
  "tasks": ["Send the revised quote"],
  "facts": [{"fact": "Works with a supplier in Jaipur", "confidence": "medium"}]
}
```

## Setup

Use Python 3.11.

```bash
python -m venv venv
source venv/bin/activate      # Windows: venv\Scripts\activate
pip install -r requirements.txt
```

1. Install [Ollama](https://ollama.com), then run `ollama pull llama3.1`.
2. Accept the terms for [speaker-diarization-3.1](https://huggingface.co/pyannote/speaker-diarization-3.1) and [segmentation-3.0](https://huggingface.co/pyannote/segmentation-3.0).
3. Copy `.env.example` to `.env` and add a [HuggingFace token](https://huggingface.co/settings/tokens).

The speech models download on the first run.

## Run

```bash
python run_pipeline.py audio/sample_call.wav
python run_pipeline.py audio/sample_call.wav --denoise
```

Results are printed and saved to `storage/personal_os.db`. Only process calls you have permission to record.

To process calls from a telephony provider, start the webhook with `uvicorn app:app` and send `{"recording_url": "..."}` to `/call-finished`.

## Tests

```bash
pip install -r requirements-dev.txt
python -m pytest
```

The tests replace the speech models and the LLM with stubs. They check the pipeline's own logic, not transcription accuracy.

## Limitations

- An early English test worked, but an early Hindi one gave an unreadable transcript. The settings have changed since, and there is no recorded Hindi retest. See the [test notes](../docs/experiments.md).
- Transcription and summary quality haven't been measured.
- The user is assumed to be `SPEAKER_00`, which diarization doesn't guarantee.
- Transcription is set to run on the CPU, so long calls are slow.
- The webhook has no authentication and handles each call within the request. Add both a secret check and a job queue before exposing it publicly.
