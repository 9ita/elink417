package com.eactive.eai.rms.common.mmilog;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILog;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogSearch;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogService;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class MMILogManService extends BaseService {

	private MMILogService mmiLogService;

	private MMILogUIMapper mmiLogUIMapper;

	@Autowired
	public MMILogManService(MMILogService mmiLogService, MMILogUIMapper mmiLogUIMapper) {
		this.mmiLogService = mmiLogService;
		this.mmiLogUIMapper = mmiLogUIMapper;
	}

	public Page<MMILogUI> selectList(Pageable pageable, MMILogSearch mmiLogSearch) {
		Page<MMILog> list = mmiLogService.findAll(pageable, mmiLogSearch);
		return list.map(mmiLogUIMapper::toVo);
	}

	public MMILogUI selectDetail(MMILogUI mmiLogUI) {
		MMILog mmiLog = mmiLogService.getById(mmiLogUIMapper.toId(mmiLogUI));
		return mmiLogUIMapper.toVo(mmiLog);
	}

	/**
	 * [추가 2026-01-16] 동일 서비스의 이전 버전 조회
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 */
	public MMILogUI selectPrevVersion(String eaiSvcName, String msgDpstHms) {
		return mmiLogService.findPrevVersion(eaiSvcName, msgDpstHms)
				.map(mmiLogUIMapper::toVo)
				.orElse(null);
	}

	/**
	 * [추가 2026-01-16] 동일 서비스의 다음 버전 조회
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 */
	public MMILogUI selectNextVersion(String eaiSvcName, String msgDpstHms) {
		return mmiLogService.findNextVersion(eaiSvcName, msgDpstHms)
				.map(mmiLogUIMapper::toVo)
				.orElse(null);
	}

	public Map<String, Object>[] selectListToExcel(MMILogSearch mmiLogSearch) {
		Iterable<MMILog> list = mmiLogService.findAll(mmiLogSearch);

		@SuppressWarnings("unchecked")
		Map<String, Object>[] mapArray = StreamSupport.stream(list.spliterator(), false).map(log -> {
			Map<String, Object> map = new HashMap<>();
			map.put("MSGDPSTHMS", log.getId().getMsgDpstHms());
			map.put("EAISVCNAME", log.getId().getEaiSvcName());
			map.put("VERINFO", log.getVerinfo());
			map.put("ACTIONTYPE", log.getActionType());
			map.put("DEPLOYID", log.getDeployId());
			map.put("RESULTCD", log.getResultCd());
			map.put("RESULTMSG", log.getResultMsg());
			return map;
		}).toArray(size -> new HashMap[size]);
		return mapArray;
	}
}
