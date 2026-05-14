# eLink/EMS Jakarta EE 10 Migration Guide

## 1. 문서 적용 범위

본 문서는 Java EE 8 기반으로 작성된 eLink/EMS 애플리케이션을 Java 17, Spring Framework 6, Jakarta EE 10 Web Runtime 기준으로 전환하기 위한 작업 가이드입니다. 문서의 독자는 eLink/EMS 소스, Gradle 빌드, Tomcat 배포, Spring XML 설정, JSP 화면을 수정하는 프로젝트 개발자입니다.

이 문서는 `elink-ems` 프로젝트에서 수행해야 하는 변경만 다룹니다. `elink-ems`가 `elink-online-multi` 하위 모듈을 Gradle project dependency로 참조하더라도, `elink-online-core`, `elink-online-common`, `elink-online-transformer`, `elink-online-core-jpa`, `elink-online-emsclient` 자체의 수정 절차는 eLink/ONL 문서에서 다룹니다.

| 구분 | 본 문서 포함 여부 | 설명 |
|---|---:|---|
| `elink-ems/build.gradle` | 포함 | EMS WAR가 직접 사용하는 Jakarta API, Spring, Hibernate, JSTL, JPA, QueryDSL, JSP 관련 의존성 전환 |
| `elink-ems/src/main/java` | 포함 | EMS Controller, Service, Entity, Mapper, Filter, Interceptor의 `javax`/`jakarta` API 변경 |
| `elink-ems/WebContent` | 포함 | `web.xml`, JSP taglib, Spring XML, Tomcat `context.xml`, JSP scriptlet import 변경 |
| `elink-ems/src/test/java` | 제외 | 본 Migration 범위에서는 `build -x test` 기준으로 test source compile과 test 실행을 모두 제외 |
| `elink-online-multi/*` | 제외 | EMS가 참조하는 공통 모듈의 내부 변경은 ONL 문서 기준 |
| 운영 DB DDL 변경 | 제외 | Hibernate/JPA 동작 확인은 포함하되 업무 DDL 변경 설계는 별도 절차 |
| 업무 기능 재설계 | 제외 | Migration 과정에서 발견되는 구조 개선은 별도 이슈로 분리 |

## 2. Migration 기준선

EMS Migration은 단순히 패키지명을 `javax`에서 `jakarta`로 바꾸는 작업이 아닙니다. Java 17, Spring 6, Servlet 6, JSP/JSTL 3, JPA 3, Hibernate 6이 동시에 적용되므로 컴파일, JSP 컴파일, WAS 기동, Spring bean 생성, DB/JMS/Adapter 연동까지 한 번에 검증해야 합니다.

| 영역 | 기준 |
|---|---|
| JDK | Java 17 |
| Build | Gradle Wrapper 사용, `build -x test` 기준 |
| Web Container | Tomcat 10.1 계열 |
| Web API | Jakarta Servlet 6.0 |
| JSP | Jakarta Server Pages 3.1, Tomcat Jasper 기준 |
| JSTL | Jakarta Tags 3.0 계열, `jakarta.tags.*` URI |
| Spring | Spring Framework 6.2.x |
| JPA | Jakarta Persistence 3.1 |
| ORM | Hibernate ORM 6.x |
| Validation | Jakarta Validation 3.x, Hibernate Validator 8.x |
| QueryDSL | Jakarta classifier 기반 APT |
| JAXB | Jakarta XML Binding 4.x API |

EMS 기준 주요 직접 의존성은 다음 계열로 정리합니다.

| 기능 | EMS 기준 의존성 | 적용 의도 |
|---|---|---|
| Spring MVC/ORM/JDBC | `org.springframework:*:6.2.x` | Servlet/JPA Jakarta namespace와 호환되는 Spring 6 계열 |
| JPA Repository | `org.springframework.data:spring-data-jpa:3.5.x` | Spring 6 및 Jakarta Persistence 기반 |
| ORM | `org.hibernate:hibernate-core:6.6.x` | JPA 3.x namespace, Hibernate 6 API |
| Validation | `org.hibernate:hibernate-validator:8.0.x` | `jakarta.validation` 기반 |
| Servlet API | `jakarta.servlet:jakarta.servlet-api:6.0.0` | Tomcat 제공 API이므로 `compileOnly` 기준 |
| JSTL API/Runtime | `jakarta.servlet.jsp.jstl-api:3.0.x`, `org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.x` | JSP taglib `jakarta.tags.*` 사용 |
| QueryDSL APT | `querydsl-apt:*:jakarta` | Entity Q class 생성 시 `jakarta.persistence` 인식 |
| Cache | `javax.cache:cache-api:1.1.1`, `org.ehcache:ehcache:*:jakarta` | JCache API 패키지는 여전히 `javax.cache`임 |


## 3. EMS 영향 영역

EMS의 Jakarta 전환은 다음 영역을 대상으로 합니다.

| 영역 | 주요 파일 | 작업 성격 |
|---|---|---|
| Gradle | `elink-ems/build.gradle` | Jakarta API, Spring 6, Hibernate 6, QueryDSL Jakarta APT, JSTL runtime 구성 |
| Servlet Descriptor | `elink-ems/WebContent/WEB-INF/web.xml` | Jakarta namespace schema와 Servlet 6.0 descriptor 확인 |
| Spring XML | `elink-ems/WebContent/WEB-INF/applicationContext*.xml` | Spring 6 classpath, JPA property, bean class 호환성 확인 |
| JPA | `elink-ems/src/main/java/**/data/entity/**` | `jakarta.persistence` import, Hibernate 6 경고/오류 대응 |
| QueryDSL | generated source, Mapper/Service | Q class 재생성, annotation processor 오류 대응 |
| JSP | `elink-ems/WebContent/**/*.jsp` | `jakarta.tags.*` taglib, scriptlet import, JSP compile 확인 |
| Tomcat Resource | `elink-ems/WebContent/META-INF/context*.xml` | JNDI DataSource type, driver class, factory 속성 확인 |
| Legacy SQL Map | `elink-ems/WebContent/WEB-INF/sqlmap-config/**` | iBATIS 설정은 namespace 전환 대상이 아니며 런타임 호환성만 확인 |
| Private JAR | `elink-ems/libs` | 내부 jar의 Java EE 8 API 참조 여부 확인 |

현재 EMS에서 이미 Jakarta 기준으로 확인해야 하는 대표 상태는 다음과 같습니다.

| 항목 | 기대 상태 |
|---|---|
| `web.xml` | `https://jakarta.ee/xml/ns/jakartaee`, `web-app_6_0.xsd`, `version="6.0"` |
| JSP taglib | `jakarta.tags.core`, `jakarta.tags.functions` |
| Servlet import | `jakarta.servlet.*`, `jakarta.servlet.http.*` |
| JPA import | `jakarta.persistence.*` |
| Validation import | `jakarta.validation.*` |
| JAXB import | `jakarta.xml.bind.*` |
| JNDI/DataSource import | `javax.naming.*`, `javax.sql.*` 유지 |

## 4. `build.gradle` 변경 라이브러리 상세

이 장은 EMS Gradle 의존성의 변경 전/변경 후 기준을 표기합니다. `변경 전`은 Java EE 8 기반 전환 전 Gradle 선언, `변경 후`는 본 가이드가 요구하는 최종 TOBE Gradle 선언입니다.

### 4.1 변경 전/후 표기 기준

| 구분 | 의미 |
|---|---|
| 변경 전 | Java EE 8 기반 전환 전 Gradle 선언 |
| 변경 후 | Jakarta EE 10 Migration 후 최종 TOBE Gradle 선언 |

