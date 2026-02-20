package com.eactive.eai.common.util;

/** 
* 1. 기능 : 공통부 Header를 EAI에서 생성하거나 삭제해야하는 경우를 위한 Utility Class
* 2. 처리 개요 : 
*     - 메시지종류에 따라 헤더를 생성하거나 삭제하는 API를 제공
* 3. 주의사항 
*     - AD 의 경우는 S는 ADD, R 는 DELETE
*     - DA 의 경우는 S는 DELETE, R 는 ADD
* @author  : 
* @version : v 1.0.0
* @see :
* @since : 
*/
public class CommonHeaderUtil 
{ 
    private static final String ADD_DELETE_HEADER = "AD";
    private static final String DELETE_ADD_HEADER = "DA";
    
    private static final String MESSAGE_SEND = "S";
//    private static final String MESSAGE_RECV = "R";
    
    private static final String HEADER_CYU = "CYU1"; // 연계 - 기관간의 헤더타입
    private static final int HEADER_CYU_LENGTH = 30; // 연계 - 기관간의 헤더타입
    /**
     * Private 생성자
     * Instance를 생성하지 못함
     */
	private CommonHeaderUtil()
    {    	
    }
    
    /** 
    * 1. 기능 : ASCII Bytes에서 특정길이의 값을 추출하는 Method
    * 2. 처리 개요 : 
    *     - byte[] 타입의 메시지에서 툭정위치의 값을 요청길이만큼 얻어낸다.
    * 3. 주의사항 
    *	
	*	@param message 변환대상 Byte[]
    *	@param sendRecv Message Type (S/R)
    *	@param commandType Command Type (AD/DA)
    *	@param headerType 헤더정보
    *   @return 결과 String 값
	*/ 
    public static byte[] executeHeaderCommand(byte[] message, String sendRecv, String commandType, String headerType)
    throws Exception {
        if(ADD_DELETE_HEADER.equals(commandType)) {
            // Header Type에 맞는 add command 를 실행한다.
            if( HEADER_CYU.equals(headerType) ) {
                if(MESSAGE_SEND.equals(sendRecv)) {
                    return addCYUHeaderCommand(message);
                }
                else {
                    return deleteHeader(message, HEADER_CYU_LENGTH);
                }
            }
            else {
                return message;
            }
        }
        else if(DELETE_ADD_HEADER.equals(commandType)) {
            // Header Type에 맞는 delete command 를 실행한다.
            if( HEADER_CYU.equals(headerType) ) {
                if(MESSAGE_SEND.equals(sendRecv)) {
                    return deleteHeader(message, HEADER_CYU_LENGTH);
                }
                else {
                    return addCYUHeaderCommand(message);
                }     
            }
            else {
                return message;
            }
        }
        else {
            // Invalid Command
            throw new Exception("Invald Command - "+ commandType);
        }
    }
    
    public static byte[] deleteHeader(byte[] message, int headerLength) {
        int msgLength = message.length - headerLength;
        if(msgLength > 0) {
            byte[] retHeader = new byte[msgLength];        
            System.arraycopy(message, headerLength, retHeader, 0, retHeader.length);            
            return retHeader;
        }
        else {
            return message;
        }
    }
    
    public static byte[] addCYUHeaderCommand(byte[] message) {
        
        String tranOccurPath     = "E"; // 거래발생 경로(1)
        String serverName        = "EAISVR1"; // 서버이름(7)
        String sysMinHMSUnit     = ""; // 거래시간(12)
        String tranSysDstcd      = "1"; // 거래처리시스템 구분(1)
        String tranLogRecrdEonot = "2"; // 거래log Dump 기록유무(1)
        String Blnk0             = "        "; // Filler (8)
        
        int msgLength = message.length + HEADER_CYU_LENGTH;
        
        sysMinHMSUnit = StringUtil.stringFormat(DatetimeUtil.getFormattedDate("HHmmssSSS"), false, ' ', 12);
        
        StringBuffer sb = new StringBuffer(30);
        sb.append(tranOccurPath);
        sb.append(serverName);
        sb.append(sysMinHMSUnit);
        sb.append(tranSysDstcd);
        sb.append(tranLogRecrdEonot);
        sb.append(Blnk0);
        
        byte[] retHeader = new byte[msgLength];
        
        System.arraycopy(sb.toString().getBytes(), 0, retHeader, 0, HEADER_CYU_LENGTH);
        System.arraycopy(message, 0, retHeader, HEADER_CYU_LENGTH, retHeader.length-HEADER_CYU_LENGTH);
        return retHeader;
    }
    
//    public static void main(String args[]) throws Exception {
//        byte[] msgBytes = "1234567890".getBytes();
//        
//        byte[] headerMsg = executeHeaderCommand(msgBytes, "S", ADD_DELETE_HEADER, HEADER_CYU);
//        
//        System.out.println("HEADER MSG["+ new String(headerMsg) +"]");
//        System.out.println("HEADER MSG["+ new String(executeHeaderCommand(headerMsg, "S", DELETE_ADD_HEADER, HEADER_CYU)) +"]");
//    }
} 
