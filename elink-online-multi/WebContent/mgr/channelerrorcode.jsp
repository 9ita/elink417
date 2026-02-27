<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" contentType="text/html;charset=utf-8"%>
<%@ page import="com.eactive.eai.common.EAITable"%>
<%@ page import="com.eactive.eai.custom.stderrorcode.*"%>

<%
    ChannelErrorCodeManager manager = ChannelErrorCodeManager.getInstance();
    String[]          alls    = manager.getAllKeyNames();
    String            action  = request.getParameter("actionType");
    
    String selectedKey = request.getParameter("selectedKey");
    if(selectedKey == null && alls.length>=1) {
       selectedKey = alls[0];
    }
    if ("reloadAll".equals(action)){
       manager.reload();
    }else {
       ;
    }
       
    ChannelErrorCodeVO vo = null;
    if(selectedKey != null){    
       vo = manager.getChannelErrorCode(selectedKey);
    }
%>
<html>
    <head>
        <title>
            ChannelErrorCode Manager
        </title>
        <script>
        function doAction() {
            document.frm.submit();
        }
        /*
        function managerReload(){ 
           document.frm.actionType.value="reload";
           document.frm.submit();
           
        }
        */
        function managerReloadAll(){
           document.frm.actionType.value="reloadAll";
           document.frm.submit();
        }        
        function doSearch(){
           
           var searchValue = document.frm.code.value;
           document.frm.selectedKey.value = searchValue;
           document.frm.submit();
        }
        function enterEvent(){
           if(window.event.keyCode==13){
              doSearch();
           }
        }
        </script>
    </head>
    <body>
        <p style="font-size:12pt;">
        <b>표준오류코드 관리</b> <br><br>
        </p>
        <form name="frm" action="">
        <input type="hidden" name="actionType" value="">
        <table width="800" border=0 bgcolor='black' cellpadding="1" cellspacing="1">
           <tr bgcolor='white'>
               <td align='right' rowspan="2" width='350' bgcolor="#ccccff">채널오류코드키(에러코드+"_"+에러타입):&nbsp;&nbsp;</td>
               <td align='left'>&nbsp;<select name="selectedKey" onchange="doAction();" style="width:98%;" >
               <%
                   for(int i=0;i<alls.length;i++) {
               %>
                   <option value="<%=alls[i]%>" <%= (alls[i].equals(selectedKey)) ? "selected" : "" %>><%=alls[i]%>
               <%  
                   }
               %></select>
               </td>
               <td width='70'><input type="button" name="reloadAll" value="reloadAll" onClick="managerReloadAll()" /></td>
           </tr>
           <tr bgcolor='white'>
              <td align='left' >&nbsp;<input type="edit" name="code" onkeydown="enterEvent()" value="<%=selectedKey%>" style="width:98%;" /></td> 
               <td colspan=2 rowspan=2 align='center'><input type="button" name="search" value="search" onClick="doSearch()" /></td>
           </tr>
        </table>
        <br>
        <table width="800" border=0 bgcolor='black' cellpadding="1" cellspacing="1">
        <tr bgcolor='white'>
            <td align='right' colspan=2 bgcolor="#003366">&nbsp; <font color="yellow"><b>내용</b> &nbsp;</font></td>
        </tr>
<%
    if(vo != null) {
%>        
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러코드  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorCode" style="width:98%" value="<%=vo.getErrCd()%>" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러타입  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="<%=vo.getType()%>" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러메시지  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="<%=vo.getErrMsg()%>" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 채널오류코드  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="<%=vo.getChannelErrCd()%>" readonly></td>
        </tr>

 <%
    }else{
%>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러코드  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorCode" style="width:98%" value="" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러타입  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 에러메시지  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="" readonly></td>
        </tr>
        <tr bgcolor='white'>
            <td align='right' width='350' bgcolor="#ccccff">&nbsp; 채널오류코드  : &nbsp;&nbsp;</td>
            <td align='left' style="height:40px;">&nbsp;<input type="text" name="errorMsg" style="width:98%" value="" readonly></td>
        </tr>
<%
    }
%>
        
        </table>
        </form>
    </body>
</html>