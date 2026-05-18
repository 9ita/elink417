-- ems.audit_log definition

-- Drop table

-- DROP TABLE audit_log;

CREATE TABLE audit_log ( id int8 NOT NULL, command varchar(255) NULL, last_modified_date timestamp NULL, log_type varchar(255) NULL, log_type_text varchar(255) NULL, message varchar(255) NULL, parameters varchar(4000) NULL, remote_address varchar(255) NULL, system_code varchar(255) NULL, user_id varchar(255) NULL);


-- ems.flyway_schema_history definition

-- Drop table

-- DROP TABLE flyway_schema_history;

CREATE TABLE flyway_schema_history ( installed_rank int4 NOT NULL, "version" varchar(50) NULL, description varchar(200) NULL, "type" varchar(20) NULL, script varchar(1000) NULL, checksum int4 NULL, installed_by varchar(100) NULL, installed_on timestamp NOT NULL, execution_time int4 NOT NULL, success bool NOT NULL);


-- ems.hibernate_sequences definition

-- Drop table

-- DROP TABLE hibernate_sequences;

CREATE TABLE hibernate_sequences ( sequence_name varchar(255) NULL, next_val int8 NULL);


-- ems.qrtz_blob_triggers definition

-- Drop table

-- DROP TABLE qrtz_blob_triggers;

CREATE TABLE qrtz_blob_triggers ( sched_name varchar(120) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, blob_data bytea NULL);


-- ems.qrtz_calendars definition

-- Drop table

-- DROP TABLE qrtz_calendars;

CREATE TABLE qrtz_calendars ( sched_name varchar(120) NULL, calendar_name varchar(200) NULL, calendar bytea NOT NULL);


-- ems.qrtz_cron_triggers definition

-- Drop table

-- DROP TABLE qrtz_cron_triggers;

CREATE TABLE qrtz_cron_triggers ( sched_name varchar(120) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, cron_expression varchar(120) NULL, time_zone_id varchar(80) NULL);


-- ems.qrtz_fired_triggers definition

-- Drop table

-- DROP TABLE qrtz_fired_triggers;

CREATE TABLE qrtz_fired_triggers ( sched_name varchar(120) NULL, entry_id varchar(95) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, instance_name varchar(200) NULL, fired_time int8 NOT NULL, sched_time int8 NOT NULL, priority int4 NOT NULL, state varchar(16) NULL, job_name varchar(200) NULL, job_group varchar(200) NULL, is_nonconcurrent bool NULL, requests_recovery bool NULL);


-- ems.qrtz_job_details definition

-- Drop table

-- DROP TABLE qrtz_job_details;

CREATE TABLE qrtz_job_details ( sched_name varchar(120) NULL, job_name varchar(200) NULL, job_group varchar(200) NULL, description varchar(250) NULL, job_class_name varchar(250) NULL, is_durable bool NOT NULL, is_nonconcurrent bool NOT NULL, is_update_data bool NOT NULL, requests_recovery bool NOT NULL, job_data bytea NULL);


-- ems.qrtz_locks definition

-- Drop table

-- DROP TABLE qrtz_locks;

CREATE TABLE qrtz_locks ( sched_name varchar(120) NULL, lock_name varchar(40) NULL);


-- ems.qrtz_paused_trigger_grps definition

-- Drop table

-- DROP TABLE qrtz_paused_trigger_grps;

CREATE TABLE qrtz_paused_trigger_grps ( sched_name varchar(120) NULL, trigger_group varchar(200) NULL);


-- ems.qrtz_scheduler_state definition

-- Drop table

-- DROP TABLE qrtz_scheduler_state;

CREATE TABLE qrtz_scheduler_state ( sched_name varchar(120) NULL, instance_name varchar(200) NULL, last_checkin_time int8 NOT NULL, checkin_interval int8 NOT NULL);


-- ems.qrtz_simple_triggers definition

-- Drop table

-- DROP TABLE qrtz_simple_triggers;

CREATE TABLE qrtz_simple_triggers ( sched_name varchar(120) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, repeat_count int8 NOT NULL, repeat_interval int8 NOT NULL, times_triggered int8 NOT NULL);


-- ems.qrtz_simprop_triggers definition

-- Drop table

-- DROP TABLE qrtz_simprop_triggers;

CREATE TABLE qrtz_simprop_triggers ( sched_name varchar(120) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, str_prop_1 varchar(512) NULL, str_prop_2 varchar(512) NULL, str_prop_3 varchar(512) NULL, int_prop_1 int4 NULL, int_prop_2 int4 NULL, long_prop_1 int8 NULL, long_prop_2 int8 NULL, dec_prop_1 numeric(13, 4) NULL, dec_prop_2 numeric(13, 4) NULL, bool_prop_1 bool NULL, bool_prop_2 bool NULL);


-- ems.qrtz_triggers definition

-- Drop table

-- DROP TABLE qrtz_triggers;

CREATE TABLE qrtz_triggers ( sched_name varchar(120) NULL, trigger_name varchar(200) NULL, trigger_group varchar(200) NULL, job_name varchar(200) NULL, job_group varchar(200) NULL, description varchar(250) NULL, next_fire_time int8 NULL, prev_fire_time int8 NULL, priority int4 NULL, trigger_state varchar(16) NULL, trigger_type varchar(8) NULL, start_time int8 NOT NULL, end_time int8 NULL, calendar_name varchar(200) NULL, misfire_instr int2 NULL, job_data bytea NULL);


-- ems.std_msg_lout definition

-- Drop table

-- DROP TABLE std_msg_lout;

CREATE TABLE std_msg_lout ( layout_name varchar(500) NULL, create_datetime timestamp NOT NULL, layout_desc varchar(1000) NULL, update_datetime timestamp NOT NULL, writer_name varchar(1000) NULL);


-- ems.std_msg_lout_deploy definition

-- Drop table

-- DROP TABLE std_msg_lout_deploy;

CREATE TABLE std_msg_lout_deploy ( layout_name varchar(500) NULL);


-- ems.std_msg_lout_hist definition

-- Drop table

-- DROP TABLE std_msg_lout_hist;

