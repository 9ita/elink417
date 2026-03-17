# EMS Migration Change Guide

## 범위

- 이 문서는 `C:\Users\heon1\eLink_v4.17\v4.17\elink-ems` 기준으로, 이번 작업 동안 내가 직접 적용한 변경만 정리한 문서다.
- 이미 작업 트리에 존재하던 다른 변경은 제외했다.
- 순서는 실제 작업 흐름 기준으로 정리했다.
- 상태는 `현재 유지`, `시도 후 원복`, `프로젝트 외 임시 반영`으로 구분했다.

## 1. 현재 유지 중인 변경

### 1.1 빌드/의존성 정리

파일: `build.gradle`

- Java toolchain을 JDK 17로 변경했다.
- Spring 계열을 Spring 6 라인으로 올렸다.
  - `springVersion = 6.2.15`
  - `spring-data-jpa = 3.5.9`
- Hibernate 계열을 Hibernate 6 라인으로 올렸다.
  - `hibernate-core = 6.6.42.Final`
  - `hibernate-envers = 6.6.42.Final`
  - `hibernate-validator = 8.0.3.Final`
- Querydsl을 Jakarta 대응 라인으로 교체했다.
  - `io.github.openfeign.querydsl:querydsl-jpa`
  - `querydsl-apt ... :jakarta`
- Tomcat 10.1/Jakarta 대응용 API를 추가했다.
  - `jakarta.servlet-api`
  - `jakarta.servlet.jsp-api`
  - `jakarta.servlet.jsp.jstl-api`
  - `jakarta.jms-api`
  - `jakarta.transaction-api`
  - `jakarta.annotation-api`
- JDK 17에서 빠진 JAXB 런타임을 추가했다.
  - `jakarta.xml.bind-api`
  - `jaxb-runtime`
- Oracle 19c JDBC 의존성을 추가했다.
  - `ojdbc8:19.3.0.0`
  - `orai18n:19.3.0.0`
- `jaxen`을 `2.0.0`으로 올렸다.
  - 이유: Eclipse/Java 17에서 `org.w3c.dom` 클래스 충돌로 `WebSocketService.class`가 비정상 생성되던 문제 대응
- 구형 iBATIS 브리지 처리 방식을 바꿨다.
  - `libs/spring-orm-ibatis-4.1.4-1.0.jar`는 classpath에서 제외
  - `libs/spring-orm-ibatis-4.1.4-1.0-patched.jar`를 명시적으로 추가
- 캐시 관련 의존성은 정리했다.
  - `hibernate-jcache`, `cache-api`, `ehcache3`는 최종적으로 제거
  - `ehcache 2`만 남김
- WAR 생성 시 중복 라이브러리로 실패하지 않게 `duplicatesStrategy = EXCLUDE`를 넣었다.
- 테스트 의존성도 Jakarta/Spring Boot 3 라인에 맞춰 정리했다.

### 1.2 웹 애플리케이션 스펙 전환

파일: `WebContent/WEB-INF/web.xml`

- `javax` 기반 `web.xml` 스키마를 Jakarta Servlet 5.0 스키마로 교체했다.
- 기존 서블릿 이름과 URL 매핑은 유지했다.
  - `*.do`
  - `*.json`
  - `*.view`
  - `*.excel`
  - `*.file`
- 에러 페이지, welcome-file, JSP taglib 위치는 유지했다.

파일: `src/main/resources/META-INF/persistence.xml`

- JPA persistence 네임스페이스를 Jakarta Persistence 3.0으로 교체했다.

### 1.3 Spring XML 초기 부팅 보정

파일: `WebContent/WEB-INF/applicationContext.xml`

- `context:property-placeholder`는 유지했다.
- `ApplicationData.eaiDatasourceType`에 기본값을 넣었다.
  - `${eai.datasource.type:LOCAL}`
- `<import resource="applicationContext-datasource-...">`
- `<import resource="applicationContext-jdbc-...">`
  - 두 import 모두 `${eai.datasource.type:LOCAL}` 형태로 변경했다.
- `cache:annotation-driven`는 제거하고 주석만 남겼다.
  - 목적: Spring Cache 기능 전체 비활성화

파일: `WebContent/WEB-INF/env.properties`

- `hibernate.dialect`를 `org.hibernate.dialect.OracleDialect`로 변경했다.
- `eai.datasource.type=LOCAL` 기본값을 추가했다.

### 1.4 JDBC/JNDI 설정 변경

파일: `WebContent/META-INF/context.xml`

