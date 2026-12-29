# 뚝딱 (Tukk-Tak) — Backend

소상공인을 위한 AI 웹사이트 제작 서비스 **뚝딱**의 백엔드 서버입니다.

가게 이름, 업종, 분위기 같은 정보를 입력하면 AI가 사이트 초안을 만들고, 사장님은 이를 다듬어 원하는 링크로 배포할 수 있습니다. 현재는 한식, 카페·디저트, 분식, 양식, 술집 등 음식점 업종을 중심으로 지원합니다.
<br>
<br>

## 주요 기능

| 영역 | 내용 |
| --- | --- |
| AI 초안 | 가게 정보로 테마와 블록 구성을 비동기 생성, 완료·실패 시 알림 |
| 사이트 | 사이트 저장·수정·삭제, 이미지 업로드 |
| 배포 | 링크명(slug) 중복 확인, 배포·재배포·취소, 로그인 없는 공개 조회 |
| 구독·결제 | 토스페이먼츠·카카오페이 결제, 플랜별 한도, 만료 처리와 사전 알림 |
| 회원·인증 | 이메일 인증 가입, 구글 로그인, 비밀번호 재설정, 탈퇴, 국세청 API 사업자 인증 |
| 커뮤니티 | 게시글, 댓글·대댓글, 좋아요, 북마크, 실시간 댓글(SSE) |
| 알림 | SSE 실시간 알림, 읽음 처리, 7일 보관 |
| 관리자 | 회원, 결제, 배포, 사업자 인증, AI 사용량 조회 |
<br>

### 플랜

| | FREE | BASIC | PREMIUM |
| --- | --- | --- | --- |
| 월 가격 | 무료 | 9,900원 | 19,900원 |
| AI 초안 생성 | 총 1회 | 월 3회 | 월 7회 |
| 사이트 저장 | 3개 | 5개 | 10개 |
| 동시 배포 | 불가 | 1개 | 3개 |

배포하려면 유료 플랜과 사업자 인증이 모두 필요합니다. 한도와 가격은 `PlanLimits`, `PlanPrice`에서 관리합니다.
<br>
<br>
<br>

## 기술 스택

- **언어·프레임워크**: Java 17, Spring Boot 4.0.8, Spring Security, Spring Data JPA
- **데이터**: MySQL 8.0, MongoDB 7, Redis, Flyway
- **외부 연동**: Google Gemini, 토스페이먼츠, 카카오페이, 국세청 사업자등록정보 API, Google 로그인, Gmail SMTP
- **인프라**: AWS EC2, S3, CloudFront, GitHub Actions
- **모니터링·테스트**: Actuator, Prometheus, Grafana, JUnit 5, k6
<br>

### 저장소별 역할

| 저장소 | 저장하는 데이터 |
| --- | --- |
| MySQL | 회원, 구독, 결제, 사이트 기본 정보, 배포 이력, 커뮤니티, 알림 |
| MongoDB | 사이트 편집본(`site_content`), 발행본(`published_site`), AI 초안(`ai_draft`) |
| Redis | Refresh Token, 로그아웃 블랙리스트, 이메일 인증번호, 결제 대기 주문과 락 |

블록마다 구조가 다른 사이트 본문은 MongoDB에, 관계와 정합성이 중요한 데이터는 MySQL에 둡니다.

<br>
<br>

## 핵심 동작

### AI 초안 생성

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    participant W as 비동기 작업
    participant G as Gemini

    C->>S: POST /site/ai/generate
    S->>S: 사용 횟수 차감, 초안 저장(PENDING)
    S-->>C: 202 Accepted (draftId)
    S->>W: 커밋 후 이벤트 전달
    W->>G: 초안 생성 요청 (최대 3회 시도)
    G-->>W: 테마 + 블록 JSON
    W->>W: 색 대비·이미지 자리 보정, 형식 검증
    W-->>C: 완료 또는 실패 알림 (SSE)
    C->>S: GET /site/ai/{draftId}
