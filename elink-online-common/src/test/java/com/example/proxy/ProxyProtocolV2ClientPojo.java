package com.example.proxy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ProxyProtocolV2ClientPojo {
    public static void main(String[] args) {
        String serverAddress = "localhost";
        int serverPort = 30913;
        String message = "00340000BASICTST010134567890value1";
        String message2 = "00340000BASICTST010134567890value2";

        try (SocketChannel socketChannel = SocketChannel.open()) {
            socketChannel.connect(new InetSocketAddress(serverAddress, serverPort));

            ByteBuffer buffer = ByteBuffer.allocate(1024);
            buffer.put(createProxyV2Header());
//            buffer.put(createProxyV2HeaderHealthcheck());
            buffer.put(message.getBytes());
            buffer.flip();
            
            while (buffer.hasRemaining()) {
                socketChannel.write(buffer);
            }
            
            System.out.println("First message (with proxy header) sent to server");

            // 응답 대기 (옵션)
            ByteBuffer responseBuffer = ByteBuffer.allocate(1024);
            int bytesRead = socketChannel.read(responseBuffer);
            if (bytesRead > 0) {
                System.out.println("Received from server: " + new String(responseBuffer.array(), 0, bytesRead));
            }

            // 2nd, only message
            buffer.clear();
            buffer.put(message2.getBytes());
            buffer.flip();

            while (buffer.hasRemaining()) {
                socketChannel.write(buffer);
            }

            System.out.println("Second message (without proxy header) sent to server");

            // 응답 대기 및 처리
            while (true) {
                responseBuffer.clear();
                bytesRead = socketChannel.read(responseBuffer);
                if (bytesRead > 0) {
                    System.out.println("Received from server: " + new String(responseBuffer.array(), 0, bytesRead));
                }

                Thread.sleep(1000);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    private static byte[] createProxyV2Header() {
        ByteBuffer buffer = ByteBuffer.allocate(16 + 12);
        
        // Signature
        buffer.put(new byte[] {0x0D, 0x0A, 0x0D, 0x0A, 0x00, 0x0D, 0x0A, 0x51, 0x55, 0x49, 0x54, 0x0A});

        // Version and command
        buffer.put((byte) 0x21); // version 2, PROXY command

        // Address family and protocol
        buffer.put((byte) 0x11); // INET (IPv4), STREAM (TCP)

        // Length
        buffer.putShort((short) 12); // length of the address and port information

        // Source address (192.168.0.1)
        buffer.put(new byte[] {(byte) 192, (byte) 168, 0, 11});

        // Destination address (192.168.0.2)
        buffer.put(new byte[] {(byte) 192, (byte) 168, 0, 12});

        // Source port (8080)
        buffer.putShort((short) 8080);

        // Destination port (80)
        buffer.putShort((short) 80);

        return buffer.array();
    }
    
    private static byte[] createProxyV2HeaderHealthcheck() {
        // 0D 0A 0D 0A 00 0D 0A 51 55 49 54 0A 20 00 00 07 03 00 04 A9 B8 7E 8F
    	ByteBuffer buffer = ByteBuffer.allocate(16 + 7);
        
        // Signature
        buffer.put(new byte[] {0x0D, 0x0A, 0x0D, 0x0A, 0x00, 0x0D, 0x0A, 0x51, 0x55, 0x49, 0x54, 0x0A});

     // Version and command
        buffer.put((byte) 0x20); // version 2, LOCAL command

        // Address family and protocol
        buffer.put((byte) 0x00); // UNSPEC, UNSPEC

        // Length
        buffer.putShort((short) 7); // length of the remaining data

        // Remaining data
        buffer.put(new byte[] {0x03, 0x00, 0x04, (byte) 0xA9, (byte) 0xB8, 0x7E, (byte) 0x8F});

        return buffer.array();
    }
}
