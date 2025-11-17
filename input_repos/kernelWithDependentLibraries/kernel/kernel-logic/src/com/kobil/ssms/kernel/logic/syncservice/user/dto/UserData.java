package com.kobil.ssms.kernel.logic.syncservice.user.dto;

import java.util.Map;

/**
 * This class is used via User Rest services to provide userData.
 * 
 * @author Tarana Desai
 *
 */
public class UserData {
	
	private String userType;
	
	private Map<String, String> staticAttributes;

    public UserData() {}

    public UserData(String userType) {
	    this.userType = userType;
    }
    
    public UserData(String userType, Map<String, String> staticAttributes) {
	    this.userType = userType;
	    this.staticAttributes = staticAttributes;
    }
    
	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}
	
	public Map<String, String> getStaticAttributes() {
		return staticAttributes;
	}
	
	public void setStaticAttributes(Map<String, String> staticAttributes) {
		this.staticAttributes = staticAttributes;
	}

}