```

- 생성에 실패하면 차감한 횟수를 되돌립니다.
- 8분 넘게 `PENDING`인 초안은 스케줄러가 실패로 처리합니다.
<br>
<br>

### 결제 승인

- 결제 금액은 클라이언트 값이 아니라 서버가 계산해 둔 주문을 기준으로 검증합니다.
- 회원 단위 Redis 락으로 중복 승인을 막습니다.
- PG 승인 후 DB 반영에 실패하면 PG에 취소를 요청합니다.
- 토스 웹훅은 본문을 그대로 믿지 않고 PG에서 결제 상태를 다시 조회합니다.
<br>
<br>

### 배포

- 편집본과 발행본을 분리해, 저장만 한 수정 사항은 공개 화면에 나타나지 않습니다.
- MySQL 트랜잭션이 커밋되지 않으면 MongoDB 발행본을 이전 상태로 복원합니다.
- 구독 변경으로 한도를 넘으면 나중에 배포한 사이트부터 내립니다.
<br>
<br>

## 프로젝트 구조

도메인별로 패키지를 나누고, 각 도메인을 네 계층으로 구성했습니다.

```text
src/main/java/com/ohgiraffer/tukk_tak/tukk_tak
├── admin          # 관리자
├── auth           # 가입, 로그인, 비밀번호, 탈퇴
├── community      # 게시글, 댓글, 좋아요, 북마크
├── deployment     # 배포, 공개 사이트 조회
├── faq
├── member         # 회원 정보, 사업자 인증
├── notification   # 알림
├── payment        # 결제
├── site           # 사이트, AI 초안
├── subscription   # 구독, 플랜 한도
└── global         # 공통 설정, 보안, 응답, S3

{도메인}
├── presentation     # 컨트롤러, 요청·응답 DTO
├── application      # 유스케이스, 서비스, 포트
├── domain           # 도메인 모델, 리포지토리 인터페이스, 예외
└── infrastructure   # DB·외부 API 구현, 스케줄러, 리스너
```

그 외 주요 경로:

| 경로 | 내용 |
| --- | --- |
| `src/main/resources/db/migration` | Flyway 마이그레이션 |
| `src/main/resources/ai/guide` | AI 프롬프트에 쓰는 가이드 문서 |
| `monitoring` | Prometheus, Grafana 설정 |
| `k6` | 부하 테스트 스크립트 |
<br>
<br>

## 로컬 실행

### 1. 준비

JDK 17과 Docker가 필요합니다.

```bash
git clone https://github.com/Tukk-Tak/Tukk-Tak_BE.git
cd Tukk-Tak_BE
```
<br>

### 2. 데이터베이스 실행

```bash
docker compose up -d
docker run -d --name tukktak-redis -p 6379:6379 redis:7
```

`docker-compose.yml`에는 MySQL과 MongoDB만 있어 Redis는 따로 실행합니다. 테이블은 서버가 시작될 때 Flyway가 만듭니다.

<br>
<br>

### 3. 환경변수 설정

아래 값은 기본값이 없어 반드시 설정해야 합니다.

| 변수 | 설명 |
| --- | --- |
| `JWT_SECRET` | JWT 서명 키 (32바이트 이상) |
| `AI_API_KEY` | Gemini API 키 |
| `TOSS_SECRET_KEY` | 토스페이먼츠 시크릿 키 |
| `KAKAOPAY_SECRET_KEY` | 카카오페이 시크릿 키 |
| `KAKAOPAY_APPROVAL_URL` | 결제 성공 시 돌아올 프론트 주소 |
| `KAKAOPAY_CANCEL_URL` | 결제 취소 시 돌아올 프론트 주소 |
| `KAKAOPAY_FAIL_URL` | 결제 실패 시 돌아올 프론트 주소 |

로컬에서는 다음 두 값도 바꿔야 합니다.

| 변수 | 값 | 이유 |
| --- | --- | --- |
| `REDIS_SSL` | `false` | 기본값이 `true`라 로컬 Redis에 연결되지 않음 |
| `COOKIE_SECURE` | `false` | HTTP 환경에서 Refresh Token 쿠키를 쓰기 위함 |

<details>
<summary>선택 환경변수</summary>

| 변수 | 설명 |
| --- | --- |
| `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DATABASE`, `MYSQL_USERNAME`, `MYSQL_PASSWORD` | MySQL 접속 정보 (기본값은 Docker Compose 설정과 동일) |
| `MONGODB_URI` | MongoDB 접속 URI (기본값은 Docker Compose 설정과 동일) |
| `REDIS_HOST`, `REDIS_PORT` | Redis 접속 정보 |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | 인증 메일 발송 계정 |
| `NTS_SERVICE_KEY` | 국세청 사업자등록정보 API 키 |
| `GOOGLE_CLIENT_ID` | 구글 로그인 클라이언트 ID |
| `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` | S3 이미지 업로드용 자격 증명 |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | 설정하면 최초 실행 시 관리자 계정 생성 |
| `CORS_ALLOWED_ORIGINS` | 허용할 프론트 주소 (쉼표로 구분) |
| `COOKIE_DOMAIN` | Refresh Token 쿠키 도메인 |
| `DEPLOYMENT_PUBLIC_BASE_URL` | 배포된 사이트의 공개 주소 앞부분 |
| `GRAFANA_URL_TEMPLATE` | Grafana 주소 템플릿 |

</details>

`.env` 파일은 자동으로 읽히지 않습니다. IDE 실행 설정에 등록하거나 셸 환경변수로 넣어 주세요. `.env`는 커밋하지 않습니다.

<br>
<br>

### 4. 서버 실행

```bash
./gradlew bootRun
```

Windows PowerShell에서는 `.\gradlew.bat bootRun`을 사용합니다.

- API: `http://localhost:8080`
- 헬스 체크: `http://localhost:8081/actuator/health`
<br>
<br>

