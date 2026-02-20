package com.eactive.eai.common.util;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.server.Keys;


/**
 * 1. 기능 : UUID Generation Class
 * 2. 처리 개요 :
 * *     -
 * 3. 주의사항
 *
 * @author  :
 * @version : v 1.0.0
 * @see : 관련 기능을 참조
 * @since   :
 *  :
 */
public final class UUIDGenerator {

	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMSSMS = DateTimeFormatter.ofPattern( "yyyyMMddHHmmssSSS");

	//public static final int GUID_LENGTH = 38;
//	public static final int GUID_LENGTH = 33;
//	public static final int GUID_DATE_POSITION = 3;
	public static final int GUID_LENGTH = 32; //seq값 제외부분
	public static final int GUID_DATE_POSITION = 0;
	public static final int GUID_SEQ_LENGTH = 0;

	/**
     * 1. 기능 :  Private 생성자
     * 2. 처리 개요 :
     *     -
     * 3. 주의사항
     *     - Instance 생성하지 못함
     **/
    private UUIDGenerator() {
    }

    /**
     * 1. 기능 : UUID를 생성하여 스트링으로 리턴하는 메쏘드
     * 2. 처리 개요 :
     *     -
     * 3. 주의사항
     *
     * @return 생성된 UUID 스트링
     **/
    public static String getUUID() {
        UUID uuid = UUID.randomUUID();

        return uuid.toString();
    }

//    // 하나캐피탈 POC
//	public synchronized static String getGUID(String userId) {
//		StringBuilder sb = new StringBuilder();
//		sb.append(SDF_YYYYMMDDHHMMSSMS.format(ZonedDateTime.now()));
//		sb.append(userId);
//		//sb.append(tranStep);
//
//		return sb.toString();
//	}
    
    public synchronized static String getGUID(String systemCode) {
    	StringBuilder sb = new StringBuilder();
    	sb.append(systemCode);
    	sb.append(SDF_YYYYMMDDHHMMSSMS.format(ZonedDateTime.now()));
//    	String guid = systemCode + UNIQUE_NUM;
//    	guid = guid + SDF_YYYYMMDDHHMMSSMS.format(ZonedDateTime.now());
    	sb.append(UNIQUE_NUM);
    	char[] formatSeq = {'0','0','0','0','0','0','0','0'};
    	char[] seqCharArray = String.valueOf(seq).toCharArray();
    	int destPos = formatSeq.length - seqCharArray.length;
    	System.arraycopy(seqCharArray, 0, formatSeq, destPos, seqCharArray.length);
    	
    	sb.append(formatSeq);
    	
//    	if(seq < 10) {
//    		guid = guid + "00000" + seq;
//    	}
//    	else if(seq < 100) {
//    		guid = guid + "0000" + seq;
//    	}
//    	else if(seq < 1000) {
//    		guid = guid + "000" + seq;
//    	}
//    	else if(seq < 10000) {
//    		guid = guid + "00" + seq;
//    	}
//    	else if(seq < 100000) {
//    		guid = guid + "0" + seq;
//    	}
//    	else {
//    		guid = guid + seq;
//    	}
    	
    	seq ++;
    	if(seq > 99999999) {
    		seq = 1;
    	}
    	
    	return sb.toString() ;
    }

    private static String UNIQUE_NUM;
    private static int seq = 1;
    static {
    	String uniqueValue = System.getProperty(Keys.SERVER_KEY);
    	if(StringUtils.isBlank(uniqueValue)){
	    	try {
	    		uniqueValue = java.net.InetAddress.getLocalHost().getHostName();
	    	}
	    	catch(Exception e) {
	    		uniqueValue = "XXXXXXXXXX";
	    	}
    	}
    	if(uniqueValue.length() != 10) {
    		uniqueValue = StringUtil.stringFormat(uniqueValue, false, 'X', 10);
    	}else if (uniqueValue.length() > 10){
    		uniqueValue.substring(0, 10);
    	}
    	UNIQUE_NUM = uniqueValue.toUpperCase();
    }
    public static void main(String[] args) {
//    	System.out.println(getGUID("user000001"));
//    	System.out.println(new Integer("01"));
    	seq = 99999999;
    	System.out.println(getGUID("MCI"));
    	System.out.println(getGUID("MCI"));
    	long start = System.currentTimeMillis();
    	for (int i = 0; i < 100000000; i++) {
    		char[] seq = String.valueOf(i).toCharArray();
    		char[] formatSeq = {'0','0','0','0','0','0','0','0','0','0'};
    		int destPos = formatSeq.length - seq.length;
    		System.arraycopy(seq, 0, formatSeq, destPos, seq.length);
		}
		long end = System.currentTimeMillis() - start;
		System.out.println("c1 time-" + end);

		start = System.currentTimeMillis();
		for (int i = 0; i < 100000000; i++) {
			String formatSeq = StringUtils.leftPad(String.valueOf(i), 10, '0');
		}
		end = System.currentTimeMillis() - start;
		System.out.println("c2 time-" + end);

//		System.out.println(formatSeq);
	}
}
