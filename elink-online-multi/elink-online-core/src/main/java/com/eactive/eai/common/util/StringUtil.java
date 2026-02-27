package com.eactive.eai.common.util;

import java.io.UnsupportedEncodingException;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;


/**
 * 1. 기능 : String 관련 Utility Class
 * 2. 처리 개요 :
 * *     - Date, Time 관련 Utility Method 정의
 * 3. 주의사항
 *
 * @author  :
 * @version : v 1.0.0
 * @see : 관련 기능을 참조
 * @since   :
 *  :
 */
public final class StringUtil {

	// DB가 UTF-8일 경우에 길이계산로직 처리를 위한 시스템설정 값
	// TheK에서는 DB utf-8을 기본값으로 한다.
	private static boolean IS_DB_UTF8 = true;

	static {
		String decodeUTF8 = System.getProperty("db.encode.utf8", "Y");
		IS_DB_UTF8 = "Y".equalsIgnoreCase(decodeUTF8);
	}
	/**
	 * Private 생성자
	 * Instance를 생성하지 못함
	 */
	private StringUtil()
	{

	}

	/**
	 * 1. 기능 : byte array를 원하는 Encoding의 스트링으로 변환하는 Method
	 * 2. 처리 개요 :
	 *
	 *   주요 Character Set( Parameter로 Name또는 Alias 입력 )
	 *   Name                    Alias                                   Description
	 *   --------------------    -------------------------------------   ----------------------------
	 *   ANSI_X3.4-1968          ASCII, US-ASCII, IBM367, cp367          영문 ASCII
	 *   KS_C_5601-1987          KSC_5601                                한글 완성형
	 *   EUC-KR                  csEUCKR                                 한글 조합형
	 *   ISO-2022-JP             csISO2022JP                             일어
	 *   ISO-2022-JP-2           csISO2022JP2                            일어
	 *   GB_2312-80              csISO58GB231280                         중국어
	 *   ISO_8859-1:1987         ISO_8859-1, ISO-8859-1, IBM819, CP819   영문 라틴1
	 *   UTF-8                                                           유니코드(8비트)
	 *   UTF-16                                                          유니코드(16비트)

	 * 3. 주의사항
	 *
	 *   참고 : http://www.iana.org/assignments/character-sets
	 *
	 *	@param bytes 변환대상 byte array
	 *  @param charsetName byte array decoding용 character set
	 *  @return byte array를 변환한 결과 스트링
	 */
	public static java.lang.String bytes2String(byte[] bytes, String charsetName) {
		StringBuffer strBuffer = new StringBuffer(30);
		try {
			strBuffer.append(new String(bytes, charsetName));
		} catch (UnsupportedEncodingException uee) {
			return null;
		} catch (Exception e) {
			return null;
		}

		return strBuffer.toString();
	}


	/**
	 * 1. 기능 : 헥사스트링(16진수)을 byte arrary로 변환하는 Method
	 * 2. 처리 개요 :
	 *     - 헥사스트링(16진수)을 byte arrary로 변환하는 Method
	 * 3. 주의사항
	 *
	 *   @param hexStr 변환대상 16진수 스트링
	 *   @return 16진수 스트링을 변환한 결과 byte array
	 */
	public static byte[] hex2Bytes(String hexStr) {
		byte retByte[] = new byte[hexStr.length() / 2];
		for(int j = 0; j < retByte.length; j++)
			retByte[j] = (byte)Integer.parseInt(hexStr.substring(2 * j, 2 * j + 2), 16);
		return retByte;
	}


	/**
	 * 1. 기능 : byte arrary를 헥사스트링(16진수)으로 변환하는 Method
	 * 2. 처리 개요 :
	 *     - byte arrary를 헥사스트링(16진수)으로 변환하는 Method
	 * 3. 주의사항
	 *
	 *	@param inBytes 변환대상 byte array
	 *   @return byte array를 변환한 16진수 결과 스트링
	 */
	public static String bytes2Hex(byte inBytes[]) {
		String s = "";
		for(int i = 0; i < inBytes.length; i++)
			s = s + Integer.toHexString((inBytes[i] & 0xf0) >> 4) + Integer.toHexString(inBytes[i] & 0xf);

		return s.toUpperCase();
	}


