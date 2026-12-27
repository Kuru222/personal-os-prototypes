"""
Webhook receiver - only needed once you're ready to deploy (Railway/Render).
For local testing, use run_pipeline.py directly instead.

Once deployed, paste your public URL + /call-finished into MSG91's webhook settings.
"""

from fastapi import FastAPI
import requests
import os
import uuid

from run_pipeline import run

app = FastAPI()


@app.post("/call-finished")
def handle_call_recording(data: dict):
    recording_url = data.get("recording_url")
    if not recording_url:
        return {"status": "error", "message": "no recording_url in payload"}

    # download the recording
    os.makedirs("audio", exist_ok=True)
    local_path = f"audio/{uuid.uuid4().hex}.wav"
    response = requests.get(recording_url, timeout=60)
    response.raise_for_status()
    with open(local_path, "wb") as f:
        f.write(response.content)

    # run it through the full pipeline
    run(local_path)

    return {"status": "processed"}


@app.get("/")
async def health_check():
    return {"status": "alive"}
