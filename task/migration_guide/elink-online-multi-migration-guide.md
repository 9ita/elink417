# eLink/ONL Jakarta EE 10 Migration Guide

## 1. 문서 적용 범위

본 문서는 Java EE 8 기반 eLink/ONL 코드베이스를 Java 17, Spring Framework 6, Jakarta EE 10 Web Runtime 기준으로 전환하기 위한 작업 가이드입니다. 대상은 `elink-online-multi` 루트 WAR와 하위 모듈 `elink-online-common`, `elink-online-core`, `elink-online-core-jpa`, `elink-online-emsclient`, `elink-online-transformer`입니다.

ONL은 단일 WAR로 배포되지만 실제 작업 단위는 분리됩니다. JPA, 공통 인프라, Transformer, EMS 연동, Web/JSP 계층을 한 번에 수정하면 장애 원인 추적이 어려우므로 모듈별로 작업하고 검증합니다.

| 모듈 | 본 문서에서의 역할 |
|---|---|
| `elink-online-multi` | WAR, WebContent, JSP, `web.xml`, Spring root context, DispatcherServlet, 루트 의존성 조립 |
| `elink-online-common` | JMS/ActiveMQ/RabbitMQ, Adapter 공통, Session/Ignite/Ehcache RMI, Undertow, K8s, Security, Metrics, FileUpload |
| `elink-online-core` | 공통 유틸, logging, base service, core-jpa 참조, Logback custom layout |
| `elink-online-core-jpa` | Entity, Repository, Hibernate 6, Spring Data JPA, QueryDSL generated source |
| `elink-online-emsclient` | EMS 연동 client, Spring JDBC/context support, vendor jar compileOnly 참조 |
| `elink-online-transformer` | 메시지 변환, layout/transform rule, POI, JEP, QueryDSL/MapStruct, local cache |

## 2. Migration 기준선

| 영역 | 기준 |
|---|---|
| JDK | Java 17 |
| Build | Gradle Wrapper 사용 |
| Web Container | Tomcat 10.1 계열 |
| Web API | Jakarta Servlet API 6.0 compile 기준. root `web.xml`은 v4.17 실제 적용 기준 Servlet 5.0 descriptor |
| JSP | Jakarta Server Pages 3.1 |
| JSTL | Jakarta Tags 3.0 계열 |
| Spring | Spring Framework 6.2.x |
| Spring Security | Spring Security 6.5.x |
| Authorization Server | Spring Authorization Server 1.5.x |
| JPA | Jakarta Persistence 3.1 |
| ORM | Hibernate ORM 6.x |
| QueryDSL | Jakarta classifier 기반 APT |
| JMS | Jakarta Messaging API 기반. Tomcat은 JMS provider가 아니므로 ActiveMQ/RabbitMQ/WebSphere MQ provider를 별도 검증 |
| Cache | Ehcache 3 `jakarta` classifier, JCache API 유지 |

Spring Framework 6은 Java 17 이상과 Jakarta namespace를 전제로 합니다. 따라서 ONL에서 Spring 6을 사용하는 순간 Servlet, JPA, Validation, Transaction, JMS 등 Java EE 8 API를 계속 섞어 둘 수 없습니다. 다만 `javax.sql`, `javax.naming`, `javax.management`, `javax.transaction.xa`, `javax.cache`처럼 유지해야 하는 `javax`도 있으므로 일괄 치환은 금지합니다.

## 3. 모듈별 작업 순서

| 순서 | 모듈 | 이유 |
|---:|---|---|
| 1 | `elink-online-core-jpa` | Entity와 QueryDSL Q class가 하위 기반입니다 |
| 2 | `elink-online-core` | core-jpa를 참조하며 logging/base utility를 제공합니다 |
| 3 | `elink-online-transformer` | core를 참조하고 POI/JEP/transform rule을 제공합니다 |
| 4 | `elink-online-common` | transformer를 참조하고 JMS/Adapter/Session/Security 인프라를 제공합니다 |
| 5 | `elink-online-emsclient` | common을 참조하는 EMS 연동 client입니다 |
| 6 | `elink-online-multi` | WAR 조립, JSP, Servlet descriptor, Spring root context를 검증합니다 |

모듈별 compile은 다음 순서로 수행합니다.

```powershell
$env:JAVA_HOME='C:\Users\seonu\.jdks\ms-17.0.18'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :elink-online-multi:elink-online-core-jpa:compileJava --console=plain
.\gradlew.bat :elink-online-multi:elink-online-core:compileJava --console=plain
.\gradlew.bat :elink-online-multi:elink-online-transformer:compileJava --console=plain
.\gradlew.bat :elink-online-multi:elink-online-common:compileJava --console=plain
.\gradlew.bat :elink-online-multi:elink-online-emsclient:compileJava --console=plain
.\gradlew.bat :elink-online-multi:compileJava --console=plain
```

전체 compile 검증은 다음 명령으로 수행합니다.

```powershell
.\gradlew.bat :elink-online-multi:elink-online-core-jpa:compileJava :elink-online-multi:elink-online-core:compileJava :elink-online-multi:elink-online-transformer:compileJava :elink-online-multi:elink-online-common:compileJava :elink-online-multi:elink-online-emsclient:compileJava :elink-online-multi:compileJava --console=plain
```

## 4. `javax` 전환 판정표

ONL에서 `javax` 문자열이 남아 있다고 모두 오류는 아닙니다. 아래 표를 기준으로 전환합니다.

| 기존 패키지 | 처리 | 적용 모듈 |
|---|---|---|
| `javax.servlet.*` | `jakarta.servlet.*`로 전환 | root, common, JSP |
| `javax.persistence.*` | `jakarta.persistence.*`로 전환 | core-jpa, core, transformer, root, JSP |
| `javax.validation.*` | `jakarta.validation.*`로 전환 | core-jpa, root |
| `javax.annotation.*` | `jakarta.annotation.*`로 전환 | 전체 |
| `javax.jms.*` | `jakarta.jms.*`로 전환 | common, root JSP |
| `javax.resource.*` | 원칙적으로 `jakarta.resource.*` 전환. 단 vendor/JCA 라이브러리 호환성 확인 전에는 adapter 격리 | common |
| `javax.xml.bind.*` | `jakarta.xml.bind.*`로 전환 | JAXB 사용 코드 |
| `javax.sql.*` | 유지 | JSP, Spring JNDI, context.xml |
| `javax.naming.*` | 유지 | JSP, JMS lookup, JNDI datasource |
| `javax.management.*` | 유지 | JMX 화면 |
| `javax.xml.parsers.*` | 유지 | JSP/XML parser |
| `javax.xml.xpath.*` | 유지 | JSP/XML parser |
| `javax.transaction.xa.*` | 유지 | XAResource/Xid |
| `javax.cache.*` | 유지 | JCache API |

잔존 검사 명령은 다음과 같습니다.

```powershell
rg -n "javax\.(servlet|persistence|annotation|validation|jms|resource|xml\.bind)" elink-online-multi --glob "*.java" --glob "*.jsp" --glob "*.xml" --glob "*.tld"
```

검색 결과에서 `javax.sql`, `javax.naming`, `javax.management`, `javax.xml.parsers`, `javax.xml.xpath`, `javax.transaction.xa`, `javax.cache`는 자동 오류로 처리하지 않습니다.

## 5. `build.gradle` 변경 라이브러리 상세

이 장은 ONL 각 모듈 Gradle 의존성의 변경 전/변경 후 기준을 표기합니다. `변경 전`은 Java EE 8 기반 전환 전 Gradle 선언, `변경 후`는 본 가이드가 요구하는 최종 TOBE Gradle 선언입니다.

### 5.1 변경 전/후 표기 기준

| 구분 | 의미 |
|---|---|
| 변경 전 | Java EE 8 기반 전환 전 Gradle 선언 |
| 변경 후 | Jakarta EE 10 Migration 후 최종 TOBE Gradle 선언 |

### 5.2 루트 `elink-online-multi`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Spring 기준 | Java 8, Spring Framework `5.3.27`, Spring Security `4.2.13.RELEASE`, Spring OAuth2 `2.3.8.RELEASE` | Java 17, Spring Framework `6.2.18`, `springWebVersion = 6.2.18`, Spring module resolutionStrategy 추가 | WAR runtime에서 Java/Spring 기준선을 Jakarta EE 10/Tomcat 10.1에 맞추고 Spring patch version 혼재를 막습니다 |
| Annotation processing | MapStruct processor `1.5.5.Final`, QueryDSL APT `com.querydsl:querydsl-apt:5.0.0:jpa`, Persistence API `2.2.3`, Annotation API `1.3.5` | MapStruct `1.6.3`, OpenFeign QueryDSL `6.12` APT `:jakarta@jar`, Persistence API `3.1.0`, Annotation API `3.0.0`, codegen artifacts 추가 | Jakarta Entity/Q class 생성 실패를 방지합니다 |
| Project dependency | `project(':elink-online-core')`, `project(':elink-online-transformer')`, `project(':elink-online-common')`, `project(':elink-online-emsclient')` | `project(':elink-online-multi:...')` 경로로 변경 | 실제 Gradle multi-project 경로와 일치시킵니다 |
| Local JAR | `fileTree(dir: 'libs', include: ['*.jar'])` 전체 포함 | `jep-4.j18-md-1.0.jar`만 fileTree에서 제외 후 `files('libs/jep-4.j18-md-1.0.jar')`로 명시 | JEP는 미사용 정리 중 삭제되지 않도록 별도 classpath로 고정합니다 |
| 제거/범위 축소 | SQLite JDBC, `mina-filter-ssl`, `spring-security-jwt`, MariaDB driver, GELF logger 직접 선언 | root 직접 선언 제거. 필요한 MINA SSL은 common 경로, DB driver는 운영 profile 기준으로 관리 | root WAR에 직접 필요하지 않은 runtime 충돌 요소를 줄입니다 |
| Spring/AOP | `spring-webmvc:5.3.27` 중심 | `spring-webmvc`, `spring-orm`, `spring-aspects`, `spring-context-support`, `aspectjrt`, `aspectjweaver` | Spring XML/JPA/AOP runtime 구성을 WAR에서 보장합니다 |
| Web/Jakarta API | Servlet/JSP/JPA/JMS/JTA/JCA API 직접 선언 부족 | Servlet 6, JSP 3, Persistence 3.1, Annotation 3.0, JMS 3.1, Transaction 2.0, Resource 2.0 compileOnly | Tomcat 10.1과 JSP compile 기준 classpath를 명시합니다 |
| JSTL | 명시 runtime 없음 | `org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1` | `jakarta.tags.*` JSP taglib runtime을 제공합니다 |
| DB driver | PostgreSQL `42.2.23`, MariaDB `2.7.4`, Oracle `ojdbc8:19.3.0.0` | Oracle `ojdbc8/orai18n:19.3.0.0`, PostgreSQL runtime `42.7.10`, MariaDB root 직접 선언 제거 | 운영/개발 profile별 driver classpath를 명확히 합니다 |
| Logging | SLF4J `1.7.35`, ECS encoder, GELF logger | SLF4J `2.0.17`, ECS encoder 유지, GELF root 직접 선언 제거 | Spring 6 ecosystem과 SLF4J 2 기준으로 맞춥니다 |
| Cache | root 직접 cache 없음 | `org.ehcache:ehcache:3.10.8:jakarta` | root runtime에서 Ehcache 3 Jakarta artifact를 보장합니다 |
| Test/runtime | H2 `2.1.214`, JUnit Jupiter `5.8.1`, Spring Boot Test `2.6.15`, JUnit4 `4.4` | H2 `2.4.240`, JUnit Jupiter `5.14.4`, Spring Boot Test `3.5.14`, JUnit4 `4.13.2` | Java 17/Jakarta test runtime과 맞춥니다 |
| WAR packaging | 기본 WAR 조립 | core-jpa jar 내용을 `WEB-INF/classes`로 병합 | WAS 배포 시 JPA entity/resource classpath 누락을 방지합니다 |

