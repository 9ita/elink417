package com.eactive.elink.tcpmock.service;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class NettyFixedLengthFrameDecoder extends ByteToMessageDecoder {

	private final FixedLengthHeaderCodec codec;

	public NettyFixedLengthFrameDecoder(FixedLengthHeaderCodec codec) {
		this.codec = codec;
	}

	@Override
	protected void decode(ChannelHandlerContext context, ByteBuf input, List<Object> out) {
		int headerLength = codec.getHeaderLength();
		if (input.readableBytes() < headerLength) {
			return;
		}

		input.markReaderIndex();
		byte[] headerBytes = new byte[headerLength];
		input.readBytes(headerBytes);

		int bodyLength;
		try {
			bodyLength = codec.parseHeader(headerBytes);
		} catch (IllegalArgumentException exception) {
			context.close();
			throw exception;
		}

		if (input.readableBytes() < bodyLength) {
			input.resetReaderIndex();
			return;
		}

		byte[] body = new byte[bodyLength];
		input.readBytes(body);
		out.add(body);
	}
}
