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
