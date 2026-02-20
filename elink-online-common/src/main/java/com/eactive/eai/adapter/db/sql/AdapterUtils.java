package com.eactive.eai.adapter.db.sql;

import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

import com.eactive.eai.adapter.AdapterPropManager;

public class AdapterUtils {
	private AdapterUtils() {
		
	}
//	public static void main(String[] args) {
//		String updateSql = "update EAIINF01 set RFLAG = 'C' where UNID = '$UNID$'";
//		LinkedHashMap<String, Object> map = new LinkedHashMap<>();
//		map.put("Unid", "ID00000001");
//		
//		String prefix = "$";
//		String surfix = "$";
//		System.out.println(updateSql);
//		System.out.println(getUpdateQuery(updateSql, map, prefix, surfix));
//	}
	
	public static Properties getAdapterProerties(String propGroupName) {
		AdapterPropManager pmanager = AdapterPropManager.getInstance();
		Properties prop = null;
		if(pmanager == null) {
			prop = new Properties();			
		}
		else {
			prop = pmanager.getProperties(propGroupName);
		}
		return prop;
	}
	
	public static String getUpdateQuery(String updateSql, Map<String, Object> map) {
		return getUpdateQuery(updateSql, map, "$", "$");
	}
	
	public static String getUpdateQuery(String updateSql, Map<String, Object> map, String prefix, String surfix) {
		String convertedSql = updateSql;
		
		String paramName = null;
		for(Map.Entry<String, Object> entry : map.entrySet()) {
			paramName = prefix + entry.getKey().toUpperCase() + surfix;
			paramName = Pattern.quote(paramName);
			convertedSql = convertedSql.replaceAll(paramName, (String)entry.getValue());			
		}
		return convertedSql;
	}
}
