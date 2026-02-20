package com.eactive.eai.adapter.socket2.protocol.law.codec;

public class LawConstants {
	public static final byte EOF = (byte)0x1F;//^_
    public static final byte EOG = (byte)0x1D;//^]
    public static final byte EOD = (byte)0x1C;//^\
    public static final int  LL_FIELD_OFFSET_LENGTH = 1;
    public static final int  LL_FIELD_LENGTH = 10;
    public static final int  COMMON_LENGTH = 30;
    
    private LawConstants() {
    	
    }
}