### 4.2 변경 라이브러리 상세

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Gradle plugin | `com.github.jk1.dependency-license-report:2.9` 포함 | license report plugin 제거 | Migration compile과 WAR 조립에 직접 필요하지 않은 plugin을 제외합니다 |
| Java 기준 | `def jdkVersion = 8`, toolchain `jdkVersion` | toolchain `JavaLanguageVersion.of(17)` | Spring 6/Jakarta EE 10 기준선이 Java 17입니다 |
| Spring Framework | `springVersion = 5.3.27` | `springVersion = 6.2.18` | `jakarta.*` namespace를 사용하는 Spring 6 기준으로 전환합니다 |
| Quartz | `2.3.2` | `2.5.2` | Java 17/Spring 6 runtime에서 scheduler patch level을 올립니다 |
| QueryDSL | `com.querydsl:querydsl-apt:5.0.0:jpa` | `io.github.openfeign.querydsl:querydsl-apt:6.12:jakarta`, `querydsl-jpa:6.12` | `jakarta.persistence` Entity를 인식하도록 APT classifier를 Jakarta 기준으로 바꿉니다 |
| Hibernate | 변경 전 변수는 `5.6.15.Final`이나 직접 runtime 선언은 주석 처리 | `hibernate-core:6.6.42.Final`, `hibernate-validator:8.0.3.Final`, `hibernate-jcache:6.6.42.Final` | JPA 3.x, Bean Validation 3.x, JCache 기반 Hibernate 6 runtime을 명시합니다 |
| Annotation processing | `mapstruct:1.4.2.Final`, processor `1.5.5.Final`, `jakarta.persistence-api:2.2.3`, `jakarta.annotation-api:1.3.5` | `mapstruct:1.6.3`, processor `1.6.3`, `jakarta.persistence-api:3.1.0`, `jakarta.annotation-api:3.0.0` | MapStruct, Lombok, QueryDSL processor classpath를 Java 17/Jakarta 기준으로 맞춥니다 |
| Project dependency | `project(':elink-online-core')` 등 flat path | `project(':elink-online-multi:elink-online-core')` 등 settings 기준 path | 루트 settings의 실제 multi-project 경로와 일치시킵니다 |
| Local library | `fileTree('libs')`, `fileTree('libs/safedb')`, `files('libs/eai-bap-client.jar')` | `fileTree('libs')`, `backport-util-concurrent:3.0` | `eai-bap-client.jar` 중복 선언을 제거합니다. `libs/safedb` 직접 포함은 TOBE에서 제외되므로 SafeDB 사용 시 운영 확인이 필요합니다 |
| Spring Data JPA | `spring-data-jpa:2.5.2` | `spring-data-jpa:3.5.9` | Jakarta Persistence 기반 Repository로 전환합니다 |
| Servlet/JSP/JSTL | `javax.servlet-api:4.0.1`, `taglibs:standard:1.1.2`, `javax.servlet:jstl:1.1.2` | `jakarta.servlet-api:6.0.0`, `jakarta.servlet.jsp.jstl-api:3.0.2`, `org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1` | Tomcat 10.1, Servlet 6, Jakarta Tags 기준으로 JSP runtime을 구성합니다 |
| Jakarta API | `javax.annotation-api:1.2`, `javax.xml.bind:jaxb-api:2.3.1`, `javax.jms-api:2.0` | `jakarta.annotation-api:3.0.0`, `jakarta.transaction-api:2.0.1`, `jakarta.validation-api:3.0.2`, `jakarta.xml.bind-api:4.0.2` | EMS 직접 사용 API만 Jakarta namespace로 전환합니다. EMS 직접 JMS API는 제거합니다 |
| Cache | `net.sf.ehcache:ehcache:2.10.5` | `javax.cache:cache-api:1.1.1`, `org.ehcache:ehcache:3.10.8:jakarta`, `hibernate-jcache` | Ehcache 2에서 Ehcache 3/JCache 방식으로 전환합니다. `javax.cache`는 Jakarta 치환 대상이 아닙니다 |
| DB/Infra | PostgreSQL `42.2.23`, AWS S3/SSO/STS `2.20.142`, K8s client `18.0.1` | PostgreSQL `42.7.10`, AWS S3 `2.44.4`, K8s client `26.0.0` | 취약점과 Java 17 호환성을 고려해 상향합니다. SSO/STS 직접 선언은 제거합니다 |
| Messaging/SNMP | ActiveMQ `5.14.5`, RabbitMQ `3.6.6`, `javax.jms-api:2.0`, SNMP4J `1.10.1` | EMS 직접 선언 제거 | MQ/SNMP 사용은 ONL common/emsclient 경로에서 관리합니다 |
| JSON/XML | Jackson `2.13.1`, Gson `2.3.1`, dom4j `1.6.1`, json-lib ext-spring | Jackson `2.21.3`, Gson `2.14.0`, `org.dom4j:dom4j:2.1.4`, json-lib 제거 | 오래된 JSON/XML parser와 servlet 2.x transitive 유입 가능성을 줄입니다 |
| Logging | SLF4J `1.7.35`, Logback `1.2.10` classic/access/core | SLF4J `2.0.17`, Logback classic/core `1.5.32`, access 제거 | Spring 6 ecosystem과 취약점 대응 기준으로 맞춥니다 |
| Excel/압축 | `poi:3.2-FINAL`, `poi:3.17`, `poi-ooxml:3.17`, Commons Compress `1.26.0` | `poi:5.5.1`, `poi-ooxml:5.5.1`, Commons Compress `1.28.0` | Excel 처리 취약점과 Java 17 호환성을 반영합니다. POI API 변경은 별도 smoke test가 필요합니다 |
| HTTP/SFTP/Network | HTTPClient `4.5.13`, HttpCore `4.4.15`, HttpMime `4.5.13`, JSch `0.1.51`, Netty `4.1.110.Final` | HTTPClient `4.5.14`, HttpCore `4.4.16`, HttpMime `4.5.14`, HttpClient5 `5.5.1`, mwiede JSch `2.28.2`, Netty `4.1.133.Final` | 기존 4.x 사용 경로를 유지하면서 patch level을 올리고 신규 5.x 경로를 병행합니다 |
| Legacy 유지 | iBATIS, JDOM, json-simple, commons-httpclient 3.1, commons-primitives, modelmapper, mina-core | 동일 유지 또는 compileOnly 유지 | 단순 상향이 어려운 legacy 경로는 삭제하지 않고 별도 개선 과제로 분리합니다 |
| Test scope | 변경 전 선언에 test dependency 존재 | TOBE에도 test dependency 선언은 남아 있음 | 본 문서 검증 범위에서는 `build -x test`로 test source compile과 test 실행을 제외합니다 |

### 4.3 최종 TOBE `elink-ems/build.gradle`

아래 내용은 현재 최종 TOBE `elink-ems/build.gradle` 전문입니다.

