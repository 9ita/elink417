package com.eactive.eai.util;

import org.apache.mina.common.ByteBuffer;

import jakarta.servlet.ServletInputStream;
import java.io.IOException;

public class ServletStreamToByteUtil {
    public static byte[] getBytes(ServletInputStream sis) throws IOException {
        byte[] result = null;
        ByteBuffer bb = ByteBuffer.allocate(1024).setAutoExpand(true);
        int i = 0;
        byte[] cbuf = new byte[1024];
        while ((i = sis.read(cbuf, 0, 1024)) != -1) {
            if (i == 1024) {
                bb.put(cbuf);
            } else {
                byte[] tail = new byte[i];
                System.arraycopy(cbuf, 0, tail, 0, i);
                bb.put(tail);
            }
        }
        result = new byte[bb.position()];
        bb.position(0);
        bb.get(result);
        try {
            bb.release();
        } catch (Exception e) {

        }
        return result;
    }
}