### 5.3 `elink-online-common`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Spring/Runtime 기준 | Java 8, Spring `5.3.27`, Quartz `2.3.2`, Undertow `1.4.28.Final`, QueryDSL `5.0.0`, Hibernate 변수 `5.6.15.Final` | Java 17, Spring `6.2.18`, Quartz `2.5.2`, Undertow `2.3.24.Final`, QueryDSL `6.12`, Hibernate 변수 `6.6.42.Final` | common 하위 adapter/session/security runtime을 Java 17/Jakarta 기준으로 맞춥니다 |
| Annotation processing | MapStruct `1.5.5.Final`, QueryDSL APT `com.querydsl:querydsl-apt:5.0.0:jpa`, Persistence API `2.2.3`, Annotation API `1.3.5` | MapStruct `1.6.3`, OpenFeign QueryDSL `6.12` APT `:jakarta@jar`, Persistence API `3.1.0`, Annotation API `3.0.0`, codegen artifacts 추가 | Jakarta 기준 Q class와 mapper 생성을 보장합니다 |
| Project dependency | `api project(':elink-online-transformer')` | `api project(':elink-online-multi:elink-online-transformer')` | 실제 multi-project 경로와 일치시킵니다 |
| QueryDSL runtime | runtime 직접 선언 없음 | `querydsl-core:6.12` | common은 Q type/core 기능 중심이며 JPA query runtime은 core-jpa/root에서 관리합니다 |
| Local JAR | `compileOnly fileTree(dir: 'libs')` | `Egloan_aes-1.0.jar` 제외, `../libs` compileOnly 추가 | 사용 근거가 불명확한 금융 암호 jar는 자동 classpath에서 분리하고 공통 private jar는 상위 libs에서 참조합니다 |
| ActiveMQ | `activemq-console:5.14.5`, `activemq-spring:5.14.5` | `activemq-client`, `activemq-broker`, `activemq-pool`, `activemq-jms-pool` `6.2.5` | Jakarta JMS 3.x 기준 provider 조합으로 분리하고 console 의존을 제거합니다 |
| Messaging/Network | RabbitMQ `3.6.6`, Java-WebSocket `1.3.9`, HttpClient5/Core5 `5.1` | RabbitMQ `5.30.0`, Commons Net `3.13.0`, Java-WebSocket `1.6.0`, HttpClient5 `5.5.1` | 네트워크 계열 취약점과 Java 17 호환성을 반영합니다 |
| Pool/Rate limit/Resilience | bucket4j-jcache `6.0.2`, Resilience4j `1.7.1`, Micrometer `1.5.17`, Prometheus registry | HikariCP `5.1.0`, bucket4j-core `6.0.2`, Resilience4j `2.4.0`, Micrometer `1.15.11`, Prometheus simpleclient registry | JCache 의존을 줄이고 기존 import package와 Prometheus exporter 호환성을 유지합니다 |
| Upload/SNMP/JWT/JSONPath | Commons FileUpload `1.5`, SNMP4J `1.9.1f`, Nimbus `9.24.3`, JSONPath `2.8.0` | FileUpload2 Jakarta Servlet5 M5, SNMP4J `1.10.1`, Nimbus `9.48`, JSONPath `2.10.0` | Servlet/Jakarta 호환성과 취약점 보정을 반영합니다 |
| XNIO/Ignite/K8s | Ignite `2.14.0`, K8s client `18.0.1`, XNIO 직접 선언 없음 | XNIO API `3.8.17.Final`, `xnio-nio` runtimeOnly, Ignite `2.18.0`, K8s client `26.0.0` | Undertow runtime provider와 Kubernetes/Ignite discovery API를 분리합니다 |
| Spring/Security | `spring-web`, `spring-jms`, legacy `spring-security-oauth2:2.3.8.RELEASE` | `spring-web`, `spring-jms`, `spring-jdbc`, `spring-context-support`, Spring Security `6.5.10`, Authorization Server `1.5.7` | legacy OAuth stack을 Spring Security 6 + Authorization Server 기준으로 전환합니다 |
| Java EE API | Servlet `3.1.0`, JSP `2.3.3`, JMS `2.0.1`, Resource `1.7` | Servlet 6, JSP 3, Persistence 3.1, Annotation 3.0, JMS 3.1, Transaction 2.0 compileOnly. Resource는 `javax.resource-api:1.7` 유지 | Jakarta API로 전환하되 vendor JCA/WebT/JTmax 호환 영역은 유지합니다 |
| Logging/Groovy/Jackson | SLF4J `1.7.35`, Groovy `3.0.18`, Jackson XML compileOnly `2.13.1` | SLF4J `2.0.17`, Groovy `3.0.25`, Jackson databind compileOnly `2.21.3` | Spring 6/SLF4J 2 기준과 JSON 처리 경로를 맞춥니다 |
| Test scope | H2 `2.1.214`, JUnit `5.8.1`, Boot Test `2.6.15`, JUnit4 `4.4` | H2 `2.4.240`, JUnit `5.14.4`, Boot Test `3.5.14`, JUnit4 `4.13.2` | Java 17/Jakarta test runtime과 맞춥니다 |
| Exclude/packaging | Geronimo JTA exclude, MINA class jar update task | Geronimo JTA와 `xml-apis` exclude, custom MINA jar target 정리 | legacy XML/JTA transitive 충돌을 줄이고 내부 MINA jar 산출물을 명확히 합니다 |

### 5.4 `elink-online-core`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Spring 기준 | Java 8, Spring `5.3.27`, QueryDSL `5.0.0`, Hibernate 변수 `5.6.15.Final` | Java 17, Spring `6.2.18`, QueryDSL `6.12`, Hibernate 변수 `6.6.42.Final` | core utility와 logging 계층을 상위 모듈 기준선에 맞춥니다 |
| Annotation processing | MapStruct `1.5.5.Final`, QueryDSL APT `com.querydsl:querydsl-apt:5.0.0:jpa` | MapStruct `1.6.3`, OpenFeign QueryDSL APT `:jakarta@jar`, codegen artifacts 추가 | 상위 모듈과 processor classpath를 통일합니다 |
| Project dependency | `api project(':elink-online-core-jpa')` | `api project(':elink-online-multi:elink-online-core-jpa')` | 실제 multi-project 경로와 일치시킵니다 |
| Private JAR | 직접 선언 없음 | `compileOnly fileTree(dir: '../libs')` | core compile 시 상위 private jar 참조가 필요한 경로를 보강합니다 |
| Spring support | `spring-context-support:5.3.27` | `spring-context-support:6.2.18` | core utility에서 Spring support classpath를 명시합니다 |
| Commons | `commons-lang3:3.9`, `commons-io:2.11.0`, `commons-beanutils:1.6.1` | `commons-lang3:3.20.0`, `commons-io:2.22.0`, `commons-beanutils:1.11.0` | utility 계열 취약점과 버전 정합성을 맞춥니다 |
| RabbitMQ | `amqp-client:3.6.6` | 제거 | RabbitMQ 사용은 common의 receiver/adapter 경로에서 관리합니다 |
| Logging | Logback `1.2.10`, Sentry Logback `1.7.30`, ECS encoder | Logback `1.5.32`, Sentry Logback `1.7.30`, ECS encoder 유지 | custom layout API와 runtime logging을 확인해야 합니다 |
| Interceptor API | `jakarta.interceptor-api:2.1.0` | 제거 | core 직접 사용 근거가 없습니다 |
| Test scope | H2 `2.1.214`, JUnit `5.8.1`, Boot Test `2.6.15` | H2 `2.4.240`, JUnit `5.14.4`, Boot Test `3.5.14` | Java 17/Jakarta test runtime과 맞춥니다 |

### 5.5 `elink-online-core-jpa`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Spring 기준 | Java 8, Spring `5.3.27`, QueryDSL `5.0.0`, Hibernate `5.6.15.Final` | Java 17, Spring `6.2.18`, QueryDSL `6.12`, Hibernate `6.6.42.Final` | JPA 모듈을 Jakarta Persistence 3.x와 Hibernate 6 기준으로 전환합니다 |
| Resource 처리 | `META-INF/persistence.xml` exclusion 없음 | `processResources`에서 `META-INF/persistence.xml` 제외 | legacy persistence descriptor가 Jakarta runtime과 충돌하지 않도록 제외합니다 |
| QueryDSL/MapStruct | `com.querydsl:querydsl-jpa:5.0.0`, `querydsl-apt:5.0.0`, MapStruct `1.5.5.Final`, Lombok `1.18.28`를 api/processor에 혼재 | OpenFeign `querydsl-jpa:6.12`, MapStruct/Lombok compileOnly, APT `:jakarta@jar` | compile/runtime classpath를 분리하고 Jakarta APT를 사용합니다 |
| common-data | Maven `com.eactive.elink.common:elink-common-data:4.5.5` | local `../libs/elink-common-data-4.5.17.jar` | legacy Maven artifact의 Hibernate 5/`javax.persistence` 유입을 차단합니다 |
| Spring Data JPA | `2.7.12` | `3.5.9` | Jakarta Persistence Repository 기준으로 전환합니다 |
| Hibernate | `org.hibernate:hibernate-core`, `hibernate-entitymanager`, `hibernate-ehcache`, `hibernate-validator:5.4.3.Final`, `hibernate-envers` | `org.hibernate.orm:hibernate-core:6.6.42.Final`, `org.hibernate.orm:hibernate-envers:6.6.42.Final`; entitymanager/ehcache/validator 제거 | Hibernate 6 정식 좌표와 JPA 3.x 기준으로 정리합니다 |
| Jakarta API | transitive 중심 | `jakarta.persistence-api:3.1.0`, `jakarta.annotation-api:3.0.0`, `jakarta.transaction-api:2.0.1` compileOnly | Entity compile 기준 API를 명시합니다 |
| 제거 항목 | `spring-data-envers:2.7.12`, `spring-aspects:5.3.27` | 제거 및 Spring/Hibernate 5 좌표 exclude | 사용 근거가 없는 audit repository/weaving 의존과 legacy transitive를 제외합니다 |
| Commons/Test | Commons Lang `3.9`, H2 `2.1.214`, JUnit `5.8.1`, platform launcher `1.8.2`, Boot Test `2.6.15` | Commons Lang `3.20.0`, H2 `2.4.240`, JUnit `5.14.4`, platform launcher `1.14.4`, Boot Test `3.5.14` | Java 17/Jakarta test runtime과 맞춥니다 |

### 5.6 `elink-online-emsclient`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Spring 기준 | Java 8, Spring `5.3.27` | Java 17, Spring `6.2.18` | common/root와 patch level을 맞춥니다 |
| Project dependency | `api project(':elink-online-common')` | `implementation project(':elink-online-multi:elink-online-common')` | 실제 multi-project 경로와 일치시키고 외부 노출 범위를 줄입니다 |
| Private JAR | `compileOnly fileTree(dir: 'libs')` | `compileOnly fileTree(dir: '../libs')` | EMS client가 상위 ONL private jar 기준을 사용하도록 정리합니다 |
| Spring JDBC/support | 직접 선언 없음 | `spring-jdbc`, `spring-context-support` api 추가 | EMS 연동 client의 JDBC/context support classpath를 명시합니다 |
| Test scope | JUnit Jupiter `5.8.1` | JUnit Jupiter `5.14.4` | Java 17 test runtime과 맞춥니다 |

### 5.7 `elink-online-transformer`

| 분류 | 변경 전 Gradle 선언 | 변경 후 TOBE Gradle 선언 | 작업 이유 및 확인 포인트 |
|---|---|---|---|
| Java/Codegen 기준 | Java 8, Spring 변수 `5.3.27`, QueryDSL `5.0.0`, Hibernate 변수 `5.6.15.Final` | Java 17, QueryDSL `6.12`, 미사용 Spring/Hibernate 변수 제거 | transformer compile 기준을 Java 17과 상위 codegen 기준에 맞춥니다 |
| Resource 처리 | `META-INF/persistence.xml` exclusion 없음 | `processResources`에서 `META-INF/persistence.xml` 제외 | transformer jar에 legacy persistence descriptor가 섞이지 않도록 제외합니다 |
| Annotation processing | MapStruct `1.5.5.Final`, QueryDSL APT `com.querydsl:querydsl-apt:5.0.0:jpa`, Persistence API `2.2.3`, Annotation API `1.3.5` | MapStruct `1.6.3`, OpenFeign QueryDSL APT `:jakarta@jar`, Persistence API `3.1.0`, Annotation API `3.0.0`, codegen artifacts 추가 | 상위 모듈과 processor classpath를 통일합니다 |
| Project dependency | `api project(':elink-online-core')` | `api project(':elink-online-multi:elink-online-core')` | 실제 multi-project 경로와 일치시킵니다 |
| JEP local jar | `fileTree(dir: 'libs')`, test `fileTree(dir: 'libs')`에 암묵 포함 | `jep-4.j18-md-1.0.jar`를 fileTree에서 제외하고 `compileOnlyApi`와 test `files()`로 명시 | JEP는 삭제 금지 대상이므로 classpath를 명확히 합니다 |
| Excel/XML | `poi-excelant:3.9`, Xalan `2.6.0` compileOnly | `poi:5.5.1`, dom4j `2.1.4` 추가, Xalan 제거 | Excel API 변경과 XML parser 정리를 반영합니다 |
| Local cache | 없음 | `org.ehcache:ehcache:3.10.8:jakarta` | transformer local cache 사용 경로를 명시합니다 |
| Pool/Codec/Jackson | Commons Pool2 `2.11.1`, Codec `1.15`, Jackson XML compileOnly/test `2.13.1` | Commons Pool2 `2.13.1`, Codec `1.22.0`, Jackson Databind compileOnly `2.21.3`, Jackson XML test `2.21.3` | runtime/test JSON 및 utility 버전을 상향합니다 |
| Test scope | JUnit `5.8.1`, H2 `2.1.214`, Boot Test `2.6.15`, Platform `1.8.2`, JUnit4 `4.4`, PostgreSQL `42.6.0`, HikariCP `3.4.5` | JUnit `5.14.4`, H2 `2.4.240`, Boot Test `3.5.14`, Platform `1.14.4`, JUnit4 `4.13.2`, PostgreSQL `42.7.10`, HikariCP `5.1.0` | Java 17/Jakarta test runtime과 맞춥니다 |

### 5.8 최종 TOBE `build.gradle` 전문

아래 내용은 현재 최종 TOBE `build.gradle` 전문입니다. 문서의 변경 후 판단은 이 코드 블록을 기준으로 합니다.
#### 5.8.1 `elink-online-multi/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'eclipse-wtp'
	id 'idea'
	id 'groovy'
	id 'war'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
}

group 'com.eactvie'
version '4.5'

def springVersion = "6.2.18"
def springWebVersion = "6.2.18"
def queryDslVersion = "6.12"
def forcedSpringModules = [
	'spring-aop',
	'spring-aspects',
	'spring-beans',
	'spring-context',
	'spring-context-support',
	'spring-core',
	'spring-expression',
	'spring-jcl',
	'spring-jdbc',
	'spring-jms',
	'spring-messaging',
	'spring-orm',
	'spring-tx',
	'spring-web',
	'spring-webmvc'
]

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"
def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
	mavenCentral()
}

