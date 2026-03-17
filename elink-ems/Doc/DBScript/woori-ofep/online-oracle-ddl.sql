create sequence revision_info_seq start with 1 increment by  1;

    create table duplication_guid_data (
       recv_datetime varchar2(17 char) not null,
        uuid varchar2(300 char) not null,
        biz_data varchar2(255 char),
        channel_code varchar2(3 char) not null,
        eaisvcname varchar2(30 char),
        guid varchar2(500 char) not null,
        instance_name varchar2(300 char) not null,
        primary key (recv_datetime, uuid)
    );

    comment on column duplication_guid_data.recv_datetime is
        '수신일시';

    comment on column duplication_guid_data.uuid is
        'uuid';

    comment on column duplication_guid_data.biz_data is
        '업무데이터';

    comment on column duplication_guid_data.channel_code is
        '채널코드';

    comment on column duplication_guid_data.eaisvcname is
        'EAI서비스명';

    comment on column duplication_guid_data.guid is
        '트랜잭션 별 Unique ID';

    comment on column duplication_guid_data.instance_name is
        '인스턴스명';

    create table duplication_guid_log (
       channel_code varchar2(3 char) not null,
        guid varchar2(500 char) not null,
        weekday number(10,0) not null,
        eaisvcname varchar2(30 char) not null,
        instance_name varchar2(300 char) not null,
        recv_datetime varchar2(17 char) not null,
        primary key (channel_code, guid, weekday)
    );

    comment on column duplication_guid_log.channel_code is
        '트랜잭션 별 Unique ID';

    comment on column duplication_guid_log.guid is
        '트랜잭션 별 Unique ID';

    comment on column duplication_guid_log.weekday is
        '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';

    comment on column duplication_guid_log.eaisvcname is
        'EAI서비스명';

    comment on column duplication_guid_log.instance_name is
        '인스턴스명';

    comment on column duplication_guid_log.recv_datetime is
        '수신일시';

    create table gwlog (
       appCode varchar2(10 char) not null,
        logSeq varchar2(3 char) not null,
        msgYms varchar2(17 char) not null,
        uuid varchar2(60 char) not null,
        weekday number(10,0) not null,
        adapterName varchar2(50 char),
        dataContext varchar2(255 char),
        encode varchar2(10 char),
        errMsg varchar2(1000 char),
        instanceName varchar2(300 char),
        msgKey varchar2(100 char),
        sendRecv varchar2(10 char),
        traceKey varchar2(100 char),
        primary key (appCode, logSeq, msgYms, uuid, weekday)
    );

    comment on table gwlog is
        'gateway에서 사용하는 로그';

    comment on column gwlog.appCode is
        '업무구분코드';

    comment on column gwlog.logSeq is
        '로그순서';

    comment on column gwlog.msgYms is
        '메시지시간';

    comment on column gwlog.uuid is
        'UUID';

    comment on column gwlog.weekday is
        '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';

    comment on column gwlog.adapterName is
        '송수신어댑터명';

    comment on column gwlog.dataContext is
        '데이터내용';

    comment on column gwlog.encode is
        '엔코드';

    comment on column gwlog.errMsg is
        '에러메시지';

    comment on column gwlog.instanceName is
        '인스턴스명';

    comment on column gwlog.msgKey is
        '메시지키';

    comment on column gwlog.sendRecv is
        '송신수신구분';

    comment on column gwlog.traceKey is
        '추적키';

    create table outbound_oauth_credential (
       adapter_group_name varchar2(255 char) not null,
	   token_issuance_class varchar2(255 char) not null,
        client_id varchar2(255 char) not null,
        client_secret varchar2(1000 char) not null,
        created_at timestamp,
        grant_type varchar2(255 char) not null,
        interval_sec number(10,0),
        redirect_uri varchar2(255 char),
        scope varchar2(1000 char),
        token_sync_type varchar2(20 char),
        content_type varchar2(100 char),
        body_json varchar2(2000 char),
        extra_headers varchar2(1000 char),
        updated_at timestamp,
        url varchar2(255 char) not null,
        basic_auth_use_yn varchar2(1 char),
        reissue_token_error_code_key varchar2(100 char),
        reissue_token_error_code_values varchar2(100 char),
        reissue_token_error_http_status_code varchar2(10 char),
        use_yn varchar2(255 char) not null,
        primary key (adapter_group_name)
    );

    comment on column outbound_oauth_credential.adapter_group_name is
        '대상 어댑터 그룹 명';
		
	comment on column outbound_oauth_credential.token_issuance_class is
        '토큰 발급 요청 구현 Class';

    comment on column outbound_oauth_credential.client_id is
        '클라이언트 ID. OAuth 인증 시 사용';

    comment on column outbound_oauth_credential.client_secret is
        '클라이언트 시크릿. OAuth 인증 시 사용';

    comment on column outbound_oauth_credential.created_at is
        '생성 날짜와 시간. 레코드가 생성된 시간';

    comment on column outbound_oauth_credential.grant_type is
        '인증 방식. 현재 "client_credentials"만 사용';

    comment on column outbound_oauth_credential.interval_sec is
        '갱신주기 (단위:초, 기본값:86400)';

    comment on column outbound_oauth_credential.redirect_uri is
        '리다이렉션 URI. OAuth 인증 후 리디렉션되는 URI. 사용하지 않을 경우 NULL 처리';

    comment on column outbound_oauth_credential.scope is
        '요청 범위. 특정 API 접근 권한을 제어';

    comment on column outbound_oauth_credential.updated_at is
        '최종 업데이트 날짜와 시간. 레코드가 마지막으로 업데이트된 시간';

    comment on column outbound_oauth_credential.url is
        '토큰 발급 거래 URL';
        
    comment on column outbound_oauth_credential.reissue_token_error_code_key is
        '토큰 재발급 조건 확인용 Key';
        
    comment on column outbound_oauth_credential.reissue_token_error_code_values is
        '토큰 재발급 조건 확인용 Value';
        
    comment on column outbound_oauth_credential.reissue_token_error_http_status_code is
        '토큰 재발급 조건 Http Status Code';

    comment on column outbound_oauth_credential.use_yn is
        '사용 여부. (Y:사용, N:미사용)';
        
