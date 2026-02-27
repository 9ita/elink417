package com.eactive.eai.message;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;

import com.eactive.eai.common.util.StringUtil;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItem;
import com.eactive.eai.transformer.util.ByteUtil;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
public abstract class StandardItem implements Serializable, Cloneable {
	private static final long serialVersionUID = -4430144517271735912L;
	static Logger logger = LoggerFactory.getLogger(StandardItem.class);
	protected LinkedHashMap<String , StandardItem> childs = new LinkedHashMap<String , StandardItem>();
	protected ArrayList<LinkedHashMap<String , StandardItem>> list = new ArrayList<LinkedHashMap<String , StandardItem>>();

	protected ArrayList<String> values = new ArrayList<String>();
	
	// FIX-ME : check encoding
	// String <-> byte[] charset
//	private static String encode = "ms949"; //"euc-kr";
//	private static String encodeXml = "utf-8";
//	private static String encodeJson = "utf-8";
	
	public static int ITEM_COUNT = 11;
	protected String name;
	protected int level; // 0 : root  ~ n
	protected int type; // 1: Message, 2: Field, 3:Group,  4 : Grid, 5 : Field Array, 9 : BIZ DATA
	protected int size; // array size
	protected int fieldType; // 1: ELEMENT, 2: ATTRIBUTE,
	protected int length;
	protected int dataType; // 1: String, 2: Number, 11: ZZ String, 12: Length Number
	protected String refPath;
	protected String refValue;
	protected String value;
	protected String desc = "";
	protected boolean isHidden =false;

	protected byte[] bytesValue = null;
	
	// configuration options
	// if data is null, convert to empty-space
	protected static boolean NULL_TO_SPACE = true;
	
	// if add json root item with message name 
	protected static boolean ADD_JSON_ROOT = false;
	
	static {
		resetSystemParameters();
	}
	public static void resetSystemParameters() {
		try {
			NULL_TO_SPACE = Boolean.parseBoolean( System.getProperty("standard.message.nulltospace", "true") );
		}
		catch(Exception ex) {
			;
		}
		try {
			ADD_JSON_ROOT = Boolean.parseBoolean( System.getProperty("standard.message.addjsonroot", "false") );
		}
		catch(Exception ex) {
			;
		}
	}
	
	public StandardItem() {

	}
	
	public StandardItem(String name, int level, int type, int size, int fieldType, int length, 
			int dataType, String refPath, String refValue, String value, String desc) {
		super();
		initValues(name, level, type, size, fieldType, length, dataType, refPath, refValue, value, desc);
	}
	
	public StandardItem(String name, int level, int type, int size, int length, int dataType, String value, String desc) {
		super();
		initValues(name, level, type, size, 0, length, dataType, null, null, value, desc);
	}
	public StandardItem(String name, int level, int type, int size, int length, int dataType, String value) {
		super();
		initValues(name, level, type, size, 0, length, dataType, null, null, value, null);
	}
	
	public StandardItem(String name, int level, int type, int length, int dataType, String value, String desc) {
		super();
		initValues(name, level, type, 1, 0, length, dataType, null, null, value, desc);
	}
	
	public StandardItem(String name, int level, int type, int length, int dataType, String value) {
		super();
		initValues(name, level, type, 1, 0, length, dataType, null, null, value, null);
	}
	
	public void initValues(String name, int level, int type, int size, int fieldType, int length, 
			int dataType, String refPath, String refValue, String value, String desc) {
		this.name = name;
		this.level = level;
		this.type = type;
		this.size = size;
		this.fieldType = fieldType;
		this.length = length;
		this.dataType = dataType;
		this.refPath = refPath;
		this.refValue = refValue;
		setValue(value);
		if(desc != null) this.desc = desc;
	}
	
	public StandardItem(String[] values) throws Exception {
		if(values == null || values.length < ITEM_COUNT-1) {
			throw new Exception("invalid StandardItem defination values : " + (values==null? "":values.length)); 
		}		
		this.name = values[0].trim();
		this.level = Integer.parseInt(values[1].trim());
		this.type = Integer.parseInt(values[2].trim());
		this.size = Integer.parseInt(values[3].trim());;
		this.fieldType = Integer.parseInt(values[4].trim());
		this.length = Integer.parseInt(values[5].trim());;
		this.dataType = Integer.parseInt(values[6].trim());
		this.refPath = values[7].trim();
		this.refValue = values[8].trim();
		setValue(values[9]);
		if(values.length == ITEM_COUNT) {
			setDesc(values[10].trim());
		}
		else {
			setDesc(values[0].trim());
		}
	}

