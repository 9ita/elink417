package com.eactive.eai.common.util;

import java.util.StringTokenizer;

public class CamelCaseUtil {

	public static String converCamelCase(String strdata, String token) {
		StringBuffer strbufCamelCase = new StringBuffer();
		StringTokenizer st = new StringTokenizer(strdata);
		if (null == strdata || strdata.length() == 0) {
			return "";
		}
		while (st.hasMoreTokens()) {
			String strWord = st.nextToken(token);
			strbufCamelCase.append(strWord.substring(0, 1).toUpperCase());
			if (strWord.length() > 1) {
				strbufCamelCase.append(strWord.substring(1).toLowerCase());
			}
			strbufCamelCase.append("");
		}
		return strbufCamelCase.toString();
	}

	public static String converCamelCaseWithBrace(String strdata, String token) {
		strdata = strdata.replaceAll("\\{", token);
		strdata = strdata.replaceAll("\\}", "");

		StringBuilder strbufCamelCase = new StringBuilder();
		StringTokenizer st = new StringTokenizer(strdata);
		if (null == strdata || strdata.length() == 0) {
			return "";
		}
		while (st.hasMoreTokens()) {
			String strWord = st.nextToken(token);
			strbufCamelCase.append(strWord.substring(0, 1).toUpperCase());
			if (strWord.length() > 1) {
				strbufCamelCase.append(strWord.substring(1).toLowerCase());
			}
			strbufCamelCase.append("");
		}
		return strbufCamelCase.toString();
	}

//	public static void main(String args[]) throws Exception {
//		test();
//	}
//
//	private static void test() throws Exception {
//		String data = "_CBS_IN_HTT_SyS{BAT}";
//		System.out.println(converCamelCaseWithBrace(data, "_"));
//	}
}
