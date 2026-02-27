# MCI GUID 중복 체크 기능

## 1. 목적

본 문서는 MCI에 채널 별로 GUID 중복이 발생할경우 DB 로깅을 통해서 체크하는 기능정의를 목적으로 합니다.

## 2. 기능 설명

- **체크 방식**: DB를 통해서 중복 체크를 함.
  - DuplicationGuidLog 를 통해서 채널별 GUID를 저장함 (weekday를 통해서 7개의 서브테이블 존재)
  - 중복 발생할 경우 DuplicatoinGuidData 를 통해서 원데이터 저장


```sql
-- DROP TABLE duplication_guid_log;
-- 중복 체크 테이블 
CREATE TABLE mci.duplication_guid_log (
                                            weekday int4 NULL,
                                            channel_code varchar(3) NOT null,
                                            guid varchar(500) NOT NULL,
                                            recv_datetime varchar(17) NOT NULL,
                                            instance_name varchar(300) NOT NULL,
                                            eaisvcname varchar(30) NULL,
                                            CONSTRAINT duplication_guid_log_pkey PRIMARY KEY (weekday,channel_code, guid)
)
PARTITION BY LIST (weekday);

COMMENT ON COLUMN mci.duplication_guid_log.weekday IS '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';
COMMENT ON COLUMN mci.duplication_guid_log.channel_code IS '채널코드';
COMMENT ON COLUMN mci.duplication_guid_log.guid IS '트랜잭션 별 Unique ID';
COMMENT ON COLUMN mci.duplication_guid_log.recv_datetime IS '메시지수신일시';
COMMENT ON COLUMN mci.duplication_guid_log.instance_name IS '인스턴스명';
COMMENT ON COLUMN mci.duplication_guid_log.eaisvcname IS '서비스명';


-- 요일별 파티션 생성
CREATE TABLE mci.duplication_guid_log_1 PARTITION OF mci.duplication_guid_log FOR VALUES IN (1);
CREATE TABLE mci.duplication_guid_log_2 PARTITION OF mci.duplication_guid_log FOR VALUES IN (2);
CREATE TABLE mci.duplication_guid_log_3 PARTITION OF mci.duplication_guid_log FOR VALUES IN (3);
CREATE TABLE mci.duplication_guid_log_4 PARTITION OF mci.duplication_guid_log FOR VALUES IN (4);
CREATE TABLE mci.duplication_guid_log_5 PARTITION OF mci.duplication_guid_log FOR VALUES IN (5);
CREATE TABLE mci.duplication_guid_log_6 PARTITION OF mci.duplication_guid_log FOR VALUES IN (6);
CREATE TABLE mci.duplication_guid_log_7 PARTITION OF mci.duplication_guid_log FOR VALUES IN (7);



-- DROP TABLE duplication_guid_data;
-- 중복 log 테이블 
CREATE TABLE mci.duplication_guid_data ( recv_datetime varchar(17) NOT NULL,
                                            uuid varchar(300) NOT null,
                                            channel_code varchar(3) NOT null,
                                            guid varchar(500) NOT NULL,
                                            instance_name varchar(300) NOT NULL,
                                            eaisvcname varchar(30) null,
                                            biz_data text null,
                                            CONSTRAINT duplication_guid_data_pkey PRIMARY KEY (recv_datetime, uuid)
);


COMMENT ON COLUMN mci.duplication_guid_data.recv_datetime IS '메시지수신일시';
COMMENT ON COLUMN mci.duplication_guid_data.uuid IS 'uuid';
COMMENT ON COLUMN mci.duplication_guid_data.channel_code IS '채널코드';
COMMENT ON COLUMN mci.duplication_guid_data.guid IS '트랜잭션 별 Unique ID';
COMMENT ON COLUMN mci.duplication_guid_data.instance_name IS '인스턴스명';
COMMENT ON COLUMN mci.duplication_guid_data.eaisvcname IS '서비스명';
COMMENT ON COLUMN mci.duplication_guid_data.biz_data IS '업무데이터';
```

## 3. 주요 기능 및 작업 목록

### 3.1. 데이터베이스 스키마 설계 및 생성

- `duplication_guid_log,duplication_guid_data ` 테이블 생성
- 각 필드에 대한 데이터 타입 및 제약 조건 정의

### 3.2. 에러코드 등록
```sql
INSERT INTO tseaims01 (msg, msgctnt, treatmatrctnt) VALUES('RECEAIIRP130', '채널({1})별 GUID({2})가 중복이 발생하였습니다. ', 'GUID중복오류');
```

### 3.3. 제어 프라퍼티값 등록
- 제어 프라퍼티값 `DUPLICATION_GUID`
  - key값(채널)이 있을경우 `DUPLICATION_GUID_LOG` 테이블에 저장 

### 4.2. 제약조건

- MCI 요청 거래에 대해서만 동작하도록되어 있음
- requestProcess.java 발췌
```java
		// 채널분류코드별로 GUID 중복체크
		if (eaiServerManager.isMCI() && STDMessageKeys.SEND_RECV_CD_SEND.equals(mapper.getSendRecvDivision(standardMessage))) {
			Properties duplicationProp = PropManager.getInstance().getProperties("DUPLICATION_GUID");
			if (duplicationProp != null && !duplicationProp.isEmpty()) {
				String channelTypeCd = mapper.getChannelDetailCd(standardMessage);// 채널세부분류코드 3자리
				if (StringUtils.isNotBlank(channelTypeCd)) {
					if (duplicationProp.containsKey(channelTypeCd)) {
						// 중복체크
						boolean isDup = false;
						try {
							DuplicationGuidLogUtil.insert(guid, channelTypeCd, vo, orgMessage);
						} catch (Exception e) {
							isDup = true;
						}
						if (isDup) {
							vo.setRspErrorCode("RECEAIIRP120");
							vo.setRspErrorMsg(
									ExceptionUtil.make(vo.getRspErrorCode(), new String[] { channelTypeCd, guid }));
							vo.setErrTypeCode(InboundErrorKeys.IN_UNKNOWN);
							if (logger.isError())
								logger.error(vo.getRspErrorMsg());
							logUnknownMessage(vo, orgMessage);
							getInboundErrorResponse(prop, standardMessage, mapper, vo.getRspErrorCode(), vo.getRspErrorMsg(), inboundCharset);
						}
					}
				}
			}
		}
```
