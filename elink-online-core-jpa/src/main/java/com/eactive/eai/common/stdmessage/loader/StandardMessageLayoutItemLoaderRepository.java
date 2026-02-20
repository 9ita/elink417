package com.eactive.eai.common.stdmessage.loader;

import java.util.List;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItemId;
import com.eactive.eai.data.jpa.BaseRepository;

interface StandardMessageLayoutItemLoaderRepository
		extends  DataLoaderRepository<StandardMessageLayoutItem>, BaseRepository<StandardMessageLayoutItem, StandardMessageLayoutItemId>,
		QuerydslPredicateExecutor<StandardMessageLayoutItem> {

	public List<StandardMessageLayoutItem> findByIdLayoutName(String layoutName);
	
	public void deleteAllByIdLayoutName(String layoutName);

}
