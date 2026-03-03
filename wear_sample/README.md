# Wear OS 샘플 코드 (Kotlin)

이 폴더는 **Health Services `MeasureClient`로 심박수 수집** 후 Python 브리지로 **HTTP/WS 전송**하는 샘플 코드입니다.

## 포함 기능
- `MeasureClient` 기반 `HEART_RATE_BPM` 수집
- 전송 방식 2종
  - HTTP: `POST /ingest`
  - WebSocket: `/ws/hr`
- Compose for Wear UI
  - 현재 BPM 카드
  - 연결 상태
  - 최근 데이터 미니 차트(Canvas)

## Android 의존성 (app 모듈)
아래를 기존 `build.gradle.kts`에 맞춰 추가하세요.

```kotlin
implementation("androidx.wear.compose:compose-material:1.4.1")
implementation("androidx.wear.compose:compose-foundation:1.4.1")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
implementation("androidx.health:health-services-client:1.1.0-alpha05")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
```

## 권한
`AndroidManifest.xml`에 다음 권한/서비스를 앱 정책에 맞춰 선언하세요.

```xml
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.INTERNET" />
```

실기기/타겟 SDK 정책에 따라 런타임 권한(`BODY_SENSORS`, 필요 시 `BODY_SENSORS_BACKGROUND`)을 요청해야 합니다.

## 서버 주소
- 에뮬레이터에서 호스트 머신 접근 시 환경에 따라 `10.0.2.2` 또는 로컬 IP를 사용합니다.
- 기본 예시: `http://10.0.2.2:8000` / `ws://10.0.2.2:8000/ws/hr`
