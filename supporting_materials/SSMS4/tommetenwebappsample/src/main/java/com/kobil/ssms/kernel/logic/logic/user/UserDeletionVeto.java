package com.kobil.ssms.kernel.logic.logic.user;

import com.kobil.ssms.kernel.logic.entity.KernelUserBase;
import com.kobil.ssms.kernel.logic.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoState;

/**
 * 
 * Interface for a user deletion check. It has to be implemented for all modules
 * that have to check if a user can be deleted or if there are criteria to deny
 * a deletion of a user.
 *
 * @author Christian Valentin
 * @author Simon Kulessa
 * 
 */
public interface UserDeletionVeto {

	String NO_COMMENT = "kernel.user.deletion.comment.emptyComment";

	VetoRequirement<VetoState> askForDeletion(String ksUid);

	/**
	 * this function will be called during the transaction of the user deletion
	 * 
	 * @param userID
	 */
	void duringDeletion(KernelUserBase user);

	/**
	 * this function will be called when deletion was done
	 * 
	 * @param userID
	 */
	void wasDeleted(KernelUserBase user) throws KernelUserException;
}
