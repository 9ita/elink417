package org.springframework.remoting.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteInvocationService extends Remote {

	Object invoke(String methodName, Class<?>[] parameterTypes, Object[] arguments) throws RemoteException, Exception;
}
