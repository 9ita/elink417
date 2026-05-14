# 미사용 Dependencies 분석 결과

## 범위와 판정 기준

대상은 `elink-ems`와 `elink-online-multi` 하위 Gradle 모듈이다. `build.gradle`의 `api`, `implementation`, `compileOnly`, `runtimeOnly`, `fileTree` 유입 jar를 기준으로 보았고, 테스트 전용 의존성은 본문 삭제 후보에서 제외했다.

Gradle wrapper 기준으로 `com.autonomousapps.dependency-analysis` 1.32.0의 `buildHealth --continue`를 실행해 main variant 리포트를 확보했다. 전체 `buildHealth`는 기존 테스트 소스의 `javax.persistence`, 구 Hibernate `SchemaExport`, `javax.servlet`/`jakarta.servlet` 혼재 문제로 final 단계 일부가 실패했다. 따라서 판정은 main bytecode 분석, `build.gradle` 선언, `src/main`, `WebContent`, XML, JSP, properties 문자열 검색을 교차 검증한 결과다.

정적 분석에서 unused로 보이더라도 JDBC driver, JSTL, Spring XML namespace, Quartz XML, JCache provider, logging bridge, ServiceLoader provider는 실제 런타임 근거가 있으면 삭제 후보에서 제외했다.

## 삭제 후보

