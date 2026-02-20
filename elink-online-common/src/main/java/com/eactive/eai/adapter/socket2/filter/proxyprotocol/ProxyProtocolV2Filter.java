package com.eactive.eai.adapter.socket2.filter.proxyprotocol;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Arrays;

import org.apache.mina.common.ByteBuffer;
import org.apache.mina.common.IoFilterAdapter;
import org.apache.mina.common.IoSession;
import org.apache.mina.transport.socket.nio.SocketSessionHelper;

import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.common.util.Logger;

public class ProxyProtocolV2Filter extends IoFilterAdapter {

    private static final String FILTER_STATE_KEY = ProxyProtocolV2Filter.class.getName() + ".STATE";

    final protected Logger logger;

    protected SocketAdapterContext context;
    protected ISocketAdapter adapter;

    public ProxyProtocolV2Filter(ISocketAdapter adapter) {
        this.adapter = adapter;
        this.context = adapter.getContext();

        logger = SocketLoggerManager.getInstance().getLogger(context.getAdapterGroupName());
    }

    @Override
    public void sessionOpened(NextFilter nextFilter, IoSession session) throws Exception {
        // Mark the session as not processed for proxy header
        session.setAttribute(FILTER_STATE_KEY, SessionState.STATE_NONE); // Mark session as not fully opened
        // Do not call nextFilter.sessionOpened(nextFilter, session) here to hold the event
    }

    @Override
    public void messageReceived(NextFilter nextFilter, IoSession session, Object message) throws Exception {
        SessionState state = (SessionState)session.getAttribute(FILTER_STATE_KEY);
        logger.debug(context.getAdapterName() + " (" + session + ") | <RECV> " + message);
        if (state != null && SessionState.STATE_NONE == state) {
            if (message instanceof ByteBuffer) {
                ByteBuffer buffer = (ByteBuffer) message;
                buffer.mark();
                if (buffer.remaining() >= 16) {
                    byte[] signature = new byte[12];
                    buffer.get(signature);
                    byte[] proxyV2Signature = new byte[]{0x0D, 0x0A, 0x0D, 0x0A, 0x00, 0x0D, 0x0A, 0x51, 0x55, 0x49, 0x54, 0x0A};
                    if (Arrays.equals(signature, proxyV2Signature)) {
                        byte versionAndCommand = buffer.get();
                        byte addressFamilyAndProtocol = buffer.get();
                        short length = buffer.getShort();

                        if ((versionAndCommand >> 4) == 2) {
                            if ((addressFamilyAndProtocol >> 4) == 1 && buffer.remaining() >= 12) { // 0x1 = PROXY, IPv4 and remaining bytes check
                                byte[] srcAddr = new byte[4];
                                byte[] dstAddr = new byte[4];
                                buffer.get(srcAddr);
                                buffer.get(dstAddr);
                                int srcPort = buffer.getShort() & 0xFFFF;
                                int dstPort = buffer.getShort() & 0xFFFF;

                                InetAddress srcInetAddress = InetAddress.getByAddress(srcAddr);
                                InetSocketAddress proxySourceAddress = new InetSocketAddress(srcInetAddress, srcPort);

                                SocketSessionHelper.setProxySourceAddress(session, proxySourceAddress);

                                // Skip the remaining length bytes other than address information
                                buffer.position(buffer.position() + length - 12);
                                logger.debug(context.getAdapterName() + " (" + session + ") | <RECV> " + message);

                                // Mark the session as processed after processing the header
                                session.setAttribute(FILTER_STATE_KEY, SessionState.STATE_RECEIVED);

                                // Continue with the held sessionOpened event
                                nextFilter.sessionOpened(session);

                                // Continue with the messageReceived event
                                if(buffer.hasRemaining()) {
                                    // Continue with the messageReceived event
                                    nextFilter.messageReceived(session, message);
                                }

                            } else { // 0x0 = LOCAL, LB HealthCheck and others
                                // Skip the remaining length bytes
                                buffer.position(buffer.position() + length);
                                session.setAttribute(FILTER_STATE_KEY, SessionState.STATE_HEALTHCHECK);
                            }
                            return;
                        }
                    }
                }

                buffer.reset();
            }

            // If no valid proxy protocol v2 header, mark session as opened and process sessionOpened event
            session.setAttribute(FILTER_STATE_KEY, SessionState.STATE_RECEIVED);
            nextFilter.sessionOpened(session);
        }

        // Continue with the messageReceived event
        nextFilter.messageReceived(session, message);
    }

    @Override
    public void sessionClosed(NextFilter nextFilter, IoSession session) throws Exception {
        SessionState state = (SessionState) session.removeAttribute(FILTER_STATE_KEY);
        if (state == null || state != SessionState.STATE_HEALTHCHECK) { // To hide close logs
            nextFilter.sessionClosed(session);
        }
    }
    private enum SessionState {
        STATE_NONE,
        //STATE_OPEN,
        STATE_RECEIVED,
        STATE_HEALTHCHECK
        ;
        public static SessionState getValue(String value) {
            try {
                return valueOf(value.toUpperCase());
            } catch (Exception e) {
                return STATE_NONE;
            }
        }
    }
}
