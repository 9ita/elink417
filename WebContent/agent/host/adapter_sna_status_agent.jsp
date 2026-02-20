<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>
<?xml version="1.0" encoding="euc-kr"?>

<Dataset>
    <Columns>
        <Column Name="EaiSvrInstNm" Type="string" Size="255" />
        <Column Name="AdapterGroup" Type="string" Size="255" />
        <Column Name="Adapter" Type="string" Size="255" />
        <Column Name="LuNm" Type="string" Size="255" />
        <Column Name="AdapterGubun" Type="string" Size="255" />
        <Column Name="State" Type="string" Size="255" />
        <Column Name="Start" Type="string" Size="255" />
        <Column Name="StartStop" Type="string" Size="255" />
        <Column Name="LuBackupMode" Type="string" Size="255" />
        <Column Name="Switch" Type="string" Size="255" />
        <Column Name="AdapterGroupNm" Type="string" Size="255" />
    </Columns>
    <Rows>

<%
    String eaiSvrInstNm = request.getParameter("eaiSvrInstNm");

    //Exception process
    if (eaiSvrInstNm == null)
      eaiSvrInstNm = "";

    String luNode = "";
    String luNm = "";
    String luBackupMode = "";

    String stateColor = "";
    String stateText = "";

    String startColor = "";
    String startText = "";
    String startStop = "";
    String backupMode = "";
    
    com.eactive.eai.adapter.AdapterManager manager = com.eactive.eai.adapter.AdapterManager.getInstance();
    com.eactive.eai.adapter.wca.cfg.SNAAdapterManager snaManager = com.eactive.eai.adapter.wca.cfg.SNAAdapterManager.getInstance();
    
    java.util.HashMap voMap = manager.getAllAdapterGroupVO();

    //out.println(voMap.size());
    Iterator it = voMap.keySet().iterator();
    String[] groupNames = new String[voMap.size()];
    for (int i = 0; it.hasNext(); i++) {
      groupNames[i] = (String) it.next();
    }
    Arrays.sort(groupNames);

    for (int i = 0; i < groupNames.length; i++) {
        AdapterGroupVO gvo = manager.getAdapterGroupVO(groupNames[i]);

        if(gvo == null)
            continue;

        // SNA 형식이 아니면 Continue
        if(!gvo.getType().equals("SNA"))
            continue;
        
        Iterator it2 = gvo.getAdapters();

        for(int j = 0; it2.hasNext(); j++) {
            AdapterVO vo = (AdapterVO) it2.next();

            if(vo == null)
                continue;

            if(vo.isStatus()) {
                stateColor = "BLUE";
                stateText = "normal";
            } 
            else {
                stateColor = "RED";
                stateText = "abnormal";
            }

            if(vo.isStarted()) {
                startColor = "BLUE";
                startText = "starting";
                startStop = "03";
            } 
            else {
                startColor = "RED";
                startText = "stop";
                startStop = "01";
            }
          
            HashMap mapNodeBackupMode = snaManager.getLuGrpBackupModeMap(gvo.getName().trim());
            
            if(mapNodeBackupMode.size() == 0) {
%>
                <Row>
                    <Data><%=eaiSvrInstNm%></Data>
                    <Data><%=gvo.getName() + " [" + String.valueOf(gvo.currentTx()) + "]"%></Data>
                    <Data><%=vo.getName()%></Data>
                    <Data></Data>
                    <Data><%=gvo.getGubun()%></Data>
                    <Data><%=stateText%></Data>
                    <Data><%=startText%></Data>
                    <Data><%=startStop%></Data>
                    <Data></Data>
                    <Data></Data>
                    <Data><%=gvo.getName()%></Data>
                </Row>
<%
            }
            else {
                Iterator it3 = mapNodeBackupMode.keySet().iterator();
                
                
                // LU 그룹 노드 이름을 추출하여 정렬
                String[] nodeNames = new String[mapNodeBackupMode.size()];
                for(int x = 0; it3.hasNext(); x++) {
                    nodeNames[x] = (String)it3.next();
                }
                Arrays.sort(nodeNames);
                                
                for(int x = 0; x < nodeNames.length; x++) {
                    luNode = nodeNames[x];
                    HashMap mapGroupBackupMode = (HashMap)mapNodeBackupMode.get(luNode);
                    
                    
                    if(mapGroupBackupMode.size()== 0) {
                        continue;
                    }
                                        
                    Iterator it4 = mapGroupBackupMode.keySet().iterator();
                        
                    // LU 그룹이름을 추출하여 정렬
                    String[] luGroupNames = new String[mapGroupBackupMode.size()];
                    for(int y = 0; it4.hasNext(); y++) {
                        luGroupNames[y] = (String)it4.next();
                    }
                    Arrays.sort(luGroupNames);                          
                        
                    for(int y = 0; y < luGroupNames.length; y++) {
                        luNm = luGroupNames[y];
                        
                        String  sSessStat = (String)mapGroupBackupMode.get(luNm);
                        int     nPos = 0;
                        String  tempStateText = stateText;
                        String  tempBackupStateText = "";
                        
                        nPos = sSessStat.indexOf(":");
                        if(nPos != -1) {
                            tempStateText = sSessStat.substring(0, nPos);
                            tempBackupStateText = sSessStat.substring(nPos + 1);
                        }
                        else {
                            tempBackupStateText = sSessStat;
                        }
                            
                        if(tempStateText.equals("TRUE")) {
                            stateColor = "BLUE";
                            stateText = "normal";
                        } 
                        else {
                            stateColor = "RED";
                            stateText = "abnormal";
                        }
                        
                        if(tempBackupStateText.equals("TRUE"))
                            backupMode = "02";
                        else
                            backupMode = "02";
                         
                        if(tempBackupStateText.equals("TRUE"))
                            luBackupMode = "backup";
                        else
                            luBackupMode = "normal";                                                    
     
%>
                        <Row>
                            <Data><%=eaiSvrInstNm%></Data>
                            <Data><%=gvo.getName() + " [" + String.valueOf(gvo.currentTx()) + "]"%></Data>
                            <Data><%=vo.getName()%></Data>
                            <Data><%=luNode%>.<%=luNm%></Data>
                            <Data><%=gvo.getGubun()%></Data>
                            <Data><%=stateText%></Data>
                            <Data><%=startText%></Data>
                            <Data><%=startStop%></Data>
                            <Data><%=luBackupMode%></Data>
                            <Data><%=backupMode%></Data>
                            <Data><%=gvo.getName()%></Data>
                        </Row>
<%
                    } // end of for(y)
                } // end of for(x)
            } // end of if(mapNodeBackupMode.size() == 0)
        } // end of for(j)
    } // end of for(i)
%>
    </Rows>
</Dataset>
