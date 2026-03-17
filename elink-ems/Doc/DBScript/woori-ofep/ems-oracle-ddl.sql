
    create table audit_log (
       id number(19,0) not null,
        command varchar2(255 char),
        last_modified_date timestamp,
        log_type varchar2(255 char),
        log_type_text varchar2(255 char),
        message varchar2(255 char),
        modified_month number(19,0),
        parameters varchar2(4000 char),
        remote_address varchar2(255 char),
        system_code varchar2(255 char),
        user_id varchar2(255 char),
        primary key (id)
    );

    comment on table audit_log is
        'Audit 정보';

    create table hibernate_sequences (
       sequence_name varchar2(255 char) not null,
        next_val number(19,0),
        primary key (sequence_name)
    );

    create table tseairm01 (
       menuId varchar2(40 char) not null,
        appCode varchar2(3 char) not null,
        appPath varchar2(100 char),
        displayYn varchar2(1 char) not null,
        menuImage varchar2(50 char),
        menuName varchar2(200 char) not null,
        menuUrl varchar2(4000 char) not null,
        parentMenuId varchar2(40 char),
        sortOrder number(10,0) not null,
        useYn varchar2(1 char) not null,
        primary key (menuId)
    );

    comment on table tseairm01 is
        '메뉴 관리';

    comment on column tseairm01.menuId is
        '메뉴 ID';

    comment on column tseairm01.appCode is
        '메뉴코드';

    comment on column tseairm01.appPath is
        '데이터 경로';

    comment on column tseairm01.displayYn is
        '출력 여부';

    comment on column tseairm01.menuImage is
        '메뉴 IMG';

    comment on column tseairm01.menuName is
        '메뉴명';

    comment on column tseairm01.menuUrl is
        '메뉴URL';

    comment on column tseairm01.parentMenuId is
        '상위 메뉴 ID';

    comment on column tseairm01.sortOrder is
        '정렬 순서';

    comment on column tseairm01.useYn is
        '사용여부';

    create table tseairm02 (
       userid varchar2(20 char) not null,
        cphnno varchar2(40 char),
        dvsnname varchar2(80 char),
        eaigroupcodstcd varchar2(3 char),
        emad varchar2(100 char),
        intnloutsrcdsticname varchar2(128 char),
        jobclcd varchar2(3 char),
        jobtlname varchar2(200 char),
        lastamndyms varchar2(14 char),
        lastloginip varchar2(50 char),
        lastloginyms varchar2(14 char),
        ofctelno varchar2(40 char),
        pafiarinfobrncd varchar2(6 char),
        password varchar2(40 char) not null,
        roleidnfiname varchar2(40 char),
        secondmentbrncd varchar2(6 char),
        secondmentendt varchar2(8 char),
        secondmentstdt varchar2(8 char),
        spotprxyempid varchar2(7 char),
        spotprxyname varchar2(80 char),
        teamname varchar2(200 char),
        username varchar2(80 char) not null,
        primary key (userid)
    );

    comment on table tseairm02 is
        '사용자 정보';

    comment on column tseairm02.userid is
        '사용자ID';

    comment on column tseairm02.cphnno is
        '휴대폰 번호';

    comment on column tseairm02.dvsnname is
        '부서명';

    comment on column tseairm02.eaigroupcodstcd is
        '그룹 코드';

    comment on column tseairm02.emad is
        '이메일 주소';

    comment on column tseairm02.intnloutsrcdsticname is
        '내외근 구분명';

    comment on column tseairm02.jobclcd is
        '직급 코드';

    comment on column tseairm02.jobtlname is
        '직위 이름';

    comment on column tseairm02.lastamndyms is
        '최종 수정 일시';

    comment on column tseairm02.lastloginip is
        '최종 로그인 IP';

    comment on column tseairm02.lastloginyms is
        '최종 로그인 일시';

    comment on column tseairm02.ofctelno is
        '사무실 전화번호';

    comment on column tseairm02.pafiarinfobrncd is
        '지점 코드';

    comment on column tseairm02.password is
        '비밀번호';

    comment on column tseairm02.roleidnfiname is
        '역할 ID 및 이름';

    comment on column tseairm02.secondmentbrncd is
        '파견 지점 코드';

    comment on column tseairm02.secondmentendt is
        '파견 종료일';

    comment on column tseairm02.secondmentstdt is
        '파견 시작일';

    comment on column tseairm02.spotprxyempid is
        '대리인 직원 ID';

    comment on column tseairm02.spotprxyname is
        '대리인 이름';

    comment on column tseairm02.teamname is
        '팀명';

    comment on column tseairm02.username is
        '사용자 이름';

    create table tseairm03 (
       menuId varchar2(40 char) not null,
        roleId varchar2(40 char) not null,
        serviceType varchar2(40 char) not null,
        auth varchar2(1 char) not null,
        primary key (menuId, roleId, serviceType)
    );

    comment on table tseairm03 is
        '역할별 메뉴 권한';

    comment on column tseairm03.menuId is
        '메뉴ID';

    comment on column tseairm03.roleId is
        '역할ID';

    comment on column tseairm03.serviceType is
        '표현 서비스타입';

    comment on column tseairm03.auth is
        '권한';

    create table tseairm04 (
       roleId varchar2(40 char) not null,
        userId varchar2(20 char) not null,
        primary key (roleId, userId)
    );

    comment on table tseairm04 is
        'user role';

    comment on column tseairm04.roleId is
        '역할ID';

    comment on column tseairm04.userId is
        '사용자ID';

    create table tseairm05 (
       roleId varchar2(40 char) not null,
        menuId varchar2(40 char) not null,
        roleDesc varchar2(400 char) not null,
        roleName varchar2(100 char) not null,
        useYn varchar2(1 char) not null,
        primary key (roleId)
    );

    comment on table tseairm05 is
        '역할 관리';

    comment on column tseairm05.roleId is
        '역할ID';

    comment on column tseairm05.menuId is
        '메뉴ID';

    comment on column tseairm05.roleDesc is
        '역할권한설명';

    comment on column tseairm05.roleName is
        '역할명';

    comment on column tseairm05.useYn is
        '사용여부';

    create table tseairm07 (
       useServiceType varchar2(8 char) not null,
        userId varchar2(20 char) not null,
        primary key (useServiceType, userId)
    );

    comment on table tseairm07 is
        '사용자 서비스타입';

    comment on column tseairm07.useServiceType is
        '사용자 서비스타입';

    comment on column tseairm07.userId is
        '사용자ID';

    create table tseairm20 (
       uuid varchar2(255 char) not null,
        endDate varchar2(255 char),
        instanceName varchar2(255 char),
        jobName varchar2(255 char),
        startDate varchar2(255 char),
        status varchar2(255 char),
        primary key (uuid)
    );

    comment on table tseairm20 is
        '스케쥴러 Job 실행 History';

    create table TSEAIRM21 (
       JOBNAME varchar2(255 char) not null,
        CHKSTATUS varchar2(255 char),
        CRONEXP varchar2(255 char),
        INSTANCENAME varchar2(255 char),
        JOBCLASSNAME varchar2(255 char),
        JOBDESC varchar2(255 char),
        USEYN varchar2(255 char),
        primary key (JOBNAME)
    );

    comment on table TSEAIRM21 is
        '스케쥴러 Job 정보';

    create table TSEAIRM22 (
       DATAKEY varchar2(255 char) not null,
        JOBNAME varchar2(255 char) not null,
        DATAVALUE varchar2(255 char),
        primary key (DATAKEY, JOBNAME)
    );

    create table tseairm23 (
       prptyGroupName varchar2(50 char) not null,
        prptyGroupDesc varchar2(200 char) not null,
        primary key (prptyGroupName)
    );

    comment on table tseairm23 is
        '모니터링 프라퍼티 그룹';

    comment on column tseairm23.prptyGroupName is
        '프라퍼티그룹명';

    comment on column tseairm23.prptyGroupDesc is
        '프라퍼티 그룹설명';

    create table tseairm24 (
       prptyGroupName varchar2(50 char) not null,
        prptyName varchar2(100 char) not null,
        prpty2Val varchar2(1000 char) not null,
        prptyDesc varchar2(500 char),
        primary key (prptyGroupName, prptyName)
    );

    comment on table tseairm24 is
        '모니터링 프라퍼티';

    comment on column tseairm24.prptyGroupName is
        '프라퍼티그룹명';

    comment on column tseairm24.prptyName is
        '프라퍼티명';

    comment on column tseairm24.prpty2Val is
        '프라퍼티값';

    comment on column tseairm24.prptyDesc is
        '프라퍼티설명';

    CREATE TABLE TSEAIRM26 (
        MSGDPSTHMS      VARCHAR2(17)    NOT NULL,   -- 배포수신시각 (PK)
        EAISVCNAME      VARCHAR2(30)    NOT NULL,   -- 인터페이스 ID (PK)
        VERINFO         VARCHAR2(5),                -- 버전정보 (HE01 연동)
        ACTIONTYPE      VARCHAR2(1),                -- 액션유형 (U:업로드, D:삭제)
        DEPLOYID        VARCHAR2(10),               -- 배포자 ID
        CONTENT         CLOB,                       -- 원본 데이터
        RESULTCD        VARCHAR2(10),               -- 처리결과코드
        RESULTMSG       VARCHAR2(500),              -- 처리결과메시지
        CONSTRAINT PK_TSEAIRM26 PRIMARY KEY (MSGDPSTHMS, EAISVCNAME)
    );

    comment on table TSEAIRM26 is
        'EIMS 배포 이력';

    comment on column TSEAIRM26.MSGDPSTHMS is
        '배포수신시각';

    comment on column TSEAIRM26.EAISVCNAME is
        '인터페이스 ID';

    comment on column TSEAIRM26.VERINFO is
        '버전정보';

    comment on column TSEAIRM26.ACTIONTYPE is
        '액션유형 (U:업로드, D:삭제)';

    comment on column TSEAIRM26.DEPLOYID is
        '배포자 ID';

    comment on column TSEAIRM26.CONTENT is
        '원본 데이터';

    comment on column TSEAIRM26.RESULTCD is
        '처리결과코드';

    comment on column TSEAIRM26.RESULTMSG is
        '처리결과메시지';

    CREATE INDEX IDX_TSEAIRM26_01 ON TSEAIRM26 (EAISVCNAME);
    CREATE INDEX IDX_TSEAIRM26_02 ON TSEAIRM26 (ACTIONTYPE, MSGDPSTHMS);

    create table tseairm27 (
       codeGroup varchar2(50 char) not null,
        description varchar2(1000 char) not null,
        primary key (codeGroup)
    );

    comment on table tseairm27 is
        'monitoring 코드 그룹';

    comment on column tseairm27.codeGroup is
        '코드 그룹';

    comment on column tseairm27.description is
        '그룹 설명';

    create table tseairm28 (
       code varchar2(50 char) not null,
        codeGroup varchar2(50 char) not null,
        codeName varchar2(100 char) not null,
        createBy varchar2(8 char) not null,
        createOn varchar2(14 char) not null,
        ext1 varchar2(50 char),
        ext2 varchar2(50 char),
        ext3 varchar2(50 char),
        ext4 varchar2(50 char),
        ext5 varchar2(50 char),
        parentCode varchar2(50 char),
        parentCodeGroup varchar2(50 char),
        seq number(10,0) not null,
        updateBy varchar2(8 char) not null,
        updateOn varchar2(14 char) not null,
        useYn varchar2(1 char) not null,
        primary key (code, codeGroup)
    );

    comment on table tseairm28 is
        'monitoring 코드';

    comment on column tseairm28.code is
        '코드';

    comment on column tseairm28.codeGroup is
        '코드 그룹';

    comment on column tseairm28.codeName is
        '코드명';

    comment on column tseairm28.createBy is
        '생성자';

    comment on column tseairm28.createOn is
        '생성 일시';

    comment on column tseairm28.ext1 is
        'extra 1';

    comment on column tseairm28.ext2 is
        'extra 2';

    comment on column tseairm28.ext3 is
        'extra 3';

    comment on column tseairm28.ext4 is
        'extra 4';

    comment on column tseairm28.ext5 is
        'extra 5';

    comment on column tseairm28.parentCode is
        '상위 코드';

    comment on column tseairm28.parentCodeGroup is
        '상위 코드 그룹';

    comment on column tseairm28.seq is
        '정렬순서';

    comment on column tseairm28.updateBy is
        '수정자';

    comment on column tseairm28.updateOn is
        '수정 일시';

    comment on column tseairm28.useYn is
        '사용여부';

    create table tseairm32 (
       eaibzwkdstcd varchar2(4 char) not null,
        apcode varchar2(4 char),
        primary key (eaibzwkdstcd)
    );

    comment on table tseairm32 is
        '업무코드 전환';

    comment on column tseairm32.eaibzwkdstcd is
        'EAI 업무구분코드';

    comment on column tseairm32.apcode is
        '어플리케이션 코드';

    create table tseairm35 (
       codename varchar2(10 char) not null,
        datadstcd varchar2(10 char) not null,
        servicetype varchar2(10 char) not null,
        nodename varchar2(40 char),
        queuename varchar2(40 char),
        primary key (codename, datadstcd, servicetype)
    );

    comment on table tseairm35 is
        '체널별환경정보';

    comment on column tseairm35.codename is
        '코드명';

    comment on column tseairm35.datadstcd is
        '데이터구분코드';

    comment on column tseairm35.servicetype is
        '서비스종류';

    comment on column tseairm35.nodename is
        '노드명';

    comment on column tseairm35.queuename is
        '큐명';

    create table tseairm37 (
       guid varchar2(40 char) not null,
        appl_cd varchar2(4 char),
        deploy_end_time varchar2(14 char),
        deploy_id varchar2(8 char),
        deploy_time varchar2(14 char),
        error_msg varchar2(2000 char),
        rollback_yn varchar2(1 char),
        service_type varchar2(8 char),
        success_yn varchar2(1 char),
        primary key (guid)
    );

    comment on table tseairm37 is
        'CMLOG기본';

    comment on column tseairm37.guid is
        'GUID';

    comment on column tseairm37.appl_cd is
        '업무구분코드';

    comment on column tseairm37.deploy_end_time is
        '반영종료시간';

    comment on column tseairm37.deploy_id is
        '반영ID';

    comment on column tseairm37.deploy_time is
        '반영시간';

    comment on column tseairm37.error_msg is
        '오류메시지';

    comment on column tseairm37.rollback_yn is
        '롤백여부';

    comment on column tseairm37.service_type is
        '서비스타입';

    comment on column tseairm37.success_yn is
        '성공여부';

    create table tseairm38 (
       guid varchar2(40 char) not null,
        resource_name varchar2(4 char) not null,
        resource_path varchar2(8 char) not null,
        resource_content varchar2(8 char),
        primary key (guid, resource_name, resource_path)
    );

    comment on table tseairm38 is
        'CMLOG상세';

    comment on column tseairm38.guid is
        'GUID';

    comment on column tseairm38.resource_name is
        '리소스파일명';

    comment on column tseairm38.resource_path is
        '리소스경로';

    comment on column tseairm38.resource_content is
        '리소스내용';
        
