package com.eactive.eai.rms.onl.manage.control.log;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.rms.common.combo.ComboService;

public abstract class ControlLogManService {
	
	@Autowired
	protected ControlLogManMapper mapper;

	@Autowired
	protected ComboService comboService;
	
	public abstract Page<ControlLogManUI> selectListGroupBy(Pageable pageable, ControlLogManUISearch uiSearch);
	public abstract Map<String, Object> selectListToExcelGroupBy(ControlLogManUISearch uiSearch);
	

}
