package com.kobil.ssms.kernel.logic.logic.iam;

import java.net.URI;
import java.time.Instant;

import com.nimbusds.oauth2.sdk.id.State;

public class OidcAuthInfo {

    private final State state;

	private Instant timeStamp;

    private String targetUrl;

    private String targetQueryParameters;

    private URI redirectUri;

    private String nonce;

    public OidcAuthInfo() {
        this.state = new State();
		this.timeStamp = Instant.now();
    }

	public State getState() {
		return state;
	}

	/**
	 * Timestamp, when OidcAuthInfo was created.
	 * @return
	 */
	public Instant getTimeStamp() {
		return timeStamp;
	}

	public String getTargetUrl() {
		return targetUrl;
	}

	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}

	public String getTargetQueryParameters() {
		return targetQueryParameters;
	}

	public void setTargetQueryParameters(String targetQueryParameters) {
		this.targetQueryParameters = targetQueryParameters;
	}

	public URI getRedirectUri() {
		return redirectUri;
	}

	public void setRedirectUri(URI redirectUri) {
		this.redirectUri = redirectUri;
	}

	public String getNonce() {
		return nonce;
	}

	public void setNonce(String nonce) {
		this.nonce = nonce;
	}
}
