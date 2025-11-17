package com.kobil.ssms.kernel.logic.logic.eventrequest;

import jakarta.xml.bind.annotation.XmlRootElement;
import java.net.URL;

@XmlRootElement(name ="bundle")
public class BundleRequest implements EventRequest {
	/**
	 * 
	 */
	private static final long serialVersionUID = -1131612732124652704L;
	
	private URL webPortalSecureUrl;
	private URL secureAsmUrl;
	private byte[] trustStore;

	public URL getWebPortalSecureUrl() {
		return webPortalSecureUrl;
	}

	public void setWebPortalSecureUrl(URL webPortalSecureUrl) {
		this.webPortalSecureUrl = webPortalSecureUrl;
	}

	public URL getSecureAsmUrl() {
		return secureAsmUrl;
	}

	public void setSecureAsmUrl(URL secureAsmUrl) {
		this.secureAsmUrl = secureAsmUrl;
	}

	public byte[] getTrustStore() {
		return trustStore;
	}

	public void setTrustStore(byte[] trustStore) {
		this.trustStore = trustStore;
	}

	public boolean isTrustStoreUsed() {
		return this.trustStore != null;
	}
}