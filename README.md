# 모닝보카 (Morning Voca)

영단어를 맞혀야만 꺼지는 **알람 + 영단어 암기** 안드로이드 앱입니다.
잠금화면 위로 알람이 강제로 뜨고, 정해진 개수의 단어 문제를 풀어야 알람이 해제됩니다.

| 홈 | 학습 | 테스트 | 알람 해제 |
|---|---|---|---|
| ![home](docs/screenshots/home.png) | ![learn](docs/screenshots/learn.png) | ![test](docs/screenshots/test.png) | ![alarm](docs/screenshots/alarm-ring.png) |

## 주요 기능

- **알람 해제 퀴즈**: 알람이 울리면 3지선다 문제가 나오고, 정답을 골라야만 다음 문제로 넘어가며 모든 문제를 맞히면 알람이 꺼집니다.
- **잠금화면 위 전체화면 알람**: 화면이 꺼져 있거나 잠겨 있어도 알람 화면이 자동으로 켜집니다.
- **단어 학습**: 기본 TOEIC 단어 + 직접 추가한 단어. 수정/삭제, 즐겨찾기, 전체/단어만/뜻만 보기(탭하여 확인)를 지원합니다.
- **단어 테스트**: 품사 선택 + 뜻 입력. 오타나 어미 차이는 인정하는 퍼지 채점이며, 뜻을 `부지런한, 근면한`처럼 쉼표로 여러 개 등록하면 그중 하나만 맞아도 정답입니다. 틀린 단어만 모아 다시 테스트할 수 있습니다.
- **홈 대시보드**: 시험일 D-day, 총 단어 수, 정답률, 연속 학습일, 최근 틀린 단어.
- **첫 실행 권한 안내**: 시스템 팝업이 없는 특수 권한 2개(정확한 알람, 전체화면 알림)를 설정 화면으로 안내하고, 설정에서 돌아오면 자동으로 상태를 다시 확인합니다.
- 완전 오프라인 동작 (서버 통신 없음, 수집하는 개인정보 없음).

## 기술 스택

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- Room (Flow 기반 반응형 쿼리)
- AlarmManager `setExactAndAllowWhileIdle`, BroadcastReceiver (알람 수신 / 부팅 후 재등록)
- Full-screen intent 알림 + `setShowWhenLocked` / `setTurnScreenOn`
- R8 난독화/리소스 축소를 적용한 서명된 릴리스 빌드

## 구현하면서 해결한 문제

- **전체화면 알림 권한(Android 14+)**: 매니페스트 권한만으로는 부족하고 사용자가 설정에서 따로 켜야 합니다. 팝업이 없어서 온보딩 화면을 만들고 `canUseFullScreenIntent()`로 상태를 확인합니다.
- **Android의 전체화면 알림 동작**: 화면이 켜져 있고 사용 중이면 자동으로 뜨지 않고 일반 알림으로만 표시되는 것이 정상 동작임을 확인했습니다. 잠금/꺼짐 상태에서만 강제로 알람 화면이 뜹니다.
- **Doze 대응**: 정확한 시각에 울리도록 `setExactAndAllowWhileIdle`을 사용하고, 부팅 후에는 `BootReceiver`로 알람을 다시 등록합니다.
- **채점 로직**: 한국어 어미를 제거한 어간 비교와 부분 일치로 근접 답안을 인정합니다 (단위 테스트 포함).

## 빌드

Android Studio에서 프로젝트를 열고 실행하거나, 터미널에서 다음을 실행합니다.

```bash
./gradlew assembleDebug        # 디버그 APK
./gradlew testDebugUnitTest    # 단위 테스트
```

릴리스 빌드는 저장소 루트에 `keystore.properties`(아래 형식)를 두면 서명됩니다. 이 파일과 키스토어는 저장소에 포함되지 않습니다.

```properties
storeFile=C:\\path\\to\\release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

```bash
./gradlew assembleRelease
```

## 설치 (APK)

[Releases](../../releases)에서 APK를 받아 설치합니다. "출처를 알 수 없는 앱 설치"를 허용해야 할 수 있습니다.
알람이 정상적으로 울리려면 앱 첫 실행 시 안내되는 **정확한 알람**과 **전체화면 알림** 권한을 허용해 주세요. 일부 제조사(삼성 등)에서는 배터리 최적화 제한을 해제하는 것이 좋습니다.

## 앞으로 할 일

- LLM 기반 의미 채점(동의어 인정). 공개 배포 시 API 키 노출을 막기 위해 서버리스 프록시가 필요해 v1에서는 제외했습니다.
- Google Play 등록
