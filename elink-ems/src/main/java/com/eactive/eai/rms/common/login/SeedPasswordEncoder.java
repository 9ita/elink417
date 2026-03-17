package com.eactive.eai.rms.common.login;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.eactive.eai.common.seed.Seed;
import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class SeedPasswordEncoder implements PasswordEncoder {

	@Override
	public String encode(CharSequence rawPassword) {
		try {
			return Seed.encrypt(rawPassword.toString());
		} catch (Exception e) {
			throw new EMSRuntimeException("can't encode password", e);
		}
	}

	@Override
	public boolean matches(CharSequence rawPassword, String encodedPassword) {
		try {
			return rawPassword.equals(Seed.decrypt(encodedPassword));
		} catch (Exception e) {
			log.error("can't matches password", e);
			return false;
		}
	}

}
