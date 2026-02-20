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


public class TransformMediaTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public TransformMediaTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(TransformMediaTest.class);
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

    
    public void atestS01() throws Exception {
		System.out.println("EAI_ASCTERCOMM_REQ1 ==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222233333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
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
    
    public void atestS02() throws Exception {
		System.out.println("EAI_ASCATMCOMM_REQ1 ==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222233333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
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
    
    public void atestS03() throws Exception {
		System.out.println("EAI_ASCINBCOMM_REQ1 ==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222233333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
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
    
    public void atestS03A6() throws Exception {
		System.out.println("EAI_ASCINBCOMM_REQ1 ==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222233333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_ASCINOCOMM_REQ1");
		source.setData(data.getBytes());
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_AEINOCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    
    public void atestS04() throws Exception {
		System.out.println("EAI_ASCIVRCOMM_REQ1 ==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222233333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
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
    
    
    public void atestS0107() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111122222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222223333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCTERISCCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EATERISCCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    
    public void atestS0207() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111122222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222223333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCATMISCCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EAATMISCCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    
    public void testS0307() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111122222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222223333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCINBISCCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EAINBISCCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    
    public void testS03A607() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111122222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222223333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCINOISCCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EAINOISCCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
    public void atestS0407() throws Exception {
		System.out.println("==============================================================");

		// ----------------------------------------------------------------------
		// source message 생성
		// ----------------------------------------------------------------------
		String data = "111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111122222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222222223333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333333";
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		
		Message source = MessageFactory.getFactory().getMessage("EAI_EBCIVRISCCOMM_REQ1");
		source.setData(IConv.asciiToEBCDIC(data));
		System.out.println(source);

		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_EAI_EAIVRISCCOMM_REQ", new Message[] { source });
		
		System.out.println(target.toString());
		System.out.println("[" + target.getData() + "]");
		stopWatch.stop();
		System.out.println("    elapsed       : " + stopWatch.toString());
	}
}
