package com.eactive.eai.common.server;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.ext.eai.common.stdmessage.STDMessageKeys;

@Component
public class EAIServerManager implements Lifecycle {
	// logger 를 쓰면 상호 참조해서 안됨---중요
	// private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private LifecycleSupport lifecycle = new LifecycleSupport(this);

	private boolean started;

	private Map<String, EAIServerVO> servers;

	private boolean isPEAIServer = false;
	private boolean isDEAIServer = false;
	private boolean isSEAIServer = false;
	private boolean isTEAIServer = false;

	private String instId = null;
	private String serverType = null;
	private String serverMappingType = null;

	private String serverName = "";
	private String systemType = "";
	private String serverIp = "";
	private String serverMac = "";
	private String localHostName;
	private int serverOrder = -1;
	
	@Autowired
	private EAIServerDAO eaiServerDAO;

	private Map<String, String> serverMap = new HashMap<>();
	
	private EAIServerManager() {
		servers = new HashMap<>();
		
		serverMap.put("mcd", "mcc");
		serverMap.put("mci", "mcc");
		serverMap.put("mud", "mcu");
		serverMap.put("mui", "mcu");
		
		String sysOperEvirnDstcd = System.getProperty(Keys.EAI_SYSTEMMODE);

		if (sysOperEvirnDstcd == null) {
			isDEAIServer = true;
		} else if (sysOperEvirnDstcd.equals(Keys.EAI_PRODUCT)) {
			isPEAIServer = true;
		} else if (sysOperEvirnDstcd.equals(Keys.EAI_DEVELOP)) {
			isDEAIServer = true;
		} else if (sysOperEvirnDstcd.equals(Keys.EAI_TEST)) {
			isTEAIServer = true;
		} else if (sysOperEvirnDstcd.equals(Keys.EAI_STAGING)) {
			isSEAIServer = true;
		} else {
			isDEAIServer = true;
		}
		
		InetAddress inetAddress;
		try {
			inetAddress = InetAddress.getLocalHost();
			localHostName = inetAddress.getHostName();
			serverIp = inetAddress.getHostAddress();
			NetworkInterface network = NetworkInterface.getByInetAddress(inetAddress);
			serverMac = new String(network.getHardwareAddress());
		} catch (UnknownHostException ue) {
			System.out.println("UnknownHostException = " + ue.getMessage());
		} catch (SocketException e) {
			System.out.println("SocketException = " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Exception = " + e.getMessage());
		}
	}

	public static EAIServerManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(EAIServerManager.class);
	}

	public String getLocalServerName() {
		if (StringUtils.isBlank(this.serverName)) {
			this.serverName = System.getProperty(Keys.SERVER_KEY);
		}
		return serverName;
	}
	
	public int getLocalServerOrder() {
		if (this.serverOrder < 0) {
			String[] insts = getAllEaiSvrInstNm();
			if (insts != null) {
				for (int i = 0; i < insts.length; i++) {
					if (StringUtils.equalsIgnoreCase(insts[i], getLocalServerName())) {
						this.serverOrder = i;
						break;
					}
				}
			}
		}

		return this.serverOrder;
	}

	public String getLocalServerHostName() throws java.net.UnknownHostException {
		return this.localHostName;
	}

	public String getServerIp() {
		return serverIp;
	}

	public void setServerIp(String serverIp) {
		this.serverIp = serverIp;
	}

	public String getServerMac() {
		return serverMac;
	}

	public void setServerMac(String serverMac) {
		this.serverMac = serverMac;
	}

	public EAIServerVO getLocalServer() {
		return null;
	}

	public void start() throws LifecycleException {
		if (started)
			throw new LifecycleException("RECEAICSM201");

		lifecycle.fireLifecycleEvent(STARTING_EVENT, this);

		try {
			this.servers = eaiServerDAO.getAllServers();
		} catch (DAOException e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICSM202"), e);
		}
		started = true;
		lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICSM203");

		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);

