package com.kobil.ssms.kernel.logic.group;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;

/**
 * @author Tarana Desai
 *
 */
public interface GroupDeletionVeto {
	
	public static final String NO_COMMENT = "view.group.deletion.comment.emptyComment";
	
	VetoRequirement<VetoState> askForDeletion(KernelGroup group);

	/**
	 * this function will be called when deletion was done
	 * 
	 * @param userID
	 */
	void wasDeleted(int groupID) throws LogicLayerException;

}
