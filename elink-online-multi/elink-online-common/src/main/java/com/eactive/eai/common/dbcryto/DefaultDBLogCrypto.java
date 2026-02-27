package com.eactive.eai.common.dbcryto;

import com.eactive.eai.common.seed.Seed;

import java.nio.charset.Charset;

public class DefaultDBLogCrypto implements DBLogCrypto {
    public String encrypt(String data, Charset encode) throws Exception{
        return Seed.encryptForLog(data, encode);
    }
    public String decrypt(String data, Charset encode) throws Exception{
        return Seed.decryptForLog(data,encode);
    }
}
