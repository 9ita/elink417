<%@page import="com.eactive.eai.common.dao.DAOFactory"%>
<%@page import="com.fasterxml.jackson.dataformat.xml.XmlMapper"%>
<%@page import="org.apache.commons.lang3.math.NumberUtils"%>
<%@page import="java.util.Properties"%>
<%@page import="com.google.gson.GsonBuilder"%>
<%@page import="com.google.gson.Gson"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.eactive.eai.transformer.layout.Types"%>
<%@page import="java.util.ArrayList"%>
<%@page import="com.eactive.eai.transformer.layout.Composite"%>
<%@page import="java.util.LinkedHashMap"%>
<%@page import="org.apache.commons.lang3.StringUtils"%>
<%@page import="java.util.Map"%>
<%@page import="java.util.List"%>
<%@page import="javax.sql.DataSource"%>
<%@page import="com.eactive.eai.transformer.util.Constants"%>
<%@page import="com.eactive.eai.transformer.layout.Layout"%>
<%@page import="com.eactive.eai.transformer.message.Message"%>
<%@page import="com.eactive.eai.transformer.layout.Item"%>
<%@page import="com.eactive.eai.transformer.dao.LayoutDao"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceType"%>
<%@page import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ page language="java" contentType="text/html; charset=euc-kr"%>
<%!
	public void layoutToMap(Item item, Map<String, Object> itemMap, Properties prop) {
		if (item.isMessage()) { // MESSAGE
			itemMap.putAll(handleGroup(item, prop));
		} else if (item.isGroup()) {
			if( item.getOccMax() > 1 || item.getOccMax() == -1  ) {  // GRID
				itemMap.put(item.getName(), handleGrid(item, prop));
			} else { // GROUP
				itemMap.put(item.getName(), handleGroup(item, prop));
			}
		} else { // FIELD, ATTR
			itemMap.put(item.getName(), createItemValue(item, prop));
		}
	}

	public List handleGrid(Item item, Properties prop) {
		List<Object> list = new ArrayList<>();
		
		List itemList = item.getChildList();
		if (itemList != null && itemList.size() > 0) {
			int arrayLength = NumberUtils.toInt(prop.getProperty("arrayLength"), 1);
			for (int i = 0; i < arrayLength; i++) {
				Map<String, Object> map = new LinkedHashMap<>();
				for (Object obj : itemList) {
					layoutToMap((Item)obj, map, prop);
				}
				list.add(map);
			}
		}
		
		return list;
	}
	
	public Map<String, Object> handleGroup(Item item, Properties prop) {
		Map<String, Object> map = new LinkedHashMap<>();
		
		List itemList = item.getChildList();
		if (itemList != null && itemList.size() > 0) {
			for (Object obj : itemList) {
				layoutToMap((Item)obj, map, prop);
			}
		}
		
		return map;
	}
	
	public Object createItemValue(Item item, Properties prop) {
		if( item.getOccMax() > 1 || item.getOccMax() == -1  ) {
			// FIELD ARRAY FORMAT ==> "name":["value1", "value2"]
			List<Object> list = new ArrayList<>();
			int arrayLength = NumberUtils.toInt(prop.getProperty("arrayLength"), 1);
			for (int i = 0; i < arrayLength; i++) {
				list.add(createItemValueOrList(item, prop));
			}
			return list;
		} else {
			return createItemValueOrList(item, prop);
		}
	}
	
	public Object createItemValueOrList(Item item, Properties prop) {
		Object valueObject = null;
		
		String valueOption = prop.getProperty("valueOption");
		
		switch (item.getDataTypeId()) {
		case Types.TYPE_INT:
		case Types.TYPE_LONG:
		case Types.TYPE_SHORT:
		case Types.TYPE_DOUBLE:
		case Types.TYPE_FLOAT:
		case Types.TYPE_BIGDECIMAL:
			if (StringUtils.equals(valueOption, "2")) {
				String num = String.valueOf(item.getLength());
				if (item.getDecimalPointLength() > 0) {
					num = num + "." + item.getDecimalPointLength();
				}
				valueObject = new BigDecimal(num);
			} else {
				valueObject = new Long("0");
			}
			break;
		case Types.TYPE_BOOLEAN:
			valueObject = new Boolean(true);
			break;
		case Types.TYPE_STRING:
		default:
			if (StringUtils.equals(valueOption, "2")) {
				valueObject = "s" + item.getLength();
			} else {
				valueObject = "";
			}
		}
		
		return valueObject;
	}
%>
<%
	
	String serviceType = request.getParameter("serviceType");
	if (StringUtils.isBlank(serviceType)) {
		out.println("[serviceType] parameter is required");
		return;
	}
	
	String layoutName = request.getParameter("layoutName");
	if (StringUtils.isBlank(serviceType)) {
		out.println("[layoutName] parameter is required");
		return;
	}

	DataSourceType dataType = DataSourceTypeManager.getDataSourceType(serviceType);
	System.out.println("dataType.getJndiName()=" + dataType.getJndiName());
	System.out.println("dataType.getSchema()=" + dataType.getSchema());
	System.out.println("serviceType=" + serviceType);
	LayoutDao dao = (LayoutDao) DAOFactory.createLayoutDao(dataType.getJndiName(), dataType.getSchema());
	Layout layout = dao.findLayoutByName(layoutName);
	
	if (layout == null || "".equals(layout.getName())) {
		out.println("layout(" + layoutName + ") not found");
		return;
	}
	
	Message root = (Message) dao.findItemByName(layoutName);
	if (root == null) {
		out.println("layout(" + layoutName + ")'s root item not found");
		return;
	}
	
	out.println(root.getName());
	out.println("(" + root.getDescription() + ")<br>");
	
	layout.setRootItem(root);
	
	// item to map
	Properties prop = new Properties();
	prop.put("valueOption", StringUtils.defaultIfBlank(request.getParameter("valueOption"), "1"));
	prop.put("arrayLength", StringUtils.defaultIfBlank(request.getParameter("arrayLength"), "1"));
	Map<String, Object> itemMap = new LinkedHashMap<>();
	layoutToMap((Item)root, itemMap, prop);
	
	//out.println("==============================================<br>");
	//out.println("Map=" + itemMap.toString());
	//out.println("<br>==============================================<br>");
	
	String sampleMsg = "";
	if (StringUtils.equalsIgnoreCase(request.getParameter("messageType"), "xml")) {
		XmlMapper xmlMapper = new XmlMapper();
		sampleMsg = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(itemMap);
	} else {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		sampleMsg = gson.toJson(itemMap);
	}
%>
<br>
Sample Message<br>
<textarea name="resultJson" rows="30" style="width:100%;"><%= sampleMsg %></textarea>
<br>
<br><big>Parameters</big>
<br> - serviceType: DB Scheme
<br> - layoutName: 레이아웃명
<br> - messageType: json(default), xml
<br> - valueOption: 1=공백(default), 2=length표시
<br> - arrayLength: grid 일경우 샘플에 표시할 array 갯수