		started = false;
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
	}

	public void addLifecycleListener(LifecycleListener listener) {
		lifecycle.addLifecycleListener(listener);
	}

	public LifecycleListener[] findLifecycleListeners() {
		return lifecycle.findLifecycleListeners();
	}

	public void removeLifecycleListener(LifecycleListener listener) {
		lifecycle.removeLifecycleListener(listener);
	}

	public EAIServerVO getEAIServer(String name) {
		return this.servers.get(name);
	}

	public boolean isStarted() {
		return this.started;
	}

	public void addEAIServer(EAIServerVO vo) {
		this.servers.put(vo.getName(), vo);
	}

	public void removeEAIServer(String name) {
		this.servers.remove(name);
	}

	public void setEAIServer(EAIServerVO vo) {
		this.servers.put(vo.getName(), vo);
	}

	public Map<String, EAIServerVO> getAllServer() {
		return this.servers;
	}

	public String[] getAllEaiSvrInstNm() {
		String[] eaiIns = this.servers.keySet().toArray(new String[0]);
		Arrays.sort(eaiIns);
		return eaiIns;
	}

	public void reloadEAIServer(String name) throws Exception {
		try {
			EAIServerVO vo = eaiServerDAO.getServer(name);
			this.servers.put(vo.getName(), vo);
		} catch (DAOException e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICSM202"));
		}
	}

	public boolean isPEAIServer() {
		return isPEAIServer;
	}

	public boolean isTASEnabledEAIServer() {
		return !isPEAIServer;
	}

	public boolean isDEAIServer() {
		return isDEAIServer;
	}

	public boolean isSEAIServer() {
		return isSEAIServer;
	}
	public boolean isTEAIServer() {
		return isTEAIServer;
	}

	/**
	 * 서버명에서 인스턴스를 추출
	 */
	public String getInstId() {
		if (StringUtils.isBlank(instId)) {
			instId = substrRule(getLocalServerName(), System.getProperty("eai.server.extractor", ""), 2);
		}
		return instId;
	}

	/**
	 * 서버명에서 그룹명 + 인스턴스를 추출 ex)ieaiserver11 : 결과eai11 eaiSvr11 : 결과eai11
	 */
	public String getGroupInstId() {
		String serverName = getLocalServerName();
		if (serverName != null) {
			return getServerType() + getInstId();
		}
		return null;
	}

	public boolean isMCI() {
		return Keys.EAI_SYSTEM_TYPE_MCI.equals(getSystemType());
	}

	public boolean isFEP() {
		return Keys.EAI_SYSTEM_TYPE_FEP.equals(getSystemType());
	}

	public boolean isEAI() {
		return Keys.EAI_SYSTEM_TYPE_EAI.equals(getSystemType());
	}

	/**
	 * 서버명에서 추출한 type "ieaiserver11".substring(1,4); : 결과 eai
	 * "eaiSvr11".substring(0,3); : 결과 eai
	 */
	public String getServerType() {
		if (StringUtils.isBlank(this.serverType)) {
			this.serverType = substrRule(serverName, System.getProperty("eai.server.extractor", ""), 0);
		}
		return this.serverType;
	}

	/**
	 * 서버명에서 추출한 type "ieaiserver11".substring(1,4); : 결과 eai
	 * "eaiSvr11".substring(0,3); : 결과 eai
	 * 
	 * 우체국때문에 추가됨 mcc 인스턴스가 mcd/mci 로 분리 mcu 인스턴스가 mud/mui 로 분리
	 */
	
	public String getServerMappingType() {
		// TODO :  우체국관련 로직이므로 수정이 필요함.
		if (StringUtils.isBlank(this.serverMappingType)) {
			String data = substrRule(serverName, System.getProperty("eai.server.extractor", ""), 1);
			if(serverMap != null && serverMap.size() > 0) {
				String find = serverMap.get(data);
				if(StringUtils.isEmpty(find)) {
					this.serverMappingType = data;
				}
				else {
					this.serverMappingType = find;
				}
			}
			else {
				this.serverMappingType = data;
			}
		}
		return this.serverMappingType;
	}

	/**
	 * 엔진 성격에 따라 추출한 type -D옵션에 설정된값 MCI/EAI/FEP
	 */
	public String getSystemType() {
		if (StringUtils.isBlank(this.systemType)) {
			this.systemType = System.getProperty(Keys.EAI_SYSTEM_TYPE);
		}
		return this.systemType;
	}

	/**
	 * 사이트에 따른 값으로 conversion한값 D/T/P
	 */
	public String getSystemEnvTypeConvert() {
		String systemEnvType = "";
		if (EAIServerManager.getInstance().isPEAIServer()) {
			systemEnvType = STDMessageKeys.OPERATION_ENV_PRODUCT;
		} else if (EAIServerManager.getInstance().isSEAIServer()) {
			systemEnvType = STDMessageKeys.OPERATION_ENV_TESTSTAGE;
		} else if (EAIServerManager.getInstance().isDEAIServer()) {
			systemEnvType = STDMessageKeys.OPERATION_ENV_DEV;
		} else if (EAIServerManager.getInstance().isTEAIServer()) {
			systemEnvType = STDMessageKeys.OPERATION_ENV_TEST;
		} else {
			systemEnvType = STDMessageKeys.OPERATION_ENV_PRODUCT;
		}
		return systemEnvType;
	}

	/**
	 * 하나캐피탈 표준전문에서 사용(시스템구분)
	 */
	public String getSystemGubun() {
		return getServerType();
	}

	public Map<String, EAIServerVO> getAllServer(boolean cache) throws DAOException {
		if (cache) {
			return this.servers;
		} else {
			return eaiServerDAO.getAllServers();
		}
	}

	public void updateServer(EAIServerVO vo) throws DAOException {
		eaiServerDAO.updateServer(vo);
	}

	public void addServer(EAIServerVO vo) throws DAOException {
		eaiServerDAO.addServer(vo);

	}

	public void removeServer(String name) throws DAOException {
		eaiServerDAO.removeServer(name);

	}

	public static String substrRule(String data, String rule, int index) {
		// [serverType],[serverMappingType],[instanceId]
		if ("".equals(rule)) {
			rule = "[0,3],[0,3],[6]";
		}
		ArrayList<String> d = new ArrayList<String>();

		Matcher matcher = Pattern.compile("\\[[ ]*([\\-,0-9]*)[ ]*\\]").matcher(rule);
		while (matcher.find()) {
			d.add(matcher.group(1).trim());
		}
		String[] values = d.get(index).split(",");
		if (values.length == 2) {
			int offset = Integer.parseInt(values[0]);
			int length = Integer.parseInt(values[1]);
			return data.substring(offset, offset + length);
		} else {
			if (values[0].startsWith("-")) {
				int offset = Integer.parseInt(values[0]);
				return data.substring(data.length() + offset);
			} else {
				int offset = Integer.parseInt(values[0]);
				return data.substring(offset);
			}
		}
	}

	public static void main(String[] args) throws Exception {
		System.out.println(substrRule("card-internal-runtime-568fd58554-b2cnk", "[5,2],[5,2],[-2]", 0));
		System.out.println(substrRule("card-internal-runtime-568fd58554-b2cnk", "[5,2],[5,2],[-2]", 1));
		System.out.println(substrRule("card-internal-runtime-568fd58554-b2cnk", "[5,2],[5,2],[-2]", 2));
	}
}