	/**
	 * 1. 기능 : String을 헥사스트링(16진수)으로 변환하는 Method
	 * 2. 처리 개요 :
	 *     - String을 헥사스트링(16진수)으로 변환하는 Method
	 * 3. 주의사항
	 *
	 *	@param inStr 변환대상 스트링
	 *   @return 변환대상스트링을 변환한 16진수 결과 스트링
	 */
	public static String str2Hex(String inStr) {
		if ( inStr == null || inStr.equals("") )
		{
			return "";
		}
		String retStr = bytes2Hex( inStr.getBytes() );
		return retStr;
	}


	/**
	 * 1. 기능 : 스트링에서 특정 문자 개수를 반환하는 Method(제어문자등이 전송중 누락되었는지 확인할 때 사용)
	 * 2. 처리 개요 :
	 *     - 스트링에서 특정 문자 개수를 반환하는 Method(제어문자등이 전송중 누락되었는지 확인할 때 사용)
	 * 3. 주의사항
	 *
	 *	@param inStr 계수대상 스트링
	 *   @param ch 계수할 문자
	 *   @return int 계수결과(문자개수)
	 */
	public static int getCharCount(String inStr, char ch) {
		char[] arrChar	= inStr.toCharArray();
		int count = 0;
		for (int i=0; i < arrChar.length ; i++)
			if ( arrChar[i] == ch) count++;
		return count;
	}


	/**
	 * 1. 기능 : 구분자가 들어간 스트링을 구분자기준으로 잘라 String Array를 만들어주는 Method
	 * 2. 처리 개요 :
	 *     - 구분자가 들어간 스트링을 구분자기준으로 잘라 String Array를 만들어주는 Method
	 * 3. 주의사항
	 *
	 *	@param inStr 대상 스트링
	 *   @param delim 잘라낼 때의 기준 구분자
	 *   @return 잘라낸 스트링을 담고 있는 String Array
	 */
	public static String[] getStrArray(String inStr, String delim) {
		String[] retStr = null;

		if ( inStr == null || inStr.equals("") ) {
			return (new String[] {});
		} else {
			retStr = inStr.split(delim);
		}

		return retStr;
	}

	/**
	 * 1. 기능 : String 이 null 이면 ""(Null String)을 리턴하는 Method
	 * 2. 처리 개요 :
	 *     - String 이 null 이면 ""(Null String)을 리턴하는 Method
	 * 3. 주의사항
	 *
	 * @param inStr 입력 스트링
	 * @return Null 처리된 스트링
	 */
	public static String getNullStr( String inStr )
	{
		return inStr==null?"":inStr;
	}

	/**
	 * 1. 기능 : Object가 null 이면 ""(Null String)을 리턴하는 Method
	 * 2. 처리 개요 :
	 *     - Object가 null 이면 ""(Null String)을 리턴하는 Method
	 * 3. 주의사항
	 *
	 * @param inObj 입력 Object
	 * @return Null 처리된 스트링
	 */
	public static String getNullStr( Object inObj )
	{
		return inObj==null?"":(String)inObj;
	}

	/**
	 * 1. 기능 : 주어진 String값을 주어진 길이많큼 Padding/Trim한다.
	 * 2. 처리 개요 :
	 *     - 주어진 String값을 주어진 길이많큼 Padding/Trim한다.
	 * 3. 주의사항
	 *
	 * @param svalue - 입력스트링
	 * @param isRightJustify - true이면 RIGHT JUSTIFY, false이면 LEFT JUSTIFY
	 * @param padding - Padding 문자
	 * @param length - 리턴할 스트링의 바이트수
	 * @return 포맷팅된 String결과
	 */
	public static String stringFormat(String svalue, boolean isRightJustify, char padding, int length) {
		if ( svalue == null ) return svalue;

		String mpad = new String();
		int pLength = 0;

		pLength = length - svalue.getBytes().length;

		if (pLength == 0) {
			return svalue;
		}
		else if ( pLength < 0) {
			byte[] abytes = null;
			if (isRightJustify) {
				abytes = (new String( svalue.getBytes(), -(pLength), length)).getBytes();
			} else {
				abytes = (new String( svalue.getBytes(), 0, length)).getBytes();
			}

			if ( abytes.length == length ) {
				return  new String( abytes );
			} else {
				svalue = new String( abytes );
				pLength = length - svalue.length();
			}
		}

		for(int i =0; i < pLength ; i++)
			mpad += padding;

		if ( isRightJustify ) {
			return (mpad + svalue);
		} else {
			return (svalue + mpad);
		}
	}