| 모듈 | 선언 위치 | dependency | 근거 | 조치 |
|---|---:|---|---|---|
| `elink-ems` | `elink-ems/build.gradle:114` | `files("libs/eai-bap-client.jar")` | `:113`의 `fileTree(dir: 'libs')`가 동일 jar를 이미 포함한다. jar 자체는 `FEPClient` 사용이 있으므로 삭제 대상이 아니다. | 명시 중복 선언만 삭제 |
| `elink-ems` | `elink-ems/build.gradle:175` | `net.sf.json-lib:json-lib-ext-spring:1.0.2` | EMS main/WebContent에서 `net.sf.json` 사용 흔적 없음. 구 servlet API transitive를 끌어오는 위험도 있음. | 삭제 |
| `elink-ems` | `elink-ems/build.gradle:181` | `com.sun.xml.messaging.saaj:saaj-impl:3.0.4` | `jakarta.xml.soap`, `javax.xml.soap`, SAAJ 사용 흔적 없음. 분석상 ServiceLoader provider만 존재. | 삭제. 단, 외부 설정으로 SOAP factory를 직접 로딩하지 않는지 배포 설정 확인 |
| `elink-ems` | `elink-ems/build.gradle:203` | `org.aspectj:aspectjtools:1.9.25.1` | EMS는 `aspectjrt`와 Spring AOP/XML을 사용하지만 `ajc`, weaving tool, `org.aspectj.tools` 사용 없음. | 삭제. `aspectjrt`는 유지 |
| `elink-ems` | `elink-ems/build.gradle:213-215`, `:218` | `activemq-broker`, `activemq-client`, `activemq-console`, `activemq-spring` | EMS main/WebContent에 ActiveMQ 직접 import/XML 없음. ActiveMQ 사용은 `elink-online-common`, `elink-online-emsclient` 쪽에 존재한다. | EMS 직접 선언 삭제 |
| `elink-ems` | `elink-ems/build.gradle:219` | `jakarta.jms:jakarta.jms-api:3.1.0` | EMS 직접 JMS 사용 없음. JMS 사용은 `elink-online-common` 쪽이다. | EMS 직접 선언 삭제 |
| `elink-ems` | `elink-ems/build.gradle:220` | `com.rabbitmq:amqp-client:5.18.0` | EMS 직접 RabbitMQ 사용 없음. RabbitMQ 사용은 `elink-online-common`의 `FCRabbitMqReceiver`다. | EMS 직접 선언 삭제 |
| `elink-ems` | `elink-ems/build.gradle:225` | `org.snmp4j:snmp4j:1.10.1` | EMS 직접 SNMP 사용 없음. SNMP 사용은 `elink-online-common`에 존재한다. | EMS 직접 선언 삭제 |
| `elink-ems` | `elink-ems/build.gradle:227` | `org.apache.mina:mina-filter-ssl:1.1.6` | EMS는 `mina-core` 및 XML 기반 MINA integration 흔적은 있으나 `SSLFilter`/SSL filter 사용 없음. | 삭제. `mina-core`는 유지 |
| `elink-ems` | `elink-ems/build.gradle:236` | `commons-cli:commons-cli:1.1` | EMS main/WebContent 사용 흔적 없음. | 삭제 |
| `elink-ems` | `elink-ems/build.gradle:237` | `org.apache.commons:commons-pool2:2.12.1` | EMS main/WebContent 사용 흔적 없음. | 삭제 |
| `elink-ems` | `elink-ems/build.gradle:239` | `commons-beanutils:commons-beanutils:1.11.0` | EMS main/WebContent 사용 흔적 없음. `json-lib-ext-spring` 제거 시 direct 필요성도 사라진다. | 삭제 |
| `elink-ems` | `elink-ems/build.gradle:154-155` | `software.amazon.awssdk:sso`, `software.amazon.awssdk:sts` | EMS는 `S3Client`만 직접 사용한다. `sso`, `sts` API 직접 사용 흔적 없음. | 운영 credential chain에서 SSO/STS profile을 쓰지 않으면 삭제. 보안 핀 목적이면 `constraints`로 이전 |
| `elink-online-multi` | `elink-online-multi/build.gradle:121` | `org.springframework:spring-jdbc` | root module main/WebContent 직접 사용 없음. Spring JDBC 사용은 `elink-online-common`, `elink-online-emsclient`, EMS에 존재한다. | root 직접 선언 삭제 |
| `elink-online-multi` | `elink-online-multi/build.gradle:122` | `org.springframework:spring-aspects` | root module에 `context:spring-configured`, `org.springframework.aspects` 사용 없음. | root 직접 선언 삭제 |
| `elink-online-multi` | `elink-online-multi/build.gradle:125` | `org.apache.mina:mina-filter-ssl:1.0.10` | root module 직접 사용 없음. `SSLFilter` 사용은 `elink-online-common`에 있고 common이 별도 선언한다. | root 직접 선언 삭제 |
| `elink-online-multi` | `elink-online-multi/build.gradle:134` | `org.bouncycastle:bcpkix-jdk18on:1.78.1` | root/common/core/emsclient main에서 `org.bouncycastle` 직접 사용 없음. | 삭제. 단, 취약점 회피용 버전 핀이면 `implementation`이 아니라 Gradle `constraints`로 이전 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:88` | `org.springframework:spring-orm` | common main에서 `org.springframework.orm` 직접 사용 없음. ORM 설정은 root/EMS 애플리케이션 XML에 존재한다. | common 직접 선언 삭제. root/EMS의 ORM 선언은 유지 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:90` | `org.springframework:spring-aspects` | common main/XML에 Spring aspects 사용 없음. | 삭제 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:93`, `:171` | `jakarta.resource:jakarta.resource-api:2.0.0` | common source는 `javax.resource.NotSupportedException`을 사용하고 `jakarta.resource` 사용은 없음. | `jakarta.resource-api` 두 선언 삭제. `javax.resource-api:1.7` 유지 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:103` | `io.github.resilience4j:resilience4j-core:1.7.1` | 직접 사용 없음. `resilience4j-circuitbreaker`, `resilience4j-micrometer`가 필요한 core를 transitively 제공한다. | 직접 선언 삭제 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:135` | `com.squareup.okio:okio-jvm:3.4.0` | common main 직접 사용 없음. Kubernetes client transitive 보안 핀 성격으로 보임. | 삭제 또는 `constraints`로 이전 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:136` | `com.google.protobuf:protobuf-java:3.25.6` | common main 직접 사용 없음. Kubernetes client transitive 보안 핀 성격으로 보임. | 삭제 또는 `constraints`로 이전 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:155` | `org.yaml:snakeyaml:1.30` | common main 직접 사용 없음. 실제 resolved version은 Kubernetes 경로에서 2.0으로 올라간다. | 직접 선언 삭제. 보안 핀이면 `constraints` 사용 |
| `elink-online-core` | `elink-online-multi/elink-online-core/build.gradle:80` | `io.github.openfeign.querydsl:querydsl-jpa` | core main에 `com.querydsl` 사용 없음. JPA entity도 core-jpa에 위치한다. | 삭제 |
| `elink-online-core` | `elink-online-multi/elink-online-core/build.gradle:86-88` | `spring-orm`, `spring-jdbc`, `spring-aspects` | core main에 해당 직접 사용 없음. `spring-context-support`는 실제 사용하므로 제외. | 세 항목 삭제 |
| `elink-online-core` | `elink-online-multi/elink-online-core/build.gradle:94` | `com.rabbitmq:amqp-client:5.18.0` | core main 직접 사용 없음. RabbitMQ 실제 사용은 `elink-online-common`의 `FCRabbitMqReceiver`다. | core에서 삭제하고 common으로 이동 선언 |
| `elink-online-core` | `elink-online-multi/elink-online-core/build.gradle:101` | `jakarta.interceptor:jakarta.interceptor-api:2.1.0` | core main 직접 사용 없음. | 삭제 |
| `elink-online-core-jpa` | `elink-online-multi/elink-online-core-jpa/build.gradle:91-94` | `spring-orm`, `spring-jdbc`, `spring-aspects`, `spring-context-support` | 동일 파일 `:155-158`에서 전역 exclude되어 실제 classpath에 들어오지 않는 죽은 선언이다. | 선언 삭제 |
| `elink-online-core-jpa` | `elink-online-multi/elink-online-core-jpa/build.gradle:100` | `org.hibernate.orm:hibernate-jcache` | core-jpa source에 JCache 사용 없음. JCache provider는 root/EMS 애플리케이션 설정의 런타임 관심사다. | core-jpa API에서 제거. root/EMS runtime 선언은 유지 |
| `elink-online-core-jpa` | `elink-online-multi/elink-online-core-jpa/build.gradle:101` | `org.hibernate:hibernate-validator:8.0.3.Final` | core-jpa source에 `org.hibernate.validator` 직접 사용 없음. Bean Validation provider는 애플리케이션 런타임 관심사다. | core-jpa API에서 제거하거나 app runtime으로 이동 |
| `elink-online-core-jpa` | `elink-online-multi/elink-online-core-jpa/build.gradle:103` | `org.springframework.data:spring-data-envers:3.5.9` | `org.springframework.data.envers`, `RevisionRepository`, `EnableEnversRepositories` 사용 없음. `hibernate-envers` annotation은 별도 사용 중이다. | 삭제. `hibernate-envers`는 유지 |
| `elink-online-core-jpa` | `elink-online-multi/elink-online-core-jpa/build.gradle:104` | `org.aspectj:aspectjweaver:1.9.7` | weaving 설정과 직접 사용 없음. | 삭제 |
| `elink-online-emsclient` | `elink-online-multi/elink-online-emsclient/build.gradle:38` | `org.springframework:spring-orm` | emsclient main/resources 직접 사용 없음. | 삭제 |
| `elink-online-emsclient` | `elink-online-multi/elink-online-emsclient/build.gradle:40` | `org.springframework:spring-aspects` | emsclient main/resources 직접 사용 없음. | 삭제 |
| `elink-online-transformer` | `elink-online-multi/elink-online-transformer/build.gradle:82` | `io.github.openfeign.querydsl:querydsl-jpa` | transformer main에 `com.querydsl`, JPA entity, repository 사용 없음. | 삭제 |
| `elink-online-transformer` | `elink-online-multi/elink-online-transformer/build.gradle:96` | `javax.cache:cache-api:1.1.1` | transformer main은 Ehcache API를 직접 사용하지만 `javax.cache` 사용 없음. | 삭제. `org.ehcache:ehcache`는 유지 |

## 대체 또는 범위 축소 후보

| 모듈 | 선언 위치 | 현재 선언 | 근거 | 권장 조치 |
|---|---:|---|---|---|
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:82` | `querydsl-jpa` | common은 `QRollingSuffix` 등 Querydsl generated type을 사용하지만 `JPAQuery` 계열 직접 사용은 없음. | `querydsl-jpa` 대신 `querydsl-core`를 직접 선언하는 방향 검토 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:95` | `activemq-spring` | common source는 `ActiveMQConnectionFactory`, `BrokerService`, `PolicyEntry`, `PooledConnectionFactory`를 사용한다. `activemq-spring` 자체 API 사용이 아니라 transitive에 의존 중이다. | `activemq-client`, `activemq-broker`, `activemq-pool` 또는 `activemq-jms-pool`로 명시화 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:102` | `bucket4j-jcache` | common source는 `Bucket4j`, `Bandwidth`, `LocalBucket` 등 local bucket API만 사용한다. `io.github.bucket4j.grid.jcache` 사용 없음. | JCache bucket을 쓰지 않으면 `bucket4j-core`로 변경 |
| `elink-online-common` | `elink-online-multi/elink-online-common/build.gradle:130` | `xnio-nio` as `api` | compile 사용은 없고 XNIO provider ServiceLoader 용도다. | `api`가 아니라 `runtimeOnly`로 축소 |
| `elink-online-multi` | `elink-online-multi/build.gradle:149-153` | SLF4J bridge, `slf4j-api`, `logback-ecs-encoder` | root module main에서는 직접 사용 없음. logging 구현과 encoder 사용은 core/common 쪽에 존재한다. | WAR 런타임에 필요한 항목만 root `runtimeOnly`로 남기고 중복 `implementation` 제거 |
| `elink-online-multi` | `elink-online-multi/build.gradle:156` | `org.ehcache:ehcache` | root JPA XML은 JCache provider가 필요하지만 Ehcache 직접 import는 common/transformer 쪽이다. | provider 소유 모듈로 이동하거나 root는 `runtimeOnly`로 축소 |

