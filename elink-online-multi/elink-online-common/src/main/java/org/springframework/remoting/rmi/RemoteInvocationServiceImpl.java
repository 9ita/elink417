package org.springframework.remoting.rmi;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.rmi.RemoteException;

final class RemoteInvocationServiceImpl implements RemoteInvocationService {

	private final Object service;
	private final Class<?> serviceInterface;

	RemoteInvocationServiceImpl(Object service, Class<?> serviceInterface) {
		this.service = service;
		this.serviceInterface = serviceInterface;
	}

	@Override
	public Object invoke(String methodName, Class<?>[] parameterTypes, Object[] arguments) throws RemoteException, Exception {
		try {
			Method method = serviceInterface.getMethod(methodName, parameterTypes);
			return method.invoke(service, arguments);
		}
		catch (InvocationTargetException ex) {
			Throwable cause = ex.getTargetException();

			if (cause instanceof Exception checked) {
				throw checked;
			}
			if (cause instanceof Error error) {
				throw error;
			}
			throw new RemoteException("Remote invocation failed.", cause);
		}
		catch (ReflectiveOperationException ex) {
			throw new RemoteException("Failed to invoke remote service method.", ex);
		}
	}
}
