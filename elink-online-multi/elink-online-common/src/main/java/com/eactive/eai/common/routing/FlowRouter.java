package com.eactive.eai.common.routing;

import java.util.Properties;

import com.eactive.eai.common.activemq.AmqPooledConnectionFactory;
import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.Keys;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.JMSSender;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.env.ElinkConfig;
import com.ext.eai.common.stdmessage.STDMessageKeys;

public class FlowRouter {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	public static final String FRROUTER_ERROR_INVALID = "RECEAICFR000"; // Routing Info 오류
	public static final String FRROUTER_ERROR_JPD = "RECEAICFR001"; // 호출 오류
	public static final String FRROUTER_ERROR_QUEUE = "RECEAICFR002"; // FC Async Queue 메시지 송신 오류
	public static final String FRROUTER_ERROR_TOPIC = "RECEAICFR003"; // SA 패턴의 응답메시지 전송 오류

	private static String instPostfix = "";

	static {
		String serverName = System.getProperty(Keys.SERVER_KEY);
		if (serverName != null && serverName.length() > 2) {
			instPostfix = "_" + EAIServerManager.getInstance().getInstId();
		}
	}

	public static EAIMessage process(EAIMessage eaiMessage, Properties prop) throws Exception {
		RoutingVO routingVO = RoutingManager.getInstance().getRoutingVO(eaiMessage.getFlwCntlRtnNm());
		EAIMessage rtnMsg = null;

		String route_type = prop.getProperty(RouteKeys.ROUTING_TYPE);

		String guidLogPrefix = "FlowRouter] GUID[" + eaiMessage.getMapper().getGuid(eaiMessage.getStandardMessage())
				+ "] UUID[" + eaiMessage.getSvcOgNo() + "] ";

		if (RouteKeys.ROUT_CALL.equals(route_type)) {
			String serviceURI = routingVO.getSyncRoutingPath();
			boolean isLocal = true;
			try {
				rtnMsg = ElinkESBProcessProxy.callElinkESBProcess(serviceURI, eaiMessage, isLocal, prop);
			} catch (Exception e) {
				if (logger.isError())
					logger.error(guidLogPrefix + " process.JPD Error. JPD Name [" + serviceURI + "]- " + e.getMessage(),
							e);
				throw new Exception(ExceptionUtil.getErrorCode(e, FRROUTER_ERROR_JPD));
			}
		} else if (RouteKeys.ROUT_QUEUE.equals(route_type)) {
			PropManager propManager = PropManager.getInstance();
			String queueConFactory = propManager.getProperty(RouteKeys.GROUP_NAME,
					RouteKeys.ROUTING_QUEUE_CONNECTION_FACTORY);
			if (queueConFactory == null || ElinkConfig.isUseInternalQueue()) {
				queueConFactory = AmqPooledConnectionFactory.CONNECTION_URI;
			}

			String telgmDmndDstcd = eaiMessage.getMapper().getSendRecvDivision(eaiMessage.getStandardMessage()); // S|R
			String routeQueueName = "";

			routeQueueName = routingVO.getAsynRoutingPath();

			if (StringUtils.isBlank(routeQueueName) || routeQueueName.startsWith("com.elink.eai.common")) {
				if (STDMessageKeys.SEND_RECV_CD_SEND.equals(telgmDmndDstcd)) {
					routeQueueName = propManager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_QUEUE);
				} else {
					routeQueueName = propManager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_RESQUEUE);
				}
			} else {
				if (logger.isDebug()) {
					logger.debug(guidLogPrefix + "RoutingPath Async QueueName - " + routeQueueName);
				}
			}

			if (logger.isDebug()) {
				logger.debug(guidLogPrefix + " telgmDmndDstcd[" + telgmDmndDstcd + "] = Async QueueName - "
						+ routeQueueName);
			}

			try {
				prop.setProperty("EAIBWKCLS", eaiMessage.getBwkCls().trim());
				prop.setProperty("EAISVCCD", eaiMessage.getEAISvcCd().trim());
				prop.setProperty("OSIDINSTCD",
						eaiMessage.getMapper().getInstCode(eaiMessage.getStandardMessage()).trim());
			} catch (Exception ex) {
				if (logger.isWarn())
					logger.debug(guidLogPrefix + "JMS Property set Error - " + ex.getMessage());
			}

			try {
				JMSSender.sendToQueue(eaiMessage, queueConFactory, routeQueueName, prop);
			} catch (Exception e) {
				if (logger.isError())
					logger.error(guidLogPrefix + " process.Queue Error. QueueName[" + routeQueueName + "] - "
							+ e.getMessage(), e);
				throw new Exception(ExceptionUtil.getErrorCode(e, FRROUTER_ERROR_QUEUE));
			}
		} else if (RouteKeys.ROUT_TOPIC.equals(route_type)) {
			String traceKey = prop.getProperty(RouteKeys.TRACE_KEY);
			PropManager propManager = PropManager.getInstance();
			String topicConFactory = propManager.getProperty(RouteKeys.GROUP_NAME,
					RouteKeys.ROUTING_TOPIC_CONNECTION_FACTORY);
			String routeTopicName = propManager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_TOPIC);
			String sTTL = propManager.getProperty(RouteKeys.GROUP_NAME, RouteKeys.ROUTING_TOPIC_TTL);

			long ttl = 60000; // Default Set 60secs
			try {
				if (sTTL != null && sTTL.length() > 0) {
					ttl = Long.parseLong(sTTL);
				}
			} catch (Exception e) {
				if (logger.isDebug())
					logger.debug(
							guidLogPrefix + " TTL Not Set - " + RouteKeys.ROUTING_TOPIC_TTL + ":" + e.getMessage());
			}

			try {
				if (ElinkConfig.isUseCacheTopic()) {
					SessionManager.getInstance().putTopic(traceKey, eaiMessage);
				} else {
					JMSSender.sendToTopic(eaiMessage, topicConFactory, routeTopicName, null, traceKey, ttl);
				}
			} catch (Exception e) {
				if (logger.isError())
					logger.error(guidLogPrefix + " process.Topic Error. TopicName [" + routeTopicName + "] - "
							+ e.getMessage(), e);
				throw new Exception(ExceptionUtil.getErrorCode(e, FRROUTER_ERROR_TOPIC));
			}
		} else {
			if (logger.isError())
				logger.error(guidLogPrefix + " Invalid ROUTING INFO TYPE[" + route_type + "]");
			throw new Exception(FRROUTER_ERROR_INVALID);
		}

		return rtnMsg;
	}
}
