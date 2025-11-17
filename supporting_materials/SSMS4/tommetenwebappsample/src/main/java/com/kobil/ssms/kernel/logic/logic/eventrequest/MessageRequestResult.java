package com.kobil.ssms.kernel.logic.logic.eventrequest;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name ="messageResult")
public class MessageRequestResult implements EventRequestResult {
	/**
	 * 
	 */
	private static final long serialVersionUID = 6638685707130635866L;
	
	private String message;

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}