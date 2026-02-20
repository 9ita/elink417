package com.eactive.eai.adapter.socket2.protocol.http.servlet;

import com.eactive.eai.adapter.socket2.common.Env;
import com.eactive.eai.adapter.socket2.common.ExceptionStackTrace;
import com.eactive.eai.adapter.socket2.common.SimpleFuture;
import com.eactive.eai.adapter.socket2.common.TimeUtil;
import com.eactive.eai.adapter.socket2.config.SocketAdapterManager;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.adapter.socket2.protocol.http.HttpServlet;
import com.eactive.eai.adapter.socket2.protocol.http.codec.HttpRequest;
import com.eactive.eai.adapter.socket2.protocol.http.codec.HttpResponse;
import com.eactive.eai.common.util.Logger;
import org.apache.mina.common.IoSession;
import org.json.simple.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

public class AdapterJsonServlet extends AdapterServlet {
	static final SocketAdapterManager manager = SocketAdapterManager.getInstance();
	static Logger logger = SocketLoggerManager.getInstance().getLogger("FileLogger{NET}_HTTP");

	protected String show(String adapterName) throws Exception {
		ISocketAdapter adapter = manager.getSocketAdapter(adapterName);

		LinkedHashMap detail = new LinkedHashMap();
		detail.put("adapterName", adapterName);

		if (adapter == null) {
			JSONObject json = new JSONObject();
			json.putAll(detail);
			return json.toJSONString();
		}
		detail.put("state", adapter.getState().name());
		detail.put("uptime", TimeUtil.formatDate(adapter.getUptime().getTime()));
		detail.put("pool", adapter.getSessionPool().remaining() + "/" + (adapter.getSessionPool().peekSize()));
		detail.put("pool.remaining", adapter.getSessionPool().remaining());
		detail.put("pool.peeksize", adapter.getSessionPool().peekSize() );
		detail.put("recv", adapter.getMessageRecv());
		detail.put("send", adapter.getMessageSend());
		detail.put("error", adapter.getRecentErrorCount());
		detail.put("trace.level", adapter.getContext().getTraceLevel());


		if (adapter.getContext().getDescription() != null && !"".equals(adapter.getContext().getDescription().trim())) {
			detail.put("descripttion",adapter.getContext().getDescription());
		}

		/**
		 * common info
		 */
		detail.put("host.name",adapter.getContext().getHostName());
		detail.put("port.number", adapter.getContext().getPortNumber());
		detail.put("local.host.name", adapter.getContext().getLocalHostName());
		detail.put("local.port.number", adapter.getContext().getLocalPortNumber());
		detail.put("protocol", adapter.getContext().getProtocol());
		detail.put("bound.usage", adapter.getContext().getBoundUsage());
		detail.put("socket.type", adapter.getContext().getSocketType());
		detail.put("response.type", adapter.getContext().getResponseType());
		detail.put("ack.support", adapter.getContext().getAckSupport());
		detail.put("permanent", adapter.getContext().getPermanent());
		detail.put("blocking(NIO, BIO)", adapter.getContext().getBlocking());
		detail.put("timeout", adapter.getContext().getTimeout() );// + " (sec)");
		detail.put("idle.timeout", adapter.getContext().getIdleTimeout());//+ " (sec)");
		detail.put("socket.reuse", adapter.getContext().getSocketReuse());
		detail.put("business.work.class.code", adapter.getContext().getBwkClsCd());
		detail.put("max.connection", (adapter.getContext().getCloseExistingConnection() ? "-" : "") + adapter.getContext().getMaxConnection());
		detail.put("connection.limit.per.ip", adapter.getContext().getConnLimitPerIp());
		detail.put("max.thread", adapter.getContext().getMaxThread());
		detail.put("validation.rule", adapter.getContext().getValidationRule());
		detail.put("acl.list", adapter.getContext().getAclList());
		detail.put("block.ip.list", adapter.getContext().getBlockIpList());
		detail.put("l4.skip.ip.list", adapter.getContext().getL4SkipIpList());
		detail.put("is.single.session", adapter.getContext().getSingleSession());


		if (adapter.getContext().isPollingUse()) {
			detail.put("polling.use", adapter.getContext().getPollingUse());
			if ("".equals(adapter.getContext().getPollingRole().trim())) {
				if (adapter.getContext().isPollingSender())
					detail.put("polling.role", "SENDER (client)");
				else
					detail.put("polling.role", "RECEIVER (server)");
			} else {
				detail.put("polling.role", adapter.getContext().getPollingRole());
			}
			detail.put("polling.oneway", adapter.getContext().getPollingOneway());

			if (adapter.getContext().isPollingReceiver()) {
				detail.put("polling.timeout", adapter.getContext().getPollingTimeout());
				detail.put("polling.request", adapter.getContext().getPollingRequest());
				detail.put("polling.response.pattern", adapter.getContext().getPollingResponsePattern());
			}

			if (adapter.getContext().isPollingSender()) {
				detail.put("polling.request.pattern", adapter.getContext().getPollingRequestPattern());
				detail.put("polling.replacement", adapter.getContext().getPollingReplacement());
			}
		}

		//KSH
		if (adapter.getContext().isInitMsgUse()) {
			detail.put("init.msg.use", adapter.getContext().getInitMsgUse());
			if ("".equals(adapter.getContext().getInitMsgRole().trim())) {
				if (adapter.getContext().isInitMsgSender())
					detail.put("init.msg.role", "SENDER (client)");
				else
				detail.put("init.msg.role", "RECEIVER (server)");
			} else {
				detail.put("init.msg.role", adapter.getContext().getInitMsgRole());
			}

			if (adapter.getContext().isInitMsgReceiver()) {
				detail.put("init.msg.request", adapter.getContext().getInitMsgRequest());
				detail.put("init.msg.response.pattern", adapter.getContext().getInitMsgResponsePattern());
			}

			if (adapter.getContext().isInitMsgSender()) {
				detail.put("init.msg.request.pattern", adapter.getContext().getInitMsgRequestPattern());
				detail.put("init.msg.replacement", adapter.getContext().getInitMsgReplacement());
			}
		}

		/**
		 * ll info (fixed length header)
		 */
		if ("FIXED_LENGTH_HEADER".equals(adapter.getContext().getProtocol())
				|| "UDP_FIXED_LENGTH_HEADER".equals(adapter.getContext().getProtocol())
				|| "EGSEED".equals(adapter.getContext().getProtocol())
				|| "TCSEED".equals(adapter.getContext().getProtocol()) //20101213 JGY
				|| "ENVELOP".equals(adapter.getContext().getProtocol())
				|| "XECURE".equals(adapter.getContext().getProtocol())
				|| "XECURE2".equals(adapter.getContext().getProtocol())
				|| "XECURE3".equals(adapter.getContext().getProtocol())
				|| "XC3EPB".equals(adapter.getContext().getProtocol())
		) {
			detail.put("ll.field.type", adapter.getContext().getLlFieldType());
			detail.put("ll.field.offset", adapter.getContext().getLlFieldOffset());
			detail.put("ll.field.length", adapter.getContext().getLlFieldLength());
			detail.put("ll.field.include", adapter.getContext().getLlFieldInclude());
			detail.put("ll.offset.exclude", adapter.getContext().getLlOffsetExclude());
			detail.put("ll.include", adapter.getContext().getLlInclude());
		}

		/**
		 * ll info (variable length payload)  20130719 KSH
		 */
		if ("VARIABLE_LENGTH_HEADER".equals(adapter.getContext().getProtocol())) {
			detail.put("ll.field.type", adapter.getContext().getLlFieldType());
			detail.put("ll.field.offset", adapter.getContext().getLlFieldOffset());
			detail.put("ll.field.length", adapter.getContext().getLlFieldLength());
			detail.put("ll.field.include", adapter.getContext().getLlFieldInclude());
			detail.put("ll.offset.exclude", adapter.getContext().getLlOffsetExclude());
			detail.put("ll.include", adapter.getContext().getLlInclude());
			detail.put("send.header.length", adapter.getContext().getSendHeaderLength());
			detail.put("recv.header.length", adapter.getContext().getRecvHeaderLength());
		}


		/**
		 * ll info (fixed length payload)
		 */
		if ("FIXED_LENGTH_PAYLOAD".equals(adapter.getContext().getProtocol())
				|| "INISAFE_PAYLOAD".equals(adapter.getContext().getProtocol())                  // 20100515 JGY
				|| "UDP_FIXED_LENGTH_PAYLOAD".equals(adapter.getContext().getProtocol())) {
			detail.put("send.payload.length", adapter.getContext().getSendPayloadLength());
			detail.put("recv.payload.length", adapter.getContext().getRecvPayloadLength());
		}

		/**
		 * xecure
		 */
		if ("XECURE".equals(adapter.getContext().getProtocol())) {
			detail.put("xecure.type", adapter.getContext().getXecureType());
			detail.put("xecure.config.path", adapter.getContext().getXecureConfigPath());
			detail.put("xecure.remote.cert", adapter.getContext().getXecureRemoteCert());
		}

		/**
		 * xecure2
		 */
		if ("XECURE2".equals(adapter.getContext().getProtocol())) {
			detail.put("xecure2.config.path", adapter.getContext().getXecure2ConfigPath());
			detail.put("xecure2.sm.ip", adapter.getContext().getXecure2SmIp());
			detail.put("xecure2.sm.port", adapter.getContext().getXecure2SmPort());
			// use CISCO interface only
			detail.put("xecure.type", adapter.getContext().getXecureType());
		}

		/**
		 * xecure3 20100901 JGY
		 */
		if ("XECURE3".equals(adapter.getContext().getProtocol())) {
			detail.put("xecure3.cert.store", adapter.getContext().getXecure3CertStore());
			detail.put("xecure3.server.cert", adapter.getContext().getXecure3ServerCert());
			detail.put("xecure3.client.cert", adapter.getContext().getXecure3ClientCert());
			detail.put("xecure3.cert.key", adapter.getContext().getXecure3CertKey());
			detail.put("xecure3.cert.password", adapter.getContext().getXecure3CertPassword());
		}

		/**
		 * xc3epb 20210929
		 */
		if ("XC3EPB".equals(adapter.getContext().getProtocol())) {
			detail.put("xc3epb.password", adapter.getContext().getXc3epbPassword());
			detail.put("xc3epb.config.path", adapter.getContext().getXc3epbConfigPath());
		}

		/**
		 * inisafe
		 * inisafe_payload 20100515 JGY
		 */
		if ("INISAFE".equals(adapter.getContext().getProtocol())) {
			detail.put("inisafe.config.path", adapter.getContext().getInisafeConfigPath());
			detail.put("inisafe.related.adapter.groups", adapter.getContext().getInisafeRelatedAdapterGroups());
			detail.put("inisafe.start.message", adapter.getContext().getInisafeStartMessage());
			detail.put("inisafe.stop.message", adapter.getContext().getInisafeStopMessage());
		} else if ("INISAFE_2020".equals(adapter.getContext().getProtocol())) {
			detail.put("inisafe.config.path", adapter.getContext().getInisafeConfigPath());
			detail.put("inisafe.related.adapter.groups", adapter.getContext().getInisafeRelatedAdapterGroups());
			detail.put("inisafe.start.message", adapter.getContext().getInisafeStartMessage());
			detail.put("inisafe.stop.message", adapter.getContext().getInisafeStopMessage());
		} else if ("INISAFE_NATN".equals(adapter.getContext().getProtocol())) {
			detail.put("inisafe.config.path", adapter.getContext().getInisafeConfigPath());
			detail.put("inisafe.related.adapter.groups", adapter.getContext().getInisafeRelatedAdapterGroups());
			detail.put("inisafe.start.message", adapter.getContext().getInisafeStartMessage());
			detail.put("inisafe.stop.message", adapter.getContext().getInisafeStopMessage());
		} else if ("INISAFE_PAYLOAD".equals(adapter.getContext().getProtocol())) {
			detail.put("inisafe.config.path", adapter.getContext().getInisafeConfigPath());
			detail.put("inisafe.id.password", adapter.getContext().getInisafeIdPassword());
		}

		/**
		 * ENVELOP : JGY 20100423
		 */
		if ("ENVELOP".equals(adapter.getContext().getProtocol())) {
			detail.put("envelop.signcert.path", adapter.getContext().getEnvelopSigncertPath());
			detail.put("envelop.signkey.path", adapter.getContext().getEnvelopSignkeyPath());
			detail.put("envelop.password", adapter.getContext().getEnvelopPassword());
		}

		/**
		 * TCSEED : JGY 20101213
		 */
		if ("TCSEED".equals(adapter.getContext().getProtocol())) {
			detail.put("tcseed.key.store", adapter.getContext().getTcseedKeyStore());
		}

		/**
		 * script
		 */
		if (!"".equals(adapter.getContext().getScript().trim())) {
//			detail.put("script", "<a href='/file/" + adapter.getContext().getScript() + "'>" + adapter.getContext().getScript() + "</a>");
			detail.put("script", "/file/" + adapter.getContext().getScript() );
		}

		/**
		 * session list
		 */
		ArrayList sessionPoolsRemaining = new ArrayList();
		StringBuilder sbd = new StringBuilder();
		for (Iterator iii = adapter.getSessionPool().iterator(); iii.hasNext(); ) {
			IoSession session = (IoSession) iii.next();
			sbd = new StringBuilder();
			if (!session.isConnected())
				sbd.append("●");
			else if (session.isClosing())
				sbd.append("◐");
			else if (System.currentTimeMillis() - session.getLastIoTime() < 1000L)
				sbd.append("⊙");
			else
				sbd.append("○");
			sbd.append(" Session :");
			;
			if (session.isClosing())
				sbd.append(" [CLOSING]");
			if (!session.isConnected())
				sbd.append(" [NOT CONNECTED]");
			sbd.append(" " + session.getLocalAddress() + (adapter.getContext().isClient() ? "->" : "<-") + session.getRemoteAddress());
			sbd.append(", recv:" + session.getReadMessages());
			sbd.append("(" + session.getReadBytes() + ")");
			sbd.append(", send:" + session.getWrittenMessages());
			sbd.append("(" + session.getWrittenBytes() + ")");
			sbd.append(", created:" + TimeUtil.formatDate(session.getCreationTime()));
			sbd.append(", idle:" + TimeUtil.elapsedTime(session.getLastIoTime()) );
			sessionPoolsRemaining.add(sbd.toString());
		}
		detail.put("session pool (remaining)",sessionPoolsRemaining);
		ArrayList sessionPoolsCheckedOut = new ArrayList();
		sbd = new StringBuilder();
		for (Iterator iii = adapter.getSessionPool().checkedOutIterator(); iii.hasNext(); ) {
			IoSession session = (IoSession) iii.next();
			sbd = new StringBuilder();
			if (!session.isConnected())
				sbd.append("●");
			else if (session.isClosing())
				sbd.append("◐");
			else if (System.currentTimeMillis() - session.getLastIoTime() < 1000L)
				sbd.append("⊙");
			else
				sbd.append("○");
			sbd.append(" Session :");
			;
			//sb.append(" [" + session.getTrafficMask() + "]");
			if (session.isClosing())
				sbd.append(" [CLOSING]");
			if (!session.isConnected())
				sbd.append(" [NOT CONNECTED]");
			sbd.append(" " + session.getLocalAddress() + (adapter.getContext().isClient() ? "->" : "<-") + session.getRemoteAddress());
			sbd.append(", recv:" + session.getReadMessages());
			sbd.append("(" + session.getReadBytes() + ")");
			sbd.append(", send:" + session.getWrittenMessages());
			sbd.append("(" + session.getWrittenBytes() + ")");
			sbd.append(", created:" + TimeUtil.formatDate(session.getCreationTime()));
			sbd.append(", idle:" + TimeUtil.elapsedTime(session.getLastIoTime()) );
			sessionPoolsCheckedOut.add(sbd.toString());
		}
		if (adapter.getSessionPool().checkedOut() > 0) {
			detail.put("session pool (checked out)",sessionPoolsRemaining);
		}

		/**
		 * netstat
		 */
		try {
			String[] cmd;
			if (Env.isWindows()) {
				cmd = new String[]{"cmd.exe", "/c", "netstat -an | findstr " + adapter.getContext().getPortNumber()};
			} else {
				cmd = new String[]{"sh", "-c", "netstat -an | grep -E 'tcp|udp' | grep " + adapter.getContext().getPortNumber()};
			}
			Runtime runtime = Runtime.getRuntime();
			Process process = runtime.exec(cmd);

			StreamForNetstat netstat1 = new StreamForNetstat(process.getInputStream(), adapter);
			StreamForNetstat netstat2 = new StreamForNetstat(process.getErrorStream(), adapter);
			netstat1.start();
			netstat2.start();
			while (true) {
				if (!netstat1.isAlive() && !netstat2.isAlive()) {  //두개의 스레드가 정지할면 프로세스 종료때까지 기다린다.
					process.waitFor();
					detail.put("netstat" , netstat1.getData());
					break;
				}
			}

		} catch (Exception e) {
			logger.error("Error", e);
		}

		/**
		 * lsof && ps
		 */
		if (!Env.isWindows()) {
			try {
				String[] cmd = new String[]{"sh", "-c", "lsof -iTCP" +
						("*".equals(adapter.getContext().getHostName()) ? "" : "@" + adapter.getContext().getHostName()) +
						":" + adapter.getContext().getPortNumber() +
						//" | grep " + adapter.getContext().getHostName() +
						" | grep -E '\\([A-Z0-9_]+\\)$'"};
				Runtime runtime = Runtime.getRuntime();
				Process process = runtime.exec(cmd);

				StreamForLsof lsof1 = new StreamForLsof(process.getInputStream());
				StreamForLsof lsof2 = new StreamForLsof(process.getErrorStream());
				lsof1.start();
				lsof2.start();
				while (true) {
					if (!lsof1.isAlive() && !lsof2.isAlive()) {  //두개의 스레드가 정지할면 프로세스 종료때까지 기다린다.
						process.waitFor();
						detail.put("lsof",lsof1.getData());
						break;
					}
				}


			} catch (Exception e) {
				logger.error("Error", e);
			}
		}


//		/**
//		 * threads info
//		 */
//		StringBuffer sb = new StringBuffer();
//		ThreadGroup it = Thread.currentThread().getThreadGroup();
//		Thread[] threads = new Thread[it.activeCount()];
//		it.enumerate(threads);
//
//		sb.append("<table border='0' align='left'>");
//		for (int i = 0; i < threads.length; i++) {
//			try {
//				if ((threads[i] != null && threads[i].getName() != null && threads[i].getName().startsWith(adapterName.substring(adapterName.lastIndexOf('.') + 1) + "-"))
//						|| (adapter.getThreadMap().get(threads[i]) != null)) {
//					sb.append("<tr>");
//					sb.append(ThreadDumpUtil.getStackTrace(threads[i]));
//					sb.append("</tr>");
//				}
//			} catch (Exception e) {
//				logger.error("Error", e);
//			}
//		}
//		sb.append("</table>");
//
//		detail.put("threads", sb.toString());

		JSONObject json = new JSONObject();
		json.putAll(detail);

		return json.toJSONString();
	}
	class StreamForNetstat extends Thread
	{
		InputStream is;
		ArrayList al ;
		ISocketAdapter adapter;
		public StreamForNetstat(InputStream is,ISocketAdapter adapter) {
			this.adapter = adapter;
			this.is = is;
			 al = new ArrayList();
		}

