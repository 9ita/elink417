package com.eactive.eai.rms.common.login;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.rms.data.entity.man.user.UserInfo;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

	private final PasswordEncoder passwordEncoder;

	@Override
	public boolean needChangePassword(UserInfo userInfo) throws Exception {
		return passwordEncoder.matches(userInfo.getUserid(), userInfo.getPassword());
	}
}
