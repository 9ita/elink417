package org.springframework.remoting.rmi;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIClientSocketFactory;

import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.remoting.RemoteConnectFailureException;

public class RmiProxyFactoryBean implements FactoryBean<Object>, BeanClassLoaderAware, InitializingBean {

	private Class<?> serviceInterface;
	private String serviceUrl;
	private RMIClientSocketFactory registryClientSocketFactory;
	private boolean refreshStubOnConnectFailure;
	private ClassLoader beanClassLoader;
	private Object serviceProxy;
	private volatile RemoteInvocationService cachedStub;

	public void setServiceInterface(Class<?> serviceInterface) {
		this.serviceInterface = serviceInterface;
	}

	public void setServiceUrl(String serviceUrl) {
		this.serviceUrl = serviceUrl;
	}

	public void setRegistryClientSocketFactory(RMIClientSocketFactory registryClientSocketFactory) {
		this.registryClientSocketFactory = registryClientSocketFactory;
	}

	public void setRefreshStubOnConnectFailure(boolean refreshStubOnConnectFailure) {
		this.refreshStubOnConnectFailure = refreshStubOnConnectFailure;
	}

	@Override
	public void setBeanClassLoader(ClassLoader classLoader) {
		this.beanClassLoader = classLoader;
	}

	@Override
	public void afterPropertiesSet() {
		if (serviceInterface == null) {
			throw new IllegalArgumentException("Property 'serviceInterface' is required");
		}
		if (serviceUrl == null || serviceUrl.isBlank()) {
			throw new IllegalArgumentException("Property 'serviceUrl' is required");
		}

		ClassLoader targetClassLoader = beanClassLoader;
		if (targetClassLoader == null) {
			targetClassLoader = Thread.currentThread().getContextClassLoader();
		}
		if (targetClassLoader == null) {
			targetClassLoader = serviceInterface.getClassLoader();
		}

		serviceProxy = Proxy.newProxyInstance(
			targetClassLoader,
			new Class<?>[] { serviceInterface },
			new RemoteInvocationHandler()
		);
	}

	@Override
	public Object getObject() {
		return serviceProxy;
	}

	@Override
	public Class<?> getObjectType() {
		return serviceInterface;
	}

	@Override
	public boolean isSingleton() {
		return true;
	}

	private RemoteInvocationService getStub() {
		RemoteInvocationService stub = cachedStub;
		if (stub == null) {
			stub = lookupStub();
			cachedStub = stub;
		}
		return stub;
	}

	private RemoteInvocationService lookupStub() {
		try {
			ServiceLocation location = ServiceLocation.parse(serviceUrl);
			Registry registry = registryClientSocketFactory != null
				? LocateRegistry.getRegistry(location.host(), location.port(), registryClientSocketFactory)
				: LocateRegistry.getRegistry(location.host(), location.port());
			return (RemoteInvocationService) registry.lookup(location.serviceName());
		}
		catch (RemoteException | NotBoundException ex) {
			throw new RemoteConnectFailureException("Failed to connect to remote RMI service: " + serviceUrl, ex);
		}
	}

	private final class RemoteInvocationHandler implements InvocationHandler {

		@Override
		public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
			if (method.getDeclaringClass() == Object.class) {
				return invokeObjectMethod(proxy, method, arguments);
			}

			try {
				return getStub().invoke(method.getName(), method.getParameterTypes(), arguments);
			}
			catch (RemoteException ex) {
				if (!refreshStubOnConnectFailure) {
					throw new RemoteConnectFailureException("Remote RMI invocation failed: " + serviceUrl, ex);
				}

				cachedStub = lookupStub();
				try {
					return cachedStub.invoke(method.getName(), method.getParameterTypes(), arguments);
				}
				catch (RemoteException retryEx) {
					throw new RemoteConnectFailureException("Remote RMI invocation failed after refresh: " + serviceUrl, retryEx);
				}
			}
		}

		private Object invokeObjectMethod(Object proxy, Method method, Object[] arguments) {
			String methodName = method.getName();

			if ("equals".equals(methodName)) {
				return proxy == arguments[0];
			}
			if ("hashCode".equals(methodName)) {
				return System.identityHashCode(proxy);
			}
			if ("toString".equals(methodName)) {
				return "RmiProxyFactoryBean proxy for " + serviceUrl;
			}

			throw new IllegalStateException("Unsupported Object method: " + methodName);
		}
	}

	private record ServiceLocation(String host, int port, String serviceName) {

		static ServiceLocation parse(String serviceUrl) {
			URI uri = URI.create(serviceUrl);
			String scheme = uri.getScheme();
			if (scheme == null || !"rmi".equalsIgnoreCase(scheme)) {
				throw new IllegalArgumentException("Unsupported service URL: " + serviceUrl);
			}

			String host = uri.getHost();
			if (host == null || host.isBlank()) {
				throw new IllegalArgumentException("RMI service URL host is missing: " + serviceUrl);
			}

			int port = uri.getPort();
			if (port < 0) {
				throw new IllegalArgumentException("RMI service URL port is missing: " + serviceUrl);
			}

			String path = uri.getPath();
			if (path == null || path.isBlank() || "/".equals(path)) {
				throw new IllegalArgumentException("RMI service URL name is missing: " + serviceUrl);
			}

			String serviceName = path.startsWith("/") ? path.substring(1) : path;
			return new ServiceLocation(host, port, serviceName);
		}
	}
}
