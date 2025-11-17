package com.kobil.ssms.kernel.logic.rest;

import java.io.Serializable;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.modules.ModuleControl;

@Named("restSession")
@SessionScoped
public class RestSession implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4014989166253704243L;

//	private static final Logger logger = Logger.getLogger(RestSession.class);

	private String sslId = null;
	private Map<String, Object> loginResultMap;
	private transient ModuleControl moduleControlAuth;

	/**Note: This is not the SslSessionId, but the sessionId (means the http cookie) !
	 * <br>see Redmine ticket 42827.
	 * @param requestSslId
	 * @return
	 */
	boolean verifySslId (String requestSslId) {
		if (sslId == null) {
			return false;
		}
		return sslId.equals(requestSslId);
	}
	
	Integer getLoginResultInt(String key)  {
		return (Integer) loginResultMap.get(key);
	}
	
	String getLoginResult(String key)  {
		return (String) loginResultMap.get(key);
	}

	/**Note: This is not the SslSessionId, but the sessionId (means the http cookie) !
	 * <br>see Redmine ticket 42827.
	 * @return
	 */
	public String getSslId() {
		return sslId;
	}

	public void setSslId(String sslId) {
		this.sslId = sslId;
	}

	public Map<String, Object> getLoginResultMap() {
		return loginResultMap;
	}

	public void setLoginResultMap(Map<String, Object> loginResultMap) {
		this.loginResultMap = loginResultMap;
	}

	public ModuleControl getModuleControlAuth() {
		return moduleControlAuth;
	}

	public void setModuleControlAuth(ModuleControl moduleControlAuth) {
		this.moduleControlAuth = moduleControlAuth;
	}
}
