# eLink ONLINE
eLink 온라인 거래처리 시스템으로 실시간으로 메시지 통신하는 전반적인 처리를 수행한다.<br>
eLink 코어 및 통신, 변환 모듈을 참조하며, 각 사이트 별 커스텀 로직은 본 모듈에 작성하여 개발을 수행한다.

### 프로젝트 구성 명령어
```
# clone project
git clone https://git.eactive.synology.me:8090/elink/v4.5-beta/elink-online-multi.git
cd elink-online-multi
git checkout woori-ofep
# submodule sync
git submodule sync --recursive
git submodule update --init --recursive
# submodule branch change to woori-ofep
git submodule foreach git checkout woori-ofep
git submodule foreach git pull origin woori-ofep
```


### 참조 eLink 모듈

eLink 모듈을 참조하여 구성되어있다.

| 이름                     | 버전         | 설명                                           |
| ------------------------ | ------------ | ---------------------------------------------- |
| elink-online-core        | 4.5-SNAPSHOT | 코어 모듈로 인터페이스 클래스 정의             |
| elink-online-transformer | 4.5-SNAPSHOT | 변환 모듈로 메시지 및 변환 관련 클래스 정의    |
| elink-online-adapter     | 4.5-SNAPSHOT | 어댑터 모듈로 통신에 필요한 어댑터 클래스 정의 |
| elink-online-common      | 4.5-SNAPSHOT | 나머지 공통 프로그램이 정의되어있다            |
| elink-online-emsclient   | 4.5-SNAPSHOT | ems와 통신하기 위한 모듈                       |



### TOMCAT 기동 옵션 참조

```
-Deai.jdbc.Name=jndi/DFEP_IIBAPP_N 
-Dinst.Name=fepOnlSvr99 
-Deai.systemtype=FEP 
-Deai.tableowner=fep 
-Deai.systemmode=D 
-Deai.rmiport=30212 
-Deai.rmiserviceport=30211
-Dfile.encoding=utf-8
```
### TOMCAT 기동 옵션 추가 - 샘플
```
-Dinst.Port=30210 
-Dscalable=false 
-Duse.internal.queue=true 
-Dlogger.async.active=true 
-Djava.net.preferIPv4Stack=true
```

항목 설멍

```
eai.rmiport, eai.rmiserviceport : Spring RMI를 사용하는 port 정보
scalable : 클라우드 환경 여부, true 일 경우 서버 정보를 기동시 자동 등록
use.internal.queue : JMS 큐대신 내부 ActiveMQ 사용
logger.async.active : 비동기 로그 처리 여부, false일 경우 DB저장시 Sync 처리
```


### StandardMessage WebApp 외부 설정파일 지정 방법
지정하지 않은 경우 resources의 파일을 참고함.

```
-Dstandard.message.config=D:/workspace/MessageGenerator/resources/standard-message-config.properties
```


### Gateway 기능 적용 방법
Inbound 요청을 Outbound로 bypass<br>
.동일 session으로 응답: Socket Inboud 속성이 IOBound의 경우 Adapter Group 설정(동일 세션 사용여부(Socket IOBOUND))<br>
.pair adapter: Inbound Adapter Group(IN/OUT pair Adapter 사용 여부) 및 Adapter property(PAIR_ADAPTER) 설정 시 지정 Adapter로 응답<br>
.failover 및 요청 instance로 응답<br>

```
-Deai.systemtype=GW
-Dspring.profiles.active=GW <-- 설정 시 active profile(GW) 동작 - applicationContext.xml
-Djava.rmi.server.hostname=xxx.xxx.xxx.xxx <-- rmi serer 정보 잘못 가져올 경우(필요시)
```

위 설정 활성화 위해서는 ems /WebContent/WEB-INF/applicationContext-jdbc-LOCAL.xml에 아래와 같이 설정<br>

```
        <entry
          key="GW"
          value-ref="GW" />
```

*tseaiad01 table column 추가<br>
```
ALTER TABLE gw.tseaiad01 ADD linkedadaptergroup varchar(50) NULL; --연관 어댑터 그룹명
ALTER TABLE gw.tseaiad01 ADD samesessionyn varchar(1) NULL; --동일 세션 사용여부(Socket IOBOUND)
ALTER TABLE gw.tseaiad01 ADD pairadapteryn varchar(1) NULL; --IN/OUT pair Adapter 사용 여부
```