CREATE TABLE std_msg_lout_hist ( operation_seq int4 NOT NULL, item_list_data text NULL, layout_desc varchar(255) NULL, layout_name varchar(255) NULL, operation_datetime timestamp NULL, operation_type varchar(255) NULL, operator_name varchar(255) NULL);


-- ems.std_msg_lout_item definition

-- Drop table

-- DROP TABLE std_msg_lout_item;

CREATE TABLE std_msg_lout_item ( item_no int4 NOT NULL, layout_name varchar(500) NULL, array_size int4 NOT NULL, data_length int4 NULL, data_type int4 NOT NULL, default_value varchar(1000) NULL, field_type int4 NOT NULL, item_desc varchar(1000) NULL, item_level int4 NOT NULL, item_name varchar(500) NULL, item_type int4 NOT NULL, ref_field_path varchar(1000) NULL, ref_value varchar(1000) NULL);


-- ems.tseaiad01 definition

-- Drop table

-- DROP TABLE tseaiad01;

CREATE TABLE tseaiad01 ( adptrbzwkgroupname varchar(50) NULL, adptrbzwkgroupdesc varchar(200) NULL, adptrcd varchar(3) NULL, adptrinsticode varchar(20) NULL, adptriodstcd varchar(1) NULL, adptrmsgdstcd varchar(3) NULL, adptrmsgptrncd varchar(1) NULL, adptrnickname varchar(50) NULL, adptruseyn varchar(1) NULL, bidinterface varchar(30) NULL, cirnumber varchar(100) NULL, companycodedata varchar(20) NULL, dradptryn varchar(1) NULL, eaibzwkdstcd varchar(4) NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, kesauseyn varchar(1) NULL, monicndnctnt varchar(30) NULL, moniuseyn varchar(1) NULL, msgencode varchar(20) NULL, osidinstibzwkrsempname varchar(60) NULL, osidinstino varchar(12) NULL, osidinstitelno varchar(50) NULL, osidinstiyn varchar(1) NULL, refclsname varchar(100) NULL, sndrcvhmslogyn varchar(1) NULL, spcfcluuseyn varchar(1) NULL, testmasteryn varchar(1) NULL);


-- ems.tseaiad02 definition

-- Drop table

-- DROP TABLE tseaiad02;

CREATE TABLE tseaiad02 ( adptrbzwkgroupname varchar(50) NULL, adptrbzwkname varchar(50) NULL, adptrdesc varchar(200) NULL, eaisevrinstncname varchar(300) NULL, lstnerclsname varchar(100) NULL, prptygroupname varchar(50) NULL, testclsname varchar(100) NULL);


-- ems.tseaiad14 definition

-- Drop table

-- DROP TABLE tseaiad14;

CREATE TABLE tseaiad14 ( prptygroupname varchar(50) NULL, prptygroupdesc varchar(200) NULL);


-- ems.tseaiad15 definition

-- Drop table

-- DROP TABLE tseaiad15;

CREATE TABLE tseaiad15 ( prptygroupname varchar(50) NULL, prptyname varchar(100) NULL, prpty2val varchar(2000) NULL);


-- ems.tseaiau01 definition

-- Drop table

-- DROP TABLE tseaiau01;

CREATE TABLE tseaiau01 ( clientid varchar(256) NULL, accesstokenvalidityseconds varchar(11) NULL, allowedips varchar(256) NULL, authorities varchar(256) NULL, autoapprove varchar(256) NULL, clientname varchar(40) NULL, clientsecret varchar(512) NULL, granttypes varchar(256) NULL, modifiedby varchar(8) NULL, modifiedon varchar(14) NULL, redirecturi varchar(256) NULL, refreshtokenvalidityseconds varchar(11) NULL, resourceids varchar(4000) NULL, "scope" varchar(1024) NULL, securitykey varchar(4000) NULL);


-- ems.tseaiau02 definition

-- Drop table

-- DROP TABLE tseaiau02;

CREATE TABLE tseaiau02 ( userid varchar(100) NULL, authorities varchar(256) NULL, email varchar(100) NULL, mobile varchar(50) NULL, modifiedby varchar(8) NULL, modifiedon varchar(14) NULL, "name" varchar(50) NULL, organizationid varchar(256) NULL, "password" varchar(256) NULL, status varchar(20) NULL, usertype varchar(2) NULL);


-- ems.tseaiau04 definition

-- Drop table

-- DROP TABLE tseaiau04;

CREATE TABLE tseaiau04 ( bzwksvckeyname varchar(200) NULL, scopeid varchar(128) NULL);


-- ems.tseaicm01 definition

-- Drop table

-- DROP TABLE tseaicm01;

CREATE TABLE tseaicm01 ( eaibzwkdstcd varchar(4) NULL, applcd varchar(4) NULL, bzwkdsticdesc varchar(300) NULL, bzwkdsticname varchar(100) NULL, discarddate varchar(8) NULL, groupcocd varchar(3) NULL, inputdstcd varchar(5) NULL, last_mod_dtm timestamp NULL, rsempname varchar(80) NULL, rspblpsncntpctnt varchar(50) NULL, trackasiskey1name varchar(100) NULL, trackasiskey2name varchar(100) NULL);


-- ems.tseaicm02 definition

-- Drop table

-- DROP TABLE tseaicm02;

CREATE TABLE tseaicm02 ( prptygroupname varchar(50) NULL, prptygroupdesc varchar(200) NULL);


-- ems.tseaicm03 definition

-- Drop table

-- DROP TABLE tseaicm03;

CREATE TABLE tseaicm03 ( prptygroupname varchar(50) NULL, prptyname varchar(100) NULL, prpty2val varchar(1000) NULL);


-- ems.tseaicm04 definition

-- Drop table

-- DROP TABLE tseaicm04;

CREATE TABLE tseaicm04 ( eaisvcserno varchar(300) NULL, adptrbzwkgroupname varchar(50) NULL, bzwkdatactnt varchar(255) NULL, bzwksvckeyname varchar(200) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaierrdstcd varchar(2) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erroccurhms varchar(16) NULL);


-- ems.tseaidc01 definition

-- Drop table

