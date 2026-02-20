INSERT INTO tseaims01 (msg, msgctnt, treatmatrctnt) VALUES('RECEAIIRP130', '채널({1})별 GUID({2})가 중복이 발생하였습니다. ', 'GUID중복오류');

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