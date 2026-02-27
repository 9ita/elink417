package com.eactive.eai.message;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItem;
import com.eactive.eai.message.service.DefaultStandardMessageCoordinator;
import com.eactive.eai.transformer.util.ByteUtil;

public class DefaultStandardItem extends StandardItem{

    public DefaultStandardItem(){

    }
    public DefaultStandardItem(String name, int level, int type, int size, int fieldType, int length,
                        int dataType, String refPath, String refValue, String value, String desc) {
        super(name, level, type, size, fieldType, length, dataType, refPath, refValue, value, desc);
    }

    public DefaultStandardItem(String name, int level, int type, int size, int length, int dataType, String value, String desc) {
        super(name, level, type, size, 0, length, dataType, null, null, value, desc);
    }
    public DefaultStandardItem(String name, int level, int type, int size, int length, int dataType, String value) {
        super(name, level, type, size, 0, length, dataType, null, null, value, null);
    }

    public DefaultStandardItem(String name, int level, int type, int length, int dataType, String value, String desc) {
        super(name, level, type, 1, 0, length, dataType, null, null, value, desc);
    }

    public DefaultStandardItem(String name, int level, int type, int length, int dataType, String value) {
        super(name, level, type, 1, 0, length, dataType, null, null, value, null);
    }

    public DefaultStandardItem(String[] values) throws Exception {
        super(values);
    }

    public DefaultStandardItem(StandardMessageLayoutItem entityItem) {
        super(entityItem);
    }
    protected String toJsonCustom(boolean showPretty, boolean withBizData) {
		if (this instanceof StandardMessage) {
			setMessageLengthFields((StandardMessage) this);
		}
		
        StringBuilder sb = new StringBuilder();
        Iterator<String> keyIter = null;
        switch(getType())  {
            case StandardType.MESSAGE :
                sb.append("{");
// if root name add
                if(ADD_JSON_ROOT) sb.append("\"").append( name ).append("\"").append(":{");
//			if(showPretty) sb.append("\n");
                keyIter = childs.keySet().iterator();
                int i=0;
                String part = null;
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);

                    part = item.toJson(showPretty, withBizData);
                    if(StringUtils.isNotEmpty(part)) {
                        if(i>0) sb.append(",");
                        if(showPretty) sb.append("\n");
                        sb.append(part);
                        i++;
                    }
                }
                if(ADD_JSON_ROOT) sb.append("}");
                if(showPretty) sb.append("\n");
                sb.append("}");
                break;
            case StandardType.FIELD :
            	if (getDataType() == StandardDataType.ZZ_STRING) break;
                if(showPretty) sb.append(getLevelIndent());
                sb.append("\"").append(name).append("\":").append(toJsonValue());
                break;
            case StandardType.GROUP :
                // skip variable group
                if( getSize() == 0) {
                    break;
                }
                if(showPretty) sb.append(getLevelIndent());
                sb.append("\"").append(name).append("\":{");
                keyIter = childs.keySet().iterator();
                int g=0;
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);
                    part = item.toJson(showPretty, withBizData);
                    if(StringUtils.isNotEmpty(part)) {
                        if(g>0) sb.append(",");
                        if(showPretty) sb.append("\n");
                        sb.append(part);
                        g++;
                    }
                }
                if(showPretty) {
                    sb.append("\n");
                    sb.append(getLevelIndent());
                }
                sb.append("}");
                break;
            case StandardType.GRID :
                if(showPretty) {
                    sb.append(getLevelIndent());
                }
                // 배열이 없을때 group title만 설정
//                if( list.size() == 0) {
				if (getSize() == 0) {
                    sb.append("\"").append(name).append("\":[]");
                    break;
                }
                sb.append("\"").append(name).append("\":[");
//			if(showPretty) sb.append("\n");
                for(int p=0; p<list.size(); p++) {
                    LinkedHashMap<String , StandardItem> group = list.get(p);
                    keyIter = group.keySet().iterator();
                    int ai=0;
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    if(p>0) sb.append(",");
                    sb.append("{");
                    while(keyIter.hasNext()) {
                        if(ai>0) sb.append(",");
                        String key = keyIter.next();
                        StandardItem item = group.get(key);
                        if(showPretty) sb.append("\n");
                        sb.append(item.toJson(showPretty, withBizData));
                        ai++;
                    }

                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent()).append("}");
                    }
                    else {
                        sb.append("}");
                    }
                }
