package com.eactive.eai.rms.data.entity.onl.errorcode;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.data.DataService;
import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;

public interface ErrorCodeService extends DataService<ErrorCode, String> {

	Page<ErrorCode> findAll(Pageable pageable, String searchMsg, String searchMsgDesc);

}
