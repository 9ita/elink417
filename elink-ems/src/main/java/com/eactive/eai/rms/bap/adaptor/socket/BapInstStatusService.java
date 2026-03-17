package com.eactive.eai.rms.bap.adaptor.socket;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.bap.common.base.BapBaseService;

@Service("bapInstStatusService")
public class BapInstStatusService extends BapBaseService {

	@Autowired
	@Qualifier("bapInstStatusDao")
	private BapInstStatusDao bapInstStatusDao;

	public HashMap<String, Object> selectList() throws Exception {
		HashMap<String, Object> paramMap = new HashMap<String, Object>();

		List<HashMap<String, Object>> list = bapInstStatusDao.selectList(paramMap);

		HashMap<String, Object> map = new HashMap<String, Object>();

		map.put("list", list);

		return map;
	}
}
