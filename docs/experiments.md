# Test runs and lessons

## Call pipeline tests

These were single runs judged by reading the output. No accuracy was measured.

| Run | Language | Transcript | Summary | Tasks | Facts |
|---|---|---|---|---|---|
| 1 | Hindi | Unreadable | Not assessed | Not assessed | Not assessed |
| 2 | English | Readable | Useful | Not useful | Mostly correct |

**Why run 1 failed:** the likely cause was a small Whisper model combined with strong noise reduction. The code now uses the `large-v3` model, a Hindi prompt and voice activity detection, and noise reduction is gentler and off by default. A Hindi or mixed-language retest hasn't been recorded.

**Speaker labels:** in run 2, several lines were marked unknown or given to the wrong speaker. Labels now go to the speaker who overlaps a line most, which should reduce the unknown ones.

## What broke along the way

| Problem | Cause | Fix |
|---|---|---|
| DeepFilterNet wouldn't install on Windows | It needs a Rust compiler | Switched to noisereduce, which is plain Python |
| DeepFilterNet and pyannote couldn't be installed together | They need different torchaudio versions | Same switch |
| Errors when loading pyannote | It calls functions that newer torchaudio and huggingface_hub releases removed | Pinned compatible versions |
| Noise reduction tried to allocate about 10 TB of memory | Stereo audio was passed in the wrong shape | Convert to mono first |

## Next steps

1. Build a small set of consented Hindi-English recordings with hand-written transcripts, and measure word error rate.
2. Ask the user for a short voice sample and match speakers against it, instead of assuming the first speaker is the user.
3. Compare Llama 3.1 with a larger model on whether extracted facts and tasks are correct.
