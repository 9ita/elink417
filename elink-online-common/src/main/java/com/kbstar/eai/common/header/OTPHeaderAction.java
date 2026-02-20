package com.kbstar.eai.common.header;

import com.eactive.eai.common.header.HeaderActionSupport;

/** 
* 1. 기능 : OTP 서버의 Header를 EAI에서 생성하거나 삭제해야하는 경우를 위한 Class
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
public class OTPHeaderAction extends HeaderActionSupport 
{ 
    private static final int HEADER_LENGTH = 19; // OTP - > HOST 서버간의 헤더Length
    private static final int OPT_HEADER_LENGTH = 10; // HOST  -> OTP 서버간의 헤더Length
    
    public OTPHeaderAction(){
    	super.setHeaderLength(HEADER_LENGTH);
    	
    }

	public byte[] addHeaderDA(byte[] orgData , byte[] message ) {
		return addHeader(orgData,message);
	}
	public byte[] addHeaderAD(byte[] orgData , byte[] message ) {
		return addHeader(orgData,message);
    }   	

	public byte[] addHeader(byte[] orgData , byte[] message ) {
        int msgLength = message.length + OPT_HEADER_LENGTH;
        
        String otpHeader = "OPT       ";
        
        byte[] retHeader = new byte[msgLength];
        
        System.arraycopy(otpHeader.getBytes(), 0, retHeader, 0, OPT_HEADER_LENGTH);
        System.arraycopy(message, 0, retHeader, OPT_HEADER_LENGTH, retHeader.length-OPT_HEADER_LENGTH);
        return retHeader;		
	}

//	   public static void main(String args[]) throws Exception {
//	   test();
//}

// private static void test() throws Exception {
//		   String actionName = "com.kbstar.eai.common.header.OTPHeaderAction";
		    /////전송 AD 
//	        HeaderAction action = HeaderActionFactory.createAction(actionName);
//
//	        Object[] bizObjs =new Object[1];
//	        bizObjs[0] = "1234567890".getBytes();
//	        Object bizObj = null;
//	        if(bizObjs != null && bizObjs.length > 0) {
//	            bizObj = bizObjs[0];
//	        }
//	        byte[] orgData = null; 
//			System.out.println("orgData=>"+new String(orgData==null?"".getBytes():orgData));
//			System.out.println("message=>"+new String(bizObj==null?"".getBytes():(byte[])bizObj));
//			System.out.println("sendRecv=>"+HeaderActionKeys.MESSAGE_SEND);
//			System.out.println("commandType=>"+HeaderActionKeys.ADD_DELETE_HEADER);	    
//			byte[] header = action.excute(orgData ,(byte[])bizObj, HeaderActionKeys.MESSAGE_SEND, HeaderActionKeys.ADD_DELETE_HEADER);
//			System.out.println("header=>"+new String(header));
		
		   	/////////////
		    
		    /////수신 AD 
//	        HeaderAction action = HeaderActionFactory.createAction(actionName);
//
//	        Object[] bizObjs =new Object[1];
//	        bizObjs[0] = "EEAISVR1135201896   12        1234567890".getBytes();
//	        Object bizObj = null;
//	        if(bizObjs != null && bizObjs.length > 0) {
//	            bizObj = bizObjs[0];
//	        }
//	        byte[] orgData = null; 
//       	    //orgData = new byte[((byte[])bizObj).length ];
//   	 	    //System.arraycopy(((byte[])bizObj), 0, orgData, 0,orgData.length);
//			System.out.println("orgData=>"+new String(orgData==null?"".getBytes():orgData));
//			System.out.println("message=>"+new String(bizObj==null?"".getBytes():(byte[])bizObj));
//			System.out.println("sendRecv=>"+HeaderActionKeys.MESSAGE_RECV);
//			System.out.println("commandType=>"+HeaderActionKeys.ADD_DELETE_HEADER);	        
//	        
//            byte[] header = action.excute(orgData ,(byte[])bizObj, HeaderActionKeys.MESSAGE_RECV, HeaderActionKeys.ADD_DELETE_HEADER);
//            System.out.println("header=>"+new String(header));
//	    }	
} 

