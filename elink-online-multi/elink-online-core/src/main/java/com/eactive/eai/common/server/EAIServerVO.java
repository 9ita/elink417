package com.eactive.eai.common.server;

import java.io.Serializable;

public class EAIServerVO implements Serializable {

	private static final long serialVersionUID = 1L;
    /**
     * EAI 서버 리슨 포트
     */
    private String port;            //서버리슨포트명[TSEAISY02.SevrLsnPortName]
    
    /**
     * EAI 서버 RMI Port
     */
    private String rmiPort;
    
    /**
     * rmi RegistryPort 를 만들기 위해서 더해 주는 값
     * 
     * EAI 서버 리슨 port + plusRmiPort = rmiPort
     * rmiPort는 rmi RegistryPort 임  
     * 리모트 호출 url ==> rmi://{ip}:{rmi RegistryPort}/xxxxx
     * 사이트마다 다를수 있음. 
     */
    private int plusRmiPort  = 1;
    
    /**
     * sessionManager에서 쓰기위해
     * ehcache 
     * localport , remoteport
     * 
     * ignite
     * localport : communication port
     * remoteport : discovery port
     */
    private int plusLocalPort = 4;
    private int plusRemotePort = 5;
    
    /**
     * EAI 서버 장애 시 FAILOVER 서버
     */
    private String failoverSvr;     //장애극복서버명[TSEAISY02.FlovrSevrName]

	private String name; // EAI서버인스탄스명[TSEAISY02.EAISevrInstncName]
	private String address; // EAI서버IP주소[TSEAISY02.EAISevrIP]
	private String hostNm; // 호스트명[TSEAISY02.HostName]
	private String routerUrl; // 호스트명[TSEAISY02.routerurl]

	public static final String T3_PROTOCOL = "t3";
	public static final String HTTP_PROTOCOL = "http";
	public static final String IIOP_PROTOCOL = "rmi"; // iiop

	public EAIServerVO() {
	}

	public EAIServerVO(String name) {
		this.name = name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getName() {
		return this.name;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getAddress() {
		return this.address;
	}

	public void setPort(String port) {
		this.port = port;
		if (!"*".equals(port)) {
			try {
				setRmiPort("" + (Integer.parseInt(port) + plusRmiPort));
			} catch (Exception ex) {
			}
		}
	}

	public String getPort() {
		return this.port;
	}

	public void setRmiPort(String port) {
		this.rmiPort = port;
	}

	public String getRmiPort() {
		if (this.rmiPort == null) {
			this.rmiPort = "" + (Integer.parseInt(this.port) + plusRmiPort);
		}
		return this.rmiPort;
	}

	public void setFailoverSvr(String failoverSvr) {
		this.failoverSvr = failoverSvr;
	}

	public String getFailoverSvr() {
		return this.failoverSvr;
	}

	public String toURL(String protocol) {
		StringBuffer sb = new StringBuffer();
		sb.append(protocol).append(":").append("//");
		sb.append(address).append(":").append(port);

		return sb.toString();
	}

	public String toString() {
		StringBuffer sb = new StringBuffer();
		sb.append("EAIServerVO[ name=").append(name);
		sb.append(", address=").append(address);
		sb.append(", port=").append(port);
		sb.append(", failoverSvr=").append(failoverSvr);
		sb.append(", routerUrl=").append(routerUrl);
		sb.append(" ]");

		return sb.toString();
	}

	public void setHostName(String hostNm) {
		this.hostNm = hostNm;
	}

	public String getHostName() {
		return this.hostNm;
	}

	public String getRouterUrl() {
		return routerUrl;
	}

	public void setRouterUrl(String routerUrl) {
		this.routerUrl = routerUrl;
	}
    
    public int getCacheLocalPort(){
        if(this.port == null) return 0;
        return Integer.parseInt(this.port) + plusLocalPort;
    }
    public int getCacheRemotePort(){
    	if(this.port == null) return 0;
    	return Integer.parseInt(this.port) + plusRemotePort;
    }
} 
