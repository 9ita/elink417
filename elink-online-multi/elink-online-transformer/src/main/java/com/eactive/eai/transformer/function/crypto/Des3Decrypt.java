package com.eactive.eai.transformer.function.crypto;

import java.util.Base64;
import java.util.Stack;

import org.nfunk.jep.ParseException;
import org.nfunk.jep.function.PostfixMathCommand;


public class Des3Decrypt extends PostfixMathCommand {
    public Des3Decrypt() {
        numberOfParameters = -1;
    }

    public void run(Stack inStack) throws ParseException {
        checkStack(inStack);

        Object param = inStack.pop();

        byte[] value = null;

        if (param instanceof String) {
            value = ((String) param).getBytes();
        } else if (param instanceof byte[]) {
            value = (byte[]) param;
        } else if (param instanceof Double) {
        	if (((Double) param).doubleValue() == Math.round(((Double) param).doubleValue())) {
        		value = new Long(Math.round(((Double) param).doubleValue())).toString().getBytes();
        	} else {
                value =((Number) param).toString().getBytes();
        	}
        } else if (param instanceof Number) {
            value = ((Number) param).toString().getBytes();
        } else if (param == null) {
            inStack.push(null);
            return;
        } else {
            throw new ParseException("Function의 파라미터 인수가 byte[] 또는 String이 아닙니다. : " + param);
        }

        try {
        	byte[] keyData = {
        			0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01,
        			0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01,
        			0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01
        		};

        	byte[] decByte = Base64.getDecoder().decode(value);
            inStack.push(new Des3Codec(keyData).decrypt(decByte));
        } catch (Exception e) {
            //throw new ExecutionException(e.getMessage(), parameters, e);
            throw new ParseException(e.getMessage(), e);
        }    	
    }
}