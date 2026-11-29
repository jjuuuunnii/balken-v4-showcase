# 플로드(Fload) 백엔드 V4 — 핵심 코드 발췌 (5개 서버 모노레포)

> ⚠️ **이 저장소는 전체 코드가 아니라 일부 코드입니다.**
> 원본은 (주)발켄모빌리티의 서버별 비공개 저장소 5개입니다. 포트폴리오 열람을 위해 **Kafka 통합 이벤트 · 헥사고날 아키텍처 · 모듈러 모놀리스 구조가 드러나는 파일만** 골라 한 저장소에 모았습니다.
> 원본 Java 파일 약 5,000개 중 178개만 담았기 때문에 **이 저장소만으로는 빌드되지 않습니다.**

## 서비스 소개

**플로드(Fload)** 는 IoT 장비가 달린 공유 자전거 서비스입니다. 3개 지역에서 운영했고, 사용자 앱·사업주 앱·관리자 웹·현장 관리자 앱이 같은 백엔드를 썼습니다.

자전거를 빌리면 서버가 장비에 잠금 해제 명령을 보내고, 장비가 응답해야 대여가 확정됩니다. 장비 응답은 늦거나 오지 않을 수 있습니다. 그래서 **요청 스레드가 장비 응답을 기다리지 않게**, 명령은 Kafka로 발행하고 응답은 이벤트로 받아 처리하도록 서버를 역할별로 나눴습니다.

- 기간: V4 메인 서버 2025.04 ~, 주변 서버 2025.04 ~ 2026.01 (본인은 2024.04 ~ 2025.12 재직, 2025.04부터 개발팀장. 퇴사 후 2026.03까지 리뉴얼 마무리에 참여)
- 스택: Java 21, Spring Boot 3.4~3.5, Spring Kafka, Spring Integration MQTT, Quartz, WebSocket, Redis, MySQL
- **여기 담은 178개 파일은 모두 본인이 처음 작성했습니다.** 일부 파일에는 팀원의 후속 수정이 들어 있습니다.

## 저장소 구성

| 폴더 | 서버 | 하는 일 | 입력 토픽 | 파일 |
|---|---|---|---|---|
| `main-server/` | 메인 | 앱·웹 API, 대여·결제 등 비즈니스 로직 (모듈러 모놀리스) | `main.integration.event` | 57 |
| `mqtt-server/` | MQTT | 장비와 Kafka 사이의 관문. 명령은 장비로, 장비 메시지는 Kafka로 | `mqtt.integration.event` | 25 |
| `bike-server/` | 자전거 | 장비 원본 메시지를 해석해 의미 있는 이벤트로 바꿈 | `bike.integration.event` | 30 |
| `scheduler-server/` | 스케줄러 | 장비 무응답 타임아웃, 대여 중 주기 작업 (Quartz) | `scheduler.integration.event` | 32 |
| `socket-server/` | 소켓 | 처리 결과를 앱에 실시간 전달 (WebSocket) | `socket.integration.event` | 34 |

**서버마다 자기 입력 토픽 하나만 구독합니다.** 다른 서버에 일을 맡길 때는 그 서버의 토픽에 통합 이벤트를 발행합니다. 이벤트는 모든 서버가 같은 형식(`IntegrationEvent` = 이벤트 타입 + payload)을 씁니다. 받는 쪽은 `IntegrationEventDispatcher`가 이벤트 타입별 `@IntegrationEventHandler` 메서드를 찾아 호출합니다.

## 대여 한 건이 다섯 서버를 지나가는 흐름

