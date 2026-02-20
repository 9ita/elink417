package com.eactive.eai.transformer;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.engine.Transformer;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class LayoutVFieldTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public LayoutVFieldTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(LayoutVFieldTest.class);
    }

    public void setUp() throws Exception {
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        } 
    }

    public void tearDown() throws Exception {
        //
    }
	public void atestVfield() throws Exception {
		System.out.println("testVfield ==============================================================");
		Message target = null;
		byte[] data = null;
		byte[] result = null;
		target = MessageFactory.getFactory().getMessage("EAI_TST003_REQ1");
		System.out.println("set data before="+target);
		data = "KBO0002AAAA1AAAA2BBBB1BBBB20010ABCDEFGHIJ0005543210003AAAA1AAAA2BBBB1BBBB2CCCC1CCCC2".getBytes();
		System.out.println(new String(data));
		target.setData(data);
		System.out.println("set data after="+target);
//		result =(byte[])target.getData();
//		System.out.println("result=["+result.length+"][" + new String(result)+"]");



	} 
	public void atestXml() throws Exception {
		System.out.println("testXml ==============================================================");
		Message target = null;
		
        String reqXML = "<EAI_TST003_REQ2>"
        		+ "<InData>"  // 
        		+ "<reqGroupCoCd>KBO</reqGroupCoCd>"
        		+ "<grid1>"
        		+ "<field1>AAAA1</field1>"
        		+ "<field2>BBBB1</field2>"
        		+ "</grid1>"
        		+ "<grid1>"
        		+ "<field1>AAAA2</field1>"
        		+ "<field2>BBBB2</field2>"
        		+ "</grid1>"
        		+ "<reqCount1>0010</reqCount1>"
        		+ "<reqMsgP1>ABCDEFGHIJ</reqMsgP1>"
        		+ "<reqCount2>0005</reqCount2>"
        		+ "<reqMsgP2>54321</reqMsgP2>"
        		+ "<grid2>"
        		+ "<field1>AAAA1</field1>"
        		+ "<field2>BBBB1</field2>"
        		+ "</grid2>"
        		+ "<grid2>"
        		+ "<field1>AAAA2</field1>"
        		+ "<field2>BBBB2</field2>"
        		+ "</grid2>"        		
        		+ "<grid2>"
        		+ "<field1>AAAA3</field1>"
        		+ "<field2>BBBB3</field2>"
        		+ "</grid2>"        		
        		+ "</InData>"
        		+ "</EAI_TST003_REQ2>";
        
		target = MessageFactory.getFactory().getMessage("EAI_TST003_REQ2");
		System.out.println("before="+target);
		target.setData(reqXML);
		//System.out.println("reqMsgP1="+target.getString("EAI_TST003_REQ2.InData.reqMsgP1"));
		System.out.println("after="+target);
		System.out.println("result=" + (String)target.getData());
		
	} 
	public void atestTransformXmlToFlat() throws Exception {
		System.out.println("testTransformXmlToFlat ==============================================================");
	    Message source = MessageFactory.getFactory().getMessage("EAI_TST003_REQ2");
	    Message target = MessageFactory.getFactory().getMessage("EAI_TST003_REQ1");
	        
	    String reqXML = "<EAI_TST003_REQ2>"
	    		+ "<InData>"  // 
	    		+ "<reqGroupCoCd>KBO</reqGroupCoCd>"
	    		+ "<grid1>"
	    		+ "<field1>AAAA1</field1>"
	    		+ "<field2>BBBB1</field2>"
	    		+ "</grid1>"
	    		+ "<grid1>"
	    		+ "<field1>AAAA2</field1>"
	    		+ "<field2>BBBB2</field2>"
	    		+ "</grid1>"
	    		+ "<reqCount1>0010</reqCount1>"
	    		+ "<reqMsgP1>ABCDEFGHIJ</reqMsgP1>"
	    		+ "<reqCount2>0005</reqCount2>"
	    		+ "<reqMsgP2>54321</reqMsgP2>"
	    		+ "<grid2>"
	    		+ "<field1>AAAA1</field1>"
	    		+ "<field2>BBBB1</field2>"
	    		+ "</grid2>"
	    		+ "<grid2>"
	    		+ "<field1>AAAA2</field1>"
	    		+ "<field2>BBBB2</field2>"
	    		+ "</grid2>"        		
	    		+ "<grid2>"
	    		+ "<field1>AAAA3</field1>"
	    		+ "<field2>BBBB3</field2>"
	    		+ "</grid2>"        		
	    		+ "</InData>"
	    		+ "</EAI_TST003_REQ2>";
	    System.out.println(reqXML);    
	    source.setData(reqXML);
	    System.out.println(source);
        Transformer transformer = engine.getTransformer();
        transformer.transform("TRANSFORM_EAI_TST003_REQ", target, new Message[] { source });
        System.out.println(target);
        System.out.println(new String((byte[])target.getData()));
		
	} 
	public void atestTransformFlatToXml() throws Exception {
		System.out.println("testTransformFlatToXml ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("EAI_TST003_REQ1");
	    Message target = MessageFactory.getFactory().getMessage("EAI_TST003_REQ2");
	        
        byte[] data = "KBO0002AAAA1AAAA2BBBB1BBBB20010ABCDEFGHIJ0005543210003AAAA1AAAA2BBBB1BBBB2CCCC1CCCC2".getBytes();
	        
	    source.setData(data);
        Transformer transformer = engine.getTransformer();
        transformer.transform("TRANSFORM_EAI_TST003_RES", target, new Message[] { source });
        System.out.println(target);
        System.out.println("result=" + (String)target.getData());
	} 
	public void atestTransformFlatToJson() throws Exception {
		System.out.println("testTransformFlatToJson ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("SAD_BFF71K44RR_REQ1");
		Message target = MessageFactory.getFactory().getMessage("BFF_BFF71K44RR_REQ2");
		
		byte[] data = "0000006144SUkqACYPAAApkSRdF0R8joui6OIj5HyOi6LouiOjiLouiPl0XRHRdF0XRdE6LouiOi6Lo4v/////////////////////////////////KYCwn//////////////////////ncBDeT5JWSrIFk+RmRJlWDz8GUn//////////////////////////4RzneEEVeHOnwwuRmHna5bhF8L////////////////////////////44QXjwi+Ed+P8Qwjv////////////////////////////8IIqwhmLkhmmXLPeGFnBcuRo8oFzUKezPyRj///////////////////////////////4ZCXCCI1hHmekPDPeEF+EeZ7DPYfCPM9kPofj2F/////////////////////////////////nYfDL/H8Lklcf4X8c9UML///////////////////////////////+EGdJnGf57OE//8+kI8/////////////////////////////////nY/4Z1c3//hnL/4f/+Eezte/////////////////////////////////4YWGdWEGRaBhB/hnGcMKEXIIMIMMi9DCL4QQZ2u/IwJ///////////////////////////////iIiIiIiIiIiIiIiIxj//////////////////////4///////////////////////////////////////////////////////////////////iIiIiIiIiIiIiIiIiIiIiI/ABABA//////gAgAj/////+ACACP/////4AIAI///LISASwUQg//8hls4t//////////gAgAgsioGWWcWDL///////////////5XGmW8z+Vxmmn8IO/9r//+ZBZ+Vm/hEGjLhBnZAK/+/1IkGn/6/T///f//6/1//8fwyHciuRRwTX8yJckL8RESpi/wmED/O1C/6/SZ2MIjDf+t/qn/9Y0//gAgAgLIqBlmSoRmKZhnJIFO6xlOMrIyDGZKoZf60/X//bdf+/XX/vWiKO///yPKtvr/+nSb//3+ld///0m9f//hJh/f//Sb6/+pHLwkw/T/6H6TD7X+ZAgaXgkwytAyf9fSDD7/15GwXYPT/tfCb0RX/2C7p+r/smBeEDj3/H2mgr/+mWVI7NWU9Tf9p2mkGEGk3/ERH1b/+lf8yWg2vSYf9P0m/9+k3//CTf/9J//6v/K4EL8IP//aa//tNf8gYyVC+0P/CFktBZH/pp///gAgAgLIqBllcCFKQFolYFh34zJVDL+1/8X/8g40v+I////////+/9pr4j////////////////////wAQAQCyKgZZZxYMv///////////8f/tR//+ACACA//////gAgAj/////+ACACP/////y3E42yhEPL8AEAEAtxIy5mYGPdnZRfzsbkzsIFlvoDHr52MDPT/XIxp/5GHOwwf8lwLp/3/1TRFo7/6/6BB5bjBf//gqe18dfcmNf/yQf/+C/Xp8Nar//tr/a/TkDAYr+ah66ewv/II/RJw9rYP+uk8kJk59vmAa/wrB0//Tzz0E3rwv8lpwVg8mAa/7VegQfWg//6eQyu0Rv8f2CBr6w/PgY/pp2qT+n+IsIdf9kcIuJrBfhr+Pwg7X7/oO0PkmP9EWbj+wvPA0IIP/H0zYNEIP/+0H/////9VDC//EWO1W+1F2vagAgAi3K8jWdlJnYgGIi0Mf/////gAgAgP/5XSgO4Wn/aj///ABABP/////4AIAI/////+W4uZGiLQNnLetFCXLKpHwAQAQt9CPkbGdDKCLKFDKsyQf/vtf/6v11/8f9/4fp/4d6/9dB/7vT/JfrwRCDg7/14SbT8hR8EnhJhp+K09IN3/T2nT/oijvhB0++EmHsIGgRCOHwwqV8Rp+LtP0/GnyyiQNdNct04GKa7oNewwQ6hhD8dx/13Jy2RbIs0Tny3FRehoU+W4wDF/9cfH/6//+SA2fC+ZhMhlHF8Q/9//1tXd2oiIwAQAT/////+ACACP/lcyA7jhB0/4YUf//8AEAE//////gAgAj/////+ACACJb6BsOAweMsoKGw4DBm6apnYEKamQxSJCEHHQU+DBMCmsZrFOjtNProNNBpqEGqDTCaa//CDBQmEGoTsJhBoMF/166ar6drvXetNU21S0wmg+vluXHI68l3k/s/vRJIpL8n9Ep8rhjkaf/SbJzVsX66vbrND//0/TuuqvX///9/1Sqm0m///6+vomPpL/v////6Wv/tpf/kF5///y4uv7DCXyGD/fv+lXoNKtvivv//054ESS4tT4J9q19///09e6T/V/r///qvIl/+NB//kWr/9JILhNr+6fyNP9f97pfCemvdEsf///1FJL3UbwyKPSf//6/pIQfdPgwnp///6+lDf/Fdv//v76X69VX//7/126q1///IZ8IEbIr2qCq1V0krX5AjyDDNR3baW6SkmelV/193/YripBipRrGZhiP//+67VNJNf/emtr2tra3+IiGmg14YWGgwgwsRGwthU7VMJpqoiIiIiIj8AEAE//////gAgAj/yulgdxKdP31H///gAgAg//////gAgAj/////8t6gYOjIbOjLKNAudGdDJBwAQAQt9QzlAyQRORZQMCCgZDIoPp2p3UiComERVEFRK0S+QiIhLaandSJeJQiozs1ynyoRML/nZw5QDk4cJkCDkuycORoOSApDDk5dtqdoClAcgYc6BycKRIOfDnQKE/2ktqummqpr76aaapqmmnrbpB6DUINbQaDUJ62knahU1TT8jL3VEWNIjisjjycUR3RHFEsfIoi2kiOGiUUSxyWURw0R3kraI4a9O6ptE60G9JtaDdN02lfVvpO0G1bSGm0g006Tr7Dawg3VNrCDeLpN0HoOZl/UJsW4TpJB4Qi8Jv/FL6T663TpX/2xW7/VWvuvkh9V6617r1/8mPfb/0utbXpbr9a+FSr//V6X/S3S6f+7X/r8mPS/7S7Xar7S//0TfkF6KH/IQ/k3q6Wv+w0uQYordfYa5gvzBBL0vf1ug/SX61+9tfr/SbSwn+mkl///h/5mF9coCnwTf2K/b61PB2KiH5wEiGThPS/9/e6Wg/S6X29r1/6tq/u/0vS6ft+lr6XDv4ZcRPpVCfqmg/1uH/5HWL/NZ+v/4f9jT5HWO/S1kvf8j+36X00/9a2vSzWLXuiNw/tb6aRG4e/vVkMfpf0Rjv2/Sx9LBx1DIo9Agf9EY/1FAgem/GnDv/9J9f///69/T2G+lv/+3ekvXv/0JEL1iD/H7/p/S2//39CD8jo6d//9P/p/RGeErvSr//u+H0m0r/b7/2//6vbdJL/1fp0v1q3ele03td6Vpf9P6VpNpMPtJfa/q7ankraRrO1NZq2klr6Vpdqlfauk3nElaRTn14V2kg0rCXaWfYSsJGcsNfV1YbaSm3YVtK0rVBhW1f0+7FRsexWhTGhx7vW7GhDjjjio2PhoNBpppqmtraaoMLaaDTCYVKGE001ChLEREWqadrpqmmhERENbTTTVO8NBhBhYaoMIMIMIMJ2EGgwgwgwgwgwgwqiItCHERERERERGoiPwAQAQ//////gAgAj/yulAdwtP+1H///wAQAT///+W5XS3E7OgY+E/osMOW9V6Tf+EH/rf9//1/tf9pfwxUAEAEC3qjrHIhgx/Zpr2Fp/Hv//NlNf9ohW0Ffngaf5Gj/jv9mB+axMfkMGMhf4RKgcfQIG/0/0m///X7aX2RbV9io5qC2hj//ABABD/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI//////gAgAj////+V0sDuJTp+1agAgAg////+WyluWySA3oOWyFg1QiB4aTcLCdELVggg8AEAEAtkoCFIDkaAvCQeS00CDa9JtLoIG0uk2C9BNpdJsJdK/lsLYbTYJdJ0ukwwS6ITiD2g4RFddNimP8kO6hJeIopwXaS9BNgl9AgbSX02F+gQY15JWkQfGl9UCDa+0giETh1y1iZkbIlRdIJtL50FyKP1CCD/VO08pz0kE2vJsB5UouiRHaeLKUAYMzM3hB51Bf0+kF/QYQg1O0Saad6eh/6Spf01/9PkCB/6qVALpctxQDHv/+v/6SkQGe04TPhozMMvyNkawe//keev/UECiQbtwP9R1v5Hp/oN5GL76UIguKv/nA2YX//68Jm6NfWGg4tYav////VPT0lTklNy3KIoyXPOiJHVcnn/sF7+/vWSeyBgmnpprpp1ZEj3/4+6/0+kthqH/95qFkQC1//cMF/wg/SwyGYMtwAQAQtxczRkYRIMkGaGdRDQITBmtn2YMuZZRYZ0I8Gc2FNgQcGaiLmbBCgQuIRQZqMwZwynM2GcjCKwf/6CD/6///kh4JMH6+GQb6K/X+n/3/I+2wq/0m+kF0QwY36/eiKO/+OPeg1oQfhJvQ/DB/v9+CB5MS//5IWh8JvXsjAdeEUPTT9Knr//kY2l6fr2DrhCJCafv7//6H4IGuvBteneaAYtf/a/IYGGQIdbTXrmYHgo+unr/ybyyhQ/1ZqliPXp909Yr/r9exEMLr14ybvw1X9/HtDX68tyhmbSb3a///I0MiAy/9/aq3kYYv3///XkTD/wk35CBs4/3yGGV/7X+m/C/6taTmoNn+Gv4Sf1/yyiQaQ+yKeYDT2va/0/319+P7Xj/aa/wyhzkeuF+1/LcaBpEc8DRJ68R/76x/oPQf/vcPD//7/8fx/7XC9///44xjXX///aDTX/6fER/9OL/9of/iP/////IwD//hP/6/06/6/bkzLX42OACACLYJSImREAXPAyGYKPvdfeoXw8iiSr5KDEZm4V7ngZf+n/69rj4/+fyWf9C/6+TIIIftfp8fp+eBl9669h4Ltdt0sfEV8Na6+Nrj/1H/wAQAQ//////gAgAj/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI//////gAgAj/////+ACACP/////4AIAI/////+ACACARAP4ABAABAAAAAgAAAAABAwABAAAAwAYAAAEBAwABAAAA9AgAAAIBAwABAAAAAQAAAAMBAwABAAAABAAAAAYBAwABAAAAAAAAABEBBAA+AAAA+A8AABIBAwABAAAAAQAAABUBAwABAAAAAQAAABYBAwABAAAAJQAAABcBBAA+AAAA8BAAABoBBQABAAAA6BEAABsBBQABAAAA8BEAABwBAwABAAAAAQAAAB0BAgAHAAAA+BEAACgBAwABAAAAAgAAACkBAwACAAAAAQABAAAAAAAIAAAAUgIAAFoCAABiAgAAagIAAIQCAAD0AgAAwwMAAP0DAAAXBAAAHwQAACcEAAA3BAAAFAUAACkFAAA4BQAAQAUAAFcFAAD8BQAABAYAABUGAAAdBgAAJQYAAJIHAACaBwAAqgcAALIHAADKBwAAoQoAAKkKAAC4CgAA3goAACcLAAAvCwAANwsAAD8LAABHCwAATwsAAFcLAABfCwAAZwsAAG8LAAB3CwAAfwsAAIcLAACPCwAAlwsAAJ8LAACvCwAAzwsAAAoNAACFDgAA1g4AAN4OAADmDgAA7g4AAPYOAAD+DgAABg8AAA4PAAAWDwAAHg8AAEoCAAAIAAAACAAAAAgAAAAaAAAAcAAAAM8AAAA6AAAAGgAAAAgAAAAIAAAAEAAAAN0AAAAVAAAADwAAAAgAAAAXAAAApQAAAAgAAAARAAAACAAAAAgAAABtAQAACAAAABAAAAAIAAAAGAAAANcCAAAIAAAADwAAACYAAABJAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAAEAAAACAAAAA7AQAAewEAAFEAAAAIAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAACAAAAAgAAAAIAAAAAACAGQAAIAAAAIAYAAAgAFBhZ2UgMQA=20200313154000".getBytes();
		
		source.setData(data);
		Transformer transformer = engine.getTransformer();
		transformer.transform("TRANSFORM_SAD_BFF71K44RRSAD_REQ", target, new Message[] { source });
		System.out.println(target);
		System.out.println("result=" + (String)target.getData());
	} 
	public void atestTransformFlatToXml2() throws Exception {
		System.out.println("testTransformFlatToXml ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("KMB_EMC0210501100R01_RES1");
        byte[] data = "0243HDRIDV0040210501110C000011202004091625400006957                004IDV000695702018204271559512�̼���                                                                        201604091801081298510000000000049840T002075   08700                     ".getBytes();
	    source.setData(data);
	    System.out.println(source);
	    System.out.println("-----------------------------------------------------------------");
        Transformer transformer = engine.getTransformer();
        Message target = transformer.transform("TRANSFORM_KMB_EMC0210501100KMB_RES", new Message[] { source });
        System.out.println(target);
        System.out.println("result=" + (String)target.getData());
	} 
	public void testTransformVFlatToJson() throws Exception {
		System.out.println("testTransformFlatToJson ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("TST_VFIELD_REQ");
		Message target = MessageFactory.getFactory().getMessage("TST_UJSONVFIELD_REQ");
		
		byte[] data = "0010ABCDEFGHIJ0011A0123456789".getBytes();
		
		source.setData(data);
		System.out.println(source);
		Transformer transformer = engine.getTransformer();
		transformer.transform("TRANSFORM_TST_VFIELD2UJSON_REQ", target, new Message[] { source });
		System.out.println(target);
		System.out.println("result=" + (String)target.getData());
	} 
	public void testTransformUJsonToVField() throws Exception {
		System.out.println("testTransformFlatToJson ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("TST_UJSONVFIELD_REQ");
		Message target = MessageFactory.getFactory().getMessage("TST_VFIELD_REQ");
		
		String data = "{\"TST_UJSONVFIELD_REQ\" : { \"reqCount1\":\"0010\",\"reqMsgP1\":\"ABCDEFGHIJ\",\"reqCount2\":\"0011\",\"reqMsgP2\":\"A1234567890\"}}";
		
		source.setData(data);
		System.out.println(source);
		Transformer transformer = engine.getTransformer();
		transformer.transform("TRANSFORM_TST_UJSON2VFIELD_REQ", target, new Message[] { source });
		System.out.println(target);
		System.out.println("result=" + new String((byte[])target.getData()));
	} 
	public void testTransformVFlatToJson2() throws Exception {
		System.out.println("testTransformFlatToJson ==============================================================");
		Message source = MessageFactory.getFactory().getMessage("XYZ_OTST0000000X_REQ");
		String d = StringUtils.leftPad("", 159);
		d = d + "00010ABCDEFGHIJ";
		byte[] data = d.getBytes();
		
		source.setData(data);
		System.out.println(source);
	} 
	

    
}