create index idx_system_code_last_modified_date on audit_log (system_code, last_modified_date);

    alter table tseairm38 
       add constraint UK_1otju1mhw6t606b469p2yw39h unique (guid);

    
-- ems.qrtz_calendars
CREATE TABLE qrtz_calendars (
   sched_name varchar2(120) NOT NULL,
   calendar_name varchar2(200) NOT NULL,
   calendar blob NOT NULL,
   CONSTRAINT qrtz_calendars_pkey PRIMARY KEY (sched_name, calendar_name)
);

-- ems.qrtz_fired_triggers
CREATE TABLE qrtz_fired_triggers (
   sched_name varchar2(120) NOT NULL,
   entry_id varchar2(95) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   instance_name varchar2(200) NOT NULL,
   fired_time number(19) NOT NULL,
   sched_time number(19) NOT NULL,
   priority number(10) NOT NULL,
   state varchar2(16) NOT NULL,
   job_name varchar2(200),
   job_group varchar2(200),
   is_nonconcurrent number(1),
   requests_recovery number(1),
   CONSTRAINT qrtz_fired_triggers_pkey PRIMARY KEY (sched_name, entry_id)
);

CREATE INDEX idx_qrtz_ft_inst_job_req_rcvry ON qrtz_fired_triggers (sched_name, instance_name, requests_recovery);
CREATE INDEX idx_qrtz_ft_j_g ON qrtz_fired_triggers (sched_name, job_name, job_group);
CREATE INDEX idx_qrtz_ft_jg ON qrtz_fired_triggers (sched_name, job_group);
CREATE INDEX idx_qrtz_ft_t_g ON qrtz_fired_triggers (sched_name, trigger_name, trigger_group);
CREATE INDEX idx_qrtz_ft_tg ON qrtz_fired_triggers (sched_name, trigger_group);
CREATE INDEX idx_qrtz_ft_trig_inst_name ON qrtz_fired_triggers (sched_name, instance_name);

