package com.eactive.eai.transformer;

import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.engine.Transformer;
import com.eactive.eai.transformer.message.JSONMessage;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class TransformJsonDoubleGridTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    private static boolean RUN_TRANSFORM = true;
    
    public TransformJsonDoubleGridTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(TransformJsonDoubleGridTest.class);
    }

    public void setUp() throws Exception {
        // 변환 초기화
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        }
    }

    public void tearDown() throws Exception {
        //
    }

  public void  testFlatToJsonTransform() throws Exception {
	  		System.out.println("Flat TO Json double grid ==============================================================");
            String encoding = System.getProperty("file.encoding");
	  		//----------------------------------------------------------------------
            // source message 생성
            //----------------------------------------------------------------------
        	String data ="0302한글000000111111111133333333334444444444015555555555666666666603555555555566666666665555555555666666666655555555556666666666"
        			+"1234500000";
        	
        	Message source = MessageFactory.getFactory().getMessage("FLAT_DGRID_REQ1");
            System.out.println("org : " + source);
            
            System.out.println("\n\n>> SET-DATA  file.encoding - " + encoding);
            
            source.setData(data.getBytes("ms949"));
            System.out.println("set :" + source);
            
            if(RUN_TRANSFORM) {
	            //----------------------------------------------------------------------
	            // 변환 방식 1
	            //----------------------------------------------------------------------
	            Transformer transformer = engine.getTransformer();
	            Message target = transformer.transform("TRANSFORM_DGRIDTEST_RES", new Message[] { source });
	    
	            
//	            System.out.println(target);
	            System.out.println(target.toString());
	            System.out.println("testFlatToJsonTransform >> ["+target.getData()+"]");
            }
        }        
    
  public void atestJsonToFlatSingleTransform() throws Exception {
		System.out.println("Json TO Flat Single Grid ==============================================================");
		 logger.debug("TransformJsonDoubleGridTest | testJsonToFlatSingleTransform()");
	
		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "";
		
	    	data = "{\"HDR1\":\"HDR0000001\", \"HDR2\":\"HDR0000002\""
	    			+ ", \"GINDEX1\":\"2\""
	    			+",\"GRID1\":["
	    			+"	{\"FLD11\":\"FVAL1\"},"
	    			+"	{\"FLD11\":\"FVAL2\"}]"
	    			+",\"ARRAY1\":[\"A1\",\"A2\"]"
	    			+"}";

//		data = "{}";
		
		Message source = MessageFactory.getFactory().getMessage("JSON_SGRID_REQ1");
	
		String rootItemName = ((JSONMessage) source).getLayout().getRootItem().getName();
		
		System.out.println(source);
		
		System.out.println("Source text Data : " + data);
		
		JSONObject value = (JSONObject) JSONValue.parse(data);
		JSONObject root = new JSONObject();
		root.put(rootItemName, value);
		data = root.toJSONString();
		
		System.out.println(data);
		source.setData(data.getBytes());
		
		System.out.println(source);
		System.out.println(source.getData());
		if(RUN_TRANSFORM) {
			Transformer transformer = engine.getTransformer();
			Message target = transformer.transform("TRANSFORM_SGRIDTEST_REQ", new Message[] { source });
		      
			System.out.println(target);
	      
			System.out.println("target bytes ["+new String((byte[])target.getData())+"]");
			
			transformer = engine.getTransformer();
			target = transformer.transform("TRANSFORM_SGRIDTEST_REQ", new Message[] { source });
		      
			System.out.println(target);
	      
			System.out.println("target bytes ["+new String((byte[])target.getData())+"]");
		}
	}
    
	public void atestJsonToFlatTransform() throws Exception {
		System.out.println("Json TO Flat Double Grid ==============================================================");
		 logger.debug("TransformJsonDoubleGridTest | testJsonToFlatTransform()");
	
		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "";
// 2, 1 - OK
//		data = " {\"GINDEX1\":\"2\","
//	    			+"\"GRID1\":["
//	    			+"	{\"GINDEX2\":\"2\",\"GRID2\":"
//	    			+"		[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"},"
//	    			+"		{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"}]},"
//	    			+"	{\"GINDEX2\":\"1\",\"GRID2\":"
//	    			+"	[{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]}"
//	    			+"]}";
		
		// 2, 1, 1, 3 - OK
//		data = " {\"GINDEX1\":\"4\","
//    			+"\"GRID1\":["
//    			+"	{\"GINDEX2\":\"2\",\"GRID2\":"
//    			+"		[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"},"
//    			+"		{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"}]},"
//    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
//    			+"	{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]},"
//    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
//    			+"	{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]},"
//    			+"	{\"GINDEX2\":\"3\",\"GRID2\":["
//    			+"	{\"FLD21\":\"3100000000\",\"FLD22\":\"3200000000\"},"
//    			+"	{\"FLD21\":\"4100000000\",\"FLD22\":\"4200000000\"},"
//    			+"	{\"FLD21\":\"5100000000\",\"FLD22\":\"5200000000\"}]}"
//    			+"]}";
		// 2, 3, 1, 1 - OK
		data = 
				"{"
				+"\"GROUP1\":{"
		    	+"\"GINDEX1\":\"5\","
				+"\"GRID1\":["
    			+"	{\"GINDEX2\":\"2\",\"GRID2\":"
    			+"		[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"},"
    			+"		{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"}]"
    			+"}"
    			+"	,{\"GINDEX2\":\"3\",\"GRID2\":["
    			+"	{\"FLD21\":\"3100000000\",\"FLD22\":\"3200000000\"},"
    			+"	{\"FLD21\":\"4100000000\",\"FLD22\":\"4200000000\"},"
    			+"	{\"FLD21\":\"5100000000\",\"FLD22\":\"5200000000\"}]"
    			+"}"
    			+",{\"GINDEX2\":\"1\",\"GRID2\":["
    			+"	{\"FLD21\":\"5255555555\",\"FLD22\":\"6266666666\"}]},"
    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
    			+"	{\"FLD21\":\"5355555555\",\"FLD22\":\"6366666666\"}]},"
    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
    			+"	{\"FLD21\":\"5555555555\",\"FLD22\":\"6566666666\"}]}"
    			+"]"
    			+"	}"
    			+"}";
		
		// 3, 1, 2 - OK 
