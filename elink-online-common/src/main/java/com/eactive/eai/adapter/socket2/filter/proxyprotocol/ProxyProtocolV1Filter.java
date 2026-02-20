package com.eactive.eai.adapter.socket2.filter.proxyprotocol;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.apache.mina.common.ByteBuffer;
import org.apache.mina.common.IoFilterAdapter;
import org.apache.mina.common.IoSession;
import org.apache.mina.transport.socket.nio.SocketSessionHelper;

import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.common.util.Logger;

public class ProxyProtocolV1Filter extends IoFilterAdapter {
	private final ConcurrentMap<IoSession, Boolean> sessionOpenedMap = new ConcurrentHashMap<>();

	final protected Logger logger;
    final protected Logger errLogger;

    protected SocketAdapterContext context;
	protected ISocketAdapter adapter;
	
	public ProxyProtocolV1Filter(ISocketAdapter adapter) {
		this.adapter = adapter;
		this.context = adapter.getContext();

	    logger    = SocketLoggerManager.getInstance().getLogger(context.getAdapterGroupName());
	    errLogger = SocketLoggerManager.getInstance().getErrLogger();
	}
    
    @Override
    public void sessionOpened(NextFilter nextFilter, IoSession session) throws Exception {
        sessionOpenedMap.put(session, Boolean.FALSE); // Mark session as not fully opened
        // Do not call nextFilter.sessionOpened(nextFilter, session) here to hold the event
    }
    
    @Override
    public void messageReceived(NextFilter nextFilter, IoSession session, Object message) throws Exception {
    	boolean sessionOpened = false;
    	logger.debug(context.getAdapterName() + " (" + session + ") | <RECV> " + message);
    	
        if (message instanceof ByteBuffer) {
            ByteBuffer buffer = (ByteBuffer) message;
            buffer.mark();

            byte[] headerBytes = new byte[Math.min(buffer.remaining(), 107)]; // Limit header size to avoid excessive reads
            buffer.get(headerBytes);
            String proxyHeader = new String(headerBytes);
            logger.debug("proxyHeader: " + proxyHeader);
            
            if (proxyHeader.startsWith("PROXY TCP4") || proxyHeader.startsWith("PROXY TCP6")) {
                String[] parts = proxyHeader.split(" ");
                if (parts.length >= 6) {
                    String sourceAddress = parts[2];
                    int sourcePort = Integer.parseInt(parts[4]);

                    InetSocketAddress proxySourceAddress = new InetSocketAddress(sourceAddress, sourcePort);

                    SocketSessionHelper.setProxySourceAddress(session, proxySourceAddress);
                    logger.debug(context.getAdapterName() + " (" + session + ") | <RECV> " + message);
                    
                    // Calculate the header length and adjust buffer position
                    int headerLength = proxyHeader.indexOf("\r\n") + 2;
                    buffer.position(buffer.position() - headerBytes.length + headerLength);

                    // Create a new buffer with the remaining data after the header
                    java.nio.ByteBuffer nioBuffer = buffer.buf();  // 원본 버퍼에서 NIO 버퍼 추출
                    nioBuffer.position(buffer.position());
                    ByteBuffer remainingBuffer = ByteBuffer.wrap(nioBuffer.slice());
                    remainingBuffer.mark();
                    logger.debug("Remaining buffer: " + remainingBuffer.getHexDump());
                    
                    sessionOpened = sessionOpenedMap.put(session, Boolean.TRUE) == Boolean.FALSE;

                    if (sessionOpened) {
                        nextFilter.sessionOpened(session); // Continue with the held sessionOpened event
                    }

                    nextFilter.messageReceived(session, remainingBuffer); // Continue with the messageReceived event
                    
                    return;
                }
            }

            buffer.reset();
        }
        
        if (!sessionOpened) {
            if (sessionOpenedMap.put(session, Boolean.TRUE) == Boolean.FALSE) {
                nextFilter.sessionOpened(session); // Continue with the held sessionOpened event
            }
        }

        nextFilter.messageReceived(session, message);
    }
    
    @Override
    public void sessionClosed(NextFilter nextFilter, IoSession session) throws Exception {
        sessionOpenedMap.remove(session);
        nextFilter.sessionClosed(session);
    }
}