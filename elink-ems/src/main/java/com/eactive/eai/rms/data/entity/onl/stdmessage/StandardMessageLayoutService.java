package com.eactive.eai.rms.data.entity.onl.stdmessage;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayout;
import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class StandardMessageLayoutService
		extends AbstractDataService<StandardMessageLayout, String, StandardMessageLayoutRepository> {

	public Page<StandardMessageLayout> findAll(Pageable pageable) {
		return repository.findAll(pageable);
	}

}
