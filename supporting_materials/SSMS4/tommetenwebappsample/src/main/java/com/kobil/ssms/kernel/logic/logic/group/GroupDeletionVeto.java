package com.kobil.ssms.kernel.logic.logic.group;

import com.kobil.ssms.kernel.logic.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoState;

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
	 * @param groupID
	 */
	void wasDeleted(int groupID) throws LogicLayerException;

}
