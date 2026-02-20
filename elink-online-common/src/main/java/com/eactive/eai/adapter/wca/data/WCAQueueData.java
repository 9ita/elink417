package com.eactive.eai.adapter.wca.data;

/** 
* 1. 기능 : EAI Outbound 수신 데이타
* 2. 처리 개요 : 
* 3. 주의사항
*
* @author  : 
* @version : v 1.0.0
* @see : 
* @since   : 2005. 6. 17. 오후 3:26:11
*/
public class WCAQueueData {
    /**
     * 수신 데이타 길이
     */
    public int		nLen;
    
    /**
     * 수신 데이타
     */
    public byte[] 	pBuff;
    
   /** 
    * 1. 기능 : WCA Queue Data default Constructor
    * 2. 처리 개요 : 
    * 3. 주의사항 
    **/
    public WCAQueueData() {
        nLen = 0;
        pBuff = null; 
    }
    
    /** 
    * 1. 기능 : WCA Queue Data default Constructor
    * 2. 처리 개요 : 
    * 3. 주의사항 
    * 
    * @param nLen            수신 데이타 길이
    * @param pBuff           수신 데이타 데이타
    **/
    public WCAQueueData(int nLen, byte[] pBuff) {
        this.nLen = nLen;
        this.pBuff = pBuff;
    }    
}
