package com.kobil.ssms.kernel.logic.servlet;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsMaster;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsTenant;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsTenantInterface;

public class MyIamSettingsProxy implements InvocationHandler {

		IamSettingsMaster settingsMaster;
	    IamSettingsTenant settingsTenant;

	    public MyIamSettingsProxy(IamSettingsMaster settingsMaster, IamSettingsTenant settingsTenant) {
			super();
			this.settingsMaster = settingsMaster;
			this.settingsTenant = settingsTenant;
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
	            }

	            return null;
	        }
	    }
	}
