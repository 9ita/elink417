-- eai.audit_log definition

-- Drop table

-- DROP TABLE audit_log;

CREATE TABLE audit_log ( id int8 NOT NULL, command varchar(255) DEFAULT NULL::character varying NULL, last_modified_date timestamp NULL, log_type varchar(255) DEFAULT NULL::character varying NULL, log_type_text varchar(255) DEFAULT NULL::character varying NULL, message varchar(255) DEFAULT NULL::character varying NULL, parameters varchar(4000) DEFAULT NULL::character varying NULL, remote_address varchar(255) DEFAULT NULL::character varying NULL, system_code varchar(255) DEFAULT NULL::character varying NULL, user_id varchar(255) DEFAULT NULL::character varying NULL, CONSTRAINT audit_log_pkey PRIMARY KEY (id));
CREATE INDEX idx_system_code_last_modified_date ON eai.audit_log USING btree (system_code, last_modified_date);


-- eai.flyway_schema_history definition

-- Drop table

-- DROP TABLE flyway_schema_history;

CREATE TABLE flyway_schema_history ( installed_rank int4 NOT NULL, "version" varchar(50) NULL, description varchar(200) NOT NULL, "type" varchar(20) NOT NULL, script varchar(1000) NOT NULL, checksum int4 NULL, installed_by varchar(100) NOT NULL, installed_on timestamp DEFAULT now() NOT NULL, execution_time int4 NOT NULL, success bool NOT NULL, CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank));
CREATE INDEX flyway_schema_history_s_idx ON eai.flyway_schema_history USING btree (success);


-- eai.hibernate_sequences definition

-- Drop table

-- DROP TABLE hibernate_sequences;

CREATE TABLE hibernate_sequences ( sequence_name varchar(255) NOT NULL, next_val int8 NULL, CONSTRAINT hibernate_sequences_pkey PRIMARY KEY (sequence_name));


-- eai.http_adapter_extra_header definition

-- Drop table

-- DROP TABLE http_adapter_extra_header;

CREATE TABLE http_adapter_extra_header ( weekday int4 NOT NULL, guid varchar(500) NOT NULL, "name" varchar(500) NOT NULL, service_process_number int4 NOT NULL, value varchar(500) NOT NULL, CONSTRAINT http_adapter_extra_header_pkey PRIMARY KEY (weekday, guid, name, service_process_number)) PARTITION BY LIST (weekday);


-- eai.http_adapter_extra_log definition

-- Drop table

-- DROP TABLE http_adapter_extra_log;

CREATE TABLE http_adapter_extra_log ( weekday int4 NOT NULL, guid varchar(500) NOT NULL, service_process_number int4 NOT NULL, adapter_group_name varchar(500) NOT NULL, adapter_name varchar(500) NULL, http_method varchar(100) NULL, url varchar(2000) NULL, http_status int4 NULL, CONSTRAINT http_adapter_extra_log_pkey PRIMARY KEY (weekday, guid, service_process_number)) PARTITION BY LIST (weekday);


-- eai.qrtz_calendars definition

-- Drop table

-- DROP TABLE qrtz_calendars;

CREATE TABLE qrtz_calendars ( sched_name varchar(120) NOT NULL, calendar_name varchar(200) NOT NULL, calendar bytea NOT NULL, CONSTRAINT qrtz_calendars_pkey PRIMARY KEY (sched_name, calendar_name));


-- eai.qrtz_fired_triggers definition

-- Drop table

-- DROP TABLE qrtz_fired_triggers;

CREATE TABLE qrtz_fired_triggers ( sched_name varchar(120) NOT NULL, entry_id varchar(95) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, instance_name varchar(200) NOT NULL, fired_time int8 NOT NULL, sched_time int8 NOT NULL, priority int4 NOT NULL, state varchar(16) NOT NULL, job_name varchar(200) NULL, job_group varchar(200) NULL, is_nonconcurrent bool NULL, requests_recovery bool NULL, CONSTRAINT qrtz_fired_triggers_pkey PRIMARY KEY (sched_name, entry_id));
CREATE INDEX idx_qrtz_ft_inst_job_req_rcvry ON eai.qrtz_fired_triggers USING btree (sched_name, instance_name, requests_recovery);
CREATE INDEX idx_qrtz_ft_j_g ON eai.qrtz_fired_triggers USING btree (sched_name, job_name, job_group);
CREATE INDEX idx_qrtz_ft_jg ON eai.qrtz_fired_triggers USING btree (sched_name, job_group);
CREATE INDEX idx_qrtz_ft_t_g ON eai.qrtz_fired_triggers USING btree (sched_name, trigger_name, trigger_group);
CREATE INDEX idx_qrtz_ft_tg ON eai.qrtz_fired_triggers USING btree (sched_name, trigger_group);
CREATE INDEX idx_qrtz_ft_trig_inst_name ON eai.qrtz_fired_triggers USING btree (sched_name, instance_name);


-- eai.qrtz_job_details definition

-- Drop table

-- DROP TABLE qrtz_job_details;

CREATE TABLE qrtz_job_details ( sched_name varchar(120) NOT NULL, job_name varchar(200) NOT NULL, job_group varchar(200) NOT NULL, description varchar(250) NULL, job_class_name varchar(250) NOT NULL, is_durable bool NOT NULL, is_nonconcurrent bool NOT NULL, is_update_data bool NOT NULL, requests_recovery bool NOT NULL, job_data bytea NULL, CONSTRAINT qrtz_job_details_pkey PRIMARY KEY (sched_name, job_name, job_group));
CREATE INDEX idx_qrtz_j_grp ON eai.qrtz_job_details USING btree (sched_name, job_group);
CREATE INDEX idx_qrtz_j_req_recovery ON eai.qrtz_job_details USING btree (sched_name, requests_recovery);


-- eai.qrtz_locks definition

-- Drop table

-- DROP TABLE qrtz_locks;

CREATE TABLE qrtz_locks ( sched_name varchar(120) NOT NULL, lock_name varchar(40) NOT NULL, CONSTRAINT qrtz_locks_pkey PRIMARY KEY (sched_name, lock_name));


-- eai.qrtz_paused_trigger_grps definition

-- Drop table

-- DROP TABLE qrtz_paused_trigger_grps;

CREATE TABLE qrtz_paused_trigger_grps ( sched_name varchar(120) NOT NULL, trigger_group varchar(200) NOT NULL, CONSTRAINT qrtz_paused_trigger_grps_pkey PRIMARY KEY (sched_name, trigger_group));


-- eai.qrtz_scheduler_state definition

-- Drop table

-- DROP TABLE qrtz_scheduler_state;

CREATE TABLE qrtz_scheduler_state ( sched_name varchar(120) NOT NULL, instance_name varchar(200) NOT NULL, last_checkin_time int8 NOT NULL, checkin_interval int8 NOT NULL, CONSTRAINT qrtz_scheduler_state_pkey PRIMARY KEY (sched_name, instance_name));


-- eai.revinfo definition

-- Drop table

-- DROP TABLE revinfo;

CREATE TABLE revinfo ( rev int8 NOT NULL, revtstmp int8 NULL, userid varchar(40) NULL, CONSTRAINT revinfo_pkey PRIMARY KEY (rev));


-- eai.std_msg_lout definition

-- Drop table

-- DROP TABLE std_msg_lout;

CREATE TABLE std_msg_lout ( layout_name varchar(500) NOT NULL, layout_desc varchar(1000) NULL, writer_name varchar(1000) NOT NULL, create_datetime timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL, update_datetime timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL, CONSTRAINT standard_message_layout_pkey PRIMARY KEY (layout_name));


-- eai.std_msg_lout_deploy definition

-- Drop table

-- DROP TABLE std_msg_lout_deploy;

CREATE TABLE std_msg_lout_deploy ( layout_name varchar(500) NOT NULL, CONSTRAINT std_msg_lout_deploy_pk PRIMARY KEY (layout_name));


-- eai.std_msg_lout_hist definition

-- Drop table

-- DROP TABLE std_msg_lout_hist;

CREATE TABLE std_msg_lout_hist ( layout_name varchar(500) NOT NULL, layout_desc varchar(1000) NULL, operation_seq int4 DEFAULT nextval('standard_message_layout_history_operation_seq_seq'::regclass) NOT NULL, operation_type varchar(100) NOT NULL, operator_name varchar(1000) NOT NULL, operation_datetime timestamp NOT NULL, item_list_data text NULL, CONSTRAINT standard_message_layout_history_pkey PRIMARY KEY (operation_seq));


-- eai.std_msg_lout_item definition

-- Drop table

-- DROP TABLE std_msg_lout_item;

CREATE TABLE std_msg_lout_item ( layout_name varchar(500) NOT NULL, item_no int4 NOT NULL, item_name varchar(500) NOT NULL, item_desc varchar(1000) NOT NULL, item_level int4 DEFAULT 1 NOT NULL, item_type int4 DEFAULT 2 NOT NULL, array_size int4 DEFAULT 1 NOT NULL, field_type int4 DEFAULT 1 NOT NULL, data_length int4 NULL, data_type int4 DEFAULT 1 NOT NULL, ref_field_path varchar(1000) NULL, ref_value varchar(1000) NULL, default_value varchar(1000) NULL, CONSTRAINT standard_message_layout_item_pkey PRIMARY KEY (layout_name, item_no));


-- eai.tseaiad01 definition

-- Drop table

-- DROP TABLE tseaiad01;

CREATE TABLE tseaiad01 ( adptrbzwkgroupname varchar(50) NOT NULL, adptrmsgptrncd bpchar(1) NULL, eaibzwkdstcd varchar(4) NULL, adptrcd bpchar(3) NULL, adptrmsgdstcd bpchar(3) NULL, adptriodstcd bpchar(1) NULL, refclsname varchar(100) NULL, sndrcvhmslogyn bpchar(1) NULL, adptruseyn bpchar(1) NULL, spcfcluuseyn bpchar(1) NULL, adptrbzwkgroupdesc varchar(200) NULL, osidinstino bpchar(12) NULL, eaisevrdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, osidinstiyn bpchar(1) NULL, osidinstibzwkrsempname varchar(60) NULL, osidinstitelno bpchar(50) NULL, moniuseyn bpchar(1) NULL, monicndnctnt varchar(30) NULL, kesauseyn varchar(1) NULL, testmasteryn varchar(1) NULL, adptrnickname varchar(50) NULL, companycodedata varchar(20) NULL, adptrinsticode varchar(20) NULL, cirnumber varchar(100) NULL, dradptryn bpchar(1) NULL, bidinterface varchar(30) NULL, msgencode varchar(20) NULL, loadbalancingtype varchar(255) NULL, linkedadaptergroup varchar(50) NULL, samesessionyn varchar(1) NULL, pairadapteryn varchar(1) NULL, CONSTRAINT tseaiad01_pkey PRIMARY KEY (adptrbzwkgroupname));


-- eai.tseaiad01_aud definition

-- Drop table

-- DROP TABLE tseaiad01_aud;

CREATE TABLE tseaiad01_aud ( rev int4 NOT NULL, revtype int2 NULL, adptrbzwkgroupname varchar(50) NOT NULL, adptrmsgptrncd bpchar(1) NULL, eaibzwkdstcd varchar(4) NULL, adptrcd bpchar(3) NULL, adptrmsgdstcd bpchar(3) NULL, adptriodstcd bpchar(1) NULL, refclsname varchar(100) NULL, sndrcvhmslogyn bpchar(1) NULL, adptruseyn bpchar(1) NULL, spcfcluuseyn bpchar(1) NULL, adptrbzwkgroupdesc varchar(200) NULL, osidinstino bpchar(12) NULL, eaisevrdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, osidinstiyn bpchar(1) NULL, osidinstibzwkrsempname varchar(60) NULL, osidinstitelno bpchar(50) NULL, moniuseyn bpchar(1) NULL, monicndnctnt varchar(30) NULL, kesauseyn varchar(1) NULL, testmasteryn varchar(1) NULL, adptrnickname varchar(50) NULL, companycodedata varchar(20) NULL, adptrinsticode varchar(20) NULL, cirnumber varchar(100) NULL, dradptryn bpchar(1) NULL, bidinterface varchar(30) NULL, msgencode varchar(20) NULL, loadbalancingtype varchar(255) NULL, linkedadaptergroup varchar(50) NULL, samesessionyn varchar(1) NULL, pairadapteryn varchar(1) NULL, CONSTRAINT tseaiad01_aud_pkey PRIMARY KEY (adptrbzwkgroupname, rev));