	public StandardItem(StandardMessageLayoutItem entityItem) {
		this.name = entityItem.getItemName();
		this.level = entityItem.getItemLevel();
		this.type = entityItem.getItemType();
		this.size = entityItem.getArraySize();
		this.fieldType = entityItem.getFieldType();
		this.length = entityItem.getDataLength();
		this.dataType = entityItem.getDataType();
		this.refPath = entityItem.getRefFieldPath();
		this.refValue = entityItem.getRefValue();
		setValue(entityItem.getDefaultValue());
		setDesc(entityItem.getItemDesc());
	}
	
	public void addItem (StandardItem item) {
		childs.put(item.getName(), item);
	}
	
	public void addArrayItem(int index, StandardItem item) {
		if( !childs.containsKey(item.getName()) ) {
			childs.put(item.getName(), item);
		}
		// add last
		if(list.size() == index) {
			LinkedHashMap<String , StandardItem> items = new LinkedHashMap<String , StandardItem>();
			items.put(item.getName(), item);
			list.add(items);
		}
		else if(list.size() > index && index != -1) {
			list.get(index).put(item.getName(), item);
		}
		else {
			logger.debug("index too big : index={} / array size={}", index, list.size());
		}
	}
	public void addArray(LinkedHashMap<String , StandardItem> items) {
		list.add(items);
	}
	
	public LinkedHashMap<String, StandardItem> getArrayChilds(int index, boolean createNew) {
		if(index == list.size()) {
//			logger.debug("@@ add cloned childs in array item={}, index={}", this.name, index);
			if(createNew) {
				list.add((LinkedHashMap<String , StandardItem>)(SerializationUtils.clone(childs)) );
			}
			else {
				return null;
			}
		}
		else if(index > list.size()) {
			return null;
		}
		return list.get(index);
	}
	
	public LinkedHashMap<String, StandardItem> getChilds() {
		return childs;
	}
	
	public ArrayList<StandardItem> getChildsList() {
		ArrayList<StandardItem> childList = new ArrayList<StandardItem>(childs.values());
		return childList;
	}
	
	public void setChilds(LinkedHashMap<String, StandardItem> childs) {
		this.childs = childs;
	}
	
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public int getType() {
		return type;
	}
	public void setType(int type) {
		this.type = type;
	}
	
	public int getFieldType() {
		return fieldType;
	}

	public void setFieldType(int fieldType) {
		this.fieldType = fieldType;
	}
	
	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

	public int getLength() {
		return length;
	}
	public void setLength(int length) {
		this.length = length;
	}
	public int getDataType() {
		return dataType;
	}
	public void setDataType(int dataType) {
		this.dataType = dataType;
	}
	
	public String getRefPath() {
		return refPath;
	}

	public void setRefPath(String refPath) {
		this.refPath = refPath;
	}

	public String getRefValue() {
		return refValue;
	}

	public void setRefValue(String refValue) {
		this.refValue = refValue;
	}
	
	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getValue() {
		return value;
	}
	
	public boolean isHidden() {
		return isHidden;
	}

	public void setHidden(boolean isHidden) {
		this.isHidden = isHidden;
	}
	
	protected String toTypeValue(String svalue) {
		if(svalue == null) return svalue;

		if(dataType == StandardDataType.STRING || dataType == StandardDataType.ZZ_STRING) {
			return svalue;
		}
		else {
			String n = StringUtils.trim(svalue);
			try{
				BigDecimal b =new BigDecimal(n);
				return b.toPlainString();
			}catch(Exception e){
				return "";
			}
//			아래로직에서는 "00000000" 의 결과는 "" 문제 발생 2024.11.27
//			char[] charValues = svalue.trim().toCharArray();
//			int i = 0;
//			for(; i< charValues.length; i++) {
//				if(charValues[i] == '0' || charValues[i] == ' ') {
//					continue;
//				}
//				break;
//			}
//			return new String(charValues, i, (charValues.length - i));
		}
	}
	
	public void setValue(String value) {
		this.value = toTypeValue(value);
		this.bytesValue = null; //value와 bytesValue의 불일치 때문 jun's 20231101
	}

	public void addValue(String value) {
		values.add(toTypeValue(value));		
	}

	public void addBytesValue(byte[] bytesValue) {
//		this.bytesValue = bytesValue;
		String svalue = null;
		try {
			String encoding = EncodingVar.flatEncoding;
//			logger.debug("Encoding : {}", encoding );
			svalue = new String(bytesValue, encoding);				
		} catch (UnsupportedEncodingException e) {
			svalue = new String(bytesValue);
		}
		addValue(toTypeValue(svalue));
	}
	
//	public byte[] getBytesValue() {
//		if(bytesValue != null) {
//			return bytesValue;
//		}
//		else {
//			try {
//				String encoding = EncodingVar.flatEncoding;
////				logger.debug("Encoding : {}", encoding );
//				this.bytesValue = value.getBytes(encoding);
//			} catch (UnsupportedEncodingException e) {
//				this.bytesValue = value.getBytes();
//			}
//			return bytesValue;
//		}
//	}
	
