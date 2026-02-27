package com.eactive.eai.transformer;

import org.apache.commons.lang3.time.StopWatch;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.engine.Transformer;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;
import com.eactive.eai.transformer.util.IConv;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class TransformInDataCommonTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public TransformInDataCommonTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(TransformInDataCommonTest.class);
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
    
	public void atestTERCOMM() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 320 -> 400
		String data = "12345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_ASCTERCOMM_REQ1");
		source.setData(data.getBytes());
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_AETERCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    
	public void atestATMCOMM() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 300 -> 400
		String data = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_ASCATMCOMM_REQ1");
		source.setData(data.getBytes());
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_AEATMCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
	
	public void atestINBCOMM() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 400 -> 400
		String data = "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_ASCINBCOMM_REQ1");
		source.setData(data.getBytes());
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_AEINBCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
	
	public void atestIVRCOMM() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 150 -> 400
		String data = "123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_ASCIVRCOMM_REQ1");
		source.setData(data.getBytes());
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_AEIVRCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
	
	
	public void atestTERCOMM07() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 320 -> 400
		String data = "12345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCTERCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EATERCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
	
	public void atestATMCOMM07() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 400 -> 300
		String data = "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCATMCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EAATMCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
	
	public void testEbcdicDefault() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		// 400 -> 300
		String data = "";
		
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		Message source = MessageFactory.getFactory().getMessage("KEC_KEC0109019_RES1"); //EAI_EBCINBCOMM_REQ1
		System.out.println(source);

//		Transformer transformer = engine.getTransformer();
//		Message target = transformer.transform("TRANSFORM_EAI_EAATMCOMM_REQ", new Message[] { source });
//		
//		System.out.println(target.toString());
//		System.out.println("[" + target.getData() + "]");
//		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
}
