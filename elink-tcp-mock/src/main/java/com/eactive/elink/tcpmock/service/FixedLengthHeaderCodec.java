package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import org.springframework.stereotype.Component;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class FixedLengthHeaderCodec {

	private final int headerLength;
	private final int maxBodyLength;

	public FixedLengthHeaderCodec(TcpMockProperties properties) {
		this.headerLength = properties.getHeader().getLength();
		this.maxBodyLength = properties.getHeader().getMaxBodyLength();
	}

	public int getHeaderLength() {
		return headerLength;
	}

	public int getMaxBodyLength() {
		return maxBodyLength;
	}

	public byte[] encode(byte[] body) {
		if (body == null) {
			throw new IllegalArgumentException("body must not be null");
		}
		if (body.length > maxBodyLength) {
			throw new IllegalArgumentException("body length exceeds max size: " + body.length);
		}
		String header = String.format("%0" + headerLength + "d", body.length);
		byte[] headerBytes = header.getBytes(StandardCharsets.US_ASCII);
		byte[] encoded = new byte[headerBytes.length + body.length];
		System.arraycopy(headerBytes, 0, encoded, 0, headerBytes.length);
		System.arraycopy(body, 0, encoded, headerBytes.length, body.length);
		return encoded;
	}

	public int parseHeader(byte[] headerBytes) {
		if (headerBytes == null || headerBytes.length != headerLength) {
			throw new IllegalArgumentException("invalid header length");
		}
		String header = new String(headerBytes, StandardCharsets.US_ASCII);
		if (!header.chars().allMatch(Character::isDigit)) {
			throw new IllegalArgumentException("header contains non-digit characters: " + header);
		}
		int length = Integer.parseInt(header);
		if (length < 0 || length > maxBodyLength) {
			throw new IllegalArgumentException("invalid body length: " + length);
		}
		return length;
	}

	public byte[] readFrame(InputStream inputStream) throws IOException {
		byte[] header = readExact(inputStream, headerLength);
		int bodyLength = parseHeader(header);
		return readExact(inputStream, bodyLength);
	}

	private byte[] readExact(InputStream inputStream, int length) throws IOException {
		byte[] buffer = new byte[length];
		int offset = 0;
		while (offset < length) {
			int read = inputStream.read(buffer, offset, length - offset);
			if (read == -1) {
				throw new EOFException("unexpected EOF while reading " + length + " bytes");
			}
			offset += read;
		}
		return buffer;
	}
}