-- DROP TABLE tseaidc01;

CREATE TABLE tseaidc01 ( eaisvcname varchar(30) NULL, splizvaldymd varchar(8) NULL);


-- ems.tseaidc02 definition

-- Drop table

-- DROP TABLE tseaidc02;

CREATE TABLE tseaidc02 ( evntrecvsysname varchar(40) NULL, adptrbzwkgroupname varchar(50) NULL, eaievntprcssdstcd varchar(1) NULL, evntrecvsysctnt varchar(200) NULL);


-- ems.tseaidc03 definition

-- Drop table

-- DROP TABLE tseaidc03;

CREATE TABLE tseaidc03 ( eaievntdstcd varchar(1) NULL, evntrecvsysname varchar(40) NULL, evntsendyms varchar(14) NULL, evntprcssrsultdpstyms varchar(14) NULL, prcssrsultyn varchar(1) NULL);


-- ems.tseaifr01 definition

-- Drop table

-- DROP TABLE tseaifr01;

CREATE TABLE tseaifr01 ( eaisvcname varchar(30) NULL, ruleserno int4 NOT NULL, svcprcssno int4 NOT NULL, cmprctnt varchar(20) NULL, rsultprcssno int4 NULL, rulefldgroupname varchar(50) NULL, rulefldname varchar(50) NULL);


-- ems.tseaifr02 definition

-- Drop table

-- DROP TABLE tseaifr02;

CREATE TABLE tseaifr02 ( routname varchar(50) NULL, adptrcd varchar(3) NULL, layerdstcd varchar(1) NULL, motivrouturiname varchar(200) NULL, nonmotivrouturiname varchar(200) NULL);


-- ems.tseaifr03 definition

-- Drop table

-- DROP TABLE tseaifr03;

CREATE TABLE tseaifr03 ( eaisvcname varchar(30) NULL, etractdstcd varchar(2) NULL, fldprcssno int4 NOT NULL, bzwkfldname varchar(200) NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, modfimgtstusdstcd varchar(1) NULL, msgdstcd varchar(3) NULL);


-- ems.tseaifr04 definition

-- Drop table

-- DROP TABLE tseaifr04;

CREATE TABLE tseaifr04 ( adptrbzwkgroupname varchar(50) NULL, fldprcssno int4 NOT NULL, groupinorno int4 NOT NULL, iodstcd varchar(1) NULL, msgdstcd varchar(3) NULL, bzwkfldname varchar(400) NULL, clsname varchar(100) NULL, msgfldlen int4 NULL, msgfldstartsituval numeric(10) NULL, nomalprcssctnt varchar(50) NULL);


-- ems.tseaifr05 definition

-- Drop table

-- DROP TABLE tseaifr05;

CREATE TABLE tseaifr05 ( lifecyclclsname varchar(200) NULL, lifecyclusedstcd varchar(1) NULL, lodinseq int4 NULL);


-- ems.tseaifr06 definition

-- Drop table

-- DROP TABLE tseaifr06;

CREATE TABLE tseaifr06 ( eaisvcname varchar(30) NULL, svcprcssno int4 NOT NULL, adptrroutclsname varchar(100) NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, modfimgtstusdstcd varchar(1) NULL, svcroutclsname varchar(100) NULL);


-- ems.tseaifr07 definition

-- Drop table

-- DROP TABLE tseaifr07;

CREATE TABLE tseaifr07 ( dmnddtalsbzwkdsticname varchar(30) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, extnlinstiidnfiname varchar(8) NULL, adptrbzwkname varchar(50) NULL, psvsysadptrbzwkgroupname varchar(50) NULL);


-- ems.tseaifr09 definition

-- Drop table

-- DROP TABLE tseaifr09;

CREATE TABLE tseaifr09 ( "name" varchar(100) NULL, "type" varchar(20) NULL, threshold int4 NULL, thresholdpersecond int4 NULL, thresholdtimeunit varchar(12) NULL, useyn varchar(1) NULL);


-- ems.tseaifr10 definition

-- Drop table

-- DROP TABLE tseaifr10;

CREATE TABLE tseaifr10 ( "name" varchar(100) NULL, "type" varchar(20) NULL, enddate varchar(8) NULL, startdate varchar(8) NULL, useyn varchar(1) NULL);


-- ems.tseaifr11 definition

-- Drop table

-- DROP TABLE tseaifr11;

CREATE TABLE tseaifr11 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, msgdpstyms varchar(17) NULL, adptrbzwkgroupname varchar(50) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, threshold int4 NULL, thresholdpersecond int4 NULL, thresholdtimeunit varchar(12) NULL);


-- ems.tseaihe01 definition

-- Drop table

-- DROP TABLE tseaihe01;

CREATE TABLE tseaihe01 ( eaisvcname varchar(30) NULL, author varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaibzwkdstcd varchar(4) NULL, eaigroupcocd varchar NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, eaisvcdesc varchar(400) NULL, erreaisvcname varchar(30) NULL, extbizcd varchar(5) NULL, flowctrlroutname varchar(50) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, internalexternaldvcd varchar(1) NULL, intgradsticname varchar(6) NULL, modfimgtstusdstcd varchar(1) NULL, refkey varchar(200) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrloglvelno int4 NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno int4 NULL, svcmotivusedstcd varchar(4) NULL, svcprcesdsticname varchar(10) NULL, trantype varchar(1) NULL, txid varchar(20) NULL, useyn varchar(1) NULL, verinfo varchar(5) NULL);


-- ems.tseaihe02 definition

-- Drop table

-- DROP TABLE tseaihe02;

CREATE TABLE tseaihe02 ( eaisvcname varchar(255) NULL, svcprcssno int4 NOT NULL, bascrspnschngeonot varchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, chngeonot varchar(1) NULL, chngmsgidname varchar(50) NULL, cmpensvcprcssdsticname varchar(20) NULL, errrspnschngeonot varchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, flovryn varchar(1) NULL, hdrctrldstcd varchar(2) NULL, hdrrefclsname varchar(100) NULL, nextsvcprcssno int4 NULL, outbndroutname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, restoption varchar(1000) NULL, suppldelyn varchar(1) NULL, timeoutcode varchar(2) NULL, toutval numeric(10) NULL);


