package com.eactive.eai.common.activemq;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.routing.RouteKeys;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import org.apache.activemq.broker.region.policy.PolicyEntry;
import org.apache.activemq.broker.region.policy.PolicyMap;
import org.apache.activemq.command.ActiveMQQueue;
import org.apache.activemq.pool.PooledConnectionFactory;
import org.apache.activemq.usage.SystemUsage;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import java.util.Properties;

public class AmqPooledConnectionFactory {
	public static String CONNECTION_URI = "vm://localhost?broker.persistent=false&broker.useJmx=true&jms.useAsyncSend=true&jms.prefetchPolicy.all=0";

	private static final AmqPooledConnectionFactory instance = new AmqPooledConnectionFactory();

	private PooledConnectionFactory pooledConnectionFactory;

	public static AmqPooledConnectionFactory getInstance() {
		return instance;
	}

	private AmqPooledConnectionFactory() {
		createNewFactory();
	}

	public Connection getConnection() throws JMSException {
		return pooledConnectionFactory.createConnection();
	}

	private void createNewFactory() {
		PropManager pmanager = PropManager.getInstance();
		String limitUse = pmanager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_QUEUE_LIMIT_USE);

		boolean useQueueLimit = false;
		try {
			useQueueLimit = Boolean.parseBoolean(limitUse);
		} catch (Exception ex) {
		}

		if (useQueueLimit) {
			String totalMemory = pmanager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_QUEUE_TOTAL_MEMORY);
			String individualMemory = pmanager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_QUEUE_INDIVIDUAL_MEMORY);

			int iTotal = 200;
			try {
				iTotal = Integer.parseInt(totalMemory);
			} catch (NumberFormatException e) {

			}
			int iIndivisual = 40;
			try {
				iIndivisual = Integer.parseInt(individualMemory);
			} catch (NumberFormatException e) {

			}
			// 브로커 서비스 생성
			BrokerService broker = new BrokerService();

			// 브로커 기본 설정
			broker.setPersistent(false); // 비영구 모드
			broker.setUseJmx(true);

			// 2. 브로커 전체 메모리 제한 설정 (전체 메시지 크기 제한)
			SystemUsage systemUsage = new SystemUsage();
			systemUsage.getMemoryUsage().setLimit(iTotal * 1024 * 1024);  // 전체 메모리 제한 MB
			systemUsage.getStoreUsage().setLimit(0);  // 스토리지 사용 비활성화
			systemUsage.getTempUsage().setLimit(0);    // 임시 저장소 사용 비활성화
			systemUsage.setSendFailIfNoSpace(true);  //중요설정
			broker.setSystemUsage(systemUsage);


			// 큐 정책 생성
			PolicyMap policyMap = new PolicyMap();
			PolicyEntry policyEntry = new PolicyEntry();

			// 중요: 개별 큐 메모리 제한 설정
			policyEntry.setMemoryLimit(iIndivisual * 1024 * 1024); // MB
			policyEntry.setProducerFlowControl(true); //중요설정
			policyEntry.setAdvisoryWhenFull(true);


			// 모든 큐에 정책 적용
			policyMap.put(new ActiveMQQueue(">"), policyEntry);
			broker.setDestinationPolicy(policyMap);

			// 브로커 시작
			try {
				broker.addConnector("vm://localhost");
				broker.start();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory(CONNECTION_URI);
		connectionFactory.setTrustAllPackages(true);
		if (useQueueLimit) {
			connectionFactory.setProducerWindowSize(0);  //limit때문에 추가됨
			connectionFactory.setSendTimeout(5_000);     //limit때문에 추가됨
		}

		// Create a PooledConnectionFactory and set some configuration options
		pooledConnectionFactory = new PooledConnectionFactory();
		pooledConnectionFactory.setConnectionFactory(connectionFactory);

		setConnectionProperties();

		pooledConnectionFactory.start();
	}

	private PooledConnectionFactory setConnectionProperties() {
		Properties props = PropManager.getInstance().getProperties(RouteKeys.GROUP_NAME);
		int maxConnection = Integer
				.parseInt(props.getProperty(RouteKeys.ROUTING_QUEUE_CONNECTION_FACTORY_MAXCONNECTION, "5"));

		long expiryTimeout = Long
				.parseLong(props.getProperty(RouteKeys.ROUTING_QUEUE_CONNECTION_FACTORY_EXPIRYTIMEOUT, "0"));

		int idleTimeout = Integer
				.parseInt(props.getProperty(RouteKeys.ROUTING_QUEUE_CONNECTION_FACTORY_IDLETIMEOUT, "30000"));

		pooledConnectionFactory.setMaxConnections(maxConnection);
		pooledConnectionFactory.setIdleTimeout(idleTimeout);
		pooledConnectionFactory.setExpiryTimeout(expiryTimeout);

		return pooledConnectionFactory;
	}

	public PooledConnectionFactory reload() {
		return setConnectionProperties();
	}

}
