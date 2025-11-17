package com.kobil.ssms.kernel.presentation.jsf;

public class KernelUserGroupAssignmentInfo {

	// number of assinment file entries
	private int numberOfUsersInFile;
	// users to add to group
	private int numberOfUsersToAdd;
	// users to remove from group
	private int numberOfUsersToRemove;
	// user to move from a different group
	private int numberOfUsersToMove;
	// user already in group
	private int numberOfUsersAlreadyInGroup;
	// user can't be assigned to group
	private int numberOfErrors;
	
	public KernelUserGroupAssignmentInfo() {
		reset();
	}
	
	public KernelUserGroupAssignmentInfo(int numberOfUsersInFile, int numberOfUsersToAdd, int numberOfUsersToRemove,
			int numberOfUsersToMove, int numberOfUsersAlreadyInGroup, int numberOfErrors) {
		this.numberOfUsersInFile = numberOfUsersInFile;
		this.numberOfUsersToAdd = numberOfUsersToAdd;
		this.numberOfUsersToRemove = numberOfUsersToRemove;
		this.numberOfUsersToMove = numberOfUsersToMove;
		this.numberOfUsersAlreadyInGroup = numberOfUsersAlreadyInGroup;
		this.numberOfErrors = numberOfErrors;
	}
	
	public void reset() {
		this.numberOfUsersInFile = 0;
		this.numberOfUsersToAdd = 0;
		this.numberOfUsersToRemove = 0;
		this.numberOfUsersToMove = 0;
		this.numberOfUsersAlreadyInGroup = 0;
		this.numberOfErrors = 0;
	}

	public int getNumberOfUsersInFile() {
		return numberOfUsersInFile;
	}

	public void setNumberOfUsersInFile(int numberOfUsersInFile) {
		this.numberOfUsersInFile = numberOfUsersInFile;
	}

	public int getNumberOfUsersToAdd() {
		return numberOfUsersToAdd;
	}

	public void setNumberOfUsersToAdd(int numberOfUsersToAdd) {
		this.numberOfUsersToAdd = numberOfUsersToAdd;
	}

	public int getNumberOfUsersToRemove() {
		return numberOfUsersToRemove;
	}

	public void setNumberOfUsersToRemove(int numberOfUsersToRemove) {
		this.numberOfUsersToRemove = numberOfUsersToRemove;
	}
	
	public int getNumberOfUsersToMove() {
		return numberOfUsersToMove;
	}

	public void setNumberOfUsersToMove(int numberOfUsersToMove) {
		this.numberOfUsersToMove = numberOfUsersToMove;
	}

	public int getNumberOfUsersAlreadyInGroup() {
		return numberOfUsersAlreadyInGroup;
	}

	public void setNumberOfUsersAlreadyInGroup(int numberOfUsersAlreadyInGroup) {
		this.numberOfUsersAlreadyInGroup = numberOfUsersAlreadyInGroup;
	}
	
	public int getNumberOfErrors() {
		return numberOfErrors;
	}

	public void setNumberOfErrors(int numberOfErrors) {
		this.numberOfErrors = numberOfErrors;
	}
	
	public void increaseNumberOfUsersInFile() {
		this.numberOfUsersInFile++;
	}

	public void increaseNumberOfUsersToAdd() {
		this.numberOfUsersToAdd++;
	}

	public void increaseNumberOfUsersToRemove() {
		this.numberOfUsersToRemove++;
	}
	
	public void increaseNumberOfUsersToMove() {
		this.numberOfUsersToMove++;
	}

	public void increaseNumberOfUsersAlreadyInGroup() {
		this.numberOfUsersAlreadyInGroup++;
	}

	public void increaseNumberOfErrors() {
		this.numberOfErrors++;
	}
}
