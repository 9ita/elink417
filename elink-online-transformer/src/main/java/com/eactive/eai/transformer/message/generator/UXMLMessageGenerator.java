//package com.eactive.eai.transformer.message.generator;
//
//import com.eactive.eai.transformer.layout.Layout;
//import com.eactive.eai.transformer.message.Message;
//import com.eactive.eai.transformer.message.UXMLMessage;
//
//public class UXMLMessageGenerator implements MessageGenerator {
//    public Message createMessage(Layout layout, boolean initialize,
//        boolean useDefault) throws Exception {
//        UXMLMessage message = (UXMLMessage) layout.getRootItem();
//        message = (UXMLMessage) message.clone();
//        message.createObject();
//        return message;
//    }
//}
