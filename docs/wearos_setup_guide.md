# Wear OS 에뮬레이터 + Health Services + Python 브리지 실행 가이드

## 1) 목표
- Wear OS 에뮬레이터에서 Health Services API 기반 심박수 샘플 앱을 실행
- 워치 앱(안드로이드)에서 읽은 심박수를 Python 서버로 전달
- Python에서 실시간 조회/저장/가공 가능한 기본 환경 구성

## 2) 중요한 전제
- Health Services API는 Wear OS 앱(일반적으로 Kotlin/Java)에서 동작
- Python은 워치 센서를 직접 읽지 않고, 워치 앱이 보낸 데이터를 수신하는 브리지 역할

## 3) 필수 도구
- Android Studio (최신 Stable)
- SDK Manager 컴포넌트
  - Android SDK Platform (Wear OS 4/5 대응 API)
  - Android Emulator
  - Android SDK Platform-Tools (adb)
- VS Code + Python 3.10+

## 4) Wear OS 에뮬레이터 생성
1. Android Studio > Device Manager > Create Device
2. Wear OS 카테고리에서 원형 워치 이미지 선택
3. 시스템 이미지는 Google Play 포함 Wear OS 이미지 사용
4. 에뮬레이터 부팅 후 센서/활동 시뮬레이션 설정

## 5) 공식 샘플 준비

### A. Google Android Health Codelab / 샘플
- Health Services 개요: https://developer.android.com/health-and-fitness/health-services
- 샘플 저장소: https://github.com/android/health-samples/tree/main/health-services

권장 실행 절차:
1. 샘플 저장소를 클론
2. Android Studio로 `health-services` 모듈 열기
3. 에뮬레이터 선택 후 `Run`
4. `MeasureClient` 또는 `ExerciseClient`로 HEART_RATE_BPM 수신 확인

### B. Samsung Health SDK 공식 문서
- Samsung Health SDK 메인: https://developer.samsung.com/health
- Samsung Health Code Lab: https://developer.samsung.com/codelab#Health

주의:
- Samsung Health Data/Sensor SDK는 파트너 프로그램, 디바이스/정책, 권한 요건이 있을 수 있음
- 초기 개발은 Google Health Services 샘플로 시작하고, 이후 삼성 SDK를 통합하는 순서가 안전

## 6) Python 브리지 서버 실행 (현재 워크스페이스)

### 설치
```bash
pip install -r requirements.txt
```

### 서버 실행
```bash
uvicorn app.main:app --reload --port 8000
```

### 시뮬레이터 실행(테스트)
```bash
python -m app.run_simulator
```

### 확인
- `GET http://127.0.0.1:8000/latest`
- `GET http://127.0.0.1:8000/series?seconds=30`

## 7) 워치 앱에서 Python으로 전달하는 연결 방식
실무에서 가장 단순한 형태:
1. 워치 앱이 Health Services로 심박수 수신
2. 워치 앱에서 JSON 생성
3. WebSocket 또는 HTTP POST로 Python 서버(`ws://host:8000/ws/hr`, `http://host:8000/ingest`)로 전달

개발 중 로컬 연결 팁:
- 에뮬레이터/실기기 네트워크 접근을 위해 로컬 IP 사용
- 필요 시 adb reverse/port-forward 활용

## 8) Wear OS UI/UX 체크리스트 반영 포인트
- 원형 화면 최적화: Compose for Wear의 `ScalingLazyColumn` 우선
- 5초 규칙: 첫 화면에 현재 심박수 + 상태만 배치
- Haptic 피드백: 고/저심박 임계치 알림 진동
- Tile/Complication: 앱 실행 없이 현재 심박수 노출
- 실시간 시각화: 최근 N초 링버퍼 + 경량 차트 + 애니메이션

## 9) 추가된 Wear 앱 샘플 코드(이 워크스페이스)
- 경로: `wear_sample/`
- 핵심 파일
  - `MainActivity.kt`: 화면 진입/측정 시작
  - `HealthServicesManager.kt`: `MeasureClient` 심박수 수집
  - `BridgeApiClient.kt`: HTTP/WS 전송
  - `HeartRateScreen.kt`: 워치 화면 UI(현재 BPM, 상태, 미니 차트)

UI 확인 방법:
1. Wear 앱 실행
2. 첫 화면에서 BPM 숫자/상태 텍스트/Start-Stop 버튼 확인
3. Transport 스위치로 HTTP/WebSocket 전환
4. Recent HR 카드에서 실시간 미니 차트 갱신 확인