-- eai.tseaiad02 definition

-- Drop table

-- DROP TABLE tseaiad02;

CREATE TABLE tseaiad02 ( adptrbzwkgroupname varchar(50) NOT NULL, adptrbzwkname varchar(50) NOT NULL, eaisevrinstncname varchar(300) NULL, lstnerclsname varchar(100) NULL, testclsname varchar(100) NULL, prptygroupname varchar(50) NULL, adptrdesc varchar(200) NULL, CONSTRAINT tseaiad02_pkey PRIMARY KEY (adptrbzwkgroupname, adptrbzwkname));


-- eai.tseaiad02_aud definition

-- Drop table

-- DROP TABLE tseaiad02_aud;

CREATE TABLE tseaiad02_aud ( rev int4 NOT NULL, revtype int2 NULL, adptrbzwkgroupname varchar(50) NOT NULL, adptrbzwkname varchar(50) NOT NULL, eaisevrinstncname varchar(300) NULL, lstnerclsname varchar(100) NULL, testclsname varchar(100) NULL, prptygroupname varchar(50) NULL, adptrdesc varchar(200) NULL, CONSTRAINT tseaiad02_aud_pkey PRIMARY KEY (adptrbzwkgroupname, adptrbzwkname, rev));


-- eai.tseaiad03 definition

-- Drop table

-- DROP TABLE tseaiad03;

CREATE TABLE tseaiad03 ( adptrcd bpchar(3) NOT NULL, adptrname varchar(50) NULL, CONSTRAINT tseaiad03_pkey PRIMARY KEY (adptrcd));


-- eai.tseaiad04 definition

-- Drop table

-- DROP TABLE tseaiad04;

CREATE TABLE tseaiad04 ( adptrcd bpchar(3) NOT NULL, adptriodstcd bpchar(1) NOT NULL, adptrprptyname varchar(100) NOT NULL, adptrprptydesc varchar(200) NULL, dmnknd varchar(20) NULL, CONSTRAINT tseaiad04_pkey PRIMARY KEY (adptrcd, adptriodstcd, adptrprptyname));


-- eai.tseaiad05 definition

-- Drop table

-- DROP TABLE tseaiad05;

CREATE TABLE tseaiad05 ( adptrgstatsevrname varchar(20) NOT NULL, adptrgroupname varchar(50) NOT NULL, lugroupname varchar(55) NOT NULL, softlinkportno numeric(10) DEFAULT 0 NULL, wcasesscnt int4 DEFAULT 0 NULL, uapplidname varchar(10) NULL, svctoutval int4 DEFAULT 0 NULL, dmymsgsituval int4 DEFAULT 0 NULL, hostdpstruval int4 DEFAULT 0 NULL, hostsndmsgruval int4 DEFAULT 0 NULL, bkupautocnvsnyn bpchar(1) NULL, bkupcnvsnbaseobstclrt int4 DEFAULT 0 NULL, bkupadptrgstatsevrname varchar(20) NULL, bkupsoftlinkportno numeric(10) DEFAULT 0 NULL, loguseyn bpchar(1) NULL, loglvelname varchar(10) NULL, maxlogfileval int4 DEFAULT 0 NULL, lugroupregihms bpchar(16) NULL, lugroupamndhms bpchar(16) NULL, softlinksevrname varchar(20) NULL, CONSTRAINT tseaiad05_pkey PRIMARY KEY (adptrgstatsevrname, adptrgroupname, lugroupname));


-- eai.tseaiad06 definition

-- Drop table

-- DROP TABLE tseaiad06;

CREATE TABLE tseaiad06 ( adptrgstatsevrname varchar(20) NOT NULL, adptrgroupname varchar(50) NOT NULL, lugroupname varchar(55) NOT NULL, puname varchar(8) NOT NULL, luname varchar(8) NOT NULL, sndrcvdstcd bpchar(1) NULL, bkupluyn bpchar(1) NULL, uapplidname varchar(10) NULL, loguseyn bpchar(1) NULL, loglvelname varchar(10) NULL, maxlogfileval int4 DEFAULT 0 NULL, luinforegihms bpchar(16) NULL, luamndhms bpchar(16) NULL, rmtluyn bpchar(1) NULL, CONSTRAINT tseaiad06_pkey PRIMARY KEY (adptrgstatsevrname, adptrgroupname, lugroupname, puname, luname));


-- eai.tseaiad07 definition

-- Drop table

-- DROP TABLE tseaiad07;

CREATE TABLE tseaiad07 ( msgdpsthms bpchar(16) NOT NULL, adptrgstatsevrname varchar(20) NOT NULL, adptrgroupname varchar(50) NOT NULL, lugroupname varchar(55) NOT NULL, luname varchar(8) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcserno bpchar(41) NOT NULL, datadstcd bpchar(1) NULL, eaierrctnt bpchar(12) NULL, frtimmsgdpsthms bpchar(16) NULL, CONSTRAINT tseaiad07_pkey PRIMARY KEY (msgdpsthms, adptrgstatsevrname, adptrgroupname, lugroupname, luname, logprcssserno, eaisvcserno));


-- eai.tseaiad13 definition

-- Drop table

-- DROP TABLE tseaiad13;

CREATE TABLE tseaiad13 ( snaadptrsevrname varchar(20) NOT NULL, snaadptrsevripname varchar(20) NULL, snaadptrsevrctnt varchar(100) NULL, CONSTRAINT tseaiad13_pkey PRIMARY KEY (snaadptrsevrname));


-- eai.tseaiad14 definition

-- Drop table

-- DROP TABLE tseaiad14;

CREATE TABLE tseaiad14 ( prptygroupname varchar(50) NOT NULL, prptygroupdesc varchar(200) NULL, CONSTRAINT tseaiad14_pkey PRIMARY KEY (prptygroupname));


-- eai.tseaiad14_aud definition

-- Drop table

-- DROP TABLE tseaiad14_aud;

CREATE TABLE tseaiad14_aud ( rev int4 NOT NULL, revtype int2 NULL, prptygroupname varchar(50) NOT NULL, prptygroupdesc varchar(200) NULL, CONSTRAINT tseaiad14_aud_pkey PRIMARY KEY (prptygroupname, rev));


-- eai.tseaiad15 definition

-- Drop table

-- DROP TABLE tseaiad15;

CREATE TABLE tseaiad15 ( prptygroupname varchar(50) NOT NULL, prptyname varchar(100) NOT NULL, prpty2val varchar(2000) NULL, CONSTRAINT tseaiad15_pkey PRIMARY KEY (prptygroupname, prptyname));


-- eai.tseaiad15_aud definition

-- Drop table

-- DROP TABLE tseaiad15_aud;

CREATE TABLE tseaiad15_aud ( rev int4 NOT NULL, revtype int2 NULL, prptygroupname varchar(50) NOT NULL, prptyname varchar(100) NOT NULL, prpty2val varchar(2000) NULL, prptygroupdesc varchar(200) NULL, CONSTRAINT tseaiad15_aud_pkey PRIMARY KEY (prptygroupname, prptyname, rev));


-- eai.tseaiad17 definition

-- Drop table

-- DROP TABLE tseaiad17;

CREATE TABLE tseaiad17 ( adptrbzwkgroupname varchar(50) NOT NULL, adptrmngdstcd bpchar(1) NULL, adptrstarthms bpchar(50) NULL, adptrstophms bpchar(50) NULL, lastamnuserid varchar(8) NULL, lastamndyms bpchar(17) NULL, CONSTRAINT tseaiad17_pkey PRIMARY KEY (adptrbzwkgroupname));


-- eai.tseaiad18 definition

-- Drop table

-- DROP TABLE tseaiad18;

CREATE TABLE tseaiad18 ( adptrbzwkgroupname varchar(50) NOT NULL, adptreventhms bpchar(17) NOT NULL, adptrstartstop bpchar(10) NULL, adptrmngdstcd bpchar(1) NULL, adptrstarthms bpchar(50) NULL, adptrstophms bpchar(50) NULL, adptrevtstatus varchar(20) NULL, adptrevterrctnt varchar(500) NULL, lastamnuserid varchar(8) NULL, CONSTRAINT tseaiad18_pkey PRIMARY KEY (adptrbzwkgroupname, adptreventhms));


-- eai.tseaiau01 definition

-- Drop table

-- DROP TABLE tseaiau01;

CREATE TABLE tseaiau01 ( clientname varchar(40) NULL, clientid varchar(256) NOT NULL, clientsecret varchar(512) NULL, "scope" varchar(1024) NULL, granttypes varchar(256) NULL, redirecturi varchar(256) NULL, authorities varchar(256) NULL, resourceids varchar(4000) NULL, accesstokenvalidityseconds varchar(11) NULL, refreshtokenvalidityseconds varchar(11) NULL, autoapprove varchar(256) NULL, allowedips varchar(256) NULL, modifiedby varchar(8) NULL, modifiedon varchar(14) NULL, securitykey varchar(4000) NULL, id varchar(255) NULL, clientidissuedat timestamp NULL, clientsecretexpiresat timestamp NULL, clientauthenticationmethods varchar(1000) NULL, authorizationgranttypes varchar(1000) NULL, redirecturis varchar(1000) NULL, postlogoutredirecturis varchar(1000) NULL, scopes varchar(1000) NULL, clientsettings varchar(2000) NULL, tokensettings varchar(2000) NULL, cryptokey varchar(4000) NULL, modifiedat timestamp NULL, osidinstino varchar(12) NULL, eaibzwkdstcd varchar(4) NULL, CONSTRAINT tseaiau01_pkey PRIMARY KEY (clientid));
CREATE UNIQUE INDEX uq_tseaiau01_id ON eai.tseaiau01 USING btree (id);


-- eai.tseaiau02 definition

-- Drop table

-- DROP TABLE tseaiau02;

CREATE TABLE tseaiau02 ( userid varchar(100) NOT NULL, "password" varchar(256) NULL, "name" varchar(50) NULL, email varchar(100) NULL, mobile varchar(50) NULL, usertype varchar(2) NULL, status varchar(20) NULL, organizationid varchar(256) NULL, authorities varchar(256) NULL, modifiedby varchar(8) NULL, modifiedon varchar(14) NULL, CONSTRAINT tseaiau02_pkey PRIMARY KEY (userid));


-- eai.tseaiau03 definition

-- Drop table

-- DROP TABLE tseaiau03;

CREATE TABLE tseaiau03 ( scopeid varchar(128) NOT NULL, scopename varchar(128) NULL, description varchar(512) NULL, classification varchar(50) NULL, CONSTRAINT tseaiau03_pkey PRIMARY KEY (scopeid));


-- eai.tseaiau04 definition

-- Drop table

-- DROP TABLE tseaiau04;

CREATE TABLE tseaiau04 ( bzwksvckeyname varchar(200) NOT NULL, scopeid varchar(128) NOT NULL, CONSTRAINT tseaiau04_pkey PRIMARY KEY (bzwksvckeyname, scopeid));


-- eai.tseaiau05 definition

-- Drop table

-- DROP TABLE tseaiau05;

CREATE TABLE tseaiau05 ( token_id varchar(255) NULL, "token" bytea NULL, authentication_id varchar(255) NOT NULL, user_name varchar(255) NULL, client_id varchar(255) NULL, authentication bytea NULL, refresh_token varchar(255) NULL, create_time timestamp DEFAULT CURRENT_TIMESTAMP NULL, CONSTRAINT tseaiau05_pkey PRIMARY KEY (authentication_id));
CREATE INDEX ix_tseaiau05_01 ON eai.tseaiau05 USING btree (create_time);