	/**
	 * 1. 기능 : 주어진 String값을 주어진 길이많큼 자른다.
	 * 2. 처리 개요 :
	 *     - 주어진 String값을 주어진 길이많큼 자른다.
	 * 3. 주의사항
	 *
	 * @param svalue - 입력스트링
	 * @param length - 리턴할 스트링의 바이트수
	 * @return 포맷팅된 String결과와 남은 String
	 */
	public static String chunkString(String sValue, int length) {
		return chunkString(sValue, length, IS_DB_UTF8);
	}
	
	public static String[] chunkStringArray(String sValue, int length) {
		return chunkStringArray(sValue, length, IS_DB_UTF8);
	}
	
	public static int getBytesLength(String str) {
		return getBytesLength(str, IS_DB_UTF8);
	}

	public static int getBytesLength(String str, boolean isDbUtf8) {
		int byteLength = 0;
		String charset = null;
		if(isDbUtf8) {
			charset = "utf-8";
		}
		else {
			charset = "ms949";
		}
		
		try {
			byteLength = str.getBytes(charset).length;
		} catch (UnsupportedEncodingException e) {
			byteLength = str.getBytes().length;
		}
		
		return byteLength;
	}

	public static String chunkString(String sValue, int length, boolean isDbUtf8) {
		String charset = "utf-8"; 
		
		String chunk = null;
		
		if(sValue == null) {
			return sValue;
		}
		if(length <= 0) {
			return "";
		}

		byte[] bytes = null;
		int sealCharSize = 2;
		if(isDbUtf8) {
			charset = "utf-8";
			sealCharSize = 3;
		}
		else {
			charset = "ms949";			
			sealCharSize = 2;
		}
		
		try {
			bytes = sValue.getBytes(charset);
		} catch (UnsupportedEncodingException e) {
			bytes = sValue.getBytes();
			if(Charset.defaultCharset().equals(Charset.forName("utf-8")) ) {
				sealCharSize = 3;
			}
		}
		
		if(bytes.length <= length) {
			return sValue;
		}

		// if only simple characters
		if(bytes.length == sValue.length()) {
			return sValue.substring(0, length);			
		}

		char[] cArray = sValue.toCharArray();

		int remainSize = length;

		for(int i = 0; i<cArray.length; i++) {
			if(cArray[i] < 256) {
				remainSize -=1;
			}
			else {
				remainSize -= sealCharSize;
			}

			if(remainSize ==0) {
				chunk = sValue.substring(0, i+1);
				break;
			}
			else if(remainSize < 0) {
				chunk = sValue.substring(0, i);
				break;
			}
		}
		return chunk;
	}
	
