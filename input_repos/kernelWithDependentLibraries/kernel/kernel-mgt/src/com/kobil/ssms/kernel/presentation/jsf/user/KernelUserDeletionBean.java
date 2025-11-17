package com.kobil.ssms.kernel.presentation.jsf.user;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelUserBase;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.veto.VetoActionElement;
import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;
import com.kobil.ssms.kernel.logic.veto.VetoStateUtils;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.presentation.jsf.veto.VetoDeletionRequirements;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Simon Kulessa
 * @author Tarana Desai
 *
 */
@Named("kernelUserDeletionBean")
@SessionScoped
public class KernelUserDeletionBean  implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelUserDeletionBean.class);

	private static final String MESSAGE_REQUIREMENT_STATE = "view.users.deletion.requirement.description";
	private static final String MESSAGE_REMOVED_USER = "view.users.info.removed.user";

	private static final String MESSAGE_REMOVAL_OF_USER_FAILED = "view.users.error.removalOfUser.Failed";
	private static final String MESSAGE_REMOVAL_OF_USER_FAILED_WITHOUT_REASON = "view.users.error.removalOfUser.Failed.Without.Reason";
	private static final String MESSAGE_REMOVAL_OF_USER_COMMENT = "view.users.error.removalOfUser.WithComment";
	private static final String MESSAGE_REMOVAL_OF_USER_PROHIBITED = "view.users.error.removalOfUser.Prohibited";
	
	private static final String SPACE_CHARACTER = " ";

	@Inject
	transient UserManager userManager;

	@Inject
	transient LocaleBean localeBean;
	
	@Inject
	transient UserSession userSession;
	
	@Inject
	transient JSFKernelBean jsfKernelBean;

	private boolean userRemoved = false;

	public boolean isUserRemoved() {
		return userRemoved;
	}

	public void setUserRemoved(boolean userRemoved) {
		this.userRemoved = userRemoved;
	}

	private List<VetoDeletionRequirements<KernelUserBase>> deletionRequirementList;

	private List<VetoActionElement<KernelUserBase, VetoState>> usersScheduledForDeletion;

	private ComponentReference<UIXTable> dataTable;

	public UIXTable getDataTable() {
		return dataTable.getComponent();
	}

	public void setDataTable(UIXTable dataTable) {
		this.dataTable = ComponentReference.newUIComponentReference(dataTable);
	}

	public List<VetoDeletionRequirements<KernelUserBase>> getDeletionRequirements() {
		return deletionRequirementList;
	}


	/**
	 * This method checks whether user(s) is selected in GUI.
	 * If it is selected, then return confirmation dialog window's outcome.
	 * Otherwise, return null.
	 * 
	 * @return String containing outcome
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_removeUser() {
		logger.info("removeUser");

		usersScheduledForDeletion = new ArrayList<VetoActionElement<KernelUserBase, VetoState>>();
		
		final VetoDeletionRequirements<KernelUserBase> permitted = new VetoDeletionRequirements<>(VetoState.PERMITTED);
		final VetoDeletionRequirements<KernelUserBase> permittedWithComment = new VetoDeletionRequirements<>(VetoState.PERMITTED_WITH_COMMENT);

		jsfKernelBean.processSelection(
			dataTable.getComponent(), 
			new TableSelectionProcessingInterface<KernelUserBase>() {

				@Override
				public void process(KernelUserBase selectedUser) {
					
					VetoActionElement<KernelUserBase, VetoState> requirement = userManager.askForDeletion(selectedUser);					
					usersScheduledForDeletion.add(requirement);

					switch (VetoStateUtils.getHighestPriorityState(requirement)) {
						case PERMITTED:
							permitted.add(requirement);
							break;
						case PERMITTED_WITH_COMMENT:
							permittedWithComment.add(requirement);
							break;
						default:
							break;							
					}
				}
			}, 
			KernelUserBean.MESSAGE_SELECT_AT_LEAST_ONE_ITEM, 
			SSMSMessages.class
		);

		if (usersScheduledForDeletion.isEmpty()) {
			logger.info("No certificates were scheduled for deletion.");
			return null;
		}

		deletionRequirementList = new ArrayList<VetoDeletionRequirements<KernelUserBase>>();
		if (!permitted.isEmpty()) {
			deletionRequirementList.add(permitted);
		}
		if (!permittedWithComment.isEmpty()) {
			deletionRequirementList.add(permittedWithComment);
		}

		if (deletionRequirementList.isEmpty()) {

			// All entries were prohibited
			// -> add veto message's for all entries
			for (VetoActionElement<KernelUserBase, VetoState> vetoActionElement : usersScheduledForDeletion) {

				String userId = vetoActionElement.getID().getUid();
				String userLoginId = vetoActionElement.getID().getUserLoginId();

				StringBuilder builder = new StringBuilder();
				Object[] args = null;
				for (VetoRequirement<VetoState> delReq : vetoActionElement.getRequirements()) {
					// do not add permitted_with_comment to this message list of prohibited veto items
					if (delReq.getMessage().equals(SSMSMessages.getMessage("kernel.user.deletion.comment.emptyComment", localeBean.getLocale(), args)) == false 
							&& delReq.getType().equals(VetoState.PROHIBITED)){
						builder.append(delReq.getMessage());						
					}
				}

				logger.warn("deletion of User [userId: "
						+ userId + ", userLoginId: " + userLoginId
						+ "] failed because of: " 
						+ builder.toString());

				RequestResults.addStatus(
						userId,
						RequestResults.STATE_NOK,
						MESSAGE_REMOVAL_OF_USER_FAILED, 
						userLoginId, builder.toString());
				
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_REMOVAL_OF_USER_FAILED,
						userLoginId, builder.toString());
			}
			return null;
		}

		return SSMSNavigationRules.DIALOG_CONFIRMATION_USER_DELETION.getKey();
	}



	/**
	 * Remove the selected certificate and gives appropriate response message on GUI.
	 * 
	 * @param event
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_removeUser(ReturnEvent event) {

		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {

			for (VetoActionElement<KernelUserBase, VetoState> vetoActionElement : usersScheduledForDeletion) {
			    String userId = vetoActionElement.getID().getUid();
				String userLoginId = vetoActionElement.getID().getUserLoginId();
				boolean userDeletionExceptionOccur = false;

				// FIXME: Veto-dialog:
				//        remove this line and use a more appropriate dialog for the confirmation
				vetoActionElement.setConfirmed(!VetoStateUtils.isActionProhibited(vetoActionElement));
				List<VetoRequirement<VetoState>> list = null;

				if (vetoActionElement.isConfirmed()) {

					try {
						list = userManager.deleteUser(userId);

					} catch (KernelUserException e) {

						// Remember that an exception has occurred (For example: The specific user did not exist)
						userDeletionExceptionOccur = true;
						logger.warn("deletion of User [userId: " + userId + ", " + userLoginId + "] failed", e);
						RequestResults.addStatus(
								userId,
								RequestResults.STATE_NOK,
								"application.text.error");

					}

				} else {
					// FIXME: veto-dialog: 
					//		  if the interface will be changed we could do this another way, 
					//        so for now we do it like that ...
					//        confirmation is not working, so if we are in the else than thats 
					//        because it was already prohibited
					list = vetoActionElement.getRequirements();
				}

				if (list != null) {

					StringBuilder builder = new StringBuilder();
					boolean deletionProhibited = false;
					for (VetoRequirement<VetoState> delReq : list) {

						if (delReq.getType() != VetoState.PERMITTED) {

							if (delReq.getType() == VetoState.PROHIBITED) {
								deletionProhibited = true;
							}

							builder.append(delReq.getMessage());
						}
					}

					if (deletionProhibited) {
						logger.warn("deletion of user ["
								+ userId+ ", " + userLoginId
								+ "] failed because of: " 
								+ builder.toString());
	
						RequestResults.addStatus(
								userId,
								RequestResults.STATE_NOK,
								MESSAGE_REMOVAL_OF_USER_FAILED, 
								userLoginId, builder.toString());
						
						jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_REMOVAL_OF_USER_FAILED,
								userLoginId, builder.toString());
					} else {
						logger.info("deletion of User [userId: " + userId + ", " + userLoginId + "] successful");
						jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, MESSAGE_REMOVED_USER,
								userLoginId);
                        userRemoved = true;
					}

				} else if (userDeletionExceptionOccur) { 
					logger.info("deletion of User [userId: " + userId + ", " + userLoginId + "] failed.");
					RequestResults.addStatus(
							userId,
							RequestResults.STATE_NOK,
							MESSAGE_REMOVAL_OF_USER_FAILED_WITHOUT_REASON,
							userLoginId);

					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_REMOVAL_OF_USER_FAILED_WITHOUT_REASON,
							userLoginId);
				} else {
					logger.info("deletion of User [userId: " + userId + ", " + userLoginId + "] successful");
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, MESSAGE_REMOVED_USER,
							userLoginId);
                    userRemoved = true;
				}
			}
		}
	}

	public String continueAction() {
        RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CONTINUE, null);
        return ConfirmationBean.CONTINUE;
    }

	public String cancel() {
        RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
        return ConfirmationBean.CANCEL;
	}

	public String getDescription(VetoDeletionRequirements<?> req) {
		return SSMSMessages.getMessage(MESSAGE_REQUIREMENT_STATE, localeBean.getLocale(), req.getState().name(), req.getSize());
	}

	public String getReasonDescription(VetoActionElement<?, VetoState> vetoActionElement) {

		StringBuilder builder = new StringBuilder();
		for (VetoRequirement<VetoState> delReq : vetoActionElement.getRequirements()) {

			if (delReq.getType() != VetoState.PERMITTED) {
				builder.append(delReq.getMessage());
				builder.append(SPACE_CHARACTER);
			}
		}

		if (VetoStateUtils.isActionProhibited(vetoActionElement)) {
			return SSMSMessages.getMessage(MESSAGE_REMOVAL_OF_USER_PROHIBITED, localeBean.getLocale(), builder.toString());
		} else {
			return SSMSMessages.getMessage(MESSAGE_REMOVAL_OF_USER_COMMENT, localeBean.getLocale(), builder.toString());
		}
	}
}