## fileTree 유입 private jar 후보

| 위치 | jar | 근거 | 조치 |
|---|---|---|---|
| `elink-online-multi/libs` | `jep-4.j18-md-1.0.jar` | repo 전체에서 `org.lsmp.djep` 사용 흔적 없음. | 삭제 또는 `fileTree`에서 제외 |
| `elink-online-multi/elink-online-transformer/libs` | `jep-4.j18-md-1.0.jar` | transformer main/test 모두 `org.lsmp.djep` 사용 흔적 없음. dependency-analysis에서도 unused. | 삭제 또는 `fileTree`에서 제외 |
| `elink-online-multi/elink-online-common/libs` | `Egloan_aes-1.0.jar` | `EgloanToKookmin`, `Egloan` 사용 흔적 없음. dependency-analysis에서도 unused. | 삭제 또는 `fileTree`에서 제외 |
| `elink-online-multi/libs` | `backport-util-concurrent-1.0.jar` | Maven `backport-util-concurrent:3.0`도 별도 선언되어 있고 root main에서 local jar 사용 없음. | Maven 3.0으로 컴파일 검증 후 local jar 제거 검토 |

삭제 후보에서 제외한 private jar는 근거가 있다. `ExafeiE2E-1.0.jar`는 `kr.co.extrus.exafe.ie2e.ExafeiE2E`, `jeus-1.0.jar`는 `jeus.transaction.TxHelper`, `webt*`는 `tmax.webt.jeus.TmaxXid`, `scphost-1.0.jar`는 `com.penta.scphost.ScpHostEcod`, `xdsp_java-1.0.jar`는 `com.softforum.xdbe` 사용이 확인된다. `json-simple`과 custom `mina-core`도 main/JSP에서 직접 사용된다.

