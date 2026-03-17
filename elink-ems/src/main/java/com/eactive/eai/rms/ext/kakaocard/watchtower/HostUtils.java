package com.eactive.eai.rms.ext.kakaocard.watchtower;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.UnknownHostException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class HostUtils {

    public static final String UNKNOWN = "UNKNOWN";

    public static String getHostname() {
        String hostname = System.getenv("HOSTNAME");
        if (hostname == null) {
            String lienStr = "";
            BufferedReader br = null;
            try {
                Process process = Runtime.getRuntime().exec("hostname");
                br = new BufferedReader(new InputStreamReader(process.getInputStream()));
                while ((lienStr = br.readLine()) != null) {
                    hostname = lienStr;
                }
            } catch (IOException e) {
                hostname = UNKNOWN;
            } finally {
                try {
                    br.close();
                } catch (IOException e1) {
                    // ignore
                }
            }
        }

        return hostname;
    }

    public static String getIp() {
        String ip = UNKNOWN;
        try {
            ip = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            // ignore
        }

        return ip;
    }
}
