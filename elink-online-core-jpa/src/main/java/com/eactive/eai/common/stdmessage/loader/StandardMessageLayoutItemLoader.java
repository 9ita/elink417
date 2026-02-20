package com.eactive.eai.common.stdmessage.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItemId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class StandardMessageLayoutItemLoader extends
		AbstractDataLoader<StandardMessageLayoutItem, StandardMessageLayoutItemId, StandardMessageLayoutItemLoaderRepository> {

}
