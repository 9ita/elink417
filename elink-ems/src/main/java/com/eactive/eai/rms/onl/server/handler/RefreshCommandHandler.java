package com.eactive.eai.rms.onl.server.handler;//package com.eactive.eai.rms.onl.server.handler;
//
//import org.apache.mina.common.IoSession;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.eactive.eai.rms.onl.server.UdpServerSessionHandler;
//import com.eactive.eai.rms.onl.vo.RefreshCommand;
//
//@Service("refreshCommand")
//public class RefreshCommandHandler implements IMessageHandler {
//
//    @Autowired
//    UdpServerSessionHandler udpServerSessionHandler;
//
//    public Class<RefreshCommand> targetClass() {
//        return RefreshCommand.class;
//    }
//
//    public void messageReceived( Object message)
//            throws Exception {
//
//    }
//
//    public void refresh(RefreshCommand command) {
//        udpServerSessionHandler.executeCommand(command);
//
//    }
//
//}