allprojects {
	configurations.configureEach {
		resolutionStrategy.eachDependency { details ->
			if (details.requested.group == 'org.springframework' && forcedSpringModules.contains(details.requested.name)) {
				def targetVersion = details.requested.name == 'spring-web' ? springWebVersion : springVersion
				details.useVersion(targetVersion)
				details.because('JEUS runtime must not mix Spring Framework patch versions')
			}
		}
	}
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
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

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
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
	compileOnly "org.projectlombok:lombok:1.18.28"
	compileOnly "org.mapstruct:mapstruct:1.6.3"

	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta@jar", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0", "io.github.openfeign.querydsl:querydsl-codegen-utils:${queryDslVersion}", "io.github.openfeign.querydsl:querydsl-codegen:${queryDslVersion}"

	implementation project(':elink-online-multi:elink-online-core')
	implementation project(':elink-online-multi:elink-online-transformer')
	implementation project(':elink-online-multi:elink-online-common')
	implementation project(':elink-online-multi:elink-online-emsclient')

	implementation fileTree(dir: 'libs', include: ['*.jar'], exclude: ['jep-4.j18-md-1.0.jar'])
	implementation files('libs/jep-4.j18-md-1.0.jar')

	implementation "org.springframework:spring-orm:${springVersion}"
	implementation "org.springframework:spring-aspects:${springVersion}"
	implementation "org.springframework:spring-context-support:${springVersion}"
	implementation 'org.aspectj:aspectjrt:1.9.25.1'
	runtimeOnly 'org.aspectj:aspectjweaver:1.9.25.1'

	implementation ('org.apache.mina:mina-integration-spring:1.0.10') {
		exclude group: 'org.apache.mina'
		exclude group: 'org.springframework'
	}

	implementation "org.springframework:spring-webmvc:${springVersion}"
	implementation 'org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1'		// 2.0.0 -> 3.0.1, 2026/04/17

	implementation "com.oracle.ojdbc:ojdbc8:19.3.0.0"
	implementation "com.oracle.ojdbc:orai18n:19.3.0.0"
	runtimeOnly 'org.postgresql:postgresql:42.7.10'

	compileOnly 'jakarta.servlet:jakarta.servlet-api:6.0.0'
	compileOnly 'jakarta.servlet.jsp:jakarta.servlet.jsp-api:3.0.0'
	compileOnly 'jakarta.persistence:jakarta.persistence-api:3.1.0'
	compileOnly 'jakarta.annotation:jakarta.annotation-api:3.0.0'
	compileOnly 'jakarta.jms:jakarta.jms-api:3.1.0'
	compileOnly 'jakarta.transaction:jakarta.transaction-api:2.0.1'
	compileOnly 'jakarta.resource:jakarta.resource-api:2.0.0'

	implementation 'org.slf4j:jcl-over-slf4j:2.0.17'			// 1.7.35 -> 2.0.17, 2026/04/17
	implementation 'org.slf4j:jul-to-slf4j:2.0.17'				// 1.7.35 -> 2.0.17, 2026/04/17
	implementation 'org.slf4j:log4j-over-slf4j:2.0.17'			// 1.7.35 -> 2.0.17, 2026/04/17
	implementation 'org.slf4j:slf4j-api:2.0.17'					// 1.7.35 -> 2.0.17, 2026/04/17
	implementation 'co.elastic.logging:logback-ecs-encoder:1.5.0'

	implementation 'net.sf.j8583:j8583:1.18.0'
	implementation 'org.ehcache:ehcache:3.10.8:jakarta'					// Ehcache 3 사용, 2026/03/26

	runtimeOnly 'com.h2database:h2:2.4.240'

	testRuntimeOnly 'com.h2database:h2:2.4.240'
	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
	testImplementation 'junit:junit:4.13.2'
}

project.webAppDirName = 'WebContent'

test {
	useJUnitPlatform()
}

configurations {
	all*.exclude group: 'org.codehaus.jackson'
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
	wtp {
		component {
			contextPath = '/'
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

war {
	archiveFileName = 'elink-online-4.5.war'
	dependsOn ':elink-online-multi:elink-online-core-jpa:jar'
	classpath = classpath.filter { !it.name.contains(':elink-online-multi:elink-online-core-jpa') }
	from({
		zipTree(project(':elink-online-multi:elink-online-core-jpa').tasks.named('jar').get().archiveFile.get().asFile)
	}) {
		into 'WEB-INF/classes'
		exclude 'META-INF/**'
		duplicatesStrategy = DuplicatesStrategy.EXCLUDE
	}
}
```
#### 5.8.2 `elink-online-common/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'maven-publish'
	id 'eclipse-wtp'
	id 'idea'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
}

group 'com.eactive'
version '4.5.1-SNAPSHOT'

def springVersion = "6.2.18"
def quartzVersion = "2.5.2"
def undertowVersion = "2.3.24.Final"
def queryDslVersion = "6.12"
def hibernateVersion = "6.6.42.Final"

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"
def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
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

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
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
	compileOnly "org.projectlombok:lombok:1.18.28"
	compileOnly "org.mapstruct:mapstruct:1.6.3"

	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta@jar", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0", "io.github.openfeign.querydsl:querydsl-codegen-utils:${queryDslVersion}", "io.github.openfeign.querydsl:querydsl-codegen:${queryDslVersion}"

	api "io.github.openfeign.querydsl:querydsl-core:${queryDslVersion}"
	api project(':elink-online-multi:elink-online-transformer')

	compileOnly fileTree(dir: 'libs', include: ['*.jar'], exclude: ['Egloan_aes-1.0.jar'])
	compileOnly fileTree(dir: '../libs', include: ['*.jar'])

	api "org.springframework:spring-jdbc:${springVersion}"
	api "org.springframework:spring-context-support:${springVersion}"

	api 'org.apache.activemq:activemq-client:6.2.5'
	api 'org.apache.activemq:activemq-broker:6.2.5'
	api 'org.apache.activemq:activemq-pool:6.2.5'
	api 'org.apache.activemq:activemq-jms-pool:6.2.5'
	api "com.rabbitmq:amqp-client:5.30.0"
	api "commons-net:commons-net:3.13.0"
	api 'org.apache.commons:commons-lang3:3.20.0'
	
	api 'backport-util-concurrent:backport-util-concurrent:3.0'

	api 'com.zaxxer:HikariCP:5.1.0'
	api 'com.github.vladimir-bukhtoyarov:bucket4j-core:6.0.2'
	api 'io.github.resilience4j:resilience4j-circuitbreaker:2.4.0'
	api 'io.github.resilience4j:resilience4j-micrometer:2.4.0'
	api 'io.micrometer:micrometer-core:1.15.11'
	api 'io.micrometer:micrometer-registry-prometheus-simpleclient:1.15.11'

	api ("org.apache.mina:mina-filter-ssl:1.0.10") {
		exclude module: 'mina-core'
	}
	api 'org.apache.commons:commons-fileupload2-jakarta-servlet5:2.0.0-M5'

	api ("org.snmp4j:snmp4j:1.10.1") {			// 1.9.1f -> 1.10.1, 2026/04/17
		exclude group: 'log4j'
	}
	api group: 'com.lmax', name: 'disruptor', version: '3.4.4'
	api group: 'commons-httpclient', name: 'commons-httpclient', version: '3.1'

	api 'com.jayway.jsonpath:json-path:2.10.0'
	api 'com.nimbusds:nimbus-jose-jwt:9.48'

	api "io.undertow:undertow-servlet:${undertowVersion}"
	api ('org.java-websocket:Java-WebSocket:1.6.0') {
		exclude group: 'org.slf4j', module: 'slf4j-api'
	}
	api 'javax.cache:cache-api:1.1.1'

	api 'org.jboss.xnio:xnio-api:3.8.17.Final'
	runtimeOnly 'org.jboss.xnio:xnio-nio:3.8.17.Final'

	api 'org.apache.ignite:ignite-slf4j:2.18.0'
	api 'org.apache.ignite:ignite-kubernetes:2.18.0'

	implementation ('io.kubernetes:client-java:26.0.0') {
		exclude group: 'org.slf4j', module: 'slf4j-api'
		exclude group: 'org.slf4j', module: 'logback-classic'
	}

	api "org.quartz-scheduler:quartz:${quartzVersion}"

	api group: 'commons-cli', name: 'commons-cli', version: '1.11.0'
	api "org.springframework:spring-web:${springVersion}"
	api "org.springframework:spring-jms:${springVersion}"

	api 'org.springframework.security:spring-security-config:6.5.10'
	api 'org.springframework.security:spring-security-core:6.5.10'
	api 'org.springframework.security:spring-security-web:6.5.10'
	api 'org.springframework.security:spring-security-oauth2-authorization-server:1.5.7'
	api 'org.springframework.security:spring-security-oauth2-jose:6.5.10'
	api 'org.springframework.security:spring-security-oauth2-resource-server:6.5.10'

	implementation 'org.codehaus.groovy:groovy:3.0.25'

	api 'org.slf4j:jcl-over-slf4j:2.0.17'			// 1.7.35 -> 2.0.17, 2026/04/17
	api 'org.slf4j:jul-to-slf4j:2.0.17'				// 1.7.35 -> 2.0.17, 2026/04/17
	api 'org.slf4j:log4j-over-slf4j:2.0.17'			// 1.7.35 -> 2.0.17, 2026/04/17
	api 'org.slf4j:slf4j-api:2.0.17'				// 1.7.35 -> 2.0.17, 2026/04/17

	api 'org.apache.httpcomponents.client5:httpclient5:5.5.1'

	compileOnly 'jakarta.servlet:jakarta.servlet-api:6.0.0'
	compileOnly group: 'jakarta.servlet.jsp', name: 'jakarta.servlet.jsp-api', version: '3.0.0'
	compileOnly 'jakarta.persistence:jakarta.persistence-api:3.1.0'
	compileOnly 'jakarta.annotation:jakarta.annotation-api:3.0.0'
	compileOnly 'jakarta.jms:jakarta.jms-api:3.1.0'
	compileOnly 'jakarta.transaction:jakarta.transaction-api:2.0.1'
	compileOnly 'javax.resource:javax.resource-api:1.7'

	compileOnly 'com.fasterxml.jackson.core:jackson-databind:2.21.3'				// 2.13.1 -> 2.21.3, 2026/05/13

	testRuntimeOnly 'com.h2database:h2:2.4.240'
	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
	testImplementation 'junit:junit:4.13.2'
}

test {
	useJUnitPlatform()
}

publishing {
	repositories {
		maven {
			name = 'eactiveRepository'
			def releasesRepoUrl = "${nexusUrl}/repository/maven-releases/"
			def snapshotsRepoUrl = "${nexusUrl}/repository/maven-snapshots/"
			url = version.endsWith('SNAPSHOT') ? snapshotsRepoUrl : releasesRepoUrl
			credentials(PasswordCredentials)
		}
	}

	publications {
		mavenJava(MavenPublication) {
			from components.java
			pom {
				description = "eLink common module"
				licenses {
					license {
						name = "Commercial License"
						url = "http://eactive.co.kr"
					}
				}
			}
		}
	}
}

task sourcesJar(type: Jar, dependsOn: classes) {
	archiveClassifier = 'sources'
	from sourceSets.main.allSource
}

artifacts {
	archives sourcesJar
}

configurations.all {
	exclude group: 'org.apache.geronimo.specs', module: 'geronimo-jta_1.0.1B_spec'
	exclude group: 'xml-apis', module: 'xml-apis'
	resolutionStrategy {
		cacheDynamicVersionsFor 10, 'minutes'
		cacheChangingModulesFor 0, 'seconds'
	}
}

jar {
	exclude 'org/apache/mina/**'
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

task mina {
	doLast {
		def baseDir = file('build/classes/java/main/org/apache/mina')
		def jarFile = file('libs/elink-min-acore-1.0.jar')

		if (!baseDir.exists()) {
			println "Directory ${baseDir} does not exist."
			return
		}

		fileTree(baseDir).include('**/*.class').each { file ->
			def parentDir = baseDir.parentFile.parentFile.parentFile
			def relativePath = file.absolutePath.replace(parentDir.absolutePath + File.separator, "")
			def command = "jar uvf ${jarFile} -C ${parentDir.absolutePath} ${relativePath}"
			println "Executing command: ${command}"
			def process = command.execute()
			process.waitFor()
			if (process.exitValue() != 0) {
				println "Error updating jar: ${process.err.text}"
			}
		}

		println "Jar file updated successfully"
	}
}
```
#### 5.8.3 `elink-online-core/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'maven-publish'
	id 'eclipse-wtp'
	id 'idea'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
}

group 'com.eactive'
version '4.5.1-SNAPSHOT'

def springVersion = "6.2.18"
def queryDslVersion = "6.12"
def hibernateVersion = "6.6.42.Final"

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"
def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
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

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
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
	compileOnly "org.projectlombok:lombok:1.18.28"
	compileOnly "org.mapstruct:mapstruct:1.6.3"

	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta@jar", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0", "io.github.openfeign.querydsl:querydsl-codegen-utils:${queryDslVersion}", "io.github.openfeign.querydsl:querydsl-codegen:${queryDslVersion}"

	api project(':elink-online-multi:elink-online-core-jpa')

	compileOnly fileTree(dir: '../libs', include: ['*.jar'])

	api "org.springframework:spring-context-support:${springVersion}"

	api group: 'org.apache.commons', name: 'commons-lang3', version: '3.20.0'
	api group: 'commons-io', name: 'commons-io', version: '2.22.0'
	api group: 'commons-beanutils', name: 'commons-beanutils', version: '1.11.0'

	api 'ch.qos.logback:logback-classic:1.5.32'
	api 'ch.qos.logback:logback-core:1.5.32'
	api 'io.sentry:sentry-logback:1.7.30'
	api 'co.elastic.logging:logback-ecs-encoder:1.5.0'

	compileOnly group: 'com.ibm.db2', name: 'jcc', version: '11.5.7.0'

	testRuntimeOnly 'com.h2database:h2:2.4.240'
	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
}

test {
	useJUnitPlatform()
}

