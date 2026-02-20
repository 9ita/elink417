<%@ page import="java.io.*, java.util.*"%>
<%@ page contentType="text/html;charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.wca.jdbc.SQLData"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.SelectBoxData"%>
<%@ page import="com.eactive.eai.adapter.wca.global.WCADefine"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.PathInfoEx"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.TableInfoEx"%>
<%@ page import="com.eactive.eai.adapter.wca.servlet.TableStyle"%>
<%@ page import="com.eactive.eai.adapter.wca.util.MyUtil"%>


<%@ include file="pageUtil.jsp"%>

<%
String IMAGE_PATH   = request.getContextPath() + PathInfoEx.IMAGE_PATH;
String CSS_FILE     = request.getContextPath() + PathInfoEx.CSS_FILE;
String JS_PATH      = request.getContextPath() + PathInfoEx.JS_PATH;
String FORM_NAME    = "FRM_SNA";

String sDeleteRecID = TableInfoEx.DELETE_RECODE_ID;
String sDelimeter   = TableInfoEx.DELETE_RECODE_DELIMETER;

SQLData data = (SQLData)request.getAttribute("RESULT");
int nRsltCnt = 0;
if(data != null)
    nRsltCnt 		= data.getDispDatasCount();
    
String srEaiSystemName       = SelectBoxData.getInstance().getNodeName(request.getParameter("NODENM"));    
String srAdapterGroupName    = SelectBoxData.getInstance().getAdapterGrpName(request.getParameter("ADPTGRPNM"));
String srLUGrpName           = SelectBoxData.getInstance().getLUGrpName(request.getParameter("NODENM"), request.getParameter("ADPTGRPNM"), request.getParameter("LUGRPNM"));
String srUpmuName            = SelectBoxData.getInstance().getUpmuName(request.getParameter("UPMUNAME"));


String	ASC			= TableInfoEx.SORT_ASC;
String	DESC		= TableInfoEx.SORT_DESC;

String srSortColumn = request.getParameter("SORT_COLUMN")==null? "": request.getParameter("SORT_COLUMN");
String srSortNodeName = request.getParameter("SORT_NODENM")==null? ASC: request.getParameter("SORT_NODENM");
String srSortAdapterGrpName = request.getParameter("SORT_ADPTGRPNM")==null? ASC: request.getParameter("SORT_ADPTGRPNM");
String srSortLUGrpName = request.getParameter("SORT_LUGRPNM")==null? ASC: request.getParameter("SORT_LUGRPNM");
String srSortPUName = request.getParameter("SORT_PUNM")==null? ASC: request.getParameter("SORT_PUNM");
String srSortLUName = request.getParameter("SORT_LUNM")==null? ASC: request.getParameter("SORT_LUNM");
%>

<HTML>
<HEAD>		
<title>LU 세션 정보</title>
<LINK href="<%=CSS_FILE%>" type="text/css" rel=stylesheet>
<script language="javascript" src="<%=JS_PATH%>/snaCheckbox.js"></script>
<script language="javascript">
function fnLUInfoList()
{ 
    document.<%=FORM_NAME%>.CURRENT_PAGE_NUM.value = "1";
    document.<%=FORM_NAME%>.TYPE.value = "LIST";
    document.<%=FORM_NAME%>.action="<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
    document.<%=FORM_NAME%>.submit();    
}

function fnGoPage(page)
{
    document.<%=FORM_NAME%>.CURRENT_PAGE_NUM.value = page;
    document.<%=FORM_NAME%>.TYPE.value = "LIST";
    document.<%=FORM_NAME%>.action="<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
    document.<%=FORM_NAME%>.submit();    
}

function fnLUInfoInsert()
{
    document.<%=FORM_NAME%>.action="<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_INSERT%>";
    document.<%=FORM_NAME%>.method = "post";
    document.<%=FORM_NAME%>.submit();
}