	public static String[] chunkStringArray(String sValue, int length, boolean isDbUtf8) {
		String charset = "utf-8"; 
		String[] split = new String[2];

		if(sValue == null) {
			return split;
		}
		if(length <= 0) {
			return split;
		}

		byte[] bytes = null;
		int sealCharSize = 2;
		if(isDbUtf8) {
			charset = "utf-8";
			sealCharSize = 3;
		}
		else {
			charset = "ms949";			
			sealCharSize = 2;
		}
		
		try {
			bytes = sValue.getBytes(charset);
		} catch (UnsupportedEncodingException e) {
			bytes = sValue.getBytes();
			if(Charset.defaultCharset().equals(Charset.forName("utf-8")) ) {
				sealCharSize = 3;
			}
		}
		
		if(bytes.length <= length) {
			split[0] = sValue;
			split[1] = "";
			return split;
		}

		// if only simple characters
		if(bytes.length == sValue.length()) {
			split[0] = sValue.substring(0, length);
			split[1] = sValue.substring(length);
			return split;
		}

		char[] cArray = sValue.toCharArray();

		int remainSize = length;

		for(int i = 0; i<cArray.length; i++) {
			if(cArray[i] < 256) {
				remainSize -=1;
			}
			else {
				remainSize -= sealCharSize;
			}

			if(remainSize ==0) {
				split[0] = sValue.substring(0, i+1);
				split[1] = sValue.substring(i+1);
				break;
			}
			else if(remainSize < 0) {
				split[0] = sValue.substring(0, i);
				split[1] = sValue.substring(i);
				break;
			}
		}
		return split;
	}
	/**
	 * 1. 기능 : 주어진 String값을 주어진 길이많큼 똑같이 잘라서 배열에 넣는다.
	 * 2. 처리 개요 :
	 *     - 주어진 String값을 주어진 길이많큼 자른다.
	 * 3. 주의사항
	 *
	 * @param svalue - 입력스트링
	 * @param length - 리턴할 스트링의 바이트수
	 * @return 포맷팅된 String결과의배열
	 */
	public static String[] chunkStringTotal(String sValue, int length){
		String[] data =null;
		HashMap hm = new HashMap();
		int i = 0;

		do {
			data = chunkStringArray(sValue, length);
			hm.put(Integer.toString(i), data[0]);
			i++;
			sValue = data[1];
		}
		while (getBytesLength(sValue) > length );

		if (sValue.length() > 0) {
			hm.put(Integer.toString(i), sValue);
		}

		String [] result = new String [hm.size()];
		for (int j = 0; j < hm.size(); j++) {
			result[j] = (String)hm.get(Integer.toString(j));
		}

		return result;

	}

	/**
	 * 1. 기능 : 주어진 String값을 delimeter로 나누어 String[]를 생성한다
	 * 2. 처리 개요 :
	 *     - 주어진 String값을 delimeter로 나누어 String[]를 생성한다
	 * 3. 주의사항
	 *
	 * @param input - 입력스트링
	 * @param delimeter - delimeter
	 * @return 포맷팅된 String결과의배열
	 */
	public static String[] stringTokenizer(String input, String delimeter)
	{
		StringTokenizer st = new StringTokenizer(input, delimeter);
		Vector 			vt = new Vector();

		String temp = null;

		while (st.hasMoreTokens()) {
			temp = st.nextToken();
			vt.addElement(temp);
		}

		String[] out = new String[vt.size()];
		for ( int i = 0; i < vt.size() ; i ++ ) {
			out[i] = (String)vt.elementAt(i);
		}
		return out;
	}

	/**
	 * 1. 기능 : 주어진 String값을 delimeter로 나누어 XML Tag를 추가한다.
	 * 2. 처리 개요 :
	 *     - 주어진 String값을 delimeter로 나누어 tag Prefix에 순차값을 생성하여 XML 형태의 String을 생성한다.
	 * 3. 주의사항
	 *
	 * @param input - 입력스트링
	 * @param delimeter - delimeter
	 * @param tagPrefix - tag Prefix
	 * @return XML형태로 포맷팅된 String결과
	 */
	public static String delimeterToXml(String input, String delimeter, String tagPrefix)
	{
		StringBuffer sb = new StringBuffer();

		if(input == null || input.length() == 0) return "";

		String[] tokens = stringTokenizer(input, delimeter);
		for(int i=0; i< tokens.length; i++) {
			sb.append("<" + tagPrefix + (i+1) + ">" + tokens[i] + "</" + tagPrefix + (i+1) + ">");
		}
		return sb.toString();
	}

	/**
	 * 1. 기능 : 주어진 byte[]값을 delimeter로 나누어 XML Tag를 추가한다.
	 * 2. 처리 개요 :
	 *     - 주어진 byte[]값을 delimeter로 나누어 tag Prefix에 순차값을 생성하여 XML 형태의 byte[]을 생성한다.
	 * 3. 주의사항
	 *
	 * @param input - 입력 byte[]
	 * @param delimeter - delimeter
	 * @param tagPrefix - tag Prefix
	 * @return XML형태로 포맷팅된 byte[]결과
	 */
	public static byte[] delimeterToXmlBytes(byte[] input, String delimeter, String tagPrefix) {
		if(input == null) return new byte[0];
		String xmlStr = delimeterToXml(new String(input), delimeter, tagPrefix);
		return xmlStr.getBytes();
	}

