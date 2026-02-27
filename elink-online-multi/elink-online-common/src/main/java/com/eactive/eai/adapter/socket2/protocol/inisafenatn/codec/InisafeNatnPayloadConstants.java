package com.eactive.eai.adapter.socket2.protocol.inisafenatn.codec;

public class InisafeNatnPayloadConstants {
    public static final int TWR_TRAN_LENGTH = 460;
    public static final int COMMON_LENGTH = 142;
    public static final int UN_ENC_LENGTH = 0;	//ID와 pwd도 암호회 되어 있으므로
    public static final int COMMON_LL_LENGTH = 4;
    public static final int ENCRYPTED_LL_LENGTH = 4;
    
    private InisafeNatnPayloadConstants() {
    	
    }
}
