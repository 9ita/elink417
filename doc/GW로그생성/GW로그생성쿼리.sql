-- gw.gwlog definition

-- Drop table

-- DROP TABLE gwlog;

CREATE TABLE gwlog (
   weekday int4 NOT NULL,
   appcode varchar(10) NOT NULL,
   msgyms bpchar(17) NOT NULL,
   uuid varchar(60) NOT NULL,
   logseq varchar(3) NOT NULL,
   sendrecv varchar(10) NOT NULL,
   instancename varchar(300) NOT NULL,
   adaptername varchar(50) NOT NULL,
   encode varchar(10) NOT NULL,
   msgkey varchar(100) NULL,
   tracekey varchar(100) NULL,
   errmsg varchar(1000) NULL,
   datacontext text NULL,
   CONSTRAINT gwlog_pkey PRIMARY KEY (weekday, appcode, msgyms, uuid, logseq)
)
PARTITION BY LIST (weekday);

-- Partitions

CREATE TABLE gwlog_1 PARTITION OF gw.gwlog FOR VALUES IN (1);

CREATE TABLE gwlog_2 PARTITION OF gw.gwlog FOR VALUES IN (2);

CREATE TABLE gwlog_3 PARTITION OF gw.gwlog FOR VALUES IN (3);

CREATE TABLE gwlog_4 PARTITION OF gw.gwlog FOR VALUES IN (4);

CREATE TABLE gwlog_5 PARTITION OF gw.gwlog FOR VALUES IN (5);

CREATE TABLE gwlog_6 PARTITION OF gw.gwlog FOR VALUES IN (6);

CREATE TABLE gwlog_7 PARTITION OF gw.gwlog FOR VALUES IN (7);