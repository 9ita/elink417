package com.eactive.eai.transformer;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class TransformJsonPassTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public TransformJsonPassTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(TransformJsonPassTest.class);
    }

    public void setUp() throws Exception {
    	AllTests.setParams();
        // 변환 초기화
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        }
    }

    public void tearDown() throws Exception {
        //
    }
    
    public void testNotSetNumber() throws Exception {
  		System.out.println("NotSetNumber ==============================================================");
        //logger.debug("Transform08900001Test | testTransform()");

        //----------------------------------------------------------------------
        // source message 생성
        //----------------------------------------------------------------------
    	String data ="";
//    	data = "{ \"EAI_UJSON2DEPTH_REQ1\": {"
//        + " \"abc\": \"cba\", "
//        + " \"grid1\": [ "
//        + "	{ \"data1\": \"1row\" , \"grid2\" : [ {\"data3\" : \"13\"},{\"data4\" : \"14\"} ]   } "
//        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"23\"} ]   } "
//        + "	] "
//        + " } "
//        + "}";
    	data = "{ \"EAI_UJSON2DEPTH_REQ1\": {"
    	        + " \"abc\": \"cba\", "
    	        + " \"grid1\": [ "
    	        + "	{ \"data1\": \"1row\" , \"grid2\" : [ {\"data3\" : \"13\", \"data4\" : \"14\"},{ \"data3\" : \"13\", \"data4\" : \"14\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"23\", \"data4\" : \"24\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"33\" },{ \"data4\" : \"34\"},{ \"data3\" : \"35\", \"data4\" : \"36\"} ]   } "
    	        + "	] "
    	        + " } "
    	        + "}";
//    	data = "{ \"EAI_UJSON2DEPTH2_REQ1\": {"
//    	        + " \"abc\": \"cba\", "
//    	        + " \"grid1\": [ "
//    	        + "	{ \"data1\": \"1row\", \"grid_length\": 2, \"grid2\" : [ {\"data3\" : \"13\", \"data4\" : \"14\"},{ \"data3\" : \"13\", \"data4\" : \"14\"} ]   } "
//    	        + "	,{ \"data1\": \"2row\", \"grid_length\": 1, \"grid2\" : [{ \"data3\" : \"23\", \"data4\" : \"24\"} ]   } "
//    	        + "	] "
//    	        + " } "
//    	        + "}";
    	System.out.println(data);
    	Message source = MessageFactory.getFactory().getMessage("EAI_UJSON2DEPTH_REQ1");
//    	Message source = MessageFactory.getFactory().getMessage("EAI_UJSON2DEPTH2_REQ1");
        source.setData(data.getBytes());

        System.out.println("source="+source);
        System.out.println("getData="+source.getData());
        

//        //----------------------------------------------------------------------
//        // 변환 방식 1
//        //----------------------------------------------------------------------
//        Transformer transformer = engine.getTransformer();
//        Message target = transformer.transform("TRANSFORM_EAI_TSTASC2JSON_REQ", new Message[] { source });
//
//        System.out.println(target.toString());
//        System.out.println(target.getData());
//        
    }
    public void testNotSetNumber2() throws Exception {
  		System.out.println("NotSetNumber ==============================================================");
        //logger.debug("Transform08900001Test | testTransform()");

        //----------------------------------------------------------------------
        // source message 생성
        //----------------------------------------------------------------------
    	String data ="";
    	data = "{ \"EAI_UJSON2DEPTHEXT_REQ1\": {"
    	        + " \"abc\": \"cba\", "
    	        + " \"grid1\": [ "
    	        + "	{ \"data1\": \"1row\" , \"grid2\" : [ {\"data3\" : \"13\", \"data4\" : \"14\"},{ \"data3\" : \"13\", \"data4\" : \"14\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"23\", \"data4\" : \"24\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"33\" },{ \"data4\" : \"34\"},{ \"data3\" : \"35\", \"data4\" : \"36\"} ]   } "
    	        + "	] "
    	        + " \"grid9\": [ "
    	        + "	{ \"data1\": \"1row\" , \"grid2\" : [ {\"data3\" : \"13000\", \"data4\" : \"14000\"},{ \"data3\" : \"13000\", \"data4\" : \"14000\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"23000\", \"data4\" : \"24000\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"33000\" },{ \"data4\" : \"34000\"},{ \"data3\" : \"35000\", \"data4\" : \"36000\"} ]   } "
    	        + "	] "
    	        + "	, \"abcd\" : \"123\" "
    	        + " \"grid3\": [ "
    	        //+ "	{ \"data1\": \"1row\" , \"grid4\" : [ { \"data6\" : \"00014\"},{ \"data5\" : \"00013\"} ]   } "
    	        //+ "	,"
    	        + "{ \"data1\": \"2row\" , \"grid4\" : [{ \"data5\" : \"00023\", \"data6\" : \"00024\"} ]   } "
    	        + "	,{ \"data1\": \"2row\" , \"grid4\" : [{ \"data5\" : \"00033\" },{ \"data6\" : \"00034\"},{ \"data5\" : \"00035\", \"data6\" : \"00036\"} ]   } "
    	        + "	] "    	        
    	        + " } "
    	        + "}";
    	System.out.println(data);
    	Message source = MessageFactory.getFactory().getMessage("EAI_UJSON2DEPTHEXT_REQ1");
        source.setData(data.getBytes());

        System.out.println("source="+source);
        System.out.println("getData="+source.getData());
        

//        //----------------------------------------------------------------------
//        // 변환 방식 1
//        //----------------------------------------------------------------------
//        Transformer transformer = engine.getTransformer();
//        Message target = transformer.transform("TRANSFORM_EAI_TSTASC2JSON_REQ", new Message[] { source });
//
//        System.out.println(target.toString());
//        System.out.println(target.getData());
//        
    }
    public void testNotSetNumber3() throws Exception {
    	System.out.println("NotSetNumber ==============================================================");
    	//logger.debug("Transform08900001Test | testTransform()");
    	
    	//----------------------------------------------------------------------
    	// source message 생성
    	//----------------------------------------------------------------------
    	String data ="";
    	data = "{ \"EAI_UJSON2DEPTHEXT2_REQ1\": {"
    			+ " \"abc\": \"cba\", "
    			+ " \"grid1\": [ "
    			+ " \"1\",\"2\",\"3\" "
    			+ "	] "
    			+ " \"grid9\": [ "
    			+ "	{ \"data1\": \"1row\" , \"grid2\" : [ {\"data3\" : \"13000\", \"data4\" : \"14000\"},{ \"data3\" : \"13000\", \"data4\" : \"14000\"} ]   } "
    			+ "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"23000\", \"data4\" : \"24000\"} ]   } "
    			+ "	,{ \"data1\": \"2row\" , \"grid2\" : [{ \"data3\" : \"33000\" },{ \"data4\" : \"34000\"},{ \"data3\" : \"35000\", \"data4\" : \"36000\"} ]   } "
    			+ "	] "
    			+ "	, \"abcd\" : \"123\" "
    			+ " \"grid3\": [ "
    			//+ "	{ \"data1\": \"1row\" , \"grid4\" : [ { \"data6\" : \"00014\"},{ \"data5\" : \"00013\"} ]   } "
    			//+ "	,"
    			+ "{ \"data1\": \"2row\" , \"grid4\" : [ ]   } "
    			+ "	,{ \"data1\": \"2row\" , \"grid4\" : [{ \"data5\" : \"00033\" },{ \"data6\" : \"00034\"},{ \"data5\" : \"00035\", \"data6\" : \"00036\"} ]   } "
    			+ "	] "    	        
    			+ " } "
    			+ "}";
    	System.out.println(data);
    	Message source = MessageFactory.getFactory().getMessage("EAI_UJSON2DEPTHEXT2_REQ1");
    	source.setData(data.getBytes());
    	
    	System.out.println("source="+source);
    	System.out.println("getData="+source.getData());
    	
    	
//        //----------------------------------------------------------------------
//        // 변환 방식 1
//        //----------------------------------------------------------------------
//        Transformer transformer = engine.getTransformer();
//        Message target = transformer.transform("TRANSFORM_EAI_TSTASC2JSON_REQ", new Message[] { source });
//
//        System.out.println(target.toString());
//        System.out.println(target.getData());
//        
    }
    
}
