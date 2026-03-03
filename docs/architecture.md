# Heart Rate 실행 구조 다이어그램 (개선판)

## 1) 한눈에 보는 레이어 구조

```mermaid
flowchart TB
    subgraph W[Wear OS 단말]
      S[센서\nPPG / HR Sensor]
      HS[Health Services\nMeasureClient]
      APP[Wear 앱\nKotlin Bridge + UI]
      S --> HS --> APP
    end

    subgraph N[네트워크 계층]
      HTTP[HTTP POST\n/ingest]
      WS[WebSocket\n/ws/hr]
    end

    subgraph P[Python 브리지 서버]
      API[FastAPI]
      BUF[HeartRateRingBuffer\n최근 N초]
      LATEST[GET /latest]
      SERIES[GET /series?seconds=N]
      API --> BUF
      BUF --> LATEST
      BUF --> SERIES
    end

    subgraph C[소비자]
      DASH[Dashboard / CLI / 분석]
    end

    APP --> HTTP --> API
    APP --> WS --> API
    LATEST --> DASH
    SERIES --> DASH
```

## 2) 실제 그림 파일

- PlantUML 기반 SVG: ![execution_flow](execution_flow.svg)

## 3) 데이터 수집 시퀀스 (요약)

```mermaid
sequenceDiagram
    autonumber
    participant HS as Health Services
    participant WA as Wear App
    participant PY as Python API
    participant RB as Ring Buffer
    participant V as Viewer

    HS->>WA: HEART_RATE_BPM update
    WA->>PY: POST /ingest or WS /ws/hr
    PY->>RB: append(sample)
    PY-->>WA: ACK
    V->>PY: GET /latest
    PY->>RB: latest()
    PY-->>V: bpm, ts, source
```

## 4) 핵심 포인트

- 실시간 측정: Wear `MeasureClient`가 심박수 이벤트를 전달
- 전송 선택: 안정성 우선 시 HTTP, 저지연 스트림 시 WebSocket
- 저장 전략: 서버는 링 버퍼로 최근 N초만 유지해 메모리 효율 확보
- 조회 인터페이스: `/latest`는 즉시값, `/series`는 시계열 분석용