-- eai.tseaiau06 definition

-- Drop table

-- DROP TABLE tseaiau06;

CREATE TABLE tseaiau06 ( token_id varchar(255) NULL, "token" bytea NULL, authentication bytea NULL, create_time timestamp DEFAULT CURRENT_TIMESTAMP NULL);
CREATE INDEX ix_tseaiau06_01 ON eai.tseaiau06 USING btree (create_time);


-- eai.tseaiau11 definition

-- Drop table

-- DROP TABLE tseaiau11;

CREATE TABLE tseaiau11 ( id int4 NOT NULL, clientid varchar(256) NULL, clientname varchar(40) NULL, granttype varchar(256) NULL, "scope" varchar(1024) NULL, accesstokenvalidityseconds varchar(11) NULL, ipaddr varchar(256) NULL, httpstatus varchar(10) NULL, issuedat timestamp NULL, CONSTRAINT pk_tseaiau11 PRIMARY KEY (id));


-- eai.tseaicl01 definition

-- Drop table

-- DROP TABLE tseaicl01;

CREATE TABLE tseaicl01 ( adptrbzwkgroupname varchar(50) NOT NULL, pafiarinfoempid bpchar(8) NOT NULL, lastamndyms bpchar(14) NOT NULL, modfibfeaisevrname varchar(50) NULL, modfiafeaisevrname varchar(50) NULL, CONSTRAINT tseaicl01_pkey PRIMARY KEY (adptrbzwkgroupname, pafiarinfoempid, lastamndyms));


-- eai.tseaicm01 definition

-- Drop table

-- DROP TABLE tseaicm01;

CREATE TABLE tseaicm01 ( eaibzwkdstcd varchar(4) NOT NULL, bzwkdsticname varchar(100) NULL, applcd bpchar(4) NULL, bzwkdsticdesc varchar(300) NULL, trackasiskey1name varchar(100) NULL, trackasiskey2name varchar(100) NULL, rsempname varchar(80) NULL, rspblpsncntpctnt varchar(50) NULL, groupcocd bpchar(3) NULL, discarddate bpchar(8) NULL, inputdstcd varchar(5) NULL, last_mod_dtm timestamp NULL, CONSTRAINT tseaicm01_pkey PRIMARY KEY (eaibzwkdstcd));


-- eai.tseaicm02 definition

-- Drop table

-- DROP TABLE tseaicm02;

CREATE TABLE tseaicm02 ( prptygroupname varchar(50) NOT NULL, prptygroupdesc varchar(200) NULL, CONSTRAINT tseaicm02_pkey PRIMARY KEY (prptygroupname));


-- eai.tseaicm03 definition

-- Drop table

-- DROP TABLE tseaicm03;

CREATE TABLE tseaicm03 ( prptygroupname varchar(50) NOT NULL, prptyname varchar(100) NOT NULL, prpty2val varchar(1000) NULL, CONSTRAINT tseaicm03_pkey PRIMARY KEY (prptygroupname, prptyname));


-- eai.tseaicm04 definition

-- Drop table

-- DROP TABLE tseaicm04;

CREATE TABLE tseaicm04 ( eaisvcserno varchar(300) NOT NULL, adptrbzwkgroupname varchar(50) NULL, eaierrdstcd bpchar(2) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, erroccurhms bpchar(16) NULL, bzwkdatactnt text NULL, eaisevrinstncname varchar(300) NOT NULL, eaisvcname varchar(30) NULL, bzwksvckeyname varchar(200) NULL, CONSTRAINT tseaicm04_pkey PRIMARY KEY (eaisvcserno));


-- eai.tseaicm05 definition

-- Drop table

-- DROP TABLE tseaicm05;

CREATE TABLE tseaicm05 ( smltormsgname varchar(30) NOT NULL, msgiodstcd bpchar(1) NOT NULL, smltormsgctnt varchar(4000) NULL, smltormsgtelgmctnt varchar(50) NULL, eaibzwkdstcd bpchar(4) NULL, psvintfacdsticname varchar(10) NOT NULL, stndmsguseyn bpchar(1) NOT NULL, smltortranctnt varchar(400) NOT NULL, menudstcd bpchar(3) NOT NULL, lastamndhms varchar(18) NULL, createby varchar(8) NULL, updateby varchar(8) NULL, smltormsgserno float8 NULL, httpmethod varchar(10) NULL, httpcontenttype varchar(100) NULL, httpheaders varchar(500) NULL, httpstatuscode varchar(10) NULL, httpsleepseconds varchar(10) NULL, loutptrnname varchar(20) NULL);


-- eai.tseaicm06 definition

-- Drop table

-- DROP TABLE tseaicm06;

CREATE TABLE tseaicm06 ( smltormsgname varchar(30) NOT NULL, loutname varchar(50) NOT NULL, loutitemname varchar(50) NOT NULL, loutitemserno bpchar(3) NOT NULL, testitemctnt varchar(4000) NULL, testitemmandanyn bpchar(1) NOT NULL, msgiodstcd bpchar(1) NOT NULL, menudstcd bpchar(3) NOT NULL, loutitemtype bpchar(3) DEFAULT 'FIX'::bpchar NULL, loutitemlencnt numeric(10) NULL, gridserno float8 NULL, loutitemptrnserno float8 NULL, smltormsgserno float8 NULL);


-- eai.tseaicm07 definition

-- Drop table

-- DROP TABLE tseaicm07;

CREATE TABLE tseaicm07 ( smltorserno bpchar(40) NOT NULL, msgiodstcd bpchar(1) NOT NULL, sndrcvdstcd bpchar(1) NOT NULL, termlip bpchar(15) NULL, termltranyms bpchar(17) NOT NULL, bzwkdatactnt varchar(4000) NOT NULL, supplbzwkdatayn bpchar(1) NOT NULL);


-- eai.tseaicm08 definition

-- Drop table

-- DROP TABLE tseaicm08;

CREATE TABLE tseaicm08 ( smltorserno bpchar(40) NOT NULL, msgiodstcd bpchar(1) NOT NULL, sndrcvdstcd bpchar(1) NOT NULL, smlindex numeric(10) NOT NULL, bzwkdatactnt varchar(4000) NOT NULL);


-- eai.tseaicm09 definition

-- Drop table

-- DROP TABLE tseaicm09;

CREATE TABLE tseaicm09 ( srcsmltormsgname varchar(30) NOT NULL, trgsmltormsgname varchar(30) NOT NULL, errsmltormsgname varchar(30) NULL, responsetype bpchar(1) NOT NULL, msgfldstartsituval1 numeric(10) NULL, msgfldlen1 numeric(10) NULL, msgfldstartsituval2 numeric(10) NULL, msgfldlen2 numeric(10) NULL, sleeptime numeric(10) NULL, trgsmltormsgserno float8 DEFAULT 1 NULL, errsmltormsgserno float8 DEFAULT 1 NULL);


-- eai.tseaicm10 definition

-- Drop table

-- DROP TABLE tseaicm10;

CREATE TABLE tseaicm10 ( smltormsgname varchar(30) NOT NULL, loutname varchar(50) NOT NULL, loutitemname varchar(50) NOT NULL, msgiodstcd bpchar(1) NOT NULL, menudstcd bpchar(3) NOT NULL, loutitemtype bpchar(3) NOT NULL, typeserno bpchar(3) NOT NULL, typevalue varchar(4000) NULL, loutitemserno numeric(10) NULL, gridserno float8 NULL, loutitemptrnserno float8 NULL, smltormsgserno float8 NULL);


-- eai.tseaicm11 definition

-- Drop table

-- DROP TABLE tseaicm11;

CREATE TABLE tseaicm11 ( chnlcode bpchar(4) NOT NULL, seq numeric(10) NOT NULL, lastupdate bpchar(8) NOT NULL);


-- eai.tseaicm12 definition

-- Drop table

-- DROP TABLE tseaicm12;

CREATE TABLE tseaicm12 ( smltormsgname varchar(30) NULL, loutname varchar(50) NULL, loutitemname varchar(50) NULL, loutitemserno bpchar(3) NULL, msgiodstcd bpchar(1) NULL, menudstcd bpchar(3) NULL, testitemmandanyn bpchar(1) NULL, testitemserno float8 NULL, testitemctnt varchar(4000) NULL, smltormsgserno float8 NULL);


-- eai.tseaicm13 definition

-- Drop table

-- DROP TABLE tseaicm13;

CREATE TABLE tseaicm13 ( otsdchnlinstcd varchar(3) NULL, msgfldserno float8 NULL, msgfldoffset float8 NULL, msgfldlen float8 NULL, msgfldvalue varchar(200) NULL, msgfldtype bpchar(3) NULL, msgfldrnk float8 NULL, adptrbzwkgroupname varchar(200) NULL);


-- eai.tseaicm14 definition

-- Drop table

-- DROP TABLE tseaicm14;

CREATE TABLE tseaicm14 ( smltormsgname varchar(30) NOT NULL, smltormsgserno float8 NOT NULL);


-- eai.tseaicm15 definition

-- Drop table

-- DROP TABLE tseaicm15;

CREATE TABLE tseaicm15 ( "uuid" varchar(40) NOT NULL, "type" varchar(10) NULL, userid varchar(20) NULL, interfaceid varchar(20) NULL, message varchar(400) NULL, logdate timestamp NULL, CONSTRAINT tseaicm15_pkey PRIMARY KEY (uuid));


-- eai.tseaicm19 definition

-- Drop table

-- DROP TABLE tseaicm19;

CREATE TABLE tseaicm19 ( codegroup varchar(50) NOT NULL, description varchar(1000) NULL);


-- eai.tseaicm20 definition

-- Drop table

-- DROP TABLE tseaicm20;

CREATE TABLE tseaicm20 ( codegroup varchar(50) NOT NULL, code varchar(100) NOT NULL, codename varchar(200) NULL, seq numeric(10) DEFAULT 0 NULL, parentcodegroup varchar(50) NULL, parentcode varchar(50) NULL, ext1 varchar(50) NULL, ext2 varchar(50) NULL, ext3 varchar(50) NULL, ext4 varchar(50) NULL, ext5 varchar(50) NULL, useyn varchar(1) NULL, createby varchar(8) NULL, updateby varchar(8) NULL, createon varchar(14) NULL, updateon varchar(14) NULL, codename_en varchar(200) NULL, CONSTRAINT tseaicm20_pkey PRIMARY KEY (codegroup, code));


-- eai.tseaicm23 definition

-- Drop table

-- DROP TABLE tseaicm23;

CREATE TABLE tseaicm23 ( domainnm varchar(20) NOT NULL, domaintype varchar(10) NULL, domainoption varchar(10) NULL, domainval varchar(1000) NULL, CONSTRAINT tseaicm23_pkey PRIMARY KEY (domainnm));


-- eai.tseaidc01 definition

-- Drop table

-- DROP TABLE tseaidc01;

CREATE TABLE tseaidc01 ( eaisvcname varchar(30) NOT NULL, splizvaldymd bpchar(8) NULL, CONSTRAINT tseaidc01_pkey PRIMARY KEY (eaisvcname));


-- eai.tseaidc02 definition

-- Drop table

-- DROP TABLE tseaidc02;

CREATE TABLE tseaidc02 ( evntrecvsysname varchar(40) NOT NULL, adptrbzwkgroupname varchar(50) NULL, eaievntprcssdstcd bpchar(1) NULL, evntrecvsysctnt varchar(200) NULL, CONSTRAINT tseaidc02_pkey PRIMARY KEY (evntrecvsysname));


-- eai.tseaidc03 definition

-- Drop table

-- DROP TABLE tseaidc03;