```groovy
plugins {
	id 'java-library'
	id 'eclipse'
	id 'eclipse-wtp'
	id 'idea'
	id 'war'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
}

group 'com.eactive'
version '4.5.1'

def springVersion = "6.2.18"						// 5.3.27 -> 6.2.18, 2026/05/13
def quartzVersion = "2.5.2"							// 2.3.2 -> 2.5.2, 2026/03/23
def queryDslVersion = "6.12"						// 5.0.0 -> 6.12, 2026/03/23
def hibernateVersion = "6.6.42.Final"				// 5.6.15.Final -> 6.6.42.Final, 2026/03/23

def nexusUrl = "https://nexus.eactive.synology.me:8090"
//def useOnJboss = false

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
}

project.webAppDirName = 'WebContent'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)	// 8 -> 17, 2026/03/23
	}
}

compileJava {
	options.encoding = 'UTF-8'
	sourceSets.main.java { srcDir generatedJavaDir }
	options.generatedSourceOutputDirectory = project.file(generatedJavaDir)

	aptOptions {
		processorArgs = [ 'querydsl.generatedAnnotationClass' : 'com.querydsl.core.annotations.Generated' ]
	}
}

sourceSets {
	main {
		java {
			srcDirs = [
				'src/main/java',
				generatedJavaDir
			]
		}
		resources {
			srcDirs = ['src/main/resources']
		}
	}
	test {
		java {
			srcDirs = [
				'src/test/java',
				generatedTestJavaDir
			]
		}
		resources {
			srcDirs = ['src/test/resources']
		}
	}
}

tasks.named('processResources') {
	exclude 'META-INF/persistence.xml'
}

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
		'-parameters',
		'-Amapstruct.verbose=false'
	]
	aptOptions {
		processorArgs = [ 'querydsl.generatedAnnotationClass' : 'com.querydsl.core.annotations.Generated' ]
	}
}


compileJava {
	options.annotationProcessorGeneratedSourcesDirectory = project.file(generatedJavaDir)
}

compileTestJava {
	options.annotationProcessorGeneratedSourcesDirectory = project.file(generatedTestJavaDir)
}


dependencies {
	/* Anotation processing */
	// lombok: 1.18.28 -> 1.18.44, mapstruct-processor: 1.5.5.Final -> 1.6.3, 2026/03/23
	compileOnly "org.projectlombok:lombok:1.18.28", "org.mapstruct:mapstruct:1.6.3"
	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	// com.querydsl 5.0.0 -> io.github.openfeign.querydsl 6.12, persistence-api 2.2.3 -> 3.1.0, annotation-api 1.3.5 -> 2.1.1, 2026/03/23
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0"


	/* Internal modules */
	implementation project(':elink-online-multi:elink-online-core')
	implementation project(':elink-online-multi:elink-online-transformer')
	implementation project(':elink-online-multi:elink-online-common')
	implementation project(':elink-online-multi:elink-online-emsclient')


	/* Local / Legacy */
	implementation fileTree(dir: 'libs', include: ['*.jar'])
	implementation 'backport-util-concurrent:backport-util-concurrent:3.0'


	/* Spring / JPA */
	implementation "org.springframework:spring-aop:${springVersion}"
	implementation "org.springframework:spring-aspects:${springVersion}"
	implementation "org.springframework:spring-context:${springVersion}"
	implementation "org.springframework:spring-context-support:${springVersion}"
	implementation "org.springframework:spring-jdbc:${springVersion}"
	implementation "org.springframework:spring-orm:${springVersion}"
	implementation "org.springframework:spring-web:${springVersion}"
	implementation "org.springframework:spring-webmvc:${springVersion}"
	implementation 'org.springframework.data:spring-data-jpa:3.5.9'					// 2.5.2 -> 3.5.9, 2026/03/23
	implementation "io.github.openfeign.querydsl:querydsl-jpa:${queryDslVersion}"	// 추가 2026/03/24

	implementation "org.hibernate:hibernate-core:${hibernateVersion}"	// entitymanager 대신 core 사용됨
	implementation 'org.hibernate:hibernate-validator:8.0.3.Final'		// 5.4.3.Final -> 8.0.3.Final, 2026/03/23


	/* Legacy Data Access */
	implementation "org.apache.ibatis:ibatis-sqlmap:2.3.4.726"


	/* Jakarta APIs */
	implementation 'jakarta.annotation:jakarta.annotation-api:3.0.0'				// 2.1.1 -> 3.0.0, 2026/04/17
	compileOnly 'jakarta.servlet:jakarta.servlet-api:6.0.0'							// javax -> jakarta, 4.0.1 -> 6.0.0, 2026/03/23
	implementation 'jakarta.transaction:jakarta.transaction-api:2.0.1'
	implementation 'jakarta.validation:jakarta.validation-api:3.0.2'
	compileOnly 'jakarta.xml.bind:jakarta.xml.bind-api:4.0.2'						// javax.xml.bind:jaxb-api: 2.3.1 -> jakarta.xml.bind-api 4.0.2, 2026/03/23
	implementation 'jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:3.0.2'	// javax -> jakarta, 1.1.2 -> 3.0.2, 2026/03/23
	implementation 'org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1'				// JSTL runtime implementation for jakarta.tags.*, 2026/03/25


	/* DB / Infra */
	implementation 'org.postgresql:postgresql:42.7.10'				// 42.2.23 -> 42.7.10, 2026/03/23
	implementation ('software.amazon.awssdk:s3:2.44.4') {
		exclude group: 'org.slf4j', module: 'slf4j-api'
		exclude group: 'org.slf4j', module: 'logback-classic'
	}

	implementation ('io.kubernetes:client-java:26.0.0') {
		exclude group: 'org.slf4j', module: 'slf4j-api'
		exclude group: 'org.slf4j', module: 'logback-classic'
	}


	/* Caching / Scheduling */
	implementation 'javax.cache:cache-api:1.1.1'							// net.sf.ehcache:ehcache:2.10.5 -> JCache API, 2026/03/26
	implementation 'org.ehcache:ehcache:3.10.8:jakarta'						// net.sf.ehcache:ehcache:2.10.5 -> Ehcache 3, 2026/03/26
	implementation "org.hibernate.orm:hibernate-jcache:${hibernateVersion}"	// org.hibernate:hibernate-ehcache:5.4.3.Final -> JCache, 2026/03/26
	implementation "org.quartz-scheduler:quartz:${quartzVersion}"


	/* Serializtion / XML / JSON */
	implementation 'com.fasterxml.jackson.core:jackson-databind:2.21.3'				// 2.13.1 -> 2.21.3, 2026/05/13
	implementation 'com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.21.3'
	implementation "com.googlecode.json-simple:json-simple:1.1.1"
	implementation "com.google.code.gson:gson:2.14.0"
	//	implementation "dom4j:dom4j:1.6.1"
	implementation ('org.dom4j:dom4j:2.1.4'){
		exclude group: 'jaxen', module: 'jaxen'
	}
	implementation "org.jdom:jdom:1.1"


	/* Logging */
	implementation 'org.slf4j:jcl-over-slf4j:2.0.17'		// 1.7.35 -> 2.0.17, 2026/03/23
	implementation 'org.slf4j:jul-to-slf4j:2.0.17'			// 1.7.35 -> 2.0.17, 2026/03/23
	implementation 'org.slf4j:log4j-over-slf4j:2.0.17'		// 1.7.35 -> 2.0.17, 2026/03/23
	implementation 'org.slf4j:slf4j-api:2.0.17'				// 1.7.35 -> 2.0.17, 2026/03/23

	implementation 'ch.qos.logback:logback-classic:1.5.32'	// 1.2.10 -> 1.5.32, 2026/05/13
	implementation 'ch.qos.logback:logback-core:1.5.32'		// 1.2.10 -> 1.5.32, 2026/05/13
	//	implementation 'ch.qos.logback:logback-access:1.5.18


	/* File / Excel */
	implementation 'org.apache.poi:poi:5.5.1'
	implementation 'org.apache.poi:poi-ooxml:5.5.1'
	implementation 'org.apache.commons:commons-compress:1.28.0'


	/* AOP / weaving */
	implementation 'org.aspectj:aspectjrt:1.9.25.1'			// 1.9.7 -> 1.9.25.1, 2026/03/23


	/* HTTP Client */
	implementation 'org.apache.httpcomponents:httpclient:4.5.14'
	implementation 'org.apache.httpcomponents:httpcore:4.4.16'
	implementation 'org.apache.httpcomponents:httpmime:4.5.14'
	implementation 'org.apache.httpcomponents.client5:httpclient5:5.5.1'

	/* Integration / Protocol */
	implementation 'net.sf.j8583:j8583:1.18.0'
	implementation "io.netty:netty-all:4.1.133.Final"
	compileOnly "org.apache.mina:mina-core:1.1.6"
	implementation 'com.github.mwiede:jsch:2.28.2'


	/* Utility / Mapping / Scripting */
	implementation "commons-primitives:commons-primitives:1.0"
	implementation 'org.apache.commons:commons-lang3:3.20.0'
	implementation "commons-httpclient:commons-httpclient:3.1"
	implementation 'commons-io:commons-io:2.22.0'					// 2.6 -> 2.22.0, 2026/05/13
	implementation 'org.modelmapper:modelmapper:2.4.5'
	implementation 'org.codehaus.groovy:groovy:3.0.25'


	/* Test */	
	//	testRuntimeOnly 'com.fasterxml.jackson.core:jackson-databind:2.12.7'
	//	testRuntimeOnly 'com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.12.7'
	testImplementation 'jakarta.servlet:jakarta.servlet-api:6.0.0'						// javax -> jakarta, 4.0.1 -> 6.0.0, 2026/03/23
	testRuntimeOnly 'com.fasterxml.jackson.dataformat:jackson-dataformat-xml:2.21.3'	// 2.13.1 -> 2.21.3, 2026/05/13
	testRuntimeOnly 'com.h2database:h2:2.4.240'											// 2.1.214 -> 2.4.240, 2026/05/13
	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
	testImplementation 'org.junit.platform:junit-platform-suite-api:1.14.4'
}

test {
	useJUnitPlatform()
}

configurations.all {
	exclude group: 'log4j', module: 'log4j'
	resolutionStrategy {
		// 10 minute cache of dynamic version navigation
		cacheDynamicVersionsFor 10, 'minutes'
		// Do not cache changing modules
		cacheChangingModulesFor 0, 'seconds'
	}
}


task settingEclipseEncoding {
	if (project.file('.settings').exists()) {
		File f = file('.settings/org.eclipse.core.resources.prefs')
		f.write('eclipse.preferences.version=1\n')
		f.append('encoding/<project>=utf-8')
	}
}

task initDirs() {
	if (!project.file(generatedJavaDir).exists()) {
		file(generatedJavaDir).mkdirs()
	}

	if (!project.file(generatedTestJavaDir).exists()) {
		file(generatedTestJavaDir).mkdirs()
	}
}

eclipse {
	classpath {
		file {
			whenMerged { classpath ->
				classpath.entries.removeAll { entry ->
					entry.kind == 'src' && entry.path in [
						'src/test/java',
						'src/test/resources',
						'build/generated-test/java',
						'bin/generated-test-sources/annotations'
					]
				}
			}
		}
	}
	wtp {
		component {
			contextPath = 'monitoring'
		}
	}
	synchronizationTasks settingEclipseEncoding, initDirs
	jdt {
		apt {
			genSrcDir = file(generatedJavaDir)
			genTestSrcDir = file(generatedTestJavaDir)
		}
	}
	project {
		if (!natures.contains('org.eclipse.buildship.core.gradleprojectnature')) {
			natures.add('org.eclipse.buildship.core.gradleprojectnature')
			buildCommand 'org.eclipse.buildship.core.gradleprojectbuilder'
		}
	}
}

tasks.named('eclipse').configure {
	finalizedBy 'compileJava','compileTestJava'
}
```

