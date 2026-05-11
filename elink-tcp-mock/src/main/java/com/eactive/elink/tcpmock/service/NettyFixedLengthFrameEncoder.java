package com.eactive.elink.tcpmock.service;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class NettyFixedLengthFrameEncoder extends MessageToByteEncoder<byte[]> {

	private final FixedLengthHeaderCodec codec;

	public NettyFixedLengthFrameEncoder(FixedLengthHeaderCodec codec) {
		this.codec = codec;
	}

	@Override
	protected void encode(ChannelHandlerContext context, byte[] message, ByteBuf out) {
		out.writeBytes(codec.encode(message));
	}
}