CREATE TABLE tseaidc03 ( evntrecvsysname varchar(40) NOT NULL, eaievntdstcd bpchar(1) NOT NULL, evntsendyms bpchar(14) NOT NULL, evntprcssrsultdpstyms bpchar(14) NULL, prcssrsultyn bpchar(1) NULL, CONSTRAINT tseaidc03_pkey PRIMARY KEY (evntrecvsysname, eaievntdstcd, evntsendyms));


-- eai.tseaidr01 definition

-- Drop table

-- DROP TABLE tseaidr01;

CREATE TABLE tseaidr01 ( baseymd bpchar(8) NOT NULL, occursysdstcd bpchar(1) NOT NULL, eaisysdstcd bpchar(1) NOT NULL, sysobstclptrndstcd bpchar(1) NOT NULL, guid bpchar(36) NOT NULL, adptrbzwkgroupname varchar(50) NOT NULL, osidinstino bpchar(12) NOT NULL, eaisvcname varchar(30) NOT NULL, mcitrancd bpchar(15) NULL, screnname varchar(100) NULL, CONSTRAINT tseaidr01_pkey PRIMARY KEY (baseymd, occursysdstcd, eaisysdstcd, sysobstclptrndstcd, guid, adptrbzwkgroupname, osidinstino, eaisvcname));


-- eai.tseaidr02 definition

-- Drop table

-- DROP TABLE tseaidr02;

CREATE TABLE tseaidr02 ( baseymd bpchar(8) NOT NULL, occursysdstcd bpchar(1) NOT NULL, eaisysdstcd bpchar(1) NOT NULL, sysobstclptrndstcd bpchar(1) NOT NULL, adptrbzwkgroupname varchar(50) NOT NULL, osidinstino bpchar(12) NOT NULL, eaisvcname varchar(30) NOT NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, rmarkitemctnt varchar(200) NULL, CONSTRAINT tseaidr02_pkey PRIMARY KEY (baseymd, occursysdstcd, eaisysdstcd, sysobstclptrndstcd, adptrbzwkgroupname, osidinstino, eaisvcname));


-- eai.tseaifr01 definition

-- Drop table

-- DROP TABLE tseaifr01;

CREATE TABLE tseaifr01 ( eaisvcname varchar(30) NOT NULL, svcprcssno int4 NOT NULL, ruleserno int4 NOT NULL, rsultprcssno int4 DEFAULT 0 NULL, rulefldgroupname varchar(50) NULL, rulefldname varchar(50) NULL, cmprctnt varchar(20) NULL, CONSTRAINT tseaifr01_pkey PRIMARY KEY (eaisvcname, svcprcssno, ruleserno));


-- eai.tseaifr02 definition

-- Drop table

-- DROP TABLE tseaifr02;

CREATE TABLE tseaifr02 ( routname varchar(50) NOT NULL, motivrouturiname varchar(200) NULL, adptrcd bpchar(3) NULL, nonmotivrouturiname varchar(200) NULL, layerdstcd bpchar(1) NULL, CONSTRAINT tseaifr02_pkey PRIMARY KEY (routname));


-- eai.tseaifr03 definition

-- Drop table

-- DROP TABLE tseaifr03;

CREATE TABLE tseaifr03 ( eaisvcname varchar(30) NOT NULL, etractdstcd bpchar(2) NOT NULL, fldprcssno int4 NOT NULL, msgdstcd bpchar(3) NULL, bzwkfldname varchar(200) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, CONSTRAINT tseaifr03_pkey PRIMARY KEY (eaisvcname, etractdstcd, fldprcssno));


-- eai.tseaifr04 definition

-- Drop table

-- DROP TABLE tseaifr04;

CREATE TABLE tseaifr04 ( adptrbzwkgroupname varchar(50) NOT NULL, msgdstcd bpchar(3) NOT NULL, iodstcd bpchar(1) NOT NULL, groupinorno int4 NOT NULL, fldprcssno int4 NOT NULL, bzwkfldname varchar(400) NULL, clsname varchar(100) NULL, msgfldstartsituval numeric(10) DEFAULT 0 NULL, msgfldlen int4 DEFAULT 0 NULL, nomalprcssctnt varchar(50) NULL, CONSTRAINT tseaifr04_pkey PRIMARY KEY (adptrbzwkgroupname, msgdstcd, iodstcd, groupinorno, fldprcssno));


-- eai.tseaifr05 definition

-- Drop table

-- DROP TABLE tseaifr05;

CREATE TABLE tseaifr05 ( lifecyclclsname varchar(200) NOT NULL, lodinseq int4 DEFAULT 0 NULL, lifecyclusedstcd bpchar(1) NULL, CONSTRAINT tseaifr05_pkey PRIMARY KEY (lifecyclclsname));


-- eai.tseaifr06 definition

-- Drop table

-- DROP TABLE tseaifr06;

CREATE TABLE tseaifr06 ( eaisvcname varchar(30) NOT NULL, svcprcssno int4 NOT NULL, svcroutclsname varchar(100) NULL, adptrroutclsname varchar(100) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, CONSTRAINT tseaifr06_pkey PRIMARY KEY (eaisvcname, svcprcssno));


-- eai.tseaifr07 definition

-- Drop table

-- DROP TABLE tseaifr07;

CREATE TABLE tseaifr07 ( eaisevrinstncname varchar(20) NOT NULL, eaisvcname varchar(30) NOT NULL, extnlinstiidnfiname varchar(8) NOT NULL, dmnddtalsbzwkdsticname varchar(30) NOT NULL, psvsysadptrbzwkgroupname varchar(50) NULL, adptrbzwkname varchar(50) NULL, CONSTRAINT tseaifr07_pkey PRIMARY KEY (eaisevrinstncname, eaisvcname, extnlinstiidnfiname, dmnddtalsbzwkdsticname));


-- eai.tseaifr08 definition

-- Drop table

-- DROP TABLE tseaifr08;

CREATE TABLE tseaifr08 ( codename varchar(10) NULL, nodename varchar(40) NULL, queuename varchar(40) NULL);
CREATE UNIQUE INDEX tseaifr08_pkey ON eai.tseaifr08 USING btree (codename, nodename);


-- eai.tseaifr09 definition

-- Drop table

-- DROP TABLE tseaifr09;

CREATE TABLE tseaifr09 ( "type" varchar(20) NOT NULL, "name" varchar(100) NOT NULL, threshold int4 DEFAULT 0 NULL, useyn bpchar(1) NULL, thresholdpersecond int4 DEFAULT 0 NULL, thresholdtimeunit varchar(12) NULL, CONSTRAINT tseaifr09_pkey PRIMARY KEY (type, name));


-- eai.tseaifr10 definition

-- Drop table

-- DROP TABLE tseaifr10;

CREATE TABLE tseaifr10 ( "type" varchar(20) NOT NULL, "name" varchar(100) NOT NULL, startdate varchar(8) NULL, enddate varchar(8) NULL, useyn bpchar(1) NULL, CONSTRAINT tseaifr10_pkey PRIMARY KEY (type, name));


-- eai.tseaifr11 definition

-- Drop table

-- DROP TABLE tseaifr11;

CREATE TABLE tseaifr11 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, adptrbzwkgroupname varchar(50) NULL, threshold int4 DEFAULT 0 NULL, thresholdpersecond int4 DEFAULT 0 NULL, thresholdtimeunit varchar(12) NULL, CONSTRAINT tseaifr11_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno));


-- eai.tseaihe01 definition

-- Drop table

-- DROP TABLE tseaihe01;

CREATE TABLE tseaihe01 ( eaisvcname varchar(30) NOT NULL, eaibzwkdstcd varchar(4) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcesdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, svcbfclmnlogyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, sevrloglvelno int4 DEFAULT 0 NULL, svcloglvelno int4 DEFAULT 0 NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, eaisvcdesc varchar(400) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, eaigroupcocd bpchar(3) NULL, trantype bpchar(1) NULL, useyn bpchar(1) DEFAULT '1' NULL, verinfo varchar(5) DEFAULT '0' NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, author varchar(20) NULL, internalexternaldvcd bpchar(1) NULL, apicacheyn varchar(1) NULL, apicachetype varchar(255) NULL, CONSTRAINT tseaihe01_pk PRIMARY KEY (eaisvcname));


-- eai.tseaihe02 definition

-- Drop table

-- DROP TABLE tseaihe02;

CREATE TABLE tseaihe02 ( eaisvcname varchar(30) NOT NULL, svcprcssno int4 NOT NULL, psvintfacdsticname varchar(4) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngeonot bpchar(1) NULL, chngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngeonot bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngeonot bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno int4 DEFAULT 0 NULL, outbndroutname varchar(50) NULL, toutval numeric(10) DEFAULT 0 NULL, cmpensvcprcssdsticname varchar(20) NULL, suppldelyn bpchar(1) NULL, hdrctrldstcd bpchar(2) NULL, hdrrefclsname varchar(100) NULL, restoption varchar(1000) NULL, timeoutcode varchar(2) NULL, CONSTRAINT tseaihe02_pk PRIMARY KEY (eaisvcname, svcprcssno));


-- eai.tseaihe03 definition

-- Drop table

-- DROP TABLE tseaihe03;

CREATE TABLE tseaihe03 ( extnlinstiidnfiname varchar(8) NOT NULL, svcprcssno int4 NOT NULL, psvintfacdsticname varchar(4) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngeonot bpchar(1) NULL, chngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngeonot bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngeonot bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno int4 DEFAULT 0 NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssdsticname varchar(20) NULL, suppldelyn bpchar(1) NULL, hdrctrldstcd bpchar(2) NULL, hdrrefclsname varchar(100) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, adptrbzwkgroupdesc varchar(200) NULL, useyn bpchar(1) DEFAULT '1' NULL, CONSTRAINT tseaihe03_pkey PRIMARY KEY (extnlinstiidnfiname, svcprcssno));


-- eai.tseaihe04 definition

-- Drop table

-- DROP TABLE tseaihe04;

CREATE TABLE tseaihe04 ( extnlinstiidnfiname varchar(8) NOT NULL, svcprcssno int4 NOT NULL, psvintfacdsticname varchar(4) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngeonot bpchar(1) NULL, chngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngeonot bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngeonot bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno int4 DEFAULT 0 NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssdsticname varchar(20) NULL, suppldelyn bpchar(1) NULL, hdrctrldstcd bpchar(2) NULL, hdrrefclsname varchar(100) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms bpchar(17) NULL, adptrbzwkgroupdesc varchar(200) NULL, useyn bpchar(1) DEFAULT '1' NULL, CONSTRAINT tseaihe04_pkey PRIMARY KEY (extnlinstiidnfiname, svcprcssno));


-- eai.tseaihs02 definition

-- Drop table

-- DROP TABLE tseaihs02;

CREATE TABLE tseaihs02 ( nwuapplcd bpchar(3) NOT NULL, keymgtmsgctnt varchar(50) NOT NULL, msghdrctnt varchar(4000) NULL, eaimsgstorgymd bpchar(8) NULL, CONSTRAINT tseaihs02_pkey PRIMARY KEY (nwuapplcd, keymgtmsgctnt));


-- eai.tseaihs03 definition

-- Drop table

-- DROP TABLE tseaihs03;

CREATE TABLE tseaihs03 ( columnname varchar(50) NOT NULL, columndesc varchar(400) NULL, columnlength numeric(10) DEFAULT 0 NULL, iskey varchar(1) NULL, keyseq numeric(10) DEFAULT 0 NULL, isinterface varchar(1) NULL, comboname varchar(40) NULL, combodepth numeric(10) DEFAULT 0 NULL, columndefault varchar(200) NULL, orderseq numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaihs03_pkey PRIMARY KEY (columnname));


-- eai.tseaihs04 definition

-- Drop table

-- DROP TABLE tseaihs04;

CREATE TABLE tseaihs04 ( bzwksvckeyname varchar(200) NOT NULL, eaisvcname varchar(40) NULL, eaitranname varchar(24) NULL, eaisendrecv varchar(1) NULL, eaidirection varchar(1) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms varchar(17) NULL, CONSTRAINT tseaihs04_pk PRIMARY KEY (bzwksvckeyname));


