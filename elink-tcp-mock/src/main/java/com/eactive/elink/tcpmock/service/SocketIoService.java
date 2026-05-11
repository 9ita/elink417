package com.eactive.elink.tcpmock.service;

import org.springframework.stereotype.Service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

@Service
public class SocketIoService {

	private final FixedLengthHeaderCodec codec;

	public SocketIoService(FixedLengthHeaderCodec codec) {
		this.codec = codec;
	}

	public byte[] sendSync(String host, int port, byte[] payload, int connectTimeoutMillis, int readTimeoutMillis) throws IOException {
		try (Socket socket = open(host, port, connectTimeoutMillis, readTimeoutMillis);
			 BufferedInputStream inputStream = new BufferedInputStream(socket.getInputStream());
			 BufferedOutputStream outputStream = new BufferedOutputStream(socket.getOutputStream())) {
			write(outputStream, payload);
			return codec.readFrame(inputStream);
		}
	}

	public byte[] sendAsyncWithAck(String host, int port, byte[] payload, int connectTimeoutMillis, int ackTimeoutMillis) throws IOException {
		try (Socket socket = open(host, port, connectTimeoutMillis, ackTimeoutMillis);
			 BufferedInputStream inputStream = new BufferedInputStream(socket.getInputStream());
			 BufferedOutputStream outputStream = new BufferedOutputStream(socket.getOutputStream())) {
			write(outputStream, payload);
			return codec.readFrame(inputStream);
		}
	}

	public void sendFireAndForget(String host, int port, byte[] payload, int connectTimeoutMillis, int readTimeoutMillis) throws IOException {
		try (Socket socket = open(host, port, connectTimeoutMillis, readTimeoutMillis);
			 BufferedOutputStream outputStream = new BufferedOutputStream(socket.getOutputStream())) {
			write(outputStream, payload);
		}
	}

	private Socket open(String host, int port, int connectTimeoutMillis, int readTimeoutMillis) throws IOException {
		Socket socket = new Socket();
		socket.connect(new InetSocketAddress(host, port), connectTimeoutMillis);
		socket.setSoTimeout(readTimeoutMillis);
		return socket;
	}

	private void write(OutputStream outputStream, byte[] payload) throws IOException {
		outputStream.write(codec.encode(payload));
		outputStream.flush();
	}
}