- Oracle JDBC driver class를 `oracle.jdbc.driver.OracleDriver`에서 `oracle.jdbc.OracleDriver`로 변경했다.
- Oracle URL 형식을 구형 SID 방식에서 서비스명 방식으로 변경했다.
- 현재 소스 기준 URL은 다음과 같다.
  - `jdbc:oracle:thin:@//192.168.10.117:1521/ORCLCDB`
- 대상 JNDI 리소스:
  - `jndi/DFEP_IIBAPP_N`
  - `jndi/DEAI_IFMPKG_N`

주의:

- 이 값은 로컬/환경별로 다시 맞춰야 한다.
- 작업 중 `XE`, `ORCLPDB1`, `ORCLCDB`를 오가며 점검했지만, 현재 소스에 남아 있는 값은 `192.168.10.117:1521/ORCLCDB`다.

### 1.5 JPA/Hibernate 설정 정리

파일: `WebContent/WEB-INF/applicationContext-jpa.xml`

- Spring XML namespace 정리를 했다.
- `com.eactive.eai.rms.common.cache..*` 패키지를 component-scan에서 제외했다.
- Hibernate 기본 설정을 Hibernate 6 기준으로 정리했다.
  - `hibernate.dialect` 기본 fallback 변경
  - `hibernate.generate_statistics=true`
  - `jakarta.persistence.schema-generation.*` 키 사용
- Hibernate cache는 최종적으로 껐다.
  - `hibernate.cache.use_second_level_cache=false`
  - `hibernate.cache.use_query_cache=false`
- 기존 `cacheManager`, `nativeCacheManager` XML bean 정의는 제거했다.
- 예전 Ehcache 연동 profile block도 제거했다.

### 1.6 Spring MVC/Servlet 레벨에서 캐시 관련 빈 제외

파일: `WebContent/WEB-INF/springapp-servlet.xml`

- `com.eactive.eai.rms.common.cache..*` 패키지를 스캔 제외했다.
- 목적: 캐시 관리 화면/컨트롤러 빈 자체를 올리지 않기 위함

파일:

- `WebContent/WEB-INF/applicationContext-jdbc-LOCAL.xml`
- `WebContent/WEB-INF/applicationContext-jdbc-API.xml`
- `WebContent/WEB-INF/applicationContext-jdbc-DEV.xml`
- `WebContent/WEB-INF/applicationContext-jdbc-PRD.xml`
- `WebContent/WEB-INF/applicationContext-jdbc-STG.xml`
- `WebContent/WEB-INF/applicationContext-jdbc-SWAPTEST.xml`

공통 변경:

- 각 JDBC 컨텍스트의 component-scan에 `com.eactive.eai.rms.common.cache..*` exclude-filter를 추가했다.
- 목적: `CacheCleanerImpl`, `EhcacheCacheCleanerImpl` 같은 캐시 빈이 JNDI/Ehcache bean 없이 생성되다가 죽는 문제 차단

### 1.7 멀티테넌시 / Hibernate 6 설정 클래스 수정

파일: `src/main/java/com/eactive/eai/rms/data/config/ConfigurableMultiTenantConnectionProvider.java`

- `MultiTenantConnectionProvider<String>` 제네릭 시그니처에 맞게 수정했다.
- Hibernate 6 인터페이스와 맞추는 주석을 추가했다.

파일: `src/main/java/com/eactive/eai/rms/data/config/MultitenantConfiguration.java`

- `javax.persistence.EntityManagerFactory`를 `jakarta.persistence.EntityManagerFactory`로 변경했다.
- Hibernate 5 키 대신 Hibernate 6 키로 변경했다.
  - `MultiTenancySettings.MULTI_TENANT_CONNECTION_PROVIDER`
  - `MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER`
- `@Qualifier("dataSource")`를 추가했다.
  - `entityManagerFactory`
  - `transactionManager`
  - `configurableMultiTenantConnectionProvider`
- Ehcache 연동 코드와 `Environment`/`instanceName` 처리 코드를 제거했다.

파일: `src/main/java/com/eactive/eai/rms/data/config/EMSTenantConfiguration.java`

- `javax.persistence.EntityManagerFactory`를 `jakarta.persistence.EntityManagerFactory`로 변경했다.
- Ehcache 연동 코드와 `Environment`/`instanceName` 처리 코드를 제거했다.
- `entityManagerFactoryForEMS`가 cacheManager 없이 Hibernate 속성만 사용하도록 정리했다.

