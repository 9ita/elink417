package com.eactive.eai.flowcontrol.jms.loader;

import java.util.List;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.flowcontrol.jms.QueueMonitor;
import com.eactive.eai.data.entity.onl.flowcontrol.jms.QueueMonitorId;
import com.eactive.eai.data.jpa.BaseRepository;

interface QueueMonitorLoaderRepository
		extends DataLoaderRepository<QueueMonitor>, BaseRepository<QueueMonitor, QueueMonitorId> {

	List<QueueMonitor> findByIdEaisevrinstncname(String eaisevrinstncname);

}