publishing {
	repositories {
		maven {
			name = 'eactiveRepository'
			def releasesRepoUrl = "${nexusUrl}/repository/maven-releases/"
			def snapshotsRepoUrl = "${nexusUrl}/repository/maven-snapshots/"
			url = version.endsWith('SNAPSHOT') ? snapshotsRepoUrl : releasesRepoUrl
			credentials(PasswordCredentials)
		}
	}

	publications {
		mavenJava(MavenPublication) {
			from components.java
			pom {
				description = "eLink Core module"
				licenses {
					license {
						name = "Commercial License"
						url = "http://eactive.co.kr"
					}
				}
			}
		}
	}
}

task sourcesJar(type: Jar, dependsOn: classes) {
	archiveClassifier = 'sources'
	from sourceSets.main.allSource
}

artifacts {
	archives sourcesJar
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
#### 5.8.4 `elink-online-core-jpa/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'maven-publish'
	id 'eclipse-wtp'
	id 'idea'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
	id 'net.researchgate.release' version '3.0.2'
}

def springVersion = "6.2.18"
def queryDslVersion = "6.12"
def hibernateVersion = "6.6.42.Final"

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"
def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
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

compileJava {
	options.annotationProcessorGeneratedSourcesDirectory = project.file(generatedJavaDir)
}

compileTestJava {
	options.annotationProcessorGeneratedSourcesDirectory = project.file(generatedTestJavaDir)
}

tasks.named('processResources') {
	exclude 'META-INF/persistence.xml'
}

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
		'-Amapstruct.verbose=false'
	]
	aptOptions {
		processorArgs = [ 'querydsl.generatedAnnotationClass' : 'com.querydsl.core.annotations.Generated' ]
	}
}

dependencies {
	api "io.github.openfeign.querydsl:querydsl-jpa:${queryDslVersion}"
	compileOnly fileTree(dir: '../libs', include: ['*.jar'])
	compileOnly "org.mapstruct:mapstruct:1.6.3", "org.projectlombok:lombok:1.18.28"
	api files('../libs/elink-common-data-4.5.17.jar')

	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta@jar", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0", "io.github.openfeign.querydsl:querydsl-codegen-utils:${queryDslVersion}", "io.github.openfeign.querydsl:querydsl-codegen:${queryDslVersion}"

	// Legacy common-data pulls Hibernate 5.x / javax.persistence and breaks the Jakarta baseline.
	// Keep it disabled and use the local module sources instead.
	//	api ('com.eactive.elink.common:elink-common-data:4.5.5') {
	//		exclude group: 'org.hibernate', module: 'hibernate-validator'
	//		exclude group: 'com.querydsl'
	//	}

	api 'org.springframework.data:spring-data-jpa:3.5.9'

	api "org.hibernate.orm:hibernate-core:${hibernateVersion}"
	api "org.hibernate.orm:hibernate-envers:${hibernateVersion}"

	compileOnly 'jakarta.persistence:jakarta.persistence-api:3.1.0'
	compileOnly 'jakarta.annotation:jakarta.annotation-api:3.0.0'
	compileOnly 'jakarta.transaction:jakarta.transaction-api:2.0.1'

	api group: 'org.apache.commons', name: 'commons-lang3', version: '3.20.0'

	testRuntimeOnly 'com.h2database:h2:2.4.240'
	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher:1.14.4'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
}

test {
	useJUnitPlatform()
}

task sourcesJar(type: Jar, dependsOn: classes) {
	archiveClassifier = 'sources'
	from sourceSets.main.allSource
}

publishing {
	repositories {
		maven {
			name = 'eactiveRepository'
			def releasesRepoUrl = "${nexusUrl}/repository/maven-releases/"
			def snapshotsRepoUrl = "${nexusUrl}/repository/maven-snapshots/"
			url = version.endsWith('SNAPSHOT') ? snapshotsRepoUrl : releasesRepoUrl
			credentials(PasswordCredentials)
		}
	}

	publications {
		mavenJava(MavenPublication) {
			from components.java
			pom {
				description = "eLink Core JPA module"
				licenses {
					license {
						name = "Commercial License"
						url = "http://eactive.co.kr"
					}
				}
			}
		}
	}
}

configurations.all {
	exclude group: 'org.springframework', module: 'spring-aspects'
	exclude group: 'org.springframework', module: 'spring-context-support'
	exclude group: 'org.springframework', module: 'spring-jdbc'
	exclude group: 'org.springframework', module: 'spring-orm'
	exclude group: 'org.hibernate', module: 'hibernate-core'
	exclude group: 'org.hibernate', module: 'hibernate-envers'
	exclude group: 'org.hibernate', module: 'hibernate-entitymanager'
	exclude group: 'javax.persistence', module: 'javax.persistence-api'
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
#### 5.8.5 `elink-online-emsclient/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'maven-publish'
	id 'eclipse-wtp'
	id 'idea'
}

group 'com.eactive'
version '4.5.1-SNAPSHOT'

def springVersion = "6.2.18"

def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "${nexusUrl}/repository/maven-public/" }
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

compileJava {
	options.encoding = 'UTF-8'
}

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
}

dependencies {
	implementation project(':elink-online-multi:elink-online-common')

	compileOnly fileTree(dir: '../libs', include: ['*.jar'])

	api "org.springframework:spring-jdbc:${springVersion}"
	api "org.springframework:spring-context-support:${springVersion}"

	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
}

test {
	useJUnitPlatform()
}

publishing {
	repositories {
		maven {
			name = 'eactiveRepository'
			def releasesRepoUrl = "${nexusUrl}/repository/maven-releases/"
			def snapshotsRepoUrl = "${nexusUrl}/repository/maven-snapshots/"
			url = version.endsWith('SNAPSHOT') ? snapshotsRepoUrl : releasesRepoUrl
			credentials(PasswordCredentials)
		}
	}

	publications {
		mavenJava(MavenPublication) {
			from components.java
			pom {
				description = "eLink EMS Client module"
				licenses {
					license {
						name = "Commercial License"
						url = "http://eactive.co.kr"
					}
				}
			}
		}
	}
}

task sourcesJar(type: Jar, dependsOn: classes) {
	archiveClassifier = 'sources'
	from sourceSets.main.allSource
}

artifacts {
	archives sourcesJar
}