파일: `src/main/java/com/eactive/eai/rms/kakao/rolling/RollingConfiguration.java`

- Hibernate 5 `AvailableSettings.MULTI_TENANT`/`hibernate.ejb.interceptor` 방식을 제거했다.
- Hibernate 6 기준으로 변경했다.
  - `MultiTenancySettings.*`
  - `JdbcSettings.STATEMENT_INSPECTOR`
- `CompositeHibernateInterceptor`를 `StatementInspector` 체인으로 연결했다.
- `@Qualifier("dataSource")`를 추가했다.
- Ehcache 연동 코드와 `Environment`/`instanceName` 처리 코드를 제거했다.

### 1.8 캐시 클리너 클래스의 호환성 수정

파일: `src/main/java/com/eactive/eai/rms/common/cache/jpa/ehcache/EhcacheCacheCleanerImpl.java`

- Spring 3/4 계열 `EhCacheCacheManager` 의존을 제거했다.
- `net.sf.ehcache.CacheManager`를 직접 주입받도록 바꿨다.
- Spring 6에서 제거된 `org.springframework.cache.ehcache.*` 의존 없이 동작하도록 수정했다.

파일: `src/main/java/com/eactive/eai/rms/common/cache/jpa/hibernate/HibernateCacheCleaner.java`

- `javax.persistence.EntityManagerFactory`를 `jakarta.persistence.EntityManagerFactory`로 변경했다.
- Hibernate 내부 구현체 `SessionFactoryImpl`, `CacheImplementor` 직접 접근을 제거했다.
- Hibernate 6 public API로 region 조회/evict 하도록 수정했다.

주의:

- 현재는 캐시 기능 자체를 XML에서 꺼둔 상태라, 이 두 클래스는 남아 있지만 런타임상 핵심 경로는 아니다.

### 1.9 최소 범위의 import/개행 정리

파일: `src/main/java/com/eactive/eai/rms/common/context/MonitoringContextImpl.java`

- `javax.annotation.PostConstruct`를 `jakarta.annotation.PostConstruct`로 변경했다.
- 중간에 넣었던 fallback 로직은 모두 원복했고, 현재 남은 실질 변경은 import 교체뿐이다.

파일: `src/main/java/com/eactive/eai/rms/common/login/MainController.java`

- `javax.servlet.*` import를 `jakarta.servlet.*`로 변경했다.
- 중간에 넣었던 로그인 성공 후 `serviceType` 보정 로직은 원복했다.
- 현재 남은 실질 변경은 import 교체뿐이다.

파일: `src/main/java/com/eactive/eai/rms/ext/kakaocard/cm/KakaoCardCmAbstractService.java`

- 현재 diff는 파일 마지막 개행만 남아 있다.
- 중간에 들어갔던 임시 로직은 원복 완료 상태다.

### 1.10 신규 추가 파일

파일: `src/main/java/org/springframework/core/NestedIOException.java`

- Spring 6에서 제거된 `org.springframework.core.NestedIOException`를 최소 구현으로 복원했다.
- 목적: 구형 `spring-orm-ibatis` 브리지 jar가 이 클래스를 여전히 참조하기 때문

파일: `src/main/java/org/springframework/orm/ibatis/SqlMapClientFactoryBean.java`

- 구형 `spring-orm-ibatis`가 Spring 6에서 깨지는 부분을 대체하기 위한 호환용 FactoryBean 구현
- 목적:
  - `NestedIOException` 제거 문제 우회
  - Spring 6에서 iBATIS bridge 초기화 유지

파일: `libs/spring-orm-ibatis-4.1.4-1.0-patched.jar`

- 위 호환 클래스를 포함하는 patched jar
- `build.gradle`에서 원본 브리지 jar 대신 이 jar를 사용하도록 바꿨다.

## 2. 시도했다가 원복한 변경

이 섹션은 "한때 넣었지만 최종 소스에는 남기지 않은 변경"이다.

### 2.1 로그인 흐름 보정

파일: `src/main/java/com/eactive/eai/rms/common/login/MainController.java`

- 한때 로그인 후 `redirect:/main.do?serviceType=...` 보정을 넣었다.
- `main.do`에서 서비스 타입 목록 방어 로직도 넣었다.
- 사용자 요청에 따라 모두 원복했다.

### 2.2 MonitoringContext fallback 보정

파일: `src/main/java/com/eactive/eai/rms/common/context/MonitoringContextImpl.java`

- 한때 `properties == null` 상황을 대비한 fallback 초기화 로직을 넣었다.
- 사용자 요청에 따라 원복했다.

