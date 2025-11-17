package com.kobil.ssms.kernel.logic.logic.group;

public class KernelUserGroupAssignment {

	private int rowNumber;
	private String userLoginId; // the user login ID
	private String internalUserId; // the internal user id
	
	// in case that the group shall not be changed for this user, either add or remove is set   
	private String addToGroup; // add the user to group ?
	private int addToGroupId; // add the user to group (ID) ?
	private String removeFromGroup; // remove the user from group ?
	private int removeFromGroupId; // remove the user from group (ID) ?
	
	private String error;

	public KernelUserGroupAssignment(int rowNumber, String rowContent) {
		this.rowNumber = rowNumber;
		this.userLoginId = rowContent;
		this.addToGroup = null;
		this.removeFromGroup = null;
		this.addToGroupId = 0;
		this.removeFromGroupId = 0;
		this.internalUserId = null;
		this.error = null;
	}
	
	public KernelUserGroupAssignment(int rowNumber, String rowContent, String addToGroup, String removeFromGroup) {
		this.rowNumber = rowNumber;
		this.userLoginId = rowContent;
		this.addToGroup = addToGroup;
		this.addToGroupId = 0;
		this.removeFromGroup = removeFromGroup;
		this.removeFromGroupId = 0;
		this.internalUserId = null;
	}
	
	public KernelUserGroupAssignment(int rowNumber, String rowContent, String internalUserId, String addToGroup, String removeFromGroup) {
		this.rowNumber = rowNumber;
		this.userLoginId = rowContent;
		this.addToGroup = addToGroup;
		this.addToGroupId = 0;
		this.removeFromGroup = removeFromGroup;
		this.removeFromGroupId = 0;
		this.internalUserId = internalUserId;
	}
	
	public int getRowNumber() {
		return rowNumber;
	}

	public void setRowNumber(int rowNumber) {
		this.rowNumber = rowNumber;
	}

	public String getUserLoginId() {
		return userLoginId;
	}

	public void setUserLoginId(String userLoginId) {
		this.userLoginId = userLoginId;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getAddToGroup() {
		return addToGroup;
	}

	public void setAddToGroup(String addToGroup) {
		this.addToGroup = addToGroup;
	}

	public String getRemoveFromGroup() {
		return removeFromGroup;
	}

	public void setRemoveFromGroup(String removeFromGroup) {
		this.removeFromGroup = removeFromGroup;
	}

	public String getInternalUserId() {
		return internalUserId;
	}

	public void setInternalUserId(String internalUserId) {
		this.internalUserId = internalUserId;
	}

	public int getAddToGroupId() {
		return addToGroupId;
	}

	public void setAddToGroupId(int addToGroupId) {
		this.addToGroupId = addToGroupId;
	}

	public int getRemoveFromGroupId() {
		return removeFromGroupId;
	}

	public void setRemoveFromGroupId(int removeFromGroupId) {
		this.removeFromGroupId = removeFromGroupId;
	}

}
