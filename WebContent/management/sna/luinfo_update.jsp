<%@ page import="java.io.*, java.util.*"%>
<%@ page contentType="text/html;charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.wca.jdbc.SQLData"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.SelectBoxData"%>
<%@ page import="com.eactive.eai.adapter.wca.global.WCADefine"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.PathInfoEx"%> 
<%@ page import="com.eactive.eai.adapter.wca.util.MyUtil"%>


<%
String IMAGE_PATH   = request.getContextPath() + PathInfoEx.IMAGE_PATH;
String CSS_FILE     = request.getContextPath() + PathInfoEx.CSS_FILE;
String JS_PATH      = request.getContextPath() + PathInfoEx.JS_PATH;

String FORM_NAME    = "FRM_SNA";

SQLData data = (SQLData)request.getAttribute("RESULT");
int nRsltCnt = 0;
if(data != null)
    nRsltCnt 		= data.getDispDatasCount();

// 데이타가 존재하지 않을 경우 Error Page
if (data ==null || nRsltCnt < 1)
{
    request.setAttribute("errorMessage", "데이타가 존재하지 않습니다.");
    RequestDispatcher rd = request.getRequestDispatcher(PathInfoEx.P_ERROR);
    rd.forward(request, response);
    return;
}

String sNodeName            = data.getSQLStringData("AdptrGstatSevrName0");    
String sAdapterGroupName    = data.getSQLStringData("AdptrGroupName0");
String sLUGroupName         = data.getSQLStringData("LUGroupName0");
String sDispLUGroupName     = SelectBoxData.getInstance().getDispLUGrpName(sLUGroupName);
String sPUName              = data.getSQLStringData("PUName0");
String sLUName              = data.getSQLStringData("LUName0");
String sTranMode            = SelectBoxData.getInstance().getLUGTranMode (data.getSQLStringData("SndrcvDstcd0"));
String sApplyID             = data.getSQLStringData("UapplIDName0");
String sBackupLUYN          = SelectBoxData.getInstance().getBackupLUYN(data.getSQLStringData("BkupLUYn0"));
String sRegDateTime         = data.getSQLStringData("LUInfoRegiHMS0");
String sUpdateDateTime      = data.getSQLStringData("LUAmndHMS0");
String sRegDate             = "";
String sRegTime             = "";
String sUpdateDate          = "";
String sUpdateTime          = "";

if (sRegDateTime.length() >= 8) sRegDate = MyUtil.formatDate(sRegDateTime.substring(0,8));
if (sRegDateTime.length() >= 16) sRegTime = MyUtil.formatMilliTime(sRegDateTime.substring(8,16));

if (sUpdateDateTime.length() >= 8) sUpdateDate = MyUtil.formatDate(sUpdateDateTime.substring(0,8));
if (sUpdateDateTime.length() >= 16) sUpdateTime = MyUtil.formatMilliTime(sUpdateDateTime.substring(8,16));

// 로그 정보
String sLogYN               = SelectBoxData.getInstance().getLogYN (data.getSQLStringData("LogUseYn0"));
String sLogLevel            = SelectBoxData.getInstance().getLogLevel (data.getSQLStringData("LogLvelName0"));
String sLogSize             = data.getSQLStringData("MaxLogFileVal0");
%>

<HTML>
<HEAD>		
<title>LU 세션 정보 수정</title>
<LINK href="<%=CSS_FILE%>" type="text/css" rel=stylesheet>
<script language="javascript" src="<%=JS_PATH%>/snaFormat.js"></script>
<script language="javascript" src="<%=JS_PATH%>/snaValidate.js"></script>
<script language="javascript">
function fnLUInfoUpdate()
{ 
    if (!LUInfoUpdateValidate("<%=FORM_NAME%>")) 
        return;
    if(window.confirm('LU 정보를 수정하시겠습니까?\r ') )
    {
        document.<%=FORM_NAME%>.TYPE.value = "UPDATE";
        document.<%=FORM_NAME%>.action = "<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
        document.<%=FORM_NAME%>.method = "post";    
        document.<%=FORM_NAME%>.submit();
    }
}
function fnLUInfoInit()
{
    document.<%=FORM_NAME%>.reset();
}

function initPage() {
}
<jsp:include page="/fwadmin/common/initPage.jsp">
    <jsp:param name="PageName" value="/management/sna/lu.xml"/>
