package com.example.proxy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ProxyProtocolV1ClientPojo {
    public static void main(String[] args) {
        String serverAddress = "localhost";
        int serverPort = 30913;
        String proxyHeader = "PROXY TCP4 192.168.0.1 192.168.0.2 12345 80\r\n";
        String message = "0036Hello, Proxy Protocol Header v1!";

        try (SocketChannel socketChannel = SocketChannel.open()) {
            socketChannel.connect(new InetSocketAddress(serverAddress, serverPort));

            ByteBuffer buffer = ByteBuffer.allocate(1024);
            buffer.put(proxyHeader.getBytes());
            buffer.put(message.getBytes());
            buffer.flip();
            
            while (buffer.hasRemaining()) {
                socketChannel.write(buffer);
            }

            System.out.println("Message sent to server");

            ByteBuffer responseBuffer = ByteBuffer.allocate(1024);
            while (true) {
                responseBuffer.clear();
                int bytesRead = socketChannel.read(responseBuffer);
                if (bytesRead > 0) {
                    System.out.println("Received from server: " + new String(responseBuffer.array(), 0, bytesRead));
                }

                Thread.sleep(1000);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