//			if(showPretty) {
//				sb.append("\n");
//				sb.append(getLevelIndent());
//			}
                sb.append("]");
                break;
            case StandardType.FARRAY :
                if(showPretty) {
                    sb.append(getLevelIndent());
                }
                sb.append("\"").append(name).append("\":[");
//			if(showPretty) sb.append("\n");
                for(int p=0; p<values.size(); p++) {
                    if(p>0) sb.append(",");
                    sb.append(toJsonValue(values.get(p)));
                }
//			if(showPretty) {
//				sb.append("\n");
//				sb.append(getLevelIndent());
//			}
                sb.append("]");
                break;
            case StandardType.BIZDATA :
                if(withBizData) {
                    if(showPretty) sb.append(getLevelIndent());
                    sb.append("\"").append(name).append("\":");
                    if(StringUtils.isEmpty(getValue())) {
//					sb.append(toJsonValue(null));
                        sb.append("{}");
                    }
                    else {
                        // 업무데이터가 Json인지 확인
                        String jsonString = getValue();
                        if(jsonString.startsWith("{") || jsonString.startsWith("[")) {//배열로 시작하는게 있어서
                            sb.append(jsonString);
                        }
                        else {
                            sb.append(toJsonValue());
                        }
                    }
                }
                else {
                    return null;
                }
                break;
            case StandardType.BYPASSDATA :
                if(showPretty) sb.append(getLevelIndent());
                sb.append("\"").append(name).append("\":");
                if(StringUtils.isEmpty(getValue())) {
                    sb.append("{}");
                }
                else {
                    // 업무데이터가 Json인지 확인
                    String jsonString = getValue();
                    if(jsonString.startsWith("{") || jsonString.startsWith("[")) {//배열로 시작하는게 있어서
                        sb.append(jsonString);
                    }
                    else {
                        sb.append(toJsonValue());
                    }
                }
                break;
            default :
                break;
        }
        return sb.toString();
    }
    // FIX-ME : Attribute와 Element가 혼합된 Group/Array는 현재 처리 불가함.
    //            XML의 Attribute Group일 경우 Group과 Item의 FieldType은 모두 1 로 설정되어야 함.
    //            향후 XMLParser로 생성하는 방안은 고려해 봐야 함.
    protected String toXMLCustom(String encode, boolean showPretty) {
        StringBuilder sb = new StringBuilder();
        Iterator<String> keyIter = null;
        switch(getType()) {
            case StandardType.MESSAGE :
                sb.append("<?xml version=\"1.0\" encoding=\""+encode+"\"?>");
                if(showPretty) sb.append("\n");

                sb.append(toStartTag(name));

                keyIter = childs.keySet().iterator();
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);
                    sb.append(item.toXML(encode, showPretty));
                }

                if(showPretty) sb.append("\n");
                sb.append(toEndTag(name));
                break;
            case StandardType.FIELD :
            	if (getDataType() == StandardDataType.ZZ_STRING) break;
                if(fieldType == StandardFieldType.ELEMENT) {
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    sb.append(toStartTag(name));
                    sb.append(toXmlValue());
                    sb.append(toEndTag(name));
                }
                else {
                    sb.append(" ").append(name).append("=\"");
                    sb.append(toXmlValue()).append("\"");;
                }
                break;
            case StandardType.GROUP :
                // skip variable group
                if( getSize() == 0) {
                    break;
                }
                if(showPretty) {
                    sb.append("\n");
                    sb.append(getLevelIndent());
                }
                if(fieldType == 0) {
                    sb.append(toStartTag(name));
                }
                else {
                    sb.append("<").append(name);
                }
                keyIter = childs.keySet().iterator();
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);
                    sb.append(item.toXML(encode, showPretty));
                }

                if(fieldType == 0) {
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    sb.append(toEndTag(name));
                }
                else {
                    sb.append(" />");;
                }
                break;
            case StandardType.GRID :
                if(showPretty) {
                    sb.append(getLevelIndent());
                }
                for(int p=0; p<list.size(); p++) {
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    sb.append(toStartTag(name));
                    LinkedHashMap<String , StandardItem> group = list.get(p);
                    keyIter = group.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = group.get(key);
                        sb.append(item.toXML(encode, showPretty));
                    }
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    sb.append(toEndTag(name));
                }
                break;
            case StandardType.FARRAY :
                if(showPretty) {
                    sb.append(getLevelIndent());
                }
                for(int p=0; p<values.size(); p++) {
                    if(showPretty) {
                        sb.append("\n");
                        sb.append(getLevelIndent());
                    }
                    sb.append(toStartTag(name));
                    sb.append(values.get(p));
                    sb.append(toEndTag(name));
                }
                break;
            case StandardType.BIZDATA :
                if(showPretty) {
                    sb.append("\n");
                    sb.append(getLevelIndent());
                }
                sb.append(toStartTag(name));
                sb.append(getValue());
                sb.append(toEndTag(name));
                break;
            case StandardType.BYPASSDATA :
                if(showPretty) {
                    sb.append("\n");
                    sb.append(getLevelIndent());
                }
                sb.append(toStartTag(name));
                sb.append(getValue());
                sb.append(toEndTag(name));
                break;
            default :
                break;
        }
        return sb.toString();
    }
    protected byte[] toByteArrayCustom(boolean withBizData, String charset) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Iterator<String> keyIter = null;
