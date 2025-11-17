package com.kobil.ssms.kernel.logic.syncservice.response;

import javax.xml.bind.annotation.XmlRootElement;

/**
 * This class is used to create specific error response for REST services.
 * 
 * @author Tarana Desai
 * 
 */
@XmlRootElement
public class RestErrorResponse implements RestResponse {

	private RestServicesErrorCode code;

	private String detail;
	
	public RestErrorResponse(RestServicesErrorCode code, String detail) {
		super();
		this.code = code;
		this.detail = detail;
	}

	/**
	 * gets {@link RestServicesErrorCode} object with specific error code.
	 * 
	 * @return The {@link RestServicesErrorCode} object
	 */
	public RestServicesErrorCode getCode() {
		return code;
	}

	/**
	 * sets {@link RestServicesErrorCode} object with specific error code.
	 * 
	 * @param code The {@link RestServicesErrorCode} object with specific error code.
	 */
	public void setCode(RestServicesErrorCode code) {
		this.code = code;
	}

	/**
	 * gets detail message about error on executing Rest services.
	 *  
	 * @return The String containing detail error message
	 */
	public String getDetail() {
		return detail;
	}

	/**
	 * sets detail message about error on executing Rest services.
	 *  
	 * @param String The detail error message
	 */
	public void setDetail(String detail) {
		this.detail = detail;
	}
}
