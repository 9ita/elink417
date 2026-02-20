package com.eactive.eai.common.stdmessage.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageRestore;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageRestoreId;
import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class StandardMessageRestoreService extends
		AbstractDataService<StandardMessageRestore, StandardMessageRestoreId, StandardMessageRestoreRepository> {

}