		public void run()
		{
			try {
				InputStreamReader isr = new InputStreamReader(is);
				BufferedReader br = new BufferedReader(isr);
				String line;
				String templine;
				while ((line = br.readLine()) != null) {
					if (!line.trim().toUpperCase().startsWith("TCP") && !line.trim().toUpperCase().startsWith("UDP"))
						continue;
					templine = line.replaceAll(":",".");
					String[] cols = templine.trim().split("[ ]+");
					String separator = ".";
					if (Env.isWindows()) {
						if (adapter.getContext().isServer()) {
							if(!cols[1].endsWith(separator + adapter.getContext().getPortNumber())) {
								continue;
							}
						} else {
							if(!cols[2].equals(adapter.getContext().getHostName() + separator + adapter.getContext().getPortNumber())) {
								continue;
							}
						}
					} else {
						if (adapter.getContext().isServer()) {
							if(!cols[3].endsWith(separator + adapter.getContext().getPortNumber())) {
								continue;
							}
						} else {
							if(!cols[4].equals(adapter.getContext().getHostName() + separator + adapter.getContext().getPortNumber())) {
								continue;
							}
						}
					}
					al.add(line);
				}
			} catch (IOException ioe) {
				logger.error("StreamForNetstat", ioe);
			}
		}
		public ArrayList getData(){
			return al;
		}
	}
	class StreamForLsof extends Thread
	{
		InputStream is;
		ArrayList al ;
		public StreamForLsof(InputStream is) {
			this.is = is;
			al = new ArrayList();
		}

		public void run()
		{
			try {
				InputStreamReader isr = new InputStreamReader(is);
				BufferedReader br = new BufferedReader(isr);
				String line = "";
				while ((line = br.readLine()) != null) {
					al.add(line);
				}
			} catch (IOException ioe) {
				logger.error("StreamForLsof", ioe);
			}
		}
		public ArrayList getData(){
			return al;
		}
	}
}