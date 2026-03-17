package com.eactive.kakao.rolling.impl;

import java.io.File;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.schema.internal.SchemaCreatorImpl;
import org.hibernate.tool.schema.internal.exec.GenerationTargetToScript;
import org.hibernate.tool.schema.internal.exec.ScriptTargetOutputToFile;

import com.eactive.kakao.rolling.CurrentCommitId;
import com.eactive.kakao.rolling.RollingSuffix;

public class SchemaGenerator {

	public static void main(String[] args) {
		StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
				.applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
				.build();

		try {
			MetadataSources metadataSources = new MetadataSources(registry);
			metadataSources.addAnnotatedClass(RollingSuffix.class);
			metadataSources.addAnnotatedClass(CurrentCommitId.class);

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