//		data = " {\"GINDEX1\":\"3\","
//    			+"\"GRID1\":["
//    			+"	{\"GINDEX2\":\"3\",\"GRID2\":"
//    			+"	[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"},"
//    			+"	{\"FLD21\":\"4100000000\",\"FLD22\":\"4200000000\"},"
//    			+"	{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"}]},"
//    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
//    			+"	{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]},"
//    			+"	{\"GINDEX2\":\"2\",\"GRID2\":["
//    			+"	{\"FLD21\":\"3100000000\",\"FLD22\":\"3200000000\"},"
//    			+"	{\"FLD21\":\"5100000000\",\"FLD22\":\"5200000000\"}]}"
//    			+"]}";
		
		// 1,2,3 - 1, 2, 3 OK
//		data = " {\"GINDEX1\":\"3\","
//    			+"\"GRID1\":["
//    			+"	{\"GINDEX2\":\"1\",\"GRID2\":["
//    			+"	{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]},"
//    			+"	{\"GINDEX2\":\"2\",\"GRID2\":"
//    			+"		[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"},"
//    			+"		{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"}]},"
//    			+"	{\"GINDEX2\":\"3\",\"GRID2\":["
//    			+"	{\"FLD21\":\"3100000000\",\"FLD22\":\"3200000000\"},"
//    			+"	{\"FLD21\":\"4100000000\",\"FLD22\":\"4200000000\"},"
//    			+"	{\"FLD21\":\"5100000000\",\"FLD22\":\"5200000000\"}]}"
//    			+"]}";
		
		
// 1. 2 OK
//	    	data = " {\"GINDEX1\":\"2\","
//	    			+"\"GRID1\":["
//	    			+"	{\"GINDEX2\":\"1\",\"GRID2\":"
//	    			+"		[{\"FLD21\":\"0000000000\",\"FLD22\":\"1111111111\"}]},"
//	    			+"	{\"GINDEX2\":\"2\",\"GRID2\":"
//	    			+"	[{\"FLD21\":\"3333333333\",\"FLD22\":\"4444444444\"},{\"FLD21\":\"5555555555\",\"FLD22\":\"6666666666\"}]}"
//	    			+"]}";

