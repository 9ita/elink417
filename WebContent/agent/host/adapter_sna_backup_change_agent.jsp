<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.*"%>

<%
    try
    {
        //파라미터
        String adapterType = request.getParameter("adapterType");
        String adapterGroupNm = request.getParameter("adapterGroupNm");
        String luGroupNm = request.getParameter("luGroupNm");
        String backupMode = request.getParameter("backupMode");
        
        boolean backup = false;

        //파라미터에 대한 null 처리
        if (adapterType == null)
            adapterType = "";
        if (adapterGroupNm == null)
            adapterGroupNm = "";
        if (luGroupNm == null)
            luGroupNm = "";
        if (backupMode == null)
            backupMode = "";

        if (backupMode.equals("true"))
            backup = true;
        else
            backup = false;

        String lugrpNodeNm = "";    
        String lugrpNm = "";
        
        StringTokenizer tok = new StringTokenizer(luGroupNm, ".");
        int             i = 0; 
        while(tok.hasMoreTokens()) {
            if(i > 2) 
                break;
            
            if(i == 0) {
                lugrpNodeNm = tok.nextToken();
            }
            
            if(i == 1) {
                lugrpNm = tok.nextToken();
            }
                
            i++;
        }
        
        com.eactive.eai.adapter.wca.cfg.SNAAdapterManager snaManager = com.eactive.eai.adapter.wca.cfg.SNAAdapterManager.getInstance();
        
        // snaManager.setManualBackupMode(adapterGroupNm, luGroupNm, backup);
        snaManager.setManualBackupMode(adapterGroupNm, lugrpNodeNm, lugrpNm, backup);

        out.print("You have performed a backup conversion.");
    }
    catch (Exception e)
    {
        out.print("The backup conversion failed.");
    }
%>