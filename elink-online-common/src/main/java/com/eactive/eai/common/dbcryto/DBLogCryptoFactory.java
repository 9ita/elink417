package com.eactive.eai.common.dbcryto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.util.Logger;

import jakarta.annotation.PostConstruct;


@Component
@PropertySource("/WEB-INF/env.properties")
public class DBLogCryptoFactory {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
	
    @Value("${db.log.crypto.class:com.eactive.eai.common.dbcryto.DefaultDBLogCrypto}")
    private String tempClassName;

    static private String className;

    static private DBLogCrypto instance = null;

    static private Object lock = new Object();

    @PostConstruct
    public void init(){
        DBLogCryptoFactory.className = tempClassName;
    }

    public static DBLogCrypto createCrypto(){
        if (instance == null){
            synchronized(lock) {
                try {
                    Class cl = Class.forName(className);
                    instance = (DBLogCrypto) cl.newInstance();
                } catch (Exception e) {
                	logger.error("DBLogCrypto class init error, use default - "+ className, e);
                	instance = new DefaultDBLogCrypto();
                }
            }
        }
        return instance;
    }
}
