package com.kobil.ssms.kernel.presentation.jsf.roles;

import java.io.Serializable;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Implements the operator add/change dialog logic.
 * 
 * @author Roman Trenda
 *
 */
@ConversationScoped
@Named("editRolesBean")
public class EditRolesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(EditRolesBean.class);

	public static final String MUST_ENTER_NEW_ROLE_NAME = "view.roleView.error.newRoleName.blank";
	public static final String ROLE_ADDED = "view.roleView.info.roleAdded";
	public static final String ROLE_ADDING_FAILED = "view.roleView.info.roleAddingFailed";
	public static final String ROLE_ADDING_FAILED_EXISTS = "view.roleView.info.roleAddingFailed.exists";
	public static final String ROLE_ADDING_FAILED_TOO_LONG = "view.roleView.info.roleAddingFailed.tooLong";
	public static final String ROLE_AND_PERMISSIONS_ADDING_FAILED = "view.roleView.info.roleAndPermissionAddingFailed";
	public static final String ROLE_SAVED = "view.roleView.info.roleSaved";
	public static final String ROLE_SAVE_FAILED = "view.roleView.info.roleSaveFailed";
	public static final String ROLE_SAVE_FAILED_NOT_EXISTS = "view.roleView.info.roleSaveFailed.notExists";
	public static final String ROLE_SAVE_FAILED_NEW_ROLE_EXISTS = "view.roleView.info.roleSaveFailed.newRoleExists";
	public static final String MODIFY_ROLE_NAME_INVALID ="view.roleView.info.roleSaveFailed.modifyroleNameInvalied";
	public static final String MODIFY_ROLE_NAME_TOO_SHORT ="view.roleView.info.roleSaveFailed.modifyroleNameTooShort";
	public static final String ADD_ROLE_NAME_INVALID ="view.roleView.info.roleSaveFailed.addroleNameInvalied";
	public static final String ADD_ROLE_NAME_TOO_SHORT ="view.roleView.info.roleSaveFailed.addroleNameTooShort";

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	private transient KernelRoleLogic kernelRoleLogic;

	@Inject
	private transient RolePermissionLogic rolePermissionLogic;

	@Inject
	RoleManagementBean roleManagementBean;

	private KernelRole selectedRole;

	private String oldRoleName;

	private String newRoleName;

	private boolean accessToAllUsers;

	private int editMode;

	private boolean isSaved;

	private List<KernelRole> availableRoles;

	/**
	 * if add role is used we need a seletitem for selected role from which to copy the permissions
	 */
	private int selectedRoleId;

	private boolean roleChanged;

	@PostConstruct
	public void init() {
		this.availableRoles = kernelRoleLogic.getKernelRoles();
		isSaved = false;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * Changes the name of a role. 
	 * 
	 * @return	
	 */
	public String action_renameRole() {
		LOGGER.info("renameRole");

		if (newRoleName == null || newRoleName.isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_NEW_ROLE_NAME);
			return null;
		}

		try {
			String oldRoleName = selectedRole.getRole();
			String newName = newRoleName.trim();
			kernelRoleLogic.modifyRole(selectedRole, newName, accessToAllUsers);

			LOGGER.info("Role [" + newName + "] saved successfully.");

			isSaved = true;
			roleChanged = true;
			// clean();
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, ROLE_SAVED, oldRoleName,
					newName);
		} catch (RolePermissionLogicException e) {
			LOGGER.warn("Rename role [" + selectedRole.toString() + "] to [" + newRoleName + "] failed with errorCode=" + e.getErrorCode().name(), e);
			if (e.getErrorCode() == RolePermissionErrorCode.ROLE_DOES_NOT_EXIST) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ROLE_SAVE_FAILED_NOT_EXISTS, selectedRole.getRole(), newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.NEW_ROLE_NAME_EXISTS) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ROLE_SAVE_FAILED_NEW_ROLE_EXISTS, selectedRole.getRole(), newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_NAME_INVALIED) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						MODIFY_ROLE_NAME_INVALID, selectedRole.getRole(), newRoleName);
			}else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_NAME_TOO_SHORT) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						MODIFY_ROLE_NAME_INVALID, selectedRole.getRole(), newRoleName);
			}else {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, ROLE_SAVE_FAILED,
						selectedRole.getRole(), newRoleName);
			}
		}

		return null;
	}

	/**
	 * Adds a new role. 
	 * 
	 * @return	
	 */
	public String action_addRole() {
		LOGGER.info("addRole");

		if (!checkNewRoleNameInput()) {
			return null;
		}

		try {
			String newName = newRoleName;
			LOGGER.info("Add new role with name=" + newRoleName);
			kernelRoleLogic.addRole(newRoleName, true, false, accessToAllUsers); // add a custom role (none system role)
			LOGGER.info("New role [" + newRoleName + "] added.");
			roleChanged = true;
			if (this.getSelectedRoleId() > 0) {
				LOGGER.info("Try to add role permissions of role id=" + this.getSelectedRoleId());
				// update role permissions according to selected role to copy the role permission assignments of
				List<KernelRole> newRoleList = kernelRoleLogic.getKernelRoles(newRoleName, true, false);
				if (newRoleList.isEmpty()) {
					throw new RolePermissionLogicException(RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
							ROLE_ADDING_FAILED);
				}
				KernelRole newRole = newRoleList.get(0);
				List<Permission> permsOfRoleToCopyFrom = rolePermissionLogic.getAssignedPermissionsOfRole(this
						.getSelectedRoleId());
				if (permsOfRoleToCopyFrom == null || permsOfRoleToCopyFrom.isEmpty()) {
					LOGGER.warn("Failed to add role permissions of role with id=" + this.selectedRoleId
							+ " to new role " + newRole.getRole() + ", id " + newRole.getId());
					throw new RolePermissionLogicException(RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
							ROLE_AND_PERMISSIONS_ADDING_FAILED);
				}
				List<KernelRolePermissionPK> newRolePermissions = new ArrayList<>();
				for (Permission copyPerm : permsOfRoleToCopyFrom) {
					newRolePermissions.add(new KernelRolePermissionPK(newRole.getId(), copyPerm.getName()));
				}
				try {
					rolePermissionLogic.addRolePermissions(newRolePermissions);
				} catch (RolePermissionLogicException re) {
					LOGGER.warn("Failed to add role permissions of role with id"
							+ this.getSelectedRoleId() + " to new role " + newRole.getRole() + ", id "
							+ newRole.getId() + ". Error: " + re.getMessage());
					throw new RolePermissionLogicException(RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED,
							ROLE_AND_PERMISSIONS_ADDING_FAILED);
				}
				rolePermissionLogic.triggerRolePermissionUpdate(Collections.singletonList(newRole.getId()));
				LOGGER.info("And add role permission assignments of role id "
						+ this.getSelectedRoleId() + " to new role [" + newRoleName + "] successful.");
			}
			// reset when successful
			clean();

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, ROLE_ADDED, newName);
		} catch (RolePermissionLogicException e) {
			LOGGER.warn("Adding role [" + newRoleName + "] failed with " + e.getErrorCode().name(), e);
			if (e.getErrorCode() == RolePermissionErrorCode.ROLE_EXISTS) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ROLE_ADDING_FAILED_EXISTS, newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.ADD_ROLE_PERMISSION_FAILED) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, e.getMessage(),
						newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_NAME_TOO_LONG) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ROLE_ADDING_FAILED_TOO_LONG, newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_NAME_INVALIED) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ADD_ROLE_NAME_INVALID, newRoleName);
			} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_NAME_TOO_SHORT) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						ADD_ROLE_NAME_TOO_SHORT, newRoleName);
			} else {
				LOGGER.warn("Adding new role [" + newRoleName + "] failed:", e);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, ROLE_ADDING_FAILED,
						newRoleName);
			}
		}

		return null;
	}

	public void checkUpdate(ReturnEvent event) {
		if (roleChanged) {
			roleChanged = false;
			roleManagementBean.reload();
		}
	}

	private void clean() {
		this.selectedRoleId = 0;
		this.selectedRole = null;
		this.newRoleName = null;
		this.oldRoleName = null;
		this.accessToAllUsers = false;
	}

	/**
	 * Checks the entered role name.
	 *  
	 * @return	True, if role name is ok, else false.
	 */
	private boolean checkNewRoleNameInput() {
		if (newRoleName == null || newRoleName.isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_NEW_ROLE_NAME);

			return false;
		}

		return true;
	}

	/**
	 * Cancel the add or change of a push notification configuration.
	 * 
	 * @return	null
	 */
	public String action_cancel() {
		selectedRole = null;
		selectedRoleId = 0;
		newRoleName = null;

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
		return ConfirmationBean.CANCEL;
	}

	/**
	 * @return the role
	 */
	public KernelRole getSelectedRole() {
		return selectedRole;
	}

	/**
	 * @param role the role to set
	 */
	public void setSelectedRole(KernelRole role) {
		this.selectedRole = role;
		this.newRoleName = role.getRole();
		this.accessToAllUsers = role.isAccessToAllUsers();
	}

	/**
	 * @return the oldRoleName
	 */
	public String getOldRoleName() {
		return oldRoleName;
	}

	/**
	 * @param oldRoleName the oldRoleName to set
	 */
	public void setOldRoleName(String oldRoleName) {
		this.oldRoleName = oldRoleName;
	}

	/**
	 * @return the newRoleName
	 */
	public String getNewRoleName() {
		return newRoleName;
	}

	/**
	 * @param newRoleName the newRoleName to set
	 */
	public void setNewRoleName(String newRoleName) {
		this.newRoleName = newRoleName;
	}

	/**
	 * Gets all available roles.
	 * 
	 * @return A list of all available roles.
	 */
	public List<KernelRole> getAvailableRoles() {
		return this.availableRoles;
	}

	public int getEditMode() {
		return editMode;
	}

	public void setEditMode(int editMode) {
		this.editMode = editMode;
	}

	/**
	 * @return the role
	 */
	public int getSelectedRoleId() {
		return selectedRoleId;
	}

	/**
	 * @param role the role to set
	 */
	public void setSelectedRoleId(int roleId) {
		this.selectedRoleId = roleId;
	}

	// private KernelRole getKernelRoleByIdFromAvailable(int roleId){
	// for(KernelRole role : this.availableRoles) {
	// if (role.getId() == roleId) {
	// return role;
	// }
	// }
	// return null;
	// }

	public boolean isAccessToAllUsers() {
		return accessToAllUsers;
	}

	public void setAccessToAllUsers(boolean accessToAllUsers) {
		this.accessToAllUsers = accessToAllUsers;
	}

	/**
	 * @return the isSaved
	 */
	public boolean isSaved() {
		return isSaved;
	}

	/**
	 * @param isSaved the isSaved to set
	 */
	public void setSaved(boolean isSaved) {
		this.isSaved = isSaved;
	}
}
