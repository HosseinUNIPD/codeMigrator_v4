package com.kobil.ssms.kernel.logic.settings.config;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


@XmlType
@XmlRootElement (name ="PortalServices")
public class PortalServicesConfig {
	
	boolean authenticationRequired = true;
	
	Map<String, PortalService> portals = new HashMap<>();

	
	public Map<String, PortalService> getPortals() {
		return portals;
	}

	public void setPortals(Map<String, PortalService> portals) {
		this.portals = portals;
	}

	public boolean isAuthenticationRequired() {
		return true;
	}

	public void setAuthenticationRequired(boolean authenticationRequired) {
		// this setting is ignored now
	}
}
