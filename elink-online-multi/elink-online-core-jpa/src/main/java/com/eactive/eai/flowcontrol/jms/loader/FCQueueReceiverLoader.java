package com.eactive.eai.flowcontrol.jms.loader;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.flowcontrol.jms.FCQueueReceiver;
import com.eactive.eai.data.entity.onl.flowcontrol.jms.QFCQueueReceiver;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class FCQueueReceiverLoader
		extends AbstractDataLoader<FCQueueReceiver, String, FCQueueReceiverLoaderRepository> {

	public Stream<FCQueueReceiver> loadAll(String serverName) {
		Iterable<FCQueueReceiver> iterable = repository
				.findAll(QFCQueueReceiver.fCQueueReceiver.eaisevrinstncname.eq(serverName));
		return StreamSupport.stream(iterable.spliterator(), false);
	}

}
