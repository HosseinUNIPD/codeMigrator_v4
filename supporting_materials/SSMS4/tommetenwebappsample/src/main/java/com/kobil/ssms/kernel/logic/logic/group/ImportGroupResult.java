package com.kobil.ssms.kernel.logic.logic.group;

import java.io.Serializable;

public class ImportGroupResult implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -1200009856497610183L;
	
	int addedUsers = 0;
	int removedUsers = 0;
	int movedUsers = 0;
	
	public ImportGroupResult(int addedUsers, int removedUsers, int movedUsers) {
		super();
		this.addedUsers = addedUsers;
		this.removedUsers = removedUsers;
		this.movedUsers = movedUsers;
	}

	public int getAddedUsers() {
		return addedUsers;
	}

	public void setAddedUsers(int addedUsers) {
		this.addedUsers = addedUsers;
	}

	public int getRemovedUsers() {
		return removedUsers;
	}

	public void setRemovedUsers(int removedUsers) {
		this.removedUsers = removedUsers;
	}

	public int getMovedUsers() {
		return movedUsers;
	}

	public void setMovedUsers(int movedUsers) {
		this.movedUsers = movedUsers;
	}
}
