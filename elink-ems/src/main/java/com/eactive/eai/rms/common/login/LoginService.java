package com.eactive.eai.rms.common.login;


import com.eactive.eai.rms.data.entity.man.user.UserInfo;


public interface LoginService {

	boolean needChangePassword(UserInfo userInfo) throws Exception;

}
