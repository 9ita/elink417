package com.eactive.eai.common.util;

import java.math.BigInteger;

/** 
 * 1. 기능 : java의 타입간의 변환을 위한 공통 Class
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
public class TypeConversion
{

    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 short으로 변환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 short으로 변환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @return short
     * @exception
     **/
	public static short parseShort(byte[] raw, int index)
    {
        byte[] buf = new byte[2];
        System.arraycopy(raw, index, buf, 0, buf.length);
        return new BigInteger(buf).shortValue();
    }
	
    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 int으로 변환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 int으로 변환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @return int
     * @exception
     **/
	public static int parseInt(byte[] raw, int index)
    {
        byte[] buf = new byte[4];
        System.arraycopy(raw, index, buf, 0, buf.length);
        return new BigInteger(buf).intValue();
    }

	/** 
     * 1. 기능 :  byte[]의 특정위치의 값을 long으로 변환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 long으로 변환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @return long
     * @exception
     **/
    public static long parseLong(byte[] raw, int index)
    {
        byte[] buf = new byte[8];
        System.arraycopy(raw, index, buf, 0, buf.length);
        return new BigInteger(buf).longValue();
    }
	
    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 UnsignedLong으로 변환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 UnsignedLong으로 변환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @return short
     * @exception
     **/
	public static long parseUnsignedLong(byte[] raw, int index)
    {
        byte[] buf = new byte[4];
        System.arraycopy(raw, index, buf, 0, buf.length);
        return new BigInteger(buf).longValue();
    }
	
    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 String으로 변환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 String으로 변환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @param len int
     * @return String
     * @exception
     **/
    public static String parseString(byte[] raw, int index, int len)
    {
        return new String(raw, index, len);
    }
    
    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 다른 값으로 치환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 다른 값으로 치환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @param id byte[]
     * @return byte[]
     * @exception
     **/
    public static byte[] replaceChar(byte[] raw, int index, byte[] id)
    {
    	raw[index] = id[0];
    	raw[index+1] = id[1];
    	return raw;
    }
    
    /** 
     * 1. 기능 :  byte[]의 특정위치의 값을 short으로 치환하는 Method
     * 2. 처리 개요 : 
     *     - byte[]의 특정위치의 값을 short으로 치환하는 Method
     * 3. 주의사항 
     *
     * @param raw byte[]
     * @param index int
     * @param sLL short
     * @return byte[]
     * @exception
     **/
    public static byte[] replaceShort(byte[] raw, int index, short sLL)
    {
        
		//System.out.println("<TypeConversion><replaceShort(3)>RECV["+new String(raw)+"]");
		//System.out.println("<TypeConversion><replaceShort(3)>RECV Length["+raw.length+"]");
		byte[] buf = short2byte(sLL);
		//System.out.println("<TypeConversion><replaceShort(3)>RECV["+new String(buf)+"]");
		//System.out.println("<TypeConversion><replaceShort(3)>RECV Length["+buf.length+"]");
		raw[index] = buf[0];
		//System.out.println("<TypeConversion><replaceShort(3)>RECV["+new String(raw)+"]");
		//System.out.println("<TypeConversion><replaceShort(3)>RECV Length["+raw.length+"]");
		raw[index+1] = buf[1];
		//System.out.println("<TypeConversion><replaceShort(3)>RETURN["+new String(raw)+"]");
		//System.out.println("<TypeConversion><replaceShort(3)>RETURN["+raw.length+"]");
		return raw;
    }
	
    /** 
     * 1. 기능 :  short를 byte[]로 변환하는 Method
     * 2. 처리 개요 : 
     *     - short를 byte[]로 변환하는 Method
     * 3. 주의사항 
     *
     * @param s short
     * @return byte[]
     * @exception
     **/
	public static final byte[] short2byte( short s )
	{
		byte[] dest = new byte[2];
		dest[1] = (byte)(s & 0xff);
		dest[0] = (byte)((s>>8) & 0xff);
		return dest;
	}
	
    /** 
     * 1. 기능 :  int를 byte[]로 변환하는 Method
     * 2. 처리 개요 : 
     *     - int를 byte[]로 변환하는 Method
     * 3. 주의사항 
     *
     * @param i int
     * @return byte[]
     * @exception
     **/
	public static final byte[] int2byte( int i ) 
	{
		byte[] dest = new byte[4];
		dest[3] = (byte)(i & 0xff);
		dest[2] = (byte)((i>>8) & 0xff);
		dest[1] = (byte)((i>>16) & 0xff);
		dest[0] = (byte)((i>>24) & 0xff);
		return dest;
	}
	
    /** 
     * 1. 기능 :  long를 byte[]로 변환하는 Method
     * 2. 처리 개요 : 
     *     - long를 byte[]로 변환하는 Method
     * 3. 주의사항 
     *
     * @param l long
     * @return byte[]
     * @exception
     **/
	public static final byte[] long2byte( long l ) 
	{
		byte[] dest = new byte[8];
		dest[7] = (byte)(l & 0xff);
		dest[6] = (byte)((l>>8) & 0xff);
		dest[5] = (byte)((l>>16) & 0xff);
		dest[4] = (byte)((l>>24) & 0xff);
		dest[3] = (byte)((l>>32) & 0xff);
		dest[2] = (byte)((l>>40) & 0xff);
		dest[1] = (byte)((l>>48) & 0xff);
		dest[0] = (byte)((l>>56) & 0xff);
		return dest;
	}
	/*******************************************************************
	 * 테스트용 클래스.
	 */
	/*
	static public class Test
	{
		public static void main (String[] args) throws IOException 
		{
		    try
		    {
		    	
		    	short sInit = 730;
				byte[] bytes = TypeConversion.short2byte(sInit);
				short sLL = TypeConversion.parseShort(bytes,0);
				System.out.println("-----Message Old LL : " + sLL);
				System.out.println("-----Message bytes toString : " + bytes);
				
				short sNewLL = 152;
				bytes = TypeConversion.replaceShort(bytes, 0, sNewLL);
				
				sNewLL = TypeConversion.parseShort(bytes,0);
				
				System.out.println("-----Message New LL : " + sNewLL);
				System.out.println("-----Message bytes toString : " + bytes);
				
				String strMsg = "DA    F23456789012345678901234567890123456                                                                                                            ";
		    	short minusOne = -1;
				byte[] bytesMsg = strMsg.getBytes();
				bytesMsg = TypeConversion.replaceShort(bytesMsg, 47, minusOne);
				System.out.println("-----minusOne : [" + new String(bytesMsg)+"]");
				short rtnMinusOne = TypeConversion.parseShort(bytesMsg, 47);
				System.out.println("-----minusOne : [" + rtnMinusOne+"]");
				
				bytesMsg = TypeConversion.replaceShort(bytesMsg, 0, sNewLL);
				System.out.println("-----minusOne : [" + new String(bytesMsg)+"]");
				
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
		}
	}*/
}
