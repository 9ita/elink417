package com.eactive.eai.common.server;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.server.loader.EAIServerLoader;
import com.eactive.eai.common.server.mapper.EAIServerMapper;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.server.EAIServer;

@Service
@Transactional
public class EAIServerDAO extends BaseDAO {

	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	private EAIServerLoader eaiServerEntityService;

	@Autowired
	private EAIServerMapper eaiServerMapper;

	public Map<String, EAIServerVO> getAllServers() throws DAOException {
		Map<String, EAIServerVO> map = new HashMap<>();
		
		try (Stream<EAIServer> eaiServers = eaiServerEntityService.loadAll()){
			logger.info("[ @@ Load EAIServers Configuration - starting >>>>>>>>>>>>>>>>> ]");
		
			eaiServers.forEach(e -> {
				EAIServerVO vo = eaiServerMapper.toVo(e);
				map.put(vo.getName(), vo);
				logger.info("@ " + vo.toString());
			});
	
			logger.info("[>>Load EAIServers Configuration - ended ]");

			return map;
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICSM101"));
		}
	}

	public EAIServerVO getServer(String name) throws DAOException {
		try {
			EAIServer eaiServer = eaiServerEntityService.getById(name);
			return eaiServerMapper.toVo(eaiServer);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICSM105"));
		}
	}

	public void addServer(EAIServerVO vo) throws DAOException {
		try {
			boolean serverExist = eaiServerEntityService.existsById(vo.getName());

			if (serverExist) {
				updateServer(vo);
			} else {
				EAIServer entity = eaiServerMapper.toEntity(vo);
				eaiServerEntityService.save(entity);
			}

		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICSM103"));
		}
	}

	public void updateServer(EAIServerVO vo) throws DAOException {
		try {
			EAIServer eaiServer = eaiServerEntityService.getById(vo.getName());

			eaiServer.setCloudrouterurl(vo.getRouterUrl());
			eaiServer.setEaisevrip(vo.getAddress());
			eaiServer.setFlovrsevrname(vo.getFailoverSvr());
			eaiServer.setHostname(vo.getHostName());
			eaiServer.setSevrlsnportname(vo.getPort());

		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICSM106"));
		}
	}

	public void removeServer(String name) throws DAOException {
		try {
			eaiServerEntityService.deleteById(name);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICSM107"));
		}
	}
}