## API 개요

| 경로 | 기능 | 인증 |
| --- | --- | --- |
| `/auth` | 가입, 로그인, 토큰 재발급, 비밀번호 재설정 | 불필요 (로그아웃 제외) |
| `/members/me` | 내 정보, 사업자 인증, 비밀번호 변경, 탈퇴 | 필요 |
| `/site` | 사이트 관리, 이미지 업로드, AI 초안 | 필요 |
| `/deployments` | 링크명 확인, 배포, 배포 취소 | 필요 |
| `/deployments/public` | 배포된 사이트 조회 | 불필요 |
| `/subscriptions/me` | 내 구독 조회 | 필요 |
| `/payments` | 결제 준비, 승인, 내역 | 필요 (토스 웹훅 제외) |
| `/post` | 게시글, 댓글, 좋아요, 북마크 | 목록·상세·댓글 조회만 불필요 |
| `/notification` | 알림 조회, SSE 연결 | 필요 |
| `/faq/answer` | FAQ 답변 | 불필요 |
| `/admin` | 관리자 기능 | `ADMIN` 권한 |

인증이 필요한 요청에는 `Authorization: Bearer {accessToken}` 헤더를 보냅니다. 성공 응답은 다음 형식을 따릅니다.

```json
{
  "timestamp": "2026-12-29T12:00:00",
  "status": 200,
  "code": "...",
  "message": "...",
  "data": {}
}
```
<br>
<br>

## 테스트

```bash
# 전체 테스트 (DB 실행과 환경변수 설정 필요)
./gradlew test

# AI 초안 품질 평가 (실제 Gemini API를 호출하므로 사용량이 발생)
AI_EVAL=true AI_API_KEY=... ./gradlew test --tests '*AiDraftEvalTest'

# 사이트 저장 동시 요청 50건
cd k6 && k6 run -e TOKEN={accessToken} save-load.js
```

AI 평가 결과는 `build/ai-eval-{모델명}`에 저장됩니다. 이미 결과 파일이 있는 입력은 건너뜁니다.

<br>
<br>

## 배포와 모니터링

`deployment` 브랜치에 push하면 GitHub Actions가 JAR을 빌드해 EC2에 올리고 서비스를 재시작합니다. 서비스가 정상 기동하지 않으면 이전 JAR로 되돌립니다.

모니터링 도구는 별도로 실행합니다. 먼저 `monitoring/prometheus.yml`의 수집 대상 주소를 환경에 맞게 바꿔 주세요.

```bash
cd monitoring
docker compose up -d
```

Grafana(`http://localhost:3000`)에서 AI 초안 성공률, 생성 시간, 토큰 사용량, 스레드풀 상태를 볼 수 있습니다.

<br>
<br>

## 협업 방식

- 기본 브랜치는 `develop`이며, 기능은 `feature/*` 브랜치에서 작업한 뒤 PR로 합칩니다.
- 커밋 메시지는 `[FEATURE]`, `[UPDATE]`, `[BUG]` 같은 말머리로 시작합니다.
- 이슈와 PR은 `.github`의 템플릿을 사용하고, CodeRabbit으로 코드 리뷰를 보조합니다.
