package com.kobil.ssms.kernel.logic.logic.veto;


/**
 * 
 * @author Christian Valentin
 *
 */
public class VetoRequirement<TYPE> {
	
	private TYPE type;
	
	private String messageKey;
	
	private String message;

	/**
	 * If there is no messageKey/message and the state is other than a message less state, an exception is thrown.
	 * Otherwise state and message are set.
	 * @param type
	 * @param messageKey
	 * @param message
	 */
	public VetoRequirement(TYPE type, String messageKey, String message) {

		if(messageKey == null || message == null) {
			throw new IllegalArgumentException("State cannot be set without comment.");
		}

		this.type = type;
		this.messageKey = messageKey;
		this.message = message;
	}

	public String getMessageKey() {
		return this.messageKey;
	}

	public String getMessage() {
		return this.message;
	}

	public TYPE getType() {
		return this.type;
	}
}
