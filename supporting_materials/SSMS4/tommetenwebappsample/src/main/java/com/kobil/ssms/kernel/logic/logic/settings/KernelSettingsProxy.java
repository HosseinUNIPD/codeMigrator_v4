package com.kobil.ssms.kernel.logic.logic.settings;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class KernelSettingsProxy implements InvocationHandler {
	
	private static Logger logger = LogManager.getLogger(KernelSettingsProducer.class);

	KernelSettingsMaster smd;
	KernelSettingsTenant std;

	public KernelSettingsProxy(KernelSettingsTenant std, KernelSettingsMaster smd) {
		this.smd = smd;
		this.std = std;
	}

	@Override
	public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
		if ("unwrap".equals(method.getName())) {
			return std;
		}
		if (KernelSettingsTenantInterface.class.isAssignableFrom(method.getDeclaringClass())) {
			return method.invoke(std, args);
		} else {
			if (method.getName().startsWith("get") || method.getName().startsWith("is")) {
				return method.invoke(smd, args);
			} else {
				assert false : "sub-tenants must not try to set properties belonging to master tenant: "
						+ method.getName();

				logger.debug(() -> String.format(
						"Prevented sub-tenant from calling restricted settings method that belongs to master tenant: '%s'",
						method.getName()),
						new IllegalStateException(String.format(
								"Calling '%s' is not allowed, when not in master tenant scope", method.getName())));
			}
			
			return null;
		}
	}
}
