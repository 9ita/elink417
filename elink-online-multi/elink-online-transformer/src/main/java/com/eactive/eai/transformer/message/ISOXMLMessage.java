//package com.eactive.eai.transformer.message;
//
//import java.io.StringReader;
//import java.util.HashMap;
//import java.util.Iterator;
//import java.util.Stack;
//import java.util.concurrent.CopyOnWriteArrayList;
//import java.util.regex.Pattern;
//
//import org.apache.commons.lang3.StringUtils;
//import org.dom4j.Element;
//import org.dom4j.Namespace;
//import org.dom4j.QName;
//
//import com.eactive.eai.transformer.layout.InvalidNodeException;
//import com.eactive.eai.transformer.layout.Item;
//import com.eactive.eai.transformer.layout.Layout;
//import com.eactive.eai.transformer.layout.Types;
//import com.eactive.eai.transformer.message.data.MessageData;
//import com.eactive.eai.transformer.util.Constants;
//import com.eactive.eai.transformer.util.Logger;
//
//import net.sf.ehcache.Cache;
//import net.sf.ehcache.CacheException;
//import net.sf.ehcache.CacheManager;
//
//@SuppressWarnings("serial")
//public class ISOXMLMessage extends Message {
//	private static Logger logger = Logger.getLogger("transformer");
//	
//	/** ISO XML 레이아웃 이름에 있는 .을 escape 하는 문자 */
//	public static final String DOT_ESCAPE = "#";
//
//	public static final String NAME = "ISOXML";
//	public static final String MESSAGE_NAME = "ISOXMLMessage";
//	public static final String REF_TYPE_ELEMENT = "ELEMENT";
//	public static final String REF_TYPE_ATTRIBUTE = "ATTRIBUTE";
//	public static final String REF_TYPE_TEXT = "TEXT";
//	public static final String REF_TYPE_CDATA = "CDATA";
//	public static final String ENCODING = "utf-8";
//	public static final boolean INDENT = true;
//
//	public static final String ELEMENT_CONTENT_LAYOUT_NAME = "ELEMENT_CONTENT";
//
//	/************************************************************************************************************************************/
//	public static final Pattern pattern = Pattern.compile("\\[([0-9]+)\\]");
//	/************************************************************************************************************************************/
//	protected org.dom4j.Element root;
//	protected boolean bStaled = false;
//
//	static int cacheSize = 0;
//	static int cacheIdel = 0;
//
//	static Cache cache = null;
//	static {
//		try {
//			CacheManager manager = CacheManager.create();
//			cache = new Cache("isoXmlMessage", 1000, false, false, 60, 60);
//			manager.addCache(cache);
//		} catch (Exception e) {
//			logger.error(e.getMessage(), e);
//		}
//	}
//
//	public ISOXMLMessage() {
//	        super();
//	    }
//
//	public void createObject() {
//		root = null;
//	}
//
//	/**
//	 * org.w3c.dom.Document 인스턴스를 반환함. -> 바뀜 : XML String 객체를 반환함
//	 */
//	public Object getData() {
//		if (bStaled || root == null) {
//			try {
//				this.root = makeXmlLogString(false);
//			} catch (Exception e) {
//				throw new InvalidDataTypeException(e.getMessage(), "ISOXMLMessage.getData() method", e);
//			}
//			bStaled = false;
//		}
//		return root.asXML();
//	}
//
//	public org.dom4j.Element getDataElement() {
//		return root;
//	}
//
//	@SuppressWarnings("rawtypes")
//	protected void setValue(org.dom4j.Element element) {
//		/**
//		 * occRef 설정을 위해
//		 */
//		HashMap<String, Item> validationTargets = new HashMap<String, Item>();
//		doSetValue(element, validationTargets);
//
//		// validation
//		Iterator iter = validationTargets.keySet().iterator();
//
//		while (iter.hasNext()) {
//			String itemPath = (String) iter.next();
//			Item item = (Item) validationTargets.get(itemPath);
//
//			int occCount = getInt(itemPath);
//			// ---------------------------------------------------------------------------
//			// 2007.07.26 DHLEE
//			// 반복횟수참조정보 필드 설정에 따른 오류발생
//			// ---------------------------------------------------------------------------
//			// if (occCount > item.getOccMax() || occCount < item.getOccMin())
//			if (occCount < item.getOccMin() || (!"*".equals(item.getOccType()) && !"+".equals(item.getOccType())
//					&& occCount > item.getOccMax()))
//				throw new InvalidAccessException("Number of iterations out of [OccMin ~ OccMax]  , " + item.getName(),
//						item.getItemPath());
//			if (occCount != item.arraySize())
//				throw new InvalidAccessException(
//						"The number of repetitions is different from the number of repetitions of the actual data. , "
//								+ item.getName(),
//						item.getItemPath());
//		}
//	}
//
//	/**
//	 * occRef 설정을 위해
//	 */
//	@SuppressWarnings("unchecked")
//	protected void doSetValue(org.dom4j.Element element, HashMap<String, Item> validationTargets) {
//
//		Iterator<org.dom4j.Element> i = element.elementIterator();
//
//		String childPath = null;
//
//		while (i.hasNext()) {
//			org.dom4j.Element child = (org.dom4j.Element) i.next();
//
//			Item item = null;
//			QName qn = new QName(child.getName(), Namespace.NO_NAMESPACE);
//			child.setQName(qn);
//			try {
//				childPath = denomalizeXPath(child.getUniquePath());
//				item = getOrCreateItem(denomalizeXPath(child.getUniquePath()));
//				if (item == null)
//					throw new InvalidAccessException("Item is not exist.", denomalizeXPath(child.getUniquePath()));
//
//				// validation target
//				if (item.getOccRef() != null && !"".equals(item.getOccRef())) {
//					// 20080131
//					// validationTargets.put(item.getParent().getItemPath() + "." +
//					// item.getRefOcc(), item);
//					// System.out.println("validationTargets.put = " +item.getParent().getItemPath()
//					// + Types.FIELD_SEPARATOR + item.getRefOcc());
//					validationTargets.put(item.getParent().getItemPath() + Types.FIELD_SEPARATOR + item.getOccRef(),
//							item);
//				}
//
//			} catch (InvalidNodeException e) {
//				continue;
//			} catch (Exception e) {
//				throw new InvalidAccessException(e.getMessage(), childPath, this, e);
//			}
//
//			// -----------------------------
//			// Group의 Attribute 확인 - DHLEE
//			// -----------------------------
//			if (item.isGroup()) {
//				int attrCnt = child.attributeCount();
//				// System.out.println("GROUP : " + attrCnt);
//				String groupPath = denomalizeXPath(child.getUniquePath()) + Types.FIELD_SEPARATOR;
//				try {
//					for (int ai = 0; ai < attrCnt; ai++) {
//						// System.out.println("Attribute["+ai+"]: " +
//						// groupPath+child.attribute(ai).getName()+"[0]"
//						// +":"+ child.attribute(ai).getData());
//						try {
//							setString(groupPath + child.attribute(ai).getName() + "[0]",
//									(child.attribute(ai).getData() == null) ? ""
//											: (String) child.attribute(ai).getData());
//						} catch (Exception e) {
//							continue;
//						}
//					}
//				} catch (Exception e) {
//					// logger.error(e.getMessage(), e);
//					throw new InvalidAccessException(e.getMessage(), denomalizeXPath(child.getUniquePath()),
//							(Message) item.getRoot(), e);
//				}
//
//				// PPCB Group has value - dhlee
//				Object data = child.getData();
//				try {
//					if (data instanceof String) {
//						setString(childPath, (String) data);
//					} else if (data instanceof byte[]) {
//						setString(childPath, new String((byte[]) data));
//					}
//				} catch (Exception InvalidNodeException) {
//					continue;
//				}
//			} else if (item.isField()) {
//				// BOK : 필드타입의 element에도 속성을 가질 수 있다.
//				int attrCnt = child.attributeCount();
//				try {
//					if (attrCnt > 0) {
//						String groupPath = denomalizeXPath(child.getUniquePath()) + Types.FIELD_SEPARATOR;
//						for (int ai = 0; ai < attrCnt; ai++) {
//							try {
//								setString(groupPath + child.attribute(ai).getName() + "[0]",
//										(child.attribute(ai).getData() == null) ? ""
//												: (String) child.attribute(ai).getData());
//							} catch (Exception e) {
//								continue;
//							}
//						}
//					}
//				} catch (Exception e) {
//					throw new InvalidAccessException(e.getMessage(), denomalizeXPath(child.getUniquePath()),
//							(Message) item.getRoot(), e);
//				}
//				// BOK //////////////////////////////////
//
//				Object data = child.getData();
//				if (data instanceof String) {
//					setString(denomalizeXPath(child.getUniquePath()), (String) data);
//				} else if (data instanceof char[]) {
//					setString(denomalizeXPath(child.getUniquePath()), new String((char[]) data));
//				} else if (data instanceof byte[]) {
//					setString(denomalizeXPath(child.getUniquePath()), new String((byte[]) data));
//				}
//			}
//			doSetValue(child, validationTargets);
//		}
//	}
//
//	protected void doSetData(Object data) {
//		doSetData(data, false);
//	}
//
//	protected void doSetData(Object data, boolean refCountLimit) {
//		doSetData(data, refCountLimit, true);
//	}
//
//	protected void doSetData(Object data, boolean refCountLimit, boolean isValid, boolean setZero) {
//		doSetData(data, refCountLimit, true);
//	}
//
//	/**
//	 * org.w3c.dom.Document 인스턴스 또는 XML String, InputStream으로 설정 할 수 있음.
//	 */
//	protected void doSetData(Object data, boolean refCountLimit, boolean isValid) {
//		try {
//			String xmlData = null;
//
//			if (data instanceof String) {
//
//				// -------------------------------------------------
//				// 비표준 XML의 경우를 고려하여
//				// XML Header의 유무를 확인해야 한다. (한진오 대리 요청)
//				// 2007.10.29 - 이동훈
//				// -------------------------------------------------
//				if (((String) data).indexOf("<?xml") == -1) {
//					xmlData = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" + (String) data;
//				} else {
//					xmlData = (String) data;
//				}
//			} else if (data instanceof byte[]) {
//
//				// -------------------------------------------------
//				// 비표준 XML의 경우를 고려하여
//				// XML Header의 유무를 확인해야 한다. (한진오 대리 요청)
//				// 2007.10.29 - 이동훈
//				// -------------------------------------------------
//				String byteData = new String((byte[])data, ENCODING);
//				if (byteData.indexOf("<?xml") == -1) {
//					xmlData = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +byteData;
//				} else {
//					xmlData = byteData;
//				}
//			}
//			else {
//				if (data == null) {
//					throw new InvalidDataTypeException(
//							"Not able to generate XML messages with data. Input value is null.", data);
//				} else {
//					throw new InvalidDataTypeException(
//							"Not able to generate XML messages with data. data type = " + data.getClass().getName(),
//							data);
//				}
//			}
//
//			// -------------------------------------------------
//			// 2007.02.16 : IBM BMT Version : 2007.05.09 적용
//			// -------------------------------------------------
//			/*
//			 * org.dom4j.io.DOMReader xmlReader = new org.dom4j.io.DOMReader();
//			 * org.dom4j.Document document = xmlReader.read((Document) this.data);
//			 */
//			org.dom4j.io.SAXReader saxReader = new org.dom4j.io.SAXReader();
//			org.dom4j.Document document = saxReader.read(new StringReader(xmlData));
//			// -------------------------------------------------
//
//			setValue(document.getRootElement());
//		} catch (Exception e) {
//			throw new MessageSetDataException(e.getMessage(), this, data, e);
//		}
//	}
//
//	protected void composeData(Item itemInfo, Object _value) throws InvalidAccessException {
//		if (itemInfo.getIndex() < 0)
//			return;
//
//		if (!bStaled) {
//			bStaled = true;
//		}
//	}
//
//	@Override
//	public Layout getLayout() {
//		return layout;
//	}
//
//	protected String denomalizeXPath(String xpath) {
//		try {
//			net.sf.ehcache.Element element = cache.get(xpath);
//
//			if (element != null) {
//				return (String) element.getObjectValue();
//			}
//		} catch (CacheException e) {
//			logger.error(e.getMessage(), e);
//		}
//		StringBuffer sb = new StringBuffer();
//		String[] parts = xpath.split("/");
//		for (int i = 1; i < parts.length; i++) {
//			parts[i] = parts[i].replace(Types.FIELD_SEPARATOR, DOT_ESCAPE);
//			if (i == 1) {
//				sb.append(parts[i]);
//			} else {
//				if (parts[i].charAt(parts[i].length() - 1) == ']') {
//					int sPos = parts[i].indexOf("[");
//					String idx = parts[i].substring(sPos + 1, parts[i].length() - 1);
//					sb.append(parts[i].substring(0, sPos)).append("[").append(Integer.parseInt(idx) - 1).append("]");
//				} else {
//					sb.append(parts[i]).append("[0]");
//				}
//			}
//
//			if (i < parts.length - 1) {
//				sb.append(Types.FIELD_SEPARATOR);
//			}
//		}
//		String itemPath = sb.toString();
//		cache.put(new net.sf.ehcache.Element(xpath, itemPath));
//		return itemPath;
//	}
//
//	public String toLogString() {
//		return ((org.dom4j.Element) makeXmlLogString(true)).asXML();
//	}
//
//	public void copy(Message message) throws InvalidMessageException {
//		return;
//	}
//
//	public MessageData getMessageData(String itemPath) throws InvalidAccessException {
//		return null;
//	}
//
//	public void setMessageData(String itemPath, MessageData messageData) throws InvalidAccessException {
//		return;
//	}
//
//	private Namespace getNameSpace(String pathString) {
//		Namespace ns = new Namespace("", "");
//		if (pathString != null) {
//			pathString = pathString.trim();
//			if (pathString.length() > 0) {
//				if (pathString.startsWith("xmlns:")) {
//					String prefix = pathString.substring(pathString.indexOf("xmlns:") + 6, pathString.indexOf("=\""));
//					String nspath = pathString.substring(pathString.indexOf("=\"") + 2, pathString.length() - 1);
//					ns = new Namespace(prefix, nspath);
//				} else if (pathString.indexOf("xmlns") > -1) {
//					String prefix = "";
//					String nspath = pathString.substring(pathString.indexOf("=\"") + 2, pathString.length() - 1);
//					ns = new Namespace(prefix, nspath);
//				} else if (pathString.indexOf("=\"") > -1) {
//					String prefix = pathString.substring(0, pathString.indexOf("=\""));
//					String nspath = pathString.substring(pathString.indexOf("=\"") + 2, pathString.length() - 1);
//					ns = new Namespace(prefix, nspath);
//				}
//			}
//		}
//		return ns;
//	}
//	
//	private String unescapeDot(String value) {
//		return StringUtils.replace(value, DOT_ESCAPE, Types.FIELD_SEPARATOR);
//	}
//
//	@SuppressWarnings({ "rawtypes", "unused" })
//	private org.dom4j.Element makeXmlLogString(boolean isMask) {
//		org.dom4j.Document document = org.dom4j.DocumentHelper.createDocument();
//		org.dom4j.Element rootElement = document.addElement(getName());
//
//		Stack<org.dom4j.Element> stack = new Stack<org.dom4j.Element>();
//
//		org.dom4j.Element parent = rootElement;
//		org.dom4j.Element current = null;
//		stack.push(rootElement);
//
//		int prevDepth = 1;
//
//		for (Iterator iter = iterator(); iter.hasNext();) {
//			Item item = (Item) iter.next();
//			/**
//			 * index == -1 인 경우는 무시한다
//			 */
//			if (item == null || item.getIndex() == -1) {
//				continue;
//			}
//			
//			// 빈 Item 생성 제거
//			if (!item.hasValue())
//				continue;
//			
//			// Field 값이 "" 이면 생성하지 않는다.
//			if ((item.getNodeTypeId() == NODE_FIELD) && StringUtils.isEmpty((String)item.getValue()))
//				continue;
//			/**
//			 * depth 가 낮아질 때(tree를 빠져 나올 때), parent를 재설정한다.
//			 */
//
//			// 2009.10.15 이동훈
//			// 3중 그룹에 의해 XML 구조가 변경되는 로직 수정
//
//			if (item.getDepth() < prevDepth) {
//				for (int j = 0; j < (prevDepth - item.getDepth()); j++) {
//					try {
//						org.dom4j.Element popElement = stack.pop();
//					} catch (Exception e) {
//						continue;
//					}
//				}
//			}
//
//			/**
//			 * 이전 depth를 저장해 둔다.
//			 */
//			prevDepth = item.getDepth();
//			parent = stack.peek();
//
//			// parent 하위 Depth가 아닌 경우
//
//			switch (item.getNodeTypeId()) {
//			case NODE_ATTR:
//				if (isMask && "Y".equals(item.getMask())) {
//					parent.addAttribute(unescapeDot(item.getName()), maskString2(item.getValue().toString(), item.getMaskLength()));
//				} else {
//					parent.addAttribute(unescapeDot(item.getName()), convertToString(item.getValue()));
//				}
//				break;
//
//			case NODE_FIELD:
//				current = parent.addElement(new QName(unescapeDot(item.getName()), getNameSpace(item.getPath())));
//				/**
//				 * 2007.06.22 DHLEE - Null인 경우 ""로 데이터를 Set하도록 한다.(강길수과장 요청)
//				 */
//				if (item.getValue() == null) {
//					current.addText("");
//				} else {
//					if (isMask && "Y".equals(item.getMask())) {
//						current.addText(maskString2(item.getValue().toString(), item.getMaskLength()));
//					} else {
//						current.addText(convertToString(item.getValue()));
//					}
//				}
//				break;
//
//			case NODE_GROUP:
//				current = parent.addElement(new QName(unescapeDot(item.getName()), getNameSpace(item.getPath())));
//
//				/**
//				 * 2007.06.22 DHLEE - Null인 경우 ""로 데이터를 Set하도록 한다.(강길수과장 요청)
//				 */
//				if (item.getValue() == null) {
//					current.addText("");
//				} else {
//					if (isMask && "Y".equals(item.getMask())) {
//						current.addText(maskString2(item.getValue().toString(), item.getMaskLength()));
//					} else {
//						current.addText(convertToString(item.getValue()));
//					}
//				}
//				// 그룹의 Child가 있는 경우에만
//				if (item.getChildCount() > 0) {
//					stack.push(current);
//					prevDepth = item.getChild(0).getDepth();
//				}
//				break;
//			case NODE_MESSAGE:
//				current = parent.addElement(item.getName());
//				stack.push(current);
//				break;
//			} // end switch
//		}
//		
//		// 빈 태그를 없앤다.
//		removeEmptyElements(rootElement);
//
//		return rootElement;
//	}
//	
//	/**
//	 * 빈태그를 없앤다.
//	 */
//	protected static void removeEmptyElements(Element element) {
//		for (Iterator iter = element.elementIterator(); iter.hasNext();) {
//			Element child = (Element) iter.next();
//
//			removeEmptyElements(child);
//
//			if (isEmptyElement(child)) {
//				iter.remove();
//			}
//		}
//	}
//
//	/**
//	 * 텍스트 없고, Attribute 없고, child 없으면 empty
//	 */
//	protected static boolean isEmptyElement(Element element) {
//		return (element.getTextTrim().isEmpty() && element.attributes().isEmpty() && element.elements().isEmpty());
//	}
//
//	private String getHeader() {
//		return getName() + " (" + MESSAGE_NAME + ")";
//	}
//
//	public String toString() {
//		String xmlString = null;
//		try {
//			xmlString = (String) getData();
//		} catch (Exception e) {
//			logger.error("[ISOXMLMessage] " + e.getMessage(), e);
//		}
//
//		StringBuilder sb = new StringBuilder();
//		sb.append(getHeader());
//		sb.append(super.toString());
//		if (xmlString != null) {
//			sb.append("\n" + Constants.TAB + " | data = \n" + xmlString + "");
//		}
//		sb.append("\n" + Constants.TAB
//				+ " +--------------------------------------------------------------------------------------------------+");
//
//		return sb.toString();
//	}
//
//	/**
//	 * default value가 있는 element 들을 값을 생성한다.
//	 */
//	public void createDefaultElements() {
//		for (Item item : new CopyOnWriteArrayList<>(getChildList())) {
//			if (item == null || item.getIndex() != -1) {
//				continue;
//			}
//
//			switch (item.getNodeTypeId()) {
//			case NODE_ATTR:
//			case NODE_FIELD:
//				if (item.getDefaultValue() != null) {
//					String itemPath = item.getItemPath();
//					item.getOrCreateItem(itemPath, true);
//					item.setValue(item.getDefaultValue());
//				}
//				break;
//
//			case NODE_GROUP:
//				if (StringUtils.isNotEmpty(convertToString(item.getDefaultValue()))) {
//					String itemPath = item.getItemPath();
//					item.getOrCreateItem(itemPath, true);
//					item.setValue(item.getDefaultValue());
//				}
//				createDefaultElements(item);
//				break;
//			case NODE_MESSAGE:
//				createDefaultElements(item);
//				break;
//			} // end switch
//		}
//	}
//	
//	private void createDefaultElements(Item parentItem) {
//		for (Item item : new CopyOnWriteArrayList<>(parentItem.getChildList())) {
//			switch (item.getNodeTypeId()) {
//			case NODE_ATTR:
//				if (item.getDefaultValue()!= null) {
//					String itemPath = item.getItemPath();
//					itemPath = itemPath.replaceAll("\\[-1\\]", "");
//					
//					Item resultItem = this.getOrCreateItem(itemPath, true);
//					resultItem.setValue(item.getDefaultValue());
//				}
//				break;
//
//			case NODE_FIELD:
//				if (item.getDefaultValue()!= null) {
//					String itemPath = item.getItemPath();
//					itemPath = itemPath.replaceAll("\\[-1\\]", "");
//					
//					Item resultItem = this.getOrCreateItem(itemPath, true);
//					resultItem.setValue(item.getDefaultValue());
//				}
//				break;
//
//			case NODE_GROUP:
//				if (item.getDefaultValue() != null) {
//					item.setValue(item.getDefaultValue());
//				}				
//				createDefaultElements(item);
//				break;
//			case NODE_MESSAGE:
//				createDefaultElements(item);
//				break;
//			} // end switch
//			
//		}
//	}
//}
