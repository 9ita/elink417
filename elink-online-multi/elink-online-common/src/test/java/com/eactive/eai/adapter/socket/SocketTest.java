//package com.eactive.eai.adapter.socket;
//
//import static org.mockito.BDDMockito.given;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.context.annotation.ComponentScan;
//import org.springframework.test.context.ContextConfiguration;
//
//import com.eactive.eai.adapter.AdapterPropManager;
//import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
//import com.eactive.eai.adapter.socket2.config.SocketAdapterFactory;
//import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
//import com.eactive.eai.common.server.EAIServerManager;
//import com.eactive.eai.data.CommonJPATestConfiguration;
//
//@SpringBootTest
//@ComponentScan({ "com.eactive.eai.adapter" })
//@ContextConfiguration(classes = { CommonJPATestConfiguration.class ,EAIServerManager.class})
//public class SocketTest {
//	@MockBean
//	private EAIServerManager eaiServerManager;
//
//	@MockBean
//	private AdapterPropManager adapterPropManager;
//
//    @Test
//    void testServiceWithMock() throws Exception {
//		// given
//    	given(eaiServerManager.getLocalServerName()).willReturn("fepOnlSvr12");
//
//
//		SocketAdapterContext context = null;
//		ISocketAdapter adapter = null;
//		String CODE = "";
//		/**
//		 * Http Server
//		 */
//		context = new SocketAdapterContext();
//		context.setAdapterGroupName("AdminAdapterGroup");
//		context.setAdapterName("HttpAdapter");
//		context.setProtocol("HTTP");
//		context.setBoundUsage("IOBOUND");
//		context.setSocketType("SERVER");
//		context.setHostName("localhost");
//		context.setPortNumber(8282);
//		context.setAckSupport("N");
//		context.setPermanent("N");
//		context.setResponseType("SYNC");
//		context.setTimeout(60);
//		context.setTraceLevel(context.TRACE_LEVEL_DEFAULT);
//		adapter = SocketAdapterFactory.createSocketAdapter(context);
//		adapter.start();
//
//
//
//		CODE = "TSTS";
//
//		/**
//		 * Inbound RECEIVER(SERVER) -
//		 */
//		context = new SocketAdapterContext();
//		context.setAdapterGroupName("Echo"+CODE+"AdapterGroup");
//		context.setAdapterName("Echo"+CODE+"SyS");
//		context.setProtocol("FIXED_LENGTH_HEADER");
//		context.setBoundUsage("INBOUND");
//		context.setSocketType("SERVER");
//		context.setHostName("*");
//		context.setPortNumber(30912);
//		context.setLlFieldType("CHAR");
//		context.setLlFieldLength(4);
//		context.setResponseType("SYNC");
//		context.setLlInclude("N");
//		context.setTimeout(60);
//		context.setScript("groovy/sync."+CODE+".groovy");
//		context.setMaxConnection(10);
//		context.setMaxThread(10);
//		context.setTraceLevel(context.TRACE_LEVEL_TRACE);
//		adapter = SocketAdapterFactory.createSocketAdapter(context);
//		adapter.start();
//
//		//wait를 하지 않으면 끝난다.
//		for(int i=0;i<1000;i++) {
//			Thread.sleep(100 * 1000L);
//		}
//
//
//
//    }
//}
