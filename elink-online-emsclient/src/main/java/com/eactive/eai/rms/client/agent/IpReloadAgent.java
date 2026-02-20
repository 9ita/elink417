/**
 * 
 */
package com.eactive.eai.rms.client.agent;

import com.eactive.eai.rms.client.SocketClient;
import com.eactive.eai.rms.client.context.RmsProperties;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author
 * 
 */
public class IpReloadAgent extends AbstractScheduledAgent {

	private SocketClient socketClient;

	private RmsProperties rmsProperties;

	private static HashMap<String,String> map = new HashMap<String,String>();

	// IP 주소 정규 표현식
	private String ipPattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";


	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Runnable#run()
	 */
	public void run() {
		Pattern pattern = Pattern.compile(ipPattern);
		String ipString = rmsProperties.getStringProperty(RmsProperties.RMS_SERVER_IP_KEY);
		int port = rmsProperties.getIntProperty(RmsProperties.RMS_SERVER_PORT_KEY);
		HashMap<String,String> map2 = new HashMap<String,String>();
		if (ipString != null) {
			String[] ips = ipString.split(",");
			for(String ip : ips){
				Matcher matcher = pattern.matcher(ip);
				if (!matcher.matches()){ //domain
					String realIp = getIp(ip);
					if (realIp == null){
						logger.debug("CHECK IpReloadAgent skip pattern : " + Arrays.toString(ips) + ", getIp error" );
						return;
					}else{
						map2.put(ip,realIp);
					}
				}else{
					logger.debug("CHECK IpReloadAgent skip pattern : " + Arrays.toString(ips) );
					return;
				}
			}
		}
		if (map.size() == 0 ){
			map.putAll(map2);
		}else{
			if (map.size() == map2.size()){
				boolean isKeyEquals = true;
				for(String key : map.keySet()){
					if (!map2.containsKey(key)){
						isKeyEquals =false;
						break;
					}
				}
				if (isKeyEquals){//key 갯수및 key값이 같을 경우 개별 reconnect
					for(String key : map.keySet()) {
						if (!map.get(key).equals(map2.get(key))){
							try {
								if(socketClient.reconnect(key)){
									map.put(key,map2.get(key));
								}
							}catch (Exception e){
								logger.error("Error SocketClient reconnect  : " + key );
							}
						}
					}
				}else{
					if(socketClient.reload()) {
						map.putAll(map2);
					}
					logger.warn("CHANGE  IpReloadAgent before " + map + " after " + map2);
				}
			}else{
				if (socketClient.reload()){
					map.putAll(map2);
				}
				logger.warn("CHANGE  IpReloadAgent before " + map + " after " + map2);
			}
		}
		logger.debug("CHECK  IpReloadAgent : " + map );
	}
	private String getIp(String domain){
		try {
			// 도메인 이름으로 InetAddress 객체를 생성
			InetAddress inetAddress = InetAddress.getByName(domain);
			// IP 주소 출력
			return inetAddress.getHostAddress();
		} catch (UnknownHostException e) {
		}
		return null;
	}

	public void setSocketClient(SocketClient socketClient) {
		this.socketClient = socketClient;
	}
	public void setRmsProperties(RmsProperties rmsProperties) {
		this.rmsProperties = rmsProperties;
	}
}
