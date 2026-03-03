from __future__ import annotations

from time import time

from fastapi import FastAPI, WebSocket, WebSocketDisconnect
from pydantic import BaseModel, Field

from app.ring_buffer import HeartRateRingBuffer


class HeartRatePayload(BaseModel):
    bpm: float = Field(ge=20, le=240)
    source: str = Field(default="wearos-health-services")
    ts: float | None = None


buffer = HeartRateRingBuffer(maxlen=4096)
app = FastAPI(title="Wear OS Heart Rate Bridge")


@app.get("/")
def root() -> dict[str, str]:
    return {
        "service": "wear-os-heart-rate-bridge",
        "status": "ok",
        "websocket": "/ws/hr",
        "latest": "/latest",
        "series": "/series?seconds=30",
    }


@app.get("/latest")
def latest() -> dict:
    sample = buffer.latest()
    if sample is None:
        return {"available": False, "message": "No heart rate data yet."}
    return {
        "available": True,
        "bpm": sample.bpm,
        "source": sample.source,
        "ts": sample.ts,
    }


@app.get("/series")
def series(seconds: int = 30) -> dict:
    samples = buffer.window(seconds=seconds)
    return {
        "seconds": seconds,
        "count": len(samples),
        "samples": [sample.__dict__ for sample in samples],
    }


@app.post("/ingest")
def ingest(payload: HeartRatePayload) -> dict:
    sample = buffer.append(payload.bpm, payload.source, payload.ts or time())
    return {"ok": True, "sample": sample.__dict__}


@app.websocket("/ws/hr")
async def ws_heart_rate(websocket: WebSocket) -> None:
    await websocket.accept()
    try:
        while True:
            incoming = await websocket.receive_json()
            payload = HeartRatePayload(**incoming)
            sample = buffer.append(payload.bpm, payload.source, payload.ts or time())
            await websocket.send_json({"ack": True, "received": sample.__dict__})
    except WebSocketDisconnect:
        return
