package com.eactive.eai.transformer.layout;

public interface LayoutTypeKey{

	public static final String OBJECT     = "OBJECT";
    
	//  BYTES
    public static final String BYTES      = "BYTES";
    public static final String COMBYTES   = "COMBYTES";    
    public static final String VBYTES     = "VBYTES";    
    public static final String VFIELD     = "VFIELD";    
    
    //EBCDIC
    public static final String EBCDIC     = "EBCDIC";    
    public static final String COMEBCDIC  = "COMEBCDIC";    
    public static final String VEBCDIC    = "VEBCDIC";    
    
    //XML
    public static final String XML        = "XML";    
    //JSON
    public static final String JSON       = "JSON";    
    
    //기타
    public static final String CARD       = "CARD"; 
    
    //모니터링용
    public static final String MVBYTES    = "MVBYTES";    
    public static final String MVEBCDIC   = "MVEBCDIC";    
    
    //바이패스용
    public static final String FULLBYTES  = "FULLBYTES";    
    
    //바이패스용
    public static final String ODDBYTES  = "ODDBYTES";    
    
    //0x09 delimiter
    public static final String DELIMITER  = "DELIMITER";    
    
    public static final String ISO8583  = "ISO8583";
//    public static final String ISO8583_H2H  = "ISO8583H2H";

}
