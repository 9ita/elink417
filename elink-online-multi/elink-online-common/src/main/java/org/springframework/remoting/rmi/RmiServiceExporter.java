package org.springframework.remoting.rmi;

import java.rmi.AlreadyBoundException;
import java.rmi.NotBoundException;
import java.rmi.NoSuchObjectException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;
import java.rmi.server.UnicastRemoteObject;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

public class RmiServiceExporter implements InitializingBean, DisposableBean {

	private String serviceName;
	private Object service;
	private Class<?> serviceInterface;
	private int registryPort;
	private int servicePort;
	private boolean alwaysCreateRegistry;
	private Registry registry;
	private Remote exportedObject;

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public void setService(Object service) {
		this.service = service;
	}

	public void setServiceInterface(Class<?> serviceInterface) {
		this.serviceInterface = serviceInterface;
	}

	public void setRegistryPort(int registryPort) {
		this.registryPort = registryPort;
	}

	public void setServicePort(int servicePort) {
		this.servicePort = servicePort;
	}

	public void setAlwaysCreateRegistry(boolean alwaysCreateRegistry) {
		this.alwaysCreateRegistry = alwaysCreateRegistry;
	}

	@Override
	public void afterPropertiesSet() throws RemoteException {
		if (serviceName == null || serviceName.isBlank()) {
			throw new IllegalArgumentException("Property 'serviceName' is required");
		}
		if (service == null) {
			throw new IllegalArgumentException("Property 'service' is required");
		}
		if (serviceInterface == null) {
			throw new IllegalArgumentException("Property 'serviceInterface' is required");
		}
		if (!serviceInterface.isInstance(service)) {
			throw new IllegalArgumentException("The configured service does not implement the serviceInterface.");
		}

		registry = getRegistry(registryPort);
		RemoteInvocationService remoteService = new RemoteInvocationServiceImpl(service, serviceInterface);
		exportedObject = UnicastRemoteObject.exportObject(remoteService, servicePort);
		bind(registry, serviceName, exportedObject);
	}

	@Override
	public void destroy() throws RemoteException {
		if (registry != null && serviceName != null) {
			try {
				registry.unbind(serviceName);
			}
			catch (NotBoundException ignored) {
			}
		}

		if (exportedObject != null) {
			try {
				UnicastRemoteObject.unexportObject(exportedObject, true);
			}
			catch (NoSuchObjectException ignored) {
			}
			exportedObject = null;
		}
	}

	private Registry getRegistry(int port) throws RemoteException {
		if (alwaysCreateRegistry) {
			try {
				return LocateRegistry.createRegistry(port);
			}
			catch (ExportException ex) {
				return LocateRegistry.getRegistry(port);
			}
		}

		Registry located = LocateRegistry.getRegistry(port);
		try {
			located.list();
			return located;
		}
		catch (RemoteException ex) {
			return LocateRegistry.createRegistry(port);
		}
	}

	private void bind(Registry targetRegistry, String bindName, Remote remoteObject) throws RemoteException {
		try {
			targetRegistry.bind(bindName, remoteObject);
		}
		catch (AlreadyBoundException ex) {
			targetRegistry.rebind(bindName, remoteObject);
		}
	}
}