function fnLUInfoUpdate(seletedIndex)
{
    document.<%=FORM_NAME%>.TYPE.value = "UPDATE_SELECT";
    document.<%=FORM_NAME%>.UPDATE_DATA.value = eval("document.<%=FORM_NAME%>.<%=TableInfoEx.DELETE_RECODE_ID%>" + seletedIndex).value;
    document.<%=FORM_NAME%>.action="<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
    document.<%=FORM_NAME%>.method = "post";
    document.<%=FORM_NAME%>.submit();
}

function fnLUInfoApply()
{
    if(window.confirm('LU 정보를 적용하시겠습니까?\r ') )
    {			
        document.<%=FORM_NAME%>.TYPE.value = "APPLY";
        document.<%=FORM_NAME%>.action = "<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
        document.<%=FORM_NAME%>.method = "post";
        document.<%=FORM_NAME%>.submit();
    }
}

function fnLUInfoDelete()
{
    fnSelectCheck('<%=FORM_NAME%>', '<%=sDeleteRecID%>', '<%=nRsltCnt%>' );	
	if ( isChecked == 0 )	
		alert("삭제할 LU 정보를 선택하세요!");
	else
	{
		if(window.confirm('선택한 LU 정보를 삭제하시겠습니까?\r ') )
		{			
            document.<%=FORM_NAME%>.TYPE.value = "DELETE";
            document.<%=FORM_NAME%>.action = "<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
            document.<%=FORM_NAME%>.method = "post";
			document.<%=FORM_NAME%>.SQL_CNT.value=isChecked;
			document.<%=FORM_NAME%>.submit();
		}
	}
}