-- ems.tseaihe03 definition

-- Drop table

-- DROP TABLE tseaihe03;

CREATE TABLE tseaihe03 ( extnlinstiidnfiname varchar(8) NULL, svcprcssno int4 NOT NULL, adptrbzwkgroupdesc varchar(200) NULL, bascrspnschngeonot varchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, chngeonot varchar(1) NULL, chngmsgidname varchar(50) NULL, cmpensvcprcssdsticname varchar(20) NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, errrspnschngeonot varchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, flovryn varchar(1) NULL, hdrctrldstcd varchar(2) NULL, hdrrefclsname varchar(100) NULL, modfimgtstusdstcd varchar(1) NULL, nextsvcprcssno int4 NULL, outbndroutname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, suppldelyn varchar(1) NULL, toutval int4 NULL, useyn varchar(1) NULL);


-- ems.tseaihe04 definition

-- Drop table

-- DROP TABLE tseaihe04;

CREATE TABLE tseaihe04 ( extnlinstiidnfiname varchar(8) NULL, svcprcssno int4 NOT NULL, adptrbzwkgroupdesc varchar(200) NULL, bascrspnschngeonot varchar(1) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, chngeonot varchar(1) NULL, chngmsgidname varchar(50) NULL, cmpensvcprcssdsticname varchar(20) NULL, eailastamndyms varchar(17) NULL, eaisevrdstcd varchar(1) NULL, errrspnschngeonot varchar(1) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnsmsgcmprctnt varchar(20) NULL, flovryn varchar(1) NULL, hdrctrldstcd varchar(2) NULL, hdrrefclsname varchar(100) NULL, modfimgtstusdstcd varchar(1) NULL, nextsvcprcssno int4 NULL, outbndroutname varchar(50) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysbzwkdstcd varchar(4) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, suppldelyn varchar(1) NULL, toutval int4 NULL, useyn varchar(1) NULL);


-- ems.tseaihs02 definition

-- Drop table

-- DROP TABLE tseaihs02;

CREATE TABLE tseaihs02 ( keymgtmsgctnt varchar(50) NULL, nwuapplcd varchar(3) NULL, eaimsgstorgymd varchar(8) NULL, msghdrctnt varchar(4000) NULL);


-- ems.tseaihs04 definition

-- Drop table

-- DROP TABLE tseaihs04;

CREATE TABLE tseaihs04 ( bzwksvckeyname varchar(200) NULL, eaidirection varchar(1) NULL, eailastamndyms varchar(17) NULL, eaisendrecv varchar(1) NULL, eaisevrdstcd varchar(1) NULL, eaisvcname varchar(40) NULL, eaitranname varchar(24) NULL, modfimgtstusdstcd varchar(1) NULL);


-- ems.tseaihs05 definition

-- Drop table

-- DROP TABLE tseaihs05;

CREATE TABLE tseaihs05 ( bzwksvckeyname varchar(200) NULL, columnname varchar(50) NULL, columnvalue varchar(200) NULL);


-- ems.tseailg11 definition

-- Drop table

-- DROP TABLE tseailg11;

CREATE TABLE tseailg11 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg12 definition

-- Drop table

-- DROP TABLE tseailg12;

CREATE TABLE tseailg12 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg13 definition

-- Drop table

-- DROP TABLE tseailg13;

CREATE TABLE tseailg13 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg14 definition

-- Drop table

-- DROP TABLE tseailg14;

CREATE TABLE tseailg14 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg15 definition

-- Drop table

-- DROP TABLE tseailg15;

CREATE TABLE tseailg15 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg16 definition

-- Drop table

-- DROP TABLE tseailg16;

CREATE TABLE tseailg16 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg17 definition

-- Drop table

-- DROP TABLE tseailg17;

CREATE TABLE tseailg17 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, adptrinsticode varchar(20) NULL, bascrspnschngmsgidname varchar(50) NULL, bascrspnschngyn varchar(1) NULL, bascrspnsmsgcmprctnt varchar(20) NULL, bzwkdatactnt varchar(255) NULL, chngmsgidname varchar(50) NULL, chngyn varchar(1) NULL, clientid varchar(128) NULL, cmpensvcprcssname varchar(20) NULL, companycode varchar(20) NULL, dmnderrchngidname varchar(50) NULL, dmnderrfldname varchar(50) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(1000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(300) NULL, eaisvcname varchar(30) NULL, erreaisvcname varchar(30) NULL, errrspnschngmsgidname varchar(50) NULL, errrspnschngyn varchar(1) NULL, errrspnsmsgcmprctnt varchar(20) NULL, extbizcd varchar(5) NULL, flovryn varchar(1) NULL, flowctrlroutname varchar(50) NULL, gstatsvcdsticname varchar(15) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, inptmsgidname varchar(200) NULL, intgradsticname varchar(6) NULL, keymgtmsgctnt varchar(40) NULL, msgprcssyms varchar(17) NULL, nextsvcprcssno varchar(2) NULL, outbndroutname varchar(50) NULL, pguid varchar(40) NULL, prsntmsgidname varchar(60) NULL, psvbzwksysname varchar(5) NULL, psvintfacdsticname varchar(4) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, psvsysidname varchar(12) NULL, psvsyssvcdsticname varchar(20) NULL, refkey varchar(200) NULL, rspnschngmsgtype varchar(1) NULL, rspnserrcdname varchar(12) NULL, rspnserrchngidname varchar(50) NULL, rspnserrfldname varchar(50) NULL, sevrgroupname varchar(20) NULL, sevrloglvelno varchar(1) NULL, splizlength int4 NULL, stdlayoutname varchar(255) NULL, stndmsguseyn varchar(1) NULL, supplbzwkdatayn varchar(1) NULL, svcbfclmnlogyn varchar(1) NULL, svchmseonot varchar(1) NULL, svcloglvelno varchar(1) NULL, svcmotivusedstcd varchar(4) NULL, svcprcssdsticname varchar(10) NULL, svcprcssno varchar(2) NULL, toutval int4 NULL, trackasiskey1ctnt varchar(50) NULL, trackasiskey2ctnt varchar(50) NULL, trackasiskey3ctnt varchar(50) NULL, trackasiskey4ctnt varchar(50) NULL, trantype varchar(1) NULL, txid varchar(20) NULL);