-- ems.qrtz_job_details
CREATE TABLE qrtz_job_details (
   sched_name varchar2(120) NOT NULL,
   job_name varchar2(200) NOT NULL,
   job_group varchar2(200) NOT NULL,
   description varchar2(250),
   job_class_name varchar2(250) NOT NULL,
   is_durable number(1) NOT NULL,
   is_nonconcurrent number(1) NOT NULL,
   is_update_data number(1) NOT NULL,
   requests_recovery number(1) NOT NULL,
   job_data blob,
   CONSTRAINT qrtz_job_details_pkey PRIMARY KEY (sched_name, job_name, job_group)
);

CREATE INDEX idx_qrtz_j_grp ON qrtz_job_details (sched_name, job_group);
CREATE INDEX idx_qrtz_j_req_recovery ON qrtz_job_details (sched_name, requests_recovery);

-- ems.qrtz_locks
CREATE TABLE qrtz_locks (
   sched_name varchar2(120) NOT NULL,
   lock_name varchar2(40) NOT NULL,
   CONSTRAINT qrtz_locks_pkey PRIMARY KEY (sched_name, lock_name)
);

-- ems.qrtz_paused_trigger_grps
CREATE TABLE qrtz_paused_trigger_grps (
   sched_name varchar2(120) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   CONSTRAINT qrtz_paused_trigger_grps_pkey PRIMARY KEY (sched_name, trigger_group)
);

