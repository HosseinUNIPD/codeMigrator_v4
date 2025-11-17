package com.kobil.ssms.kernel.presentation.rest.user;

import java.util.Map;

import javax.xml.bind.annotation.XmlRootElement;

import io.swagger.annotations.ApiModelProperty;

/**
 * This class is used via User Rest services to provide user data.
 * 
 * @author Tarana Desai
 *
 */
@XmlRootElement
public class UserData {

	/**
	 * The type of user. The possible type of user is 'person' or 'robot'.
	 */
	private String userType;

	/**
	 * The attributes of user.
	 */
	private Map<String, String> staticAttributes;

    public UserData() {}

    public UserData(String userType) {
	    this.userType = userType;
    }

	public UserData(String userType, Map<String, String> staticAttributes) {
		this.userType = userType;
		this.staticAttributes = staticAttributes;
	}

	/**
	 * Gets type of user
	 * 
	 * @return The type of user
	 */
	@ApiModelProperty(example = "'person' or 'robot'", required = true)
	public String getUserType() {
		return userType;
	}

	/**
     * Sets type of user
     * 
     * @param userType - The type of user. The possible type of user is 'person' or 'robot'.
     */
	public void setUserType(String userType) {
		this.userType = userType;
	}

	/**
	 * Gets static attributes of user
	 * 
	 * @return The attributes of user
	 */
	@ApiModelProperty(example = "'key1':'value1'", required = false)
	public Map<String, String> getStaticAttributes() {
		return staticAttributes;
	}

    /**
     * Sets static attributes of user
     * 
     * @param staticAttributes - The attributes of user.
     */
	public void setStaticAttributes(Map<String, String> staticAttributes) {
		this.staticAttributes = staticAttributes;
	}
}
