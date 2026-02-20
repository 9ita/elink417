<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.socket2.common.ExceptionStackTrace" %>
<%@ page import="com.eactive.eai.transformer.layout.LayoutManager" %>
<%@ page import="com.eactive.eai.transformer.layout.Layout" %>
<%@ page import="com.eactive.eai.adapter.socket2.config.SocketAdapterManager" %>
<%@ page import="com.eactive.eai.common.util.Logger" %>
<%@ page import="com.eactive.eai.adapter.socket2.config.SocketLoggerManager" %>
<%!
	final static SocketAdapterManager manager = SocketAdapterManager.getInstance();
	static Logger logger = SocketLoggerManager.getInstance().getLogger("FileLogger{NET}_HTTP");

	final static String SCRIPT =
			"	<script>                                        \n" +
					"		function toggle(obj){                       \n" +
					"			if (obj.style.height == \"17px\"){      \n" +
					"				obj.style.height=\"\";              \n" +
					"				obj.style.overflow=\"visible\";     \n" +
					"			}else{                                  \n" +
					"				obj.style.height=\"17px\";          \n" +
					"				obj.style.overflow=\"hidden\";      \n" +
					"			}                                       \n" +
					"		}                                           \n" +
					"	</script>                                       \n";

	public String show(String key) {
		StringBuffer sb = new StringBuffer();
		LayoutManager manager = LayoutManager.getManager();
		String[] messageNames = manager.getAllLayoutName();

		sb.append(SCRIPT);
		sb.append("message | key = " + key);
		sb.append("<br>");

		int count = 0;
		for(int i=0; i<messageNames.length; i++) {
			if ("".equals(key.trim()) || messageNames[i].indexOf(key) != -1) {
				count++;
			}
		}

		int resultCount = 0;
		for(int i=0; i<messageNames.length; i++) {
			if ("".equals(key.trim()) || messageNames[i].indexOf(key) != -1) {
				if (count > 1) {
					sb.append("<div style=\"height: 17px; margin: 0px 0px 0px 0px;overflow: hidden;padding:0px 0px 0px 0px;cursor:hand;\" ondblclick=\"toggle(this)\">");
				}
				Layout l = manager.getLayoutByName(messageNames[i]);
				if(l != null) {
					sb.append("<pre style=\"padding:0px 0px 0px 0px;margin: 0px 0px 0px 0px\">");
					sb.append("(<a href='/layout.jsp?reload=" + messageNames[i] + "'>reload</a>)&nbsp;");
					sb.append(l.getRootItem().toString());
					sb.append("</pre>");
				}
				else {
					sb.append("<pre style=\"padding:0px 0px 0px 0px;margin: 0px 0px 0px 0px\">");
					sb.append("(<a href='/layout.jsp/reload=" + messageNames[i] + "'>reload</a>)&nbsp;");
					sb.append("Layout not found!");
					sb.append("</pre>");
				}

				if (count > 1) {
					sb.append("</div>");
					sb.append("<div style=\"height: 1px; overflow: hidden;border:0px;background-color:black;\"></div>");
				}

				/**
				 * 10개 까지만 뿌려준다.
				 */
				if (resultCount++ >= 100)
					break;
			}
		}
		return sb.toString();
	}

	public String reload(String key) throws Exception {
		if (LayoutManager.getManager().getLayoutByName(key) == null)
			return "layout '" + key + "' does not exist";

		LayoutManager.getManager().reload(key);
		return "reload message '" + key + "' successfully";
	}
%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");

	String key = request.getParameter("search");
	if (org.apache.commons.lang3.StringUtils.isBlank(key)){
		key = "";
	}

	String reload = request.getParameter("reload");

	boolean isReload = false;
	if (org.apache.commons.lang3.StringUtils.isNotBlank(reload)){
		isReload = true;
		key = reload;
	}


	String result = "";
	try {
		if (isReload) {
			result = reload(key);
		} else {
			result = show(key);
		}
	} catch(Throwable e) {
		result = "<pre>" + ExceptionStackTrace.dump(e) + "</pre>";
	}

	response.setContentType("text/html");
%>
<%=result%>


