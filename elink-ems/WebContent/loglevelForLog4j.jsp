<%@ page contentType="text/html;charset=utf-8"%>
<%@page import="org.apache.log4j.LogManager"%>
<%@page import="org.apache.log4j.*"%>
<%@page import="java.util.*"%>
<% 

	String loggerName = request.getParameter("loggerName");
	String slevel      = request.getParameter("level");
	
	if (loggerName != null && !"".equals(loggerName) && slevel != null && !"".equals(slevel)){
		Level level = Level.ERROR;
		if ("DEBUG".equals(slevel)){
			level = Level.DEBUG;
		}else if ("INFO".equals(slevel)){
			level = Level.INFO;
		}else if ("WARN".equals(slevel)){
			level = Level.WARN;
		}else if ("ERROR".equals(slevel)){
			level = Level.ERROR;
		}else if ("FATAL".equals(slevel)){
			level = Level.FATAL;
		}
		LogManager.getLogger(loggerName).setLevel(level);
%>
	<%=loggerName %> 의 로그 level이 <%=slevel %> 로 변경되었습니다.
<%
	}

	java.util.Enumeration<Logger> log = LogManager.getCurrentLoggers();

%>
    <script type="text/javascript">
    function changeSessionKey(selectBox) {
        var loggerName = selectBox.title;
        var level = selectBox.value;
        document.frm.loggerName.value=loggerName;
        document.frm.level.value=level;
        document.frm.submit();
    }
</script>
<form name="frm" action="">
<input type=hidden name="loggerName" />
<input type=hidden name="level" />

</form>
<table>
<%
	ArrayList<String> al = new ArrayList<String>();
	while(log.hasMoreElements()){
		Logger l = log.nextElement();
		if (l.getLevel() !=null){
			al.add(l.getName());
		}
	}
	al.sort(null);
	for(String name : al){
		Logger l = LogManager.getLogger(name);
%>
<tr>
	<td><%=l.getName() %></td><td><select name="level" onchange="changeSessionKey(this)" title="<%=l.getName()%>">
				<option value="DEBUG" <%=Level.DEBUG==l.getLevel()?"selected":"" %>>
					DEBUG
				</option>
				<option value="INFO" <%=Level.INFO==l.getLevel()?"selected":"" %>>
					INFO
				</option>
				<option value="WARN" <%=Level.WARN==l.getLevel()?"selected":"" %>>
					WARN
				</option>
				<option value="ERROR" <%=Level.ERROR==l.getLevel()?"selected":"" %>>
					ERROR
				</option>
				<option value="FATAL" <%=Level.FATAL==l.getLevel()?"selected":"" %>>
					FATAL
				</option>
			</select>
	</td>
</tr>	
<%
	} 
%>
</table>