	/**
	 * return int DigitValue
	 * use number type DB Column
	 */
	public static int getDigitValue(String input) {

		String word = NullControl.trimSpace(input);
		if (word.length() == 0) return 0;

		// loop for each character
		for (int i=0, n=word.length(); i<n; i++) {
			if (!Character.isDigit(word.charAt(i))) return 0;
		}

		return Integer.parseInt(word);
	}

	public static String toXmlStringValue(String value) {
		if(value == null) return "";
		CharBuffer cb = CharBuffer.wrap(value);
		StringBuffer sb = new StringBuffer();
		while ( cb.hasRemaining() ) {
			char tempChar = cb.get();

			if ( tempChar == '"' ) {
				sb.append("&quot;");
			} else if ( tempChar == '&' ) {
				sb.append("&amp;");
			} else if ( tempChar == '\'' ) {
				sb.append("&apos;");
			} else if ( tempChar == '<' ) {
				sb.append("&lt;");
			} else if ( tempChar == '>' ) {
				sb.append("&gt;");
			} else {
				sb.append(tempChar);
			}
		}
		return sb.toString();
	}

	public static String nvlTrim(String str) {
		return nvlTrim(str, "");
	}

	public static String nvlTrim(String str, String defaultValue) {
		if (str == null || str.trim().equals("")) return defaultValue;
		return str.trim();
	}


	public static String makeBlankString(int size) {
		if(size <1) return "";
		StringBuilder sb = new StringBuilder(size);
		for(int i=0; i<size; i++) sb.append(" ");
		return sb.toString();
	}

	private final static Pattern LTRIM = Pattern.compile("^\\s+");
	private final static Pattern RTRIM = Pattern.compile("\\s+$");

	public static String leftTrim(String str) {
		if(str == null) return str;
		return LTRIM.matcher(str).replaceAll("");
	}

	public static String rightTrim(String str) {
		if(str == null) return str;
		return RTRIM.matcher(str).replaceAll("");
	}

	public static Properties getProperties(String data) {
		return getProperties(data, ",", "=");
	}

	public static Properties getProperties(String data, String delim, String keyValueSep) {
		Properties properties = new Properties();
		if (StringUtils.isBlank(data)) {
			return properties;
		}

		String[] propArr = org.springframework.util.StringUtils.tokenizeToStringArray(data, delim);
		if (propArr == null) {
			return properties;
		}

		for (String prop : propArr) {
			String[] keyValue = org.springframework.util.StringUtils.tokenizeToStringArray(prop, keyValueSep);
			if (keyValue.length != 2) {
				continue;
			}

			properties.put(keyValue[0], keyValue[1]);
		}

		return properties;
	}


	public static void main(String[] argv) {
		test(argv);
	}


	public static void test(String[] argv) {
		String test = "12이삼사오";
		boolean isDBUtf8 = true;
		String[] chunks = null;
		
		System.out.println("\n test string:" + test);
		System.out.println("utf-8 length = " + getBytesLength(test, true));
		System.out.println("ms949 length = " + getBytesLength(test, false));
		System.out.println("\n");
		for(int len=6; len<9; len++) {
			System.out.println(String.format(">> chunk length=%d, isDBUtf8=%b",len, isDBUtf8));
			chunks = chunkStringArray(test,len,isDBUtf8);
			System.out.println("chunk     = "+ chunkString(test,len,isDBUtf8));
			System.out.println("chunks[0] = "+ chunks[0]);
			System.out.println("chunks[1] = "+ chunks[1]);
		}
		
		System.out.println("\n");
		isDBUtf8 = false;
		for(int len=6; len<9; len++) {
			System.out.println(String.format(">> chunk length=%d, isDBUtf8=%b",len, isDBUtf8));
			chunks = chunkStringArray(test,len,isDBUtf8);
			System.out.println("chunk     = "+ chunkString(test,len,isDBUtf8));
			System.out.println("chunks[0] = "+ chunks[0]);
			System.out.println("chunks[1] = "+ chunks[1]);
		}
	}
}