//		logger.debug("Encoding : {}", charset);
        try {
            switch(getType()) {
                case StandardType.MESSAGE :
                    keyIter = childs.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = childs.get(key);
                        bos.write(item.toByteArray(withBizData,charset)); //하위로 내려갈때 withBizDat 값이 없어져서 추가 jun's 20231101
                    }
                    break;
                case StandardType.FIELD :
                    if (getValue() == null) {
                        //데이타 타입에 따라서 패딩 변경
                        if (dataType == StandardDataType.STRING || dataType == StandardDataType.ZZ_STRING) {
                            bos.write( ByteUtil.padding("", getLength(), (byte)' '));
                        } else if (dataType == StandardDataType.NUMBER || dataType == StandardDataType.LL_NUMBER) {
                            bos.write( ByteUtil.padding("", getLength(), (byte)'0'));
                        }else {
                            bos.write( ByteUtil.padding(new byte[0], getLength()) );
                        }
                    } else if (dataType == StandardDataType.STRING || dataType == StandardDataType.ZZ_STRING) {
                        bos.write( ByteUtil.padding(getBytesValue(charset), getLength()) );
                    } else if (dataType == StandardDataType.NUMBER || dataType == StandardDataType.LL_NUMBER) {
                        bos.write( ByteUtil.padding(getBytesValue(charset), getLength(), (byte)'0', true) );
                    } else {
                        bos.write( ByteUtil.padding(getBytesValue(charset), getLength()) );
                    }
                    break;
                case StandardType.GROUP :
                    // skip variable group
                    if( getSize() == 0 ) {
                        break;
                    }
                    keyIter = childs.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = childs.get(key);
                        bos.write(item.toByteArray(withBizData,charset)); //하위로 내려갈때 withBizDat 값이 없어져서 추가 jun's 20231101
                    }
                    break;
                case StandardType.GRID :
                    if( getSize() == 0 ) {
                        break;
                    }
                    for(int p=0; p<list.size(); p++) {
                        LinkedHashMap<String , StandardItem> group = list.get(p);
                        keyIter = group.keySet().iterator();
                        while(keyIter.hasNext()) {
                            String key = keyIter.next();
                            StandardItem item = group.get(key);
                            bos.write(item.toByteArray(withBizData, charset)); //하위로 내려갈때 withBizDat 값이 없어져서 추가 jun's 20231101
                        }
                    }
                    break;
                case StandardType.FARRAY :
                    for(int p=0; p<values.size(); p++) {
                        if (values.get(p) == null) {
                            bos.write( new byte[getLength()] );
                        } else if (dataType == StandardDataType.STRING || dataType == StandardDataType.ZZ_STRING) {
                            bos.write( ByteUtil.padding(values.get(p).getBytes(charset), getLength()) );
                        } else if (dataType == StandardDataType.NUMBER || dataType == StandardDataType.LL_NUMBER) {
                            bos.write( ByteUtil.padding(values.get(p).getBytes(charset), getLength(), (byte)'0', true) );
                        } else {
                            bos.write( ByteUtil.padding(values.get(p).getBytes(charset), getLength()) );
                        }
                    }
                    break;
                case StandardType.BIZDATA :
                    if(withBizData) {
                        if (getValue() == null) {
                            bos.write( new byte[getLength()] );
                        } else {
                            bos.write( getBytesValue(charset) );
                        }
                    }
                    break;
                case StandardType.BYPASSDATA :
                    //요기 들어오면 안됨
                    break;
                default :
                    break;
            }
            return bos.toByteArray();
        } catch(Exception e) {
            logger.error("toByteArray failed", e);
            return new byte[0];
        }
        finally {
            if(bos != null) {
                try {
                    bos.close();
                } catch (IOException e) {
                    ;
                }
            }
        }
    }
    protected ArrayList<StandardItem> toListCustom() {
        ArrayList<StandardItem> list = new ArrayList<StandardItem>();
        ArrayList<StandardItem> childList = null;
        switch(getType())  {
            case StandardType.MESSAGE :
                list.add(this);
                childList = new ArrayList<StandardItem>(childs.values());
                for(int i=0; i<childList.size(); i++) {
                    list.addAll(childList.get(i).toList());
                }
                break;
            case StandardType.FIELD :
                list.add(this);
                break;
            case StandardType.GROUP :
                list.add(this);
                childList = new ArrayList<StandardItem>(childs.values());
                for(int i=0; i<childList.size(); i++) {
                    list.addAll(childList.get(i).toList());
                }
                break;
            case StandardType.GRID :
                list.add(this);
                int arraySize = getSize();
                for(int ai=0;ai<arraySize;ai++) {
                    LinkedHashMap<String, StandardItem> map = getArrayChilds(ai, false);
                    childList = new ArrayList<StandardItem>(map.values());
                    for(int i=0; i<childList.size(); i++) {
                        list.addAll(childList.get(i).toList());
                    }
                }
                break;
            case StandardType.FARRAY :
                list.add(this);
                break;
            case StandardType.BIZDATA :
                list.add(this);
                break;
            case StandardType.BYPASSDATA :
                list.add(this);
                break;
            default :
                break;
        }
        return list;
    }
    protected ArrayList<StandardLogItem> toLogListCustom(boolean withBizData) {
        ArrayList<StandardLogItem> list = new ArrayList<StandardLogItem>();
        ArrayList<StandardItem> childList = null;
        switch(getType())  {
            case StandardType.MESSAGE :
//				list.add(toLogItem(this));
                childList = new ArrayList<StandardItem>(childs.values());
                for(int i=0; i<childList.size(); i++) {
                    list.addAll(childList.get(i).toLogList(withBizData));
                }
                break;
            case StandardType.FIELD :
                list.add(toLogItem(this));
                break;
            case StandardType.GROUP :
                if ( getSize() == 0 ) return list;
                list.add(toLogItem(this));
                childList = new ArrayList<StandardItem>(childs.values());
                for(int i=0; i<childList.size(); i++) {
                    list.addAll(childList.get(i).toLogList(withBizData));
                }
                break;
            case StandardType.GRID :
                list.add(toLogItem(this));
                int arraySize = getSize();
                for(int ai=0;ai<arraySize;ai++) {
                    LinkedHashMap<String, StandardItem> map = getArrayChilds(ai, withBizData);
                    childList = new ArrayList<StandardItem>(map.values());
                    for(int i=0; i<childList.size(); i++) {
                        list.addAll(childList.get(i).toLogList(withBizData));
                    }
                }
                break;
            case StandardType.FARRAY :
                list.add(toLogItem(this));
                break;
            case StandardType.BIZDATA :
                if(withBizData)
                    list.add(toLogItem(this));
                break;
            case StandardType.BYPASSDATA :
                list.add(toLogItem(this));
                break;
            default :
                break;
        }
        return list;
    }
    protected ArrayList<StandardLogItem> toLogFlatListCustom(boolean withBizData) {
        ArrayList<StandardLogItem> list = new ArrayList<StandardLogItem>();
        ArrayList<StandardItem> childList = null;
        switch (getType()) {
            case StandardType.MESSAGE:
                childList = new ArrayList<StandardItem>(childs.values());
                for (int i = 0; i < childList.size(); i++) {
                    list.addAll(childList.get(i).toLogFlatList(withBizData));
                }
                break;
            case StandardType.FIELD:
                list.add(toLogFlatItem(this));
                break;
            case StandardType.GROUP:
                if ( getSize() == 0 ) return list;
                list.add(toLogFlatItem(this));
                childList = new ArrayList<StandardItem>(childs.values());
                for (int i = 0; i < childList.size(); i++) {
                    list.addAll(childList.get(i).toLogFlatList(withBizData));
                }
                break;
            case StandardType.GRID:
                list.add(toLogFlatItem(this));
                int arraySize = getSize();
                for (int ai = 0; ai < arraySize; ai++) {
                    LinkedHashMap<String, StandardItem> map = getArrayChilds(ai, withBizData);
                    childList = new ArrayList<StandardItem>(map.values());
                    for (int i = 0; i < childList.size(); i++) {
                        list.addAll(childList.get(i).toLogFlatList(withBizData));
                    }
                }
                break;
            case StandardType.FARRAY:
                list.add(toLogFlatItem(this));
                break;
            case StandardType.BIZDATA:
                if (withBizData)
                    list.add(toLogFlatItem(this));
                break;
            case StandardType.BYPASSDATA:
                list.add(toLogFlatItem(this));
                break;
            default:
                break;
        }
        return list;
    }
    public int getBytesDataLengthCustom(String charset) {
        int totalSize = 0;
        Iterator<String> keyIter = null;
        try {
            switch(getType()) {
                case StandardType.MESSAGE :
                    keyIter = childs.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = childs.get(key);
                        totalSize +=item.getBytesDataLength(charset);
                    }
                    break;
                case StandardType.FIELD :
                    totalSize += getLength();
                    break;
                case StandardType.GROUP :
                    // skip variable group
                    if( getSize() == 0 ) {
                        break;
                    }
                    keyIter = childs.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = childs.get(key);
                        totalSize +=item.getBytesDataLength(charset);
                    }
                    break;
                case StandardType.GRID :
                    if( getSize() == 0 ) {
                        break;
                    }
                    for(int p=0; p<list.size(); p++) {
                        LinkedHashMap<String , StandardItem> group = list.get(p);
                        keyIter = group.keySet().iterator();
                        while(keyIter.hasNext()) {
                            String key = keyIter.next();
                            StandardItem item = group.get(key);
                            totalSize +=item.getBytesDataLength(charset);
                        }
                    }
                    break;
                case StandardType.FARRAY :
                    for(int p=0; p<values.size(); p++) {
                        totalSize += getLength();
                    }
                    break;
                case StandardType.BIZDATA :
                    totalSize += getBytesValue(charset).length;

                    break;
                case StandardType.BYPASSDATA :
                    //여기오면 안됨
                    break;
                default :
                    break;
            }
            return totalSize;
        } catch(Exception e) {
            logger.error("getBytesDataLength failed", e);
            return totalSize;
        }
        finally {
        }
    }
    public String toStringCustom() {
        StringBuilder sb = new StringBuilder();
        sb.append(getLevelTreeIndent()).append("StandardItem [name=" + name + ", level=" + level
                + ", type=" + type +", size=" + size + ", fieldType=" + fieldType +", length=" + length + ", dataType=" + dataType
                + ", refPath=" + refPath + ", refValue=" + refValue
                + ", value=" + value
                + ", isHidden=" + isHidden
                + ", desc=" + desc + "]");
        Iterator<String> keyIter = null;;
        switch(getType())  {
            case StandardType.MESSAGE :
                keyIter = childs.keySet().iterator();
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);
                    sb.append("\n").append(item.toString());
                }
                break;