	public byte[] getBytesValue(String charset) {
		if (bytesValue == null || bytesValue.length == 0) {
			if(value == null) return new byte[0];
			try {
//				logger.debug("Encoding : {}", charset );
				this.bytesValue = value.getBytes(charset);
			} catch (UnsupportedEncodingException e) {
				this.bytesValue = value.getBytes();
			}
			return bytesValue;
		}
		else {
			return bytesValue;
		}		
	}
	
	public void setBytesValue(byte[] bytesValue) {
		this.bytesValue = bytesValue;
	}
	
	public void setBytesValue(byte[] bytesValue, String charset) {
		try {			
			logger.debug("charset : {}", charset );
			this.value = toTypeValue(new String(bytesValue, charset));
		} catch (UnsupportedEncodingException e) {
			this.value = toTypeValue(new String(bytesValue));
		}
		
	}
	
	protected String getLevelIndent() {
		StringBuilder sb = new StringBuilder();
		for(int i=0; i<level; i++) {
			sb.append("  ");
		}
		return sb.toString();
	}
	
	protected String getLevelTreeIndent() {
		StringBuilder sb = new StringBuilder();
		if(level > 0) {
			for(int i=0; i<level-1; i++) {
				sb.append("┃");
			}
			sb.append("┣");
		}
		return sb.toString();
	}
	
	
	@Override
	public String toString() {
		return toStringCustom();
	}
	protected abstract String toStringCustom() ;


	public String toCSVString() {
		StringBuilder sb = new StringBuilder();
		
		if(level == 0) {
			sb.append("#name,level,type,size,fieldType,length,dataType,refPath,refValue,value,desc\n");
		}
		sb.append(name);
		sb.append(",");
		sb.append(level);
		sb.append(",");
		sb.append(type);
		sb.append(",");
		sb.append(size);
		sb.append(",");
		sb.append(fieldType);
		sb.append(",");
		sb.append(length);
		sb.append(",");
		sb.append(dataType);
		sb.append(",");
		sb.append(refPath);
		sb.append(",");
		sb.append(refValue);
		sb.append(",");
		sb.append(value);
		sb.append(",");
		sb.append(desc);
		sb.append("\n");
		Iterator<String> keyIter = childs.keySet().iterator();
		while(keyIter.hasNext()) {
			String key = keyIter.next();
			StandardItem item = childs.get(key);
			sb.append(item.toCSVString());
		}
		return sb.toString();
	}
	public ArrayList<StandardItem> toList() {
		return toListCustom();
	}
	protected abstract ArrayList<StandardItem> toListCustom();

	protected StandardLogItem toLogItem(StandardItem item) {
		StandardLogItem logItem = new StandardLogItem();
		logItem.setName       ( item.getName     ()  );
		logItem.setLevel      ( item.getLevel    ()  );
		logItem.setType       ( item.getType     ()  );
		logItem.setSize       ( item.getSize     ()  );
		logItem.setFieldType  ( item.getFieldType()  );
		logItem.setLength     ( item.getLength   ()  );
		logItem.setDataType   ( item.getDataType ()  );
		logItem.setRefPath    ( item.getRefPath  ()  );
		logItem.setRefValue   ( item.getRefValue ()  );
		logItem.setValue      ( item.getValue    ()  );
		logItem.setDesc       ( item.getDesc     ()  );
		return logItem;
	}

	protected StandardLogItem toLogFlatItem(StandardItem item) {
		StandardLogItem logItem = new StandardLogItem();
		logItem.setName(item.getName());
		logItem.setLevel(item.getLevel());
		logItem.setType(item.getType());
		logItem.setSize(item.getSize());
		logItem.setFieldType(item.getFieldType());
		logItem.setLength(item.getLength());
		logItem.setDataType(item.getDataType());
		logItem.setRefPath(item.getRefPath());
		logItem.setRefValue(item.getRefValue());
		if (item.getDataType() == StandardDataType.LL_NUMBER || item.getDataType() == StandardDataType.NUMBER) {
			logItem.setValue(StringUtil.stringFormat(item.getValue(), true, '0', getLength()));
		} else {
			logItem.setValue(item.getValue());
		}
		logItem.setDesc(item.getDesc());
		return logItem;
	}
	   
	public ArrayList<StandardLogItem> toLogList() {
		return toLogList(false);
	}

	public ArrayList<StandardLogItem> toLogList(boolean withBizData) {
		return toLogListCustom(withBizData);
	}
	protected abstract ArrayList<StandardLogItem> toLogListCustom(boolean withBizData) ;

