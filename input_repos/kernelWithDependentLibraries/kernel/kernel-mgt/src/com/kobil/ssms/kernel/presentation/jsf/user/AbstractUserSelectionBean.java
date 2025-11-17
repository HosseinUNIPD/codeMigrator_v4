package com.kobil.ssms.kernel.presentation.jsf.user;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;


/** 
 * @author skulessa
 * @author agoerlitz
 * @author Markus Alberstadt / KOBIL Systems GmbH
 */
public abstract class AbstractUserSelectionBean<T> implements Serializable {

	protected static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(AbstractUserSelectionBean.class);
	
	protected String userNameInput;
	protected String filteredUsername;
	protected String selectedUser;
	protected List<T> selectableUsers = new ArrayList<T>();
	
	private ComponentReference<UIXComponent> messageDisplay;

	private ComponentReference<UIXComponent> inputGroup;
	
	private boolean displayMessage = false;

	@Inject
	protected JSFKernelBean jsfKernelBean; 

	public String getUserInputMessage() {
		if (displayMessage == false && userNameInput != null && userNameInput.isEmpty() == false) {
			displayMessage = true;
			if (this.selectableUsers.isEmpty()) {
				addEnteredUserDoesNotExistFacesMessage();
			} else {
				addSelectUserFacesMessage();
			}

			jsfKernelBean.addPartialTarget(getMessageDisplay());
		}

		return null;
	}
	
	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}
	
	public UIXComponent getInputGroup() {
		return inputGroup == null ? null : this.inputGroup.getComponent();
	}
	
	public void setInputGroup(UIXComponent inputGroup) {
		this.inputGroup = ComponentReference.newUIComponentReference(inputGroup);
	}
	
	public boolean isSelectableUsersAvailable() {
		return !this.selectableUsers.isEmpty();
	}
	
	public String getUserNameInput() {
		return userNameInput;
	}

	public void setUserNameInput(String uid) {
		this.userNameInput = uid;
	}
	
	public String getSelectedUser() {
		return selectedUser;
	}
	
	public void setSelectedUser(String selectedUser) {
		this.selectedUser = selectedUser;
	}
	
	public List<T> getSelectableUsers() {
		return selectableUsers;
	}
	
	public boolean isUserSelected() {
		return this.selectedUser != null && !this.selectedUser.isEmpty();
	}
	
	protected abstract Class<?> getMessageClass();
	
	protected abstract void addEnteredUserIsBlankFacesMessage();
	
	protected abstract void addEnteredUserDoesNotExistFacesMessage();
	
	protected abstract void addSelectUserFacesMessage();
	
	protected abstract void addDatabaseAccessFailedFacesMessage();
	
	protected abstract List<T> findMatchingUserNames() throws Exception;
	
	protected abstract String resolveUserName(T user);
	
	public void resetUserSelection() {
		this.filteredUsername = null;
		this.userNameInput = null;
		this.selectedUser = null;
		this.selectableUsers = new ArrayList<T>();
		displayMessage = false;
	}
	
	public void action_reloadUser() {
		logger.info("reloadUser");
		displayMessage = false;
		
		if (userNameInput == null || userNameInput.isEmpty()) {
			this.filteredUsername = null;
			this.selectedUser = null;
			this.selectableUsers = new ArrayList<T>();
			
			displayMessage = true;
			addEnteredUserIsBlankFacesMessage();
		} else if (filteredUsername == null || filteredUsername.equals(userNameInput) == false) {
			try {
				this.selectableUsers.clear();
				this.selectableUsers = findMatchingUserNames();
				if (this.selectableUsers.isEmpty()) {
					this.selectedUser = null;
				} else {
					this.selectedUser = resolveUserName(this.selectableUsers.get(0));
				}

				logger.info("User list retrieved for pattern ("+ userNameInput + "*) - result size: " + this.selectableUsers.size());
				this.filteredUsername = userNameInput;
			} catch (Exception e) { // this is on purpose!
				logger.warn("The retrieval of the user list failed", e);

				this.filteredUsername = null;
				this.selectedUser = null;
				this.selectableUsers = new ArrayList<T>();

				displayMessage = true;
				addDatabaseAccessFailedFacesMessage();
			}
		}

		jsfKernelBean.addPartialTarget(getMessageDisplay());
		jsfKernelBean.addPartialTarget(getInputGroup());
	}

	public void action_confirmDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(
				ConfirmationBean.OK, null);
	}

	public void action_cancelDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(
				ConfirmationBean.CANCEL, null);
	}
}
