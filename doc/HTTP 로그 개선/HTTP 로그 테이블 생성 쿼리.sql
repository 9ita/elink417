-- DROP TABLE fep.http_adapter_extra_log;
-- 부모 테이블 정의
CREATE TABLE fep.http_adapter_extra_log (
                                            weekday int4 NULL,
                                            guid varchar(500) NOT NULL,
                                            service_process_number int4 NOT NULL,
                                            adapter_group_name varchar(500) NOT NULL,
                                            adapter_name varchar(500) NULL,
                                            http_method varchar(100) NULL,
                                            url varchar(2000) NULL,
                                            http_status int4 NULL,
                                            CONSTRAINT http_adapter_extra_log_pkey PRIMARY KEY (weekday, guid, service_process_number)
) PARTITION BY LIST (weekday);

COMMENT ON COLUMN fep.http_adapter_extra_log.weekday IS '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';
COMMENT ON COLUMN fep.http_adapter_extra_log.guid IS '트랜잭션 별 Unique ID';
COMMENT ON COLUMN fep.http_adapter_extra_log.service_process_number IS '서비스 처리 번호 (100/200/300/400...)';
COMMENT ON COLUMN fep.http_adapter_extra_log.adapter_group_name IS '어댑터 그룹 명';
COMMENT ON COLUMN fep.http_adapter_extra_log.adapter_name IS '어댑터 명';
COMMENT ON COLUMN fep.http_adapter_extra_log.http_method IS '요청 혹은 응답 Method';
COMMENT ON COLUMN fep.http_adapter_extra_log.url IS '요청 혹은 응답 URL';
COMMENT ON COLUMN fep.http_adapter_extra_log.http_status IS 'HTTP 상태 코드';

-- 요일별 파티션 생성
CREATE TABLE fep.http_adapter_extra_log_1 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (1);
CREATE TABLE fep.http_adapter_extra_log_2 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (2);
CREATE TABLE fep.http_adapter_extra_log_3 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (3);
CREATE TABLE fep.http_adapter_extra_log_4 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (4);
CREATE TABLE fep.http_adapter_extra_log_5 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (5);
CREATE TABLE fep.http_adapter_extra_log_6 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (6);
CREATE TABLE fep.http_adapter_extra_log_7 PARTITION OF fep.http_adapter_extra_log FOR VALUES IN (7);

-- DROP TABLE fep.http_adapter_extra_header;
-- 부모 테이블 정의
CREATE TABLE fep.http_adapter_extra_header (
                                               weekday int4 NULL,
                                               guid varchar(500) NOT NULL,
                                               "name" varchar(500) NOT NULL,
                                               service_process_number int4 NOT NULL,
                                               value varchar(500) NOT NULL,
                                               CONSTRAINT http_adapter_extra_header_pkey PRIMARY KEY (weekday, guid, name, service_process_number)
) PARTITION BY LIST (weekday);


COMMENT ON COLUMN fep.http_adapter_extra_header.weekday IS '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';
COMMENT ON COLUMN fep.http_adapter_extra_header.guid IS '트랜잭션 별 Unique ID';
COMMENT ON COLUMN fep.http_adapter_extra_header."name" IS '헤더 이름';
COMMENT ON COLUMN fep.http_adapter_extra_header.service_process_number IS '서비스 처리 번호 (100/200/300/400...)';
COMMENT ON COLUMN fep.http_adapter_extra_header.value IS '헤더 값';

-- 요일별 파티션 생성
CREATE TABLE fep.http_adapter_extra_header_1 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (1);
CREATE TABLE fep.http_adapter_extra_header_2 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (2);
CREATE TABLE fep.http_adapter_extra_header_3 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (3);
CREATE TABLE fep.http_adapter_extra_header_4 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (4);
CREATE TABLE fep.http_adapter_extra_header_5 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (5);
CREATE TABLE fep.http_adapter_extra_header_6 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (6);
CREATE TABLE fep.http_adapter_extra_header_7 PARTITION OF fep.http_adapter_extra_header FOR VALUES IN (7);