	public ArrayList<StandardLogItem> toLogFlatList() {
		return toLogFlatList(false);
	}
	public ArrayList<StandardLogItem> toLogFlatList(boolean withBizData) {
		return toLogFlatListCustom(withBizData);
	}
	protected abstract ArrayList<StandardLogItem> toLogFlatListCustom(boolean withBizData) ;

	protected String toJsonValue() {
		return toJsonValue(this.value);
	}
	
	protected String toJsonValue(String svalue) {
		if(dataType == StandardDataType.STRING || dataType == StandardDataType.ZZ_STRING) {
			if(svalue == null) {
				if(NULL_TO_SPACE) return "\"\""; 
				else return null;
			}
			return "\"" + JSONObject.escape(svalue)  + "\"";
		}
		else {
			if(StringUtils.isEmpty(svalue)) {
				return "0";
			}
			else {
				return JSONObject.escape(svalue) ;
			}
		}
	}
	
	public String toJson() {
		return toJson(false, true);
	}
	public String toPrettyJson() {
		return toJson(true, true);
	}
	public String toJson(boolean showPretty, boolean withBizData) {
		return toJsonCustom(showPretty,withBizData);
	}
	protected abstract String toJsonCustom(boolean showPretty, boolean withBizData) ;

	protected String toStartTag(String nodeName) {
		StringBuilder sb = new StringBuilder();
		sb.append("<").append(nodeName).append(">");
		return sb.toString();
	}
	protected String toEndTag(String nodeName) {
		StringBuilder sb = new StringBuilder();
		sb.append("</").append(nodeName).append(">");
		return sb.toString();
	}
	
	protected String toXmlValue() {
		return value;
	}
	
	public String toXML() {
		String encoding = EncodingVar.xmlEncoding;
//		logger.debug("Encoding : {}", encoding );
		return toXML(encoding, false);
	}
	
	public String toPrettyXML() {
		String encoding = EncodingVar.xmlEncoding;
//		logger.debug("Encoding : {}", encoding );
		return toXML(encoding, true);
	}
	public String toXML(String encode, boolean showPretty) {
		return toXMLCustom(encode, showPretty);
	}

	protected abstract String toXMLCustom(String encode, boolean showPretty) ;

	public int getBytesDataLength(String charset) {
		return getBytesDataLengthCustom(charset);
	}
	protected abstract int getBytesDataLengthCustom(String charset) ;

// deprecated
//	public byte[] toByteArray() {
//		return toByteArray(true, EncodingVar.flatEncoding);
//	}
	
	public byte[] toByteArray(String charset) {
		return toByteArray(true, charset);
	}
	public byte[] toByteArray(boolean withBizData, String charset) {
		return toByteArrayCustom(withBizData, charset);
	}
	protected abstract byte[] toByteArrayCustom(boolean withBizData, String charset);

	public ArrayList<LinkedHashMap<String, StandardItem>> getList() {
		return list;
	}

	public void setList(ArrayList<LinkedHashMap<String, StandardItem>> list) {
		this.list = list;
	}

	public ArrayList<String> getValues() {
		return values;
	}

	public void setValues(ArrayList<String> values) {
		this.values = values;
	}
	
	private LinkedHashMap<String, StandardItem> cloneMap(LinkedHashMap<String, StandardItem> childs) {
		if(childs == null) return childs;
		LinkedHashMap<String, StandardItem> newMap = new LinkedHashMap<String, StandardItem>();
		for(String key:childs.keySet())
			try {
				newMap.put(key, (StandardItem)childs.get(key).clone());
			} catch (CloneNotSupportedException e) {
				;
			}
		return newMap; 
	}
	@Override
    public Object clone() throws CloneNotSupportedException {
    	StandardItem cloned = (StandardItem)super.clone();
    	
    	if(childs != null) {
    		cloned.childs = cloneMap(childs);    		
    	}
    	
    	if(list != null) {
    		ArrayList<LinkedHashMap<String , StandardItem>> clist = new ArrayList<>();
    		for(int idx=0; idx<list.size(); idx++) {
    			clist.add(cloneMap(list.get(idx)));
    		}
    		cloned.setList(clist);
    	}

    	if(values != null) {
    		cloned.setValues((ArrayList<String>)values.clone());
    	}
    	
    	if(value != null) {    		
    		cloned.setValue(String.copyValueOf(value.toCharArray()));
    	}
    	
    	if(bytesValue != null) {
    		byte[] clonedBytes = new byte[bytesValue.length];
    		System.arraycopy(bytesValue, 0, clonedBytes, 0, bytesValue.length);
    		cloned.setBytesValue(clonedBytes);
    	}
    	return cloned;
    }
}