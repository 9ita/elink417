//package com.eactive.eai.transformer.message.generator;
//
//import com.eactive.eai.transformer.layout.Layout;
//import com.eactive.eai.transformer.message.HJSONMessage;
//import com.eactive.eai.transformer.message.Message;
//
//public class HJSONMessageGenerator implements MessageGenerator {
//    public Message createMessage(Layout layout, boolean initialize,
//        boolean useDefault) throws Exception {
//    	HJSONMessage message = (HJSONMessage) layout.getRootItem();
//        message = (HJSONMessage) message.clone();
//
//        message.createObject();
//
//        return message;
//    }
//}