-- eai.tseaihs05 definition

-- Drop table

-- DROP TABLE tseaihs05;

CREATE TABLE tseaihs05 ( bzwksvckeyname varchar(200) NOT NULL, columnname varchar(50) NOT NULL, columnvalue varchar(200) NULL, CONSTRAINT tseaihs05_pkey PRIMARY KEY (bzwksvckeyname, columnname));


-- eai.tseaihs13 definition

-- Drop table

-- DROP TABLE tseaihs13;

CREATE TABLE tseaihs13 ( columnname varchar(50) NOT NULL, columndesc varchar(400) NULL, columnlength numeric(10) DEFAULT 0 NULL, iskey varchar(1) NULL, keyseq numeric(10) DEFAULT 0 NULL, isinterface varchar(1) NULL, comboname varchar(40) NULL, combodepth numeric(10) DEFAULT 0 NULL, columndefault varchar(200) NULL, orderseq numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaihs13_pkey PRIMARY KEY (columnname));


-- eai.tseaihs14 definition

-- Drop table

-- DROP TABLE tseaihs14;

CREATE TABLE tseaihs14 ( bzwksvckeyname varchar(200) NOT NULL, modfimgtstusdstcd bpchar(1) NULL, eailastamndyms varchar(17) NULL, CONSTRAINT tseaihs14_pk PRIMARY KEY (bzwksvckeyname));


-- eai.tseaihs15 definition

-- Drop table

-- DROP TABLE tseaihs15;

CREATE TABLE tseaihs15 ( bzwksvckeyname varchar(200) NOT NULL, columnname varchar(50) NOT NULL, columnvalue varchar(200) NULL, CONSTRAINT tseaihs15_pkey PRIMARY KEY (bzwksvckeyname, columnname));


-- eai.tseaiif03 definition

-- Drop table

-- DROP TABLE tseaiif03;

CREATE TABLE tseaiif03 ( groupcocd bpchar(3) NOT NULL, companycode varchar(20) NOT NULL, appcode bpchar(3) NOT NULL, bzwkdstcode bpchar(3) NOT NULL, bzwkname varchar(42) NULL, companyname varchar(42) NULL, connetinsticode varchar(20) NULL, connetinsticodename varchar(42) NULL, onlineyn bpchar(1) NULL, companyitcontactname varchar(52) NULL, companyitcontacttelno varchar(16) NULL, bzwkcontactname varchar(42) NULL, bzwkcontactperson varchar(52) NULL, itcontactpointname varchar(42) NULL, itcontactpointperson1 varchar(52) NULL, itcontactpointperson2 varchar(52) NULL, CONSTRAINT tseaiif03_pkey PRIMARY KEY (groupcocd, companycode, appcode, bzwkdstcode));


-- eai.tseaiil01 definition

-- Drop table

-- DROP TABLE tseaiil01;

CREATE TABLE tseaiil01 ( eaibzwkdstcd varchar(4) NOT NULL, modfimgtpckagno bpchar(20) NOT NULL, hostname varchar(50) NOT NULL, modfimgtmodfiyms bpchar(14) NOT NULL, dtecnvsnyn bpchar(1) NOT NULL, eaiaplyyn bpchar(1) NOT NULL, chmnerrcd bpchar(3) NOT NULL, chmnknddstcd bpchar(1) NOT NULL);


-- eai.tseaiil02 definition

-- Drop table

-- DROP TABLE tseaiil02;

CREATE TABLE tseaiil02 ( eaisvcname varchar(30) NOT NULL, chngmsgidname varchar(50) NOT NULL, bascrspnschngmsgidname varchar(50) NOT NULL, errrspnschngmsgidname varchar(50) NOT NULL, aplychngmsgfldname varchar(30) NOT NULL, psvintfacdsticname varchar(10) NOT NULL);


-- eai.tseaiil03 definition

-- Drop table

-- DROP TABLE tseaiil03;

CREATE TABLE tseaiil03 ( chmnerrcd bpchar(3) NOT NULL, chmnerrcdhanglname varchar(100) NOT NULL);


-- eai.tseaiil04 definition

-- Drop table

-- DROP TABLE tseaiil04;

CREATE TABLE tseaiil04 ( eaicardbzwkdstcd varchar(4) NOT NULL, eaibzwkdstcd varchar(4) NULL, CONSTRAINT tseaiil04_pkey PRIMARY KEY (eaicardbzwkdstcd));


-- eai.tseailg11 definition

-- Drop table

-- DROP TABLE tseailg11;

CREATE TABLE tseailg11 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL, CONSTRAINT tseailg11_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg12 definition

-- Drop table

-- DROP TABLE tseailg12;

CREATE TABLE tseailg12 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL, CONSTRAINT tseailg12_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg13 definition

-- Drop table

-- DROP TABLE tseailg13;

CREATE TABLE tseailg13 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL);


-- eai.tseailg14 definition

-- Drop table

-- DROP TABLE tseailg14;

CREATE TABLE tseailg14 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL, CONSTRAINT tseailg14_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg15 definition

-- Drop table

-- DROP TABLE tseailg15;

CREATE TABLE tseailg15 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL);


-- eai.tseailg16 definition

-- Drop table

-- DROP TABLE tseailg16;

CREATE TABLE tseailg16 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL, CONSTRAINT tseailg16_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg17 definition

-- Drop table

-- DROP TABLE tseailg17;

CREATE TABLE tseailg17 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, svchmseonot bpchar(1) NULL, svcmotivusedstcd bpchar(4) NULL, svcprcssdsticname varchar(10) NULL, flowctrlroutname varchar(50) NULL, intgradsticname varchar(6) NULL, gstatsvcdsticname varchar(15) NULL, svcprcssno bpchar(2) NULL, svcbfclmnlogyn bpchar(1) NULL, stndmsguseyn bpchar(1) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, prsntmsgidname varchar(60) NULL, rspnserrcdname bpchar(12) NULL, msgprcssyms bpchar(17) NULL, sevrloglvelno bpchar(1) NULL, svcloglvelno bpchar(1) NULL, erreaisvcname varchar(30) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvbzwksysname varchar(5) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, flovryn bpchar(1) NULL, chngyn bpchar(1) NULL, chngmsgidname varchar(50) NULL, inptmsgidname varchar(200) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bascrspnschngyn bpchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, errrspnschngyn bpchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, nextsvcprcssno bpchar(2) NULL, outbndroutname varchar(50) NULL, toutval int4 DEFAULT 0 NULL, cmpensvcprcssname varchar(20) NULL, supplbzwkdatayn bpchar(1) NULL, keymgtmsgctnt varchar(40) NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, eaigroupcodstcd bpchar(3) NULL, pguid varchar(40) NULL, trantype bpchar(1) NULL, rspnschngmsgtype bpchar(1) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(1000) NULL, sevrgroupname varchar(20) NULL, bzwkdatactnt text NULL, companycode varchar(20) NULL, adptrinsticode varchar(20) NULL, splizlength numeric(10) DEFAULT 0 NULL, txid varchar(20) NULL, refkey varchar(200) NULL, extbizcd varchar(5) NULL, stdlayoutname varchar NULL, clientid varchar(128) NULL, orgguid varchar(40) NULL, userid varchar(20) NULL, CONSTRAINT tseailg17_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg21 definition

-- Drop table

-- DROP TABLE tseailg21;

CREATE TABLE tseailg21 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg21_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg22 definition

-- Drop table

-- DROP TABLE tseailg22;

CREATE TABLE tseailg22 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg22_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg23 definition

-- Drop table

-- DROP TABLE tseailg23;

CREATE TABLE tseailg23 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg23_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg24 definition

-- Drop table

-- DROP TABLE tseailg24;

CREATE TABLE tseailg24 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg24_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg25 definition

-- Drop table

-- DROP TABLE tseailg25;

CREATE TABLE tseailg25 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg25_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg26 definition

-- Drop table

-- DROP TABLE tseailg26;

CREATE TABLE tseailg26 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg26_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg27 definition

-- Drop table

-- DROP TABLE tseailg27;

CREATE TABLE tseailg27 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, bzwkdataserno int4 NOT NULL, logprcssserno bpchar(3) NOT NULL, bzwkdatactnt text NULL, CONSTRAINT tseailg27_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, bzwkdataserno, logprcssserno));


-- eai.tseailg31 definition

-- Drop table

-- DROP TABLE tseailg31;

CREATE TABLE tseailg31 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg31_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg32 definition

-- Drop table

-- DROP TABLE tseailg32;

CREATE TABLE tseailg32 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg32_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg33 definition

-- Drop table

-- DROP TABLE tseailg33;

CREATE TABLE tseailg33 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg33_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg34 definition

-- Drop table

-- DROP TABLE tseailg34;

CREATE TABLE tseailg34 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL);


-- eai.tseailg35 definition

-- Drop table

-- DROP TABLE tseailg35;

CREATE TABLE tseailg35 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg35_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg36 definition

-- Drop table

-- DROP TABLE tseailg36;

CREATE TABLE tseailg36 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg36_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg37 definition

-- Drop table

-- DROP TABLE tseailg37;

CREATE TABLE tseailg37 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, logprcssserno bpchar(3) NOT NULL, eaisvcname varchar(30) NULL, rspnserrcdname bpchar(12) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, eaierrcd bpchar(12) NULL, eaierrctnt varchar(4000) NULL, eaisevrinstncname varchar(20) NULL, lgingsysid bpchar(12) NULL, msgprcssyms bpchar(17) NULL, eaigroupcodstcd bpchar(3) NULL, CONSTRAINT tseailg37_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno, logprcssserno));


-- eai.tseailg41 definition

-- Drop table

-- DROP TABLE tseailg41;

CREATE TABLE tseailg41 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg41_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg42 definition

-- Drop table

-- DROP TABLE tseailg42;

CREATE TABLE tseailg42 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg42_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg43 definition

-- Drop table

-- DROP TABLE tseailg43;

CREATE TABLE tseailg43 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg43_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg44 definition

-- Drop table

-- DROP TABLE tseailg44;

CREATE TABLE tseailg44 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg44_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg45 definition

-- Drop table

-- DROP TABLE tseailg45;

CREATE TABLE tseailg45 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg45_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg46 definition

-- Drop table

-- DROP TABLE tseailg46;

CREATE TABLE tseailg46 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg46_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseailg47 definition

-- Drop table

-- DROP TABLE tseailg47;

CREATE TABLE tseailg47 ( eaisvcserno varchar(300) NOT NULL, logprcssserno varchar(3) NOT NULL, layoutname varchar(200) NULL, headerdata varchar(4000) NULL, encode varchar(50) NULL, "type" varchar(20) NULL, CONSTRAINT tseailg47_pkey PRIMARY KEY (eaisvcserno, logprcssserno));


-- eai.tseaimn04 definition

-- Drop table

-- DROP TABLE tseaimn04;

CREATE TABLE tseaimn04 ( userid varchar(20) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, CONSTRAINT tseaimn04_pkey PRIMARY KEY (userid, eaibzwkdstcd));


-- eai.tseaimo01 definition

-- Drop table

-- DROP TABLE tseaimo01;

CREATE TABLE tseaimo01 ( eaisevrdstcd bpchar(1) NOT NULL, eaiosidinstiname varchar(200) NOT NULL, baseymd bpchar(8) NOT NULL);
CREATE UNIQUE INDEX tseaimo01_pkey ON eai.tseaimo01 USING btree (eaisevrdstcd, eaiosidinstiname);


-- eai.tseaimo02 definition

-- Drop table

-- DROP TABLE tseaimo02;

CREATE TABLE tseaimo02 ( eaisevrdstcd bpchar(1) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, bzwkdsticname varchar(100) NOT NULL, baseymd bpchar(8) NULL, CONSTRAINT tseaimo02_pkey PRIMARY KEY (eaisevrdstcd, eaibzwkdstcd, bzwkdsticname));