-- ems.qrtz_scheduler_state
CREATE TABLE qrtz_scheduler_state (
   sched_name varchar2(120) NOT NULL,
   instance_name varchar2(200) NOT NULL,
   last_checkin_time number(19) NOT NULL,
   checkin_interval number(19) NOT NULL,
   CONSTRAINT qrtz_scheduler_state_pkey PRIMARY KEY (sched_name, instance_name)
);

-- ems.qrtz_triggers
CREATE TABLE qrtz_triggers (
   sched_name varchar2(120) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   job_name varchar2(200) NOT NULL,
   job_group varchar2(200) NOT NULL,
   description varchar2(250),
   next_fire_time number(19),
   prev_fire_time number(19),
   priority number(10),
   trigger_state varchar2(16) NOT NULL,
   trigger_type varchar2(8) NOT NULL,
   start_time number(19) NOT NULL,
   end_time number(19),
   calendar_name varchar2(200),
   misfire_instr number(5),
   job_data blob,
   CONSTRAINT qrtz_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group),
   CONSTRAINT qrtz_triggers_sched_name_fkey FOREIGN KEY (sched_name, job_name, job_group) REFERENCES qrtz_job_details (sched_name, job_name, job_group)
);

CREATE INDEX idx_qrtz_t_c ON qrtz_triggers (sched_name, calendar_name);
CREATE INDEX idx_qrtz_t_g ON qrtz_triggers (sched_name, trigger_group);
CREATE INDEX idx_qrtz_t_j ON qrtz_triggers (sched_name, job_name, job_group);
CREATE INDEX idx_qrtz_t_jg ON qrtz_triggers (sched_name, job_group);
CREATE INDEX idx_qrtz_t_n_g_state ON qrtz_triggers (sched_name, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_n_state ON qrtz_triggers (sched_name, trigger_name, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_next_fire_time ON qrtz_triggers (sched_name, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_misfire ON qrtz_triggers (sched_name, misfire_instr, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_st ON qrtz_triggers (sched_name, trigger_state, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_st_misfire ON qrtz_triggers (sched_name, misfire_instr, next_fire_time, trigger_state);
CREATE INDEX idx_qrtz_t_nft_st_misfire_grp ON qrtz_triggers (sched_name, misfire_instr, next_fire_time, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_state ON qrtz_triggers (sched_name, trigger_state);

-- ems.qrtz_blob_triggers
CREATE TABLE qrtz_blob_triggers (
   sched_name varchar2(120) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   blob_data blob,
   CONSTRAINT qrtz_blob_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group),
   CONSTRAINT qrtz_blob_triggers_sched_name_fkey FOREIGN KEY (sched_name, trigger_name, trigger_group) REFERENCES qrtz_triggers (sched_name, trigger_name, trigger_group)
);

-- ems.qrtz_cron_triggers
CREATE TABLE qrtz_cron_triggers (
   sched_name varchar2(120) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   cron_expression varchar2(120) NOT NULL,
   time_zone_id varchar2(80),
   CONSTRAINT qrtz_cron_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group),
   CONSTRAINT qrtz_cron_triggers_sched_name_fkey FOREIGN KEY (sched_name, trigger_name, trigger_group) REFERENCES qrtz_triggers (sched_name, trigger_name, trigger_group)
);

-- ems.qrtz_simple_triggers
CREATE TABLE qrtz_simple_triggers (
   sched_name varchar2(120) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   repeat_count number(19) NOT NULL,
   repeat_interval number(19) NOT NULL,
   times_triggered number(19) NOT NULL,
   CONSTRAINT qrtz_simple_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group),
   CONSTRAINT qrtz_simple_triggers_sched_name_fkey FOREIGN KEY (sched_name, trigger_name, trigger_group) REFERENCES qrtz_triggers (sched_name, trigger_name, trigger_group)
);

-- ems.qrtz_simprop_triggers
CREATE TABLE qrtz_simprop_triggers (
   sched_name varchar2(120) NOT NULL,
   trigger_name varchar2(200) NOT NULL,
   trigger_group varchar2(200) NOT NULL,
   str_prop_1 varchar2(512),
   str_prop_2 varchar2(512),
   str_prop_3 varchar2(512),
   int_prop_1 number(10),
   int_prop_2 number(10),
   long_prop_1 number(19),
   long_prop_2 number(19),
   dec_prop_1 number(13,4),
   dec_prop_2 number(13,4),
   bool_prop_1 number(1),
   bool_prop_2 number(1),
   CONSTRAINT qrtz_simprop_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group),
   CONSTRAINT qrtz_simprop_triggers_sched_name_fkey FOREIGN KEY (sched_name, trigger_name, trigger_group) REFERENCES qrtz_triggers (sched_name, trigger_name, trigger_group)
);