### 4.4 v4.17 미사용 라이브러리 진단 및 삭제 목록

미사용 라이브러리는 Gradle dependency-analysis 결과만으로 확정하지 않고, Java 소스, JSP, Spring XML, Tomcat context, ServiceLoader, private jar 사용 근거를 교차 확인합니다. XML 또는 JSP에서만 사용되는 라이브러리는 bytecode 분석에서 unused로 보일 수 있으므로 삭제 대상에서 제외합니다.

### 4.5 EMS 삭제 및 범위 축소 적용 목록

아래 표는 전환 전 EMS Gradle 선언에는 있었으나 최종 TOBE Gradle 선언에서 삭제되었거나 범위가 축소된 항목입니다.

| 분류 | 삭제/변경 대상 | 기존 적용 범위 | 삭제 또는 축소 근거 | 대체/영향 |
|---|---|---|---|---|
| Local JAR 중복 | `files("libs/eai-bap-client.jar")` 명시 선언 | EMS Gradle 직접 선언 | `fileTree(dir: 'libs')`가 동일 jar를 이미 포함 | jar 파일 자체는 유지하고 중복 Gradle 선언만 제거 |
| Local JAR 범위 | `fileTree(dir: 'libs/safedb')` | EMS Gradle 직접 선언 | 최종 TOBE에서 직접 classpath 제외 | SafeDB 기능 사용 환경은 운영 설정과 private jar 배포 기준으로 별도 확인 |
| JSON legacy | `net.sf.json-lib:json-lib-ext-spring:1.0.2` | EMS Gradle 직접 선언 | EMS 소스/JSP에서 `net.sf.json` 사용 근거 없음. 구 servlet API 유입 위험 | Jackson/Gson/json-simple 사용 경로 유지 |
| SOAP/SAAJ | `com.sun.xml.messaging.saaj:saaj-impl:1.3.28` | EMS Gradle 직접 선언 | `jakarta.xml.soap`, SAAJ 직접 사용 근거 없음 | SOAP factory를 외부 설정에서 직접 쓰는지 운영 확인 필요 |
| AspectJ Tool | `org.aspectj:aspectjtools:1.9.7` | EMS Gradle 직접 선언 | `ajc`, `org.aspectj.tools` 직접 사용 없음 | `aspectjrt:1.9.25.1`만 유지 |
| Messaging | `activemq-broker`, `activemq-client`, `activemq-console`, `activemq-spring` `5.14.5` | EMS 직접 선언 | EMS 직접 ActiveMQ import/XML 없음. MQ 사용은 ONL common/emsclient 경로 | EMS 직접 선언 제거 |
| Messaging API | `javax.jms:javax.jms-api:2.0` | EMS 직접 선언 | EMS 직접 JMS 사용 없음 | ONL common에서 Jakarta JMS API 관리 |
| AMQP | `com.rabbitmq:amqp-client:3.6.6` | EMS 직접 선언 | EMS 직접 RabbitMQ 사용 없음 | ONL common에서 관리 |
| SNMP | `org.snmp4j:snmp4j:1.10.1` | EMS 직접 선언 | EMS 직접 SNMP 사용 없음 | ONL common에서 관리 |
| MINA SSL | `org.apache.mina:mina-filter-ssl:1.1.6` | EMS 직접 선언 | EMS에서 `SSLFilter` 사용 근거 없음 | `mina-core:1.1.6` compileOnly 유지 |
| Legacy Commons | `commons-lang:2.6`, `commons-cli:1.1`, `commons-pool:1.6`, `commons-beanutils:1.6.1` | EMS 직접 선언 | EMS 직접 사용 근거 부족 또는 대체 라이브러리 사용 | 필요한 기능은 `commons-lang3`, `commons-io`, ONL common/transformer에서 관리 |
| Legacy Cache | `net.sf.ehcache:ehcache:2.10.5` | EMS 직접 선언 | Hibernate 6/Jakarta 기준과 맞지 않음 | `javax.cache-api`, `org.ehcache:ehcache:3.10.8:jakarta`, `hibernate-jcache`로 전환 |
| Legacy JSP taglib | `taglibs:standard:1.1.2`, `javax.servlet:jstl:1.1.2` | EMS 직접 선언 | Tomcat 10.1/Jakarta Tags와 호환되지 않음 | Jakarta JSTL API/runtime으로 전환 |
| Logback Access | `ch.qos.logback:logback-access:1.2.10` | EMS 직접 선언 | EMS TOBE에서 직접 사용 근거 없음 | classic/core만 유지 |
| AWS Credential | `software.amazon.awssdk:sso`, `software.amazon.awssdk:sts` `2.20.142` | EMS 직접 선언 | EMS 코드가 `S3Client` 중심이며 SSO/STS API 직접 사용 없음 | 운영 credential chain 의존 시 별도 검토 |

### 4.6 삭제 보류 또는 유지 목록

| 분류 | 라이브러리 | 처리 | 사유 |
|---|---|---|---|
| Legacy Data Access | `org.apache.ibatis:ibatis-sqlmap` | 유지 | EMS DAO/SQL map 경로와 Spring iBATIS bridge가 남아 있음 |
| JCache | `javax.cache:cache-api` | 유지 | `javax`지만 Jakarta 치환 대상이 아님. Ehcache 3/JCache 연동에 필요 |
| Legacy HTTP | `commons-httpclient:3.1` | 유지 | 단순 버전 상향이 불가능한 API 교체 과제 |
| Legacy XML | `org.jdom:jdom:1.1` | 유지 | XML 처리 경로 확인 후 별도 교체 필요 |
| Private JAR | `spring-orm-ibatis-4.17.jar`, `eai-bap-client.jar` | 유지 | Maven 좌표가 없고 업무/DAO 경로 의존 가능 |
| MINA | `mina-core:1.1.6` | `compileOnly` 유지 | legacy socket/client API 호환성 확인 필요 |
| Primitive Utility | `commons-primitives:1.0` | 유지 | legacy collection 경로 확인 전 삭제 금지 |
| Model Mapping | `modelmapper:2.4.5` | 유지 | EMS utility에서 DTO mapping 경로 사용 |

## 5. 코드 변경사항