-- eai.tseaims01 definition

-- Drop table

-- DROP TABLE tseaims01;

CREATE TABLE tseaims01 ( msg bpchar(12) NOT NULL, msgctnt varchar(400) NULL, treatmatrctnt varchar(400) NULL, CONSTRAINT tseaims01_pkey PRIMARY KEY (msg));


-- eai.tseaims02 definition

-- Drop table

-- DROP TABLE tseaims02;

CREATE TABLE tseaims02 ( eaisvcname varchar(30) NOT NULL, svcprcssno int4 NOT NULL, refmsgidno int4 NOT NULL, refmsgidname varchar(50) NULL, CONSTRAINT tseaims02_pkey PRIMARY KEY (eaisvcname, svcprcssno, refmsgidno));


-- eai.tseaiqm01 definition

-- Drop table

-- DROP TABLE tseaiqm01;

CREATE TABLE tseaiqm01 ( nonsyncztranquename varchar(100) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiquebzwkctnt varchar(200) NULL, queuseyn bpchar(1) NULL, queusagdstcd bpchar(1) NULL, eaibzwkdstcd varchar(4) NULL, eaiquebzwkdtalsctnt varchar(400) NULL, eaiquecrtcnmvlval numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaiqm01_pkey PRIMARY KEY (nonsyncztranquename, eaisevrinstncname));


-- eai.tseaiqm02 definition

-- Drop table

-- DROP TABLE tseaiqm02;

CREATE TABLE tseaiqm02 ( quercvername varchar(100) NOT NULL, nonsyncztranquename varchar(100) NULL, nonsyncztranobstclquename varchar(100) NULL, quemsgselctctnt varchar(1000) NULL, senddlayttmval numeric(10) DEFAULT 0 NULL, sendretralnotms int4 DEFAULT 0 NULL, quercvercnt numeric(10) DEFAULT 0 NULL, quercverdtalsctnt varchar(200) NULL, bascquercveryn bpchar(1) NULL, eaisevrinstncname varchar(20) NULL, CONSTRAINT tseaiqm02_pkey PRIMARY KEY (quercvername));


-- eai.tseairm06 definition

-- Drop table

-- DROP TABLE tseairm06;

CREATE TABLE tseairm06 ( userid varchar(20) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, savetype bpchar(1) NULL, CONSTRAINT tseairm06_pkey PRIMARY KEY (userid, eaibzwkdstcd));


-- eai.tseairm11 definition

-- Drop table

-- DROP TABLE tseairm11;

CREATE TABLE tseairm11 ( eaimonijobdstcd bpchar(1) NOT NULL, eaimonisvcdstcd bpchar(1) NOT NULL, statcymd bpchar(8) NOT NULL, statchms bpchar(6) NOT NULL, eaimonisyshostname varchar(20) NOT NULL, eaimoniprcssnoitm numeric(10) DEFAULT 0 NULL, eaimonitoutnoitm numeric(10) DEFAULT 0 NULL, eaimonierrnoitm numeric(10) DEFAULT 0 NULL, maxssperprcssqanty numeric(10, 2) DEFAULT 0.00 NULL, CONSTRAINT tseairm11_pkey PRIMARY KEY (eaimonijobdstcd, eaimonisvcdstcd, statcymd, statchms, eaimonisyshostname));


-- eai.tseairm13 definition

-- Drop table

-- DROP TABLE tseairm13;

CREATE TABLE tseairm13 ( statcymd bpchar(8) NOT NULL, eaimonisvcdstcd bpchar(1) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, intfacsendtrancd bpchar(15) NOT NULL, testautonyn bpchar(1) NOT NULL, eaitransucssnoitm numeric(10) DEFAULT 0 NULL, eaitranfailnoitm numeric(10) DEFAULT 0 NULL, eaitranwholnoitm numeric(10) DEFAULT 0 NULL, gstatsysadptrbzwkgroupname varchar(50) NOT NULL, psvsysadptrbzwkgroupname varchar(50) NOT NULL, osidinstino bpchar(12) NULL, screnno bpchar(11) NOT NULL, CONSTRAINT tseairm13_pkey PRIMARY KEY (statcymd, eaimonisvcdstcd, eaibzwkdstcd, eaisvcname, intfacsendtrancd, testautonyn, gstatsysadptrbzwkgroupname, psvsysadptrbzwkgroupname, screnno));


-- eai.tseairm14 definition

-- Drop table

-- DROP TABLE tseairm14;

CREATE TABLE tseairm14 ( eaisvcname varchar(30) NOT NULL, adptrbzwkgroupname varchar(50) NOT NULL, eaiinstitestyn bpchar(1) NOT NULL, eaiinstitestctnt varchar(50) NULL, CONSTRAINT tseairm14_pkey PRIMARY KEY (eaisvcname, adptrbzwkgroupname));


-- eai.tseairm15 definition

-- Drop table

-- DROP TABLE tseairm15;

CREATE TABLE tseairm15 ( baseinfodstcd bpchar(3) NOT NULL, bzwkgroupname varchar(5) NOT NULL, eaigroupcodstcd bpchar(3) NOT NULL, baseymd bpchar(8) NOT NULL, prcssnoitm numeric(10) DEFAULT 0 NULL, tpsnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseairm15_pkey PRIMARY KEY (baseinfodstcd, bzwkgroupname, eaigroupcodstcd, baseymd));


-- eai.tseaise01 definition

-- Drop table

-- DROP TABLE tseaise01;

CREATE TABLE tseaise01 ( recvtranname varchar(15) NOT NULL, eaisvcname varchar(30) NOT NULL, eaisvcdesc varchar(200) NOT NULL, gstatsysadptrbzwkgroupname varchar(50) NOT NULL, psvsysadptrbzwkgroupname varchar(50) NOT NULL, instiname varchar(30) NOT NULL, kbbzwkrsempname varchar(30) NOT NULL);


-- eai.tseaism01 definition

-- Drop table

-- DROP TABLE tseaism01;

CREATE TABLE tseaism01 ( userid varchar(30) NOT NULL, session_id varchar(150) NULL, user_name varchar(30) NULL, rofc_cd varchar(10) NULL, brn_name varchar(200) NULL, brn_cd varchar(10) NULL, session_status varchar(10) NULL, wsoc_instance varchar(30) NULL, wsoc_remote_addr varchar(40) NULL, wsoc_session_status varchar(10) NULL, create_time bpchar(14) NULL, terminal_id varchar(30) NULL, CONSTRAINT tseaism01_pkey PRIMARY KEY (userid));


-- eai.tseaism02 definition

-- Drop table

-- DROP TABLE tseaism02;

CREATE TABLE tseaism02 ( guid varchar(150) NOT NULL, push_dvsn_cd bpchar(1) NULL, push_target varchar(1000) NULL, push_target_count numeric(10) DEFAULT 0 NULL, push_datetime bpchar(14) NULL, CONSTRAINT tseaism02_pk PRIMARY KEY (guid));


-- eai.tseaism03 definition

-- Drop table

-- DROP TABLE tseaism03;

CREATE TABLE tseaism03 ( guid varchar(150) NOT NULL, userid varchar(30) NULL, session_id varchar(150) NULL, instance_id varchar(30) NULL, wsoc_remote_addr varchar(40) NULL, push_result varchar(10) NULL, error_content varchar(4000) NULL, push_datetime bpchar(14) NULL, CONSTRAINT tseaism03_pk PRIMARY KEY (guid));


-- eai.tseaism04 definition

-- Drop table

-- DROP TABLE tseaism04;

CREATE TABLE tseaism04 ( terminal_no varchar(30) NOT NULL, rofc_cd varchar(10) NULL, brn_name varchar(200) NULL, brn_cd varchar(10) NULL, soc_instance varchar(30) NULL, soc_remote_addr varchar(40) NULL, soc_session_status varchar(10) NULL, create_time bpchar(14) NULL, CONSTRAINT tseaism04_pkey PRIMARY KEY (terminal_no));


-- eai.tseaism05 definition

-- Drop table

-- DROP TABLE tseaism05;

CREATE TABLE tseaism05 ( historyid varchar(40) NOT NULL, guid varchar(38) NULL, userid varchar(20) NULL, "uuid" varchar(40) NULL, historydstcd varchar(10) NULL, rspnsrsltdvsn varchar(1) NULL, body varchar(1000) NULL, trantime varchar(20) NULL, CONSTRAINT tseaism05_pkey PRIMARY KEY (historyid));


-- eai.tseaisq01 definition

-- Drop table

-- DROP TABLE tseaisq01;

CREATE TABLE tseaisq01 ( sequence_name varchar(255) NULL, next_val numeric(10) NULL);


-- eai.tseaisr01 definition

-- Drop table

-- DROP TABLE tseaisr01;

CREATE TABLE tseaisr01 ( baseymd bpchar(8) NOT NULL, basehh bpchar(2) NOT NULL, basehhmm bpchar(4) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaipsvprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaitotalprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, errznoitm numeric(10) DEFAULT 0 NULL, toutnoitm numeric(10) DEFAULT 0 NULL, nomalnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaisr01_pkey PRIMARY KEY (baseymd, basehh, basehhmm, eaibzwkdstcd, eaisvcname, eaisevrinstncname));


-- eai.tseaisr02 definition

-- Drop table

-- DROP TABLE tseaisr02;

CREATE TABLE tseaisr02 ( baseymd bpchar(8) NOT NULL, basehh bpchar(2) NOT NULL, basehhmm bpchar(4) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, intfacsendtrancd bpchar(15) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaipsvprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaitotalprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, errznoitm numeric(10) DEFAULT 0 NULL, toutnoitm numeric(10) DEFAULT 0 NULL, nomalnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaisr02_pkey PRIMARY KEY (baseymd, basehh, basehhmm, eaibzwkdstcd, eaisvcname, intfacsendtrancd, eaisevrinstncname));


-- eai.tseaisr03 definition

-- Drop table

-- DROP TABLE tseaisr03;

CREATE TABLE tseaisr03 ( baseymd bpchar(8) NOT NULL, basehh bpchar(2) NOT NULL, basehhmm bpchar(4) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, screnno bpchar(11) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaipsvprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaitotalprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, errznoitm numeric(10) DEFAULT 0 NULL, toutnoitm numeric(10) DEFAULT 0 NULL, nomalnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaisr03_pkey PRIMARY KEY (baseymd, basehh, basehhmm, eaibzwkdstcd, eaisvcname, screnno, eaisevrinstncname));


-- eai.tseaisr04 definition

-- Drop table

-- DROP TABLE tseaisr04;

CREATE TABLE tseaisr04 ( baseymd bpchar(8) NOT NULL, basehh bpchar(2) NOT NULL, basehhmm bpchar(4) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, adptrbzwkgroupname varchar(50) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaipsvprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaitotalprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, errznoitm numeric(10) DEFAULT 0 NULL, toutnoitm numeric(10) DEFAULT 0 NULL, nomalnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaisr04_pkey PRIMARY KEY (baseymd, basehh, basehhmm, eaibzwkdstcd, eaisvcname, adptrbzwkgroupname, eaisevrinstncname));


-- eai.tseaisr05 definition

-- Drop table

-- DROP TABLE tseaisr05;

CREATE TABLE tseaisr05 ( baseymd bpchar(8) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, eaisevrinstncname varchar(20) NOT NULL, eaiprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaipsvprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, eaitotalprcssttmval numeric(10, 6) DEFAULT 0.000000 NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, errznoitm numeric(10) DEFAULT 0 NULL, toutnoitm numeric(10) DEFAULT 0 NULL, nomalnoitm numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaisr05_pkey PRIMARY KEY (baseymd, eaibzwkdstcd, eaisvcname, eaisevrinstncname));


-- eai.tseaisr06 definition

-- Drop table

-- DROP TABLE tseaisr06;

