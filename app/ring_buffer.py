from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from threading import Lock
from time import time


@dataclass
class HeartRateSample:
    bpm: float
    source: str
    ts: float


class HeartRateRingBuffer:
    def __init__(self, maxlen: int = 1024) -> None:
        self._samples: deque[HeartRateSample] = deque(maxlen=maxlen)
        self._lock = Lock()

    def append(
        self, bpm: float, source: str, ts: float | None = None
    ) -> HeartRateSample:
        sample = HeartRateSample(bpm=bpm, source=source, ts=ts or time())
        with self._lock:
            self._samples.append(sample)
        return sample

    def latest(self) -> HeartRateSample | None:
        with self._lock:
            if not self._samples:
                return None
            return self._samples[-1]

    def window(self, seconds: int = 30) -> list[HeartRateSample]:
        cutoff = time() - max(1, seconds)
        with self._lock:
            return [sample for sample in self._samples if sample.ts >= cutoff]
