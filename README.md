# ScreenKiller for Kotlin

Android 기기에서 화면 위에 표시되는 잠금 버튼을 통해 빠르게 화면을 잠글 수 있는 유틸리티입니다. Kotlin과 Jetpack Compose로 Android 시스템 서비스 및 권한 처리 방식을 실습한 프로젝트입니다.

## 기술 스택

- Kotlin, Jetpack Compose, Material 3
- Android SDK 36 (최소 API 24, target API 36)
- Gradle Kotlin DSL, Java 17
- AccessibilityService, Foreground Service, 앱 설정 저장

## 주요 기능

- 화면 위에 이동 가능한 오버레이 버튼을 표시합니다.
- 버튼을 눌러 Android 접근성 서비스의 화면 잠금 기능을 요청합니다.
- 오버레이 시작 및 중지, 부팅 후 자동 실행 여부를 설정합니다.
- 기기 버전에 따른 오버레이·접근성·알림 권한을 안내합니다.
- 포그라운드 서비스 알림으로 오버레이 실행 상태를 표시합니다.

## 주요 구성

| 구성 | 역할 |
| --- | --- |
| `SettingActivity` | 오버레이 및 권한 설정 화면 |
| `OverlayService` | 화면 위 이동 가능한 잠금 핸들 |
| `LockAccessibilityService` | 화면 잠금 동작 실행 |
| `LockManager` | 화면 잠금 실행 방식 관리 |
| `BootReceiver` | 부팅 이벤트 처리 |
| `PermissionHelper` | 시스템 권한 확인 |

## 실행 방법

1. Android Studio에서 저장소를 열고 Gradle Sync를 실행합니다.
2. 지원되는 에뮬레이터 또는 실제 Android 기기로 앱을 실행합니다.
3. 앱 설정 화면의 안내를 따라 오버레이 권한과 접근성 서비스 사용 권한을 허용합니다.
4. 필요한 경우 알림 권한을 설정한 후 오버레이를 시작합니다.

## 진행 상태

개인 Android 개발 프로젝트입니다. 기기와 Android 버전에 따라 권한 및 시스템 동작이 달라질 수 있어 다양한 기기 환경에서 검증하는 작업을 계속 진행할 예정입니다.

