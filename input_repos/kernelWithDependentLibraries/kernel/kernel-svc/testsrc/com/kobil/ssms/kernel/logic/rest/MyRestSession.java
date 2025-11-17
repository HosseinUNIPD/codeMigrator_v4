package com.kobil.ssms.kernel.logic.rest;

public class MyRestSession extends RestSession {
	private static final long serialVersionUID = 1L;
	private boolean isAuthenticated = false;

	/**Note: This is not the SslSessionId, but the sessionId (means the http cookie) !
	 * <br>see Redmine ticket 42827.
	 * @param requestSslId
	 * @return
	 */
	public boolean verifySslId (String requestSslId) {
		return isAuthenticated;
	}

	public void setIsAuthenticated(boolean isAuthenticated) {
		this.isAuthenticated = isAuthenticated;
	}
}
