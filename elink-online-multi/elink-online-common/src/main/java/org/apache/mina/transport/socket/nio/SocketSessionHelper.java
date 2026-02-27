package org.apache.mina.transport.socket.nio;

import java.net.SocketAddress;

import org.apache.mina.common.IoSession;

public class SocketSessionHelper {
	public static void setProxySourceAddress(IoSession session, SocketAddress address) {
		if (session instanceof SocketSessionImpl) {
            ((SocketSessionImpl) session).setProxySourceAddress(address);
        }
    }
}