이 장은 EMS 전환 시 실제 소스 또는 descriptor를 수정해야 하는 영역입니다. 각 항목은 적용 파일 fullpath, 변경 목적, TOBE 코드 형태를 함께 제시합니다. 동일 패턴의 파일이 여러 개인 경우 대표 코드를 먼저 적용하고, 표의 나머지 파일에도 같은 규칙을 적용하십시오.

### 5.1 Spring MVC Interceptor 전환

Spring 6에서는 `HandlerInterceptorAdapter`가 제거되었으므로 EMS interceptor는 `HandlerInterceptor`를 직접 구현해야 합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/SessionCheckInterceptor.java` | `HandlerInterceptor` 직접 구현, `jakarta.servlet` request/response 사용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/RequestParameterLoggingInterceptor.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/MenuInterceptor.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/AuthorizeInterceptor.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/DataSourceTypeInterceptor.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/dynamicLog/DynamicLogInterceptor.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/acl/audit/adapter/in/web/AuditLogInterceptor.java` | 동일 패턴 적용 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/SessionCheckInterceptor.java
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class SessionCheckInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) throws Exception {
        // 기존 preHandle 업무 로직 유지
        return valid;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
            HttpServletResponse response, Object handler, Exception ex) throws Exception {
        SessionManager.clearLoginVo();
    }
}
```

적용 시 `org.springframework.web.servlet.handler.HandlerInterceptorAdapter` import와 `extends HandlerInterceptorAdapter`는 남기지 마십시오. `javax.servlet.http.*`도 EMS Web Runtime 기준에서는 `jakarta.servlet.http.*`로 변경하십시오.

### 5.2 Servlet descriptor와 JSP taglib 전환

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/WebContent/WEB-INF/web.xml` | Jakarta namespace, Servlet 6.0 descriptor로 변경 |
| `elink-ems/WebContent/**/*.jsp` | JSTL taglib URI를 `jakarta.tags.*`로 변경 |

```xml
<!-- elink-ems/WebContent/WEB-INF/web.xml -->
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
   xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
   version="6.0">
```

```jsp
<%-- elink-ems/WebContent/**/*.jsp --%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
```

`/WEB-INF/tld/c.tld`, `http://java.sun.com/jsp/jstl/*`, `java.sun.com/xml/ns/j2ee` 기반 taglib는 Tomcat 10.1/Jakarta runtime에서 장애 원인이 되므로 신규 JSP 기준으로 사용하지 마십시오.

### 5.3 Hibernate 6 SQL Interceptor 전환

Hibernate 6에서는 구식 `Interceptor#onPrepareStatement(String)` 방식이 아니라 `StatementInspector#inspect(String)`를 사용합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/jpa/DynamicSchemaInterceptor.java` | schema 치환 interceptor를 `StatementInspector`로 전환 |
| `elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/CompositeHibernateInterceptor.java` | 복수 inspector 조합 인터페이스로 전환 |
| `elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/CompositeHibernateInterceptorImpl.java` | 등록된 inspector를 순서대로 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/DeployTableInterceptor.java` | rolling table interceptor를 `StatementInspector`로 전환 |
| `elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/DeployTableInterceptorImpl.java` | 배포 suffix 기반 table name 치환 유지 |
| `elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/RollingConfiguration.java` | JPA property에 `AvailableSettings.STATEMENT_INSPECTOR` 연결 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/interceptor/jpa/DynamicSchemaInterceptor.java
import org.hibernate.resource.jdbc.spi.StatementInspector;

public class DynamicSchemaInterceptor implements StatementInspector {
    @Override
    public String inspect(String sql) {
        String schema = DataSourceContextHolder.getDataSourceType().getSchema();
        return sql.replaceAll("#schema#", schema);
    }
}
```

```java
// elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/CompositeHibernateInterceptorImpl.java
public class CompositeHibernateInterceptorImpl implements CompositeHibernateInterceptor {
    private final List<StatementInspector> inspectors = new ArrayList<>();

    @Override
    public void addInspector(StatementInspector inspector) {
        inspectors.add(inspector);
    }

    @Override
    public String inspect(String sql) {
        String current = sql;
        for (StatementInspector inspector : inspectors) {
            String next = inspector.inspect(current);
            if (next != null) {
                current = next;
            }
        }
        return current;
    }
}
```

```java
// elink-ems/src/main/java/com/eactive/eai/rms/kakao/rolling/RollingConfiguration.java
settings.put(AvailableSettings.STATEMENT_INSPECTOR,
        compositeHibernateInterceptor(rollingTableInterceptor(), deployTableInterceptor()));
bean.setJpaPropertyMap(settings);
```

### 5.4 Hibernate multi-tenancy provider generic 적용

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/data/config/ConfigurableMultiTenantConnectionProvider.java` | Hibernate 6 generic signature에 맞춰 `MultiTenantConnectionProvider<String>` 구현 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/data/config/ConfigurableMultiTenantConnectionProvider.java
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;

@Component
@Slf4j
public class ConfigurableMultiTenantConnectionProvider implements MultiTenantConnectionProvider<String> {
    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        return changeSchema(dataSource.getConnection(), tenantIdentifier);
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }
}
```

`MultiTenantConnectionProvider` raw type으로 남기면 Hibernate 6 compile 또는 method override 판정에서 오류가 발생할 수 있으므로 tenant identifier 타입을 명시하십시오.

### 5.5 HttpClient 5 기반 RestTemplate 구성

Spring 6의 `HttpComponentsClientHttpRequestFactory`는 Apache HttpClient 5 타입을 사용합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/ext/user/sync/RestTemplateConfiguration.java` | `org.apache.hc.client5.*` 기반 HttpClient와 request factory 구성 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/ext/user/sync/RestTemplateConfiguration.java
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

@Bean
public HttpClient httpClient() {
    return HttpClients.custom()
            .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                    .setMaxConnTotal(50)
                    .setMaxConnPerRoute(20)
                    .build())
            .build();
}

