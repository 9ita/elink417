package com.eactive.eai.transformer.message.generator;

import com.eactive.eai.transformer.layout.Layout;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.VariableEbcdicMessage;

public class VariableEbcdicMessageGenerator implements MessageGenerator {
    public Message createMessage(Layout layout, boolean initialize, boolean useDefault) throws Exception {
    	VariableEbcdicMessage message = (VariableEbcdicMessage) layout.getRootItem();
        message = (VariableEbcdicMessage) message.clone();
        message.createObject();
        return message;
    }
}
