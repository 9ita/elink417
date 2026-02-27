package com.eactive.eai.transformer.message.generator;

import com.eactive.eai.transformer.layout.Layout;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.VariableBytesMessage;

public class VariableBytesMessageGenerator implements MessageGenerator {
    public Message createMessage(Layout layout, boolean initialize, boolean useDefault) throws Exception {
    	VariableBytesMessage message = (VariableBytesMessage) layout.getRootItem();
        message = (VariableBytesMessage) message.clone();
        message.createObject();
        return message;
    }
}