create table outbound_token_issuance_hist (
    id number(10,0) not null,
	adapter_group_name varchar2(255 char) not null,
	client_id varchar2(255 char) not null,
	grant_type varchar2(255 char),
	request_scope varchar2(1000 char),
	token_sync_type varchar2(20 char),
	inst_name varchar2(300 char),
	requested_by varchar2(8 char),
	access_token varchar2(2000 char),
	token_type varchar2(50 char),
	expiration varchar2(11 char),
	scope varchar2(1000 char),
	http_status varchar2(10 char),
	error_message varchar2(2000 char),
	issued_at timestamp,
	primary key (id)
);
	
	comment on table outbound_token_issuance_hist is
        'outbound 토큰발급이력';
		
	comment on column outbound_token_issuance_hist.id is
        '자동증가 ID';
		
    comment on column outbound_token_issuance_hist.adapter_group_name is
        '대상 어댑터 그룹 명';
		
	comment on column outbound_token_issuance_hist.client_id is
        '클라이언트 ID';
		
	comment on column outbound_token_issuance_hist.grant_type is
        '인증 방식';
		
	comment on column outbound_token_issuance_hist.request_scope is
        '요청 Scope';
	
	comment on column outbound_token_issuance_hist.token_sync_type is
        '발급토큰 Cache 타입';
		
	comment on column outbound_token_issuance_hist.inst_name is
        '요청 instance 명';
		
	comment on column outbound_token_issuance_hist.requested_by is
        '요청자';
	
	comment on column outbound_token_issuance_hist.access_token is
        'Access 토큰';
		
	comment on column outbound_token_issuance_hist.token_type is
        '토큰타입';
		
	comment on column outbound_token_issuance_hist.expiration is
        '만료시간';
		
	comment on column outbound_token_issuance_hist.scope is
        '허용 Scope';
		
	comment on column outbound_token_issuance_hist.http_status is
        'Http 응답 코드';
		
	comment on column outbound_token_issuance_hist.error_message is
        '에러 메시지';

    comment on column outbound_token_issuance_hist.issued_at is
        '토큰 발급 일시';

    create table REVINFO (
       REV number(19,0) not null,
        REVTSTMP number(19,0),
        USERID varchar2(255 char),
        primary key (REV)
    );

    comment on column REVINFO.REVTSTMP is
        'revision생성날짜';

    comment on column REVINFO.USERID is
        '변경자ID';

    create table std_msg_lout (
       layout_name varchar2(500 char) not null,
        create_datetime timestamp not null,
        layout_desc varchar2(1000 char),
        update_datetime timestamp not null,
        writer_name varchar2(1000 char) not null,
        primary key (layout_name)
    );

    create table std_msg_lout_deploy (
       layout_name varchar2(500 char) not null,
        primary key (layout_name)
    );

    create table std_msg_lout_hist (
       operation_seq number(10,0) not null,
        item_list_data clob,
        layout_desc varchar2(1000 char),
        layout_name varchar2(500 char) not null,
        operation_datetime timestamp not null,
        operation_type varchar2(100 char) not null,
        operator_name varchar2(1000 char) not null,
        primary key (operation_seq)
    );

    create table std_msg_lout_item (
       item_no number(10,0) not null,
        layout_name varchar2(500 char) not null,
        array_size number(10,0) not null,
        data_length number(10,0),
        data_type number(10,0) not null,
        default_value varchar2(1000 char),
        field_type number(10,0) not null,
        item_desc varchar2(1000 char) not null,
        item_level number(10,0) not null,
        item_name varchar2(500 char) not null,
        item_type number(10,0) not null,
        ref_field_path varchar2(1000 char),
        ref_value varchar2(1000 char),
        primary key (item_no, layout_name)
    );

    create table tseaiad01 (
       adptrbzwkgroupname varchar2(50 char) not null,
        adptrbzwkgroupdesc varchar2(200 char),
        adptrcd varchar2(3 char),
        adptrinsticode varchar2(20 char),
        adptriodstcd varchar2(1 char),
        adptrmsgdstcd varchar2(3 char),
        adptrmsgptrncd varchar2(1 char),
        adptrnickname varchar2(50 char),
        adptruseyn varchar2(1 char),
        bidinterface varchar2(30 char),
        cirnumber varchar2(100 char),
        companycodedata varchar2(20 char),
        dradptryn varchar2(1 char),
        eaibzwkdstcd varchar2(4 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        kesauseyn varchar2(1 char),
        linkedAdapterGroup varchar2(50 char),
        monicndnctnt varchar2(30 char),
        moniuseyn varchar2(1 char),
        msgencode varchar2(20 char),
        osidinstibzwkrsempname varchar2(60 char),
        osidinstino varchar2(12 char),
        osidinstitelno varchar2(50 char),
        osidinstiyn varchar2(1 char),
        pairAdapterYn varchar2(1 char),
        refclsname varchar2(100 char),
        sameSessionYn varchar2(1 char),
        sndrcvhmslogyn varchar2(1 char),
        spcfcluuseyn varchar2(1 char),
        testmasteryn varchar2(1 char),
        primary key (adptrbzwkgroupname)
    );

    comment on table tseaiad01 is
        '어뎁터 그룹 정보';

    comment on column tseaiad01.adptrbzwkgroupname is
        '어댑터업무그룹 명';

    comment on column tseaiad01.adptrbzwkgroupdesc is
        '어댑터업무그룹 설명';

    comment on column tseaiad01.adptrcd is
        '어댑터 코드';

    comment on column tseaiad01.adptrinsticode is
        '대외기관 설정';

    comment on column tseaiad01.adptriodstcd is
        '어댑터입출력 구분코드';

    comment on column tseaiad01.adptrmsgdstcd is
        '어댑터메시지 구분코드';

    comment on column tseaiad01.adptrmsgptrncd is
        '어댑터 메시지 유형코드';

    comment on column tseaiad01.adptruseyn is
        '어댑터사용여부';

    comment on column tseaiad01.bidinterface is
        'MCI 대표 인터페이스';

    comment on column tseaiad01.cirnumber is
        '회선번호 ';

    comment on column tseaiad01.companycodedata is
        '업체코드 데이터 (업무데이터 추출 룰)';

    comment on column tseaiad01.dradptryn is
        'DR대상 어댑터여부';

    comment on column tseaiad01.eaibzwkdstcd is
        'EAI 업무구분코드';

    comment on column tseaiad01.eailastamndyms is
        '수정일시';

    comment on column tseaiad01.eaisevrdstcd is
        '서버구분코드';

    comment on column tseaiad01.kesauseyn is
        'KESA F/W사용여부 ';

    comment on column tseaiad01.linkedAdapterGroup is
        '연관 어댑터 그룹명';

    comment on column tseaiad01.moniuseyn is
        '모니터링 사용여부';

    comment on column tseaiad01.msgencode is
        '메시지 Charset';

    comment on column tseaiad01.osidinstibzwkrsempname is
        '대외기관 담당자명';

    comment on column tseaiad01.osidinstino is
        '대외기관번호';

    comment on column tseaiad01.osidinstitelno is
        '대외기관 연락처';

    comment on column tseaiad01.osidinstiyn is
        '대외기관 여부';

    comment on column tseaiad01.pairAdapterYn is
        'IN/OUT pair Adapter 사용 여부';

    comment on column tseaiad01.refclsname is
        '참고클래스명';

    comment on column tseaiad01.sameSessionYn is
        '동일 세션 사용여부(Socket IOBOUND)';

    comment on column tseaiad01.sndrcvhmslogyn is
        '송수신 시각 로그 여부';

    comment on column tseaiad01.spcfcluuseyn is
        '특정LU 사용여부';

    comment on column tseaiad01.testmasteryn is
        'TAS어댑터';

    create table tseaiad01_AUD (
       adptrbzwkgroupname varchar2(50 char) not null,
        REV number(19,0) not null,
        REVTYPE number(3,0),
        adptrbzwkgroupdesc varchar2(200 char),
        adptrcd varchar2(3 char),
        adptrinsticode varchar2(20 char),
        adptriodstcd varchar2(1 char),
        adptrmsgdstcd varchar2(3 char),
        adptrmsgptrncd varchar2(1 char),
        adptrnickname varchar2(50 char),
        adptruseyn varchar2(1 char),
        bidinterface varchar2(30 char),
        cirnumber varchar2(100 char),
        companycodedata varchar2(20 char),
        dradptryn varchar2(1 char),
        eaibzwkdstcd varchar2(4 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        kesauseyn varchar2(1 char),
        linkedAdapterGroup varchar2(50 char),
        monicndnctnt varchar2(30 char),
        moniuseyn varchar2(1 char),
        msgencode varchar2(20 char),
        osidinstibzwkrsempname varchar2(60 char),
        osidinstino varchar2(12 char),
        osidinstitelno varchar2(50 char),
        osidinstiyn varchar2(1 char),
        pairAdapterYn varchar2(1 char),
        refclsname varchar2(100 char),
        sameSessionYn varchar2(1 char),
        sndrcvhmslogyn varchar2(1 char),
        spcfcluuseyn varchar2(1 char),
        testmasteryn varchar2(1 char),
        syscd varchar2(3),
        primary key (adptrbzwkgroupname, REV)
    );

    create table tseaiad02 (
       adptrbzwkgroupname varchar2(50 char) not null,
        adptrbzwkname varchar2(50 char) not null,
        adptrdesc varchar2(200 char),
        eaisevrinstncname varchar2(300 char),
        lstnerclsname varchar2(100 char),
        prptygroupname varchar2(50 char),
        testclsname varchar2(100 char),
        primary key (adptrbzwkgroupname, adptrbzwkname)
    );

    comment on table tseaiad02 is
        '어뎁터 정보';

    comment on column tseaiad02.adptrbzwkgroupname is
        '어댑터 업무그룹명';

    comment on column tseaiad02.adptrbzwkname is
        '어댑터 업무명';

    comment on column tseaiad02.adptrdesc is
        '어댑터 설명';

    comment on column tseaiad02.eaisevrinstncname is
        'EAI 서버인스턴스 명';

    comment on column tseaiad02.lstnerclsname is
        '리스너 클래스 명';

    comment on column tseaiad02.prptygroupname is
        '프라퍼티 그룹 명';

    comment on column tseaiad02.testclsname is
        '테스트 클래스 명';

    create table tseaiad02_AUD (
       adptrbzwkgroupname varchar2(50 char) not null,
        adptrbzwkname varchar2(50 char) not null,
        REV number(19,0) not null,
        REVTYPE number(3,0),
        adptrdesc varchar2(200 char),
        eaisevrinstncname varchar2(300 char),
        lstnerclsname varchar2(100 char),
        prptygroupname varchar2(50 char),
        testclsname varchar2(100 char),
        primary key (adptrbzwkgroupname, adptrbzwkname, REV)
    );

    create table tseaiad03 (
       adptrcd varchar2(3 char) not null,
        adptrname varchar2(50 char),
        primary key (adptrcd)
    );

    comment on table tseaiad03 is
        '어댑터타입';

    comment on column tseaiad03.adptrcd is
        '어댑터 타입 코드';

    comment on column tseaiad03.adptrname is
        '어댑터 타입 명';

    create table tseaiad04 (
       ADPTRCD varchar2(3 char) not null,
        ADPTRIODSTCD varchar2(1 char) not null,
        ADPTRPRPTYNAME varchar2(100 char) not null,
        ADPTRPRPTYDESC varchar2(200 char),
        DMNKND varchar2(50 char),
        primary key (ADPTRCD, ADPTRIODSTCD, ADPTRPRPTYNAME)
    );

    comment on table tseaiad04 is
        '어댑터 타입에 해당 하는 프로퍼티의 정보(프로퍼티 설명, 도메인명 등)';

    comment on column tseaiad04.ADPTRCD is
        '어댑터 유형';

    comment on column tseaiad04.ADPTRIODSTCD is
        '입출력 구분';

    comment on column tseaiad04.ADPTRPRPTYNAME is
        '어댑터 프라퍼티 명';

    comment on column tseaiad04.ADPTRPRPTYDESC is
        '프라퍼티설명';

    comment on column tseaiad04.DMNKND is
        '도메인명';

    create table tseaiad14 (
       prptygroupname varchar2(50 char) not null,
        prptygroupdesc varchar2(200 char),
        primary key (prptygroupname)
    );

    comment on table tseaiad14 is
        '어뎁터 프라퍼티그룹 정보';

    comment on column tseaiad14.prptygroupname is
        '프라퍼티 그룹 명';

    comment on column tseaiad14.prptygroupdesc is
        '프라퍼티 그룹설명 ';

    create table tseaiad14_AUD (
       prptygroupname varchar2(50 char) not null,
        REV number(19,0) not null,
        REVTYPE number(3,0),
        prptygroupdesc varchar2(200 char),
        primary key (prptygroupname, REV)
    );

    create table tseaiad15 (
       prptygroupname varchar2(50 char) not null,
        prptyname varchar2(100 char) not null,
        prpty2val varchar2(2000 char),
        primary key (prptygroupname, prptyname)
    );

    comment on table tseaiad15 is
        '어뎁터 프라퍼티 정보';

    comment on column tseaiad15.prptygroupname is
        '프라퍼티 그룹 명';

    comment on column tseaiad15.prptyname is
        '프라퍼티 명';

    comment on column tseaiad15.prpty2val is
        '프라퍼티 값';

    create table tseaiad15_AUD (
       prptygroupname varchar2(50 char) not null,
        prptyname varchar2(100 char) not null,
        REV number(19,0) not null,
        REVTYPE number(3,0),
        prpty2val varchar2(2000 char),
        primary key (prptygroupname, prptyname, REV)
    );

    create table tseaiau01 (
       clientid varchar2(256 char) not null,
        accesstokenvalidityseconds varchar2(11 char),
        allowedips varchar2(256 char),
        authorities varchar2(256 char),
        autoapprove varchar2(256 char),
        clientname varchar2(40 char),
        clientsecret varchar2(512 char),
        granttypes varchar2(256 char),
        modifiedby varchar2(8 char),
        modifiedon varchar2(14 char),
        redirecturi varchar2(256 char),
        refreshtokenvalidityseconds varchar2(11 char),
        resourceids varchar2(4000 char),
        scope varchar2(1024 char),
        securitykey varchar2(4000 char),
        primary key (clientid)
    );

    comment on table tseaiau01 is
        'Client 정보';

    comment on column tseaiau01.clientid is
        'client id';

    comment on column tseaiau01.accesstokenvalidityseconds is
        'Access Token 유효 기간(초)';

    comment on column tseaiau01.allowedips is
        '허용된 IP';

    comment on column tseaiau01.authorities is
        '권한';

    comment on column tseaiau01.autoapprove is
        '자동 승인 스코프';

    comment on column tseaiau01.clientname is
        'client명';

    comment on column tseaiau01.clientsecret is
        'Client 비밀번호';

    comment on column tseaiau01.granttypes is
        '권한타입';

    comment on column tseaiau01.modifiedby is
        '수정인';

    comment on column tseaiau01.modifiedon is
        '수정일';

    comment on column tseaiau01.redirecturi is
        'Redirect URI';

    comment on column tseaiau01.refreshtokenvalidityseconds is
        'Refresh Token 유효 기간(초)';

    comment on column tseaiau01.resourceids is
        '리소스 id';

    comment on column tseaiau01.scope is
        'scope';

    comment on column tseaiau01.securitykey is
        '암호key';

    create table tseaiau02 (
       userid varchar2(100 char) not null,
        authorities varchar2(256 char),
        email varchar2(100 char),
        mobile varchar2(50 char),
        modifiedby varchar2(8 char),
        modifiedon varchar2(14 char),
        name varchar2(50 char),
        organizationid varchar2(256 char),
        password varchar2(256 char),
        status varchar2(20 char),
        usertype varchar2(2 char),
        primary key (userid)
    );

    comment on table tseaiau02 is
        '사용자 정보';

    comment on column tseaiau02.userid is
        '사용자ID';

    comment on column tseaiau02.authorities is
        '권한';

    comment on column tseaiau02.email is
        '이메일주소';

    comment on column tseaiau02.mobile is
        '휴대폰번호';

    comment on column tseaiau02.modifiedby is
        '수정인';

    comment on column tseaiau02.modifiedon is
        '수정일시';

    comment on column tseaiau02.name is
        '사용자명';

    comment on column tseaiau02.organizationid is
        '부점코드';

    comment on column tseaiau02.password is
        '비밀번호';

    comment on column tseaiau02.status is
        '상태';

    comment on column tseaiau02.usertype is
        '사용자유형';

    create table tseaiau03 (
       scopeId varchar2(128 char) not null,
        classification varchar2(50 char),
        description varchar2(512 char),
        scopeName varchar2(128 char),
        primary key (scopeId)
    );

    comment on table tseaiau03 is
        'Scope 정보';

    comment on column tseaiau03.scopeId is
        '스코프ID';

    comment on column tseaiau03.classification is
        '스코프유형';

    comment on column tseaiau03.description is
        '설명';

    comment on column tseaiau03.scopeName is
        '스코프명';

    create table tseaiau04 (
       bzwksvckeyname varchar2(200 char) not null,
        scopeid varchar2(128 char) not null,
        primary key (bzwksvckeyname, scopeid)
    );

    comment on table tseaiau04 is
        '인증서버 ScopeRelation';

    comment on column tseaiau04.bzwksvckeyname is
        '업무서비스키명';

    comment on column tseaiau04.scopeid is
        'scope id';

    create table tseaicm01 (
       eaibzwkdstcd varchar2(4 char) not null,
        applcd varchar2(4 char),
        bzwkdsticdesc varchar2(300 char),
        bzwkdsticname varchar2(100 char),
        discarddate varchar2(8 char),
        groupcocd varchar2(3 char),
        inputdstcd varchar2(5 char),
        last_mod_dtm timestamp,
        rsempname varchar2(80 char),
        rspblpsncntpctnt varchar2(50 char),
        trackasiskey1name varchar2(100 char),
        trackasiskey2name varchar2(100 char),
        primary key (eaibzwkdstcd)
    );

    comment on table tseaicm01 is
        '업무구분 정보';

    comment on column tseaicm01.eaibzwkdstcd is
        'EAI업무구분 코드';

    comment on column tseaicm01.applcd is
        '어플리케이션 코드';

    comment on column tseaicm01.bzwkdsticdesc is
        '업무구분 설명';

    comment on column tseaicm01.bzwkdsticname is
        '업무구분명';

    comment on column tseaicm01.discarddate is
        '폐기년월일';

    comment on column tseaicm01.groupcocd is
        '그룹회사코드';

    comment on column tseaicm01.inputdstcd is
        '입력구분';

    comment on column tseaicm01.last_mod_dtm is
        '최종수정일시';

    comment on column tseaicm01.rsempname is
        '담당자명';

    comment on column tseaicm01.rspblpsncntpctnt is
        '담당자 연락처 내용';

    comment on column tseaicm01.trackasiskey1name is
        '추적보조키1명';

    comment on column tseaicm01.trackasiskey2name is
        '추적보조키2명';

    create table tseaicm02 (
       prptygroupname varchar2(50 char) not null,
        prptygroupdesc varchar2(200 char),
        primary key (prptygroupname)
    );

    comment on table tseaicm02 is
        '프로퍼티 그룹 정보';

    comment on column tseaicm02.prptygroupname is
        '프로퍼티 그룹 명';

    comment on column tseaicm02.prptygroupdesc is
        '프로퍼티 그룹 설명';

    create table tseaicm03 (
       prptygroupname varchar2(50 char) not null,
        prptyname varchar2(100 char) not null,
        prpty2val varchar2(1000 char),
        primary key (prptygroupname, prptyname)
    );

    comment on table tseaicm03 is
        '프로퍼티 정보';

    comment on column tseaicm03.prptygroupname is
        '프로퍼티 그룹 명';

    comment on column tseaicm03.prptyname is
        '프로퍼티 명';

    comment on column tseaicm03.prpty2val is
        '프로퍼티 값';

    create table tseaicm04 (
       eaisvcserno varchar2(300 char) not null,
        adptrbzwkgroupname varchar2(50 char),
        bzwkdatactnt clob,
        bzwksvckeyname varchar2(200 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaierrdstcd varchar2(2 char),
        eaisevrinstncname varchar2(300 char) not null,
        eaisvcname varchar2(30 char),
        erroccurhms varchar2(16 char),
        primary key (eaisvcserno)
    );

    comment on table tseaicm04 is
        '처리불가 메시지 수신로그';

    comment on column tseaicm04.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseaicm04.adptrbzwkgroupname is
        '어댑터업무그룹명';

    comment on column tseaicm04.bzwkdatactnt is
        '업무메시지 내용';

    comment on column tseaicm04.bzwksvckeyname is
        '업무서비스키명';

    comment on column tseaicm04.eaierrcd is
        '에러코드';

    comment on column tseaicm04.eaierrctnt is
        '에러내용';

    comment on column tseaicm04.eaierrdstcd is
        '에러구분코드';

    comment on column tseaicm04.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseaicm04.eaisvcname is
        'EAI서비스코드';

    comment on column tseaicm04.erroccurhms is
        '에러발생시각';

    create table tseaicm19 (
       codegroup varchar2(50 char) not null,
        description varchar2(1000 char),
        primary key (codegroup)
    );

    comment on table tseaicm19 is
        '코드그룹 정보';

    comment on column tseaicm19.codegroup is
        '코드 그룹';

    comment on column tseaicm19.description is
        '그룹 설명';

    create table tseaicm20 (
       code varchar2(100 char) not null,
        codegroup varchar2(50 char) not null,
        codename varchar2(200 char),
        codename_en varchar2(200 char),
        createby varchar2(8 char),
        createon varchar2(14 char),
        ext1 varchar2(50 char),
        ext2 varchar2(50 char),
        ext3 varchar2(50 char),
        ext4 varchar2(50 char),
        ext5 varchar2(50 char),
        parentcode varchar2(50 char),
        parentcodegroup varchar2(50 char),
        seq number(10,0),
        updateby varchar2(8 char),
        updateon varchar2(14 char),
        useyn varchar2(1 char),
        primary key (code, codegroup)
    );

    comment on table tseaicm20 is
        '코드 정보';

    comment on column tseaicm20.code is
        '코드';

    comment on column tseaicm20.codegroup is
        '코드 그룹';

    comment on column tseaicm20.codename is
        '코드 한글명';

    comment on column tseaicm20.codename_en is
        '코드 영문명';

    comment on column tseaicm20.createby is
        '생성자';

    comment on column tseaicm20.createon is
        '생성 일시';

    comment on column tseaicm20.ext1 is
        'extra 1';

    comment on column tseaicm20.ext2 is
        'extra 2';

    comment on column tseaicm20.ext3 is
        'extra 3';

    comment on column tseaicm20.ext4 is
        'extra 4';

    comment on column tseaicm20.ext5 is
        'extra 5';

    comment on column tseaicm20.parentcode is
        '상위 코드';

    comment on column tseaicm20.parentcodegroup is
        '상위 코드 그룹';

    comment on column tseaicm20.seq is
        '정렬순서';

    comment on column tseaicm20.updateby is
        '수정자';

    comment on column tseaicm20.updateon is
        '수정 일시';

    comment on column tseaicm20.useyn is
        '사용여부';

    create table tseaicm23 (
       domainNm varchar2(50 char) not null,
        domainOption varchar2(10 char),
        domainType varchar2(10 char),
        domainVal varchar2(1000 char),
        primary key (domainNm)
    );

    comment on table tseaicm23 is
        '코드정의 도메인, 프로퍼티의 UI 표현을 위한 domain 정보(RADIO_YN, SELECT_YN 등)';

    comment on column tseaicm23.domainNm is
        '도메인명';

    comment on column tseaicm23.domainOption is
        '도메인 옵션';

    comment on column tseaicm23.domainType is
        '도메인 타입';

    comment on column tseaicm23.domainVal is
        '도메인 값';

    create table tseaidc01 (
       eaisvcname varchar2(30 char) not null,
        splizvaldymd varchar2(8 char),
        primary key (eaisvcname)
    );

    comment on column tseaidc01.eaisvcname is
        'EAI서비스명';

    comment on column tseaidc01.splizvaldymd is
        '전문유효일자';

    create table tseaidc02 (
       evntrecvsysname varchar2(40 char) not null,
        adptrbzwkgroupname varchar2(50 char),
        eaievntprcssdstcd varchar2(1 char),
        evntrecvsysctnt varchar2(200 char),
        primary key (evntrecvsysname)
    );

    comment on column tseaidc02.evntrecvsysname is
        '이벤트 수신시스템명';

    comment on column tseaidc02.adptrbzwkgroupname is
        '어댑터 업무그룹명';

    comment on column tseaidc02.eaievntprcssdstcd is
        '이벤트 처리구분 코드';

    comment on column tseaidc02.evntrecvsysctnt is
        '이벤트 수신시스템 정보';

    create table tseaidc03 (
       eaievntdstcd varchar2(1 char) not null,
        evntrecvsysname varchar2(40 char) not null,
        evntsendyms varchar2(14 char) not null,
        evntprcssrsultdpstyms varchar2(14 char),
        prcssrsultyn varchar2(1 char),
        primary key (eaievntdstcd, evntrecvsysname, evntsendyms)
    );

    comment on column tseaidc03.eaievntdstcd is
        '이벤트 처리구분코드';

    comment on column tseaidc03.evntrecvsysname is
        '이벤트 수신시스템명';

    comment on column tseaidc03.evntsendyms is
        '이벤트 송신시간';

    comment on column tseaidc03.evntprcssrsultdpstyms is
        '이벤트 처리시간';

    comment on column tseaidc03.prcssrsultyn is
        '이벤트 처리결과 코드';

    create table tseaifr01 (
       eaisvcname varchar2(30 char) not null,
        ruleserno number(10,0) not null,
        svcprcssno number(10,0) not null,
        cmprctnt varchar2(20 char),
        rsultprcssno number(10,0),
        rulefldgroupname varchar2(50 char),
        rulefldname varchar2(50 char),
        primary key (eaisvcname, ruleserno, svcprcssno)
    );

    comment on table tseaifr01 is
        '조건부라우팅룰';

    comment on column tseaifr01.eaisvcname is
        'EAI서비스코드';

    comment on column tseaifr01.ruleserno is
        '규칙번호';

    comment on column tseaifr01.svcprcssno is
        '서비스처리순서';

    comment on column tseaifr01.cmprctnt is
        '비교값';

    comment on column tseaifr01.rsultprcssno is
        '결과처리번호';

    comment on column tseaifr01.rulefldgroupname is
        '규칙필드그룹명';

    comment on column tseaifr01.rulefldname is
        '규칙필드명';

    create table tseaifr02 (
       routname varchar2(50 char) not null,
        adptrcd varchar2(3 char),
        layerdstcd varchar2(1 char),
        motivrouturiname varchar2(200 char),
        nonmotivrouturiname varchar2(200 char),
        primary key (routname)
    );

    comment on table tseaifr02 is
        '라우팅 정보';

    comment on column tseaifr02.routname is
        '라우팅명';

    comment on column tseaifr02.adptrcd is
        '어댑터코드';

    comment on column tseaifr02.layerdstcd is
        '레이어구분코드';

    comment on column tseaifr02.motivrouturiname is
        '동기라우팅';

    comment on column tseaifr02.nonmotivrouturiname is
        '비동기라우팅';

    create table tseaifr03 (
       eaisvcname varchar2(30 char) not null,
        etractdstcd varchar2(2 char) not null,
        fldprcssno number(10,0) not null,
        bzwkfldname varchar2(200 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        modfimgtstusdstcd varchar2(1 char),
        msgdstcd varchar2(3 char),
        primary key (eaisvcname, etractdstcd, fldprcssno)
    );

    comment on table tseaifr03 is
        '업무키 추출정보';

    comment on column tseaifr03.eaisvcname is
        'EAI서비스코드';

    comment on column tseaifr03.etractdstcd is
        '추출구분';

    comment on column tseaifr03.fldprcssno is
        '순번';

    comment on column tseaifr03.bzwkfldname is
        '업무필드명';

    comment on column tseaifr03.eailastamndyms is
        'eai최종수정일시';

    comment on column tseaifr03.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaifr03.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaifr03.msgdstcd is
        '메시지유형';

    create table tseaifr04 (
       adptrbzwkgroupname varchar2(50 char) not null,
        fldprcssno number(10,0) not null,
        groupinorno number(10,0) not null,
        iodstcd varchar2(1 char) not null,
        msgdstcd varchar2(3 char) not null,
        bzwkfldname varchar2(400 char),
        clsname varchar2(100 char),
        msgfldlen number(10,0),
        msgfldstartsituval number(10,0),
        nomalprcssctnt varchar2(50 char),
        primary key (adptrbzwkgroupname, fldprcssno, groupinorno, iodstcd, msgdstcd)
    );

    comment on table tseaifr04 is
        '메시지키 추출 정보';

    comment on column tseaifr04.adptrbzwkgroupname is
        '어댑터명';

    comment on column tseaifr04.fldprcssno is
        '필드처리 순번';

    comment on column tseaifr04.groupinorno is
        '메시지키 그룹';

    comment on column tseaifr04.iodstcd is
        '기능구분';

    comment on column tseaifr04.msgdstcd is
        '메시지유형';

    comment on column tseaifr04.bzwkfldname is
        '업무필드명';

    comment on column tseaifr04.clsname is
        '클래스명';

    comment on column tseaifr04.msgfldlen is
        '필드길이';

    comment on column tseaifr04.msgfldstartsituval is
        '필드시작위치';

    comment on column tseaifr04.nomalprcssctnt is
        '정상값';

    create table tseaifr05 (
       lifecyclclsname varchar2(200 char) not null,
        lifecyclusedstcd varchar2(1 char),
        lodinseq number(10,0),
        primary key (lifecyclclsname)
    );

    comment on table tseaifr05 is
        '라이프사이클 관리 테이블';

    comment on column tseaifr05.lifecyclclsname is
        '라이프사이클 클래스 명';

    comment on column tseaifr05.lifecyclusedstcd is
        '라이프사이클 사용 구분 코드';

    comment on column tseaifr05.lodinseq is
        '로딩 순서';

    create table tseaifr06 (
       eaisvcname varchar2(30 char) not null,
        svcprcssno number(10,0) not null,
        adptrroutclsname varchar2(100 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        modfimgtstusdstcd varchar2(1 char),
        svcroutclsname varchar2(100 char),
        primary key (eaisvcname, svcprcssno)
    );

    comment on table tseaifr06 is
        'B2B 라우팅 기관코드, 업무데이터 추출';

    comment on column tseaifr06.eaisvcname is
        'EAI서비스코드';

    comment on column tseaifr06.svcprcssno is
        '서비스처리순서';

    comment on column tseaifr06.adptrroutclsname is
        '어댑터라우팅클래스명';

    comment on column tseaifr06.eailastamndyms is
        'eai최종수정일시';

    comment on column tseaifr06.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaifr06.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaifr06.svcroutclsname is
        '서비스라우팅클래스명';

    create table tseaifr07 (
       dmnddtalsbzwkdsticname varchar2(30 char) not null,
        eaisevrinstncname varchar2(300 char) not null,
        eaisvcname varchar2(30 char) not null,
        extnlinstiidnfiname varchar2(8 char) not null,
        adptrbzwkname varchar2(50 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        primary key (dmnddtalsbzwkdsticname, eaisevrinstncname, eaisvcname, extnlinstiidnfiname)
    );

    comment on table tseaifr07 is
        'B2B 라우팅 어댑터 정보';

    comment on column tseaifr07.dmnddtalsbzwkdsticname is
        '요청 세부 업무 구분명';

    comment on column tseaifr07.eaisevrinstncname is
        'EAI서버 인스턴스명';

    comment on column tseaifr07.eaisvcname is
        'EAI서비스명';

    comment on column tseaifr07.extnlinstiidnfiname is
        '외부기관식 별명';

    comment on column tseaifr07.adptrbzwkname is
        '어댑터 이름';

    comment on column tseaifr07.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseaifr09 (
       name varchar2(100 char) not null,
        type varchar2(20 char) not null,
        threshold number(10,0),
        thresholdpersecond number(10,0),
        thresholdtimeunit varchar2(12 char),
        useyn varchar2(1 char),
        primary key (name, type)
    );

    comment on table tseaifr09 is
        '유량제어';

    comment on column tseaifr09.name is
        '이름';

    comment on column tseaifr09.type is
        '타입';

    comment on column tseaifr09.threshold is
        '임계치';

    comment on column tseaifr09.thresholdpersecond is
        '초당 임계치';

    comment on column tseaifr09.thresholdtimeunit is
        '임계치 TimeUnit';

    comment on column tseaifr09.useyn is
        '사용여부';

    create table tseaifr10 (
       name varchar2(100 char) not null,
        type varchar2(20 char) not null,
        enddate varchar2(8 char),
        startdate varchar2(8 char),
        useyn varchar2(1 char),
        primary key (name, type)
    );

    comment on table tseaifr10 is
        '업무 사용일자 정보';

    comment on column tseaifr10.name is
        '데이터 명';

    comment on column tseaifr10.type is
        '데이터 종류';

    comment on column tseaifr10.enddate is
        '종료일자';

    comment on column tseaifr10.startdate is
        '시작일자';

    comment on column tseaifr10.useyn is
        '사용여부';

    create table tseaifr11 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrbzwkgroupname varchar2(50 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        threshold number(10,0),
        thresholdpersecond number(10,0),
        thresholdtimeunit varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, msgdpstyms)
    );

    comment on table tseaifr11 is
        '유량제어 로그';

    comment on column tseaifr11.eaibzwkdstcd is
        '업무구분';

    comment on column tseaifr11.eaisvcserno is
        '시스템서비스일련번호';

    comment on column tseaifr11.msgdpstyms is
        '메시지수신일시';

    comment on column tseaifr11.adptrbzwkgroupname is
        '어댑터그룹명';

    comment on column tseaifr11.eaisevrinstncname is
        '서버인스턴스명';

    comment on column tseaifr11.eaisvcname is
        'EAI서비스코드';

    comment on column tseaifr11.threshold is
        '임계치';

    comment on column tseaifr11.thresholdpersecond is
        '초당 임계치';

    comment on column tseaifr11.thresholdtimeunit is
        '임계치 TimeUnit';

    create table tseaihe01 (
       eaisvcname varchar2(30 char) not null,
        author varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaibzwkdstcd varchar2(4 char),
        eaigroupcocd varchar2(3 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        eaisvcdesc varchar2(400 char),
        erreaisvcname varchar2(30 char),
        extbizcd varchar2(5 char),
        flowctrlroutname varchar2(50 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        internalexternaldvcd varchar2(1 char),
        intgradsticname varchar2(6 char),
        modfimgtstusdstcd varchar2(1 char),
        refkey varchar2(200 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrloglvelno number(10,0),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno number(10,0),
        svcmotivusedstcd varchar2(4 char),
        svcprcesdsticname varchar2(10 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        useyn varchar2(1 char),
        verinfo varchar2(5 char),
        primary key (eaisvcname)
    );

    comment on table tseaihe01 is
        'EAI서비스정보';

    comment on column tseaihe01.eaisvcname is
        'EAI서비스코드';

    comment on column tseaihe01.author is
        '작성자';

    comment on column tseaihe01.dmnderrchngidname is
        '오류요청변환ID명';

    comment on column tseaihe01.dmnderrfldname is
        '오류요청에러필드명';

    comment on column tseaihe01.eaibzwkdstcd is
        '업무구분';

    comment on column tseaihe01.eaigroupcocd is
        'EAI그룹회사코드';

    comment on column tseaihe01.eailastamndyms is
        'eai등록일시';

    comment on column tseaihe01.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaihe01.eaisvcdesc is
        'EAI서비스설명';

    comment on column tseaihe01.erreaisvcname is
        '오류EAI서비스코드명';

    comment on column tseaihe01.extbizcd is
        '대외업무구분';

    comment on column tseaihe01.flowctrlroutname is
        'FlowControl 라우팅명';

    comment on column tseaihe01.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseaihe01.internalexternaldvcd is
        '내외부(서버)구분코드';

    comment on column tseaihe01.intgradsticname is
        '거래유형';

    comment on column tseaihe01.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaihe01.refkey is
        '참조키';

    comment on column tseaihe01.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseaihe01.rspnserrfldname is
        '응답에러필드명';

    comment on column tseaihe01.sevrloglvelno is
        '서버 로그 레벨';

    comment on column tseaihe01.svcbfclmnlogyn is
        '보조 로그 사용여부';

    comment on column tseaihe01.svchmseonot is
        '업무운영 시간여부';

    comment on column tseaihe01.svcloglvelno is
        '서비스 로그 레벨';

    comment on column tseaihe01.svcmotivusedstcd is
        '인터페이스 사용유형 ';

    comment on column tseaihe01.svcprcesdsticname is
        '서비스처리유형';

    comment on column tseaihe01.trantype is
        '거래유형(R:일반거래/S:중단거래/T:시뮬레이션거래)';

    comment on column tseaihe01.txid is
        '거래ID';

    comment on column tseaihe01.useyn is
        '사용여부';

    comment on column tseaihe01.verinfo is
        '버전정보';

    create table tseaihe02 (
       eaisvcname varchar2(255 char) not null,
        svcprcssno number(10,0) not null,
        bascrspnschngeonot varchar2(1 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        chngeonot varchar2(1 char),
        chngmsgidname varchar2(50 char),
        cmpensvcprcssdsticname varchar2(20 char),
        errrspnschngeonot varchar2(1 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        flovryn varchar2(1 char),
        hdrctrldstcd varchar2(2 char),
        hdrrefclsname varchar2(100 char),
        nextsvcprcssno number(10,0),
        outbndroutname varchar2(50 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysbzwkdstcd varchar2(4 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        restoption varchar2(1000 char),
        suppldelyn varchar2(1 char),
        timeoutcode varchar2(2 char),
        toutval number(19,0),
        primary key (eaisvcname, svcprcssno)
    );

    comment on table tseaihe02 is
        'EAI서비스정보';

    comment on column tseaihe02.svcprcssno is
        '서비스처리순서';

    comment on column tseaihe02.bascrspnschngeonot is
        '기본응답변환유무';

    comment on column tseaihe02.bascrspnschngmsgidname is
        '기본응답변환메시지ID';

    comment on column tseaihe02.bascrspnsmsgcmprctnt is
        '기본응답메시지비교값';

    comment on column tseaihe02.chngeonot is
        '변환유무';

    comment on column tseaihe02.chngmsgidname is
        '변환메시지ID';

    comment on column tseaihe02.cmpensvcprcssdsticname is
        '보상서비스처리코드';

    comment on column tseaihe02.errrspnschngeonot is
        '오류응답변환유무';

    comment on column tseaihe02.errrspnschngmsgidname is
        '오류응답변환메시지ID';

    comment on column tseaihe02.errrspnsmsgcmprctnt is
        '오류응답메시지비교값';

    comment on column tseaihe02.flovryn is
        'FailOver여부';

    comment on column tseaihe02.hdrctrldstcd is
        '헤더제어구분코드';

    comment on column tseaihe02.hdrrefclsname is
        '참고클래스명';

    comment on column tseaihe02.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseaihe02.outbndroutname is
        'Outbound라우팅명';

    comment on column tseaihe02.psvintfacdsticname is
        '수동인터페이스유형';

    comment on column tseaihe02.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseaihe02.psvsysbzwkdstcd is
        '수동업무시스템명';

    comment on column tseaihe02.psvsysidname is
        '수동시스템ID';

    comment on column tseaihe02.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseaihe02.restoption is
        'REST 옵션';

    comment on column tseaihe02.suppldelyn is
        '추가삭제여부';

    comment on column tseaihe02.timeoutcode is
        '타임아웃 코드';

    comment on column tseaihe02.toutval is
        '타임아웃값';

    create table tseaihe03 (
       extnlinstiidnfiname varchar2(8 char) not null,
        svcprcssno number(10,0) not null,
        adptrbzwkgroupdesc varchar2(200 char),
        bascrspnschngeonot varchar2(1 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        chngeonot varchar2(1 char),
        chngmsgidname varchar2(50 char),
        cmpensvcprcssdsticname varchar2(20 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        errrspnschngeonot varchar2(1 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        flovryn varchar2(1 char),
        hdrctrldstcd varchar2(2 char),
        hdrrefclsname varchar2(100 char),
        modfimgtstusdstcd varchar2(1 char),
        nextsvcprcssno number(10,0),
        outbndroutname varchar2(50 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysbzwkdstcd varchar2(4 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        suppldelyn varchar2(1 char),
        toutval number(10,0),
        useyn varchar2(1 char),
        primary key (extnlinstiidnfiname, svcprcssno)
    );

    comment on table tseaihe03 is
        '기관별 아웃바운드 라우팅';

    comment on column tseaihe03.extnlinstiidnfiname is
        '외부기관식별명';

    comment on column tseaihe03.svcprcssno is
        '서비스처리순서';

    comment on column tseaihe03.adptrbzwkgroupdesc is
        '어댑터그룹설명';

    comment on column tseaihe03.bascrspnschngeonot is
        '기본응답변환유무';

    comment on column tseaihe03.bascrspnschngmsgidname is
        '기본응답변환메시지ID';

    comment on column tseaihe03.bascrspnsmsgcmprctnt is
        '기본응답메시지비교값';

    comment on column tseaihe03.chngeonot is
        '변환유무';

    comment on column tseaihe03.chngmsgidname is
        '변환메시지ID';

    comment on column tseaihe03.cmpensvcprcssdsticname is
        '보상서비스처리코드';

    comment on column tseaihe03.eailastamndyms is
        'eai최종수정일시';

    comment on column tseaihe03.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaihe03.errrspnschngeonot is
        '오류응답변환유무';

    comment on column tseaihe03.errrspnschngmsgidname is
        '오류응답변환메시지ID';

    comment on column tseaihe03.errrspnsmsgcmprctnt is
        '오류응답메시지비교값';

    comment on column tseaihe03.flovryn is
        'FailOver여부';

    comment on column tseaihe03.hdrctrldstcd is
        '헤더제어구분코드';

    comment on column tseaihe03.hdrrefclsname is
        '참고클래스명';

    comment on column tseaihe03.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaihe03.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseaihe03.outbndroutname is
        'Outbound라우팅명';

    comment on column tseaihe03.psvintfacdsticname is
        '수동인터페이스유형';

    comment on column tseaihe03.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseaihe03.psvsysbzwkdstcd is
        '수동업무시스템명';

    comment on column tseaihe03.psvsysidname is
        '수동시스템ID';

    comment on column tseaihe03.psvsyssvcdsticname is
        '수동시스템서비스코드';

    comment on column tseaihe03.suppldelyn is
        '추가삭제여부';

    comment on column tseaihe03.toutval is
        '타임아웃값';

    comment on column tseaihe03.useyn is
        '사용여부';

    create table tseaihe04 (
       extnlinstiidnfiname varchar2(8 char) not null,
        svcprcssno number(10,0) not null,
        adptrbzwkgroupdesc varchar2(200 char),
        bascrspnschngeonot varchar2(1 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        chngeonot varchar2(1 char),
        chngmsgidname varchar2(50 char),
        cmpensvcprcssdsticname varchar2(20 char),
        eailastamndyms varchar2(17 char),
        eaisevrdstcd varchar2(1 char),
        errrspnschngeonot varchar2(1 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        flovryn varchar2(1 char),
        hdrctrldstcd varchar2(2 char),
        hdrrefclsname varchar2(100 char),
        modfimgtstusdstcd varchar2(1 char),
        nextsvcprcssno number(10,0),
        outbndroutname varchar2(50 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysbzwkdstcd varchar2(4 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        suppldelyn varchar2(1 char),
        toutval number(10,0),
        useyn varchar2(1 char),
        primary key (extnlinstiidnfiname, svcprcssno)
    );

    comment on table tseaihe04 is
        '기관별 아웃바운드 라우팅';

    comment on column tseaihe04.extnlinstiidnfiname is
        '외부기관식별명';

    comment on column tseaihe04.svcprcssno is
        '서비스처리순서';

    comment on column tseaihe04.adptrbzwkgroupdesc is
        '어댑터그룹설명';

    comment on column tseaihe04.bascrspnschngeonot is
        '기본응답변환유무';

    comment on column tseaihe04.bascrspnschngmsgidname is
        '기본응답변환메시지ID';

    comment on column tseaihe04.bascrspnsmsgcmprctnt is
        '기본응답메시지비교값';

    comment on column tseaihe04.chngeonot is
        '변환유무';

    comment on column tseaihe04.chngmsgidname is
        '변환메시지ID';

    comment on column tseaihe04.cmpensvcprcssdsticname is
        '보상서비스처리코드';

    comment on column tseaihe04.eailastamndyms is
        'eai등록일시';

    comment on column tseaihe04.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaihe04.errrspnschngeonot is
        '오류응답변환유무';

    comment on column tseaihe04.errrspnschngmsgidname is
        '오류응답변환메시지ID';

    comment on column tseaihe04.errrspnsmsgcmprctnt is
        '오류응답메시지비교값';

    comment on column tseaihe04.flovryn is
        'FailOver여부';

    comment on column tseaihe04.hdrctrldstcd is
        '헤더제어구분코드';

    comment on column tseaihe04.hdrrefclsname is
        '참고클래스명';

    comment on column tseaihe04.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaihe04.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseaihe04.outbndroutname is
        'Outbound라우팅명';

    comment on column tseaihe04.psvintfacdsticname is
        '수동인터페이스유형';

    comment on column tseaihe04.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseaihe04.psvsysbzwkdstcd is
        '수동업무시스템명';

    comment on column tseaihe04.psvsysidname is
        '수동시스템ID';

    comment on column tseaihe04.psvsyssvcdsticname is
        '수동시스템서비스코드';

    comment on column tseaihe04.suppldelyn is
        '추가삭제여부';

    comment on column tseaihe04.toutval is
        '타임아웃값';

    comment on column tseaihe04.useyn is
        '사용여부';

    create table tseaihs02 (
       keymgtmsgctnt varchar2(50 char) not null,
        nwuapplcd varchar2(3 char) not null,
        weekday number(10,0) not null,
        eaimsgstorgymd varchar2(8 char),
        msghdrctnt varchar2(4000 char),
        primary key (keymgtmsgctnt, nwuapplcd, weekday)
    );

    comment on table tseaihs02 is
        '내부표준전문 복원정보';

    comment on column tseaihs02.keymgtmsgctnt is
        '전문추적관리필드';

    comment on column tseaihs02.nwuapplcd is
        '업무구분코드';

    comment on column tseaihs02.weekday is
        '파티션을 위한 요일 코드(1:일요일, 2:월요일...)';

    comment on column tseaihs02.eaimsgstorgymd is
        '저장일시';

    comment on column tseaihs02.msghdrctnt is
        '표준메시지헤더';

    create table tseaihs03 (
       columnName varchar2(50 char) not null,
        columnDefault varchar2(200 char),
        columnDesc varchar2(400 char),
        columnLength number(10,0) not null,
        comboDepth number(10,0) not null,
        comboName varchar2(40 char),
        isInterface varchar2(1 char),
        isKey varchar2(1 char),
        keySeq number(10,0) not null,
        orderSeq number(10,0) not null,
        primary key (columnName)
    );

    comment on table tseaihs03 is
        '내부 표준 메세지 확장 컬럼 정의';

    comment on column tseaihs03.columnName is
        '컬럼명';

    comment on column tseaihs03.columnDefault is
        '기본값';

    comment on column tseaihs03.columnDesc is
        '컬럼 설명';

    comment on column tseaihs03.isKey is
        '키 컬럼 여부';

    create table tseaihs04 (
       bzwksvckeyname varchar2(200 char) not null,
        eaidirection varchar2(1 char),
        eailastamndyms varchar2(17 char),
        eaisendrecv varchar2(1 char),
        eaisevrdstcd varchar2(1 char),
        eaisvcname varchar2(40 char),
        eaitranname varchar2(24 char),
        modfimgtstusdstcd varchar2(1 char),
        primary key (bzwksvckeyname)
    );

    comment on table tseaihs04 is
        '내부표준전문 매핑정보';

    comment on column tseaihs04.bzwksvckeyname is
        '비표준메시지 서비스키';

    comment on column tseaihs04.eaidirection is
        '내외부구분코드';

    comment on column tseaihs04.eailastamndyms is
        '최종수정시간';

    comment on column tseaihs04.eaisendrecv is
        '송수신구분코드';

    comment on column tseaihs04.eaisevrdstcd is
        'EAI서버기능구분코드';

    comment on column tseaihs04.eaisvcname is
        '서비스코드';

    comment on column tseaihs04.eaitranname is
        'EAI거래코드';

    comment on column tseaihs04.modfimgtstusdstcd is
        '수정상태구분코드';

    create table tseaihs05 (
       bzwksvckeyname varchar2(200 char) not null,
        columnname varchar2(50 char) not null,
        columnvalue varchar2(200 char),
        primary key (bzwksvckeyname, columnname)
    );

    comment on table tseaihs05 is
        '내부표준전문 매핑정보';

    comment on column tseaihs05.bzwksvckeyname is
        '비표준메시지 서비스키';

    comment on column tseaihs05.columnname is
        '항목명';

    create table tseaihs13 (
       columnName varchar2(50 char) not null,
        columnDefault varchar2(200 char),
        columnDesc varchar2(400 char),
        columnLength number(10,0) not null,
        comboDepth number(10,0) not null,
        comboName varchar2(40 char),
        isInterface varchar2(1 char),
        isKey varchar2(1 char),
        keySeq number(10,0) not null,
        orderSeq number(10,0) not null,
        primary key (columnName)
    );

    comment on table tseaihs13 is
        '서브 내부 표준 메세지 확장 컬럼 정의';

    comment on column tseaihs13.columnName is
        '컬럼명';

    comment on column tseaihs13.columnDefault is
        '기본값';

    comment on column tseaihs13.columnDesc is
        '컬럼 설명';

    comment on column tseaihs13.isKey is
        '키 컬럼 여부';

    create table tseaihs14 (
       bzwksvckeyname varchar2(200 char) not null,
        eailastamndyms varchar2(17 char),
        modfimgtstusdstcd varchar2(1 char),
        primary key (bzwksvckeyname)
    );

    comment on table tseaihs14 is
        'SUB표준전문 매핑정보';

    comment on column tseaihs14.bzwksvckeyname is
        '비표준메시지 서비스키';

    comment on column tseaihs14.eailastamndyms is
        '최종수정시간';

    comment on column tseaihs14.modfimgtstusdstcd is
        '수정상태구분코드';

    create table tseaihs15 (
       bzwksvckeyname varchar2(200 char) not null,
        columnname varchar2(50 char) not null,
        columnvalue varchar2(200 char),
        primary key (bzwksvckeyname, columnname)
    );

    comment on table tseaihs15 is
        'SUB표준전문 매핑정보';

    comment on column tseaihs15.bzwksvckeyname is
        'SUB메시지 서비스키';

    comment on column tseaihs15.columnname is
        '항목명';

    create table tseaiif03 (
       appCode varchar2(3 char) not null,
        bzwkDstCode varchar2(3 char) not null,
        companyCode varchar2(20 char) not null,
        groupCoCd varchar2(3 char) not null,
        bzwkContactName varchar2(42 char),
        bzwkContactPerson varchar2(52 char),
        bzwkName varchar2(42 char),
        companyItContactName varchar2(52 char),
        companyItContactTelNo varchar2(16 char),
        companyName varchar2(42 char),
        conNetInstiCode varchar2(20 char),
        conNetInstiCodeName varchar2(42 char),
        itContactPointName varchar2(42 char),
        itContactPointPerson1 varchar2(52 char),
        itContactPointPerson2 varchar2(52 char),
        onlineYn varchar2(1 char),
        primary key (appCode, bzwkDstCode, companyCode, groupCoCd)
    );

    comment on table tseaiif03 is
        '업체 정보';

    comment on column tseaiif03.appCode is
        '어플리케이션 코드';

    comment on column tseaiif03.bzwkDstCode is
        '업무구분코드';

    comment on column tseaiif03.companyCode is
        '업체코드';

    comment on column tseaiif03.groupCoCd is
        '그룹회사코드';

    comment on column tseaiif03.bzwkContactName is
        '은행현업 부점명';

    comment on column tseaiif03.bzwkContactPerson is
        '은행현업 담당자';

    comment on column tseaiif03.bzwkName is
        '업무구분명';

    comment on column tseaiif03.companyItContactName is
        '업체전산담당자';

    comment on column tseaiif03.companyItContactTelNo is
        '업체전산담당자 연락처';

    comment on column tseaiif03.companyName is
        '업체명';

    comment on column tseaiif03.conNetInstiCode is
        '접속기관코드';

    comment on column tseaiif03.conNetInstiCodeName is
        '접속기관명';

    comment on column tseaiif03.itContactPointName is
        '은행IT담당 부점명';

    comment on column tseaiif03.itContactPointPerson1 is
        '은행IT 담당자명1';

    comment on column tseaiif03.itContactPointPerson2 is
        '은행IT 담당자명2';

    comment on column tseaiif03.onlineYn is
        '실시간 일괄 구분명';

    create table tseailg11 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg11 is
        '로그마스터';

    comment on column tseailg11.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg11.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg11.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg11.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg11.adptrinsticode is
        'adapter nick name';

    comment on column tseailg11.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg11.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg11.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg11.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg11.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg11.chngyn is
        '변환여부';

    comment on column tseailg11.clientid is
        'client id';

    comment on column tseailg11.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg11.companycode is
        '업체코드';

    comment on column tseailg11.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg11.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg11.eaierrcd is
        'EAI에러코드';

    comment on column tseailg11.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg11.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg11.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg11.eaisvcname is
        'EAI서비스명';

    comment on column tseailg11.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg11.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg11.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg11.extbizcd is
        '대외업무구분코드';

    comment on column tseailg11.flovryn is
        '장애극복여부';

    comment on column tseailg11.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg11.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg11.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg11.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg11.intgradsticname is
        '통합구분명';

    comment on column tseailg11.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg11.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg11.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg11.orgguid is
        'ORGGUID';

    comment on column tseailg11.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg11.pguid is
        'PGUID';

    comment on column tseailg11.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg11.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg11.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg11.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg11.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg11.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg11.refkey is
        '참조ID';

    comment on column tseailg11.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg11.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg11.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg11.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg11.sevrgroupname is
        '서버그룹명';

    comment on column tseailg11.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg11.splizlength is
        '전문크기';

    comment on column tseailg11.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg11.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg11.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg11.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg11.svchmseonot is
        '서비스시각유무';

    comment on column tseailg11.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg11.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg11.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg11.svcprcssno is
        '서비스처리번호';

    comment on column tseailg11.toutval is
        '타임아웃값';

    comment on column tseailg11.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg11.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg11.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg11.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg11.trantype is
        '송수신구분';

    comment on column tseailg11.txid is
        '거래ID';

    comment on column tseailg11.userid is
        'user id';

    create table tseailg12 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg12 is
        '로그마스터';

    comment on column tseailg12.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg12.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg12.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg12.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg12.adptrinsticode is
        'adapter nick name';

    comment on column tseailg12.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg12.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg12.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg12.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg12.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg12.chngyn is
        '변환여부';

    comment on column tseailg12.clientid is
        'client id';

    comment on column tseailg12.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg12.companycode is
        '업체코드';

    comment on column tseailg12.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg12.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg12.eaierrcd is
        'EAI에러코드';

    comment on column tseailg12.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg12.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg12.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg12.eaisvcname is
        'EAI서비스명';

    comment on column tseailg12.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg12.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg12.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg12.extbizcd is
        '대외업무구분코드';

    comment on column tseailg12.flovryn is
        '장애극복여부';

    comment on column tseailg12.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg12.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg12.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg12.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg12.intgradsticname is
        '통합구분명';

    comment on column tseailg12.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg12.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg12.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg12.orgguid is
        'ORGGUID';

    comment on column tseailg12.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg12.pguid is
        'PGUID';

    comment on column tseailg12.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg12.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg12.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg12.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg12.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg12.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg12.refkey is
        '참조ID';

    comment on column tseailg12.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg12.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg12.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg12.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg12.sevrgroupname is
        '서버그룹명';

    comment on column tseailg12.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg12.splizlength is
        '전문크기';

    comment on column tseailg12.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg12.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg12.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg12.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg12.svchmseonot is
        '서비스시각유무';

    comment on column tseailg12.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg12.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg12.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg12.svcprcssno is
        '서비스처리번호';

    comment on column tseailg12.toutval is
        '타임아웃값';

    comment on column tseailg12.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg12.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg12.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg12.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg12.trantype is
        '송수신구분';

    comment on column tseailg12.txid is
        '거래ID';

    comment on column tseailg12.userid is
        'user id';

    create table tseailg13 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg13 is
        '로그마스터';

    comment on column tseailg13.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg13.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg13.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg13.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg13.adptrinsticode is
        'adapter nick name';

    comment on column tseailg13.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg13.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg13.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg13.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg13.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg13.chngyn is
        '변환여부';

    comment on column tseailg13.clientid is
        'client id';

    comment on column tseailg13.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg13.companycode is
        '업체코드';

    comment on column tseailg13.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg13.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg13.eaierrcd is
        'EAI에러코드';

    comment on column tseailg13.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg13.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg13.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg13.eaisvcname is
        'EAI서비스명';

    comment on column tseailg13.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg13.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg13.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg13.extbizcd is
        '대외업무구분코드';

    comment on column tseailg13.flovryn is
        '장애극복여부';

    comment on column tseailg13.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg13.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg13.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg13.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg13.intgradsticname is
        '통합구분명';

    comment on column tseailg13.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg13.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg13.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg13.orgguid is
        'ORGGUID';

    comment on column tseailg13.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg13.pguid is
        'PGUID';

    comment on column tseailg13.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg13.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg13.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg13.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg13.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg13.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg13.refkey is
        '참조ID';

    comment on column tseailg13.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg13.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg13.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg13.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg13.sevrgroupname is
        '서버그룹명';

    comment on column tseailg13.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg13.splizlength is
        '전문크기';

    comment on column tseailg13.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg13.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg13.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg13.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg13.svchmseonot is
        '서비스시각유무';

    comment on column tseailg13.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg13.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg13.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg13.svcprcssno is
        '서비스처리번호';

    comment on column tseailg13.toutval is
        '타임아웃값';

    comment on column tseailg13.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg13.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg13.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg13.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg13.trantype is
        '송수신구분';

    comment on column tseailg13.txid is
        '거래ID';

    comment on column tseailg13.userid is
        'user id';

    create table tseailg14 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg14 is
        '로그마스터';

    comment on column tseailg14.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg14.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg14.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg14.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg14.adptrinsticode is
        'adapter nick name';

    comment on column tseailg14.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg14.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg14.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg14.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg14.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg14.chngyn is
        '변환여부';

    comment on column tseailg14.clientid is
        'client id';

    comment on column tseailg14.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg14.companycode is
        '업체코드';

    comment on column tseailg14.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg14.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg14.eaierrcd is
        'EAI에러코드';

    comment on column tseailg14.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg14.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg14.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg14.eaisvcname is
        'EAI서비스명';

    comment on column tseailg14.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg14.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg14.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg14.extbizcd is
        '대외업무구분코드';

    comment on column tseailg14.flovryn is
        '장애극복여부';

    comment on column tseailg14.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg14.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg14.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg14.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg14.intgradsticname is
        '통합구분명';

    comment on column tseailg14.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg14.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg14.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg14.orgguid is
        'ORGGUID';

    comment on column tseailg14.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg14.pguid is
        'PGUID';

    comment on column tseailg14.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg14.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg14.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg14.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg14.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg14.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg14.refkey is
        '참조ID';

    comment on column tseailg14.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg14.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg14.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg14.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg14.sevrgroupname is
        '서버그룹명';

    comment on column tseailg14.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg14.splizlength is
        '전문크기';

    comment on column tseailg14.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg14.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg14.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg14.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg14.svchmseonot is
        '서비스시각유무';

    comment on column tseailg14.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg14.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg14.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg14.svcprcssno is
        '서비스처리번호';

    comment on column tseailg14.toutval is
        '타임아웃값';

    comment on column tseailg14.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg14.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg14.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg14.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg14.trantype is
        '송수신구분';

    comment on column tseailg14.txid is
        '거래ID';

    comment on column tseailg14.userid is
        'user id';

    create table tseailg15 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg15 is
        '로그마스터';

    comment on column tseailg15.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg15.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg15.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg15.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg15.adptrinsticode is
        'adapter nick name';

    comment on column tseailg15.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg15.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg15.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg15.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg15.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg15.chngyn is
        '변환여부';

    comment on column tseailg15.clientid is
        'client id';

    comment on column tseailg15.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg15.companycode is
        '업체코드';

    comment on column tseailg15.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg15.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg15.eaierrcd is
        'EAI에러코드';

    comment on column tseailg15.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg15.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg15.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg15.eaisvcname is
        'EAI서비스명';

    comment on column tseailg15.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg15.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg15.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg15.extbizcd is
        '대외업무구분코드';

    comment on column tseailg15.flovryn is
        '장애극복여부';

    comment on column tseailg15.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg15.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg15.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg15.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg15.intgradsticname is
        '통합구분명';

    comment on column tseailg15.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg15.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg15.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg15.orgguid is
        'ORGGUID';

    comment on column tseailg15.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg15.pguid is
        'PGUID';

    comment on column tseailg15.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg15.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg15.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg15.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg15.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg15.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg15.refkey is
        '참조ID';

    comment on column tseailg15.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg15.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg15.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg15.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg15.sevrgroupname is
        '서버그룹명';

    comment on column tseailg15.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg15.splizlength is
        '전문크기';

    comment on column tseailg15.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg15.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg15.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg15.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg15.svchmseonot is
        '서비스시각유무';

    comment on column tseailg15.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg15.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg15.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg15.svcprcssno is
        '서비스처리번호';

    comment on column tseailg15.toutval is
        '타임아웃값';

    comment on column tseailg15.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg15.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg15.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg15.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg15.trantype is
        '송수신구분';

    comment on column tseailg15.txid is
        '거래ID';

    comment on column tseailg15.userid is
        'user id';

    create table tseailg16 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg16 is
        '로그마스터';

    comment on column tseailg16.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg16.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg16.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg16.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg16.adptrinsticode is
        'adapter nick name';

    comment on column tseailg16.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg16.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg16.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg16.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg16.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg16.chngyn is
        '변환여부';

    comment on column tseailg16.clientid is
        'client id';

    comment on column tseailg16.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg16.companycode is
        '업체코드';

    comment on column tseailg16.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg16.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg16.eaierrcd is
        'EAI에러코드';

    comment on column tseailg16.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg16.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg16.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg16.eaisvcname is
        'EAI서비스명';

    comment on column tseailg16.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg16.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg16.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg16.extbizcd is
        '대외업무구분코드';

    comment on column tseailg16.flovryn is
        '장애극복여부';

    comment on column tseailg16.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg16.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg16.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg16.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg16.intgradsticname is
        '통합구분명';

    comment on column tseailg16.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg16.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg16.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg16.orgguid is
        'ORGGUID';

    comment on column tseailg16.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg16.pguid is
        'PGUID';

    comment on column tseailg16.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg16.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg16.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg16.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg16.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg16.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg16.refkey is
        '참조ID';

    comment on column tseailg16.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg16.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg16.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg16.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg16.sevrgroupname is
        '서버그룹명';

    comment on column tseailg16.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg16.splizlength is
        '전문크기';

    comment on column tseailg16.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg16.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg16.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg16.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg16.svchmseonot is
        '서비스시각유무';

    comment on column tseailg16.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg16.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg16.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg16.svcprcssno is
        '서비스처리번호';

    comment on column tseailg16.toutval is
        '타임아웃값';

    comment on column tseailg16.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg16.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg16.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg16.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg16.trantype is
        '송수신구분';

    comment on column tseailg16.txid is
        '거래ID';

    comment on column tseailg16.userid is
        'user id';

    create table tseailg17 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        adptrinsticode varchar2(20 char),
        bascrspnschngmsgidname varchar2(50 char),
        bascrspnschngyn varchar2(1 char),
        bascrspnsmsgcmprctnt varchar2(20 char),
        bzwkdatactnt clob,
        chngmsgidname varchar2(50 char),
        chngyn varchar2(1 char),
        clientid varchar2(128 char),
        cmpensvcprcssname varchar2(20 char),
        companycode varchar2(20 char),
        dmnderrchngidname varchar2(50 char),
        dmnderrfldname varchar2(50 char),
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(1000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        erreaisvcname varchar2(30 char),
        errrspnschngmsgidname varchar2(50 char),
        errrspnschngyn varchar2(1 char),
        errrspnsmsgcmprctnt varchar2(20 char),
        extbizcd varchar2(5 char),
        flovryn varchar2(1 char),
        flowctrlroutname varchar2(50 char),
        gstatsvcdsticname varchar2(15 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        inptmsgidname varchar2(200 char),
        intgradsticname varchar2(6 char),
        keymgtmsgctnt varchar2(40 char),
        msgprcssyms varchar2(17 char),
        nextsvcprcssno varchar2(2 char),
        orgguid varchar2(40 char),
        outbndroutname varchar2(50 char),
        pguid varchar2(40 char),
        prsntmsgidname varchar2(60 char),
        psvbzwksysname varchar2(5 char),
        psvintfacdsticname varchar2(4 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        psvsysidname varchar2(12 char),
        psvsyssvcdsticname varchar2(20 char),
        refkey varchar2(200 char),
        rspnschngmsgtype varchar2(1 char),
        rspnserrcdname varchar2(12 char),
        rspnserrchngidname varchar2(50 char),
        rspnserrfldname varchar2(50 char),
        sevrgroupname varchar2(20 char),
        sevrloglvelno varchar2(1 char),
        splizlength number(10,0),
        stdlayoutname varchar2(255 char),
        stndmsguseyn varchar2(1 char),
        supplbzwkdatayn varchar2(1 char),
        svcbfclmnlogyn varchar2(1 char),
        svchmseonot varchar2(1 char),
        svcloglvelno varchar2(1 char),
        svcmotivusedstcd varchar2(4 char),
        svcprcssdsticname varchar2(10 char),
        svcprcssno varchar2(2 char),
        toutval number(10,0),
        trackasiskey1ctnt varchar2(50 char),
        trackasiskey2ctnt varchar2(50 char),
        trackasiskey3ctnt varchar2(50 char),
        trackasiskey4ctnt varchar2(50 char),
        trantype varchar2(1 char),
        txid varchar2(20 char),
        userid varchar2(20 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg17 is
        '로그마스터';

    comment on column tseailg17.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg17.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg17.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg17.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg17.adptrinsticode is
        'adapter nick name';

    comment on column tseailg17.bascrspnschngmsgidname is
        '기본응답변환메시지ID명';

    comment on column tseailg17.bascrspnschngyn is
        '기본응답변환여부';

    comment on column tseailg17.bascrspnsmsgcmprctnt is
        '기본응답메시지비교내용';

    comment on column tseailg17.bzwkdatactnt is
        'EAI 업무 개별부';

    comment on column tseailg17.chngmsgidname is
        '변환메시지ID명';

    comment on column tseailg17.chngyn is
        '변환여부';

    comment on column tseailg17.clientid is
        'client id';

    comment on column tseailg17.cmpensvcprcssname is
        '보상서비스처리명';

    comment on column tseailg17.companycode is
        '업체코드';

    comment on column tseailg17.dmnderrchngidname is
        '요청오류변환ID명';

    comment on column tseailg17.dmnderrfldname is
        '요청에러필드명';

    comment on column tseailg17.eaierrcd is
        'EAI에러코드';

    comment on column tseailg17.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg17.eaigroupcodstcd is
        'EAI서비스코드의 그룹회사코드';

    comment on column tseailg17.eaisevrinstncname is
        'EAI서버인스탄스명';

    comment on column tseailg17.eaisvcname is
        'EAI서비스명';

    comment on column tseailg17.erreaisvcname is
        '오류EAI서비스명';

    comment on column tseailg17.errrspnschngmsgidname is
        '오류응답변환메시지ID명';

    comment on column tseailg17.errrspnsmsgcmprctnt is
        '오류응답메시지비교내용';

    comment on column tseailg17.extbizcd is
        '대외업무구분코드';

    comment on column tseailg17.flovryn is
        '장애극복여부';

    comment on column tseailg17.flowctrlroutname is
        '흐름통제라우팅명';

    comment on column tseailg17.gstatsvcdsticname is
        '기동서비스구분명';

    comment on column tseailg17.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg17.inptmsgidname is
        '입력메시지ID명';

    comment on column tseailg17.intgradsticname is
        '통합구분명';

    comment on column tseailg17.keymgtmsgctnt is
        '키관리메시지내용';

    comment on column tseailg17.msgprcssyms is
        '메시지처리시각';

    comment on column tseailg17.nextsvcprcssno is
        '다음서비스처리번호';

    comment on column tseailg17.orgguid is
        'ORGGUID';

    comment on column tseailg17.outbndroutname is
        'Outbound라우팅명';

    comment on column tseailg17.pguid is
        'PGUID';

    comment on column tseailg17.prsntmsgidname is
        '현재메시지ID명';

    comment on column tseailg17.psvbzwksysname is
        '수동업무시스템명';

    comment on column tseailg17.psvintfacdsticname is
        '수동인터페이스구분명';

    comment on column tseailg17.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    comment on column tseailg17.psvsysidname is
        '수동시스템ID명';

    comment on column tseailg17.psvsyssvcdsticname is
        '수동시스템서비스구분명';

    comment on column tseailg17.refkey is
        '참조ID';

    comment on column tseailg17.rspnschngmsgtype is
        '응답변환타입';

    comment on column tseailg17.rspnserrcdname is
        '응답에러코드명';

    comment on column tseailg17.rspnserrchngidname is
        '응답오류변환ID명';

    comment on column tseailg17.rspnserrfldname is
        '응답에러필드명';

    comment on column tseailg17.sevrgroupname is
        '서버그룹명';

    comment on column tseailg17.sevrloglvelno is
        '서버로그레벨번호';

    comment on column tseailg17.splizlength is
        '전문크기';

    comment on column tseailg17.stdlayoutname is
        '표준전문레이아웃 명';

    comment on column tseailg17.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseailg17.supplbzwkdatayn is
        '추가업무데이터여부';

    comment on column tseailg17.svcbfclmnlogyn is
        '서비스전컬럼로그여부';

    comment on column tseailg17.svchmseonot is
        '서비스시각유무';

    comment on column tseailg17.svcloglvelno is
        '서비스로그레벨번호';

    comment on column tseailg17.svcmotivusedstcd is
        '서비스동기사용구분코드';

    comment on column tseailg17.svcprcssdsticname is
        '서비스처리구분명';

    comment on column tseailg17.svcprcssno is
        '서비스처리번호';

    comment on column tseailg17.toutval is
        '타임아웃값';

    comment on column tseailg17.trackasiskey1ctnt is
        '추적보조키1내용';

    comment on column tseailg17.trackasiskey2ctnt is
        '추적보조키2내용';

    comment on column tseailg17.trackasiskey3ctnt is
        '추적보조키3내용';

    comment on column tseailg17.trackasiskey4ctnt is
        '추적보조키4내용';

    comment on column tseailg17.trantype is
        '송수신구분';

    comment on column tseailg17.txid is
        '거래ID';

    comment on column tseailg17.userid is
        'user id';

    create table tseailg31 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg31 is
        '에러거래 로그';

    comment on column tseailg31.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg31.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg31.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg31.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg31.eaierrcd is
        'EAI에러코드';

    comment on column tseailg31.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg31.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg31.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg31.eaisvcname is
        'EAI서비스명';

    comment on column tseailg31.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg31.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg31.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg32 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg32 is
        '에러거래 로그';

    comment on column tseailg32.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg32.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg32.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg32.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg32.eaierrcd is
        'EAI에러코드';

    comment on column tseailg32.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg32.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg32.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg32.eaisvcname is
        'EAI서비스명';

    comment on column tseailg32.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg32.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg32.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg33 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg33 is
        '에러거래 로그';

    comment on column tseailg33.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg33.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg33.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg33.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg33.eaierrcd is
        'EAI에러코드';

    comment on column tseailg33.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg33.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg33.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg33.eaisvcname is
        'EAI서비스명';

    comment on column tseailg33.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg33.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg33.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg34 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg34 is
        '에러거래 로그';

    comment on column tseailg34.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg34.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg34.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg34.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg34.eaierrcd is
        'EAI에러코드';

    comment on column tseailg34.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg34.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg34.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg34.eaisvcname is
        'EAI서비스명';

    comment on column tseailg34.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg34.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg34.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg35 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg35 is
        '에러거래 로그';

    comment on column tseailg35.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg35.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg35.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg35.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg35.eaierrcd is
        'EAI에러코드';

    comment on column tseailg35.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg35.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg35.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg35.eaisvcname is
        'EAI서비스명';

    comment on column tseailg35.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg35.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg35.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg36 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg36 is
        '에러거래 로그';

    comment on column tseailg36.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg36.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg36.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg36.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg36.eaierrcd is
        'EAI에러코드';

    comment on column tseailg36.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg36.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg36.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg36.eaisvcname is
        'EAI서비스명';

    comment on column tseailg36.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg36.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg36.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg37 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaierrcd varchar2(12 char),
        eaierrctnt varchar2(4000 char),
        eaigroupcodstcd varchar2(3 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        gstatsysadptrbzwkgroupname varchar2(50 char),
        lgingsysid varchar2(300 char),
        msgprcssyms varchar2(17 char),
        psvsysadptrbzwkgroupname varchar2(50 char),
        rspnserrcdname varchar2(12 char),
        primary key (eaibzwkdstcd, eaisvcserno, logprcssserno, msgdpstyms)
    );

    comment on table tseailg37 is
        '에러거래 로그';

    comment on column tseailg37.eaibzwkdstcd is
        'EAI업무구분코드';

    comment on column tseailg37.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseailg37.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg37.msgdpstyms is
        '메시지수신시각';

    comment on column tseailg37.eaierrcd is
        'EAI에러코드';

    comment on column tseailg37.eaierrctnt is
        'EAI에러내용';

    comment on column tseailg37.eaigroupcodstcd is
        'EAI그룹회사코드';

    comment on column tseailg37.eaisevrinstncname is
        'EAI서버인스턴스명';

    comment on column tseailg37.eaisvcname is
        'EAI서비스명';

    comment on column tseailg37.gstatsysadptrbzwkgroupname is
        '기동시스템어댑터업무그룹명';

    comment on column tseailg37.msgprcssyms is
        '메시지처리일시';

    comment on column tseailg37.psvsysadptrbzwkgroupname is
        '수동시스템어댑터업무그룹명';

    create table tseailg41 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg41 is
        'SUB메시지헤더로그';

    comment on column tseailg41.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg41.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg41.encode is
        'SUB메시지 엔코드';

    comment on column tseailg41.headerdata is
        'SUB메시지헤더';

    comment on column tseailg41.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg41.type is
        'SUB메시지 타입';

    create table tseailg42 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg42 is
        'SUB메시지헤더로그';

    comment on column tseailg42.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg42.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg42.encode is
        'SUB메시지 엔코드';

    comment on column tseailg42.headerdata is
        'SUB메시지헤더';

    comment on column tseailg42.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg42.type is
        'SUB메시지 타입';

    create table tseailg43 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg43 is
        'SUB메시지헤더로그';

    comment on column tseailg43.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg43.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg43.encode is
        'SUB메시지 엔코드';

    comment on column tseailg43.headerdata is
        'SUB메시지헤더';

    comment on column tseailg43.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg43.type is
        'SUB메시지 타입';

    create table tseailg44 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg44 is
        'SUB메시지헤더로그';

    comment on column tseailg44.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg44.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg44.encode is
        'SUB메시지 엔코드';

    comment on column tseailg44.headerdata is
        'SUB메시지헤더';

    comment on column tseailg44.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg44.type is
        'SUB메시지 타입';

    create table tseailg45 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg45 is
        'SUB메시지헤더로그';

    comment on column tseailg45.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg45.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg45.encode is
        'SUB메시지 엔코드';

    comment on column tseailg45.headerdata is
        'SUB메시지헤더';

    comment on column tseailg45.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg45.type is
        'SUB메시지 타입';

    create table tseailg46 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg46 is
        'SUB메시지헤더로그';

    comment on column tseailg46.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg46.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg46.encode is
        'SUB메시지 엔코드';

    comment on column tseailg46.headerdata is
        'SUB메시지헤더';

    comment on column tseailg46.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg46.type is
        'SUB메시지 타입';

    create table tseailg47 (
       eaisvcserno varchar2(300 char) not null,
        logprcssserno varchar2(3 char) not null,
        encode varchar2(20 char),
        headerdata varchar2(4000 char),
        layoutname varchar2(200 char),
        type varchar2(3 char),
        primary key (eaisvcserno, logprcssserno)
    );

    comment on table tseailg47 is
        'SUB메시지헤더로그';

    comment on column tseailg47.eaisvcserno is
        'EAI서비스일련번호';

    comment on column tseailg47.logprcssserno is
        '로그처리일련번호';

    comment on column tseailg47.encode is
        'SUB메시지 엔코드';

    comment on column tseailg47.headerdata is
        'SUB메시지헤더';

    comment on column tseailg47.layoutname is
        'SUB메시지 레이아웃명';

    comment on column tseailg47.type is
        'SUB메시지 타입';

    create table tseaimn04 (
       eaibzwkdstcd varchar2(4 char) not null,
        userid varchar2(20 char) not null,
        primary key (eaibzwkdstcd, userid)
    );

    comment on table tseaimn04 is
        '거래 조회 사용자 업무코드';

    comment on column tseaimn04.eaibzwkdstcd is
        'EAI업무구분코드';

    create table tseaims01 (
       msg varchar2(12 char) not null,
        msgctnt varchar2(400 char),
        treatmatrctnt varchar2(400 char),
        primary key (msg)
    );

    comment on table tseaims01 is
        '에러코드 정보';

    comment on column tseaims01.msg is
        '메시지 코드';

    comment on column tseaims01.msgctnt is
        '메시지 텍스트';

    comment on column tseaims01.treatmatrctnt is
        '조치 방법';

    create table tseaims02 (
       eaisvcname varchar2(30 char) not null,
        refmsgidno number(10,0) not null,
        svcprcssno number(10,0) not null,
        refmsgidname varchar2(50 char),
        primary key (eaisvcname, refmsgidno, svcprcssno)
    );

    comment on table tseaims02 is
        'EAI서비스코드 참조메시지';

    comment on column tseaims02.eaisvcname is
        'EAI서비스코드';

    comment on column tseaims02.refmsgidno is
        '참조메세지번호';

    comment on column tseaims02.svcprcssno is
        '서비스처리순서';

    comment on column tseaims02.refmsgidname is
        '참조메시지ID명';

    create table tseaiqm01 (
       eaisevrinstncname varchar2(300 char) not null,
        nonsyncztranquename varchar2(100 char) not null,
        eaibzwkdstcd varchar2(4 char),
        eaiquebzwkctnt varchar2(200 char),
        eaiquebzwkdtalsctnt varchar2(400 char),
        eaiquecrtcnmvlval number(10,0),
        queusagdstcd varchar2(1 char),
        queuseyn varchar2(1 char),
        primary key (eaisevrinstncname, nonsyncztranquename)
    );

    comment on table tseaiqm01 is
        '비동기큐';

    comment on column tseaiqm01.eaisevrinstncname is
        '서버인스턴스명';

    comment on column tseaiqm01.nonsyncztranquename is
        '비동기거래큐명';

    comment on column tseaiqm01.eaibzwkdstcd is
        'EAI업무구분 코드';

    comment on column tseaiqm01.eaiquebzwkctnt is
        'EAI업무명';

    comment on column tseaiqm01.eaiquebzwkdtalsctnt is
        'EAI큐업무세부내용';

    comment on column tseaiqm01.eaiquecrtcnmvlval is
        'EAI큐임계치값';

    comment on column tseaiqm01.queusagdstcd is
        '구분코드';

    comment on column tseaiqm01.queuseyn is
        '사용여부코드';

    create table tseaiqm02 (
       quercvername varchar2(100 char) not null,
        bascquercveryn varchar2(1 char),
        eaisevrinstncname varchar2(300 char),
        nonsyncztranobstclquename varchar2(100 char),
        nonsyncztranquename varchar2(100 char),
        quemsgselctctnt varchar2(1000 char),
        quercvercnt number(10,0),
        quercverdtalsctnt varchar2(200 char),
        senddlayttmval number(10,0),
        sendretralnotms number(10,0),
        primary key (quercvername)
    );

    comment on table tseaiqm02 is
        '비동기큐 리스너';

    comment on column tseaiqm02.quercvername is
        '큐수신자';

    comment on column tseaiqm02.bascquercveryn is
        '기본큐수신자여부';

    comment on column tseaiqm02.eaisevrinstncname is
        '서버인스턴스명';

    comment on column tseaiqm02.nonsyncztranobstclquename is
        '비동기거래에러큐명';

    comment on column tseaiqm02.nonsyncztranquename is
        '비동기거래큐명';

    comment on column tseaiqm02.quemsgselctctnt is
        '큐메시지선택내용';

    comment on column tseaiqm02.quercvercnt is
        '큐수신자수';

    comment on column tseaiqm02.quercverdtalsctnt is
        '큐설명';

    comment on column tseaiqm02.senddlayttmval is
        '에러 발생 delay시간';

    comment on column tseaiqm02.sendretralnotms is
        '에러큐 retry수';

    create table tseairm06 (
       EAIBZWKDSTCD varchar2(4 char) not null,
        USERID varchar2(20 char) not null,
        savetype varchar2(1 char),
        primary key (EAIBZWKDSTCD, USERID)
    );

    comment on table tseairm06 is
        '사용자별 업무 권한';

    comment on column tseairm06.EAIBZWKDSTCD is
        '업무코드';

    comment on column tseairm06.USERID is
        '사용자 ID';

    comment on column tseairm06.savetype is
        '저장 권한';

    create table TSEAIRS01 (
       BASEYMD varchar2(8 char) not null,
        BASEHH varchar2(2 char) not null,
        BASEMM varchar2(2 char) not null,
        EAISEVRINSTNCNAME varchar2(300 char) not null,
        ADPTRGROUPNAME varchar2(50 char) not null,
        ADPTRNAME varchar2(50 char) not null,
        ADPTRTYPE varchar2(10 char),
        ADPTRIODSTCD varchar2(10 char),
        SESSACTIVECNT number(10,0) default 0,
        SESSTOTALCNT number(10,0) default 0,
        SESSMAXCNT number(10,0) default 0,
        SESSIDLECNT number(10,0) default 0,
        SESSUSAGERATE number(10,2) default 0.00,
        THRDACTIVECNT number(10,0) default 0,
        THRDMAXCNT number(10,0) default 0,
        THRDUSAGERATE number(10,2) default 0.00,
        CURRENTTXCNT number(10,0) default 0,
        REQUESTCNT number(10,0) default 0,
        ADPTRSTATUS varchar2(20 char),
        ADPTRSTARTSTATUS varchar2(20 char),
        primary key (BASEYMD, BASEHH, BASEMM, EAISEVRINSTNCNAME, ADPTRGROUPNAME, ADPTRNAME)
    );

    comment on table TSEAIRS01 is
        '어댑터 자원 이력';

    comment on column TSEAIRS01.BASEYMD is
        '기준일자 (YYYYMMDD)';

    comment on column TSEAIRS01.BASEHH is
        '기준시 (HH)';

    comment on column TSEAIRS01.BASEMM is
        '기준분 (MM)';

    comment on column TSEAIRS01.EAISEVRINSTNCNAME is
        '서버 인스턴스명';

    comment on column TSEAIRS01.ADPTRGROUPNAME is
        '어댑터 그룹명';

    comment on column TSEAIRS01.ADPTRNAME is
        '어댑터명';

    comment on column TSEAIRS01.ADPTRTYPE is
        '어댑터 유형 (SOC, SNA, HTT, WBT, RST 등)';

    comment on column TSEAIRS01.ADPTRIODSTCD is
        '어댑터 I/O 구분 (I:Inbound, O:Outbound)';

    comment on column TSEAIRS01.SESSACTIVECNT is
        '세션 Active 수';

    comment on column TSEAIRS01.SESSTOTALCNT is
        '세션 Total 수';

    comment on column TSEAIRS01.SESSMAXCNT is
        '세션 Max 수 (설정값)';

    comment on column TSEAIRS01.SESSIDLECNT is
        '세션 Idle 수';

    comment on column TSEAIRS01.SESSUSAGERATE is
        '세션 사용률 (%)';

    comment on column TSEAIRS01.THRDACTIVECNT is
        '스레드 Active 수';

    comment on column TSEAIRS01.THRDMAXCNT is
        '스레드 Max 수 (설정값)';

    comment on column TSEAIRS01.THRDUSAGERATE is
        '스레드 사용률 (%)';

    comment on column TSEAIRS01.CURRENTTXCNT is
        '처리중 TX 수';

    comment on column TSEAIRS01.REQUESTCNT is
        '요청 수 (누적)';

    comment on column TSEAIRS01.ADPTRSTATUS is
        '어댑터 상태 (normal/abnormal)';

    comment on column TSEAIRS01.ADPTRSTARTSTATUS is
        '어댑터 기동상태 (starting/stop)';

    create table TSEAIRS02 (
       ALARMYMD varchar2(14 char) not null,
        EAISEVRINSTNCNAME varchar2(300 char) not null,
        ADPTRBZWKGROUPNAME varchar2(50 char) not null,
        ADPTRBZWKNAME varchar2(50 char) not null,
        ALARMTYPE varchar2(10 char) not null,
        USAGERATE number(5,1),
        THRESHOLDRATE number(5,1),
        ACTIVECNT number(10,0) default 0,
        MAXCNT number(10,0) default 0,
        SMSSENDYN varchar2(1 char) default 'N',
        SENDMSG varchar2(500 char),
        primary key (ALARMYMD, EAISEVRINSTNCNAME, ADPTRBZWKGROUPNAME, ADPTRBZWKNAME, ALARMTYPE)
    );

    comment on table TSEAIRS02 is
        '어댑터 자원 알람 이력';

    comment on column TSEAIRS02.ALARMYMD is
        '알람 발생일시 (yyyyMMddHHmmss)';

    comment on column TSEAIRS02.EAISEVRINSTNCNAME is
        '서버 인스턴스명';

    comment on column TSEAIRS02.ADPTRBZWKGROUPNAME is
        '어댑터 그룹명';

    comment on column TSEAIRS02.ADPTRBZWKNAME is
        '어댑터명';

    comment on column TSEAIRS02.ALARMTYPE is
        '알람 유형 (SESSION / THREAD)';

    comment on column TSEAIRS02.USAGERATE is
        '사용률 (%)';

    comment on column TSEAIRS02.THRESHOLDRATE is
        '임계치 (%)';

    comment on column TSEAIRS02.ACTIVECNT is
        'Active 수';

    comment on column TSEAIRS02.MAXCNT is
        'Max 수';

    comment on column TSEAIRS02.SMSSENDYN is
        'SMS 발송 여부 (Y/N)';

    comment on column TSEAIRS02.SENDMSG is
        '발송 메시지';

    create table tseaism01 (
       userid varchar2(100 char) not null,
        brn_cd varchar2(10 char),
        brn_name varchar2(200 char),
        create_time varchar2(14 char),
        rofc_cd varchar2(10 char),
        session_id varchar2(150 char),
        session_status varchar2(10 char),
        terminal_id varchar2(30 char),
        user_name varchar2(30 char),
        wsoc_instance varchar2(30 char),
        wsoc_remote_addr varchar2(40 char),
        wsoc_session_status varchar2(10 char),
        primary key (userid)
    );

    comment on table tseaism01 is
        '세션정보';

    comment on column tseaism01.userid is
        '로그인아이디';

    comment on column tseaism01.brn_cd is
        '부서코드';

    comment on column tseaism01.brn_name is
        '지점코드';

    comment on column tseaism01.create_time is
        '생성시간';

    comment on column tseaism01.rofc_cd is
        '메시지 코드';

    comment on column tseaism01.session_id is
        '세션ID';

    comment on column tseaism01.session_status is
        '세션상태';

    comment on column tseaism01.terminal_id is
        '터미널ID';

    comment on column tseaism01.user_name is
        '사용자 이름';

    comment on column tseaism01.wsoc_instance is
        '웹소켓 인스턴스';

    comment on column tseaism01.wsoc_remote_addr is
        '웹소켓 원격IP';

    comment on column tseaism01.wsoc_session_status is
        '웹소켓 세션상태';

    create table tseaism02 (
       guid varchar2(150 char) not null,
        push_datetime varchar2(14 char),
        push_dvsn_cd varchar2(1 char),
        push_target varchar2(1000 char),
        push_target_count number(10,0),
        primary key (guid)
    );

    comment on table tseaism02 is
        'PUSH 정보';

    comment on column tseaism02.guid is
        'GUID';

    comment on column tseaism02.push_datetime is
        'PUSH 발생시간';

    comment on column tseaism02.push_dvsn_cd is
        'PUSH 구분코드';

    comment on column tseaism02.push_target is
        'PUSH 수신자리스트';

    comment on column tseaism02.push_target_count is
        'PUSH 수신자수';

    create table tseaism03 (
       guid varchar2(150 char) not null,
        error_content varchar2(4000 char),
        instance_id varchar2(30 char),
        push_datetime varchar2(14 char),
        push_result varchar2(10 char),
        session_id varchar2(150 char),
        userid varchar2(30 char),
        wsoc_remote_addr varchar2(40 char),
        primary key (guid)
    );

    comment on table tseaism03 is
        'PUSH 상세정보';

    comment on column tseaism03.guid is
        'GUID';

    comment on column tseaism03.error_content is
        '에러내용';

    comment on column tseaism03.instance_id is
        '인스턴스ID';

    comment on column tseaism03.push_datetime is
        'PUSH 송신시간';

    comment on column tseaism03.push_result is
        'PUSH 결과';

    comment on column tseaism03.session_id is
        '세션ID';

    comment on column tseaism03.userid is
        '사용자ID';

    comment on column tseaism03.wsoc_remote_addr is
        '웹소켓IP';

    create table tseaism04 (
       terminal_no varchar2(30 char) not null,
        brn_cd varchar2(10 char),
        brn_name varchar2(200 char),
        create_time varchar2(14 char),
        rofc_cd varchar2(10 char),
        soc_instance varchar2(30 char),
        soc_remote_addr varchar2(40 char),
        soc_session_status varchar2(10 char),
        primary key (terminal_no)
    );

    comment on table tseaism04 is
        '단말정보';

    comment on column tseaism04.terminal_no is
        '단말번호';

    comment on column tseaism04.brn_cd is
        '부서코드';

    comment on column tseaism04.brn_name is
        '부서명';

    comment on column tseaism04.create_time is
        '생성시간';

    comment on column tseaism04.rofc_cd is
        'ROFC번호';

    comment on column tseaism04.soc_instance is
        '소켓인스턴스';

    comment on column tseaism04.soc_remote_addr is
        '소켓 원격IP';

    comment on column tseaism04.soc_session_status is
        '소켓 세션상태';

    create table tseaism05 (
       historyid varchar2(40 char) not null,
        body varchar2(1000 char),
        guid varchar2(38 char),
        historydstcd varchar2(10 char),
        rspnsrsltdvsn varchar2(1 char),
        trantime varchar2(20 char),
        userid varchar2(20 char),
        uuid varchar2(40 char),
        primary key (historyid)
    );

    comment on table tseaism05 is
        '세션정보 이력';

    comment on column tseaism05.historyid is
        '세션이력ID';

    comment on column tseaism05.body is
        '세션정보';

    comment on column tseaism05.guid is
        'GUID';

    comment on column tseaism05.historydstcd is
        '구분코드';

    comment on column tseaism05.rspnsrsltdvsn is
        '응답결과구분';

    comment on column tseaism05.trantime is
        '처리시간';

    comment on column tseaism05.userid is
        '로그인아이디';

    comment on column tseaism05.uuid is
        'UUID';

    create table tseaisq01 (
       sequence_name varchar2(255 char) not null,
        next_val number(19,0),
        primary key (sequence_name)
    );

    create table tseaisr01 (
       basehh varchar2(2 char) not null,
        basehhmm varchar2(4 char) not null,
        baseymd varchar2(8 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisevrinstncname varchar2(300 char) not null,
        eaisvcname varchar2(30 char) not null,
        eaiprcssttmval double precision,
        eaipsvprcssttmval double precision,
        eaitotalprcssttmval double precision,
        errznoitm number(19,0),
        nomalnoitm number(19,0),
        toutnoitm number(19,0),
        wholprcssnoitm number(19,0),
        primary key (basehh, basehhmm, baseymd, eaibzwkdstcd, eaisevrinstncname, eaisvcname)
    );

    comment on table tseaisr01 is
        '통계';

    create table tseaisr02 (
       basehh varchar2(2 char) not null,
        basehhmm varchar2(4 char) not null,
        baseymd varchar2(8 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisevrinstncname varchar2(300 char) not null,
        eaisvcname varchar2(30 char) not null,
        intfacsendtrancd varchar2(100 char) not null,
        eaiprcssttmval number(10,6),
        eaipsvprcssttmval number(10,6),
        eaitotalprcssttmval number(10,6),
        errznoitm number(10,0),
        nomalnoitm number(10,0),
        toutnoitm number(10,0),
        wholprcssnoitm number(10,0),
        primary key (basehh, basehhmm, baseymd, eaibzwkdstcd, eaisevrinstncname, eaisvcname, intfacsendtrancd)
    );

    comment on table tseaisr02 is
        '통계';

    create table tseaisr04 (
       adptrbzwkgroupname varchar2(50 char) not null,
        basehh varchar2(2 char) not null,
        basehhmm varchar2(4 char) not null,
        baseymd varchar2(8 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisevrinstncname varchar2(300 char) not null,
        eaisvcname varchar2(30 char) not null,
        eaiprcssttmval number(10,6),
        eaipsvprcssttmval number(10,6),
        eaitotalprcssttmval number(10,6),
        errznoitm number(10,0),
        nomalnoitm number(10,0),
        toutnoitm number(10,0),
        wholprcssnoitm number(10,0),
        primary key (adptrbzwkgroupname, basehh, basehhmm, baseymd, eaibzwkdstcd, eaisevrinstncname, eaisvcname)
    );

    comment on table tseaisr04 is
        '통계';

    create table tseaist01 (
       statcjobcycldstcd varchar2(1 char) not null,
        statcjobymd varchar2(8 char) not null,
        errmsg varchar2(4000 char),
        statcjobendhms varchar2(16 char),
        statcjobstarthms varchar2(16 char) not null,
        sucssyn varchar2(1 char),
        primary key (statcjobcycldstcd, statcjobymd)
    );

    comment on table tseaist01 is
        '통계작업상태';

    comment on column tseaist01.statcjobcycldstcd is
        '통계작업구분코드';

    comment on column tseaist01.statcjobymd is
        '통계작업년월일';

    comment on column tseaist01.errmsg is
        '에러메세지';

    comment on column tseaist01.statcjobendhms is
        '통계작업종료시각';

    comment on column tseaist01.statcjobstarthms is
        '통계작업시작시각';

    comment on column tseaist01.sucssyn is
        '성공여부코드';

    create table tseaist02 (
       chnlmdiadstcd varchar2(4 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisvcname varchar2(30 char) not null,
        intfacptrncd varchar2(2 char) not null,
        logprcssserno varchar2(3 char) not null,
        statcymd varchar2(8 char) not null,
        stndmsguseyn varchar2(1 char) not null,
        s0hherrnoitm number(19,0),
        s0hhrspnsavgval number(10,3),
        s0hhrspnsmaxval number(10,3),
        s0hhtrsmtnoitm number(19,0),
        s10hherrnoitm number(19,0),
        s10hhrspnsavgval number(10,3),
        s10hhrspnsmaxval number(10,3),
        s10hhtrsmtnoitm number(19,0),
        s11hherrnoitm number(19,0),
        s11hhrspnsavgval number(10,3),
        s11hhrspnsmaxval number(10,3),
        s11hhtrsmtnoitm number(19,0),
        s12hherrnoitm number(19,0),
        s12hhrspnsavgval number(10,3),
        s12hhrspnsmaxval number(10,3),
        s12hhtrsmtnoitm number(19,0),
        s13hherrnoitm number(19,0),
        s13hhrspnsavgval number(10,3),
        s13hhrspnsmaxval number(10,3),
        s13hhtrsmtnoitm number(19,0),
        s14hherrnoitm number(19,0),
        s14hhrspnsavgval number(10,3),
        s14hhrspnsmaxval number(10,3),
        s14hhtrsmtnoitm number(19,0),
        s15hherrnoitm number(19,0),
        s15hhrspnsavgval number(10,3),
        s15hhrspnsmaxval number(10,3),
        s15hhtrsmtnoitm number(19,0),
        s16hherrnoitm number(19,0),
        s16hhrspnsavgval number(10,3),
        s16hhrspnsmaxval number(10,3),
        s16hhtrsmtnoitm number(19,0),
        s17hherrnoitm number(19,0),
        s17hhrspnsavgval number(10,3),
        s17hhrspnsmaxval number(10,3),
        s17hhtrsmtnoitm number(19,0),
        s18hherrnoitm number(19,0),
        s18hhrspnsavgval number(10,3),
        s18hhrspnsmaxval number(10,3),
        s18hhtrsmtnoitm number(19,0),
        s19hherrnoitm number(19,0),
        s19hhrspnsavgval number(10,3),
        s19hhrspnsmaxval number(10,3),
        s19hhtrsmtnoitm number(19,0),
        s1hherrnoitm number(19,0),
        s1hhrspnsavgval number(10,3),
        s1hhrspnsmaxval number(10,3),
        s1hhtrsmtnoitm number(19,0),
        s20hherrnoitm number(19,0),
        s20hhrspnsavgval number(10,3),
        s20hhrspnsmaxval number(10,3),
        s20hhtrsmtnoitm number(19,0),
        s21hherrnoitm number(19,0),
        s21hhrspnsavgval number(10,3),
        s21hhrspnsmaxval number(10,3),
        s21hhtrsmtnoitm number(19,0),
        s22hherrnoitm number(19,0),
        s22hhrspnsavgval number(10,3),
        s22hhrspnsmaxval number(10,3),
        s22hhtrsmtnoitm number(19,0),
        s23hherrnoitm number(19,0),
        s23hhrspnsavgval number(10,3),
        s23hhrspnsmaxval number(10,3),
        s23hhtrsmtnoitm number(19,0),
        s2hherrnoitm number(19,0),
        s2hhrspnsavgval number(10,3),
        s2hhrspnsmaxval number(10,3),
        s2hhtrsmtnoitm number(19,0),
        s3hherrnoitm number(19,0),
        s3hhrspnsavgval number(10,3),
        s3hhrspnsmaxval number(10,3),
        s3hhtrsmtnoitm number(19,0),
        s4hherrnoitm number(19,0),
        s4hhrspnsavgval number(10,3),
        s4hhrspnsmaxval number(10,3),
        s4hhtrsmtnoitm number(19,0),
        s5hherrnoitm number(19,0),
        s5hhrspnsavgval number(10,3),
        s5hhrspnsmaxval number(10,3),
        s5hhtrsmtnoitm number(19,0),
        s6hherrnoitm number(19,0),
        s6hhrspnsavgval number(10,3),
        s6hhrspnsmaxval number(10,3),
        s6hhtrsmtnoitm number(19,0),
        s7hherrnoitm number(19,0),
        s7hhrspnsavgval number(10,3),
        s7hhrspnsmaxval number(10,3),
        s7hhtrsmtnoitm number(19,0),
        s8hherrnoitm number(19,0),
        s8hhrspnsavgval number(10,3),
        s8hhrspnsmaxval number(10,3),
        s8hhtrsmtnoitm number(19,0),
        s9hherrnoitm number(19,0),
        s9hhrspnsavgval number(10,3),
        s9hhrspnsmaxval number(10,3),
        s9hhtrsmtnoitm number(19,0),
        primary key (chnlmdiadstcd, eaibzwkdstcd, eaisvcname, intfacptrncd, logprcssserno, statcymd, stndmsguseyn)
    );

    comment on table tseaist02 is
        '시간대별통계';

    comment on column tseaist02.chnlmdiadstcd is
        '채널매체구분코드';

    comment on column tseaist02.eaibzwkdstcd is
        '업무명';

    comment on column tseaist02.eaisvcname is
        'EAI서비스명';

    comment on column tseaist02.intfacptrncd is
        '인터페이스 유형';

    comment on column tseaist02.logprcssserno is
        '거래단계';

    comment on column tseaist02.statcymd is
        '기준년월';

    comment on column tseaist02.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseaist02.s0hherrnoitm is
        '0시 오류건수';

    comment on column tseaist02.s0hhrspnsavgval is
        '0시 응답평균값';

    comment on column tseaist02.s0hhrspnsmaxval is
        '0시 응답최대값';

    comment on column tseaist02.s0hhtrsmtnoitm is
        '0시 전송건수';

    comment on column tseaist02.s10hherrnoitm is
        '10시 오류건수';

    comment on column tseaist02.s10hhrspnsavgval is
        '10시 응답평균값';

    comment on column tseaist02.s10hhrspnsmaxval is
        '10시 응답최대값';

    comment on column tseaist02.s10hhtrsmtnoitm is
        '10시 전송건수';

    comment on column tseaist02.s11hherrnoitm is
        '11시 오류건수';

    comment on column tseaist02.s11hhrspnsavgval is
        '11시 응답평균값';

    comment on column tseaist02.s11hhrspnsmaxval is
        '11시 응답최대값';

    comment on column tseaist02.s11hhtrsmtnoitm is
        '11시 전송건수';

    comment on column tseaist02.s12hherrnoitm is
        '12시 오류건수';

    comment on column tseaist02.s12hhrspnsavgval is
        '12시 응답평균값';

    comment on column tseaist02.s12hhrspnsmaxval is
        '12시 응답최대값';

    comment on column tseaist02.s12hhtrsmtnoitm is
        '12시 전송건수';

    comment on column tseaist02.s13hherrnoitm is
        '13시 오류건수';

    comment on column tseaist02.s13hhrspnsavgval is
        '13시 응답평균값';

    comment on column tseaist02.s13hhrspnsmaxval is
        '13시 응답최대값';

    comment on column tseaist02.s13hhtrsmtnoitm is
        '13시 전송건수';

    comment on column tseaist02.s14hherrnoitm is
        '14시 오류건수';

    comment on column tseaist02.s14hhrspnsavgval is
        '14시 응답평균값';

    comment on column tseaist02.s14hhrspnsmaxval is
        '14시 응답최대값';

    comment on column tseaist02.s14hhtrsmtnoitm is
        '14시 전송건수';

    comment on column tseaist02.s15hherrnoitm is
        '15시 오류건수';

    comment on column tseaist02.s15hhrspnsavgval is
        '15시 응답평균값';

    comment on column tseaist02.s15hhrspnsmaxval is
        '15시 응답최대값';

    comment on column tseaist02.s15hhtrsmtnoitm is
        '15시 전송건수';

    comment on column tseaist02.s16hherrnoitm is
        '16시 오류건수';

    comment on column tseaist02.s16hhrspnsavgval is
        '16시 응답평균값';

    comment on column tseaist02.s16hhrspnsmaxval is
        '16시 응답최대값';

    comment on column tseaist02.s16hhtrsmtnoitm is
        '16시 전송건수';

    comment on column tseaist02.s17hherrnoitm is
        '17시 오류건수';

    comment on column tseaist02.s17hhrspnsavgval is
        '17시 응답평균값';

    comment on column tseaist02.s17hhrspnsmaxval is
        '17시 응답최대값';

    comment on column tseaist02.s17hhtrsmtnoitm is
        '17시 전송건수';

    comment on column tseaist02.s18hherrnoitm is
        '18시 오류건수';

    comment on column tseaist02.s18hhrspnsavgval is
        '18시 응답평균값';

    comment on column tseaist02.s18hhrspnsmaxval is
        '18시 응답최대값';

    comment on column tseaist02.s18hhtrsmtnoitm is
        '18시 전송건수';

    comment on column tseaist02.s19hherrnoitm is
        '19시 오류건수';

    comment on column tseaist02.s19hhrspnsavgval is
        '19시 응답평균값';

    comment on column tseaist02.s19hhrspnsmaxval is
        '19시 응답최대값';

    comment on column tseaist02.s19hhtrsmtnoitm is
        '19시 전송건수';

    comment on column tseaist02.s1hherrnoitm is
        '1시 오류건수';

    comment on column tseaist02.s1hhrspnsavgval is
        '1시 응답평균값';

    comment on column tseaist02.s1hhrspnsmaxval is
        '1시 응답최대값';

    comment on column tseaist02.s1hhtrsmtnoitm is
        '1시 전송건수';

    comment on column tseaist02.s20hherrnoitm is
        '20시 오류건수';

    comment on column tseaist02.s20hhrspnsavgval is
        '20시 응답평균값';

    comment on column tseaist02.s20hhrspnsmaxval is
        '20시 응답최대값';

    comment on column tseaist02.s20hhtrsmtnoitm is
        '20시 전송건수';

    comment on column tseaist02.s21hherrnoitm is
        '21시 오류건수';

    comment on column tseaist02.s21hhrspnsavgval is
        '21시 응답평균값';

    comment on column tseaist02.s21hhrspnsmaxval is
        '21시 응답최대값';

    comment on column tseaist02.s21hhtrsmtnoitm is
        '21시 전송건수';

    comment on column tseaist02.s22hherrnoitm is
        '22시 오류건수';

    comment on column tseaist02.s22hhrspnsavgval is
        '22시 응답평균값';

    comment on column tseaist02.s22hhrspnsmaxval is
        '22시 응답최대값';

    comment on column tseaist02.s22hhtrsmtnoitm is
        '22시 전송건수';

    comment on column tseaist02.s23hherrnoitm is
        '23시 오류건수';

    comment on column tseaist02.s23hhrspnsavgval is
        '23시 응답평균값';

    comment on column tseaist02.s23hhrspnsmaxval is
        '23시 응답최대값';

    comment on column tseaist02.s23hhtrsmtnoitm is
        '23시 전송건수';

    comment on column tseaist02.s2hherrnoitm is
        '2시 오류건수';

    comment on column tseaist02.s2hhrspnsavgval is
        '2시 응답평균값';

    comment on column tseaist02.s2hhrspnsmaxval is
        '2시 응답최대값';

    comment on column tseaist02.s2hhtrsmtnoitm is
        '2시 전송건수';

    comment on column tseaist02.s3hherrnoitm is
        '3시 오류건수';

    comment on column tseaist02.s3hhrspnsavgval is
        '3시 응답평균값';

    comment on column tseaist02.s3hhrspnsmaxval is
        '3시 응답최대값';

    comment on column tseaist02.s3hhtrsmtnoitm is
        '3시 전송건수';

    comment on column tseaist02.s4hherrnoitm is
        '4시 오류건수';

    comment on column tseaist02.s4hhrspnsavgval is
        '4시 응답평균값';

    comment on column tseaist02.s4hhrspnsmaxval is
        '4시 응답최대값';

    comment on column tseaist02.s4hhtrsmtnoitm is
        '4시 전송건수';

    comment on column tseaist02.s5hherrnoitm is
        '5시 오류건수';

    comment on column tseaist02.s5hhrspnsavgval is
        '5시 응답평균값';

    comment on column tseaist02.s5hhrspnsmaxval is
        '5시 응답최대값';

    comment on column tseaist02.s5hhtrsmtnoitm is
        '5시 전송건수';

    comment on column tseaist02.s6hherrnoitm is
        '6시 오류건수';

    comment on column tseaist02.s6hhrspnsavgval is
        '6시 응답평균값';

    comment on column tseaist02.s6hhrspnsmaxval is
        '6시 응답최대값';

    comment on column tseaist02.s6hhtrsmtnoitm is
        '6시 전송건수';

    comment on column tseaist02.s7hherrnoitm is
        '7시 오류건수';

    comment on column tseaist02.s7hhrspnsavgval is
        '7시 응답평균값';

    comment on column tseaist02.s7hhrspnsmaxval is
        '7시 응답최대값';

    comment on column tseaist02.s7hhtrsmtnoitm is
        '7시 전송건수';

    comment on column tseaist02.s8hherrnoitm is
        '8시 오류건수';

    comment on column tseaist02.s8hhrspnsavgval is
        '8시 응답평균값';

    comment on column tseaist02.s8hhrspnsmaxval is
        '8시 응답최대값';

    comment on column tseaist02.s8hhtrsmtnoitm is
        '8시 전송건수';

    comment on column tseaist02.s9hherrnoitm is
        '9시 오류건수';

    comment on column tseaist02.s9hhrspnsavgval is
        '9시 응답평균값';

    comment on column tseaist02.s9hhrspnsmaxval is
        '9시 응답최대값';

    comment on column tseaist02.s9hhtrsmtnoitm is
        '9시 전송건수';

    create table tseaist03 (
       chnlmdiadstcd varchar2(4 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisvcname varchar2(30 char) not null,
        intfacptrncd varchar2(2 char) not null,
        logprcssserno varchar2(3 char) not null,
        statcym varchar2(6 char) not null,
        stndmsguseyn varchar2(1 char) not null,
        s10dderrnoitm number(19,0),
        s10ddrspnsavgval number(10,3),
        s10ddtrsmtnoitm number(19,0),
        s11dderrnoitm number(19,0),
        s11ddrspnsavgval number(10,3),
        s11ddtrsmtnoitm number(19,0),
        s12dderrnoitm number(19,0),
        s12ddrspnsavgval number(10,3),
        s12ddtrsmtnoitm number(19,0),
        s13dderrnoitm number(19,0),
        s13ddrspnsavgval number(10,3),
        s13ddtrsmtnoitm number(19,0),
        s14dderrnoitm number(19,0),
        s14ddrspnsavgval number(10,3),
        s14ddtrsmtnoitm number(19,0),
        s15dderrnoitm number(19,0),
        s15ddrspnsavgval number(10,3),
        s15ddtrsmtnoitm number(19,0),
        s16dderrnoitm number(19,0),
        s16ddrspnsavgval number(10,3),
        s16ddtrsmtnoitm number(19,0),
        s17dderrnoitm number(19,0),
        s17ddrspnsavgval number(10,3),
        s17ddtrsmtnoitm number(19,0),
        s18dderrnoitm number(19,0),
        s18ddrspnsavgval number(10,3),
        s18ddtrsmtnoitm number(19,0),
        s19dderrnoitm number(19,0),
        s19ddrspnsavgval number(10,3),
        s19ddtrsmtnoitm number(19,0),
        s1dderrnoitm number(19,0),
        s1ddrspnsavgval number(10,3),
        s1ddtrsmtnoitm number(19,0),
        s20dderrnoitm number(19,0),
        s20ddrspnsavgval number(10,3),
        s20ddtrsmtnoitm number(19,0),
        s21dderrnoitm number(19,0),
        s21ddrspnsavgval number(10,3),
        s21ddtrsmtnoitm number(19,0),
        s22dderrnoitm number(19,0),
        s22ddrspnsavgval number(10,3),
        s22ddtrsmtnoitm number(19,0),
        s23dderrnoitm number(19,0),
        s23ddrspnsavgval number(10,3),
        s23ddtrsmtnoitm number(19,0),
        s24dderrnoitm number(19,0),
        s24ddrspnsavgval number(10,3),
        s24ddtrsmtnoitm number(19,0),
        s25dderrnoitm number(19,0),
        s25ddrspnsavgval number(10,3),
        s25ddtrsmtnoitm number(19,0),
        s26dderrnoitm number(19,0),
        s26ddrspnsavgval number(10,3),
        s26ddtrsmtnoitm number(19,0),
        s27dderrnoitm number(19,0),
        s27ddrspnsavgval number(10,3),
        s27ddtrsmtnoitm number(19,0),
        s28dderrnoitm number(19,0),
        s28ddrspnsavgval number(10,3),
        s28ddtrsmtnoitm number(19,0),
        s29dderrnoitm number(19,0),
        s29ddrspnsavgval number(10,3),
        s29ddtrsmtnoitm number(19,0),
        s2dderrnoitm number(19,0),
        s2ddrspnsavgval number(10,3),
        s2ddtrsmtnoitm number(19,0),
        s30dderrnoitm number(19,0),
        s30ddrspnsavgval number(10,3),
        s30ddtrsmtnoitm number(19,0),
        s31dderrnoitm number(19,0),
        s31ddrspnsavgval number(10,3),
        s31ddtrsmtnoitm number(19,0),
        s3dderrnoitm number(19,0),
        s3ddrspnsavgval number(10,3),
        s3ddtrsmtnoitm number(19,0),
        s4dderrnoitm number(19,0),
        s4ddrspnsavgval number(10,3),
        s4ddtrsmtnoitm number(19,0),
        s5dderrnoitm number(19,0),
        s5ddrspnsavgval number(10,3),
        s5ddtrsmtnoitm number(19,0),
        s6dderrnoitm number(19,0),
        s6ddrspnsavgval number(10,3),
        s6ddtrsmtnoitm number(19,0),
        s7dderrnoitm number(19,0),
        s7ddrspnsavgval number(10,3),
        s7ddtrsmtnoitm number(19,0),
        s8dderrnoitm number(19,0),
        s8ddrspnsavgval number(10,3),
        s8ddtrsmtnoitm number(19,0),
        s9dderrnoitm number(19,0),
        s9ddrspnsavgval number(10,3),
        s9ddtrsmtnoitm number(19,0),
        primary key (chnlmdiadstcd, eaibzwkdstcd, eaisvcname, intfacptrncd, logprcssserno, statcym, stndmsguseyn)
    );

    comment on table tseaist03 is
        '일별통계';

    comment on column tseaist03.chnlmdiadstcd is
        '채널매체구분코드';

    comment on column tseaist03.eaibzwkdstcd is
        '업무명';

    comment on column tseaist03.eaisvcname is
        'EAI서비스명';

    comment on column tseaist03.intfacptrncd is
        '인터페이스 유형';

    comment on column tseaist03.logprcssserno is
        '거래단계';

    comment on column tseaist03.statcym is
        '기준년월';

    comment on column tseaist03.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseaist03.s10dderrnoitm is
        '10일 오류건수';

    comment on column tseaist03.s10ddrspnsavgval is
        '10일 응답평균값';

    comment on column tseaist03.s10ddtrsmtnoitm is
        '10일 전송건수';

    comment on column tseaist03.s11dderrnoitm is
        '11일 오류건수';

    comment on column tseaist03.s11ddrspnsavgval is
        '11일 응답평균값';

    comment on column tseaist03.s11ddtrsmtnoitm is
        '11일 전송건수';

    comment on column tseaist03.s12dderrnoitm is
        '12일 오류건수';

    comment on column tseaist03.s12ddrspnsavgval is
        '12일 응답평균값';

    comment on column tseaist03.s12ddtrsmtnoitm is
        '12일 전송건수';

    comment on column tseaist03.s13dderrnoitm is
        '13일 오류건수';

    comment on column tseaist03.s13ddrspnsavgval is
        '13일 응답평균값';

    comment on column tseaist03.s13ddtrsmtnoitm is
        '13일 전송건수';

    comment on column tseaist03.s14dderrnoitm is
        '14일 오류건수';

    comment on column tseaist03.s14ddrspnsavgval is
        '14일 응답평균값';

    comment on column tseaist03.s14ddtrsmtnoitm is
        '14일 전송건수';

    comment on column tseaist03.s15dderrnoitm is
        '15일 오류건수';

    comment on column tseaist03.s15ddrspnsavgval is
        '15일 응답평균값';

    comment on column tseaist03.s15ddtrsmtnoitm is
        '15일 전송건수';

    comment on column tseaist03.s16dderrnoitm is
        '16일 오류건수';

    comment on column tseaist03.s16ddrspnsavgval is
        '16일 응답평균값';

    comment on column tseaist03.s16ddtrsmtnoitm is
        '16일 전송건수';

    comment on column tseaist03.s17dderrnoitm is
        '17일 오류건수';

    comment on column tseaist03.s17ddrspnsavgval is
        '17일 응답평균값';

    comment on column tseaist03.s17ddtrsmtnoitm is
        '17일 전송건수';

    comment on column tseaist03.s18dderrnoitm is
        '18일 오류건수';

    comment on column tseaist03.s18ddrspnsavgval is
        '18일 응답평균값';

    comment on column tseaist03.s18ddtrsmtnoitm is
        '18일 전송건수';

    comment on column tseaist03.s19dderrnoitm is
        '19일 오류건수';

    comment on column tseaist03.s19ddrspnsavgval is
        '19일 응답평균값';

    comment on column tseaist03.s19ddtrsmtnoitm is
        '19일 전송건수';

    comment on column tseaist03.s1dderrnoitm is
        '1일 오류건수';

    comment on column tseaist03.s1ddrspnsavgval is
        '1일 응답평균값';

    comment on column tseaist03.s1ddtrsmtnoitm is
        '1일 전송건수';

    comment on column tseaist03.s20dderrnoitm is
        '20일 오류건수';

    comment on column tseaist03.s20ddrspnsavgval is
        '20일 응답평균값';

    comment on column tseaist03.s20ddtrsmtnoitm is
        '20일 전송건수';

    comment on column tseaist03.s21dderrnoitm is
        '21일 오류건수';

    comment on column tseaist03.s21ddrspnsavgval is
        '21일 응답평균값';

    comment on column tseaist03.s21ddtrsmtnoitm is
        '21일 전송건수';

    comment on column tseaist03.s22dderrnoitm is
        '22일 오류건수';

    comment on column tseaist03.s22ddrspnsavgval is
        '22일 응답평균값';

    comment on column tseaist03.s22ddtrsmtnoitm is
        '22일 전송건수';

    comment on column tseaist03.s23dderrnoitm is
        '23일 오류건수';

    comment on column tseaist03.s23ddrspnsavgval is
        '23일 응답평균값';

    comment on column tseaist03.s23ddtrsmtnoitm is
        '23일 전송건수';

    comment on column tseaist03.s24dderrnoitm is
        '24일 오류건수';

    comment on column tseaist03.s24ddrspnsavgval is
        '24일 응답평균값';

    comment on column tseaist03.s24ddtrsmtnoitm is
        '24일 전송건수';

    comment on column tseaist03.s25dderrnoitm is
        '25일 오류건수';

    comment on column tseaist03.s25ddrspnsavgval is
        '25일 응답평균값';

    comment on column tseaist03.s25ddtrsmtnoitm is
        '25일 전송건수';

    comment on column tseaist03.s26dderrnoitm is
        '26일 오류건수';

    comment on column tseaist03.s26ddrspnsavgval is
        '26일 응답평균값';

    comment on column tseaist03.s26ddtrsmtnoitm is
        '26일 전송건수';

    comment on column tseaist03.s27dderrnoitm is
        '27일 오류건수';

    comment on column tseaist03.s27ddrspnsavgval is
        '27일 응답평균값';

    comment on column tseaist03.s27ddtrsmtnoitm is
        '27일 전송건수';

    comment on column tseaist03.s28dderrnoitm is
        '28일 오류건수';

    comment on column tseaist03.s28ddrspnsavgval is
        '28일 응답평균값';

    comment on column tseaist03.s28ddtrsmtnoitm is
        '28일 전송건수';

    comment on column tseaist03.s29dderrnoitm is
        '29일 오류건수';

    comment on column tseaist03.s29ddrspnsavgval is
        '29일 응답평균값';

    comment on column tseaist03.s29ddtrsmtnoitm is
        '29일 전송건수';

    comment on column tseaist03.s2dderrnoitm is
        '2일 오류건수';

    comment on column tseaist03.s2ddrspnsavgval is
        '2일 응답평균값';

    comment on column tseaist03.s2ddtrsmtnoitm is
        '2일 전송건수';

    comment on column tseaist03.s30dderrnoitm is
        '30일 오류건수';

    comment on column tseaist03.s30ddrspnsavgval is
        '30일 응답평균값';

    comment on column tseaist03.s30ddtrsmtnoitm is
        '30일 전송건수';

    comment on column tseaist03.s31dderrnoitm is
        '31일 오류건수';

    comment on column tseaist03.s31ddrspnsavgval is
        '31일 응답평균값';

    comment on column tseaist03.s31ddtrsmtnoitm is
        '31일 전송건수';

    comment on column tseaist03.s3dderrnoitm is
        '3일 오류건수';

    comment on column tseaist03.s3ddrspnsavgval is
        '3일 응답평균값';

    comment on column tseaist03.s3ddtrsmtnoitm is
        '3일 전송건수';

    comment on column tseaist03.s4dderrnoitm is
        '4일 오류건수';

    comment on column tseaist03.s4ddrspnsavgval is
        '4일 응답평균값';

    comment on column tseaist03.s4ddtrsmtnoitm is
        '4일 전송건수';

    comment on column tseaist03.s5dderrnoitm is
        '5일 오류건수';

    comment on column tseaist03.s5ddrspnsavgval is
        '5일 응답평균값';

    comment on column tseaist03.s5ddtrsmtnoitm is
        '5일 전송건수';

    comment on column tseaist03.s6dderrnoitm is
        '6일 오류건수';

    comment on column tseaist03.s6ddrspnsavgval is
        '6일 응답평균값';

    comment on column tseaist03.s6ddtrsmtnoitm is
        '6일 전송건수';

    comment on column tseaist03.s7dderrnoitm is
        '7일 오류건수';

    comment on column tseaist03.s7ddrspnsavgval is
        '7일 응답평균값';

    comment on column tseaist03.s7ddtrsmtnoitm is
        '7일 전송건수';

    comment on column tseaist03.s8dderrnoitm is
        '8일 오류건수';

    comment on column tseaist03.s8ddrspnsavgval is
        '8일 응답평균값';

    comment on column tseaist03.s8ddtrsmtnoitm is
        '8일 전송건수';

    comment on column tseaist03.s9dderrnoitm is
        '9일 오류건수';

    comment on column tseaist03.s9ddrspnsavgval is
        '9일 응답평균값';

    comment on column tseaist03.s9ddtrsmtnoitm is
        '9일 전송건수';

    create table tseaist04 (
       chnlmdiadstcd varchar2(4 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisvcname varchar2(30 char) not null,
        intfacptrncd varchar2(2 char) not null,
        logprcssserno varchar2(3 char) not null,
        statcym varchar2(6 char) not null,
        stndmsguseyn varchar2(1 char) not null,
        s10mnerrnoitm number(19,0),
        s10mnrspnsavgval number(10,3),
        s10mntrsmtnoitm number(19,0),
        s11mnerrnoitm number(19,0),
        s11mnrspnsavgval number(10,3),
        s11mntrsmtnoitm number(19,0),
        s12mnerrnoitm number(19,0),
        s12mnrspnsavgval number(10,3),
        s12mntrsmtnoitm number(19,0),
        s1mnerrnoitm number(19,0),
        s1mnrspnsavgval number(10,3),
        s1mntrsmtnoitm number(19,0),
        s2mnerrnoitm number(19,0),
        s2mnrspnsavgval number(10,3),
        s2mntrsmtnoitm number(19,0),
        s3mnerrnoitm number(19,0),
        s3mnrspnsavgval number(10,3),
        s3mntrsmtnoitm number(19,0),
        s4mnerrnoitm number(19,0),
        s4mnrspnsavgval number(10,3),
        s4mntrsmtnoitm number(19,0),
        s5mnerrnoitm number(19,0),
        s5mnrspnsavgval number(10,3),
        s5mntrsmtnoitm number(19,0),
        s6mnerrnoitm number(19,0),
        s6mnrspnsavgval number(10,3),
        s6mntrsmtnoitm number(19,0),
        s7mnerrnoitm number(19,0),
        s7mnrspnsavgval number(10,3),
        s7mntrsmtnoitm number(19,0),
        s8mnerrnoitm number(19,0),
        s8mnrspnsavgval number(10,3),
        s8mntrsmtnoitm number(19,0),
        s9mnerrnoitm number(19,0),
        s9mnrspnsavgval number(10,3),
        s9mntrsmtnoitm number(19,0),
        primary key (chnlmdiadstcd, eaibzwkdstcd, eaisvcname, intfacptrncd, logprcssserno, statcym, stndmsguseyn)
    );

    comment on table tseaist04 is
        '년별 통계';

    comment on column tseaist04.chnlmdiadstcd is
        '채널매체구분코드';

    comment on column tseaist04.eaibzwkdstcd is
        '업무명';

    comment on column tseaist04.eaisvcname is
        'EAI서비스명';

    comment on column tseaist04.intfacptrncd is
        '인터페이스 유형';

    comment on column tseaist04.logprcssserno is
        '거래단계';

    comment on column tseaist04.statcym is
        '기준년월';

    comment on column tseaist04.stndmsguseyn is
        '표준메시지사용여부';

    comment on column tseaist04.s10mnerrnoitm is
        '10월 오류건수';

    comment on column tseaist04.s10mnrspnsavgval is
        '10월 응답평균값';

    comment on column tseaist04.s10mntrsmtnoitm is
        '10월 전송건수';

    comment on column tseaist04.s11mnerrnoitm is
        '11월 오류건수';

    comment on column tseaist04.s11mnrspnsavgval is
        '11월 응답평균값';

    comment on column tseaist04.s11mntrsmtnoitm is
        '11월 전송건수';

    comment on column tseaist04.s12mnerrnoitm is
        '12월 오류건수';

    comment on column tseaist04.s12mnrspnsavgval is
        '12월 응답평균값';

    comment on column tseaist04.s12mntrsmtnoitm is
        '12월 전송건수';

    comment on column tseaist04.s1mnerrnoitm is
        '1월 오류건수';

    comment on column tseaist04.s1mnrspnsavgval is
        '1월 응답평균값';

    comment on column tseaist04.s1mntrsmtnoitm is
        '1월 전송건수';

    comment on column tseaist04.s2mnerrnoitm is
        '2월 오류건수';

    comment on column tseaist04.s2mnrspnsavgval is
        '2월 응답평균값';

    comment on column tseaist04.s2mntrsmtnoitm is
        '2월 전송건수';

    comment on column tseaist04.s3mnerrnoitm is
        '3월 오류건수';

    comment on column tseaist04.s3mnrspnsavgval is
        '3월 응답평균값';

    comment on column tseaist04.s3mntrsmtnoitm is
        '3월 전송건수';

    comment on column tseaist04.s4mnerrnoitm is
        '4월 오류건수';

    comment on column tseaist04.s4mnrspnsavgval is
        '4월 응답평균값';

    comment on column tseaist04.s4mntrsmtnoitm is
        '4월 전송건수';

    comment on column tseaist04.s5mnerrnoitm is
        '5월 오류건수';

    comment on column tseaist04.s5mnrspnsavgval is
        '5월 응답평균값';

    comment on column tseaist04.s5mntrsmtnoitm is
        '5월 전송건수';

    comment on column tseaist04.s6mnerrnoitm is
        '6월 오류건수';

    comment on column tseaist04.s6mnrspnsavgval is
        '6월 응답평균값';

    comment on column tseaist04.s6mntrsmtnoitm is
        '6월 전송건수';

    comment on column tseaist04.s7mnerrnoitm is
        '7월 오류건수';

    comment on column tseaist04.s7mnrspnsavgval is
        '7월 응답평균값';

    comment on column tseaist04.s7mntrsmtnoitm is
        '7월 전송건수';

    comment on column tseaist04.s8mnerrnoitm is
        '8월 오류건수';

    comment on column tseaist04.s8mnrspnsavgval is
        '8월 응답평균값';

    comment on column tseaist04.s8mntrsmtnoitm is
        '8월 전송건수';

    comment on column tseaist04.s9mnerrnoitm is
        '9월 오류건수';

    comment on column tseaist04.s9mnrspnsavgval is
        '9월 응답평균값';

    comment on column tseaist04.s9mntrsmtnoitm is
        '9월 전송건수';

    create table tseaist05 (
       statcgathrhms varchar2(16 char) not null,
        cpusysuseval number(19,0),
        cpuuseruseval number(19,0),
        cpuwaitval number(19,0),
        eaisevrinstncname varchar2(20 char),
        mmryinspcval number(19,0),
        mmryitrchval number(19,0),
        mmryretunval number(19,0),
        primary key (statcgathrhms)
    );

    comment on table tseaist05 is
        '시스템성능통계';

    comment on column tseaist05.cpusysuseval is
        '시스템 전체 cpu 사용률';

    comment on column tseaist05.cpuuseruseval is
        '사용자 cpu 사용률';

    comment on column tseaist05.cpuwaitval is
        'cup 대기시간';

    comment on column tseaist05.eaisevrinstncname is
        '서버인스턴스명';

    comment on column tseaist05.mmryinspcval is
        '메모리 총용량';

    comment on column tseaist05.mmryitrchval is
        '메모리 캐시 데이터의양';

    comment on column tseaist05.mmryretunval is
        '메모리 사용가능양';

    create table Tseaist06 (
       adptrinsticode varchar2(20 char) not null,
        appdstcd varchar2(10 char) not null,
        companycode varchar2(20 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        statcymd varchar2(8 char) not null,
        typecode varchar2(1 char) not null,
        errorcnt number(19,0),
        errorlen number(19,0),
        successcnt number(19,0),
        successlen number(19,0),
        totalcnt number(19,0),
        totallen number(19,0),
        primary key (adptrinsticode, appdstcd, companycode, eaibzwkdstcd, statcymd, typecode)
    );

    comment on table Tseaist06 is
        '거래요약통계';

    comment on column Tseaist06.adptrinsticode is
        '대외기관 설정';

    comment on column Tseaist06.appdstcd is
        '어플리케이션코드';

    comment on column Tseaist06.companycode is
        '업체코드';

    comment on column Tseaist06.eaibzwkdstcd is
        '업무명';

    comment on column Tseaist06.statcymd is
        '기준년월';

    comment on column Tseaist06.typecode is
        '송수신구분코드';

    comment on column Tseaist06.errorcnt is
        '오류 건수';

    comment on column Tseaist06.errorlen is
        '오류 전문크기';

    comment on column Tseaist06.successcnt is
        '정상 건수';

    comment on column Tseaist06.successlen is
        '정상 전문크기';

    comment on column Tseaist06.totalcnt is
        '총 건수';

    comment on column Tseaist06.totallen is
        '총 전문크기';

    create table tseaist10 (
       statcymd varchar2(8 char) not null,
        eaibzwkdstcd varchar2(4 char) not null,
        eaisvcname varchar2(30 char) not null,
        psvbzwksysname varchar2(30 char) not null,
        hh varchar2(2 char) not null,
        mm varchar2(2 char) not null,
        instid varchar2(30 char) not null,
        smtrsmtnoitm number(10,0) default 0,
        smerrnoitm number(10,0) default 0,
        smspnssumval number(18,0) default 0,
        smspnsmaxval number(10,3) default 0.000,
        smspnsavgval number(10,3) default 0.000,
        primary key (statcymd, eaibzwkdstcd, eaisvcname, psvbzwksysname, hh, mm, instid)
    );

    comment on table tseaist10 is
        '10분 통계 집계';

    comment on column tseaist10.statcymd is
        '통계일자 (YYYYMMDD)';

    comment on column tseaist10.eaibzwkdstcd is
        '업무구분코드';

    comment on column tseaist10.eaisvcname is
        '송신서비스명';

    comment on column tseaist10.psvbzwksysname is
        '수신서비스명';

    comment on column tseaist10.hh is
        '시간 (HH)';

    comment on column tseaist10.mm is
        '분 (MM)';

    comment on column tseaist10.instid is
        '인스턴스 ID';

    comment on column tseaist10.smtrsmtnoitm is
        '거래 건수';

    comment on column tseaist10.smerrnoitm is
        '오류 건수';

    comment on column tseaist10.smspnssumval is
        '응답시간 합계';

    comment on column tseaist10.smspnsmaxval is
        '응답시간 최대값';

    comment on column tseaist10.smspnsavgval is
        '응답시간 평균값';

    create table tseaisy01 (
       sysdomnname varchar2(12 char) not null,
        sysdomndesc varchar2(400 char),
        primary key (sysdomnname)
    );

    comment on table tseaisy01 is
        '시스템도메인 정보';

    comment on column tseaisy01.sysdomnname is
        '시스템도메인명';

    comment on column tseaisy01.sysdomndesc is
        '시스템도메인설명';

    create table tseaisy02 (
       eaisevrinstncname varchar2(300 char) not null,
        cloudrouterurl varchar2(500 char),
        eaisevrip varchar2(50 char),
        flovrsevrname varchar2(20 char),
        hostname varchar2(300 char),
        sevrlsnportname varchar2(5 char),
        primary key (eaisevrinstncname)
    );

    comment on table tseaisy02 is
        'eLink WAS서버 정보 테이블';

    comment on column tseaisy02.eaisevrinstncname is
        '서버 인스턴스명';

    comment on column tseaisy02.cloudrouterurl is
        '클라우드라우터 url';

    comment on column tseaisy02.eaisevrip is
        '서버 IP주소';

    comment on column tseaisy02.flovrsevrname is
        '장애극복 서버명';

    comment on column tseaisy02.hostname is
        '호스트명';

    comment on column tseaisy02.sevrlsnportname is
        '서버리슨 포트명';

    create table tseaiti01 (
       eaictrlname varchar2(30 char) not null,
        ctrlprcssyms varchar2(17 char),
        eaictrldsticctnt varchar2(100 char),
        eaictrlnamedstcd varchar2(1 char),
        tranctrlprcssname varchar2(8 char),
        primary key (eaictrlname)
    );

    comment on table tseaiti01 is
        '거래통제 정보';

    comment on column tseaiti01.eaictrlname is
        'EAI통제명';

    comment on column tseaiti01.ctrlprcssyms is
        '통제처리일시';

    comment on column tseaiti01.eaictrldsticctnt is
        'EAI통제구분내용';

    comment on column tseaiti01.eaictrlnamedstcd is
        'EAI통제명구분코드';

    comment on column tseaiti01.tranctrlprcssname is
        '거래제어처리명';

    create table tseaitl01 (
       ctrlprcssyms varchar2(17 char) not null,
        eaictrlname varchar2(30 char) not null,
        ctrlprcssname varchar2(8 char),
        ctrlrevocyms varchar2(17 char),
        eaictrldsticctnt varchar2(100 char),
        eaictrlnamedstcd varchar2(1 char),
        revocprcssname varchar2(8 char),
        primary key (ctrlprcssyms, eaictrlname)
    );

    comment on table tseaitl01 is
        '거래통제 이력';

    comment on column tseaitl01.ctrlprcssyms is
        '통제처리일시';

    comment on column tseaitl01.eaictrlname is
        'EAI통제명';

    comment on column tseaitl01.ctrlprcssname is
        '통제등록자';

    comment on column tseaitl01.ctrlrevocyms is
        '해제등록일시';

    comment on column tseaitl01.eaictrldsticctnt is
        'EAI통제구분내용';

    comment on column tseaitl01.eaictrlnamedstcd is
        'EAI통제명구분코드';

    comment on column tseaitl01.revocprcssname is
        '해제등록자';

    create table tseaitl02 (
       eaibzwkdstcd varchar2(4 char) not null,
        eaisvcserno varchar2(300 char) not null,
        msgdpstyms varchar2(17 char) not null,
        eaictrlnamedstcd varchar2(1 char),
        eaiosidinsticd varchar2(12 char),
        eaisevrinstncname varchar2(300 char),
        eaisvcname varchar2(30 char),
        primary key (eaibzwkdstcd, eaisvcserno, msgdpstyms)
    );

    comment on table tseaitl02 is
        '거래통제 로그';

    comment on column tseaitl02.eaibzwkdstcd is
        '업무구분';

    comment on column tseaitl02.eaisvcserno is
        'EAI거래일련번호';

    comment on column tseaitl02.msgdpstyms is
        '메시지수신일시';

    comment on column tseaitl02.eaictrlnamedstcd is
        'EAI통제명구분코드';

    comment on column tseaitl02.eaiosidinsticd is
        '대외기관코드';

    comment on column tseaitl02.eaisevrinstncname is
        'EAI서버 인스턴스명';

    comment on column tseaitl02.eaisvcname is
        'EAI서비스명';

    create table tseaitr01 (
       cnvsnname varchar2(50 char) not null,
        author varchar2(20 char),
        cnvsndesc varchar2(4000 char),
        eaisevrdstcd varchar2(1 char),
        lastamndhms varchar2(16 char),
        modfimgtstusdstcd varchar2(1 char),
        useyn varchar2(1 char),
        verinfo varchar2(5 char),
        primary key (cnvsnname)
    );

    comment on table tseaitr01 is
        '변환 마스터';

    comment on column tseaitr01.cnvsnname is
        '변환명';

    comment on column tseaitr01.author is
        '담당자';

    comment on column tseaitr01.cnvsndesc is
        '변환설명';

    comment on column tseaitr01.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaitr01.lastamndhms is
        '최종수정시각';

    comment on column tseaitr01.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaitr01.useyn is
        '사용여부';

    comment on column tseaitr01.verinfo is
        '버전정보';

    create table tseaitr02 (
       cnvsnname varchar2(50 char) not null,
        loutname varchar2(50 char) not null,
        sourcrsultdstcd varchar2(10 char) not null,
        primary key (cnvsnname, loutname, sourcrsultdstcd)
    );

    comment on table tseaitr02 is
        '변환 레이아웃';

    comment on column tseaitr02.cnvsnname is
        '변환명';

    comment on column tseaitr02.loutname is
        '레이아웃명';

    comment on column tseaitr02.sourcrsultdstcd is
        '소스결과구분코드';

    create table tseaitr03 (
       cnvsnname varchar2(50 char) not null,
        cnvsnrsultitempathname varchar2(1950 char) not null,
        cnvsncmdname varchar2(2000 char),
        cnvsnitembascval varchar2(200 char),
        cnvsnitemserno number(10,0),
        primary key (cnvsnname, cnvsnrsultitempathname)
    );

    comment on table tseaitr03 is
        '변환 매핑';

    comment on column tseaitr03.cnvsnname is
        '변환명';

    comment on column tseaitr03.cnvsnrsultitempathname is
        '변환결과항목경로명';

    comment on column tseaitr03.cnvsncmdname is
        '변환명령명';

    comment on column tseaitr03.cnvsnitembascval is
        '변환항목기본값';

    comment on column tseaitr03.cnvsnitemserno is
        '변환항목일련번호';

    create table tseaitr04 (
       cnvsnfuntnname varchar2(50 char) not null,
        cnvsnfuntnclsname varchar2(200 char),
        cnvsnfuntndesc varchar2(4000 char),
        cnvsnfuntnptrnidname number(10,0),
        cnvsnfuntnretunptrnidname number(10,0),
        primary key (cnvsnfuntnname)
    );

    comment on table tseaitr04 is
        '변환 함수';

    comment on column tseaitr04.cnvsnfuntnname is
        '謨함수 명';

    comment on column tseaitr04.cnvsnfuntnclsname is
        '변환함수 클래스 명';

    comment on column tseaitr04.cnvsnfuntndesc is
        '謨함수 설명';

    comment on column tseaitr04.cnvsnfuntnptrnidname is
        '변환함수 유형ID명';

    comment on column tseaitr04.cnvsnfuntnretunptrnidname is
        '변환함수 반환유형 ID명';

    create table tseaitr05 (
       cnvsnfuntnname varchar2(50 char) not null,
        cnvsnfuntnparmname varchar2(50 char) not null,
        cnvsnfuntnparmdesc varchar2(4000 char),
        cnvsnfuntnparmptrnidname number(10,0),
        cnvsnfuntnparmserno number(10,0),
        primary key (cnvsnfuntnname, cnvsnfuntnparmname)
    );

    comment on table tseaitr05 is
        '변환 함수 파라메터';

    comment on column tseaitr05.cnvsnfuntnname is
        '변환함수 명';

    comment on column tseaitr05.cnvsnfuntnparmname is
        '변환함수파라메터명';

    comment on column tseaitr05.cnvsnfuntnparmdesc is
        '변환함수 파라메터 설명';

    comment on column tseaitr05.cnvsnfuntnparmptrnidname is
        '변환함수 파라메터 유형ID명';

    comment on column tseaitr05.cnvsnfuntnparmserno is
        '변환함수 파라메터 일련번호';

    create table tseaitr06 (
       loutptrnname varchar2(20 char) not null,
        loutptrndesc varchar2(4000 char),
        msgloutcretnclsname varchar2(200 char),
        primary key (loutptrnname)
    );

    comment on table tseaitr06 is
        '변환 레이아웃 타입';

    comment on column tseaitr06.loutptrnname is
        '레이아웃유형명';

    comment on column tseaitr06.loutptrndesc is
        '레이아웃유형설명';

    comment on column tseaitr06.msgloutcretnclsname is
        '메시지레이아웃생성클래스명';

    create table tseaitr07 (
       loutname varchar2(50 char) not null,
        author varchar2(20 char),
        eaibzwkdstcd varchar2(4 char),
        eaisevrdstcd varchar2(1 char),
        lastamndhms varchar2(16 char),
        loutdesc varchar2(4000 char),
        loutptrnname varchar2(20 char),
        modfimgtstusdstcd varchar2(1 char),
        sysintfacname varchar2(50 char),
        uapplname varchar2(50 char),
        useyn varchar2(1 char),
        verinfo varchar2(5 char),
        primary key (loutname)
    );

    comment on table tseaitr07 is
        '변환 레이아웃';

    comment on column tseaitr07.loutname is
        '레이아웃 명';

    comment on column tseaitr07.author is
        '작성자';

    comment on column tseaitr07.eaibzwkdstcd is
        '업무구분명(코드)';

    comment on column tseaitr07.eaisevrdstcd is
        'EAI서버구분코드';

    comment on column tseaitr07.lastamndhms is
        '최종 수정 시각';

    comment on column tseaitr07.loutdesc is
        '레이아웃 설명';

    comment on column tseaitr07.loutptrnname is
        '레이아웃 유형 명';

    comment on column tseaitr07.modfimgtstusdstcd is
        '변경관리상태구분코드';

    comment on column tseaitr07.sysintfacname is
        '시스템인터페이스명';

    comment on column tseaitr07.uapplname is
        '어플리케이션명';

    comment on column tseaitr07.useyn is
        '사용여부';

    comment on column tseaitr07.verinfo is
        '버전정보';

    create table tseaitr08 (
       loutitemname varchar2(100 char) not null,
        loutitemserno number(10,0) not null,
        loutname varchar2(50 char) not null,
        decptlencnt number(10,0),
        loutdptcnt number(10,0),
        loutitembascval varchar2(200 char),
        loutitemdesc varchar2(400 char),
        loutitemidname number(10,0),
        loutitemlencnt number(10,0),
        loutitemmasklength number(10,0),
        loutitemmaskoffset number(10,0),
        loutitemmaxoccurnoitm number(10,0),
        loutitemminoccurnoitm number(10,0),
        loutitemmskyn varchar2(1 char),
        loutitemnodeptrnidname number(10,0),
        loutitemoccurptrndstcd varchar2(5 char),
        loutitempathname varchar2(200 char),
        loutitemptrnidname number(10,0),
        loutitemrefinfo varchar2(200 char),
        loutitemrefinfo2 varchar2(200 char),
        loutitemrefptrnidname varchar2(20 char),
        multilang varchar2(20 char),
        parntloutitemidname number(10,0),
        primary key (loutitemname, loutitemserno, loutname)
    );

    comment on table tseaitr08 is
        '변환 레이아웃 항목';

    comment on column tseaitr08.loutitemname is
        '레이아웃항목명';

    comment on column tseaitr08.loutitemserno is
        '레이아웃항목일련번호';

    comment on column tseaitr08.loutname is
        '레이아웃명';

    comment on column tseaitr08.decptlencnt is
        '소수점길이';

    comment on column tseaitr08.loutdptcnt is
        'depth';

    comment on column tseaitr08.loutitembascval is
        '레이아웃항목기본값';

    comment on column tseaitr08.loutitemdesc is
        '레이아웃항목설명';

    comment on column tseaitr08.loutitemidname is
        '레이아웃항목ID명';

    comment on column tseaitr08.loutitemlencnt is
        '레이아웃항목길이수';

    comment on column tseaitr08.loutitemmasklength is
        '레이아웃항목마스크길이';

    comment on column tseaitr08.loutitemmaskoffset is
        '마스킹위치';

    comment on column tseaitr08.loutitemmaxoccurnoitm is
        '레이아웃항목최대발생건수';

    comment on column tseaitr08.loutitemminoccurnoitm is
        '레이아웃항목최소발생건수';

    comment on column tseaitr08.loutitemmskyn is
        '레이아웃항목마스크여부';

    comment on column tseaitr08.loutitemnodeptrnidname is
        '레이아웃항목노드유형ID명';

    comment on column tseaitr08.loutitemoccurptrndstcd is
        '레이아웃항목발생유형구분코드';

    comment on column tseaitr08.loutitempathname is
        '레이아웃항목경로명';

    comment on column tseaitr08.loutitemptrnidname is
        '레이아웃항목유형ID명';

    comment on column tseaitr08.loutitemrefinfo is
        '레이아웃항목참조정보';

    comment on column tseaitr08.loutitemrefinfo2 is
        '레이아웃항목참조정보2';

    comment on column tseaitr08.loutitemrefptrnidname is
        '데이터타입';

    comment on column tseaitr08.multilang is
        '국제화';

    comment on column tseaitr08.parntloutitemidname is
        '부모레이아웃항목ID명';
        
create table tseaiau11 (
	id number(10,0) not null,
	clientid varchar2(256 char),
	clientname varchar2(40 char),
	granttype varchar2(256 char),
	scope varchar2(1024 char),
	accesstokenvalidityseconds varchar2(11 char),
	ipaddr varchar2(256 char),
	httpstatus varchar2(10 char),
	issuedat timestamp,
	primary key (id)
);

    comment on table tseaiau11 is
        'oAuth2 토큰발급이력';

    comment on column tseaiau11.id is
        '자동증가 ID';
		
	comment on column tseaiau11.clientid is
        'client id';
		
	comment on column tseaiau11.clientname is
        'client명';
		
	comment on column tseaiau11.granttype is
        '권한타입';
		
	comment on column tseaiau11.scope is
        '요청 scope';

    comment on column tseaiau11.accesstokenvalidityseconds is
        'Access Token 유효 기간(초)';

    comment on column tseaiau11.ipaddr is
        '요청 IP';

    comment on column tseaiau11.httpstatus is
        'Http 응답 코드';

    comment on column tseaiau11.issuedat is
        '토큰 발급 일시';

    alter table duplication_guid_data 
       add constraint UK_3g3eqg48akr8j9xagvpig3apn unique (uuid);

    alter table tseaist01 
       add constraint UK_nqoywyelogfcdrl1m2l87tf9p unique (statcjobcycldstcd);

    alter table tseaist01 
       add constraint UK_5vls2535ja664pexdavabr5g5 unique (statcjobymd);

    alter table tseaist02 
       add constraint UK_ka612u7vx57lgl9gvap80ntev unique (chnlmdiadstcd);

    alter table tseaist02 
       add constraint UK_tk2hnhyv1tfsb90rictf8gn9c unique (eaibzwkdstcd);

    alter table tseaist02 
       add constraint UK_7yj8n73jf2wpv8gl168ifo42u unique (eaisvcname);

    alter table tseaist02 
       add constraint UK_gt62u8xlgsrm1wmikw2mrri0v unique (intfacptrncd);

    alter table tseaist02 
       add constraint UK_7hvd4rcf27carxoq7towm6nc7 unique (logprcssserno);

    alter table tseaist02 
       add constraint UK_js1jvomw3hfy9397re6nmw27f unique (statcymd);

    alter table tseaist02 
       add constraint UK_a0dtru2ktexdasquvjydf1x9e unique (stndmsguseyn);

    alter table tseaist03 
       add constraint UK_dop4qenpgf5ffmpkgkg9ev5kx unique (chnlmdiadstcd);

    alter table tseaist03 
       add constraint UK_98g5bkaud8q8csykpnccn5a9s unique (eaibzwkdstcd);

    alter table tseaist03 
       add constraint UK_rc62roxsf985pvq1bp4iiv2fv unique (eaisvcname);

    alter table tseaist03 
       add constraint UK_g9ron0206nnjrtbvk5gpg9gkh unique (intfacptrncd);

    alter table tseaist03 
       add constraint UK_1a6t219afdjfq6wjkiah84tq unique (logprcssserno);

    alter table tseaist03 
       add constraint UK_ajbctafgf8vyd7q1mmbds6ppn unique (statcym);

    alter table tseaist03 
       add constraint UK_qtp0k5o3p71088rnnunfdf8qy unique (stndmsguseyn);

    alter table tseaist04 
       add constraint UK_d4x7hu0wl04kcht2l1jw6urf5 unique (chnlmdiadstcd);

    alter table tseaist04 
       add constraint UK_tm6x8wbsh7t5s22fed6s06uwo unique (eaibzwkdstcd);

    alter table tseaist04 
       add constraint UK_ogm2ycifnxwcv02ifoo1rr0i6 unique (eaisvcname);

    alter table tseaist04 
       add constraint UK_g2k2a72nf03o7qm1n2v4v2lbl unique (intfacptrncd);

    alter table tseaist04 
       add constraint UK_j0fuu9codospf84likhoq0jty unique (logprcssserno);

    alter table tseaist04 
       add constraint UK_cd0lkw7gchlkmxs8wu7dkbbs1 unique (statcym);

    alter table tseaist04 
       add constraint UK_5623gvsy3evmiyacysl599ecr unique (stndmsguseyn);

    alter table Tseaist06 
       add constraint UK_te0o7vmlanhrtish61v8nmnx8 unique (adptrinsticode);

    alter table Tseaist06 
       add constraint UK_1w7d9yyq6fi0090tu083y8x9p unique (appdstcd);

    alter table Tseaist06 
       add constraint UK_guk9w7j1646tsh3kot0hffypd unique (companycode);

    alter table Tseaist06 
       add constraint UK_70drtn1hdb5ny54cjhpu10hh1 unique (eaibzwkdstcd);

    alter table Tseaist06 
       add constraint UK_imxd0d43twp50sc03dcqvudld unique (statcymd);

    alter table Tseaist06 
       add constraint UK_kt8mpavstl5rbt2pmi1v8lgdm unique (typecode);
       
create index idx_outbound_token_adapter_group_name on outbound_token_issuance_hist (adapter_group_name);
create index idx_outbound_token_inst_name on outbound_token_issuance_hist (inst_name);

create index idx_tseaiau11_inst_name on tseaiau11 (clientid);