//		data = "{}";
		
		Message source = MessageFactory.getFactory().getMessage("JSON_DGRID_REQ1");
	
		String rootItemName = ((JSONMessage) source).getLayout().getRootItem().getName();
		
		System.out.println(source);
		
		JSONObject value = (JSONObject) JSONValue.parse(data);
		JSONObject root = new JSONObject();
		root.put(rootItemName, value);
		data = root.toJSONString();
		
		System.out.println(data);
		source.setData(data.getBytes());
		
		System.out.println(source);
		System.out.println(source.getData());
		if(RUN_TRANSFORM) {
			Transformer transformer = engine.getTransformer();
			Message target = transformer.transform("TRANSFORM_DGRIDTEST_REQ", new Message[] { source });
		      
			System.out.println(target);
	      
			System.out.println("target bytes ["+new String((byte[])target.getData())+"]");
			
			transformer = engine.getTransformer();
			target = transformer.transform("TRANSFORM_DGRIDATEST_REQ", new Message[] { source });
		      
			System.out.println(target);
	      
			System.out.println("target bytes ["+new String((byte[])target.getData())+"]");
		}
	}
	
	
	public void atestXmlToFlatTransform() throws Exception {
		System.out.println("XML TO Flat Double Grid ==============================================================");
		 logger.debug("TransformJsonDoubleGridTest | testXmlToFlatTransform()");
	
		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "";
// ERROR
		data = "<XML_DGRID_REQ1>"
				+"<GINDEX1>3</GINDEX1>"
				+"<GRID1>"
				+"<GINDEX2>2</GINDEX2>"
				+"<GRID2><FLD21>0000000000</FLD21><FLD22>1111111111</FLD22></GRID2>"
				+"<GRID2><FLD21>3333333333</FLD21><FLD22>4444444444</FLD22></GRID2>"
				+"</GRID1>"
				+"<GRID1>"
				+"<GINDEX2>1</GINDEX2>"
				+"<GRID2><FLD21>2155555555</FLD21><FLD22>66666666666</FLD22></GRID2>"
				+"</GRID1>"
				+"<GRID1>"
				+"<GINDEX2>3</GINDEX2>"
				+"<GRID2><FLD21>3155555555</FLD21><FLD22>66666666666</FLD22></GRID2>"
				+"<GRID2><FLD21>3255555555</FLD21><FLD22>66666666666</FLD22></GRID2>"
				+"<GRID2><FLD21>3355555555</FLD21><FLD22>66666666666</FLD22></GRID2>"
				+"</GRID1>"
				+"</XML_DGRID_REQ1>";
		
		Message source = MessageFactory.getFactory().getMessage("XML_DGRID_REQ1");
		
		System.out.println(source);
		
		System.out.println(data);
		source.setData(data);
		
		System.out.println(source);
		System.out.println(source.getData());
		
		if(RUN_TRANSFORM) {
			Transformer transformer = engine.getTransformer();
			Message target = transformer.transform("TRANSFORM_XDGRIDTEST_REQ", new Message[] { source });
		      
			System.out.println(target);
	      
			System.out.println("target bytes ["+new String((byte[])target.getData())+"]");
		}
	}
    
}
