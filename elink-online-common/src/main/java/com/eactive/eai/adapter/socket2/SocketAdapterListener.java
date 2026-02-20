package com.eactive.eai.adapter.socket2;

import com.eactive.eai.adapter.listener.AdapterException;
import com.eactive.eai.adapter.listener.AdapterListenerSupport;
import com.eactive.eai.adapter.socket2.config.SocketAdapterFactory;
import com.eactive.eai.adapter.socket2.config.SocketAdapterManager;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.common.util.Logger;

public class SocketAdapterListener extends AdapterListenerSupport {
	static final Logger errLogger = SocketLoggerManager.getInstance().getErrLogger();

	@Override
	public void start() throws AdapterException {
		try {
			if (info == null)
				throw new AdapterException("SocketAdapterListener | AdapterVO가 NULL입니다.");

			ISocketAdapter adapter = SocketAdapterFactory.createSocketAdapter(info);

			adapter.getContext().setAdapterVO(info);
			if (adapter.getContext().isPermanent()) {
				adapter.setAdapterStatus(false);
			} else {
				adapter.setAdapterStatus(true);
			}
			adapter.start();
		} catch (Exception e) {
			String errorMessage = info == null ? ""
					: info.getName() + " | SocketAdapterListener | cannot start : " + e.getMessage();
			logger.error(errorMessage, e);
			throw new AdapterException(errorMessage);
		}
	}

	@Override
	public void stop() throws AdapterException {

		SocketAdapterManager manager = SocketAdapterManager.getInstance();
		try {
			if (info == null) {
				throw new AdapterException("SocketAdapterListener | AdapterVO가 NULL입니다.");
			}
			ISocketAdapter adapter = manager.getSocketAdapter(info.getAdapterGroupName(), info.getName());
			if (adapter == null) {
				throw new AdapterException(info.getName() + " | [SocketAdapterListener] AdapterVO가 NULL입니다.");
			}
			adapter.setAdapterStatus(false);

			adapter.stop().join();
		} catch (Exception e) {
			String errorMessage = info == null ? ""
					: info.getName() + " | SocketAdapterListener | cannot stop : " + e.getMessage();
			logger.error(errorMessage, e);
			throw new AdapterException(errorMessage);
		}
	}
}
