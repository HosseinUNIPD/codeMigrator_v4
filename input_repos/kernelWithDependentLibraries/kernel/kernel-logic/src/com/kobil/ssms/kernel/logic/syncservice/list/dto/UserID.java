package com.kobil.ssms.kernel.logic.syncservice.list.dto;

/**
 * This class represents unique identifier for User.
 * 
 * @author Kostiantyn Shcheniatskyi
 *
 */
public class UserID {

	private String userId;
	
	private String ecoId;
	
	/**
	 * Construct {@linkplain UserID}
	 */
	public UserID() {}
	
	/**
	 * Construct {@linkplain UserID} with userId and ecoId.
	 * 
	 * 
	 * @param userId The Id of User
	 * @param ecoId The Id of Ecosystem.
	 */
	public UserID(String userId, String ecoId) {
		this.ecoId = ecoId;
		this.userId = userId;
	}

	/**
	 * Gets Id of Ecosystem
	 * 
	 * @return Id of Ecosystem
	 */
	public String getEcoId() {
		return ecoId;
	}

	/**
	 * Sets Id of Ecosystem
	 * 
	 * @param ecoId - Id of Ecosystem
	 */
	public void setEcoId(String ecoId) {
		this.ecoId = ecoId;
	}

	/**
	 * Gets Id of User
	 * 
	 * @return Id of User
	 */
	public String getUserId() {
		return userId;
	}

	/**
	 * Sets Id of User
	 * 
	 * @param userId - Id of User
	 */
	public void setUserId(String userId) {
		this.userId = userId;
	}
}
