package com.eactive.eai.flowcontrol.jms.loader;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.flowcontrol.jms.QueueMonitor;
import com.eactive.eai.data.entity.onl.flowcontrol.jms.QueueMonitorId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class QueueMonitorLoader
		extends AbstractDataLoader<QueueMonitor, QueueMonitorId, QueueMonitorLoaderRepository> {

	public List<QueueMonitor> findByIdEaisevrinstncname(String eaisevrinstncname) {
		return repository.findByIdEaisevrinstncname(eaisevrinstncname);
	}

}
