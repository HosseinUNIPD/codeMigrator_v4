package com.kobil.ssms.kernel.logic.syncservice.list.dto;

/**
 * 
 * @author Tarana Desai
 *
 */
public class ListID {

	private String ecoId;
	
	private String listId;
	
	public ListID(String ecoId, String listId) {
		this.ecoId = ecoId;
		this.listId = listId;
	}

	public String getEcoId() {
		return ecoId;
	}

	public void setEcoId(String ecoId) {
		this.ecoId = ecoId;
	}

	public String getListId() {
		return listId;
	}

	public void setListId(String listId) {
		this.listId = listId;
	}
}