configurations.all {
	resolutionStrategy {
		cacheDynamicVersionsFor 10, 'minutes'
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

eclipse {
	synchronizationTasks settingEclipseEncoding
}
```
#### 5.8.6 `elink-online-transformer/build.gradle`

```groovy
plugins {
	id 'java-library'
	id 'maven-publish'
	id 'eclipse-wtp'
	id 'idea'
	id 'com.diffplug.eclipse.apt' version '3.41.1'
}

group 'com.eactive'
version '4.5.1-SNAPSHOT'

def queryDslVersion = "6.12"

def generatedJavaDir = "$buildDir/generated/java"
def generatedTestJavaDir = "$buildDir/generated-test/java"
def nexusUrl = "https://nexus.eactive.synology.me:8090"

repositories {
	maven { url "https://nexus.eactive.synology.me:8090/repository/maven-public/" }
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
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

tasks.withType(JavaCompile) {
	options.encoding = 'UTF-8'
	options.compilerArgs += [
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

tasks.named('processResources') {
	exclude 'META-INF/persistence.xml'
}

dependencies {
	compileOnly "org.projectlombok:lombok:1.18.28"
	compileOnly "org.mapstruct:mapstruct:1.6.3"

	annotationProcessor "org.projectlombok:lombok:1.18.28", "org.projectlombok:lombok-mapstruct-binding:0.2.0", "org.mapstruct:mapstruct-processor:1.6.3"
	annotationProcessor "io.github.openfeign.querydsl:querydsl-apt:${queryDslVersion}:jakarta@jar", "jakarta.persistence:jakarta.persistence-api:3.1.0", "jakarta.annotation:jakarta.annotation-api:3.0.0", "io.github.openfeign.querydsl:querydsl-codegen-utils:${queryDslVersion}", "io.github.openfeign.querydsl:querydsl-codegen:${queryDslVersion}"

	api project(':elink-online-multi:elink-online-core')

	compileOnly fileTree(dir: 'libs', include: ['*.jar'], exclude: ['jep-4.j18-md-1.0.jar'])
	compileOnly fileTree(dir: '../libs', include: ['*.jar'], exclude: ['jep-4.j18-md-1.0.jar'])
	compileOnlyApi files('libs/jep-4.j18-md-1.0.jar')

	api 'commons-collections:commons-collections:3.2.2'
	api ('org.dom4j:dom4j:2.1.4'){
		exclude group: 'jaxen', module: 'jaxen'
	}
	api 'org.apache.poi:poi:5.5.1'

	api 'org.ehcache:ehcache:3.10.8:jakarta'	// 로컬캐시에 대한 ehcache3 직접 사용, 2026/04/01

	api 'org.apache.commons:commons-pool2:2.13.1'
	api 'commons-codec:commons-codec:1.22.0'

	compileOnly 'com.fasterxml.jackson.core:jackson-databind:2.21.3'				// 2.13.1 -> 2.21.3, 2026/05/13

	//	compileOnly group: 'xalan', name: 'xalan', version: '2.6.0'
	api 'net.sf.j8583:j8583:1.18.0'

	testImplementation 'org.junit.jupiter:junit-jupiter-api:5.14.4'
	testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.14.4'
	testRuntimeOnly 'com.h2database:h2:2.4.240'
	testImplementation 'org.springframework.boot:spring-boot-starter-test:3.5.14'
	testImplementation 'org.junit.platform:junit-platform-suite-api:1.14.4'
	testImplementation 'org.junit.platform:junit-platform-launcher:1.14.4'

	testImplementation fileTree(dir: 'libs', include: ['*.jar'], exclude: ['jep-4.j18-md-1.0.jar'])
	testImplementation fileTree(dir: '../libs', include: ['*.jar'], exclude: ['jep-4.j18-md-1.0.jar'])
	testImplementation files('libs/jep-4.j18-md-1.0.jar')
	testImplementation group: 'com.fasterxml.jackson.dataformat', name: 'jackson-dataformat-xml', version: '2.21.3'
	testImplementation 'junit:junit:4.13.2'
	testImplementation 'org.postgresql:postgresql:42.7.10'
	testImplementation 'com.zaxxer:HikariCP:5.1.0'
}

test {
	useJUnitPlatform()
}

publishing {
	repositories {
		maven {
			name = 'eactiveRepository'
			def releasesRepoUrl = "${nexusUrl}/repository/maven-releases/"
			def snapshotsRepoUrl = "${nexusUrl}/repository/maven-snapshots/"
			url = version.endsWith('SNAPSHOT') ? snapshotsRepoUrl : releasesRepoUrl
			credentials(PasswordCredentials)
		}
	}

	publications {
		mavenJava(MavenPublication) {
			from components.java
			pom {
				description = "eLink Transformer module"
				licenses {
					license {
						name = "Commercial License"
						url = "http://eactive.co.kr"
					}
				}
			}
		}
	}
}

task sourcesJar(type: Jar, dependsOn: classes) {
	archiveClassifier = 'sources'
	from sourceSets.main.allSource
}

artifacts {
	archives sourcesJar
}

configurations.all {
	resolutionStrategy {
		cacheDynamicVersionsFor 10, 'minutes'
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
## 6. v4.17 미사용 라이브러리 진단 및 삭제 목록

미사용 라이브러리는 dependency-analysis 결과, Gradle 선언, Java/JSP/XML 검색, private jar 사용 근거를 교차 확인하여 판단합니다. ONL은 XML과 JSP, ServiceLoader, private jar 의존이 많으므로 bytecode 분석만으로 삭제하지 않습니다.

### 6.1 삭제 적용 또는 범위 축소 목록

아래 표는 전환 전 ONL Gradle 선언에는 있었으나 최종 TOBE Gradle 선언에서 삭제되었거나 범위가 축소된 항목입니다.

| 모듈 | 분류 | 삭제/변경 대상 | 조치 | 근거 |
|---|---|---|---|---|
| root | Local JAR | `jep-4.j18-md-1.0.jar` fileTree 암묵 포함 | fileTree 제외 후 `files('libs/jep-4.j18-md-1.0.jar')` 명시 | JEP 삭제 방지 및 classpath 명확화 |
| root | Embedded DB | `org.xerial:sqlite-jdbc:3.39.2.1` | 삭제 | root WAR 직접 사용 근거 없음 |
| root | MINA SSL | `mina-filter-ssl:1.0.10` 직접 선언 | 삭제 | root 직접 사용 근거 없음. SSLFilter 사용은 common 경로에서 관리 |
| root | Legacy security | `spring-security-jwt:1.1.1.RELEASE` | 삭제 | Spring Security 6/OAuth2 Authorization Server 전환 기준과 충돌 가능 |
| root | DB driver | MariaDB `2.7.4`, PostgreSQL `42.2.23` implementation | MariaDB 제거, PostgreSQL `42.7.10` runtimeOnly | root runtime profile별 driver만 유지 |
| root | Logging | `org.graylog2:gelfj:1.1.16` | 삭제 | root 직접 사용 근거 없음. Logback/ECS encoder 경로 유지 |
| common | Local JAR | `Egloan_aes-1.0.jar` | fileTree 제외 | 직접 사용 근거 없음. 금융 암호 모듈 가능성이 있어 jar 자체 삭제는 별도 확인 |
| common | ActiveMQ console/spring | `activemq-console:5.14.5`, `activemq-spring:5.14.5` | client/broker/pool/jms-pool `6.2.5`로 분리 | 실제 사용 API 기준으로 transitive 의존 축소 |
| common | Bucket4j | `bucket4j-jcache:6.0.2` | `bucket4j-core:6.0.2`로 축소 | local bucket API 사용 기준. JCache 결합도 제거 |
| common | Resilience4j | `resilience4j-core:1.7.1` 직접 선언 | 삭제 | circuitbreaker/micrometer가 필요한 core 의존을 제공합니다 |
| common | Legacy upload | `commons-fileupload:1.5` | `commons-fileupload2-jakarta-servlet5:2.0.0-M5`로 교체 | Servlet/Jakarta upload API 기준 전환 |
| common | Legacy OAuth | `spring-security-oauth2:2.3.8.RELEASE` | Spring Security 6 + Authorization Server 1.5.7로 교체 | Spring 6에서 legacy OAuth stack 유지 불가 |
| common | Transitive 보정 | `snakeyaml:1.30`, direct `httpcore5:5.1` | 직접 선언 삭제 | 직접 사용 근거 없음. 필요한 항목은 상위 라이브러리 transitive와 SCA 기준으로 관리 |
| common | Java EE API | `javax.servlet-api`, `javax.servlet.jsp-api`, `javax.jms-api` | Jakarta Servlet/JSP/JMS API로 교체 | Tomcat 10.1/Jakarta runtime 기준 |
| common | Jackson XML compile | `jackson-dataformat-xml:2.13.1` compileOnly | main compileOnly 제거, `jackson-databind:2.21.3` compileOnly 사용 | main code 기준 JSON databind 경로만 필요 |
| core | RabbitMQ | `amqp-client:3.6.6` | 삭제 | RabbitMQ 사용은 common의 receiver/adapter 경로에서 관리 |
| core | Interceptor API | `jakarta.interceptor-api:2.1.0` | 삭제 | core 직접 사용 근거 없음 |
| core-jpa | Legacy common-data | Maven `com.eactive.elink.common:elink-common-data:4.5.5` | 비활성화 후 local `elink-common-data-4.5.17.jar` 사용 | legacy Maven artifact의 Hibernate 5/`javax.persistence` 유입 차단 |
| core-jpa | Hibernate legacy | `hibernate-entitymanager`, `hibernate-ehcache`, `hibernate-validator:5.4.3.Final` | 삭제 | Hibernate 6 정식 `org.hibernate.orm` 좌표 사용 |
| core-jpa | Envers Spring Data | `spring-data-envers:2.7.12` | 삭제 | `RevisionRepository`, `EnableEnversRepositories` 사용 근거 없음 |
| core-jpa | Spring Aspect | `spring-aspects:5.3.27` | 삭제 및 exclude | JPA 모듈 직접 weaving 설정 사용 근거 없음 |
| emsclient | Project API 노출 | `api project(':elink-online-common')` | `implementation project(':elink-online-multi:elink-online-common')` | EMS client 외부 API surface 축소 |
| transformer | Local JAR | `jep-4.j18-md-1.0.jar` fileTree 암묵 포함 | fileTree 제외 후 `compileOnlyApi`와 test `files()` 명시 | JEP 삭제 방지 및 classpath 명확화 |
| transformer | POI Excelant | `poi-excelant:3.9` | `poi:5.5.1`로 교체 | Excel 처리 API를 POI 5 기준으로 전환 |
| transformer | XML parser | `xalan:xalan:2.6.0` compileOnly | 삭제 | transformer compile 경로에서 직접 사용 근거 없음 |
| transformer | Jackson XML compile | `jackson-dataformat-xml:2.13.1` compileOnly | main compileOnly 제거, test `2.21.3` 유지 | main code는 databind compileOnly 중심, XML은 test 범위에서 검증 |

### 6.2 삭제 보류 또는 유지 목록

| 분류 | 라이브러리 | 처리 | 유지/보류 사유 |
|---|---|---|---|
| JEP | `jep-4.j18-md-1.0.jar` | 유지 | Transformer 관련 private dependency. cleanup 대상에서 제외 |
| JNDI/JDBC | `javax.sql`, `javax.naming` | 유지 | Java SE/JNDI API. Jakarta 치환 대상 아님 |
| XA | `javax.transaction.xa.*` | 유지 | Java SE XA API |
| JCA vendor API | `javax.resource:javax.resource-api:1.7` | common에서 유지 | WebT/JTmax 등 vendor adapter가 Jakarta Resource API를 지원하는지 확인 전까지 유지 |
| JCache | `javax.cache:cache-api` | common에서 유지 | Ignite/session/JCache 경로에서 사용 |
| Legacy HTTP | `commons-httpclient:3.1` | 유지 | API 대체가 필요한 별도 마이그레이션 과제 |
| SNMP | `snmp4j:1.10.1` | common 유지 | socket protocol SNMP 경로 사용 |
| MINA | `mina-filter-ssl`, custom MINA jar | common 유지 | socket adapter SSL 경로 사용 |
| Backport concurrent | `backport-util-concurrent` | 유지 | legacy MINA/adapter 경로 영향 가능 |
| Commons Collections 3 | `commons-collections:3.2.2` | transformer 유지 | legacy transformer/POI 주변 영향 확인 필요 |
| Private crypto jars | INISAFE, Xecure, TCSEED, SCP, XDSP 등 | 유지 | 공급사/업무 암호 경로. SCA 별도 등록 필요 |
| JEUS/Tmax jars | `jeus`, `webt`, `webtasync` | 유지 또는 배포 제외 판단 | Tomcat 기준 필요 여부를 운영 adapter별로 확인 |

## 7. 코드 변경사항 상세

이 장은 ONL 전환 시 실제 소스 또는 descriptor를 수정해야 하는 영역입니다. 각 항목은 적용 파일 fullpath, 변경 목적, TOBE 코드 형태를 함께 제시합니다. 모듈별 작업자는 본 장의 코드를 기준으로 각 모듈 작업 가이드의 검증 명령을 수행하십시오.

### 7.1 Root WAR Servlet descriptor와 Security filter 연결

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/WebContent/WEB-INF/web.xml` | Jakarta namespace descriptor 적용, Spring Security filter를 `authserver` servlet context에 연결 |
| `elink-online-multi/src/main/java/com/eactive/eai/authserver/config/AuthorizationServerConfig.java` | Authorization Server filter chain 구성 |
| `elink-online-multi/src/main/java/com/eactive/eai/authserver/config/WebSecurityConfig.java` | Spring Security 6 인증 manager/password encoder 구성 |
| `elink-online-multi/src/main/java/com/eactive/eai/authserver/config/OAuthTokenLoggingFilter.java` | Jakarta Servlet `Filter` 기반 token 발급 이력 로깅 |

```xml
<!-- elink-online-multi/WebContent/WEB-INF/web.xml -->
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_5_0.xsd"
    version="5.0">

    <filter>
        <filter-name>springSecurityFilterChain</filter-name>
        <filter-class>org.springframework.web.filter.DelegatingFilterProxy</filter-class>
        <init-param>
            <param-name>contextAttribute</param-name>
            <param-value>org.springframework.web.servlet.FrameworkServlet.CONTEXT.authserver</param-value>
        </init-param>
    </filter>
    <filter-mapping>
        <filter-name>springSecurityFilterChain</filter-name>
        <url-pattern>/*</url-pattern>
    </filter-mapping>
</web-app>
```

```java
// elink-online-multi/src/main/java/com/eactive/eai/authserver/config/AuthorizationServerConfig.java
@Bean
@Order(1)
public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
    OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
    http.exceptionHandling((exceptions) -> exceptions
            .defaultAuthenticationEntryPointFor(new BearerTokenAuthenticationEntryPoint(),
                    new AntPathRequestMatcher(TOKEN_ENDPOINT))
            .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                    new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
    http.addFilterBefore(new OAuthTokenLoggingFilter(), SecurityContextHolderFilter.class);
    http.csrf().disable();
    return http.build();
}
```

### 7.2 Authorization Server client model 전환

Legacy OAuth client 정보를 Spring Authorization Server의 `RegisteredClient`로 변환해야 합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/src/main/java/com/eactive/eai/authserver/config/AuthorizationServerConfig.java` | `RegisteredClientRepository`, `AuthorizationServerSettings`, `JWKSource` bean 구성 |
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/authserver/dao/ClientDAO.java` | DB entity를 `RegisteredClient`로 변환 |
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/authserver/service/OAuth2Manager.java` | client, API scope, API key cache lifecycle 유지 |
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/authserver/vo/ClientVO.java` | `RegisteredClient` 보관 필드 추가 |

```java
// elink-online-multi/src/main/java/com/eactive/eai/authserver/config/AuthorizationServerConfig.java
@Bean
public AuthorizationServerSettings authorizationServerSettings() {
    return AuthorizationServerSettings.builder()
            .tokenEndpoint(TOKEN_ENDPOINT)
            .authorizationEndpoint(AUTHORIZATION_ENDPOINT)
            .build();
}

@Bean
public RegisteredClientRepository registeredClientRepository() {
    return new RegisteredClientRepository() {
        @Override
        public RegisteredClient findByClientId(String clientId) {
            ClientVO vo = OAuth2Manager.getInstance().getClientDeatilsStore().get(clientId);
            return vo != null ? vo.getRegisteredClient() : null;
        }
    };
}
```

```java
// elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/authserver/dao/ClientDAO.java
RegisteredClient.Builder builder = RegisteredClient.withId(client.getId())
        .clientId(client.getClientid())
        .clientSecret(normalizeClientSecret(client.getClientsecret()))
        .clientName(client.getClientname())
        .clientAuthenticationMethods(methods -> clientAuthenticationMethods
                .forEach(method -> methods.add(resolveClientAuthenticationMethod(method))))
        .authorizationGrantTypes(types -> authorizationGrantTypes
                .forEach(type -> types.add(resolveAuthorizationGrantType(type))))
        .redirectUris(uris -> uris.addAll(redirectUris))
        .scopes(scopes -> scopes.addAll(clientScopes));
```

### 7.3 Spring Remoting RMI 호환 계층

Spring 6에서 제거된 `org.springframework.remoting.rmi.*` 의존을 되살리는 것이 아니라, 기존 ONL XML과 Java 호출 패턴을 유지하기 위한 내부 호환 클래스를 제공합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/RemoteAccessException.java` | 기존 remoting 예외 타입 호환 |
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/RemoteConnectFailureException.java` | RMI 접속 실패 예외 호환 |
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RmiProxyFactoryBean.java` | 기존 `RmiProxyFactoryBean` XML 설정 호환 |
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RmiServiceExporter.java` | 기존 `RmiServiceExporter` XML 설정 호환 |
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RemoteInvocationService.java` | RMI 호출 remote interface |
| `elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RemoteInvocationServiceImpl.java` | reflection 기반 service method 호출 구현 |

```java
// elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RmiProxyFactoryBean.java
public class RmiProxyFactoryBean implements FactoryBean<Object>, BeanClassLoaderAware, InitializingBean {
    private Class<?> serviceInterface;
    private String serviceUrl;
    private volatile RemoteInvocationService cachedStub;

    @Override
    public void afterPropertiesSet() {
        serviceProxy = Proxy.newProxyInstance(
                targetClassLoader,
                new Class<?>[] { serviceInterface },
                new RemoteInvocationHandler());
    }

    private RemoteInvocationService lookupStub() {
        ServiceLocation location = ServiceLocation.parse(serviceUrl);
        Registry registry = LocateRegistry.getRegistry(location.host(), location.port());
        return (RemoteInvocationService) registry.lookup(location.serviceName());
    }
}
```

```java
// elink-online-multi/elink-online-common/src/main/java/org/springframework/remoting/rmi/RmiServiceExporter.java
public class RmiServiceExporter implements InitializingBean, DisposableBean {
    @Override
    public void afterPropertiesSet() throws RemoteException {
        registry = getRegistry(registryPort);
        RemoteInvocationService remoteService = new RemoteInvocationServiceImpl(service, serviceInterface);
        exportedObject = UnicastRemoteObject.exportObject(remoteService, servicePort);
        bind(registry, serviceName, exportedObject);
    }

    @Override
    public void destroy() throws RemoteException {
        registry.unbind(serviceName);
        UnicastRemoteObject.unexportObject(exportedObject, true);
    }
}
```

### 7.4 Ehcache 3 기반 RMI Session cache

Ehcache 2의 RMI replicator factory 계열은 Ehcache 3에서 사용할 수 없으므로 session cache manager와 peer 복제 계약을 직접 구성합니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/session/SessionManagerForEhcache.java` | Ehcache 3 manager/cache 생성, RMI peer service bind/lookup, snapshot bootstrap 구현 |
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/ehcache/CustomRMICacheEventListener.java` | Ehcache 3 event listener로 topic 응답 전달 |
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/session/TimeoutNaming.java` | RMI lookup/rebind timeout 처리 |

```java
// elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/session/SessionManagerForEhcache.java
private interface SessionCachePeerService extends Remote {
    void applyPut(String sourceServerName, String cacheName, String key, Object value) throws RemoteException;
    void applyRemove(String sourceServerName, String cacheName, String key) throws RemoteException;
    Map<String, Object> loadSnapshot(String requesterServerName, String cacheName) throws RemoteException;
}

@Override
public void init(int localPort, int remoteObjectPort) {
    manager = CacheManagerBuilder.newCacheManagerBuilder().build(true);
    bindPeerService(remoteObjectPort);
    initSocket(manager, sessionTimeout, 10000, bootstrapAsynchronously);
    initTopic(manager, topicTimeout, topicMaxSize, bootstrapAsynchronously);
}
```

```java
// elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/ehcache/CustomRMICacheEventListener.java
public class CustomRMICacheEventListener implements CacheEventListener<String, EAIMessage> {
    @Override
    public void onEvent(CacheEvent<? extends String, ? extends EAIMessage> event) {
        if (event.getType() != EventType.CREATED && event.getType() != EventType.UPDATED) {
            return;
        }
        Future future = ResponseMap.getInstance().get(event.getKey());
        if (future != null) {
            future.getSlot().put(event.getNewValue());
            owner.removeTopic(event.getKey());
        }
    }
}
```

`net.sf.ehcache.distribution.*` classpath를 되살리지 마십시오. 복제 장애는 peer service URL, RMI registry port, peer 목록, listener 등록 여부로 추적하십시오.

### 7.5 Transformer Ehcache 3 local cache

Transformer cache는 JPA 2차 cache가 아니라 message/layout 변환 성능에 직접 영향을 주는 local cache입니다.

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/message/XMLMessage.java` | XML message cache를 Ehcache 3 API로 구성 |
| `elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/message/MessageFactory.java` | layout/permanent layout cache를 Ehcache 3 API로 구성 |
| `elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/layout/ItemCache.java` | item cache를 Ehcache 3 API로 구성 |

```java
// elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/message/XMLMessage.java
private static final CacheManager CACHE_MANAGER = CacheManagerBuilder.newCacheManagerBuilder().build(true);
static Cache<String, String> cache = null;

CacheConfigurationBuilder<String, String> config = CacheConfigurationBuilder
        .newCacheConfigurationBuilder(String.class, String.class, ResourcePoolsBuilder.heap(cacheSize));
if (cacheIdle > 0) {
    config = config.withExpiry(ExpiryPolicyBuilder.timeToIdleExpiration(Duration.ofSeconds(cacheIdle)));
} else {
    config = config.withExpiry(ExpiryPolicyBuilder.noExpiration());
}
cache = CACHE_MANAGER.createCache("xmlMessage", config);
```

```java
// elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/message/MessageFactory.java
cache = CACHE_MANAGER.createCache("layout", layoutConfig);
cachePermenent = CACHE_MANAGER.createCache("permanentlayout",
        CacheConfigurationBuilder
                .newCacheConfigurationBuilder(String.class, Message.class, ResourcePoolsBuilder.heap(permCacheSize))
                .withExpiry(ExpiryPolicyBuilder.noExpiration()));
```

### 7.6 Transformer POI 5 Excel API 전환

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/dao/excel/ExcelSheet.java` | POI 5 `CellType` enum 기준으로 cell type 판정 |

```java
// elink-online-multi/elink-online-transformer/src/main/java/com/eactive/eai/transformer/dao/excel/ExcelSheet.java
if (cell.getCellType() == CellType.NUMERIC) {
    return "" + ((int) cell.getNumericCellValue());
} else {
    if (cell.getStringCellValue() == null) {
        return "";
    }
    return cell.getStringCellValue().trim();
}
```

POI 5 전환 후 compile만 보지 말고 Transformer Excel layout parsing, 숫자 cell, 문자열 cell, 빈 cell 처리를 직접 확인하십시오.

### 7.7 Hibernate/JPA XML 설정 전환

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/WebContent/WEB-INF/applicationContext-jpa.xml` | Hibernate 6 dialect, JCache region factory, Jakarta schema-generation property 적용 |
| `elink-online-multi/WebContent/WEB-INF/applicationContext-jpa-rolling.xml` | rolling table SQL inspection을 `hibernate.session_factory.statement_inspector`로 연결 |

```xml
<!-- elink-online-multi/WebContent/WEB-INF/applicationContext-jpa.xml -->
<prop key="hibernate.dialect">${hibernate.dialect:org.hibernate.dialect.PostgreSQLDialect}</prop>
<prop key="hibernate.cache.region.factory_class">org.hibernate.cache.jcache.internal.JCacheRegionFactory</prop>
<prop key="jakarta.persistence.schema-generation.create-source">metadata</prop>
<prop key="jakarta.persistence.schema-generation.scripts.action">update</prop>
<prop key="jakarta.persistence.schema-generation.scripts.create-target">update.sql</prop>
```

```xml
<!-- elink-online-multi/WebContent/WEB-INF/applicationContext-jpa-rolling.xml -->
<entry key="hibernate.session_factory.statement_inspector">
    <bean class="com.eactive.kakao.rolling.impl.RollingTableInterceptorImpl" />
</entry>
```

`hibernate.ejb.interceptor`, `org.hibernate.dialect.PostgreSQL10Dialect`, `org.hibernate.cache.ehcache.EhCacheRegionFactory`, `javax.persistence.schema-generation.*`는 신규 기준으로 남기지 마십시오.

### 7.8 Kubernetes client 26 API 전환

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/session/ipfinder/KubernetesLabelIpFinder.java` | Ignite discovery pod 조회를 Kubernetes client 26 builder + `.execute()` 방식으로 변경 |

```java
// elink-online-multi/elink-online-common/src/main/java/com/eactive/eai/common/session/ipfinder/KubernetesLabelIpFinder.java
ApiClient client = ClientBuilder.cluster().build();
Configuration.setDefaultApiClient(client);

V1PodList list = api.listNamespacedPod(namespace)
        .labelSelector(labelSelector.toString())
        .execute();

for (V1Pod pod : list.getItems()) {
    String ip = pod.getStatus().getPodIP();
    if (ip != null && !ip.isEmpty()) {
        ipAddresses.add(new InetSocketAddress(ip, port));
    }
}
```

Kubernetes RBAC에는 pods `get/list/watch` 권한이 필요합니다. 권한이 없으면 Ignite discovery가 기동 중 실패합니다.

### 7.9 Logback 1.5 custom pattern layout

| 적용 파일 fullpath | 변경 내용 |
|---|---|
| `elink-online-multi/elink-online-core/src/main/java/com/eactive/eai/common/util/logger/CustomPatternLayout.java` | Logback 1.5의 converter supplier map 구조에 맞춰 custom pattern layout 구성 |

```java
// elink-online-multi/elink-online-core/src/main/java/com/eactive/eai/common/util/logger/CustomPatternLayout.java
public class CustomPatternLayout extends PatternLayoutBase<ILoggingEvent> {
    public static final Map<String, String> defaultConverterMap = new HashMap<String,String>();
    public static final Map<String, Supplier<DynamicConverter>> defaultConverterSupplierMap = new HashMap<>();

    static {
        defaultConverterSupplierMap.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
        defaultConverterMap.put("C", CustomClassOfCallerConverter.class.getName());
        defaultConverterMap.put("M", CustomMethodOfCallerConverter.class.getName());
        defaultConverterMap.put("L", CustomLineOfCallerConverter.class.getName());
        defaultConverterMap.forEach((key, className) ->
                defaultConverterSupplierMap.put(key, () -> createConverter(className)));
    }
}
```

Logback이 초기화되지 않으면 WAS는 떠도 장애 분석 로그가 남지 않습니다. 기동 직후 pattern converter 오류가 없는지 먼저 확인하십시오.

### 7.10 특이 라이브러리 및 튜닝 항목

| 항목 | 영향 모듈 | 왜 별도 관리가 필요한가 | 작업 지침 |
|---|---|---|---|
| POI 5.x | transformer, EMS 참조 경로 | 기존 POI 3.x 계열 API와 호환되지 않으며 Excel 파일 입력/출력 보안 영향이 큼 | `CellType`, `XSSFColor`, 수식/날짜/스타일 처리 smoke test |
| JEP | transformer, root | 미사용 분석에서 unused로 보일 수 있으나 업무 변환식 엔진일 가능성이 큼 | 삭제 금지. classpath와 배포 포함 여부만 명확화 |
| Logback 1.5.x | core, root runtime | custom `CustomPatternLayout` API 영향 | 로그 초기화와 패턴 출력 확인 |
| Micrometer Prometheus | common | registry artifact 변경 시 import package가 달라질 수 있음 | 기존 `io.micrometer.prometheus.*`를 유지하려면 simpleclient artifact 사용 |
| Ignite 2.18 | common | Java 17 module encapsulation 이슈 | 필요한 `--add-opens` VM option 적용 |
| Kubernetes client 26 | common | list/read API가 `.execute()` 방식으로 변경 | pod/endpoints 조회 smoke test |
| ActiveMQ 6 | common/root MQ XML | Jakarta JMS 전환과 provider 호환성 영향 | Queue lookup, broker, pooled connection 확인 |
| `javax.resource` | common WebT/JTmax | vendor jar가 Jakarta Resource API를 지원하지 않을 수 있음 | 일괄 전환 금지. vendor 호환성 확인 후 결정 |
| FileUpload2 M5 | common/root Web | milestone artifact이며 Servlet 5/6 환경에서 동작 확인 필요 | 업로드 크기, temp dir, multipart 처리 확인 |
| Private crypto jars | common/transformer | Maven 좌표가 없어 일반 SCA에서 누락 가능 | checksum, 공급사, 버전, 라이선스, 보안 패치 이력 등록 |

### 7.11 인프라/미들웨어 작업 항목

| 영역 | 작업 항목 | 확인 기준 |
|---|---|---|
| WAS | Tomcat 10.1 + Java 17 기준 배포 | `web.xml`, JSP, Servlet, Security filter 정상 |
| JVM Option | Ignite Java 17 module access 옵션 | 최소 `--add-opens=java.base/java.nio=ALL-UNNAMED` 적용 여부 확인 |
| DB/JNDI | Tomcat `context*.xml` DataSource | `type="javax.sql.DataSource"` 유지, driver jar 위치 확인 |
| Oracle/PostgreSQL/H2 | 운영/개발 profile별 driver | Oracle NLS(`orai18n`), PostgreSQL, H2 local 경로 확인 |
| ActiveMQ | broker/client/pool/JMS 설정 | Queue create, purge, receive, pooled connection |
| RabbitMQ | AMQP broker 연결 | host/port/vhost/user/permission |
| WebSphere MQ | `applicationContext-websphere.xml` | provider jar와 Jakarta JMS 호환성 |
| Ignite | session/cache cluster | Java 17 옵션, discovery, cache start |
| Kubernetes | K8s discovery | service account RBAC: pods/endpoints list/read |
| Undertow/XNIO | embedded adapter 경로 | XNIO provider runtimeOnly 포함 |
| Security/OAuth | Spring Security/OAuth2 | login, token issue, resource server 검증 |

### 7.12 작업 시 주의사항

| 주의사항 | 설명 |
|---|---|
| `javax` 일괄 치환 금지 | `javax.sql`, `javax.naming`, `javax.management`, `javax.xml.parsers`, `javax.xml.xpath`, `javax.transaction.xa`, `javax.cache`, vendor JCA는 유지 대상입니다 |
| JEP 삭제 금지 | Transformer runtime dependency 가능성이 높으므로 미사용 분석 결과만으로 제거하지 않습니다 |
| `spring-remoting` dependency를 되살리지 말 것 | Spring 6 공식 module이 아니므로 내부 호환 계층을 사용합니다 |
| Ehcache 2 replication classpath 복구 금지 | Ehcache 3 session 복제는 내부 RMI 계약으로 구현합니다 |
| Security compile 성공만으로 완료 판단 금지 | token endpoint, API key, scope 검증까지 수행해야 합니다 |
| WebLogic descriptor는 Tomcat 기준에서 분리 | `weblogic.xml`, vendor descriptor는 Tomcat migration 기준 필수 작업이 아닙니다 |
| private jar SCA 등록 필요 | 내부 jar는 일반 dependency scanner에서 누락될 수 있습니다 |


## 8. `elink-online-core-jpa` 작업 가이드

`elink-online-core-jpa`는 ONL의 JPA 기반 모듈입니다. 이 모듈이 실패하면 상위 모듈의 Mapper, Service, QueryDSL compile도 연쇄 실패합니다.

### 8.1 변경 대상

| 영역 | 파일/설정 | 작업 |
|---|---|---|
| Entity | `src/main/java/**/entity/**` | `jakarta.persistence.*` import 확인 |
| Repository | Spring Data JPA repository | Spring Data JPA 3.x 호환성 확인 |
| Hibernate | `hibernate-core`, `hibernate-envers` | Hibernate 6.x 기준 mapping 확인 |
| QueryDSL | annotation processor | `querydsl-apt:*:jakarta@jar` 사용 |
| Generated Source | `generated/sources` | 이전 `javax.persistence` 기준 Q class 제거 후 재생성 |
| Private JAR | `../libs/elink-common-data-*.jar` | jar 내부 Java EE 8 API 참조 여부 확인 |

### 8.2 Gradle 기준

| 항목 | 기준 |
|---|---|
| Spring | `springVersion`은 루트와 동일한 6.2.x |
| JPA API | `jakarta.persistence-api:3.1.0` |
| Annotation API | `jakarta.annotation-api` |
| Transaction API | `jakarta.transaction-api` |
| Hibernate | `org.hibernate.orm:hibernate-core`, `org.hibernate.orm:hibernate-envers` |
| QueryDSL | `io.github.openfeign.querydsl:querydsl-jpa`, `querydsl-apt:*:jakarta@jar` |
| Exclude | legacy `javax.persistence-api`, `hibernate-entitymanager`가 들어오지 않도록 제외 |

### 8.3 검증

```powershell
.\gradlew.bat :elink-online-multi:elink-online-core-jpa:clean :elink-online-multi:elink-online-core-jpa:compileJava --console=plain
rg -n "import javax\.persistence|javax\.persistence-api|hibernate-entitymanager" elink-online-multi/elink-online-core-jpa
```

### 8.4 장애 대응

| 증상 | 원인 후보 | 조치 |
|---|---|---|
| Q class 누락 | QueryDSL APT 미동작 | generated source 경로와 `jakarta` classifier 확인 |
| Entity가 erroneous element로 표시 | Entity compile 실패가 선행 | compile 로그 첫 오류 확인 |
| Repository generic 오류 | Entity ID 타입 또는 Spring Data JPA 3 변경 | Repository 선언 확인 |
| Hibernate mapping 경고 증가 | Hibernate 6 stricter mapping | 실제 SQL/조회 테스트로 영향 확인 |
| QueryDSL join compile 오류 | QueryDSL 6에서 연관 경로 join 해석이 엄격해짐 | 연관 path join을 명시 alias를 둔 직접 join으로 변경 |
| PostgreSQL `text` 조회 오류 | JSON/TEXT 컬럼을 `@Lob`로 매핑해 Hibernate가 CLOB처럼 처리 | `@Lob` 제거, `TextPostgreSQL10Dialect` 또는 column definition 적용 여부 확인 |

## 9. `elink-online-core` 작업 가이드

`elink-online-core`는 core-jpa를 참조하고 공통 유틸리티와 logging 기반을 제공합니다. Jakarta 전환 자체보다 Spring 6/Logback 1.5/API 버전 정합성 문제가 더 자주 발생합니다.

### 9.1 변경 대상

| 영역 | 작업 |
|---|---|
| Spring | `spring-context-support` 6.2.x 기준 |
| Commons | `commons-lang3`, `commons-io`, `commons-beanutils` 버전 정합성 |
| Logging | Logback 1.5 계열, custom PatternLayout 호환성 |
| DB2 Driver | `compileOnly` vendor driver 유지 |
| Annotation Processor | Lombok/MapStruct/QueryDSL processor classpath 확인 |

### 9.2 Logback custom layout

Logback 1.5에서는 converter map 관련 API가 변경되었습니다. `CustomPatternLayout` 같은 확장 클래스는 compile만으로 끝내지 말고 실제 logging pattern 로딩까지 확인해야 합니다.

| 검증 항목 | 성공 기준 |
|---|---|
| compile | `CustomPatternLayout` compile 성공 |
| runtime | logback 설정 로딩 시 `NoSuchMethodError`, `ClassCastException` 없음 |
| log output | 기존 로그 패턴의 trace id, thread, level, message 출력 유지 |

### 9.3 검증

```powershell
.\gradlew.bat :elink-online-multi:elink-online-core:compileJava --console=plain
rg -n "import javax\.(servlet|persistence|annotation|validation|xml\.bind)" elink-online-multi/elink-online-core/src
```

## 10. `elink-online-transformer` 작업 가이드

`elink-online-transformer`는 메시지 변환, layout, function, Excel 처리, JEP 연동을 담당합니다. 이 모듈은 Jakarta 전환과 직접 관련 없는 라이브러리 API 변경이 같이 발생하므로 별도 작업 단위로 관리해야 합니다.

### 10.1 변경 대상

| 영역 | 작업 |
|---|---|
| POI | POI 5.x 기준 `CellType`, `XSSFColor` API 변경 대응 |
| JEP | `jep-4.j18-md-1.0.jar`는 유지. 삭제 금지 |
| QueryDSL/MapStruct | Jakarta APT와 Lombok binding 확인 |
| DOM/XML | `org.dom4j:dom4j` 사용. `javax.xml.parsers`는 Java SE라 유지 가능 |
| Cache | `org.ehcache:ehcache:*:jakarta` 사용 |
| Private JAR | `libs`, `../libs` 내 jar의 `javax` 참조 확인 |

### 10.2 JEP 처리 원칙

Transformer의 JEP jar는 외부 parser/evaluator 연동에 필요한 private dependency로 취급합니다. 사용하지 않는 의존성 점검이나 cleanup 과정에서 제거하지 않습니다.

| 항목 | 기준 |
|---|---|
| Compile | `compileOnlyApi files('libs/jep-4.j18-md-1.0.jar')` 유지 |
| Test | 테스트에서 JEP 기능을 사용하는 경우 test classpath에 포함 |
| WAR 포함 | 실제 runtime에서 필요한 위치를 배포 방식에 맞게 확인 |
| 변경 금지 | Jakarta 전환 작업의 일부로 JEP API를 교체하지 않음 |

### 10.3 POI 5 전환

POI 3.x에서 POI 5.x로 이동하면 compile 오류가 Jakarta와 무관하게 발생합니다.

| 기존 패턴 | 변경 기준 |
|---|---|
| `HSSFCell.CELL_TYPE_STRING` | `CellType.STRING` 또는 switch enum case |
| `cell.getCellTypeEnum()` | `cell.getCellType()` |
| `new XSSFColor(Color)` | POI 5 생성자 시그니처에 맞게 변경 |

### 10.4 Ehcache 3 로컬 캐시 전환

Transformer의 cache는 JPA 2차 cache가 아니라 메시지 변환 runtime 성능에 직접 영향을 주는 로컬 cache입니다. JCache 우회가 아니라 Ehcache 3 API를 직접 사용합니다.

| 파일 | 전환 기준 |
|---|---|
| `MessageFactory` | layout, permanent layout cache를 `CacheManagerBuilder`, `CacheConfigurationBuilder`, `ResourcePoolsBuilder`, `ExpiryPolicyBuilder`로 생성 |
| `XMLMessage` | XPath 변환 결과 cache를 `Cache<String, String>` 형태로 사용 |
| `ItemCache` | item 단위 cache를 Ehcache 3 builder API로 생성 |

Ehcache 2의 `Element` wrapper는 사용하지 않습니다. `cache.get(key)` 결과가 곧 domain object 또는 문자열이라는 기준으로 null 처리와 clone/copy 로직을 확인합니다.

### 10.5 검증

```powershell
.\gradlew.bat :elink-online-multi:elink-online-transformer:compileJava --console=plain
rg -n "CELL_TYPE_|getCellTypeEnum|import javax\.persistence|net\.sf\.ehcache|Element" elink-online-multi/elink-online-transformer/src
```

## 11. `elink-online-common` 작업 가이드

`elink-online-common`은 ONL Migration의 가장 위험한 모듈입니다. JMS, Adapter, Security, Session/Ignite/Ehcache RMI, Undertow, K8s, Metrics, FileUpload 등 런타임 인프라가 집중되어 있습니다.

### 11.1 변경 대상

| 영역 | 주요 의존성/파일 | 작업 |
|---|---|---|
| JMS | ActiveMQ 6, `jakarta.jms` | Java EE 8 `javax.jms` 제거 |
| RabbitMQ | `amqp-client` | JMS와 별도 AMQP client로 분리 검증 |
| Adapter | socket/http/wca/webt/jtc | Servlet/JMS/JCA API 전환 및 vendor API 확인 |
| JCA/Resource | `javax.resource.NotSupportedException` 사용 코드 | Jakarta 전환 가능 여부를 vendor library와 함께 판단 |
| Session | Ignite 2.x, Ehcache 3 RMI session | Java 17 VM option, Kubernetes IP finder, RMI peer 복제 확인 |
| K8s | Kubernetes client 26.x | fluent API 변경 대응 |
| Security | Spring Security 6, Authorization Server | Jakarta Servlet 기반 filter chain 확인 |
| Metrics | Micrometer 1.15.x | Prometheus registry package/import 확인 |
| FileUpload | commons-fileupload2 jakarta servlet5 artifact | Servlet 6 runtime에서 동작 확인 |
| Undertow/XNIO | Undertow 2.3.x, XNIO 3.8.x | embedded/async adapter 사용 경로 확인 |

### 11.2 JMS 전환

ONL의 JMS 코드는 `jakarta.jms` 기준으로 전환합니다. Tomcat은 JMS provider가 아니므로 ActiveMQ 또는 별도 provider가 classpath/JNDI에 있어야 합니다.

| 변경 전 | 변경 후 |
|---|---|
| `javax.jms.Connection` | `jakarta.jms.Connection` |
| `javax.jms.Session` | `jakarta.jms.Session` |
| `javax.jms.Queue` | `jakarta.jms.Queue` |
| `javax.jms.MessageProducer` | `jakarta.jms.MessageProducer` |
| `javax.jms.TextMessage` | `jakarta.jms.TextMessage` |

JNDI lookup은 유지합니다.

```java
javax.naming.Context
javax.naming.InitialContext
```

`javax.naming`은 Java SE/JNDI API이므로 `jakarta.naming`으로 바꾸지 않습니다.

### 11.3 JCA/Resource 처리

`elink-online-common`에는 `javax.resource.NotSupportedException`을 import하는 코드가 존재합니다. Jakarta EE 기준으로는 `jakarta.resource.*`가 맞지만, 해당 코드가 JTmax/WebT 등 vendor adapter와 직접 맞물릴 수 있으므로 다음 기준으로 처리합니다.

| 판단 | 처리 |
|---|---|
| vendor jar가 Jakarta Resource API를 지원 | `jakarta.resource.NotSupportedException`으로 전환하고 `jakarta.resource-api` 사용 |
| vendor jar가 Java EE 8 `javax.resource`만 지원 | 해당 adapter 코드를 격리하고 `javax.resource-api` compileOnly 유지 |
| 실제 운영에서 해당 adapter 미사용 | compile 범위 유지 여부를 별도 이슈로 분리 |
| 판단 불가 | 무리한 일괄 전환 금지. 기동 smoke test에서 adapter 로딩 여부 확인 |

`javax.transaction.xa.XAResource`, `XAException`, `Xid`는 Java SE XA API이므로 유지합니다.

### 11.4 Security 전환

Spring Security 6은 Jakarta Servlet API 위에서 동작합니다. `springSecurityFilterChain`이 `web.xml`에 등록되어 있으면 다음을 확인합니다.

| 항목 | 확인 기준 |
|---|---|
| Filter class | `org.springframework.web.filter.DelegatingFilterProxy` 로딩 성공 |
| Security config | Spring Security 6.5.x API 사용 |
| Authorization Server | 1.5.x 기준 bean 생성 |
| OAuth2 Resource Server | JWT decoder, Nimbus 버전 정합성 |
| Filter order | 기존 URL 접근 제어 유지 |

Legacy OAuth stack은 Spring Security 6 + Spring Authorization Server 1.x 방식으로 재구성합니다. 다음 클래스와 bean은 compile 성공만으로 끝내지 말고 로그인, token 발급, token 검증까지 확인합니다.

| 구성 요소 | 확인 기준 |
|---|---|
| `SecurityFilterChain` | authorization server chain과 default chain의 matcher/order가 충돌하지 않음 |
| `AuthorizationServerSettings` | issuer, endpoint path가 기존 client 설정과 맞음 |
| `RegisteredClientRepository` | 기존 client DB/entity에서 grant type, scope, redirect URI를 정상 변환 |
| `JWKSource` | JWT 서명 key 생성/조회가 정상이고 운영 key 관리 방식과 충돌하지 않음 |
| `OAuthTokenLoggingFilter` | token 요청/응답 로깅이 filter chain에서 기대 위치에 적용됨 |

### 11.5 Spring Remoting RMI 호환 계층

Spring 6에서는 `org.springframework.remoting.rmi.*`가 제거되었으므로 기존 `RmiProxyFactoryBean`, `RmiServiceExporter` 사용 코드는 그대로 compile되지 않습니다. ONL은 `elink-online-common` 내부에 호환 클래스를 추가하여 기존 호출 패턴을 유지합니다.

| 파일 | 역할 |
|---|---|
| `org/springframework/remoting/RemoteAccessException.java` | 기존 remoting 예외 타입 호환 |
| `org/springframework/remoting/RemoteConnectFailureException.java` | RMI 접속 실패 예외 호환 |
| `org/springframework/remoting/rmi/RmiProxyFactoryBean.java` | 기존 proxy bean 생성 패턴 유지 |
| `org/springframework/remoting/rmi/RmiServiceExporter.java` | 기존 RMI service export 패턴 유지 |
| `org/springframework/remoting/rmi/RemoteInvocationService.java` | RMI 호출 계약 |
| `org/springframework/remoting/rmi/RemoteInvocationServiceImpl.java` | service reflection 호출 구현 |
| `AppInitializer`, `GWAppInitializer` | `RmiServiceExporter` 등록 지점 |
| `RemoteProxyClient`, `GWRemoteProxyClient` | `RmiProxyFactoryBean` 사용 지점 |

이 계층은 Spring 공식 remoting 기능을 되살린 것이 아니라 기존 ONL RMI 호출 방식에 맞춘 호환 구현입니다. RMI registry host/port, serviceUrl, timeout, serialize 대상 interface를 WAS 기동 smoke test에서 확인합니다.

### 11.6 Ehcache 3 기반 RMI 세션 캐시

Ehcache 2의 `RMICacheReplicatorFactory`, `RMIBootstrapCacheLoaderFactory`, `RMICacheManagerPeerProviderFactory` 계열은 Ehcache 3에서 그대로 사용할 수 없습니다. `SessionManagerForEhcache`를 Ehcache 3 API로 재작성하고, cache 복제는 내부 RMI 계약으로 직접 처리합니다.

| 구성 요소 | TOBE 처리 |
|---|---|
| `SessionManagerForEhcache` | `CacheManagerBuilder.newCacheManagerBuilder().build(true)`로 Ehcache 3 manager 생성 |
| no-expiry cache | `CacheConfigurationBuilder`, `ResourcePoolsBuilder`, `ExpiryPolicyBuilder.noExpiration()` 사용 |
| TTL cache | Ehcache 2 `timeToLiveSeconds` 개념을 `ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofSeconds(...))`로 전환 |
| peer service | 내부 `SessionCachePeerService`를 `UnicastRemoteObject`로 export |
| registry 호출 | `TimeoutNaming.rebind`, `TimeoutNaming.lookup`, `TimeoutRMISocketFactory` 사용 |
| cache event | `CustomRMICacheEventListener`가 Ehcache 3 event listener로 동작 |
| 제거 대상 | `CustomRMICacheReplicatorFactory`, `LoggingCacheListenerFactory`, `TimeoutManualRMICacheManagerPeerProvider`, `TimeoutRMICacheManagerPeerProviderFactory` |

장애 대응 시에는 `net.sf.ehcache.distribution.*` classpath를 되살리지 마십시오. 복제가 되지 않으면 `SessionCachePeerService` bind/lookup URL, RMI registry 접근성, peer 목록, listener 등록 여부를 확인합니다.

### 11.7 SessionManager 구현 선택 주의

Hazelcast 전환은 별도 검토 항목입니다. 현재 TOBE Gradle 선언과 코드 기준에서는 Hazelcast 의존성과 구현체가 없으므로 본 Migration 작업에는 포함하지 않습니다.

| 판단 | 처리 |
|---|---|
| 운영 요구가 Ignite 유지 | 기존 Ignite VM option, Kubernetes IP finder, cache/session smoke test를 유지 |
| 운영 요구가 Ehcache RMI session | `SessionManagerForEhcache` RMI 복제 구현을 기준으로 검증 |
| Hazelcast 전환 요구가 별도 확정 | 의존성, session manager 구현, cluster discovery, 운영 포트/RBAC를 별도 설계로 작성 |

### 11.8 Ignite와 Java 17

Ignite는 Jakarta EE 자체보다 Java 17 module access 이슈가 자주 발생합니다. WAS 기동 중 `java.nio.Buffer.address` 접근 오류가 발생하면 Tomcat VM option에 필요한 `--add-opens`를 적용합니다.

대표 증상은 다음과 같습니다.

```text
java.nio.DirectByteBuffer.address field is unavailable
Unable to make field long java.nio.Buffer.address accessible
module java.base does not "opens java.nio" to unnamed module
```

이 오류는 `javax`/`jakarta` 치환 문제가 아니라 Java 17 module encapsulation 문제입니다.

### 11.9 Kubernetes client API

Kubernetes client 18.x에서 26.x로 올라가면 API 호출 방식이 바뀝니다. compile 오류가 발생하면 다음 패턴을 기준으로 수정합니다.

| 기존 방식 | 신규 방식 |
|---|---|
| method argument에 selector 직접 전달 | builder/fluent call에서 `.labelSelector(...).execute()` |
| read/list 호출 결과 즉시 반환 | request 객체 생성 후 `execute()` 호출 |

### 11.10 검증

```powershell
.\gradlew.bat :elink-online-multi:elink-online-common:compileJava --console=plain
rg -n "import javax\.(servlet|jms|resource|persistence|annotation|validation|xml\.bind)" elink-online-multi/elink-online-common/src
rg -n "import javax\.transaction\.xa|import javax\.naming" elink-online-multi/elink-online-common/src
rg -n "net\.sf\.ehcache|RMICacheReplicatorFactory|RMIBootstrapCacheLoaderFactory|RMICacheManagerPeerProviderFactory" elink-online-multi/elink-online-common/src
rg -n "org\.springframework\.remoting\.rmi|SessionCachePeerService|TimeoutNaming" elink-online-multi/elink-online-common/src
```

두 번째 명령 결과는 자동 오류가 아닙니다. XA와 JNDI는 유지 대상인지 확인하기 위한 검토 자료입니다.

## 12. `elink-online-emsclient` 작업 가이드

`elink-online-emsclient`는 EMS와의 연동 client 모듈입니다. 자체 Jakarta API 표면은 크지 않지만, `elink-online-common`을 참조하므로 common의 API 전환 결과를 그대로 받습니다.

### 12.1 변경 대상

| 영역 | 작업 |
|---|---|
| Spring | `spring-jdbc`, `spring-context-support` 6.2.x |
| Common 참조 | `elink-online-common` API 변경에 맞춰 compile 확인 |
| Private JAR | `../libs` compileOnly jar의 Java EE 8 API 참조 확인 |
| Test | JUnit 5 기준 |

### 12.2 검증

```powershell
.\gradlew.bat :elink-online-multi:elink-online-emsclient:compileJava --console=plain
rg -n "import javax\.(servlet|persistence|annotation|validation|jms|xml\.bind)" elink-online-multi/elink-online-emsclient/src
```

## 13. `elink-online-multi` 루트 WAR 작업 가이드

루트 `elink-online-multi`는 최종 WAR, JSP, `web.xml`, Spring XML, Tomcat context, root dependency를 조립합니다. 하위 모듈 compile이 모두 성공해도 루트 WAR 기동에서 JSP/TLD, Spring XML, JNDI, Security filter 문제가 발생할 수 있습니다.

### 13.1 변경 대상

| 영역 | 주요 파일 | 작업 |
|---|---|---|
| Gradle | `elink-online-multi/build.gradle` | 루트 dependency, Servlet/JSP/JMS/JTA/JCA API, JSTL runtime |
| Servlet Descriptor | `WebContent/WEB-INF/web.xml` | Jakarta namespace, Servlet descriptor version |
| JSP | `WebContent/**/*.jsp` | scriptlet import, taglib URI |
| TLD | `WebContent/WEB-INF/tld/c.tld`, `c-rt.tld` | Java EE 2.x TLD 제거 또는 Jakarta JSTL로 전환 |
| Spring XML | `WebContent/WEB-INF/applicationContext*.xml` | Spring 6 bean class 로딩 |
| JMS XML | `WebContent/WEB-INF/mq/applicationContext-*.xml` | Jakarta JMS provider와 bean type 확인 |
| Tomcat Context | `WebContent/META-INF/context*.xml` | JNDI DataSource, Resource name, driver |
| WebLogic Descriptor | `WebContent/WEB-INF/weblogic.xml` | Tomcat 배포 대상이면 legacy descriptor로 분류 |

### 13.2 `web.xml` 기준

현재 ONL `web.xml` 기준은 Jakarta namespace + `web-app_5_0.xsd`, `version="5.0"`입니다. 이는 Tomcat 10.x 계열에서 Java EE 8 descriptor를 Jakarta descriptor로 바꾼 적용 상태입니다.

현재 적용 형태는 다음과 같습니다.

```xml
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_5_0.xsd"
    version="5.0">
```

Jakarta EE 10/Servlet 6.0을 엄격한 목표로 삼을 경우 `web-app_6_0.xsd`, `version="6.0"` 상향은 별도 작업으로 분리하고 JSP, Security filter, listener, servlet mapping smoke test를 다시 수행합니다. 본 가이드는 현재 적용된 5.0 descriptor를 기준으로 검증합니다.

| 항목 | 확인 기준 |
|---|---|
| `ContextLoaderListener` | Spring root context 생성 성공 |
| `DispatcherServlet` | Spring MVC servlet context 생성 성공 |
| `FrontFilter` | `jakarta.servlet.Filter` 구현 여부 |
| `springSecurityFilterChain` | DelegatingFilterProxy와 target context attribute 정상 동작 |
| Async Servlet/Listener | `jakarta.servlet` async API 기준 compile 및 기동 |
| WCA Servlet | servlet class 로딩 및 mapping 유지 |

### 13.3 JSP/TLD 전환

ONL은 EMS와 달리 `/WEB-INF/tld/c.tld`, `/WEB-INF/tld/c-rt.tld`를 직접 참조하는 JSP가 남아 있습니다. 이 두 TLD는 `java.sun.com/xml/ns/j2ee`, JSP Tag Library 1.2/2.0 계열 descriptor를 사용하므로 Jakarta EE 10 기준에서 우선 정리 대상입니다.

| 기존 사용 | 목표 |
|---|---|
| `<%@ taglib uri="/WEB-INF/tld/c.tld" prefix="c"%>` | `<%@ taglib uri="jakarta.tags.core" prefix="c"%>` |
| `<%@ taglib uri="/WEB-INF/tld/c-rt.tld" prefix="c-rt"%>` | 가능하면 제거하고 `jakarta.tags.core`로 통합 |
| `java.sun.com/xml/ns/j2ee` TLD schema | 사용하지 않음 |
| JSTL runtime embedded TLD | GlassFish Jakarta JSTL runtime 사용 |

검색 명령은 다음과 같습니다.

```powershell
rg -n "/WEB-INF/tld/c|java\.sun\.com/xml/ns|web-jsptaglibrary|http://java\.sun\.com/jsp/jstl" elink-online-multi/WebContent --glob "*.jsp" --glob "*.tld" --glob "*.xml"
```

JSP scriptlet import는 다음 기준으로 처리합니다.

| 패턴 | 처리 |
|---|---|
| `jakarta.servlet.*` | 정상 |
| `javax.naming.*` | 유지 |
| `javax.sql.*` | 유지 |
| `javax.management.*` | 유지 |
| `javax.xml.parsers.*` | 유지 |
| `javax.xml.xpath.*` | 유지 |
| `javax.persistence.*` | `jakarta.persistence.*`로 변경 |
| `javax.servlet.*` | `jakarta.servlet.*`로 변경 |

### 13.4 Spring XML 검증

루트 WAR의 Spring XML은 compile이 아니라 WAS 기동 중 검증됩니다.

| 파일 | 확인 내용 |
|---|---|
| `WebContent/WEB-INF/applicationContext.xml` | root bean, lifecycle, adapter bootstrap |
| `WebContent/WEB-INF/applicationContext-jpa.xml` | EntityManagerFactory, JPA property, transaction manager |
| `WebContent/WEB-INF/applicationContext-jpa-rolling.xml` | rolling datasource/JPA 설정 |
| `WebContent/WEB-INF/mq/applicationContext-activemq.xml` | ActiveMQ Jakarta JMS 호환 |
| `WebContent/WEB-INF/mq/applicationContext-rabbitmq.xml` | RabbitMQ bean 로딩 |
| `WebContent/WEB-INF/mq/applicationContext-websphere.xml` | WebSphere MQ provider 호환성 |

JPA XML 변경 기준은 다음과 같습니다.

| 변경 전 | 변경 후 | 확인 포인트 |
|---|---|---|
| `org.hibernate.dialect.PostgreSQL10Dialect` | `org.hibernate.dialect.PostgreSQLDialect` | Hibernate 6에서 deprecated/통합된 dialect 사용 |
| `org.hibernate.cache.ehcache.EhCacheRegionFactory` | `org.hibernate.cache.jcache.internal.JCacheRegionFactory` | Ehcache 3/JCache 기반 2차 cache 연결 |
| `javax.persistence.schema-generation.*` | `jakarta.persistence.schema-generation.*` | schema generation 설정 key가 Jakarta 기준으로 적용되는지 확인 |
| `hibernate.ejb.interceptor` | `hibernate.session_factory.statement_inspector` | Hibernate 6 SQL inspection API 기준 |

### 13.5 Tomcat Context와 JNDI

Tomcat `context*.xml`의 DataSource type은 유지합니다.

```xml
type="javax.sql.DataSource"
```

`javax.sql.DataSource`는 Jakarta namespace 전환 대상이 아닙니다. JNDI name이 Spring XML과 JSP lookup 코드에서 동일한지 확인합니다.

### 13.6 WebLogic descriptor 처리

`WebContent/WEB-INF/weblogic.xml`은 Tomcat 배포 기준에서는 주요 실행 descriptor가 아닙니다. 다만 파일에 `java.sun.com/xml/ns/j2ee` schema가 남아 있으므로 다음 중 하나로 처리합니다.

| 운영 기준 | 처리 |
|---|---|
| Tomcat 10.1만 지원 | legacy descriptor로 분류하고 배포 패키지 포함 여부 검토 |
| WebLogic 병행 지원 | WebLogic Jakarta EE 지원 버전과 descriptor schema를 별도 문서로 관리 |
| 판단 불가 | Migration 완료 조건에서 제외하지 말고 운영 WAS 기준 확정 필요 |


## 14. 장애 유형별 조치

| 증상 | 원인 후보 | 조치 |
|---|---|---|
| `ClassNotFoundException: javax.servlet.*` | Java/JSP/private jar가 Java EE Servlet API 참조 | `jakarta.servlet.*` 전환 또는 jar 교체 |
| `ClassNotFoundException: javax.jms.*` | JMS 코드 또는 provider가 Java EE 8 API 참조 | ActiveMQ/JMS API 조합 확인 |
| `NoSuchMethodError` in Spring | Spring Framework patch line 혼재 | dependency tree와 alignment 확인 |
| `NoSuchMethodError` in Hibernate | Hibernate 5/6 혼재 또는 legacy entitymanager | `hibernate-entitymanager` 제거, ORM 6 단일화 |
| `Unable to find taglib` | old TLD 또는 JSTL runtime 누락 | JSP taglib를 `jakarta.tags.*`로 전환 |
| `No implementation was created for ...Mapper` | MapStruct가 Entity compile 오류를 감싼 현상 | compile 로그 첫 Entity/QueryDSL 오류 확인 |
| `InaccessibleObjectException` | Java 17 module access 제한 | 라이브러리별 `--add-opens` VM option 적용 |
| `javax.resource` compile 오류 | JCA API namespace와 vendor jar 불일치 | vendor compatibility 결정 후 adapter 격리 |
| Adapter start 실패 후 context 실패 | lifecycle bean이 context 초기화 중 adapter를 시작 | Adapter 로그와 Spring bean stacktrace를 같이 확인 |
| JSP에서 `javax.naming` 발견 | 오류가 아닐 수 있음 | JNDI 유지 대상 |
| JSP에서 `javax.sql` 발견 | 오류가 아님 | DataSource 유지 대상 |
| RMI proxy/exporter class 없음 | Spring 6에서 `org.springframework.remoting.rmi.*` 제거 | common의 호환 `RmiProxyFactoryBean`, `RmiServiceExporter` 포함 여부와 package 경로 확인 |
| Session cache peer 복제 실패 | Ehcache 2 RMI factory를 Ehcache 3에서 그대로 기대 | `SessionCachePeerService`, `TimeoutNaming`, RMI registry URL, peer 목록, `CustomRMICacheEventListener` 등록 확인 |
| OAuth token 발급 실패 | Spring Security 6 Authorization Server 구성 누락 또는 filter order 충돌 | `SecurityFilterChain`, `AuthorizationServerSettings`, `RegisteredClientRepository`, `JWKSource`, `OAuthTokenLoggingFilter` bean 확인 |
| QueryDSL join compile 오류 | QueryDSL 6에서 연관 경로 join 해석이 엄격해짐 | 연관 path join을 직접 join + alias 방식으로 수정 |
| PostgreSQL `text` 조회 시 CLOB 관련 오류 | JSON/TEXT 컬럼을 `@Lob`로 매핑 | `@Lob` 제거, text column definition 또는 custom PostgreSQL dialect 확인 |
| `web.xml` descriptor 기준 혼선 | 실제 v4.17은 Jakarta namespace + Servlet 5.0 descriptor | 5.0 기준으로 재현 검증하고, 6.0 상향은 별도 smoke test로 분리 |


## 15. 참고 자료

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
