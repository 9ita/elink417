-- SMS Logging
INSERT INTO tseairm21
(jobname, cronexp, jobclassname, useyn, instancename, jobdesc, chkstatus)
VALUES('SMSDBCHECK1', '0 0/1 * * * ?', 'com.eactive.eai.rms.onl.common.service.DatasourceMonitorJob', 'Y', 'emsSvr11', 'SMS DB모니터링', 'N');

INSERT INTO tseairm21
(jobname, cronexp, jobclassname, useyn, instancename, jobdesc, chkstatus)
VALUES('SMSSERVERCHECK1', '0 0/1 * * * ?', 'com.eactive.eai.rms.onl.common.service.ServiceInstanceMonitorJob', 'Y', 'emsSvr11', 'SMS 인스턴스모니터링', 'N');
INSERT INTO tseairm22 
(jobname, datakey, datavalue)
VALUES('SMSSERVERCHECK1', 'SERVICE_TYPE', 'FEP');