```
[앱] POST /v4/users/rental-sessions/rental-request
  │
  ▼ main-server  ProcessUserRentalPreConditionService
  │   - 다른 도메인 모듈의 Provider로 대여 조건 검증 (카드, 미납, 중복 대여, 배터리 등)
  │   - 대기 상태 RentalSession을 Redis에 저장
  │   - BIKE_RENTAL_STARTED 발행 → mqtt 토픽 + scheduler 토픽
  │   - HTTP 요청은 여기서 바로 반환 (장비 응답을 기다리지 않음)
  │
  ├──▶ mqtt-server  BikeMessageIntegrationEventInboundAdapter → PublishUnlockService
  │        → BikeMessageMqttAdapter: 장비에 잠금 해제 명령 발행 (MQTT)
  │
  └──▶ scheduler-server  RegisterRentalMidConditionFailureService
           → 10초 뒤 실행할 "대여 실패" 작업을 Quartz에 등록 (JobTimeConstants)

  (장비가 잠금 해제 후 응답)
  │
  ▼ mqtt-server  BikeMessageMqttInboundAdapter
  │   - 장비 메시지를 받아 원본을 저장하고 bike 토픽으로 전달
  │
  ▼ bike-server  DefaultEventRouter
  │   - 메시지의 명령 번호로 팩토리를 골라 RentalEvent 생성 (BikeMessageEventFactoryRegistry)
  │   - ConfirmRentalMidConditionService: 성공이면 BIKE_RENTAL_MID_CONDITION_SUCCEEDED → main 토픽
  │
  ▼ main-server  ProcessRentalMidConditionSucceededService
  │   - 좌표·반납 가능 구역·주행 제한 구역 반영
  │   - RENTAL_SUCCEEDED 발행 → scheduler 토픽 + socket 토픽
  │
  ├──▶ scheduler-server  HandleRentalSucceededService
  │        - 등록해 둔 "대여 실패" 작업 취소, 사용자 대여면 위치 요청·요금 계산 주기 작업 등록
  │
  └──▶ socket-server  HandleRentalSucceededService
           - 해당 사용자의 WebSocket 연결로 "대여 성공" 전송

  (10초 안에 장비 응답이 없으면)
  scheduler-server  HandleRentalMidConditionFailureService
      → BIKE_RENTAL_MID_CONDITION_FAILED → main 토픽
  main-server  ProcessRentalMidConditionFailureService
      → 보안 잠금 명령, 세션 삭제, 앱에 실패 메시지, 운영자 알림
```

## 서버별로 볼 부분

### main-server — 모듈러 모놀리스 + 헥사고날

메인 서버는 하나의 Spring Boot 애플리케이션입니다. 그 안을 대여(`rental`)·결제(`payment`)·자전거(`bike`)·허브(`hub`) 등 도메인 모듈로 나눴습니다(공개 계층 `api/`를 가진 모듈만 17개).

```
{domain}/
├── api/      ← 공개 계층: 다른 모듈은 여기에 있는 Provider 인터페이스와 DTO만 볼 수 있음
└── core/     ← 내부 구현 (헥사고날): adapter/in · adapter/out · application/port · application/service · domain
```

| 파일 | 볼 부분 |
|---|---|
| `rental/api/RentalSessionProvider.java` | 대여 모듈이 다른 모듈에 공개하는 기능 |
| `payment/api/CardProvider.java` | 다른 모듈(결제)의 같은 패턴 |
| `rental/core/.../service/ProcessUserRentalPreConditionService.java` | 대여 전 검증에서 8개 모듈의 Provider를 사용 |
| `common/bootstrap/ProviderUseCaseRestrictionValidator.java` | **모듈 경계를 어기면 서버가 기동되지 않게** 막는 `BeanPostProcessor` 검증기 |
| `rental/core/.../adapter/out/kafka/RentalSessionKafkaOutboundAdapter.java` | 토픽별 발행. 앱(socket)으로 가는 이벤트는 계정 ID를 키로 발행 |
| `common/bootstrap/IntegrationEventDispatcher.java` | 기동 시 핸들러를 `EnumMap`에 등록, 같은 타입 핸들러가 2개면 기동 실패 |
| `common/config/kafka/KafkaConfig.java` | 10초 지난 메시지를 버리는 TTL 필터, 에러 핸들러 |
| `common/annotation/bean/AsyncTransactionalEventListener.java` | 트랜잭션 커밋 후 비동기로 처리하는 모듈 내부 이벤트 |

검증기 규칙은 두 가지입니다. ① 다른 모듈에 공개하는 유스케이스(`@ProviderUseCase`)는 `@ProviderInboundAdapter`에서만 주입할 수 있다. ② `@ProviderInboundAdapter`는 `@ProviderUseCase`만 주입받을 수 있다.

