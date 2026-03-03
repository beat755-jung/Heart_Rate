from __future__ import annotations

import random
import time

import httpx


def run() -> None:
    print("Sending simulated heart-rate samples to http://127.0.0.1:8000/ingest")
    while True:
        bpm = random.randint(70, 145)
        payload = {
            "bpm": bpm,
            "source": "simulator",
            "ts": time.time(),
        }
        response = httpx.post("http://127.0.0.1:8000/ingest", json=payload, timeout=3.0)
        print(f"bpm={bpm} status={response.status_code}")
        time.sleep(1.0)


if __name__ == "__main__":
    run()
