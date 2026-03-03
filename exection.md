# Wear OS + Python Bridge 실행 순서 (exection)

이 문서는 **순서대로 실행**하면 Wear 에뮬레이터 화면에서 가상의 심박수 화면을 확인하고, Python 서버로 데이터가 전달되는 전체 흐름을 재현하도록 구성되어 있습니다.

## 0) 실행 전 준비

1. Android Studio 설치
2. Wear OS Emulator 이미지 설치 (Device Manager)
3. Python 환경 준비 (`.venv`)

목적:
- Wear 화면(가상 워치) + 백엔드 + 데이터 송신까지 같은 PC에서 연결

---

## 1) Python 서버 실행

명령:

```bash
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

용도:
- Wear 앱이 보낸 심박수 JSON을 수신
- `/latest`, `/series`로 현재값/시계열 확인

확인:
- 브라우저에서 `http://127.0.0.1:8000/latest`

---

## 2) Android Studio에서 Wear 프로젝트 열기

열기 경로:
- `wear_app/`

용도:
- `settings.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`이 포함된 최소 빌드 구조

최초 1회:
- SDK/Gradle Sync 완료
- 필요 시 `local.properties` 자동 생성 확인

---

## 3) 가상의 Wear 화면(에뮬레이터) 실행

1. Android Studio > Device Manager > Wear OS 가상 디바이스 생성/실행
2. Run 대상 디바이스를 Wear 에뮬레이터로 선택
3. `wear_app`의 `app` 실행

용도:
- 워치 UI에서 실시간 BPM 숫자/상태/미니 차트 확인

화면에서 볼 수 있는 것:
- `Heart Rate` 카드: 현재 BPM
- `Transport`: HTTP/WebSocket 전환
- `Demo Mode`: ON 시 가상 심박수 스트림
- `Recent HR`: 차트 형태로 최근 값 표시

---

## 4) 실제로 값이 움직이는지 확인 (가상 측정)

1. 앱에서 `Demo Mode`를 ON 유지
2. `Start` 누르기
3. BPM 값과 차트가 1초 주기로 변하는지 확인

용도:
- 센서 권한/실기기 없이도 UI와 송신 흐름을 즉시 검증

백엔드 검증:

```bash
curl http://127.0.0.1:8000/latest
curl "http://127.0.0.1:8000/series?seconds=30"
```

---

## 5) MeasureClient 기반(실제 센서/합성 데이터) 전환

1. 앱에서 `Demo Mode`를 OFF
2. 권한 허용(BODY_SENSORS)
3. Health Services 측정값 수신 여부 확인

용도:
- 실제 Wear Health Services 경로 검증

참고:
- 에뮬레이터에서는 환경에 따라 실센서 대신 제한된 값이 올 수 있으므로, 필요하면 Health Services synthetic data 도구를 사용

---

## 6) 실제 H/W 연동 시 추후 변경할 포인트

아래 파일/값을 실환경에 맞게 수정하면 됩니다.

1. 서버 주소 변경 (가장 중요)
- 파일: `wear_app/app/src/main/java/com/example/heartratebridge/HeartRateViewModel.kt`
- 변경 항목:
  - `baseHttpUrl = "http://10.0.2.2:8000"`
  - `baseWsUrl = "ws://10.0.2.2:8000/ws/hr"`
- 실기기에서는 PC의 실제 IP 또는 운영 서버 URL로 변경

2. 데이터 소스 정책 변경
- 파일: `wear_app/app/src/main/java/com/example/heartratebridge/HeartRateViewModel.kt`
- 변경 항목:
  - `useDemoMode` 기본값 (`true` -> 실제 운영 시 `false` 권장)

3. Health Services 측정/권한 처리 확장
- 파일: `wear_app/app/src/main/java/com/example/heartratebridge/HealthServicesManager.kt`
- 변경 항목:
  - 가용성 상태 처리 강화
  - 오류 재시도, 권한 미허용 UI 분기

4. 네트워크 보안/인증 추가
- 파일: `wear_app/app/src/main/java/com/example/heartratebridge/BridgeApiClient.kt`
- 변경 항목:
  - HTTPS/TLS 적용
  - 인증 토큰 헤더
  - 재전송/큐잉 정책

5. Manifest 권한 정책 보완
- 파일: `wear_app/app/src/main/AndroidManifest.xml`
- 변경 항목:
  - 타겟 SDK에 맞는 센서/백그라운드 권한

---

## 7) 실행 구조 요약

1. Wear 화면이 BPM 값을 표시
2. 값이 HTTP/WS로 Python `app/main.py`에 전달
3. Python 링버퍼가 최근 N초 저장
4. `/latest`, `/series`로 확인