-- ems.tseailg31 definition

-- Drop table

-- DROP TABLE tseailg31;

CREATE TABLE tseailg31 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg32 definition

-- Drop table

-- DROP TABLE tseailg32;

CREATE TABLE tseailg32 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg33 definition

-- Drop table

-- DROP TABLE tseailg33;

CREATE TABLE tseailg33 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg34 definition

-- Drop table

-- DROP TABLE tseailg34;

CREATE TABLE tseailg34 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg35 definition

-- Drop table

-- DROP TABLE tseailg35;

CREATE TABLE tseailg35 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg36 definition

-- Drop table

-- DROP TABLE tseailg36;

CREATE TABLE tseailg36 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseailg37 definition

-- Drop table

-- DROP TABLE tseailg37;

CREATE TABLE tseailg37 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, logprcssserno varchar(3) NULL, msgdpstyms varchar(17) NULL, eaierrcd varchar(12) NULL, eaierrctnt varchar(4000) NULL, eaigroupcodstcd varchar(3) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, gstatsysadptrbzwkgroupname varchar(50) NULL, lgingsysid varchar(12) NULL, msgprcssyms varchar(17) NULL, psvsysadptrbzwkgroupname varchar(50) NULL, rspnserrcdname varchar(12) NULL);


-- ems.tseaims01 definition

-- Drop table

-- DROP TABLE tseaims01;

CREATE TABLE tseaims01 ( msg varchar(12) NULL, msgctnt varchar(400) NULL, treatmatrctnt varchar(400) NULL);


-- ems.tseaims02 definition

-- Drop table

-- DROP TABLE tseaims02;

CREATE TABLE tseaims02 ( eaisvcname varchar(30) NULL, refmsgidno int4 NOT NULL, svcprcssno int4 NOT NULL, refmsgidname varchar(50) NULL);


-- ems.tseaiqm01 definition

-- Drop table

-- DROP TABLE tseaiqm01;

CREATE TABLE tseaiqm01 ( eaisevrinstncname varchar(20) NULL, nonsyncztranquename varchar(100) NULL, eaibzwkdstcd varchar(4) NULL, eaiquebzwkctnt varchar(200) NULL, eaiquebzwkdtalsctnt varchar(400) NULL, eaiquecrtcnmvlval numeric(10) NULL, queusagdstcd varchar(1) NULL, queuseyn varchar(1) NULL);


-- ems.tseaiqm02 definition

-- Drop table

-- DROP TABLE tseaiqm02;

CREATE TABLE tseaiqm02 ( quercvername varchar(100) NULL, bascquercveryn varchar(1) NULL, eaisevrinstncname varchar(20) NULL, nonsyncztranobstclquename varchar(100) NULL, nonsyncztranquename varchar(100) NULL, quemsgselctctnt varchar(1000) NULL, quercvercnt numeric(10) NULL, quercverdtalsctnt varchar(200) NULL, senddlayttmval numeric(10) NULL, sendretralnotms int4 NULL);


-- ems.tseairb01 definition

-- Drop table

-- DROP TABLE tseairb01;

CREATE TABLE tseairb01 ( seqno numeric(10) NULL, title varchar(1000) NULL, clss bpchar(2) NULL, author varchar(50) NULL, authorname varchar(50) NULL, regdate bpchar(8) NULL, readcnt numeric(10) NULL, ctnt text NOT NULL, lvlno varchar(500) NULL, lvl numeric(10) NULL, sortseq numeric(10) NULL, rdate bpchar(14) NULL, answer bpchar(1) NULL, delkey bpchar(1) NULL, "location" varchar(500) NULL, filename varchar(500) NULL);


-- ems.tseairb02 definition

-- Drop table

-- DROP TABLE tseairb02;

CREATE TABLE tseairb02 ( seqno numeric(10) NULL, title varchar(1000) NULL, clss bpchar(2) NULL, author varchar(50) NULL, authorname varchar(50) NULL, regdate bpchar(8) NULL, readcnt numeric(10) NULL, ctnt text NOT NULL, lvlno varchar(500) NULL, lvl numeric(10) NULL, sortseq numeric(10) NULL, rdate bpchar(14) NULL, answer bpchar(1) NULL, delkey bpchar(1) NULL, "location" varchar(500) NULL, filename varchar(500) NULL);


-- ems.tseairb03 definition

-- Drop table

-- DROP TABLE tseairb03;

CREATE TABLE tseairb03 ( seqno numeric(10) NULL, title varchar(1000) NULL, clss bpchar(2) NULL, author varchar(50) NULL, authorname varchar(50) NULL, regdate bpchar(8) NULL, readcnt numeric(10) NULL, ctnt text NOT NULL, lvlno varchar(500) NULL, lvl numeric(10) NULL, sortseq numeric(10) NULL, rdate bpchar(14) NULL, answer bpchar(1) NULL, delkey bpchar(1) NULL, "location" varchar(500) NULL, filename varchar(500) NULL);


-- ems.tseairm01 definition

-- Drop table

-- DROP TABLE tseairm01;

CREATE TABLE tseairm01 ( menuid varchar(40) NULL, parentmenuid varchar(40) NULL, sortorder numeric(10) NULL, menuname varchar(200) NULL, menuurl varchar(4000) NULL, menuimage varchar(50) NULL, displayyn bpchar(1) NULL, useyn varchar(1) NULL, apppath varchar(100) NULL, appcode varchar(3) NULL);


-- ems.tseairm02 definition

-- Drop table

-- DROP TABLE tseairm02;

