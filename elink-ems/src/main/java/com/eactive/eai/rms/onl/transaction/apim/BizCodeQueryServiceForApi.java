package com.eactive.eai.rms.onl.transaction.apim;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;

@Repository
@Transactional
public class BizCodeQueryServiceForApi {

	@Autowired
	private UnifBwkTpService unifBwkTpService;

	public List<UnifBwkTp> selectUserBizCodes(String userId) {
		return unifBwkTpService.findUserBizCodesByUserId(userId);
	}

}
