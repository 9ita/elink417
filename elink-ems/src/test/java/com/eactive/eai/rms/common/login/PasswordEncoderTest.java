package com.eactive.eai.rms.common.login;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.eactive.eai.common.seed.Seed;

class PasswordEncoderTest {

	@Test
	void encoderTest() throws Exception {
		// given
		BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
		String password1 = bCryptPasswordEncoder.encode("password12!@");
		String password2 = bCryptPasswordEncoder.encode("password12!@");

		System.out.println(password1);
		System.out.println(password2);

		// when 
		boolean matches = bCryptPasswordEncoder.matches("password12!@", password2);
		// then
		Assertions.assertThat(matches).isTrue();
		Assertions.assertThat(password1).isNotEqualTo(password2);

		// 기본 인코더를 bcrypt로 설정
		String idForEncode = "bcrypt";
		String seedPassword = Seed.encrypt("password12!@");

		Map<String, PasswordEncoder> encoders = new HashMap<>();
		encoders.put("bcrypt", new BCryptPasswordEncoder());
		encoders.put("seed", new SeedPasswordEncoder());

		DelegatingPasswordEncoder encoder = new DelegatingPasswordEncoder(idForEncode, encoders);
		encoder.setDefaultPasswordEncoderForMatches(encoders.get("seed"));

		// when
		matches = encoder.matches("password12!@", seedPassword);
		// then
		Assertions.assertThat(matches).isTrue();

		// logs
		System.out.println(encoder.encode("password12!@"));
		System.out.println(encoders.get("seed").encode("password12!@"));
	}

}
