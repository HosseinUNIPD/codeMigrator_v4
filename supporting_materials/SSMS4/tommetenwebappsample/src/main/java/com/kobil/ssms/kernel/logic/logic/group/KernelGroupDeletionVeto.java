/**
 * 
 * @author Tarana Desai
 */
package com.kobil.ssms.kernel.logic.logic.group;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import com.kobil.ssms.kernel.logic.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.logic.veto.VetoState;
import com.kobil.ssms.kernel.logic.resources.SSMSMessages;

/**
 * @author Tarana Desai
 *
 */
@RequestScoped
public class KernelGroupDeletionVeto implements GroupDeletionVeto {
	
	private static final String GROUP_ASSIGEND_TO_USER = "view.group.deletion.warn.AssignedToUser";

	@Inject
	private KernelUserGroupLogic kernelUserGroupLogic;
	
	@Inject
	private LocaleBean localeBean;

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.logic.group.GroupDeletionVeto#askForDeletion(java.lang.String)
	 */
	@Override
	public VetoRequirement<VetoState> askForDeletion(KernelGroup group) {
		
		if(group == null) {
			throw new IllegalArgumentException("group must not be null.");
		}

		if (kernelUserGroupLogic.isGroupAssignedToUser(group.getGroupId())) {
			return new VetoRequirement<VetoState>(VetoState.PERMITTED_WITH_COMMENT,
					GROUP_ASSIGEND_TO_USER, SSMSMessages.getMessage(GROUP_ASSIGEND_TO_USER,
							localeBean.getLocale()));
		} else {
			return new VetoRequirement<VetoState>(VetoState.PERMITTED, NO_COMMENT, SSMSMessages.getMessage(
					NO_COMMENT, localeBean.getLocale()));
		}
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.logic.group.GroupDeletionVeto#wasDeleted(int)
	 */
	@Override
	public void wasDeleted(int groupID) throws LogicLayerException {
	}

}
