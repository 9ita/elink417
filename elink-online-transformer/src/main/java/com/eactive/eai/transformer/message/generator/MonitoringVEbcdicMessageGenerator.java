package com.eactive.eai.transformer.message.generator;

import com.eactive.eai.transformer.layout.Layout;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MonitoringVEbcdicMessage;

/**
 * MonitoringVEbcdicMessage 에 대한 생성
 */
public class MonitoringVEbcdicMessageGenerator implements MessageGenerator {
    public Message createMessage(Layout layout, boolean initialize, boolean useDefault) throws Exception {
    	MonitoringVEbcdicMessage message = (MonitoringVEbcdicMessage) layout.getRootItem();
        message = (MonitoringVEbcdicMessage) message.clone();
        message.createObject();
        return message;
    }
}