CREATE TABLE tseaisr06 ( baseymd bpchar(8) NOT NULL, sevrdstcd bpchar(3) NOT NULL, groupcocd bpchar(3) NOT NULL, tranfmatdstcd bpchar(6) NOT NULL, wholprcssnoitm numeric(10) DEFAULT 0 NULL, tpsnoitm numeric(10) DEFAULT 0 NULL, tpsoccurhms bpchar(6) NULL, CONSTRAINT tseaisr06_pkey PRIMARY KEY (baseymd, sevrdstcd, groupcocd, tranfmatdstcd));


-- eai.tseaist01 definition

-- Drop table

-- DROP TABLE tseaist01;

CREATE TABLE tseaist01 ( statcjobymd bpchar(8) NOT NULL, statcjobstarthms bpchar(16) NOT NULL, statcjobendhms bpchar(16) NULL, sucssyn bpchar(1) NULL, errmsg varchar(4000) NULL, statcjobcycldstcd bpchar(1) NOT NULL, CONSTRAINT tseaist01_pkey PRIMARY KEY (statcjobymd, statcjobcycldstcd));


-- eai.tseaist02 definition

-- Drop table

-- DROP TABLE tseaist02;

CREATE TABLE tseaist02 ( statcymd bpchar(8) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, s0hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s0hherrnoitm numeric(10) DEFAULT 0 NULL, s0hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s0hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s1hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s1hherrnoitm numeric(10) DEFAULT 0 NULL, s1hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s1hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s2hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s2hherrnoitm numeric(10) DEFAULT 0 NULL, s2hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s2hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s3hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s3hherrnoitm numeric(10) DEFAULT 0 NULL, s3hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s3hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s4hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s4hherrnoitm numeric(10) DEFAULT 0 NULL, s4hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s4hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s5hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s5hherrnoitm numeric(10) DEFAULT 0 NULL, s5hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s5hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s6hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s6hherrnoitm numeric(10) DEFAULT 0 NULL, s6hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s6hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s7hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s7hherrnoitm numeric(10) DEFAULT 0 NULL, s7hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s7hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s8hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s8hherrnoitm numeric(10) DEFAULT 0 NULL, s8hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s8hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s9hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s9hherrnoitm numeric(10) DEFAULT 0 NULL, s9hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s9hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s10hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s10hherrnoitm numeric(10) DEFAULT 0 NULL, s10hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s10hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s11hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s11hherrnoitm numeric(10) DEFAULT 0 NULL, s11hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s11hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s12hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s12hherrnoitm numeric(10) DEFAULT 0 NULL, s12hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s12hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s13hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s13hherrnoitm numeric(10) DEFAULT 0 NULL, s13hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s13hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s14hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s14hherrnoitm numeric(10) DEFAULT 0 NULL, s14hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s14hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s15hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s15hherrnoitm numeric(10) DEFAULT 0 NULL, s15hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s15hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s16hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s16hherrnoitm numeric(10) DEFAULT 0 NULL, s16hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s16hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s17hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s17hherrnoitm numeric(10) DEFAULT 0 NULL, s17hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s17hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s18hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s18hherrnoitm numeric(10) DEFAULT 0 NULL, s18hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s18hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s19hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s19hherrnoitm numeric(10) DEFAULT 0 NULL, s19hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s19hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s20hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s20hherrnoitm numeric(10) DEFAULT 0 NULL, s20hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s20hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s21hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s21hherrnoitm numeric(10) DEFAULT 0 NULL, s21hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s21hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s22hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s22hherrnoitm numeric(10) DEFAULT 0 NULL, s22hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s22hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s23hhtrsmtnoitm numeric(10) DEFAULT 0 NULL, s23hherrnoitm numeric(10) DEFAULT 0 NULL, s23hhrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s23hhrspnsmaxval numeric(10, 3) DEFAULT 0.000 NULL, s0hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s1hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s2hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s3hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s4hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s5hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s6hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s7hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s8hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s9hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s10hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s11hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s12hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s13hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s14hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s15hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s16hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s17hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s18hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s19hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s20hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s21hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s22hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s23hhrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, psvbzwksysname varchar(30) NOT NULL, CONSTRAINT pk_tseaist02 PRIMARY KEY (psvbzwksysname, statcymd, eaibzwkdstcd, eaisvcname));


-- eai.tseaist03 definition

-- Drop table

-- DROP TABLE tseaist03;

CREATE TABLE tseaist03 ( statcym bpchar(6) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, s1ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s1dderrnoitm numeric(10) DEFAULT 0 NULL, s1ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s2ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s2dderrnoitm numeric(10) DEFAULT 0 NULL, s2ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s3ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s3dderrnoitm numeric(10) DEFAULT 0 NULL, s3ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s4ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s4dderrnoitm numeric(10) DEFAULT 0 NULL, s4ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s5ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s5dderrnoitm numeric(10) DEFAULT 0 NULL, s5ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s6ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s6dderrnoitm numeric(10) DEFAULT 0 NULL, s6ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s7ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s7dderrnoitm numeric(10) DEFAULT 0 NULL, s7ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s8ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s8dderrnoitm numeric(10) DEFAULT 0 NULL, s8ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s9ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s9dderrnoitm numeric(10) DEFAULT 0 NULL, s9ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s10ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s10dderrnoitm numeric(10) DEFAULT 0 NULL, s10ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s11ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s11dderrnoitm numeric(10) DEFAULT 0 NULL, s11ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s12ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s12dderrnoitm numeric(10) DEFAULT 0 NULL, s12ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s13ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s13dderrnoitm numeric(10) DEFAULT 0 NULL, s13ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s14ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s14dderrnoitm numeric(10) DEFAULT 0 NULL, s14ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s15ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s15dderrnoitm numeric(10) DEFAULT 0 NULL, s15ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s16ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s16dderrnoitm numeric(10) DEFAULT 0 NULL, s16ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s17ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s17dderrnoitm numeric(10) DEFAULT 0 NULL, s17ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s18ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s18dderrnoitm numeric(10) DEFAULT 0 NULL, s18ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s19ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s19dderrnoitm numeric(10) DEFAULT 0 NULL, s19ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s20ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s20dderrnoitm numeric(10) DEFAULT 0 NULL, s20ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s21ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s21dderrnoitm numeric(10) DEFAULT 0 NULL, s21ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s22ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s22dderrnoitm numeric(10) DEFAULT 0 NULL, s22ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s23ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s23dderrnoitm numeric(10) DEFAULT 0 NULL, s23ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s24ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s24dderrnoitm numeric(10) DEFAULT 0 NULL, s24ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s25ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s25dderrnoitm numeric(10) DEFAULT 0 NULL, s25ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s26ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s26dderrnoitm numeric(10) DEFAULT 0 NULL, s26ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s27ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s27dderrnoitm numeric(10) DEFAULT 0 NULL, s27ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s28ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s28dderrnoitm numeric(10) DEFAULT 0 NULL, s28ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s29ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s29dderrnoitm numeric(10) DEFAULT 0 NULL, s29ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s30ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s30dderrnoitm numeric(10) DEFAULT 0 NULL, s30ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s31ddtrsmtnoitm numeric(10) DEFAULT 0 NULL, s31dderrnoitm numeric(10) DEFAULT 0 NULL, s31ddrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s1ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s2ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s3ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s4ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s5ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s6ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s7ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s8ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s9ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s10ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s11ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s12ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s13ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s14ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s15ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s16ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s17ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s18ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s19ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s20ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s21ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s22ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s23ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s24ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s25ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s26ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s27ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s28ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s29ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s30ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, s31ddrspnssumval numeric(15, 3) DEFAULT 0.000 NULL, psvbzwksysname varchar(30) NOT NULL, CONSTRAINT pk_tseaist03 PRIMARY KEY (psvbzwksysname, statcym, eaibzwkdstcd, eaisvcname));


-- eai.tseaist04 definition

-- Drop table

-- DROP TABLE tseaist04;

CREATE TABLE tseaist04 ( eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, s1mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s1mnerrnoitm numeric(10) DEFAULT 0 NULL, s1mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s2mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s2mnerrnoitm numeric(10) DEFAULT 0 NULL, s2mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s3mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s3mnerrnoitm numeric(10) DEFAULT 0 NULL, s3mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s4mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s4mnerrnoitm numeric(10) DEFAULT 0 NULL, s4mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s5mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s5mnerrnoitm numeric(10) DEFAULT 0 NULL, s5mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s6mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s6mnerrnoitm numeric(10) DEFAULT 0 NULL, s6mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s7mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s7mnerrnoitm numeric(10) DEFAULT 0 NULL, s7mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s8mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s8mnerrnoitm numeric(10) DEFAULT 0 NULL, s8mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s9mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s9mnerrnoitm numeric(10) DEFAULT 0 NULL, s9mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s10mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s10mnerrnoitm numeric(10) DEFAULT 0 NULL, s10mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s11mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s11mnerrnoitm numeric(10) DEFAULT 0 NULL, s11mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, s12mntrsmtnoitm numeric(10) DEFAULT 0 NULL, s12mnerrnoitm numeric(10) DEFAULT 0 NULL, s12mnrspnsavgval numeric(10, 3) DEFAULT 0.000 NULL, psvbzwksysname varchar(30) NOT NULL, statcy varchar(4) NOT NULL, CONSTRAINT pk_tseaist04 PRIMARY KEY (psvbzwksysname, statcy, eaibzwkdstcd, eaisvcname));


-- eai.tseaist05 definition

-- Drop table

-- DROP TABLE tseaist05;

CREATE TABLE tseaist05 ( statcgathrhms bpchar(16) NOT NULL, eaisevrinstncname varchar(20) NULL, cpuuseruseval numeric(10) DEFAULT 0 NULL, cpusysuseval numeric(10) DEFAULT 0 NULL, cpuwaitval numeric(10) DEFAULT 0 NULL, mmryitrchval numeric(10) DEFAULT 0 NULL, mmryretunval numeric(10) DEFAULT 0 NULL, mmryinspcval numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaist05_pkey PRIMARY KEY (statcgathrhms));


-- eai.tseaist06 definition

-- Drop table

-- DROP TABLE tseaist06;

CREATE TABLE tseaist06 ( statcymd varchar(8) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, appdstcd varchar(10) NOT NULL, companycode varchar(20) NOT NULL, adptrinsticode varchar(20) NOT NULL, typecode bpchar(1) NOT NULL, totalcnt int8 DEFAULT 0 NULL, successcnt int8 DEFAULT 0 NULL, errorcnt int8 DEFAULT 0 NULL, totallen numeric(10) DEFAULT 0 NULL, successlen numeric(10) DEFAULT 0 NULL, errorlen numeric(10) DEFAULT 0 NULL, CONSTRAINT tseaist06_pkey PRIMARY KEY (statcymd, eaibzwkdstcd, appdstcd, companycode, adptrinsticode, typecode));


-- eai.tseaist10 definition

-- Drop table

-- DROP TABLE tseaist10;

CREATE TABLE tseaist10 ( statcymd varchar(8) NOT NULL, eaibzwkdstcd varchar(4) NOT NULL, eaisvcname varchar(30) NOT NULL, hh varchar(2) NOT NULL, mm varchar(2) NOT NULL, instid varchar(30) NOT NULL, psvbzwksysname varchar(30) NOT NULL, smtrsmtnoitm numeric(10) NOT NULL, smerrnoitm numeric(10) NOT NULL, smspnssumval numeric(18) NOT NULL, smspnsmaxval numeric(10, 3) NOT NULL, smspnsavgval numeric(10, 3) NOT NULL);


-- eai.tseaisy01 definition

-- Drop table

-- DROP TABLE tseaisy01;

CREATE TABLE tseaisy01 ( sysdomnname varchar(12) NOT NULL, sysdomndesc varchar(400) NULL, CONSTRAINT tseaisy01_pkey PRIMARY KEY (sysdomnname));


-- eai.tseaisy02 definition

-- Drop table

-- DROP TABLE tseaisy02;

CREATE TABLE tseaisy02 ( eaisevrinstncname varchar(300) NOT NULL, eaisevrip varchar(50) NULL, sevrlsnportname varchar(5) NULL, flovrsevrname varchar(20) NULL, hostname varchar(300) NULL, cloudrouterurl varchar(500) NULL, CONSTRAINT tseaisy02_pk PRIMARY KEY (eaisevrinstncname));


