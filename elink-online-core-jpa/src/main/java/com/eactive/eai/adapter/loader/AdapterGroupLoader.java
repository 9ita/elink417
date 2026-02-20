package com.eactive.eai.adapter.loader;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class AdapterGroupLoader extends AbstractDataLoader<AdapterGroup, String, AdapterGroupLoaderRepository> {

	public List<AdapterGroup> selectAllGroups() {
		return repository.selectAllGroups();
	}

}
