<%@ page import="java.io.*, java.util.*"%>
<%
String sCurrentPageNum = request.getParameter("CURRENT_PAGE_NUM");
if ( sCurrentPageNum == null || sCurrentPageNum.equals("") ) 
{
	sCurrentPageNum = "1";
}
int nCurrentPageNum = Integer.parseInt(sCurrentPageNum);
%>