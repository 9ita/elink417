package com.eactive.eai.rms.onl.manage.control.log;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ControlLogService {

	static final String BETWEEN_END_HHmmssSSS = "235959999";
	static final String BETWEEN_START_HHmmssSSS = "000000000";

	Page<ControlLogServiceDto> findALLGroupBy(Pageable pageable, ControlLogManUISearch uiSearch);

	List<ControlLogServiceDto> findALLGroupBy(ControlLogManUISearch uiSearch);
}
