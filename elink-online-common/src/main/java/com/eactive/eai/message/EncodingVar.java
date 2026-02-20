package com.eactive.eai.message;

public class EncodingVar {
	//FlatReader String -<-> bytes encoding
	public static String flatEncoding ="euc-kr";
	
	//StandardItem XML encoding
	public static String xmlEncoding ="utf-8";
	public static String jsonEncoding ="utf-8";
	
// performance를 위해 static으로 변경 후 commented	
// 
//	private static EncodingVar instance;
//	
//	public static EncodingVar getInstance() {
//		if(instance == null) {
//            synchronized(EncodingVar.class) {
//                if(instance == null) {
//                	instance = new EncodingVar();
//                }   
//            }
//        }
//        return instance;
//    }
	
//	public String getFlatEncoding() {
//		return flatEncoding;
//	}
//	public void setFlatEncoding(String flatEncoding) {
//		EncodingVar.flatEncoding = flatEncoding;
//	}
//	public String getValueEncoding() {
//		return valueEncoding;
//	}
//	public void setValueEncoding(String valueEncoding) {
//		EncodingVar.valueEncoding = valueEncoding;
//	}
//	public String getXmlEncoding() {
//		return xmlEncoding;
//	}
//	public void setXmlEncoding(String xmlEncoding) {
//		EncodingVar.xmlEncoding = xmlEncoding;
//	}
	
	
}
