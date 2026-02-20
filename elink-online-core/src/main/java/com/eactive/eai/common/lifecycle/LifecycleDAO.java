package com.eactive.eai.common.lifecycle;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.loader.LifeCycleLoader;
import com.eactive.eai.common.lifecycle.mapper.LifeCycleMapper;
import com.eactive.eai.data.entity.onl.lifecycle.LifeCycle;

@Component
@Transactional
public class LifecycleDAO extends BaseDAO {

	@Autowired
	private LifeCycleLoader lifeCycleLoader;

	@Autowired
	private LifeCycleMapper lifeCycleMapper;

	public List<LifecycleVO> getAllLifecycles() throws DAOException {
		List<LifecycleVO> list = new ArrayList<>();
		try {
			List<LifeCycle> lifeCycles = lifeCycleLoader.findAll();

			for (LifeCycle lifeCycle : lifeCycles) {
				list.add(lifeCycleMapper.toVo(lifeCycle));
			}
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLC101"));
		}
		return list;
	}

	public LifecycleVO getLifecycle(String lifecycleClass) throws DAOException {
		try {
			LifeCycle lifeCycle = lifeCycleLoader.getById(lifecycleClass);
			return lifeCycleMapper.toVo(lifeCycle);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLC103"));
		}
	}
}
