# API G/W 아웃바운드 OAUTH 인증 요청 설정 관리 개선 작업

## 1. 목적

본 문서는 기존 JSON 프로퍼티 기반으로 관리되던 OAuth 인증 설정을 데이터베이스 기반의 관리 시스템으로 마이그레이션하기 위한 작업 계획 및 기능정의를 목적으로 합니다. 이 마이그레이션은 보안 강화, 관리 효율성 증대, 및 확장성 향상을 목표로 합니다.

## 2. 현재 시스템 설명

- **인증 설정 저장 방식**: 인증 설정이 JSON 파일 내의 프로퍼티 형태로 관리됨.
- 인증 정보 항목
  - `url`: 토큰 발급 URL
  - `client_id`: 클라이언트 ID
  - `client_secret`: 클라이언트 시크릿
  - `scope`: 요청 범위
  - `grant_type`: 인증 방식, 현재는 "client_credentials"만 사용

## 3. 마이그레이션 후 시스템 설명

- **인증 설정 저장 방식**: 데이터베이스 내의 `outbound_oauth_credential` 테이블을 통해 관리.
- 테이블 구조
  - `adapter_id`: 어댑터 식별자
  - `grant_type`: 인증 방식, 현재는 "client_credentials"만 사용
  - `url`: 토큰발급 거래 URL
  - `client_id`: 클라이언트 ID
  - `client_secret`: 클라이언트 시크릿
  - `scope`: 요청 범위
  - `redirect_uri`: 리다이렉션 URI (사용하지 않을 경우 null 처리)
  - `interval_sec`: 갱신주기 (단위:초, 기본값:86400)
  - `useYn`: 사용 여부
  - `created_at`: 생성 날짜와 시간
  - `updated_at`: 최종 업데이트 날짜와 시간
- 테이블 생성 쿼리(Postgresql)

```sql
CREATE TABLE outbound_oauth_credential (
  adapter_group_name varchar(255) NOT NULL, -- 대상 어댑터 그룹 명
  grant_type varchar(255) NOT NULL, -- 인증 방식. 현재 "client_credentials"만 사용
  url varchar(1000) NOT NULL, -- 토큰발급 거래 URL
  client_id varchar(255) NOT NULL, -- 클라이언트 ID. OAuth 인증 시 사용
  client_secret varchar(255) NOT NULL, -- 클라이언트 시크릿. OAuth 인증 시 사용
  "scope" varchar(255) NULL, -- 요청 범위. 특정 API 접근 권한을 제어
  redirect_uri varchar(255) NULL DEFAULT NULL, -- 리다이렉션 URI. OAuth 인증 후 리디렉션되는 URI. 사용하지 않을 경우 NULL 처리
  interval_sec int4 NULL DEFAULT 86400, -- 갱신주기 (단위:초, 기본값:86400)
  use_yn varchar(1) NOT NULL DEFAULT 'Y', -- 사용 여부. (Y:사용, N:미사용)
  created_at timestamptz NULL DEFAULT CURRENT_TIMESTAMP, -- 생성 날짜와 시간. 레코드가 생성된 시간
  updated_at timestamptz NULL DEFAULT CURRENT_TIMESTAMP, -- 최종 업데이트 날짜와 시간. 레코드가 마지막으로 업데이트된 시간
  CONSTRAINT outbound_oauth_credential_pkey PRIMARY KEY (adapter_group_name)
);
COMMENT ON TABLE outbound_oauth_credential IS 'OAuth 인증 정보를 저장하는 테이블';

-- Column comments

COMMENT ON COLUMN outbound_oauth_credential.adapter_group_name IS '대상 어댑터 그룹 명';
COMMENT ON COLUMN outbound_oauth_credential.grant_type IS '인증 방식. 현재 "client_credentials"만 사용';
COMMENT ON COLUMN outbound_oauth_credential.url IS '토큰발급 거래 URL';
COMMENT ON COLUMN outbound_oauth_credential.client_id IS '클라이언트 ID. OAuth 인증 시 사용';
COMMENT ON COLUMN outbound_oauth_credential.client_secret IS '클라이언트 시크릿. OAuth 인증 시 사용';
COMMENT ON COLUMN outbound_oauth_credential."scope" IS '요청 범위. 특정 API 접근 권한을 제어';
COMMENT ON COLUMN outbound_oauth_credential.redirect_uri IS '리다이렉션 URI. OAuth 인증 후 리디렉션되는 URI. 사용하지 않을 경우 NULL 처리';
COMMENT ON COLUMN outbound_oauth_credential.interval_sec IS '갱신주기 (단위:초, 기본값:86400)';
COMMENT ON COLUMN outbound_oauth_credential.use_yn IS '사용 여부. (Y:사용, N:미사용)';
COMMENT ON COLUMN outbound_oauth_credential.created_at IS '생성 날짜와 시간. 레코드가 생성된 시간';
COMMENT ON COLUMN outbound_oauth_credential.updated_at IS '최종 업데이트 날짜와 시간. 레코드가 마지막으로 업데이트된 시간';
```

## 4. 주요 기능 및 작업 목록

### 4.1. 데이터베이스 스키마 설계 및 생성

- `outbound_oauth_credential` 테이블 생성
- 각 필드에 대한 데이터 타입 및 제약 조건 정의

### 4.2. 애플리케이션 코드 변경

- JSON 파일을 읽는 로직에서 데이터베이스를 조회하는 로직으로 변경
- 인증 정보 관련 코드를 데이터베이스 연동 코드로 대체
- 필요에 따라 인증 정보 조회를 위한 API 또는 서비스 레이어(OutboundOAuthCredentialManager  구현
- EMS "아웃바운드 인증 요청 정보" 설정 화면 구현
- 실시간 반영 커맨드 구현
- 인증정보 중 민감정보 암/복호화 처리 구현

### 4.4. 보안 및 암호화 적용

- `client_secret` 및 기타 민감 정보는 데이터베이스에 저장하기 전 암호화 처리

## 5. 환경 설정 마이그레이션
### 5.1 라이프 사이클 수정 
* 변경 전: com.openbanking.eai.common.token.AccessTokenManager
* 변경 후: com.eactive.eai.common.authoutbound.AccessTokenManagerByDB
### 5.2 코드 변경 및 어댑터 수정
* 대상 항목: 공통코드 > HTTP_CLIENT_TOKEN_ISSUANCE_CLASS
* 변경 전: com.openbanking.eai.common.token.client.impl.HttpClientAccessTokenServiceForKFTC
* 변경 후: com.eactive.eai.authoutbound.client.impl.HttpClientAccessTokenServiceWithParam

## 6. TODO
- 실시간 반영 커맨드 구현
- 인증정보 중 민감정보 암/복호화 처리 구현