## 삭제 보류 항목

아래 항목은 dependency-analysis에서 unused 또는 runtime-only로 보일 수 있으나 코드/XML/JSP/런타임 근거가 있어 이번 삭제 목록에서 제외했다.

| 모듈 | dependency | 유지 근거 |
|---|---|---|
| `elink-ems` | `spring-aspects` | `WebContent/WEB-INF/applicationContext*.xml`의 `<context:spring-configured />`가 Spring aspects를 요구한다. |
| `elink-ems` | `spring-aop`, `aspectjrt` | `<aop:aspectj-autoproxy/>`, `<aop:config>`, `org.aspectj.lang.*` 기반 Aspect 코드가 존재한다. |
| `elink-ems`, `elink-online-multi` | `spring-orm` | JPA XML/Java config에서 `LocalContainerEntityManagerFactoryBean`, `JpaTransactionManager`, `SharedEntityManagerBean` 사용. |
| `elink-ems`, `elink-online-multi`, `elink-online-core`, `elink-online-emsclient` | `spring-context-support` | Quartz XML, `SchedulerFactoryBean`, `QuartzJobBean` 사용. 단, core-jpa의 선언은 exclude되어 죽은 선언이라 삭제 후보다. |
| `elink-ems`, `elink-online-multi` | JSTL API/runtime | JSP taglib와 `jakarta.tags` 사용이 존재한다. |
| `elink-ems`, `elink-online-multi` | PostgreSQL, Oracle, H2 drivers | XML datasource `driverClassName` 또는 local/runtime profile 용도다. |
| `elink-ems`, `elink-online-multi`, `elink-online-common`, `elink-online-transformer` | Ehcache/JCache 관련 provider | EMS/root JPA XML과 common/transformer cache 코드에서 사용된다. 단, transformer의 `javax.cache-api`는 직접 사용이 없어 삭제 후보다. |
| `elink-online-common` | `javax.cache:cache-api` | Ignite session code가 `javax.cache.*`를 직접 사용한다. |
| `elink-online-common` | `spring-security-config`, `spring-security-web`, OAuth2 authorization/resource server 관련 | root authserver config와 `SecurityFilterChain`, `BearerTokenAuthenticationEntryPoint`, `RegisteredClient` 사용이 존재한다. |
| `elink-online-common` | `mina-filter-ssl` | `SocketAdapterClient`, `SocketAdapterServer`에서 `org.apache.mina.filter.SSLFilter` 직접 사용. root의 중복 선언만 삭제 후보다. |
| `elink-online-emsclient` | `spring-context-support` | `applicationContext-agent-*.xml`에서 Quartz factory bean 사용. dependency-analysis bytecode만 보면 누락되는 XML 사용처다. |

## 권장 정리 순서

1. EMS의 직접 미사용 선언과 transformer/core/core-jpa의 명확한 dead declaration부터 제거한다.
2. RabbitMQ는 core에서 common으로 이동하고, ActiveMQ는 `activemq-spring` transitive 의존 대신 실제 import 기준 artifact로 명시한다.
3. `okio`, `protobuf`, `snakeyaml`, `bcpkix`, AWS `sso/sts`처럼 보안 핀 성격의 의존성은 application dependency가 아니라 `constraints`로 관리한다.
4. 정리 후 wrapper로 main compile과 WAR 구성을 먼저 검증한다.

검증 명령 예시는 다음과 같다.

```powershell
.\gradlew.bat :elink-ems:compileJava :elink-online-multi:compileJava :elink-online-multi:elink-online-common:compileJava :elink-online-multi:elink-online-core:compileJava :elink-online-multi:elink-online-core-jpa:compileJava :elink-online-multi:elink-online-emsclient:compileJava :elink-online-multi:elink-online-transformer:compileJava
.\gradlew.bat :elink-ems:war :elink-online-multi:war
```
