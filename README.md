<h1 align="center">⏰ 모닝보카 (Morning Voca)</h1>

<p align="center">
  <b>영단어를 맞혀야만 꺼지는 알람.</b><br>
  잠금화면 위로 알람이 강제로 뜨고, 정해진 개수의 단어 문제를 풀어야 해제되는 안드로이드 앱
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Room" src="https://img.shields.io/badge/Room-2.6-3DDC84?logo=android&logoColor=white">
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-26-informational">
  <a href="https://github.com/daybreak717/Morning_Voca/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/daybreak717/Morning_Voca?label=APK&color=00B4D8"></a>
</p>

<p align="center">
  <img src="docs/screenshots/alarm-ring.png" width="210" alt="알람 해제 퀴즈">
  <img src="docs/screenshots/home.png" width="210" alt="홈">
  <img src="docs/screenshots/learn.png" width="210" alt="학습">
  <img src="docs/screenshots/test.png" width="210" alt="테스트">
</p>

## 왜 만들었나

아침 알람을 끄고 다시 자는 문제와 영단어 암기를 한 번에 해결하려고 만들었습니다.
알람을 끄려면 단어 뜻을 맞혀야 하므로, 일어나면서 자연스럽게 단어를 외우게 됩니다.

## 다운로드

[**Releases에서 APK 받기**](https://github.com/daybreak717/Morning_Voca/releases/latest) (Android 8.0 이상)

설치 후 첫 실행에서 안내되는 **정확한 알람**, **전체화면 알림** 권한을 허용해야 잠금화면 위로 알람이 울립니다. "출처를 알 수 없는 앱 설치"를 허용해야 할 수 있습니다.

## 주요 기능

| 기능 | 설명 |
|---|---|
| **알람 해제 퀴즈** | 알람이 울리면 3지선다 문제가 나오고, 정답을 골라야만 다음 문제로 넘어갑니다. 오답이면 같은 문제를 다시 풉니다. 설정한 개수를 모두 맞히면 알람이 꺼집니다. |
| **잠금화면 위 전체화면 알람** | 화면이 꺼져 있거나 잠겨 있어도 알람 화면이 자동으로 켜집니다. 요일 반복, 풀어야 할 문제 수를 알람마다 설정합니다. |
| **단어 학습** | 기본 TOEIC 단어 + 직접 추가한 단어. 수정/삭제, 즐겨찾기, 전체 / 단어만 / 뜻만 보기(탭하여 확인)를 지원합니다. |
| **단어 테스트** | 품사를 고르고 뜻을 직접 입력합니다. 오타나 어미 차이는 인정하는 퍼지 채점이며, 뜻을 `부지런한, 근면한`처럼 쉼표로 여러 개 등록하면 그중 하나만 맞아도 정답입니다. |
| **오답 복습** | 테스트 결과를 보여주고 틀린 단어만 모아 다시 테스트할 수 있습니다. 홈에는 가장 최근에 틀린 단어가 표시됩니다. |
| **홈 대시보드** | 시험일 D-day, 총 단어 수, 정답률, 연속 학습일. |
| **권한 온보딩** | 시스템 팝업이 없는 특수 권한 2개를 설정 화면으로 안내하고, 설정에서 돌아오면 상태를 자동으로 다시 확인합니다. |

완전 오프라인으로 동작하며 서버 통신이나 개인정보 수집이 없습니다.

<p align="center">
  <img src="docs/screenshots/onboarding.png" width="210" alt="권한 온보딩">
  <img src="docs/screenshots/test-result.png" width="210" alt="테스트 결과">
  <img src="docs/screenshots/alarms.png" width="210" alt="알람 목록">
</p>
<p align="center"><sub>권한 온보딩 · 테스트 결과(오답 복습) · 알람 목록</sub></p>

## 알람이 동작하는 방식

```mermaid
flowchart LR
    A["AlarmManager<br/>setExactAndAllowWhileIdle"] --> B[AlarmReceiver]
    B --> C["전체화면 알림<br/>+ AlarmRingActivity"]
    C --> D{정답?}
    D -- 오답 --> C
    D -- 정답 --> E{남은 문제?}
    E -- 있음 --> C
    E -- 없음 --> F[알람 해제 · 다음 알람 재예약]
```

## 기술 스택

| 영역 | 사용 기술 |
|---|---|
| 언어 / UI | Kotlin, Jetpack Compose (Material 3), Navigation Compose |
| 데이터 | Room (Flow 기반 반응형 쿼리), KSP |
| 알람 | AlarmManager 정확한 알람, BroadcastReceiver, 부팅 후 재등록 |
| 잠금화면 | Full-screen intent 알림, `setShowWhenLocked` / `setTurnScreenOn` |
| 빌드 | Gradle 버전 카탈로그, R8 난독화 + 리소스 축소, 릴리스 서명 |
| 테스트 | JUnit 단위 테스트 (채점 로직) |

## 프로젝트 구조

```
app/src/main/java/com/morningvoca/app/
├── alarm/    AlarmScheduler · AlarmReceiver · BootReceiver · AlarmRingActivity
├── data/     Room Entity / DAO / Repository, 기본 TOEIC 단어
├── domain/   AnswerGrader(채점) · DayMatcher · DateUtils
└── ui/       Home / Learn / Test / Alarm / Settings 화면, Onboarding, Theme
```

## 구현하면서 해결한 문제

- **전체화면 알림 권한 (Android 14+)**: 매니페스트 권한만으로는 부족하고 사용자가 설정에서 따로 켜야 하며 시스템 팝업도 없습니다. 권한을 허용하지 않으면 알람이 조용히 일반 알림으로 바뀌는 문제를, 첫 실행 온보딩 화면과 `canUseFullScreenIntent()` 상태 확인으로 해결했습니다.
- **"알람이 알림으로만 뜬다"는 현상의 원인 확인**: 화면이 켜져 있고 사용 중이면 전체화면 알림이 자동 실행되지 않고 일반 알림으로만 표시되는 것이 Android의 정상 동작임을 확인했습니다. 화면이 꺼지거나 잠겼을 때만 강제로 알람 화면이 뜹니다.
- **Doze 모드 대응**: 정확한 시각에 울리도록 `setExactAndAllowWhileIdle`을 사용하고, 재부팅 후에는 `BootReceiver`로 알람을 다시 등록합니다.
- **한국어 뜻 채점**: 어미(하다/한/는 등)를 제거한 어간 비교와 부분 일치로 근접 답안을 인정하고, 쉼표로 구분한 여러 정답을 허용합니다. 단위 테스트로 검증했습니다.
- **릴리스 빌드 검증**: R8 난독화·리소스 축소를 적용한 서명된 릴리스 APK에서 단어 추가/삭제, 테스트, 잠금 상태 알람 발화와 해제까지 확인했습니다. 삼성 실기기와 에뮬레이터에서 잠금화면 알람 동작을 검증했습니다.

## 빌드

```bash
./gradlew assembleDebug        # 디버그 APK
./gradlew testDebugUnitTest    # 단위 테스트
./gradlew assembleRelease      # 서명된 릴리스 APK (아래 keystore.properties 필요)
```

릴리스 서명은 저장소 루트의 `keystore.properties`를 사용하며, 이 파일과 키스토어는 저장소에 포함되지 않습니다.

```properties
storeFile=C:\\path\\to\\release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## 앞으로 할 일

- LLM 기반 의미 채점(동의어 인정). 공개 배포 시 API 키 노출을 막으려면 서버리스 프록시가 필요하고 비용이 발생해, v1에서는 로컬 채점으로 범위를 제한했습니다.
- Google Play 등록