CREATE TABLE tseairm02 ( userid varchar(20) NULL, username varchar(80) NULL, roleidnfiname varchar(40) NULL, pafiarinfobrncd varchar(6) NULL, cphnno varchar(40) NULL, ofctelno varchar(40) NULL, emad varchar(100) NULL, jobclcd varchar(3) NULL, jobtlname varchar(200) NULL, lastamndyms bpchar(14) NULL, dvsnname varchar(80) NULL, teamname varchar(200) NULL, intnloutsrcdsticname varchar(128) NULL, eaigroupcodstcd bpchar(3) NULL, spotprxyname varchar(80) NULL, spotprxyempid bpchar(7) NULL, lastloginyms bpchar(14) NULL, lastloginip varchar(50) NULL, secondmentbrncd varchar(6) NULL, secondmentstdt bpchar(8) NULL, secondmentendt bpchar(8) NULL, "password" varchar(40) NULL);


-- ems.tseairm03 definition

-- Drop table

-- DROP TABLE tseairm03;

CREATE TABLE tseairm03 ( roleid varchar(40) NULL, menuid varchar(40) NULL, auth bpchar(1) NULL, servicetype varchar(40) NULL);


-- ems.tseairm04 definition

-- Drop table

-- DROP TABLE tseairm04;

CREATE TABLE tseairm04 ( userid varchar(20) NULL, roleid varchar(40) NULL);


-- ems.tseairm05 definition

-- Drop table

-- DROP TABLE tseairm05;

CREATE TABLE tseairm05 ( roleid varchar(40) NULL, rolename varchar(100) NULL, useyn varchar(1) NULL, roledesc varchar(400) NULL, menuid varchar(40) NULL);


-- ems.tseairm07 definition

-- Drop table

-- DROP TABLE tseairm07;

CREATE TABLE tseairm07 ( userid varchar(20) NULL, useservicetype varchar(8) NULL);


-- ems.tseairm16 definition

-- Drop table

-- DROP TABLE tseairm16;

CREATE TABLE tseairm16 ( userempid varchar(20) NULL, username varchar(40) NULL, eaibzwkdstcd bpchar(4) NULL, prcssrsultdstcd bpchar(1) NULL, aplcnymd bpchar(17) NULL, pyaccyn bpchar(1) NULL, bzwkspvsrname varchar(40) NULL, bzwkspvsrempid bpchar(7) NULL, pyaccymd bpchar(8) NULL, spotprxyname varchar(40) NULL, spotprxyempid bpchar(7) NULL);


-- ems.tseairm20 definition

-- Drop table

-- DROP TABLE tseairm20;

CREATE TABLE tseairm20 ( "uuid" varchar(40) NULL, jobname varchar(40) NULL, startdate varchar(17) NULL, enddate varchar(17) NULL, status varchar(20) NULL, instancename varchar(20) NULL);


-- ems.tseairm21 definition

-- Drop table

-- DROP TABLE tseairm21;

CREATE TABLE tseairm21 ( jobname varchar(40) NULL, cronexp varchar(50) NULL, jobclassname varchar(200) NULL, useyn varchar(1) NULL, instancename varchar(20) NULL, jobdesc varchar(2000) NULL, chkstatus bpchar(1) NULL);


-- ems.tseairm22 definition

-- Drop table

-- DROP TABLE tseairm22;

CREATE TABLE tseairm22 ( jobname varchar(40) NULL, datakey varchar(100) NULL, datavalue varchar(100) NULL);


-- ems.tseairm23 definition

-- Drop table

-- DROP TABLE tseairm23;

CREATE TABLE tseairm23 ( prptygroupname varchar(50) NULL, prptygroupdesc varchar(200) NULL);


-- ems.tseairm24 definition

-- Drop table

-- DROP TABLE tseairm24;

CREATE TABLE tseairm24 ( prptygroupname varchar(50) NULL, prptyname varchar(100) NULL, prpty2val varchar(1000) NULL);


-- ems.tseairm25 definition

-- Drop table

-- DROP TABLE tseairm25;

CREATE TABLE tseairm25 ( logseqno numeric(10) NULL, userid varchar(20) NULL, remoteaddress varchar(15) NULL, logtypeclass varchar(500) NULL, logsubmsg varchar(500) NULL, logmsg varchar(500) NULL, parameters varchar(4000) NULL, logamndhms bpchar(16) NULL);


-- ems.tseairm26 definition

-- Drop table

-- DROP TABLE tseairm26;

CREATE TABLE tseairm26 ( msgdpsthms bpchar(16) NULL, eaisvcname varchar(30) NULL, eaisevrdstcd bpchar(1) NULL, cnvsnname varchar(1000) NULL, loutname varchar(1000) NULL, reqdstcd text NOT NULL, resdstcd text NOT NULL, interfaceid varchar(30) NULL, deployid varchar(10) NULL);


-- ems.tseairm27 definition

-- Drop table

-- DROP TABLE tseairm27;

CREATE TABLE tseairm27 ( codegroup varchar(50) NULL, description varchar(1000) NULL);


-- ems.tseairm28 definition

-- Drop table

-- DROP TABLE tseairm28;

CREATE TABLE tseairm28 ( codegroup varchar(50) NULL, code varchar(50) NULL, codename varchar(100) NULL, seq numeric(10) NULL, parentcodegroup varchar(50) NULL, parentcode varchar(50) NULL, ext1 varchar(50) NULL, ext2 varchar(50) NULL, ext3 varchar(50) NULL, ext4 varchar(50) NULL, ext5 varchar(50) NULL, useyn varchar(1) NULL, createby varchar(8) NULL, updateby varchar(8) NULL, createon varchar(14) NULL, updateon varchar(14) NULL);


-- ems.tseairm29 definition

-- Drop table

-- DROP TABLE tseairm29;

CREATE TABLE tseairm29 ( eaibzwkdstcd bpchar(4) NULL, modfimgtpckagno bpchar(20) NULL, hostname varchar(50) NULL, modfimgtmodfiyms bpchar(14) NULL, dtecnvsnyn bpchar(1) NULL, eaiaplyyn bpchar(1) NULL, chmnerrcd bpchar(3) NULL, chmnknddstcd bpchar(1) NULL);


-- ems.tseairm30 definition

-- Drop table

-- DROP TABLE tseairm30;

