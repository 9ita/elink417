<%@ page contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="java.io.File" %>
<%@ page import="java.io.IOException" %>
<%@ page import="java.io.RandomAccessFile" %>
<%@ page import="com.eactive.eai.common.util.CharsetDecoderUtil" %>
<%
	
	int MAX_SIZE = 100 * 1024;
	int totalLength = 0;
//
//  어댑터 로그 조회
//
    String logLevel   = request.getParameter("logLevel");
	String searchText = request.getParameter("searchText");
    String fileName   = request.getParameter("fileName");
    String checkHead  = request.getParameter("checkHead"); // YUN_DEBUG (2008.05.22) first data check of line
    
    boolean isSearch = false;
    boolean isSearchLevel = false;
    
    String skipLineCount   = request.getParameter("skipLineCount");
    int sLineNo = 0;
    try {
    	sLineNo = Integer.parseInt(skipLineCount);
    }
    catch(Exception ex) {
    	sLineNo = 0;
    }
    
    if( null == logLevel || logLevel.equals("TOTAL") ) {
    	logLevel = "" ;
    }
    else {
    	isSearchLevel = true;
    }
    
    if( null == searchText ) {
    	searchText = "" ;
    }
    else {
    	isSearch = true;
    }
    
    if( null == fileName ) {
    	fileName = "" ;
    	return;
    }
    
    if( null == checkHead ) {
    	checkHead = "" ;
    }
    
    RandomAccessFile randomaccessfile = null;
    ArrayList errorContentList = new ArrayList();
	
    try {
        File file = new File(fileName);
        randomaccessfile = new RandomAccessFile(file, "r");
        long currentPoint = 0L;
        randomaccessfile.getFilePointer();
        String currentText = null;
        //---------------------------------------------------------
        // 버퍼의 내용을 라인씩 읽어 들인다.
        //---------------------------------------------------------
        int count = 0 ;
        int lineLen = 0 ;
        int checkLen = checkHead.length();
        
        do {
            // 마지막지점 검색
            randomaccessfile.seek(currentPoint);
            // 마지막지점의 라인을 읽어온다.
            currentText = randomaccessfile.readLine();
            currentText = currentText.trim();
            currentPoint = randomaccessfile.getFilePointer();

            count++;
			
            if(sLineNo > 0 && sLineNo >= count) {
            	continue;
            }
            
            if (currentText == null) {
                break;
            }
            
            lineLen = currentText.length();
            
            if ( lineLen == 0  ) {
                continue;
            }
            if( checkLen > 0 ) {
            	if( checkLen > lineLen || ! checkHead.equals(currentText.substring(0,checkLen))) {
            		continue;
            	}            	
            }

            // 만약 현 라인에 해당 로그 level 이 존재 하지 않거나  
//             if (currentText.indexOf(logLevel) >= 0
//                     && currentText.indexOf(searchText) >= 0) {

//             	// YUN_DEBUG (2008.05.22)
//             	// CharsetDecoderUtil class 는 rts_component.jar 를 참조한다.
//             	// 후에 rts_component.jar 를 제거할 경우 
//             	// 이 클래스 참조 하는 부분을 고려해야 한다.
//             	// 1. f/w 쪽의 encoding class 를 참조한다.
//             	// 2. rms_agentlib.jar 로 대체한다.
//             	out.println( count + ":" + CharsetDecoderUtil.toKor(currentText));
//             }
            
            if (isSearchLevel && currentText.indexOf(logLevel) < 0) continue;
            if (isSearch && currentText.indexOf(searchText)  < 0) continue;
            		
         	// 메모리 문제가 발생될 수 있으므로 Size를 제한 (20191024 dhlee)
            totalLength += lineLen;
            if(totalLength > MAX_SIZE) {
            	break;
            }
            out.println( count + ":" + CharsetDecoderUtil.toKor(currentText));
        } while (currentText != null);
    } catch (Exception e) {
        //e.printStackTrace();
    } finally {
        if (randomaccessfile != null) {
            try {
                randomaccessfile.close();
            } catch (IOException e) {
            }
        }
    }
%>