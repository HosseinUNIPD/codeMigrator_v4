package com.kobil.ssms.kernel.logic.logic.iam.settings;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class IamSettingsProxy implements InvocationHandler {

    private static Logger logger = LogManager.getLogger(IamSettingsProxy.class);


    IamSettingsMaster settingsMaster;
    IamSettingsTenant settingsTenant;

    IamSettingsProxy(IamSettingsMaster ism, IamSettingsTenant ist) {
        this.settingsMaster = ism;
        this.settingsTenant = ist;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("unwrap".equals(method.getName())) {
            return settingsTenant;
        }

        if (IamSettingsTenantInterface.class.isAssignableFrom(method.getDeclaringClass())) {
            return method.invoke(settingsTenant, args);
        } else {
            if (method.getName().startsWith("get") || method.getName().startsWith("is")) {
                return method.invoke(settingsMaster, args);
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
