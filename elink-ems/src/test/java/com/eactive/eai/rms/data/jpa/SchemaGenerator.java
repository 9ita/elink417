package com.eactive.eai.rms.data.jpa;

import java.io.File;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.schema.internal.SchemaCreatorImpl;
import org.hibernate.tool.schema.internal.exec.GenerationTargetToScript;
import org.hibernate.tool.schema.internal.exec.ScriptTargetOutputToFile;

import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;

public class SchemaGenerator {

	public static void main(String[] args) {
		// 2026.03.12 Hibernate 호환성: 제거된 SchemaExport 대신 Hibernate 6 schema tool API로 스크립트를 생성한다.
		StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
				.applySetting("hibernate.dialect", org.hibernate.dialect.MySQLDialect.class.getName())
				.build();

		try {
			MetadataSources metadataSources = new MetadataSources(registry);
			metadataSources.addAnnotatedClass(AuditLogEntity.class);

			Metadata metadata = metadataSources.buildMetadata();
			GenerationTargetToScript target = new GenerationTargetToScript(
					new ScriptTargetOutputToFile(new File("build/create.sql"), "UTF-8"),
					"UTF-8");
			new SchemaCreatorImpl(registry).doCreation(metadata, false, target);
		}
		finally {
			StandardServiceRegistryBuilder.destroy(registry);
		}
	}
}