function fnSortedList(sort_column)
{
    var o_column = "document.<%=FORM_NAME%>." + sort_column;    
    if (eval(o_column).value == "<%=ASC%>")
        eval(o_column).value = "<%=DESC%>";
    else 
        eval(o_column).value = "<%=ASC%>";
    
    document.<%=FORM_NAME%>.CURRENT_PAGE_NUM.value = "<%=sCurrentPageNum%>";
    document.<%=FORM_NAME%>.SORT_COLUMN.value = sort_column;
    document.<%=FORM_NAME%>.TYPE.value = "LIST";
    document.<%=FORM_NAME%>.action="<%=request.getContextPath()%><%=PathInfoEx.P_LU_INFO_SERVLET%>";
    document.<%=FORM_NAME%>.submit();    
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
  <tr valign="top">
    <td>
        <table cellspacing="0" cellpadding="0" width="100%">
          <tr>
            <td>
                <table width="100%" cellspacing="1" cellpadding="0">
                  <tr>
                    <td align=right class="location">운영관리 > 어댑터 > LU > LU 관리</td>                    
                  </tr>
                </table>
                <table width="100%" cellspacing="1" cellpadding="0">
                  <tr>
                    <td><img src="<%=IMAGE_PATH%>/ic_submain.gif"><font class="pagetitle"> LU 조회</font></td>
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
						<TD style="PADDING-TOP:1px;border-width:1;border-style:inset;background-color:#F0E68C;;font-size:11" height=40><font color="#2f4f4f"><label id="LUListPage"></label></font></TD>
				</TR>
			</TABLE>
		</td>
  </tr>
  <tr>
    <td align="center">           
        <table cellspacing="0" cellpadding="1" border="0" width="100%">              
          <tr>
            <td align="left" colspan="2">&nbsp;어댑터&nbsp;기동&nbsp;서버명: 
                <select name="NODENM" class="slt" onChange="fnLUInfoList();">
                    <option value ="<%=SelectBoxData.ALL_SEARCH%>">전체</option>
                    <%=srEaiSystemName%>
                </select>                
            </td>
          </tr>
          <tr>
            <td align="left">
                &nbsp;어&nbsp;댑&nbsp;터&nbsp;&nbsp;&nbsp;그&nbsp;룹&nbsp;명 : 
                <select name="ADPTGRPNM" class="slt" onChange="fnLUInfoList();">
                    <option value ="<%=SelectBoxData.ALL_SEARCH%>">전체</option>
                    <%=srAdapterGroupName%>
                </select>
                LU 그룹명 :
                <select name="LUGRPNM" class="slt" onChange="fnLUInfoList();">
                    <option value ="<%=SelectBoxData.ALL_SEARCH%>">전체</option>
                    <%=srLUGrpName%>
                </select>
                업무이름: 
                <select name="UPMUNAME" class="slt" onChange="fnLUInfoList();">
                    <option value ="<%=SelectBoxData.ALL_SEARCH%>">전체</option>
                    <%=srUpmuName%>
                </select>                
            </td>
            <td align="right">
                <a href ="javascript:fnLUInfoInsert()"><img src="<%=IMAGE_PATH%>/btn_new.gif" border="0"></a>
                <a href ="javascript:fnLUInfoDelete()"><img src="<%=IMAGE_PATH%>/btn_delete.gif" border="0"></a>
                <a href ="javascript:fnLUInfoList()"><img src="<%=IMAGE_PATH%>/btn_search.gif" border="0"></a>
            </td>
          </tr>
        </table>
    <!--/td>
  </tr>  
  <tr>
    <td align="center"-->
        <!-- 검색 내용 -->
        <table cellspacing="1" cellpadding="0" border="0" width="100%" class='table'>              
            <tr>
                <td class="table_header"><input type="checkbox" width="30" id ="chkID" name="CHKALL" onClick="fnCheckAll(this, '<%=FORM_NAME%>', '<%=sDeleteRecID%>', '<%=nRsltCnt%>')"></td>
                <td class="table_header" id="lno" >NO</td>
                <td class="table_header" id="lnodeName"><a style="cursor:hand" onClick="javascript:fnSortedList('SORT_NODENM');">어댑터 기동<br>&nbsp;서&nbsp; 버&nbsp; 명  <%=srSortNodeName%></a></td>
                <td class="table_header" id="ladapterGroup"><a style="cursor:hand" onClick="javascript:fnSortedList('SORT_ADPTGRPNM');">어댑터그룹명  <%=srSortAdapterGrpName%></a></td>
                <td class="table_header" id="lluGroup"><a style="cursor:hand" onClick="javascript:fnSortedList('SORT_LUGRPNM');">LU그룹명  <%=srSortLUGrpName%></a></td>
                <td class="table_header" id="lpuName"><a style="cursor:hand" onClick="javascript:fnSortedList('SORT_PUNM');">PU명<%=srSortPUName%></a></td>
                <td class="table_header" id="lluName"><a style="cursor:hand" onClick="javascript:fnSortedList('SORT_LUNM');">LU명 <%=srSortLUName%></a></td>
                <td class="table_header" id="ltranMode">송수신 구분</td>
                <td class="table_header" id="lapplyId">어플리케이션 <br>ID명</td>
								<td class="table_header" id="lbackupLUYN">백업 LU</td>
            </tr>
            <%
            if(nRsltCnt > 0)
            {		
                int    nNo = 0;
                String sNodeName = "";
                String sAdapterGroup = "";
                String sLUGroup = "";
                String sDispLUGroup = "";
                String sPUName = "";
                String sLUName = "";
                String sTranMode = "";
                String sApplyID = "";
                String sBackupLUYN = "";
                String sRegDate = "";
                String sModifyDate = "";
                String sScript = "";
                
                for (int nIndx = 0 ; nIndx < nRsltCnt; nIndx++)
                {	
                     sNodeName = data.getSQLStringData("AdptrGstatSevrName" + nIndx);				 
                     sAdapterGroup = data.getSQLStringData("AdptrGroupName" + nIndx);				 
                     sLUGroup = data.getSQLStringData("LUGroupName" + nIndx);				 
                     sPUName = data.getSQLStringData("PUName" + nIndx);
                     sLUName = data.getSQLStringData("LUName" + nIndx);
                     sTranMode = data.getSQLStringData("SndrcvDstcd" + nIndx);		
                     sApplyID = data.getSQLStringData("UapplIDName" + nIndx);		
                     sBackupLUYN = data.getSQLStringData("BkupLUYn" + nIndx);		
                     sRegDate = data.getSQLStringData("LUInfoRegiHMS" + nIndx);
                     sModifyDate = data.getSQLStringData("LUAmndHMS" + nIndx); 
                     
                     sRegDate = MyUtil.formatDate(sRegDate);
                     sModifyDate = MyUtil.formatDate(sModifyDate);
                     for(int nRoop=0; nRoop<WCADefine.LU_TRAN_MODE.length; nRoop++)
                     {
                        if (sTranMode.equals(WCADefine.LU_TRAN_MODE[nRoop][0]))
                            sTranMode = WCADefine.LU_TRAN_MODE[nRoop][1];
                     }
                     nNo = ((nCurrentPageNum-1) * TableStyle.DISP_ROWS_COUNT) + nIndx + 1;
                     sScript = "onclick=\"javascript:fnLUInfoUpdate(" + nIndx + ");\"";
                     
                     sDispLUGroup = SelectBoxData.getInstance().getDispLUGrpName(sLUGroup);
            %>
            <tr bgcolor="#FFFFFF" <%=TableStyle.S_TR_MOUSE_OVER%>>
                <td class='td_center'><input type="checkbox" name="<%=sDeleteRecID + String.valueOf(nIndx)%>" value="<%=sNodeName + sDelimeter + sAdapterGroup + sDelimeter + sDispLUGroup + sDelimeter + sPUName + sDelimeter + sLUName%>"></td>
                <td class='td_right' <%=sScript%>><%=String.valueOf(nNo)%></td>
                <td class='td_left' <%=sScript%>><%=sNodeName%></td>
                <td class='td_left' <%=sScript%>><%=sAdapterGroup%></td>
                <td class='td_left' <%=sScript%>><%=sDispLUGroup%></td>
                <td class='td_left' <%=sScript%>><%=sPUName%></td>
                <td class='td_left' <%=sScript%>><%=sLUName%></td>
                <td class='td_left' <%=sScript%>><%=sTranMode%></td>
                <td class='td_left' <%=sScript%>><%=sApplyID%></td>
                <td class='td_left' <%=sScript%>><%=sBackupLUYN%></td>
                <!--td class='td_center' <%=sScript%>><%=sRegDate%></td>
                <td class='td_center' <%=sScript%>><%=sModifyDate%></td-->
            </tr>
            <%
                }
            %>
        </table>
        <table width="100%" cellspacing="1" class ="page" cellpadding="0" border=0>  
            <tr height="2"><td></td></tr>
            <tr> 
                <td height='1' bgcolor='#7F7F7F'><img src='<%=IMAGE_PATH%>/0.gif' width='1' height='1'></td>
            </tr>
            <tr> 
                <td bgcolor="#F1F2F2" height="36"> 
                    <table width="100%" border="0" cellspacing="0" cellpadding="0">
                        <tr> 
                            <td align="center" class="txt">
                                <%=data.getPageHtmlData("fnGoPage", IMAGE_PATH)%>
                            </td>
                        </tr>
                    </table>
                </td>
            </tr>
            <tr> 
                <td height='1' bgcolor='#7F7F7F'><img src='<%=IMAGE_PATH%>/0.gif' width='1' height='1'></td>
            </tr>            
        </table>
        <%
        }
        if(nRsltCnt <= 0)
        {
        %>
        <table width="100%" border="0" cellpadding="0" cellspacing="1">
            <tr height="20"><td class ="dataNotFound"> 검색된 자료가 존재하지 않습니다.</td></tr>
        </table>
        <%
        }
        %>
    </td>
  </tr>  
 
</table>
    
    
<INPUT type=hidden name=TYPE value="">
<INPUT type=hidden name=CURRENT_PAGE_NUM value="">
<INPUT type=hidden name=SQL_CNT value="">
<input type="hidden" name="UPDATE_DATA" value ="">

<input type="hidden" name="SORT_COLUMN"  value="">
<input type="hidden" name="SORT_NODENM"  value="<%=srSortNodeName%>">
<input type="hidden" name="SORT_ADPTGRPNM"  value="<%=srSortAdapterGrpName%>">
<input type="hidden" name="SORT_LUGRPNM"  value="<%=srSortLUGrpName%>">
<input type="hidden" name="SORT_PUNM"  value="<%=srSortPUName%>">
<input type="hidden" name="SORT_LUNM"  value="<%=srSortLUName%>">

</FORM>
</body>

