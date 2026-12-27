"""
Stage 1: Noise Suppression
Cleans background noise (fans, traffic, hum) from a call recording using noisereduce.
"""

import noisereduce as nr
import soundfile as sf
import numpy as np


def clean_audio(input_path: str, output_path: str) -> str:
    audio, sample_rate = sf.read(input_path)

    # Convert stereo to mono if needed - noisereduce expects a simple 1D array,
    # and speech processing generally works better on mono anyway.
    if audio.ndim > 1:
        audio = np.mean(audio, axis=1)

    # prop_decrease controls how aggressively noise is removed (0.0-1.0).
    # Default (1.0) can over-suppress and muffle speech - lowering it keeps
    # more of the original voice clarity while still cutting background noise.
    reduced = nr.reduce_noise(y=audio, sr=sample_rate, prop_decrease=0.6)

    sf.write(output_path, reduced, sample_rate)
    print(f"[noise_suppression] cleaned audio saved to {output_path}")
    return output_path


if __name__ == "__main__":
    clean_audio("../audio/sample_call.wav", "../audio/sample_call_clean.wav")
