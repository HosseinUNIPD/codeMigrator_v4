package com.kobil.config;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.ws.BindingProvider;

@XmlType
@XmlRootElement(name = "portalLib")
public class PortalLibConfig implements Cloneable, Serializable {
	
	public final static int CONNECT_TIMEOUT_MS = 20 * 1000; // 20 seconds
	public final static int REQUEST_TIMEOUT_MS = 20 * 1000; // 20 seconds

	private static final long serialVersionUID = 1L;

	private String truststorePassword = "123456";

	private String keystorePassword = "123456";
	
	private int deviceEventInterval_ms = 2000;
	
	private String libPortalAstId = "libPortalAstId";
	
	private String portalSharedSecret = null; 

	private List<SsmsNodeConfig> ssmsNodesConfig = new ArrayList<SsmsNodeConfig>();
	
	

	private boolean usingExternalLoadBalancer = false;
	
	Map<String, Object> properties = new HashMap<String, Object> ();
	
	
	public PortalLibConfig() {
		super();
		properties.put(BindingProvider.SESSION_MAINTAIN_PROPERTY, true);
		properties.put("com.sun.xml.ws.connect.timeout", CONNECT_TIMEOUT_MS);
		properties.put("com.sun.xml.ws.request.timeout", REQUEST_TIMEOUT_MS);
	}
	
	
	
	public String getTruststorePassword() {
		return truststorePassword;
	}

	public void setTruststorePassword(String truststorePassword) {
		this.truststorePassword = truststorePassword;
	}

	public String getKeystorePassword() {
		return keystorePassword;
	}

	public void setKeystorePassword(String keystorePassword) {
		this.keystorePassword = keystorePassword;
	}

	@XmlElement(name = "ssmsNode")
	public List<SsmsNodeConfig> getSsmsNodesConfig() {
		return ssmsNodesConfig;
	}

	public void setSsmsNodesConfig(List<SsmsNodeConfig> ssmsNodesConfig) {
		this.ssmsNodesConfig = ssmsNodesConfig;
	}

	public int getDeviceEventInterval_ms() {
		return deviceEventInterval_ms;
	}

	public void setDeviceEventInterval_ms(int deviceEventInterval_ms) {
		this.deviceEventInterval_ms = deviceEventInterval_ms;
	}

	public String getLibPortalAstId() {
		return libPortalAstId;
	}

	public void setLibPortalAstId(String libPortalAstId) {
		this.libPortalAstId = libPortalAstId;
	}

	public String getPortalSharedSecret() {
		return portalSharedSecret;
	}

	public void setPortalSharedSecret(String portalSharedSecret) {
		this.portalSharedSecret = portalSharedSecret;
	}

	public boolean isUsingExternalLoadBalancer() {
		return usingExternalLoadBalancer;
	}

	public void setUsingExternalLoadBalancer(boolean usingExternalLoadBalancer) {
		this.usingExternalLoadBalancer = usingExternalLoadBalancer;
	}

	public Map<String, Object> getProperties() {
		return properties;
	}

	public void setProperties(Map<String, Object> properties) {
		this.properties = properties;
	}
	
}