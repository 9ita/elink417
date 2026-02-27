package com.eactive.eai.common.property;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.property.loader.PropGroupLoader;
import com.eactive.eai.common.property.mapper.PropGroupMapper;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.property.PropGroup;

@Service
@Transactional
public class PropertyDAO extends BaseDAO {

	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	private PropGroupLoader propGroupLoader;

	@Autowired
	private PropGroupMapper propGroupMapper;

	public Map<String, PropGroupVO> getAllProperties() throws DAOException {
		try {
			List<PropGroup> propGroups = propGroupLoader.findAll();

			Map<String, PropGroupVO> propGroupVoMap = new HashMap<>();

			logger.info("[ @@ Load Properties Configuration - starting >>>>>>>>>>>>>>>>> ]");
			for (PropGroup propGroup : propGroups) {
				PropGroupVO propGroupVO = propGroupMapper.toVo(propGroup);
				propGroupVoMap.put(propGroupVO.getName(), propGroupVO);
				logger.info("@ " + propGroupVO.toString());
			}
			logger.info("[>>Load Properties Configuration - ended ]");

			return propGroupVoMap;
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICPM101"));
		}
	}

	public PropGroupVO getProperties(String grpNm) throws DAOException {
		try {

			PropGroup propGroup = propGroupLoader.getById(grpNm);
			PropGroupVO propGroupVO = propGroupMapper.toVo(propGroup);
			logger.info("@ " + propGroupVO.toString());

			return propGroupVO;
		} catch (Exception e) {
			String errorText = ExceptionUtil.make("RECEAICPM103", grpNm);
			if (logger.isError())
				logger.error(errorText);
			throw new DAOException(errorText);
		}

	}

}