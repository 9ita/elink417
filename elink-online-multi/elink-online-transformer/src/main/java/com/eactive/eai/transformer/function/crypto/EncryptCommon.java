package com.eactive.eai.transformer.function.crypto;

import java.util.Base64;
import java.util.Properties;
import java.util.Stack;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.lang3.StringUtils;
import org.nfunk.jep.ParseException;
import org.nfunk.jep.function.PostfixMathCommand;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.util.Logger;


public class EncryptCommon extends PostfixMathCommand {
	/** 암복호화 프라퍼티 키 */
	public static String CRYPTO_KEY = "CryptoKey";
	
	public static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
	
	public EncryptCommon() {
		numberOfParameters = 2;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void run(Stack inStack) throws ParseException {
		checkStack(inStack);

		String text = convertToString(inStack.pop());
		String propKey = convertToString(inStack.pop()); // 대외기관(4자리) + '_" +  업부구분(4) 	O006_UTGL
		
		Properties CryptoProperties = PropManager.getInstance().getProperties(CRYPTO_KEY);
		String propertyValue = CryptoProperties.getProperty(propKey);
		if (propertyValue == null) {
			throw new ParseException(propKey + " 에 해당하는 Property 키가 " + CRYPTO_KEY + " 그룹에 없습니다.");
		}
	
		String[] values = StringUtils.split(propertyValue, ",");
		if (values == null || values.length != 4) {
			throw new ParseException(propertyValue + ": ,로 구분된 4개의 항목이 아닙니다.");
		}
		
		String algo = values[0];
		String iv = values[1];
		String key = values[2];
		String etc =  values[3];
		
		logger.debug("Encrypt algo : " + algo);
		logger.debug("Encrypt iv : " + iv);
		logger.debug("Encrypt key : " + key);
		logger.debug("Encrypt etc : " + etc);
		logger.debug("Encrypt text : " + text);

		if (StringUtils.isEmpty(text)) {
			inStack.push(text);
			return;
		}

		if (StringUtils.isBlank(key)) {
			throw new ParseException("2nd parameter (key) must not Empty");
		}

		if (StringUtils.isBlank(algo)) {
			algo = "AES/CBC/PKCS5Padding";
		}

		if (StringUtils.isBlank(iv)) {
			iv = StringUtils.left(key, 16);
		}

		byte[] encryptedBase64 = null;
		if(algo.startsWith("AES")) {
			encryptedBase64 =  encriptAES(text, key, iv, algo);
		}
		
		if (encryptedBase64 == null) {
			throw new ParseException(algo + " Algorithm not found ");
		}
		
		inStack.push(encryptedBase64);

	}
	
	private byte[] encriptAES(String text, String key, String iv, String algo)  throws ParseException {
		try {
			byte[] keyData = key.getBytes();
			SecretKey secureKey = new SecretKeySpec(keyData, "AES");

			Cipher c = Cipher.getInstance(algo);
			c.init(Cipher.ENCRYPT_MODE, secureKey, new IvParameterSpec(iv.getBytes()));

			byte[] encrypted = c.doFinal(text.getBytes("UTF-8"));
			return Base64.getEncoder().encode(encrypted);
		} catch (Exception e) {
			throw new ParseException(e.getMessage(), e);
		}	
	}

	private String convertToString(Object text) throws ParseException {
		if (text instanceof String) {
			return (String) text;
		} else if (text instanceof byte[]) {
			return new String((byte[]) text);
		} else {
			throw new ParseException("Function의 파라미터 인수가 byte[] 또는 String이 아닙니다. : " + text);
		}
	}
}
