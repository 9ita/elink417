package com.eactive.eai.common.dbcryto;

import java.nio.charset.Charset;

public interface DBLogCrypto {
    public String encrypt(String data, Charset encode) throws Exception ;

    public String decrypt(String data, Charset encode) throws Exception;

}