-- eai.tseaiti01 definition

-- Drop table

-- DROP TABLE tseaiti01;

CREATE TABLE tseaiti01 ( eaictrlname varchar(30) NOT NULL, eaictrlnamedstcd bpchar(1) NULL, eaictrldsticctnt varchar(100) NULL, ctrlprcssyms bpchar(17) NULL, tranctrlprcssname varchar(8) NULL, CONSTRAINT tseaiti01_pkey PRIMARY KEY (eaictrlname));


-- eai.tseaitl01 definition

-- Drop table

-- DROP TABLE tseaitl01;

CREATE TABLE tseaitl01 ( eaictrlname varchar(30) NOT NULL, ctrlprcssyms bpchar(17) NOT NULL, ctrlrevocyms bpchar(17) NULL, eaictrlnamedstcd bpchar(1) NULL, eaictrldsticctnt varchar(100) NULL, ctrlprcssname varchar(8) NULL, revocprcssname varchar(8) NULL, CONSTRAINT tseaitl01_pkey PRIMARY KEY (eaictrlname, ctrlprcssyms));


-- eai.tseaitl02 definition

-- Drop table

-- DROP TABLE tseaitl02;

CREATE TABLE tseaitl02 ( eaibzwkdstcd varchar(4) NOT NULL, msgdpstyms bpchar(17) NOT NULL, eaisvcserno bpchar(41) NOT NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, eaiosidinsticd bpchar(12) NULL, eaictrlnamedstcd bpchar(1) NULL, CONSTRAINT tseaitl02_pkey PRIMARY KEY (eaibzwkdstcd, msgdpstyms, eaisvcserno));


-- eai.tseaitr01 definition

-- Drop table

-- DROP TABLE tseaitr01;

CREATE TABLE tseaitr01 ( cnvsnname varchar(50) NOT NULL, cnvsndesc varchar(4000) NULL, lastamndhms bpchar(16) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, useyn bpchar(1) DEFAULT '1' NULL, verinfo varchar(5) DEFAULT '0' NULL, author varchar(20) NULL, CONSTRAINT tseaitr01_pkey PRIMARY KEY (cnvsnname));


-- eai.tseaitr02 definition

-- Drop table

-- DROP TABLE tseaitr02;

CREATE TABLE tseaitr02 ( cnvsnname varchar(50) NOT NULL, loutname varchar(50) NOT NULL, sourcrsultdstcd bpchar(10) NOT NULL, CONSTRAINT tseaitr02_pk PRIMARY KEY (cnvsnname, loutname));


-- eai.tseaitr03 definition

-- Drop table

-- DROP TABLE tseaitr03;

CREATE TABLE tseaitr03 ( cnvsnname varchar(50) NOT NULL, cnvsnrsultitempathname varchar(1950) NOT NULL, cnvsncmdname varchar(2000) NULL, cnvsnitembascval varchar(200) NULL, cnvsnitemserno int4 DEFAULT 0 NULL, cnvsnsrcitems varchar(4000) NULL, CONSTRAINT tseaitr03_pk PRIMARY KEY (cnvsnname, cnvsnrsultitempathname));


-- eai.tseaitr04 definition

-- Drop table

-- DROP TABLE tseaitr04;

CREATE TABLE tseaitr04 ( cnvsnfuntnname varchar(50) NOT NULL, cnvsnfuntndesc varchar(4000) NULL, cnvsnfuntnretunptrnidname int4 DEFAULT 0 NULL, cnvsnfuntnclsname varchar(200) NULL, cnvsnfuntnptrnidname int4 DEFAULT 0 NULL, CONSTRAINT tseaitr04_pkey PRIMARY KEY (cnvsnfuntnname));


-- eai.tseaitr05 definition

-- Drop table

-- DROP TABLE tseaitr05;

CREATE TABLE tseaitr05 ( cnvsnfuntnname varchar(50) NOT NULL, cnvsnfuntnparmname varchar(50) NOT NULL, cnvsnfuntnparmdesc varchar(4000) NULL, cnvsnfuntnparmptrnidname int4 DEFAULT 0 NULL, cnvsnfuntnparmserno int4 DEFAULT 0 NULL, CONSTRAINT tseaitr05_pkey PRIMARY KEY (cnvsnfuntnname, cnvsnfuntnparmname));


-- eai.tseaitr06 definition

-- Drop table

-- DROP TABLE tseaitr06;

CREATE TABLE tseaitr06 ( loutptrnname varchar(20) NOT NULL, loutptrndesc varchar(4000) NULL, msgloutcretnclsname varchar(200) NULL, CONSTRAINT tseaitr06_pkey PRIMARY KEY (loutptrnname));


-- eai.tseaitr07 definition

-- Drop table

-- DROP TABLE tseaitr07;

CREATE TABLE tseaitr07 ( loutname varchar(50) NOT NULL, loutptrnname varchar(20) NULL, loutdesc varchar(4000) NULL, lastamndhms bpchar(16) NULL, eaibzwkdstcd varchar(4) NULL, uapplname varchar(50) NULL, sysintfacname varchar(50) NULL, eaisevrdstcd bpchar(1) NULL, modfimgtstusdstcd bpchar(1) NULL, useyn bpchar(1) DEFAULT '1' NULL, verinfo varchar(5) DEFAULT '0' NULL, author varchar(20) NULL, CONSTRAINT tseaitr07_pkey PRIMARY KEY (loutname));


-- eai.tseaitr08 definition

-- Drop table

-- DROP TABLE tseaitr08;

CREATE TABLE tseaitr08 ( loutname varchar(50) NOT NULL, loutitemname varchar(100) NOT NULL, loutitemserno int4 NOT NULL, loutitemidname int4 DEFAULT 0 NULL, parntloutitemidname int4 DEFAULT 0 NULL, loutitemdesc varchar(400) NULL, loutitemnodeptrnidname int4 DEFAULT 0 NULL, loutitemptrnidname int4 DEFAULT 0 NULL, loutitempathname varchar(200) NULL, loutitemlencnt int4 DEFAULT 0 NULL, loutitemrefinfo varchar(200) NULL, loutitemrefinfo2 varchar(200) NULL, loutitemoccurptrndstcd varchar(5) NULL, loutitemmaxoccurnoitm int4 DEFAULT 0 NULL, loutitemminoccurnoitm int4 DEFAULT 0 NULL, loutitembascval varchar(200) NULL, loutitemmskyn bpchar(1) NULL, loutdptcnt int4 DEFAULT 0 NULL, decptlencnt int4 DEFAULT 0 NULL, loutitemrefptrnidname varchar(20) NULL, loutitemmasklength numeric(10) DEFAULT 0 NULL, multilang varchar(20) NULL, loutitemmaskoffset numeric(10) NULL, CONSTRAINT tseaitr08_pkey PRIMARY KEY (loutname, loutitemname, loutitemserno));


-- eai.qrtz_triggers definition

-- Drop table

-- DROP TABLE qrtz_triggers;

CREATE TABLE qrtz_triggers ( sched_name varchar(120) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, job_name varchar(200) NOT NULL, job_group varchar(200) NOT NULL, description varchar(250) NULL, next_fire_time int8 NULL, prev_fire_time int8 NULL, priority int4 NULL, trigger_state varchar(16) NOT NULL, trigger_type varchar(8) NOT NULL, start_time int8 NOT NULL, end_time int8 NULL, calendar_name varchar(200) NULL, misfire_instr int2 NULL, job_data bytea NULL, CONSTRAINT qrtz_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group), CONSTRAINT qrtz_triggers_sched_name_fkey FOREIGN KEY (sched_name,job_name,job_group) REFERENCES qrtz_job_details(sched_name,job_name,job_group));
CREATE INDEX idx_qrtz_t_c ON eai.qrtz_triggers USING btree (sched_name, calendar_name);
CREATE INDEX idx_qrtz_t_g ON eai.qrtz_triggers USING btree (sched_name, trigger_group);
CREATE INDEX idx_qrtz_t_j ON eai.qrtz_triggers USING btree (sched_name, job_name, job_group);
CREATE INDEX idx_qrtz_t_jg ON eai.qrtz_triggers USING btree (sched_name, job_group);
CREATE INDEX idx_qrtz_t_n_g_state ON eai.qrtz_triggers USING btree (sched_name, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_n_state ON eai.qrtz_triggers USING btree (sched_name, trigger_name, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_next_fire_time ON eai.qrtz_triggers USING btree (sched_name, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_misfire ON eai.qrtz_triggers USING btree (sched_name, misfire_instr, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_st ON eai.qrtz_triggers USING btree (sched_name, trigger_state, next_fire_time);
CREATE INDEX idx_qrtz_t_nft_st_misfire ON eai.qrtz_triggers USING btree (sched_name, misfire_instr, next_fire_time, trigger_state);
CREATE INDEX idx_qrtz_t_nft_st_misfire_grp ON eai.qrtz_triggers USING btree (sched_name, misfire_instr, next_fire_time, trigger_group, trigger_state);
CREATE INDEX idx_qrtz_t_state ON eai.qrtz_triggers USING btree (sched_name, trigger_state);


-- eai.qrtz_blob_triggers definition

-- Drop table

-- DROP TABLE qrtz_blob_triggers;

CREATE TABLE qrtz_blob_triggers ( sched_name varchar(120) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, blob_data bytea NULL, CONSTRAINT qrtz_blob_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group), CONSTRAINT qrtz_blob_triggers_sched_name_fkey FOREIGN KEY (sched_name,trigger_name,trigger_group) REFERENCES qrtz_triggers(sched_name,trigger_name,trigger_group));


-- eai.qrtz_cron_triggers definition

-- Drop table

-- DROP TABLE qrtz_cron_triggers;

CREATE TABLE qrtz_cron_triggers ( sched_name varchar(120) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, cron_expression varchar(120) NOT NULL, time_zone_id varchar(80) NULL, CONSTRAINT qrtz_cron_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group), CONSTRAINT qrtz_cron_triggers_sched_name_fkey FOREIGN KEY (sched_name,trigger_name,trigger_group) REFERENCES qrtz_triggers(sched_name,trigger_name,trigger_group));


-- eai.qrtz_simple_triggers definition

-- Drop table

-- DROP TABLE qrtz_simple_triggers;

CREATE TABLE qrtz_simple_triggers ( sched_name varchar(120) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, repeat_count int8 NOT NULL, repeat_interval int8 NOT NULL, times_triggered int8 NOT NULL, CONSTRAINT qrtz_simple_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group), CONSTRAINT qrtz_simple_triggers_sched_name_fkey FOREIGN KEY (sched_name,trigger_name,trigger_group) REFERENCES qrtz_triggers(sched_name,trigger_name,trigger_group));


-- eai.qrtz_simprop_triggers definition

-- Drop table

-- DROP TABLE qrtz_simprop_triggers;

CREATE TABLE qrtz_simprop_triggers ( sched_name varchar(120) NOT NULL, trigger_name varchar(200) NOT NULL, trigger_group varchar(200) NOT NULL, str_prop_1 varchar(512) NULL, str_prop_2 varchar(512) NULL, str_prop_3 varchar(512) NULL, int_prop_1 int4 NULL, int_prop_2 int4 NULL, long_prop_1 int8 NULL, long_prop_2 int8 NULL, dec_prop_1 numeric(13, 4) NULL, dec_prop_2 numeric(13, 4) NULL, bool_prop_1 bool NULL, bool_prop_2 bool NULL, CONSTRAINT qrtz_simprop_triggers_pkey PRIMARY KEY (sched_name, trigger_name, trigger_group), CONSTRAINT qrtz_simprop_triggers_sched_name_fkey FOREIGN KEY (sched_name,trigger_name,trigger_group) REFERENCES qrtz_triggers(sched_name,trigger_name,trigger_group));