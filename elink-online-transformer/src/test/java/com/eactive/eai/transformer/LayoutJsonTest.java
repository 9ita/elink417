package com.eactive.eai.transformer;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class LayoutJsonTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public LayoutJsonTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(LayoutJsonTest.class);
    }

    public void setUp() throws Exception {
        // ��ȯ �ʱ�ȭ
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        } 
    }

    public void tearDown() throws Exception {
        //
    }
	public void testFindItemTest() throws Exception {
		System.out.println("JSON int Test ==============================================================");
      //----------------------------------------------------------------------
      // source message ����
      //----------------------------------------------------------------------
		// ����
//		String data ="{\"BFE_KFK124F440_REQ1\":{\"InData\":{\"�Ƿ��μ���\":\"1\",\"��ݰ��¹�ȣ\":\"1\",\"��ݰ��¸޸��Է¿���\":0,\"��Ÿ������\":\"\",\"�Աݰ��¹�ȣ\":\"1\",\"����\":\"\",\"��ݰ��¸޸�\":\"\",\"�۱����Է¼����θ�\":\"\",\"�����¿���\":\"\",\"CMS�ڵ�3\":\"\",\"CMS�ڵ�2\":\"\",\"CMS�ڵ�1\":\"\",\"��ü�ݾ�\":\"1\",\"��й�ȣ\":\"1\"}}}";
		// ���� parseInt
//	String data ="{\"BFE_KFK124F440_REQ1\":{\"InData\":{\"�Ƿ��μ���\":\"1\",\"��ݰ��¹�ȣ\":\"1\",\"��ݰ��¸޸��Է¿���\":\"\",\"��Ÿ������\":\"\",\"�Աݰ��¹�ȣ\":\"1\",\"����\":\"\",\"��ݰ��¸޸�\":\"\",\"�۱����Է¼����θ�\":\"\",\"�����¿���\":\"\",\"CMS�ڵ�3\":\"\",\"CMS�ڵ�2\":\"\",\"CMS�ڵ�1\":\"\",\"��ü�ݾ�\":\"1\",\"��й�ȣ\":\"1\"}}}";
		
		// null ����
//		String data ="{\"BFE_KFK124F440_REQ1\":{\"InData\":{\"�Ƿ��μ���\":\"1\",\"��ݰ��¹�ȣ\":\"1\",\"��ݰ��¸޸��Է¿���\":null,\"��Ÿ������\":\"\",\"�Աݰ��¹�ȣ\":\"1\",\"����\":\"\",\"��ݰ��¸޸�\":\"\",\"�۱����Է¼����θ�\":\"\",\"�����¿���\":\"\",\"CMS�ڵ�3\":\"\",\"CMS�ڵ�2\":\"\",\"CMS�ڵ�1\":\"\",\"��ü�ݾ�\":\"1\",\"��й�ȣ\":\"1\"}}}";
		
		// ������ ���� ����
//		String data ="{\"BFE_KFK124F440_REQ1\":{\"InData\":{\"�Ƿ��μ���\":\"1\",\"��ݰ��¹�ȣ\":\"1\",\"��ݰ��¸޸��Է¿���\":\"1\",\"��Ÿ������\":\"\",\"�Աݰ��¹�ȣ\":\"1\",\"����\":\"\",\"��ݰ��¸޸�\":\"\",\"�۱����Է¼����θ�\":\"\",\"�����¿���\":\"\",\"CMS�ڵ�3\":\"\",\"CMS�ڵ�2\":\"\",\"CMS�ڵ�1\":\"\",\"��ü�ݾ�\":\"1\",\"��й�ȣ\":\"1\"}}}";
		
		// �׸��� ���� ��� : ��ü�ݾ� ����
		String data ="{\"BFE_KFK124F440_REQ1\":{\"InData\":{\"�Ƿ��μ���\":\"1\",\"��ݰ��¹�ȣ\":\"1\",\"��ݰ��¸޸��Է¿���\":\"1\",\"��Ÿ������\":\"\",\"�Աݰ��¹�ȣ\":\"1\",\"����\":\"\",\"��ݰ��¸޸�\":\"\",\"�۱����Է¼����θ�\":\"\",\"�����¿���\":\"\",\"CMS�ڵ�3\":\"\",\"CMS�ڵ�2\":\"\",\"CMS�ڵ�1\":\"\",\"��й�ȣ\":\"1\"}}}";
		
      Message source = MessageFactory.getFactory().getMessage("BFE_KFK124F440_REQ1");
      System.out.println("data=\n" +data);
      source.setData(data);
      System.out.println(source);
      System.out.println(source.getData());
      //----------------------------------------------------------------------
      // ��ȯ ��� 1
      //----------------------------------------------------------------------
//      Transformer transformer = engine.getTransformer();
//      Message target = transformer.transform("TRANSFORM_BFE_KFK124F440BFE_REQ", new Message[] { source });

//      System.out.println(target);
//      System.out.println(target.toString());
		

	} 
    
}
