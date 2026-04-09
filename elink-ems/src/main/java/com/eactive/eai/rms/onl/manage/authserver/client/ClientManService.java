package com.eactive.eai.rms.onl.manage.authserver.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.authserver.ClientEntity;
import com.eactive.eai.rms.common.base.OnlBaseService;
import com.eactive.eai.rms.data.entity.onl.authserver.ClientEntityService;
import com.eactive.eai.rms.data.entity.onl.authserver.ClientSearch;

@Service
@Transactional
public class ClientManService extends OnlBaseService {

	private ClientEntityService clientEntityService;

	private ClientUIMapper clientUIMapper;

	@Autowired
	public ClientManService(ClientEntityService clientEntityService, ClientUIMapper clientUIMapper) {
		this.clientEntityService = clientEntityService;
		this.clientUIMapper = clientUIMapper;
	}

	public Page<ClientUI> selectList(Pageable pageable, ClientSearch clientSearch) {
		Page<ClientEntity> page = clientEntityService.findAll(pageable, clientSearch);
		return page.map(clientUIMapper::toVo);
	}

	public ClientUI selectDetail(String clientId) {
		ClientEntity clientEntity = clientEntityService.getById(clientId);
		return clientUIMapper.toVo(clientEntity);
	}

	public void insert(ClientUI clientUI) {
		ClientEntity clientEntity = clientUIMapper.toEntity(clientUI);
		String clientId = clientUI.getClientId();
		clientEntity.setId(clientId);
		clientEntity.setClientid(clientId);
		clientEntityService.save(clientEntity);
	}

	public void update(ClientUI clientUI) {
		ClientEntity clientEntity = clientEntityService.getById(clientUI.getClientId());
		clientUIMapper.updateToEntity(clientUI, clientEntity);
		clientEntityService.save(clientEntity);
	}

	public void delete(String clientId) {
		clientEntityService.deleteById(clientId);
	}

}