//			case StandardType.FIELD :
//				break;
            case StandardType.GROUP :
                keyIter = childs.keySet().iterator();
                while(keyIter.hasNext()) {
                    String key = keyIter.next();
                    StandardItem item = childs.get(key);
                    sb.append("\n").append(item.toString());
                }
                break;
            case StandardType.GRID :
                for(int p=0; p<list.size(); p++) {
                    LinkedHashMap<String , StandardItem> group = list.get(p);
                    keyIter = group.keySet().iterator();
                    while(keyIter.hasNext()) {
                        String key = keyIter.next();
                        StandardItem item = group.get(key);
                        sb.append("\n").append(item.toString());
                    }
                }
                break;
//			case StandardType.FARRAY :
//				break;
//			case StandardType.BIZDATA :
//				break;
            default :
                break;
        }
        return sb.toString();
    }

	public static void setMessageLengthFields(StandardMessage message) {
		// 전체 길이 설정
		int totalSize = 0;
		try {
			totalSize = message.getBytesDataLength();
			message.setLlData(String.valueOf(totalSize - 8));
		} catch (Exception e) {
			logger.error(e.getMessage());
		}

		// DATA 부 길이 설정
		int dataSize = 0;
		try {
			dataSize = message.getBizDataBytes().length;
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		DefaultStandardMessageCoordinator.setItemValue(message, "STD_Message.DATA.DAT_LEN", String.valueOf(dataSize));

		// MSG 부 길이 설정
		int msgSize = 371;
		try {
			msgSize = message.getBytesDataLengthForPath("STD_Message.MSG");
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		DefaultStandardMessageCoordinator.setItemValue(message, "STD_Message.MSG.DAT_LEN",
				String.valueOf(msgSize - 10));
	}
}
