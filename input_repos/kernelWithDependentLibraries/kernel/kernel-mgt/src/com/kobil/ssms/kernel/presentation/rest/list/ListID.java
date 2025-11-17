package com.kobil.ssms.kernel.presentation.rest.list;

/**
 * This class represents unique identifier for List.
 * 
 * @author Tarana Desai
 *
 */
public class ListID {

	private String ecoId;
	
	private String listId;
	
	/**
	 * Construct {@linkplain ListID}
	 */
	public ListID() {}
	
	/**
	 * Construct {@linkplain ListID} with ecoId and listId.
	 * 
	 * @param ecoId The Id of Ecosystem.
	 * @param listId The Id of List
	 */
	public ListID(String ecoId, String listId) {
		this.ecoId = ecoId;
		this.listId = listId;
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
	 * @param ecoId - Id of Ecosystem
	 */
	public void setEcoId(String ecoId) {
		this.ecoId = ecoId;
	}

	/**
	 * Gets Id of List 
	 * @return Id of List
	 */
	public String getListId() {
		return listId;
	}

	/**
	 * Sets Id of List
	 * @param listId - Id of List
	 */
	public void setListId(String listId) {
		this.listId = listId;
	}
}