CREATE TABLE tseairm30 ( quename varchar(100) NULL, eaisevrinstncname varchar(20) NULL, queinforegdate bpchar(17) NULL, queloadcnt numeric(10) NULL, quemaxsavecnt numeric(10) NULL, sendallowed varchar(10) NULL, questate varchar(20) NULL);


-- ems.tseairm31 definition

-- Drop table

-- DROP TABLE tseairm31;

CREATE TABLE tseairm31 ( eaisevrdstcd bpchar(1) NULL, recvtestport varchar(5) NULL, recvrealport varchar(5) NULL, recvadptrbzwkname varchar(50) NULL, recvadptrdesc varchar(200) NULL, recvportlastymd bpchar(17) NULL, recvlastadmuserid varchar(20) NULL, sendtestport varchar(5) NULL, sendrealport varchar(5) NULL, sendadptrbzwkname varchar(50) NULL, sendadptrdesc varchar(200) NULL, sendportlastymd bpchar(17) NULL, sendlastadmuserid varchar(20) NULL);


-- ems.tseairm32 definition

-- Drop table

-- DROP TABLE tseairm32;

CREATE TABLE tseairm32 ( eaibzwkdstcd bpchar(4) NULL, apcode bpchar(4) NULL);


-- ems.tseairm33 definition

-- Drop table

-- DROP TABLE tseairm33;

CREATE TABLE tseairm33 ( sendmsgymd varchar(17) NULL, errorlogymd varchar(17) NULL, errorrecvtrancd varchar(30) NULL, errorcd varchar(20) NULL, bizcode bpchar(3) NULL, sendmsg varchar(500) NULL);


-- ems.tseairm34 definition

-- Drop table

-- DROP TABLE tseairm34;

CREATE TABLE tseairm34 ( sendmsgymd varchar(17) NULL, errorlogymd varchar(17) NULL, eaisevrdstcd bpchar(3) NULL, sendmsg varchar(500) NULL);


-- ems.tseairm35 definition

-- Drop table

-- DROP TABLE tseairm35;

CREATE TABLE tseairm35 ( datadstcd varchar(10) NULL, servicetype varchar(10) NULL, codename varchar(10) NULL, nodename varchar(40) NULL, queuename varchar(40) NULL);


-- ems.tseairm36 definition

-- Drop table

-- DROP TABLE tseairm36;

CREATE TABLE tseairm36 ( servicetype varchar(3) NULL, adptrbzwkgroupname varchar(50) NULL, pafiarinfoempid varchar(8) NULL, lastamndyms varchar(14) NULL, modfibfeaisevrname varchar(50) NULL, modfiafeaisevrname varchar(50) NULL);


-- ems.tseaism01 definition

-- Drop table

-- DROP TABLE tseaism01;

CREATE TABLE tseaism01 ( userid varchar(30) NULL, brn_cd varchar(10) NULL, brn_name varchar(200) NULL, create_time varchar(14) NULL, rofc_cd varchar(10) NULL, session_id varchar(150) NULL, session_status varchar(10) NULL, terminal_id varchar(30) NULL, user_name varchar(30) NULL, wsoc_instance varchar(30) NULL, wsoc_remote_addr varchar(40) NULL, wsoc_session_status varchar(10) NULL);


-- ems.tseaism02 definition

-- Drop table

-- DROP TABLE tseaism02;

CREATE TABLE tseaism02 ( guid varchar(150) NULL, push_datetime varchar(14) NULL, push_dvsn_cd varchar(1) NULL, push_target varchar(1000) NULL, push_target_count numeric(10) NULL);


-- ems.tseaism03 definition

-- Drop table

-- DROP TABLE tseaism03;

CREATE TABLE tseaism03 ( guid varchar(150) NULL, error_content varchar(4000) NULL, instance_id varchar(30) NULL, push_datetime varchar(14) NULL, push_result varchar(10) NULL, session_id varchar(150) NULL, userid varchar(30) NULL, wsoc_remote_addr varchar(40) NULL);


-- ems.tseaism04 definition

-- Drop table

-- DROP TABLE tseaism04;

CREATE TABLE tseaism04 ( terminal_no varchar(30) NULL, brn_cd varchar(10) NULL, brn_name varchar(200) NULL, create_time varchar(14) NULL, rofc_cd varchar(10) NULL, soc_instance varchar(30) NULL, soc_remote_addr varchar(40) NULL, soc_session_status varchar(10) NULL);


-- ems.tseaism05 definition

-- Drop table

-- DROP TABLE tseaism05;

CREATE TABLE tseaism05 ( historyid varchar(40) NULL, body varchar(1000) NULL, guid varchar(38) NULL, historydstcd varchar(10) NULL, rspnsrsltdvsn varchar(1) NULL, trantime varchar(20) NULL, userid varchar(20) NULL, "uuid" varchar(40) NULL);


-- ems.tseaisq01 definition

-- Drop table

-- DROP TABLE tseaisq01;

CREATE TABLE tseaisq01 ( sequence_name varchar(255) NULL, next_val int8 NULL);


-- ems.tseaisr01 definition

-- Drop table

-- DROP TABLE tseaisr01;

CREATE TABLE tseaisr01 ( basehh varchar(2) NULL, basehhmm varchar(4) NULL, baseymd varchar(8) NULL, eaibzwkdstcd varchar(4) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, eaiprcssttmval float8 NULL, eaipsvprcssttmval float8 NULL, eaitotalprcssttmval float8 NULL, errznoitm int8 NULL, nomalnoitm int8 NULL, toutnoitm int8 NULL, wholprcssnoitm int8 NULL);


-- ems.tseaisr02 definition

-- Drop table

-- DROP TABLE tseaisr02;

CREATE TABLE tseaisr02 ( basehh varchar(2) NULL, basehhmm varchar(4) NULL, baseymd varchar(8) NULL, eaibzwkdstcd varchar(4) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, intfacsendtrancd varchar(15) NULL, eaiprcssttmval numeric(10, 6) NULL, eaipsvprcssttmval numeric(10, 6) NULL, eaitotalprcssttmval numeric(10, 6) NULL, errznoitm numeric(10) NULL, nomalnoitm numeric(10) NULL, toutnoitm numeric(10) NULL, wholprcssnoitm numeric(10) NULL);


