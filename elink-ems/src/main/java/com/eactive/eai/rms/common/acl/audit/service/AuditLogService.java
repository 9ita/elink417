package com.eactive.eai.rms.common.acl.audit.service;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eactive.eai.rms.common.acl.audit.config.AuditProperties;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.domain.AuditPoint;
import com.eactive.eai.rms.common.acl.audit.port.in.IsAuditableUsecase;
import com.eactive.eai.rms.common.acl.audit.port.in.SaveAuditLogUseCase;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectDetailAuditLogUseCase;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogUseCase;
import com.eactive.eai.rms.common.acl.audit.port.out.SaveAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectDetailAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectListAuditLogPort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(transactionManager = "transactionManagerForEMS")
class AuditLogService
		implements SaveAuditLogUseCase, SelectListAuditLogUseCase, SelectDetailAuditLogUseCase, IsAuditableUsecase {

	private final SelectListAuditLogPort selectListAuditLogPort;

	private final SelectDetailAuditLogPort selectDetailAuditLogPort;

	private final SaveAuditLogPort saveAuditLogPort;

	private final Map<String, AuditPoint> auditPoints;

	private final Map<String, AuditPoint> exceptAuditPoints;

	private final AuditProperties auditProperties;

	@Autowired
	public AuditLogService(SelectListAuditLogPort selectListAuditLogPort,
						   SelectDetailAuditLogPort selectDetailAuditLogPort, SaveAuditLogPort saveAuditLogPort,
						   @Qualifier("auditPoints") Map<String, AuditPoint> auditPoints, @Qualifier("exceptAuditPoints") Map<String, AuditPoint> exceptAuditPoints
			,AuditProperties auditProperties) {
		this.selectListAuditLogPort = selectListAuditLogPort;
		this.selectDetailAuditLogPort = selectDetailAuditLogPort;
		this.saveAuditLogPort = saveAuditLogPort;
		this.auditPoints = auditPoints;
		this.exceptAuditPoints = exceptAuditPoints;
		this.auditProperties = auditProperties;
	}

	@Override
	public Page<AuditLog> selectList(Pageable pageable, SelectListAuditLogCommand command) {
		return selectListAuditLogPort.findPage(pageable, command);
	}

	public AuditLog selectDetail(Long id) {
		return selectDetailAuditLogPort.getById(id);
	}

	@Override
	public void log(String systemCode, String logType, String command, String remoteAddress, String userId,
					String parameters) {

		AuditLog auditLog = null;
		String auditPointKey = AuditPoint.generateKey(logType, systemCode, command);
		AuditPoint auditPoint = auditPoints.get(auditPointKey);

		if( auditPoint == null ){
			String controllerName = logType.split("\\.")[0];
			auditLog = new AuditLog(systemCode, controllerName, command, userId, remoteAddress);
			auditLog.setLogTypeText(logType);
		} else {
			auditLog = new AuditLog(systemCode, logType, command, userId, remoteAddress);
			auditLog.setLogTypeText(auditPoint.getLogTypeText());
		}

		auditLog.setModifiedMonth(Integer.toUnsignedLong(LocalDateTime.now().getMonthValue()));
		auditLog.setLastModifiedDate(LocalDateTime.now());
		auditLog.setParameters(parameters);

		saveAuditLogPort.save(auditLog);
	}

	@Override
	public boolean isAuditableAuditPoint(String userId, String command, String logType, String systemCode) {
		if (StringUtils.isAnyBlank(userId, command, logType, systemCode)) {
			log.debug("audit log save : logType={}, cmd={}, user={}, systemCode={}", logType, command, userId, systemCode);
			return false;
		}

		String loggingPointKey = AuditPoint.generateKey(logType, systemCode, command);
		return auditPoints.containsKey(loggingPointKey);
	}

	@Override
	public boolean isExceptAuditableAuditPoint(String userId, String command, String logType, String systemCode) {
		if (StringUtils.isAnyBlank(userId, command, logType, systemCode)) {
			log.debug("audit log blank !! : logType={}, cmd={}, user={}, systemCode={}", logType, command, userId, systemCode);
			return false;
		}

		String loggingPointKey = AuditPoint.generateExceptKey(logType, systemCode);
		Set<String> exceptAuditPointKey = exceptAuditPoints.keySet();
		for( String key : exceptAuditPointKey ){
			if( key.contains(loggingPointKey) ){
				// 해당하는 audit point 값을 찾아 uri와 cmd를 reg match 수행
				AuditPoint auditPoint = exceptAuditPoints.get(key);
				Matcher matcher = Pattern.compile(auditPoint.getCommand()).matcher(command);

				if( matcher.find() ){
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean isAuditable() {
		return auditProperties.isAuditable();
	}

}
