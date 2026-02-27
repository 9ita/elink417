package com.eactive.eai.adapter.socket2.protocol.fixedheader;

import org.apache.mina.filter.codec.ProtocolCodecFilter;

import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.filter.proxyprotocol.ProxyProtocolV1Filter;
import com.eactive.eai.adapter.socket2.filter.proxyprotocol.ProxyProtocolV2Filter;
import com.eactive.eai.adapter.socket2.protocol.TcpAdapterServer;
import com.eactive.eai.adapter.socket2.protocol.fixedheader.ack.AckServerFilter;
import com.eactive.eai.adapter.socket2.protocol.fixedheader.codec.ChunkCodecFactory;
import com.eactive.eai.adapter.socket2.protocol.fixedheader.codec.FixedHeaderCodecFactory;


public class FixedHeaderServer extends TcpAdapterServer {
	public FixedHeaderServer(SocketAdapterContext context) throws Exception {
		super(context);		
		this.handler = new FixedHeaderHandler(this);
		
		if ("NONE".equals(context.getLlFieldType())) {
			config.getFilterChain().addFirst("codec", new ProtocolCodecFilter(new ChunkCodecFactory(this)));
		} else {
			config.getFilterChain().addFirst("codec", new ProtocolCodecFilter(new FixedHeaderCodecFactory(this)));
		}

		if ("Y".equals(context.getAckSupport())) {
			config.getFilterChain().addAfter("codec", "ack", new AckServerFilter(this));
		}
		
		// add ProxyProtocolHeader Filter
		if ("V1".equals(context.getProxyProtocolHeader())) {
			config.getFilterChain().addBefore("codec", "proxyProtocolV1", new ProxyProtocolV1Filter(this));
		} else if ("V2".equals(context.getProxyProtocolHeader())) {
			config.getFilterChain().addBefore("codec", "proxyProtocolV2", new ProxyProtocolV2Filter(this));
		}
	}
}