@Bean
public HttpComponentsClientHttpRequestFactory factory(HttpClient httpClient) {
    HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
    factory.setHttpClient(httpClient);
    return factory;
}
```

`org.apache.http.impl.client.CloseableHttpClient` 등 HttpClient 4.x 타입과 혼용하지 마십시오.

### 5.6 MapStruct Client UI mapping 정리

Spring Security/OAuth 모델 변경 후 기존 client 화면 DTO와 entity 필드가 1:1로 맞지 않으므로 명시 mapping과 ignore 설정을 둡니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/manage/authserver/client/ClientUIMapper.java` | 신규 OAuth client 필드 매핑, 제거된 legacy 필드 ignore |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/onl/manage/authserver/client/ClientUIMapper.java
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClientUIMapper extends GenericMapper<ClientUI, ClientEntity> {
    @Override
    @Mapping(source = "clientid", target = "clientId")
    @Mapping(source = "authorizationgranttypes", target = "grantTypes")
    @Mapping(source = "redirecturis", target = "redirectUri")
    @Mapping(source = "cryptokey", target = "securityKey")
    @Mapping(source = "scopes", target = "scope")
    @Mapping(source = "eaibzwkdstcd", target = "eaibzwkdstcd")
    @Mapping(source = "osidinstino", target = "osidinstino")
    @Mapping(target = "accessTokenValiditySeconds", ignore = true)
    @Mapping(target = "refreshTokenValiditySeconds", ignore = true)
    @Mapping(target = "resourceIds", ignore = true)
    @Mapping(target = "autoApprove", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    ClientUI toVo(ClientEntity entity);
}
```

MapStruct 오류가 발생하면 mapper만 보지 말고 대상 entity의 QueryDSL/Q class 생성 실패 여부를 먼저 확인하십시오.

### 5.7 Spring MVC `@RequestParam` 이름 명시

Spring 6 환경에서는 parameter name metadata가 없으면 단순 파라미터 binding이 400 오류로 이어질 수 있습니다. 화면 호출 controller의 단순 인자는 `name`과 `required`를 명시하십시오.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/common/login/MainController.java` | 로그인/메인 화면 이동 파라미터 name 명시 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/acl/user/UserManController.java` | 사용자 관리 파라미터 name 명시 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/scheduler/SchedulerManController.java` | scheduler 화면 파라미터 name 명시 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/loader/controller/LoaderController.java` | loader upload/download 파라미터 name 명시 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/manage/adapter/**/*.java` | adapter 관리 화면 파라미터 name 명시 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/login/MainController.java
@RequestMapping("/main.do")
public String goMain(HttpServletRequest request, ModelMap model,
        @RequestParam(name = "service", required = false) String service,
        @RequestParam(name = "serviceType", required = false) String serviceType,
        @RequestParam(name = "mainPage", required = false) String mainPage,
        @RequestParam(name = "menuId", required = false) String menuId) throws Exception {
    // 기존 업무 로직 유지
}
```

`@RequestParam Map` 또는 `@RequestParam HashMap`처럼 전체 parameter map을 받는 경우는 업무 로직에 맞춰 유지할 수 있습니다. 단, 단일 `String`, `Integer`, `Long` 인자는 이름을 생략하지 마십시오.

### 5.8 QueryDSL 6 집계와 Quartz API 수정

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/statistics/eaisvcname/integration/EaiSvcNameStatsService.java` | numeric 집계에 `sumLong()` 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/statistics/eairecipient/integration/EaiRecipientStatsService.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/statistics/eaibzwkdstcd/integration/EaiBzwkDstcdStatsService.java` | 동일 패턴 적용 |
| `elink-ems/src/main/java/com/eactive/eai/rms/data/entity/onl/eaimsg/EAIMessageService.java` | `NumberExpression<Long>` 집계 타입 명시 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/scheduler/SchedulerManService.java` | Quartz 오기 메서드를 정식 메서드로 변경 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/onl/statistics/eaisvcname/integration/EaiSvcNameStatsService.java
query.select(
        qStats.smtrsmtnoitm.sumLong(),
        qStats.smerrnoitm.sumLong());

Long trsL = t.get(qStats.smtrsmtnoitm.sumLong());
Long errL = t.get(qStats.smerrnoitm.sumLong());
```

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/scheduler/SchedulerManService.java
result.setIsConcurrentExectionDisallowed(
        String.valueOf(jobDetail.isConcurrentExecutionDisallowed()));
```

`isConcurrentExectionDisallowed`처럼 기존 UI 필드명에 오타가 남아 있어도 Quartz API 호출은 `isConcurrentExecutionDisallowed()`를 사용하십시오. UI/DTO 필드명 변경은 화면 호환 영향이 있으므로 별도 판단 대상입니다.

### 5.9 POI 5 Excel API 전환

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/common/excel/ExcelSheet.java` | `CellType` enum 기준으로 cell type 판정 |
| `elink-ems/src/main/java/com/eactive/eai/rms/common/util/PoiUtils.java` | `XSSFColor`, `FillPatternType`, `DataFormatter` 기준으로 style/value 처리 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/manage/rule/layout/LayoutManService.java` | Excel upload/download 처리부 POI 5 API 기준으로 조정 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/manage/rule/transform2/Transform2Service.java` | Excel 기반 transform 처리부 POI 5 API 기준으로 조정 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/excel/ExcelSheet.java
switch (cell.getCellType()) {
    case NUMERIC:
        return "" + ((int) cell.getNumericCellValue());
    default:
        if (cell.getStringCellValue() == null) {
            return "";
        }
        return cell.getStringCellValue().trim();
}
```

```java
// elink-ems/src/main/java/com/eactive/eai/rms/common/util/PoiUtils.java
if (workbook instanceof XSSFWorkbook) {
    XSSFCellStyle xssfHeaderStyle = (XSSFCellStyle) cellStyle;
    xssfHeaderStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(204, 236, 255), null));
    xssfHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
} else {
    cellStyle.setFillForegroundColor(IndexedColors.AQUA.getIndex());
}

DataFormatter formatter = new DataFormatter();
return formatter.formatCellValue(cell);
```

POI 5 전환은 compile 성공만으로 충분하지 않습니다. XLS, XLSX, 날짜, 숫자, 수식, style, 대용량 upload/download를 화면에서 확인하십시오.

### 5.10 Kubernetes client 26 API 전환

Kubernetes Java client 26.x는 list/read 호출이 request builder를 반환하고 실제 API 호출은 `.execute()`에서 수행됩니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/common/util/K8sUtil.java` | pod list API를 builder + `.execute()` 방식으로 변경 |
| `elink-ems/src/main/java/com/eactive/eai/rms/onl/common/service/K8sServerInfoUpdateService.java` | endpoint read API를 builder + `.execute()` 방식으로 변경 |

```java
// elink-ems/src/main/java/com/eactive/eai/rms/onl/common/util/K8sUtil.java
V1PodList list = api.listNamespacedPod(namespace)
        .labelSelector(labelSelector.toString())
        .execute();
```

```java
// elink-ems/src/main/java/com/eactive/eai/rms/onl/common/service/K8sServerInfoUpdateService.java
V1Endpoints endpoints = new CoreV1Api()
        .readNamespacedEndpoints(serviceName, namespace)
        .execute();
```

운영 service account에는 pods/endpoints `get`, `list`, `watch` 권한이 필요합니다. 권한이 없으면 compile이 아닌 WAS 기동 후 discovery 단계에서 실패합니다.


## 6. 인프라/미들웨어 작업 항목

| 영역 | 작업 항목 | 담당 확인 |
|---|---|---|
| WAS | Tomcat 10.1, Java 17 기준으로 기동 | `web.xml` Servlet 6.0, JSP/JSTL runtime 확인 |
| JVM Option | Ignite/Kubernetes 등 Java 17 reflection 이슈 확인 | `--add-opens=java.base/java.nio=ALL-UNNAMED` 등 필요한 옵션 적용 |
| DB | Tomcat `context.xml` JNDI DataSource 확인 | `type="javax.sql.DataSource"` 유지, driver jar 위치 확인 |
| Scheduler | Quartz job start 확인 | Spring context 로딩 후 scheduler 오류 확인 |
| S3 | EMS S3 기능 사용 환경 확인 | credential, endpoint, proxy, bucket 권한 |
| Kubernetes | Pod/Endpoint 조회 권한 확인 | service account RBAC: pods/endpoints list/read |
| Logging | Logback 설정과 로그 경로 확인 | rolling policy, file permission, encoder 오류 확인 |
| Excel | 업로드/다운로드 임시 디렉터리 확인 | temp path 권한, 파일 크기 제한, 메모리 |
| Private JAR | 내부 jar 보안/라이선스/공급자 정보 등록 | SCA에서 누락되지 않도록 checksum과 출처 관리 |

## 7. 작업 주의사항

| 주의사항 | 설명 |
|---|---|
| `javax` 일괄 치환 금지 | `javax.sql`, `javax.naming`, `javax.cache`, `javax.transaction.xa`는 유지 대상입니다 |
| compile 성공만으로 완료 판단 금지 | JSP/TLD, Spring XML, Tomcat JNDI는 WAS 기동 중 검증됩니다 |
| MapStruct 오류를 단독 원인으로 보지 말 것 | Entity/QueryDSL 생성 실패가 Mapper 생성 실패로 표시될 수 있습니다 |
| 미사용 분석 결과를 기계적으로 삭제하지 말 것 | XML, JSP, ServiceLoader, private jar 사용은 bytecode 분석에서 누락될 수 있습니다 |
| POI 상향 후 Excel 업무 화면을 반드시 확인 | compile 수정 후에도 셀 타입, 날짜, 수식, 스타일 처리 회귀 가능 |
| AWS SSO/STS 삭제는 운영 credential 방식 확인 필요 | 운영 profile이 SSO/STS provider를 요구하면 runtime 영향 가능 |
| Logback 상향 후 로그 패턴 확인 | 로그가 찍히지 않으면 장애 분석 자체가 어려워집니다 |
| private jar는 취약점 점검 사각지대 | Maven 좌표가 없어 SCA 누락 가능성이 높습니다 |

## 8. 작업 순서

### 8.1 사전 진단

작업자는 변경 전후를 비교할 수 있도록 다음 명령으로 잔존 Java EE API와 descriptor 상태를 확인합니다.

```powershell
rg -n "javax\.(servlet|persistence|annotation|validation|transaction|xml\.bind)" elink-ems/src/main/java elink-ems/src/main/resources elink-ems/WebContent --glob "*.java" --glob "*.jsp" --glob "*.xml"
rg -n "java\.sun\.com/xml/ns|/WEB-INF/tld|jakarta\.tags|web-app_[0-9]_[0-9]\.xsd" elink-ems/WebContent --glob "*.jsp" --glob "*.xml" --glob "*.tld"
.\gradlew.bat :elink-ems:dependencies --configuration runtimeClasspath --console=plain
```

다음 패키지는 검색 결과에 남아도 자동 오류로 판단하지 않습니다.

```text
javax.sql
javax.naming
javax.xml.parsers
javax.xml.xpath
javax.management
javax.cache
javax.transaction.xa
```

### 8.2 Gradle 기준선 정리

`elink-ems/build.gradle`은 다음 기준을 만족해야 합니다.

| 점검 항목 | 기준 |
|---|---|
| Spring Framework | 모든 Spring Framework 모듈을 동일 6.2.x patch line으로 맞춥니다 |
| Servlet API | `jakarta.servlet-api:6.0.0`을 `compileOnly`로 둡니다 |
| JSTL | API와 runtime 구현체를 모두 둡니다 |
| JPA API | QueryDSL annotation processor classpath에 `jakarta.persistence-api:3.1.0`을 포함합니다 |
| Annotation API | QueryDSL annotation processor classpath에 `jakarta.annotation-api`를 포함합니다 |
| Hibernate | `hibernate-core` 6.x를 사용하고 `hibernate-entitymanager`는 사용하지 않습니다 |
| Ehcache | `org.ehcache:ehcache:*:jakarta` classifier를 사용합니다 |
| Legacy `javax` API | `javax.cache-api`처럼 실제 패키지명이 유지되는 경우만 남깁니다 |

QueryDSL과 MapStruct는 annotation processor classpath가 틀리면 실제 원인과 다른 Mapper 오류가 발생할 수 있습니다. 예를 들어 MapStruct가 Entity 타입을 읽지 못하면 `No implementation was created for ... Mapper` 형태로 보일 수 있으나, 실제 원인은 JPA annotation processor 또는 Entity compile 실패일 수 있습니다.

### 8.3 Java 소스 import 전환

EMS 소스는 업무 로직을 바꾸지 않고 API import를 먼저 전환합니다.

| 변경 전 | 변경 후 |
|---|---|
| `javax.servlet.http.HttpServletRequest` | `jakarta.servlet.http.HttpServletRequest` |
| `javax.servlet.http.HttpServletResponse` | `jakarta.servlet.http.HttpServletResponse` |
| `javax.servlet.Filter` | `jakarta.servlet.Filter` |
| `javax.persistence.Entity` | `jakarta.persistence.Entity` |
| `javax.persistence.PersistenceContext` | `jakarta.persistence.PersistenceContext` |
| `javax.validation.Valid` | `jakarta.validation.Valid` |
| `javax.annotation.PostConstruct` | `jakarta.annotation.PostConstruct` |
| `javax.xml.bind.annotation.XmlRootElement` | `jakarta.xml.bind.annotation.XmlRootElement` |

전환 후 다음 명령으로 남아 있는 전환 대상 import를 확인합니다.

```powershell
rg -n "import javax\.(servlet|persistence|annotation|validation|xml\.bind)" elink-ems/src/main/java elink-ems/WebContent
```

EMS JSP 중 `javax.persistence.criteria.CriteriaBuilder`처럼 JSP scriptlet에서 JPA API를 직접 import하는 파일은 `jakarta.persistence.criteria.CriteriaBuilder`로 바꿉니다. 반면 JSP에서 `javax.sql.DataSource`, `javax.naming.InitialContext`, `javax.xml.parsers.DocumentBuilderFactory`를 import하는 경우는 유지합니다.

### 8.4 `web.xml` 전환

EMS의 `web.xml`은 Servlet 6.0 descriptor 기준으로 유지합니다.

```xml
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
   xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
   version="6.0">
```

다음 항목을 확인합니다.

| 항목 | 확인 기준 |
|---|---|
| Listener | `org.springframework.web.context.ContextLoaderListener`가 Spring 6 classpath에서 로딩되는지 확인 |
| DispatcherServlet | Spring MVC 6 기준으로 servlet init-param과 servlet mapping 유지 |
| Filter | Filter 구현 클래스가 `jakarta.servlet.Filter`를 구현하는지 확인 |
| Encoding Filter | `CharacterEncodingFilter` bean/init-param 동작 확인 |
| Error Page | JSP error page가 Jakarta JSP로 컴파일되는지 확인 |

### 8.5 JSP/JSTL 전환

EMS는 JSP 수가 많고 화면 대부분이 JSTL을 사용하므로 JSP 전환을 독립 단계로 수행합니다.

| 기존 유형 | Jakarta 기준 |
|---|---|
| `http://java.sun.com/jsp/jstl/core` | `jakarta.tags.core` |
| `http://java.sun.com/jsp/jstl/functions` | `jakarta.tags.functions` |
| `/WEB-INF/tld/c.tld` | EMS에서는 사용하지 않는 방향을 원칙으로 합니다 |
| scriptlet `javax.servlet.*` | `jakarta.servlet.*` |
| scriptlet `javax.persistence.*` | `jakarta.persistence.*` |
| scriptlet `javax.sql.*` | 유지 |
| scriptlet `javax.naming.*` | 유지 |

JSP 수정 후 다음 명령으로 taglib 상태를 확인합니다.

```powershell
rg -n "java\.sun\.com/jsp/jstl|/WEB-INF/tld|javax\.servlet|javax\.persistence" elink-ems/WebContent --glob "*.jsp" --glob "*.tag" --glob "*.tld"
```

JSP taglib 오류는 Java compile에서 잡히지 않습니다. 반드시 Tomcat 기동 후 주요 화면 접근으로 JSP compile을 확인합니다.

### 8.6 Spring XML과 JPA 설정 확인

EMS는 Spring Java Config가 아니라 XML 설정 비중이 큽니다. 따라서 Java import 전환 후에도 Spring XML bean 생성 단계에서 실패할 수 있습니다.

| 설정 파일 | 확인 내용 |
|---|---|
| `applicationContext.xml` | root context 로딩, lifecycle bean, datasource import |
| `applicationContext-jpa.xml` | `LocalContainerEntityManagerFactoryBean`, JPA property, package scan |
| `applicationContext-datasource-*.xml` | JNDI lookup name, driver, transaction manager |
| `applicationContext-schedule*.xml` | Quartz 2.x와 Spring 6 호환성 |
| `applicationContext-redis.xml` | Redis client와 Spring bean lifecycle |

Hibernate 6에서는 기존 Hibernate 5에서 허용되던 mapping 경고가 실제 오류로 바뀔 수 있습니다. 특히 다음을 확인합니다.

| 항목 | 확인 기준 |
|---|---|
| Entity annotation | `jakarta.persistence.*`만 사용 |
| `@Table` | Hibernate 6에서 제거/변경된 Hibernate-specific annotation 혼입 여부 확인 |
| ID/EmbeddedId | Q class 생성과 Repository generic type이 일치하는지 확인 |
| QueryDSL | generated source 삭제 후 재생성 가능해야 함 |
| Dialect | DB별 Hibernate 6 dialect 자동 감지 또는 명시 설정 확인 |

Hibernate 6 전환 시 SQL rewrite interceptor는 기존 Hibernate 5 `Interceptor#onPrepareStatement` 방식으로 유지하지 않습니다. `DynamicSchemaInterceptor`, `CompositeHibernateInterceptor`, rolling table interceptor 계열은 `StatementInspector#inspect(String sql)`로 전환하고, XML 또는 Java Config에서 `hibernate.session_factory.statement_inspector` 기준으로 연결합니다.

JPA schema generation property는 `javax.persistence.schema-generation.*`가 아니라 `jakarta.persistence.schema-generation.*`를 사용합니다. `applicationContext-jpa.xml`에 이전 key가 남아 있으면 Hibernate 6에서 의도한 DDL script/update 설정이 적용되지 않을 수 있습니다.

### 8.7 QueryDSL, Lombok, MapStruct 재생성

Entity import 변경 후 generated source를 그대로 두면 이전 Java EE 8 기준 Q class가 남을 수 있습니다. compile 전 generated source를 삭제하거나 clean build를 수행합니다.

```powershell
.\gradlew.bat :elink-ems:clean :elink-ems:build -x test --console=plain
```

MapStruct 오류가 발생하면 Mapper만 보지 말고 먼저 Entity compile 오류와 QueryDSL APT 오류를 확인합니다.

| 증상 | 우선 확인 |
|---|---|
| `No implementation was created for ...Mapper` | Mapper가 참조하는 Entity/DTO compile 오류 |
| `erroneous element ...Entity` | annotation processor classpath와 Entity import |
| Q class 누락 | `querydsl-apt:*:jakarta` classifier와 generated source 경로 |
| Lombok getter/setter 인식 실패 | `lombok-mapstruct-binding` processor 포함 여부 |
| QueryDSL 집계 타입 오류 | `sum()`을 `sumLong()` 등 타입 명시 메서드로 변경 |
| 연관 경로 join 오류 | QueryDSL 6에서 실패하는 연관 경로 join은 명시 alias를 둔 직접 join으로 변경 |

### 8.8 Cache, JAXB, Validation

EMS의 cache 구성은 `javax.cache-api`와 `org.ehcache:ehcache:*:jakarta` 조합을 사용합니다. 여기서 `javax.cache`는 Java EE 8 잔재가 아니라 JCache API의 실제 패키지명입니다. 일괄 치환하면 안 됩니다.

Ehcache 2 기반 설정은 단순 dependency 교체로 끝나지 않습니다. EMS에서는 Spring cache manager와 Hibernate 2차 cache 연결부를 JCache 기준으로 바꿔야 합니다.

| 변경 대상 | TOBE 기준 |
|---|---|
| Spring cache manager | `org.springframework.cache.jcache.JCacheCacheManager` 사용 |
| JCache manager bean | `@Bean("jCacheManager") javax.cache.CacheManager`를 생성하고 `@Qualifier("jCacheManager")`로 주입 |
| Hibernate cache region factory | `org.hibernate.cache.ehcache.EhCacheRegionFactory` 대신 `org.hibernate.cache.jcache.internal.JCacheRegionFactory` |
| Hibernate property | `org.hibernate.cache.jcache.ConfigSettings.CACHE_MANAGER`에 `jCacheManager` 전달 |
| 제거 설정 | `net.sf.ehcache.configurationResourceName` 제거 |
| 확인 파일 | `JCacheConfiguration`, `EhcacheCacheCleanerImpl`, `EMSTenantConfiguration`, `MultitenantConfiguration`, `RollingConfiguration` |

Ehcache 2 RMI replication은 Ehcache 3에서 그대로 지원되지 않습니다. EMS에서 cache 동기화가 필요한 경우 `ehcache.xml` 태그명만 바꾸는 수준으로 처리하지 말고, Ehcache 3 clustered 구성 또는 별도 동기화 설계를 분리해서 판단합니다.

Validation은 `jakarta.validation`으로 전환하고 Hibernate Validator 8.x를 사용합니다. Controller request validation, Entity validation, custom validator가 있는 경우 모두 compile과 런타임 bean 생성까지 확인합니다.

JAXB annotation은 Java 17 JDK에 포함되지 않습니다. JAXB API는 의존성으로 명시하고, 런타임 marshalling/unmarshalling이 필요한 경우 구현체 포함 여부를 별도로 확인합니다.

### 8.9 Tomcat `context.xml` 확인

Tomcat JNDI Resource의 `type="javax.sql.DataSource"`는 유지합니다. `javax.sql.DataSource`는 Java SE API이며 Jakarta 치환 대상이 아닙니다.

점검 대상은 다음과 같습니다.

| 항목 | 확인 기준 |
|---|---|
| `type` | `javax.sql.DataSource` 유지 |
| `driverClassName` | JDBC driver 버전과 Java 17 호환성 |
| `factory` | Tomcat 10.1에서 사용 가능한 factory class |
| `url` | DB별 접속 문자열 유지 |
| `validationQuery` | DB별 query 정상 수행 |
| JNDI name | Spring XML의 lookup name과 일치 |


## 9. 장애 유형별 조치

| 증상 | 원인 후보 | 조치 |
|---|---|---|
| `ClassNotFoundException: javax.servlet.*` | Java 소스, JSP, private jar가 Java EE 8 Servlet API 참조 | `jakarta.servlet.*` 전환 또는 jar 교체 |
| `ClassNotFoundException: javax.persistence.*` | Entity, JSP scriptlet, generated Q class 잔존 | import 전환 후 clean compile |
| `Unable to find taglib [jakarta.tags.core]` | JSTL runtime 누락 또는 잘못된 URI | `jakarta.servlet.jsp.jstl-api`와 GlassFish JSTL runtime 확인 |
| `No implementation was created for ...Mapper` | MapStruct 자체보다 Entity/QueryDSL compile 오류가 선행 | compile 로그 상단의 첫 오류 확인 |
| `BeanCreationException` at JPA | Hibernate 6 mapping, dialect, entity scan 오류 | Entity annotation, XML property, dialect 확인 |
| `NoSuchMethodError` | Spring/Hibernate/Jackson 등 버전 혼재 | dependency tree와 resolution alignment 확인 |
| `InaccessibleObjectException` | Java 17 module access 제한 | 해당 라이브러리용 `--add-opens` VM option 적용 |
| JSP에서 `javax.naming` 발견 | 오류가 아닐 수 있음 | JNDI API는 유지 대상인지 먼저 판단 |
| JSP에서 `javax.sql` 발견 | 오류가 아님 | DataSource는 유지 대상 |
| `javax.cache` 발견 | 오류가 아님 | JCache API는 패키지명이 `javax.cache` |
| 서버 기동 후 로그인 또는 화면 호출 400 | Spring MVC parameter name binding 실패 | 단순 method parameter에 `@RequestParam(name = "...")`를 명시 |
| Hibernate SQL rewrite가 동작하지 않음 | `onPrepareStatement` 기반 interceptor가 Hibernate 6에서 무시됨 | `StatementInspector#inspect` 구현과 `hibernate.session_factory.statement_inspector` 연결 확인 |
| QueryDSL 집계 compile 오류 | QueryDSL 6에서 `sum()` 타입 추론이 엄격해짐 | `sumLong()` 등 numeric type에 맞는 집계 메서드 사용 |
| PostgreSQL `text` 조회 시 CLOB 관련 오류 | JSON/TEXT 컬럼을 `@Lob`로 매핑 | `@Lob` 제거, text column definition 또는 PostgreSQL text dialect 처리 확인 |
| Quartz compile 오류 | `isConcurrentExectionDisallowed` 오기 메서드 사용 | `isConcurrentExecutionDisallowed()`로 변경 |
| Spring MVC interceptor compile 오류 | `HandlerInterceptorAdapter` 제거 | `HandlerInterceptor` 직접 구현 |


## 10. 참고 자료

| 자료 | URL |
|---|---|
| Jakarta EE Platform 10 | https://jakarta.ee/specifications/platform/10/ |
| Jakarta Servlet 6.0 | https://jakarta.ee/specifications/servlet/6.0/ |
| Jakarta Server Pages 3.1 | https://jakarta.ee/specifications/pages/3.1/ |
| Jakarta Standard Tag Library 3.0 | https://jakarta.ee/specifications/tags/3.0/ |
| Jakarta Persistence 3.1 | https://jakarta.ee/specifications/persistence/3.1/ |
| Apache Tomcat 10 Migration Guide | https://tomcat.apache.org/migration-10.html |
| Apache Tomcat 10.1 Documentation | https://tomcat.apache.org/tomcat-10.1-doc/ |
| Spring Framework 6 Overview | https://docs.spring.io/spring-framework/reference/overview.html |
| Hibernate ORM 6 Migration Guide | https://docs.hibernate.org/orm/6.0/migration-guide/ |
