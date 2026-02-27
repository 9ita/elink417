package com.eactive.eai.flowcontrol.jms.loader;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.flowcontrol.jms.FCQueueReceiver;
import com.eactive.eai.data.jpa.BaseRepository;

interface FCQueueReceiverLoaderRepository extends DataLoaderRepository<FCQueueReceiver>,
		BaseRepository<FCQueueReceiver, String>, QuerydslPredicateExecutor<FCQueueReceiver> {

}
