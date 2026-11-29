# 플로드(Fload) 백엔드 V4 — 핵심 코드 발췌

> ⚠️ **이 저장소는 전체 코드가 아니라 일부 코드입니다.**
> 원본은 (주)발켄모빌리티의 비공개 저장소이며, 포트폴리오 열람을 위해 **Kafka 통합 이벤트 · 헥사고날 아키텍처 · 모듈러 모놀리스 구조가 드러나는 파일만** 골라 옮겼습니다.
> 원본 Java 파일 4,479개 중 57개만 담았기 때문에 **이 저장소만으로는 빌드되지 않습니다.**

## 서비스 소개

**플로드(Fload)** 는 IoT 장비가 달린 공유 자전거 서비스입니다. 3개 지역에서 운영했고, 사용자 앱·사업주 앱·관리자 웹·현장 관리자 앱이 하나의 백엔드를 함께 썼습니다.

자전거를 빌리면 서버가 자전거 장비에 잠금 해제 명령을 보내고, 장비가 응답해야 대여가 확정됩니다. 장비 응답은 몇 초씩 늦거나 오지 않을 수 있습니다. 그래서 요청 스레드가 응답을 기다리지 않게, **명령은 Kafka로 발행하고 장비 응답은 이벤트로 받아 처리**하는 구조로 만들었습니다.

- 기간: V4 메인 서버 2025.04 ~ (본인은 2024.04 ~ 2025.12 재직, 2025.04부터 개발팀장)
- 스택: Java 21, Spring Boot 3.4.4, Spring Kafka, Redis, MySQL(JPA), MongoDB
- **여기 담은 57개 파일은 모두 본인이 처음 작성했습니다.** 일부 파일에는 팀원의 후속 수정이 들어 있습니다.

## 1. 모듈러 모놀리스 — 하나의 배포 단위, 여러 도메인 모듈

메인 서버는 하나의 Spring Boot 애플리케이션입니다. 그 안을 대여(`rental`)·결제(`payment`)·자전거(`bike`)·허브(`hub`) 등 도메인 모듈로 나눴습니다(공개 계층 `api/`를 가진 모듈만 17개). 도메인 모듈은 같은 규칙을 따릅니다.

```
{domain}/
├── api/      ← 공개 계층: 다른 모듈은 여기에 있는 Provider 인터페이스와 DTO만 볼 수 있음
└── core/     ← 내부 구현: 다른 모듈에서 참조 금지
```

예를 들어 대여 모듈은 대여 가능 여부를 검사할 때 결제 모듈의 내부 서비스를 직접 부르지 않습니다. `payment/api/CardProvider` 인터페이스만 사용합니다.

| 파일 | 역할 |
|---|---|
| `rental/api/RentalSessionProvider.java` | 대여 모듈이 다른 모듈에 공개하는 기능 목록 |
| `rental/core/.../adapter/in/provider/RentalSessionProviderAdapter.java` | 위 인터페이스 구현. 내부 유스케이스로 연결 |
| `payment/api/CardProvider.java`, `payment/core/.../CardProviderInboundAdapter.java` | 다른 모듈(결제)의 같은 패턴 |
| `rental/core/.../application/service/ProcessUserRentalPreConditionService.java` | 대여 전 검증에서 8개 모듈의 Provider를 사용하는 예 |

### 모듈 경계를 코드로 강제하기

규칙을 문서로만 두면 바쁠 때 무너집니다. 그래서 **규칙을 어기면 서버가 기동되지 않도록** `BeanPostProcessor` 검증기를 만들었습니다.

- `common/bootstrap/ProviderUseCaseRestrictionValidator.java`
  - 규칙 A: `@ProviderUseCase`(다른 모듈에 공개하는 유스케이스)는 `@ProviderInboundAdapter`에서만 주입할 수 있다.
  - 규칙 B: `@ProviderInboundAdapter`는 `@ProviderUseCase`만 주입받을 수 있다.
  - 위반하면 `IllegalStateException`을 던져 애플리케이션 시작을 막습니다.
- 계층 역할 어노테이션: `common/annotation/bean/` (`@Provider`, `@ProviderUseCase`, `@ProviderInboundAdapter`, `@UseCase`, `@Port` 등)

## 2. 헥사고날 아키텍처 — 대여 흐름 하나를 끝까지

도메인 모듈 내부(`core/`)는 포트와 어댑터 구조입니다. 이 저장소에는 **대여(rental) 흐름 한 줄기**를 처음부터 끝까지 담았습니다.