</jsp:include>
</script>
</HEAD>
<body leftmargin="0" topmargin="0" marginwidth="0" marginheight="0" onload="start();">
<FORM name="<%=FORM_NAME%>" method=post action="">
<table cellspacing="3" cellpadding="2" width="765" border="0">
  <!-- header -->
  <tr  valign="top">
    <td>
        <table cellspacing="3" cellpadding="2" width="100%">
          <tr>
            <td>
                <table width="100%" cellspacing="0" cellpadding="0">
                  <tr>
                    <td align=right class="location">운영관리 > 어댑터 > LU > LU 관리</td>            
                  </tr>
                </table>
                <table width="765" cellspacing="1" cellpadding="0">
                  <tr>
                    <td><img src="<%=IMAGE_PATH%>/ic_submain.gif"><font class="pagetitle"> LU 수정</font></td>
                  </tr>
                </table>
            </td>
          </tr>
        </table>
    </td>
  </tr>
  <tr>
    <td height="5"></td>
  </tr>
  <tr>
		<td>
			<table cellspacing="2" cellpadding="4" border="0" width="100%">              
				<TR>
						<TD style="PADDING-TOP:1px;border-width:1;border-style:inset;background-color:#F0E68C;;font-size:11" height=40><font color="#2f4f4f"><label id="LUUpdatePage"></label></font></TD>
				</TR>
			</TABLE>
		</td>
  </tr> 
  <tr>
    <td>           
        <table cellspacing="0" cellpadding="0" border="0" width="100%">              
          <tr>
            <td align="right">
                <a href ="javascript:fnLUInfoUpdate()"><img src="<%=IMAGE_PATH%>/btn_modify.gif" border="0"></a>
                <a href ="javascript:fnLUInfoInit()"><img src="<%=IMAGE_PATH%>/btn_initialize.gif" border="0"></a>
            </td>
          </tr>
        </table>            
    <!--/td>
  </tr>
  <tr>
    <td align="center"-->
       <table width="100%" cellspacing="1" cellpadding="0" class="table">
            <tr>
                <td class="td_header" id="lnodeName" colspan="2">어&nbsp;댑&nbsp;터&nbsp;&nbsp;기&nbsp;동&nbsp;서&nbsp;버&nbsp;명<span class="necessary"> *</span></td>
                <td bgcolor="#FFFFFF" class="td_left" colspan="3"><%=sNodeName%></td>
            </tr>
            <tr>
                <td class="td_header" id="ladapterGroup" colspan="2">어&nbsp;&nbsp;댑&nbsp;&nbsp;터 &nbsp;&nbsp;&nbsp;&nbsp;그&nbsp;&nbsp;룹&nbsp;&nbsp;명<span class="necessary"> *</span></td>                
                <td bgcolor="#FFFFFF" class="td_left" colspan="3"><%=sAdapterGroupName%></td>
            </tr>
            <tr>
                <td class="td_header" id="lluGroup" colspan="2">L&nbsp;&nbsp;&nbsp;U &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;그&nbsp;&nbsp;&nbsp;룹&nbsp;&nbsp;&nbsp;명<span class="necessary"> *</span></td>                
                <td bgcolor="#FFFFFF" class="td_left" colspan="3" width="250"><%=sLUGroupName%></td>
            </tr>
            <tr>
                <td class="table_header" id="lpuName" colspan="2">P&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;U&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;명<span class="necessary"> *</span></td>                
                <td bgcolor="#FFFFFF" class="td_left" colspan="3"><%=sPUName%></td>
            </tr>
			<tr>
                <td class="table_header" id="lluName" colspan="2">L&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;U&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;명<span class="necessary"> *</span></td>
                <td bgcolor="#FFFFFF" class="td_left"><%=sLUName%></td>
                <td class="table_header" id="lbackupLUYN">백&nbsp;업&nbsp;&nbsp;&nbsp;L&nbsp;U&nbsp;&nbsp;여&nbsp;부<span class="necessary"> *</span></td>                
                <td bgcolor="#FFFFFF" class="td_left">
                    <select name="BKUPLUYN" class="slt">
                        <%=sBackupLUYN%>
                    </select>	
                </td>
            </tr>
            <tr>
                <td class="table_header" id="ltranMode" colspan="2">송&nbsp;&nbsp;&nbsp;수&nbsp;&nbsp;&nbsp;신&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;구&nbsp;&nbsp;&nbsp;&nbsp;분<span class="necessary"> *</span></td>
                <td bgcolor="#FFFFFF" class="td_left">
                    <select name="SRECEMODE" class="slt">
                        <%=sTranMode%>
                    </select>
                </td>
            
                <td class="table_header" id="lapplyId">어플리케이션 ID값<span class="necessary"> *</span></td>
                <td bgcolor="#FFFFFF" class="td_left">                   
                    <INPUT name="APPLID" value="<%=sApplyID%>" maxLength=10 size=10 class="input">
                </td>
            </tr>
            <tr>
                <td class="table_header" id="lRegisterDate" colspan="2">등&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;록&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;일</td>
                <td bgcolor="#FFFFFF" class="td_left"><%=sRegDate + " " + sRegTime%>
                </td>
           
                <td class="table_header" id="lUpdateDate">수&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;정&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;일</td>
                <td bgcolor="#FFFFFF" class="td_left"><%=sUpdateDate + " " + sUpdateTime%>
                </td>
            </tr>
            <tr>
                <td class="td_header" rowspan="3" width="80">LU 로그 정보</td>
                <td class="td_header" id="llogYN" width="120">로&nbsp;그&nbsp;&nbsp;사&nbsp;용&nbsp;여&nbsp;부</td>                
                <td bgcolor="#FFFFFF" class="td_left" colspan="3">
                    <select name="LOGUSGYN" class="slt" >
                        <%=sLogYN%>
                    </select>                    
                </td>
            </tr>        
            <tr>
                <td class="td_header" id="llogLevel">로&nbsp;그 &nbsp;&nbsp;&nbsp;&nbsp;레&nbsp;벨&nbsp;명</td>
                <td bgcolor="#FFFFFF" class="td_left" colspan="3">                    
                    <select name="LOGLVL" class="slt" >
                        <%=sLogLevel%>
                    </select> 
                </td>
            </tr>
            <tr>
                <td class="td_header" id="llogSize">최대 로그 파일 값</td>                
                <td bgcolor="#FFFFFF" class="td_left" colspan="3">                    
                    <INPUT name="GRSTLOGFILESIZE" value="<%=sLogSize%>" maxLength=38 size=3 class="input">MB
                </td>
            </tr>   
        </table>        
        
    </td>
  </tr>
  
</table>
    
    
<INPUT type=hidden name=TYPE value="">
<INPUT type=hidden name=NODENM value="<%=sNodeName%>">
<INPUT type=hidden name=ADPTGRPNM value="<%=sAdapterGroupName%>">
<INPUT type=hidden name=LUGRPNM value="<%=sDispLUGroupName%>">
<INPUT type=hidden name=PUNM value="<%=sPUName%>">
<INPUT type=hidden name=LUNM value="<%=sLUName%>">
</FORM>
</body>