### mqtt-server — 장비와 Kafka 사이의 관문

| 파일 | 볼 부분 |
|---|---|
| `bikemessage/adapter/in/integrationevent/BikeMessageIntegrationEventInboundAdapter.java` | 여러 이벤트(일반 대여·업무용 대여·재배치 대여 등)를 하나의 "잠금 해제" 유스케이스로 연결 |
| `bikemessage/adapter/out/persistence/BikeMessageMqttAdapter.java` | 장비별로 MQTT 명령 발행 |
| `bikemessage/adapter/in/mqtt/BikeMessageMqttInboundAdapter.java` | 장비 메시지 구독, 처리 실패 시 운영자 알림 |
| `common/config/mqtt/MqttClientFactoryConfig.java` | MQTT 클라이언트 설정 (접속 정보는 설정값으로만 주입) |

### bike-server — 장비 메시지 해석

| 파일 | 볼 부분 |
|---|---|
| `mqttrouter/application/router/DefaultEventRouter.java` | 명령 번호 → 이벤트 타입 → 팩토리 선택. 이전 좌표·배터리 조회는 필요할 때 한 번만 하도록 지연 로딩 |
| `mqttrouter/application/router/BikeMessageEventFactoryRegistry.java` | 팩토리 빈 목록을 이벤트 타입별 맵으로 등록 |
| `mqttrouter/application/factory/RentalEventFactory.java` | 대여 응답 메시지 → `RentalEvent` |
| `telemetry/application/service/ConfirmRentalMidConditionService.java` | 성공이면 main 토픽으로 결과 발행 |

### scheduler-server — 장비 무응답 타임아웃

| 파일 | 볼 부분 |
|---|---|
| `rentalsession/adapter/out/job/RentalSessionJobAdapter.java` | 자전거 ID로 Quartz 작업을 등록·취소 |
| `rentalsession/application/service/HandleRentalMidConditionFailureService.java` | 10초 뒤 실행되면 실패 이벤트 발행 |
| `rentalsession/application/service/HandleRentalSucceededService.java` | 성공 이벤트가 오면 실패 작업 취소, 대여 중 주기 작업 등록 |
| `common/config/quartz/QuartzConfig.java` | DB 기반 클러스터 모드 Quartz (`isClustered=true`) |

### socket-server — 앱 실시간 전달

| 파일 | 볼 부분 |
|---|---|
| `common/config/kafka/KafkaConfig.java` | **인스턴스마다 다른 컨슈머 그룹**(`socket-server-{인스턴스 ID}`) → 모든 소켓 인스턴스가 같은 메시지를 받음 |
| `websocket/adapter/out/persistence/CompositeWebSocketConnectionPort.java` | 연결은 인스턴스 메모리에, 자전거↔계정 매핑은 Redis에도 기록 |
| `websocket/application/service/LinkBikeToSessionService.java` | 대여 요청 시점에 사용자 연결과 자전거를 묶음 |
| `websocket/application/service/HandleRentalSucceededService.java` | 해당 사용자 연결이 이 인스턴스에 있으면 성공 메시지 전송 |

## 발췌하면서 바꾼 것·뺀 것

- `main-server`의 `RentalSessionIntegrationEventInboundAdapter.java`에서 **이전 버전(deprecated) 유스케이스를 함께 호출하던 코드와 주석만 지웠습니다.** 나머지 파일은 원본 그대로입니다. 메인 서버 외 4개 서버는 각 저장소의 `dev` 브랜치 커밋 기준입니다.
- **장비 통신 프로토콜**(명령 번호 표 `EMqttCommandType`, 장비 명령 문자열 `BikeCommandUtil`, MQTT 메시지 필드 상수 `MqttConstants`)은 실제 기기 제어에 쓰일 수 있어 넣지 않았습니다.
- 인증(JWT) 처리 코드, 설정 파일(`application*.yml`), 빌드·배포 스크립트, 테스트는 넣지 않았습니다. 접속 정보와 비밀값은 하나도 포함되어 있지 않습니다.
- 위 이유로 import 대상 상당수가 빠져 있습니다.

## 권리

코드의 권리는 원 회사에 있으며, 포트폴리오 열람 목적으로만 공개합니다.
