package com.eactive.eai.adapter.socket2.filter.flowcontrol;

import org.apache.mina.common.IoFilterAdapter;
import org.apache.mina.common.IoSession;


/**
 * TODO : snmp 와 연동...
 */
public class FlowControlFilter extends IoFilterAdapter {
	
	@Override
	public void messageReceived(NextFilter nextFilter, IoSession session, Object message) throws Exception {
		// Some logic here...
		nextFilter.messageReceived(session, message);
		// Some other logic here...
	}
}
