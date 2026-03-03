# Heart_Rate (Wear OS + Python Bridge)

Wear OS Health Services로 심박수를 수집하고, Python(FastAPI) 서버로 전달해 실시간 조회하는 샘플 프로젝트입니다.

## 구성
- Python 브리지 서버: `app/main.py`
- 링 버퍼 저장소: `app/ring_buffer.py`
- 데이터 시뮬레이터: `app/run_simulator.py`
- Android Studio 빌드 가능한 Wear 프로젝트: `wear_app/`
- 참고용 Kotlin 샘플 소스: `wear_sample/`
- 구조 문서: `docs/architecture.md`
- UML 원본: `docs/execution_flow.puml`
- UML 실제 이미지: `docs/execution_flow.svg`
- 순차 실행 가이드: `exection.md`

## 빠른 시작
1. Python 패키지 설치

```bash
pip install -r requirements.txt
```

2. API 서버 실행

```bash
uvicorn app.main:app --reload --port 8000
```

3. 시뮬레이터 실행(워치 없이 테스트)

```bash
python -m app.run_simulator
```

4. 결과 확인
- `GET http://127.0.0.1:8000/latest`
- `GET http://127.0.0.1:8000/series?seconds=30`

## Wear 앱 연동
- 자세한 절차: `docs/wearos_setup_guide.md`
- 코드 샘플: `wear_sample/README.md`
- Android Studio 프로젝트: `wear_app/`

## 공식 레퍼런스
- Android Health Services: https://developer.android.com/health-and-fitness/health-services
- Android Health Samples: https://github.com/android/health-samples/tree/main/health-services
- Samsung Health SDK: https://developer.samsung.com/health
