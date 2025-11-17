package com.kobil.ssms.kernel.logic.logic.user;

import java.io.Serializable;
import java.util.List;

import com.kobil.ssms.kernel.logic.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoState;

public class UserDeletionResult implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String userId;
	
	private List<VetoRequirement<VetoState>> deletionComments;
	
	private KernelUserException userDeletionException;
	
	public UserDeletionResult(String userId) {
		this.userId = userId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public List<VetoRequirement<VetoState>> getDeletionComments() {
		return deletionComments;
	}

	public void setDeletionComments(List<VetoRequirement<VetoState>> deletionComments) {
		this.deletionComments = deletionComments;
	}

	public KernelUserException getUserDeletionException() {
		return userDeletionException;
	}

	public void setUserDeletionException(KernelUserException userDeletionException) {
		this.userDeletionException = userDeletionException;
	}
}
