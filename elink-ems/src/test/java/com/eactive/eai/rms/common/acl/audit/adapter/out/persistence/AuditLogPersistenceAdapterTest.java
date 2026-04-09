package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.EnumSet;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

import com.eactive.eai.rms.EMSDataJpaTestConfiguration;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;

@DataJpaTest
@ContextConfiguration(classes = { EMSDataJpaTestConfiguration.class, AuditLogPersistenceAdapterTestConfig.class })
@EntityScan(basePackageClasses = { AuditLogEntity.class })
@Import({ AuditLogPersistenceAdapter.class, AuditLogMapperImpl.class })
@EnableJpaRepositories(entityManagerFactoryRef = "entityManagerFactoryForEMS")
@Sql("AuditLogEntityList.sql")
@TestPropertySource(properties = { "spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "spring.datasource.driverClassName=org.h2.Driver",
		"spring.datasource.username=sa", "spring.datasource.password=", "spring.sql.init.platform=h2", })
class AuditLogPersistenceAdapterTest {

	@Autowired
	AuditLogPersistenceAdapter auditLogPersistenceAdapter;

	@Autowired
	AuditLogRepository auditLogRepository;

	Pageable pageable = Pageable.ofSize(2);

	@Autowired
	AuditLogMapper auditLogMapper;

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	void testFindPage() {

		LocalDateTime startDateTime = LocalDateTime.of(2024, 6, 10, 12, 0);
		LocalDateTime endDateTime = LocalDateTime.of(2024, 6, 11, 12, 0);

		SelectListAuditLogCommand command = new SelectListAuditLogCommand(null, null, null, null, startDateTime,
				endDateTime);

		// When - date
		Page<AuditLog> result = auditLogPersistenceAdapter.findPage(pageable, command);

		// Then
		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(7);
		assertThat(result.getContent().get(0).getLastModifiedDate())
				.isBetween(command.getSearchStartDateTime(), command.getSearchEndDateTime());

		//////////////////////////////////////////////////////////////////////////////////
		// When - system code
		command = new SelectListAuditLogCommand("EAI", null, null, null, startDateTime, endDateTime);
		result = auditLogPersistenceAdapter.findPage(pageable, command);
		// Then
		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(2);

		assertThat(result.getContent().get(0).getSystemCode()).isEqualTo("EAI");

		//////////////////////////////////////////////////////////////////////////////////
		// When - remote address
		command = new SelectListAuditLogCommand(null, null, null, "192.168.1.2", startDateTime, endDateTime);
		result = auditLogPersistenceAdapter.findPage(pageable, command);

		// Then
		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(1);
		assertThat(result.getTotalElements()).isEqualTo(1);
		assertThat(result.getContent().get(0).getRemoteAddress()).isEqualTo("192.168.1.2");

		//////////////////////////////////////////////////////////////////////////////////
		// When - user
		command = new SelectListAuditLogCommand(null, null, "USER", null, startDateTime, endDateTime);
		result = auditLogPersistenceAdapter.findPage(pageable, command);

		// Then
		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(7);
		assertThat(result.getContent().get(0).getUserId()).containsIgnoringCase("user");

		//////////////////////////////////////////////////////////////////////////////////
		// When - log type text
		command = new SelectListAuditLogCommand(null, "용자", null, null, startDateTime, endDateTime);
		result = auditLogPersistenceAdapter.findPage(pageable, command);

		// Then
		assertThat(result).isNotNull();
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(7);
		assertThat(result.getContent().get(0).getLogType()).containsIgnoringCase("man");
	}

	void testGetById() {
		AuditLog auditLog = auditLogPersistenceAdapter.getById(10003l);
		// Then
		assertThat(auditLog).isNotNull();
		assertThat(auditLog.getId()).isEqualTo(10003L);
		assertThat(auditLog.getCommand()).isEqualTo("INSERT");
		assertThat(auditLog.getLastModifiedDate()).isEqualTo(LocalDateTime.of(2024, 6, 10, 14, 34, 56));
		assertThat(auditLog.getLogType()).isEqualTo("User2Man3Controller");
		assertThat(auditLog.getParameters()).isEqualTo("param1");
		assertThat(auditLog.getRemoteAddress()).isEqualTo("192.168.1.3");
		assertThat(auditLog.getSystemCode()).isEqualTo("EAI");
		assertThat(auditLog.getUserId()).isEqualTo("user123");
	}

}

@Configuration
class AuditLogPersistenceAdapterTestConfig {

}
