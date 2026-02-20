package com.eactive.eai.admin; 

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.eactive.eai.util.IpUtil;
import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.util.Logger;

public class FrontFilter implements Filter
{ 
    public static final String PROP_GROUP    = "FrontFilter";
    public static final String PROP_KEY1     = "SERVER_LIST";
    public static final String PROP_KEY2     = "CLIENT_LIST";
    private FilterConfig config;
    
    public void destroy(){
        
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) 
    throws IOException, ServletException{
        try {
            HttpServletRequest request = (HttpServletRequest)req;
            HttpServletResponse response = (HttpServletResponse)res;
            PropManager manager = PropManager.getInstance();
            String serverList = manager.getProperty(PROP_GROUP,PROP_KEY1);
            String clientList = manager.getProperty(PROP_GROUP,PROP_KEY2);
            if(serverList==null) {
                Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
                logger.warn("FrontFilter] Cannot configure the "+PROP_GROUP+"."+PROP_KEY1+" property.");
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,"Cannot configure the "+PROP_GROUP+"."+PROP_KEY1+" property.");
                return;
            }
            
            if(clientList == null) clientList = "";
            
            String[] serverIpList = serverList.split(",");
            String[] clientIpList = clientList.split(",");
            
            Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
            
//            logger.warn("FrontFilter] Executed - " + request.getRequestURI());
            
            //xecure adapter이여서 filtering pass 하기 위해서
            String requestUri = StringUtils.removeStart(request.getRequestURI(), request.getContextPath());
        	if (request.getRequestURI().startsWith("/adapter/http/")
            	|| request.getRequestURI().startsWith("/EAIProxy.jsp")
            	|| request.getRequestURI().startsWith("/HTT/")
            	|| request.getRequestURI().startsWith("/Adapter")
            	|| StringUtils.startsWithIgnoreCase(requestUri, "/api/")
    			|| StringUtils.startsWith(requestUri, "/oauth/")
        		|| StringUtils.equals(requestUri, "/healthcheck.html")){
        		if(logger.isDebug()) {
                	logger.debug("FrontFilter] HTTP anonymous Access allowed page - " + request.getRequestURI());
                }
            }
            else {
            	// 2009.04.02
	            // Server 리스트와 Client 리스트를 분리하고 
            	// Pattern 등록 허용 (172.26.128.*)
//            	String remoteAddr = request.getRemoteAddr();
            	String remoteAddr = getClientIP(request);
				//CIDR 표기법 "192.168.0.0/24" 가능하도록 수정 2024.10.04
	            if( IpUtil.isMatchIp(serverList, remoteAddr) ) {
	            	if(logger.isDebug()) {
	                	logger.debug("FrontFilter] HTTP Access. server IP - " + remoteAddr);
	                }
	            }
	            else if( IpUtil.isMatchIp(clientList, remoteAddr) ) {
	                if(logger.isDebug()) {
	                	logger.debug("FrontFilter] HTTP Access. client IP - " + remoteAddr);
	                }
	            }
	            else {
	            	if(logger.isWarn()) {
		                logger.warn("FrontFilter] Invalid Access. - " + remoteAddr);
	            	}
		            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid Access.");
	                return;
	            }
            }
            
            chain.doFilter(req,res);     
        } catch(Exception e) {
            Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
            logger.error("FrontFilter] Error - " + e.getMessage(), e);
            throw new ServletException(e.getMessage());
                   
        }
    }
    
    private boolean isAllowedIP(String[] ipList, String remoteIp) {
    	
    	if(ipList == null || ipList.length == 0) {
    		return false;
    	}
    	
    	for( String allow : ipList ) {
    		if (allow.indexOf('*') == -1) {
            	if (allow.equals(remoteIp)) {
            		return true;
            	}
            } else {
				String allowRegexp = allow.replaceAll("\\*", "[0-9]+").trim();
				Matcher matcher = Pattern.compile(allowRegexp, Pattern.CASE_INSENSITIVE).matcher(remoteIp);
				if (matcher.matches()) {
					return true;
				}
            }
    	}
    	return false;
    }
    
    public void init(FilterConfig config) throws ServletException{
        this.config = config;
        if(this.config != null) {
        	this.config.getFilterName();
        }
    }

	private String getClientIP(HttpServletRequest request) {

		String[] headers = {"X-Forwarded-For", "X-Real-IP", "HTTP_X_FORWARDED_FOR", "Proxy-Client-IP", "WL-Proxy-Client-IP"};

		// 1) 헤더 중 값을 찾으면 break
		String remoteAddr = null;
		for (String header : headers) {
			remoteAddr = request.getHeader(header);
			if (StringUtils.isNotBlank(remoteAddr) && !"unknown".equalsIgnoreCase(remoteAddr)) {
				break;
			}
		}

		// 2) 값이 없다면 기본 RemoteAddr 를 가져옴
		if (StringUtils.isBlank(remoteAddr) || "unknown".equalsIgnoreCase(remoteAddr)) {
			remoteAddr = request.getRemoteAddr();
		}

		// 3) 여러 IP가 포함된 경우 유효한 첫 번째 IP를 사용
		if (remoteAddr != null && remoteAddr.contains(",")) {
			for (String addr : remoteAddr.split(",")) {
				String addrTrimmed = addr.trim();
				if (isIp(addrTrimmed)) {
					remoteAddr = addrTrimmed;
					break;
				}
			}
		}

		return remoteAddr;
	}

	private boolean isIp(String ip) {
		Matcher matcher = Pattern
				.compile("(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}")
				.matcher(ip.trim());
		if (matcher.matches()) {
			return true;
		}
		return false;
	}
} 