### 2.3 top_04 메뉴 쿼리 호환성 보정

파일: `src/main/java/com/eactive/eai/rms/data/entity/man/menu/MenuService.java`

- Hibernate 6에서 서브쿼리 alias 충돌 가능성을 줄이기 위해 alias 분리 패치를 한 번 넣었다.
- 사용자 요청에 따라 원복했다.
- 따라서 현재 이 파일은 이번 작업 기준의 최종 변경 목록에서 제외한다.

### 2.4 캐시 어댑터 실험 후 삭제

한때 아래 파일을 새로 만들었다가 최종적으로 삭제했다.

- `src/main/java/com/eactive/eai/rms/common/cache/spring/EhcacheCache.java`
- `src/main/java/com/eactive/eai/rms/common/cache/spring/EhcacheCacheManager.java`
- `src/main/java/com/eactive/eai/rms/common/cache/spring/EhcacheCacheManagerFactoryBean.java`
- `src/main/resources/hibernate-ehcache.xml`

이 파일들은 Spring 6에서 사라진 `org.springframework.cache.ehcache.*`를 흉내내기 위한 실험용 어댑터였고, 최종적으로는 "캐시 비활성화" 쪽으로 방향을 바꾸면서 제거했다.

## 3. 프로젝트 외 임시 반영

아래는 `elink-ems` 소스가 아니라 Eclipse/WTP/Tomcat 런타임에 임시로 반영했던 내용이다.

- `.metadata/.plugins/org.eclipse.wst.server.core/tmp1/wtpwebapps/elink-ems/...`
  - 배포본 XML/클래스 직접 덮어쓰기
- `.metadata/.plugins/org.eclipse.wst.server.core/tmp1/conf/server.xml`
  - JNDI URL/driver 직접 수정
- `.metadata/.plugins/org.eclipse.debug.core/.launches/...`
  - `-Deai.datasource.type=LOCAL` 런치 파라미터 반영
- `bin/main`, `tmp1/WEB-INF/classes`
  - `WebSocketService.class`, `NestedIOException.class` 등 임시 교체

주의:

- 위 항목은 소스 가이드의 일부가 아니라, 당시 Eclipse 배포 캐시가 꼬여서 문제 확인용으로 직접 만진 런타임 파일이다.
- 다른 사람이 따라할 때는 되도록 소스/Gradle 반영 후 `Tomcat Stop -> Clean -> Publish -> Start` 절차로 처리하고, 배포본 직접 수정은 재현용 마지막 수단으로만 사용해야 한다.

## 4. 다른 사람이 그대로 따라할 때의 적용 순서

1. `build.gradle` 변경 반영
   - JDK 17
   - Spring 6 / Hibernate 6 / Jakarta 의존성
   - Oracle 19c JDBC
   - patched iBATIS jar 연결
2. `web.xml`, `persistence.xml`의 Jakarta namespace 전환
3. `applicationContext.xml`, `env.properties`에서 datasource placeholder 기본값 반영
4. `context.xml`의 Oracle driver/url를 대상 환경 기준으로 수정
5. `applicationContext-jpa.xml`에서 Hibernate cache/JCache 연동 제거 및 cache package scan 제외
6. `springapp-servlet.xml`, `applicationContext-jdbc-*.xml`에서 cache package/component scan 제외
7. `MultitenantConfiguration`, `EMSTenantConfiguration`, `ConfigurableMultiTenantConnectionProvider`, `RollingConfiguration`을 Hibernate 6 방식으로 정리
8. `NestedIOException.java`, `SqlMapClientFactoryBean.java`, patched jar 반영
9. `gradlew compileJava`, `gradlew war` 검증
10. Eclipse 사용 시 `Gradle Refresh -> Project Clean -> Tomcat Stop -> Clean/Publish -> Start`

## 5. 최종 상태 요약

- 캐시 기능은 현재 "설정 레벨에서 비활성화" 상태다.
- 로그인/화면 흐름을 바꾸는 임시 보정은 모두 원복했다.
- 현재 남아 있는 핵심은 `Jakarta 전환`, `Hibernate 6 호환`, `Oracle 19c JDBC`, `구형 iBATIS 호환 레이어`, `캐시 비활성화`다.
- `AdapterGroup.syscd`, `syncyn` 같은 최근 엔티티 컬럼은 DB 스키마와 따로 맞춰야 한다. 이 문서는 소스 변경 가이드이지 DB DDL 가이드는 아니다.
