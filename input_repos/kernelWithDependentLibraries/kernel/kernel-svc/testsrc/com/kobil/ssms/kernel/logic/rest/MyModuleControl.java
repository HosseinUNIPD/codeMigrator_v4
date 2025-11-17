package com.kobil.ssms.kernel.logic.rest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;

import com.kobil.ssms.kernel.logic.modules.ModuleControl;

public class MyModuleControl extends ModuleControl {
	private boolean started = false;
	private boolean restLogoutWasCalled = false;
	private String moduleId;
	private String authenticationRequiredFor;
	private List<String> authModules;
	private Map<String, Object> loginResultMap = null;
	private int restLoggedInResponse = -1;

	public MyModuleControl(String moduleId, boolean started, String authenticationRequiredFor) {
		super();
		this.moduleId = moduleId;
		this.started = started;
		this.authenticationRequiredFor = authenticationRequiredFor;
	}

	public String getModuleId() {
		return moduleId;
	}

	public boolean isStarted() {
		return started;
	}

	public List<String> getRestBasicAuthenticationMethods() {
		List<String> list = new ArrayList<>();
		if (authenticationRequiredFor != null) {
			list.add(authenticationRequiredFor);
		}
		return list;
	}

	public void restLogout(Map<String, Object> loginResultMap) {
		restLogoutWasCalled = true;
	}

	public boolean isRestLogoutWasCalled() {
		return restLogoutWasCalled;
	}

	public List<String> getRestAuthenticationModules() {
		return authModules;
	}	

	public void setRestAuthenticationModules(List<String> authModules) {
		this.authModules = authModules;
	}

	public Map<String, Object> restLogin(Map<String, String []> parameterMap) {
		return loginResultMap;
	}

	public void setLoginResultMap(Map<String, Object> loginResultMap) {
		this.loginResultMap = loginResultMap;
	}

	public int restLoggedIn(String authModuelId, Map<String, Object> map) {
		return restLoggedInResponse;
	}

	public void setRestLoggedInResponse(int restLoggedInResponse) {
		this.restLoggedInResponse = restLoggedInResponse;
	}

	@Override
	public void init() {
	}

	@Override
	public int getCurrentNumberOfDevices(EntityManager em, String restrictionId) {
		return 0;
	}

	@Override
	public String getResourceClassName() {
		return null;
	}
}