```
rental/core/rentalsession/
├── adapter/
│   ├── in/web/               ← HTTP 요청 (RentalSessionUserCommandV4Controller)
│   ├── in/integrationevent/  ← Kafka로 들어온 장비 응답
│   ├── in/provider/          ← 다른 모듈의 호출
│   ├── out/kafka/            ← Kafka 발행 (RentalSessionKafkaOutboundAdapter)
│   └── out/persistence/      ← Redis 저장 (RentalSessionPersistenceAdapter)
├── application/
│   ├── port/in/              ← 유스케이스 인터페이스 + Command
│   ├── port/out/             ← 외부로 나가는 포트 (RentalSessionKafkaPort 등)
│   ├── service/              ← 유스케이스 구현
│   └── event/                ← 커밋 후 처리하는 도메인 이벤트 핸들러
└── domain/aggregate/         ← RentalSession 어그리거트
```

애플리케이션 서비스는 `RentalSessionKafkaPort`, `CommandRentalSessionPort` 같은 **포트 인터페이스에만 의존**합니다. Kafka나 Redis를 직접 모릅니다.

## 3. Kafka 통합 이벤트 — 명령은 발행하고, 응답은 이벤트로

메인 서버 바깥에는 장비 통신(MQTT)·자전거·스케줄러·웹소켓을 맡는 서버가 따로 있습니다. 이 저장소에는 없습니다. 서버끼리는 Kafka 토픽으로 통합 이벤트를 주고받습니다.

### 대여 한 건의 흐름

```
[앱] POST /v4/users/rental-sessions/rental-request
  │
  ▼
ProcessUserRentalPreConditionService
  - 다른 모듈 Provider로 대여 조건 검증 (카드 등록, 미납, 중복 대여, 배터리, 서비스 지역 등)
  - 대기 상태 RentalSession 생성 → Redis 저장
  - BIKE_RENTAL_STARTED 발행 → scheduler 토픽 + mqtt 토픽
  - HTTP 요청은 여기서 바로 반환 (장비 응답을 기다리지 않음)
  │
  ▼  (MQTT 서버가 장비에 명령, 장비 응답 또는 스케줄러 타임아웃)
  │
main.integration.event 토픽
  │
  ▼
IntegrationKafkaInboundAdapter  →  IntegrationEventDispatcher
  - 이벤트 타입(enum)별로 @IntegrationEventHandler 메서드를 찾아 호출
  │
  ├─ BIKE_RENTAL_MID_CONDITION_SUCCEEDED → ProcessRentalMidConditionSucceededService
  │     - 좌표·반납 가능 구역·주행 제한 구역 반영, 성공 이벤트를 socket 토픽으로 발행
  │
  └─ BIKE_RENTAL_MID_CONDITION_FAILED    → ProcessRentalMidConditionFailureService
        - 보안 잠금 명령 발행, 세션 삭제, 실패 메시지 발행, 운영자 알림
```

| 파일 | 볼 부분 |
|---|---|
| `common/integration/integrationevent/EIntegrationEventType.java` | 서버 간 이벤트 목록. 주석에 보내는 쪽·받는 쪽 서버가 적혀 있음 |
| `common/integration/integrationevent/IntegrationEvent.java` | 모든 이벤트의 공통 형식 (타입 + payload) |
| `common/bootstrap/IntegrationEventDispatcher.java` | 기동 시 핸들러를 `EnumMap`에 등록, 같은 타입 핸들러가 2개면 기동 실패 |
| `common/config/kafka/KafkaConfig.java` | 컨슈머 그룹, 10초 지난 메시지를 버리는 TTL 필터, 에러 핸들러 |
| `rental/core/.../adapter/out/kafka/RentalSessionKafkaOutboundAdapter.java` | 토픽별 발행. 앱(socket)으로 가는 이벤트는 계정 ID를 키로 발행 |
| `rental/core/.../adapter/in/integrationevent/RentalSessionIntegrationEventInboundAdapter.java` | 이벤트 → 유스케이스 연결 |
| `common/annotation/bean/AsyncTransactionalEventListener.java` | 트랜잭션 커밋 후 비동기로 처리하는 모듈 내부 이벤트 |

## 발췌하면서 바꾼 것

- `RentalSessionIntegrationEventInboundAdapter.java`에서 **이전 버전(deprecated) 유스케이스를 함께 호출하던 코드와 주석만 지웠습니다.** 나머지 파일은 원본 그대로입니다.
- 설정 파일(`application*.yml`), 빌드·배포 스크립트, 테스트, 다른 서버 코드는 넣지 않았습니다. 접속 정보와 비밀값은 하나도 포함되어 있지 않습니다.
- 다른 모듈의 DTO와 공통 유틸 등 import 대상 상당수가 빠져 있습니다.

## 권리

코드의 권리는 원 회사에 있으며, 포트폴리오 열람 목적으로만 공개합니다.