-- ems.tseaisr04 definition

-- Drop table

-- DROP TABLE tseaisr04;

CREATE TABLE tseaisr04 ( adptrbzwkgroupname varchar(50) NULL, basehh varchar(2) NULL, basehhmm varchar(4) NULL, baseymd varchar(8) NULL, eaibzwkdstcd varchar(4) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL, eaiprcssttmval numeric(10, 6) NULL, eaipsvprcssttmval numeric(10, 6) NULL, eaitotalprcssttmval numeric(10, 6) NULL, errznoitm numeric(10) NULL, nomalnoitm numeric(10) NULL, toutnoitm numeric(10) NULL, wholprcssnoitm numeric(10) NULL);


-- ems.tseaisy01 definition

-- Drop table

-- DROP TABLE tseaisy01;

CREATE TABLE tseaisy01 ( sysdomnname varchar(12) NULL, sysdomndesc varchar(400) NULL);


-- ems.tseaisy02 definition

-- Drop table

-- DROP TABLE tseaisy02;

CREATE TABLE tseaisy02 ( eaisevrinstncname varchar(300) NULL, cloudrouterurl varchar(500) NULL, eaisevrip varchar(50) NULL, flovrsevrname varchar(20) NULL, hostname varchar(300) NULL, sevrlsnportname varchar(5) NULL);


-- ems.tseaiti01 definition

-- Drop table

-- DROP TABLE tseaiti01;

CREATE TABLE tseaiti01 ( eaictrlname varchar(30) NULL, ctrlprcssyms varchar(17) NULL, eaictrldsticctnt varchar(100) NULL, eaictrlnamedstcd varchar(1) NULL, tranctrlprcssname varchar(8) NULL);


-- ems.tseaitl02 definition

-- Drop table

-- DROP TABLE tseaitl02;

CREATE TABLE tseaitl02 ( eaibzwkdstcd varchar(4) NULL, eaisvcserno varchar(41) NULL, msgdpstyms varchar(17) NULL, eaictrlnamedstcd varchar(1) NULL, eaiosidinsticd varchar(12) NULL, eaisevrinstncname varchar(20) NULL, eaisvcname varchar(30) NULL);


-- ems.tseaitr01 definition

-- Drop table

-- DROP TABLE tseaitr01;

CREATE TABLE tseaitr01 ( cnvsnname varchar(50) NULL, author varchar(20) NULL, cnvsndesc varchar(4000) NULL, eaisevrdstcd varchar(1) NULL, lastamndhms varchar(16) NULL, modfimgtstusdstcd varchar(1) NULL, useyn varchar(1) NULL, verinfo varchar(5) NULL);


-- ems.tseaitr02 definition

-- Drop table

-- DROP TABLE tseaitr02;

CREATE TABLE tseaitr02 ( cnvsnname varchar(50) NULL, loutname varchar(50) NULL, sourcrsultdstcd varchar(10) NULL);


-- ems.tseaitr03 definition

-- Drop table

-- DROP TABLE tseaitr03;

CREATE TABLE tseaitr03 ( cnvsnname varchar(50) NULL, cnvsnrsultitempathname varchar(1950) NULL, cnvsncmdname varchar(2000) NULL, cnvsnitembascval varchar(200) NULL, cnvsnitemserno int4 NULL);


-- ems.tseaitr04 definition

-- Drop table

-- DROP TABLE tseaitr04;

CREATE TABLE tseaitr04 ( cnvsnfuntnname varchar(50) NULL, cnvsnfuntnclsname varchar(200) NULL, cnvsnfuntndesc varchar(4000) NULL, cnvsnfuntnptrnidname int4 NULL, cnvsnfuntnretunptrnidname int4 NULL);


-- ems.tseaitr05 definition

-- Drop table

-- DROP TABLE tseaitr05;

CREATE TABLE tseaitr05 ( cnvsnfuntnname varchar(50) NULL, cnvsnfuntnparmname varchar(50) NULL, cnvsnfuntnparmdesc varchar(4000) NULL, cnvsnfuntnparmptrnidname int4 NULL, cnvsnfuntnparmserno int4 NULL);


-- ems.tseaitr06 definition

-- Drop table

-- DROP TABLE tseaitr06;

CREATE TABLE tseaitr06 ( loutptrnname varchar(20) NULL, loutptrndesc varchar(4000) NULL, msgloutcretnclsname varchar(200) NULL);


-- ems.tseaitr07 definition

-- Drop table

-- DROP TABLE tseaitr07;

CREATE TABLE tseaitr07 ( loutname varchar(50) NULL, author varchar(20) NULL, eaibzwkdstcd varchar(4) NULL, eaisevrdstcd varchar(1) NULL, lastamndhms varchar(16) NULL, loutdesc varchar(4000) NULL, loutptrnname varchar(20) NULL, modfimgtstusdstcd varchar(1) NULL, sysintfacname varchar(50) NULL, uapplname varchar(50) NULL, useyn varchar(1) NULL, verinfo varchar(5) NULL);


-- ems.tseaitr08 definition

-- Drop table

-- DROP TABLE tseaitr08;

CREATE TABLE tseaitr08 ( loutitemname varchar(100) NULL, loutitemserno int4 NOT NULL, loutname varchar(50) NULL, decptlencnt int4 NULL, loutdptcnt int4 NULL, loutitembascval varchar(200) NULL, loutitemdesc varchar(400) NULL, loutitemidname int4 NULL, loutitemlencnt int4 NULL, loutitemmasklength int4 NULL, loutitemmaskoffset int4 NULL, loutitemmaxoccurnoitm int4 NULL, loutitemminoccurnoitm int4 NULL, loutitemmskyn varchar(1) NULL, loutitemnodeptrnidname int4 NULL, loutitemoccurptrndstcd varchar(5) NULL, loutitempathname varchar(200) NULL, loutitemptrnidname int4 NULL, loutitemrefinfo varchar(200) NULL, loutitemrefinfo2 varchar(200) NULL, loutitemrefptrnidname varchar(20) NULL, multilang varchar(20) NULL, parntloutitemidname int4 NULL);