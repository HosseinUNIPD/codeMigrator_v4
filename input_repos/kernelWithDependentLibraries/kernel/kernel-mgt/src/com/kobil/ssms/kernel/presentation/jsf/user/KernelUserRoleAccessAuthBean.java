package com.kobil.ssms.kernel.presentation.jsf.user;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.model.RowKeySet;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUserRoleMgt;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogicException;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Tarana Desai
 *
 */
@Named("kernelUserRoleAccessAuthBean")
@ConversationScoped
public class KernelUserRoleAccessAuthBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelUserRoleAccessAuthBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.users.error.dataRetrievalFailed";

	public static final String SELECTED_ROLES = "SELECTED_ROLES";

	private String selectedUserId;

	private List<SelectItem> roles = new ArrayList<SelectItem>();

	private List<Integer> selectedRoleIds;
	
	@Inject
	private transient KernelRoleLogic kernelRoleLogic;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	private transient UserRoleMgtLogic userRoleMgtLogic;
	
	@Inject
	private transient KernelUserBean kernelUserBean;

	@PostConstruct
	public void init() {
		reloadRoles();
	}
	
	private void reloadRoles() {
		logger.info("reloadRoles");

		List<KernelRole> kernelRoles = null;
		try {
			kernelRoles = kernelRoleLogic.getAllRoles(false);
		} catch (RolePermissionLogicException e) {
			logger.warn("Cannot load kernel roles.", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					MESSAGE_DATA_RETRIEVAL_FAILED);
			roles.clear();
			return;
		}
		
		// add assigned roles which were set to "access to all users" state meanwhile (these roles are
		// not included in the returned roles when calling getAllRoles(false)
		UIXTable table = kernelUserBean.getDataTable();
		RowKeySet keys = table.getSelectedRowKeys();
		if (keys != null) {
			for (Object o : keys) {
				table.setRowKey(o);
				KernelUser selectedUser = (KernelUser) table.getRowData();

				if (selectedUser != null && selectedUser.getUserRoles() != null) {
					for (KernelUserRoleMgt kernelUserRoleManagement : selectedUser.getUserRoles()) {
						if (kernelUserRoleManagement != null) {
							addKernelRoleToRoles(kernelRoles, kernelUserRoleManagement.getKernelRole());
						}
					}
				}
			}
		}

		roles.clear();

		for (KernelRole role : kernelRoles) {
			roles.add(new SelectItem(role.getId(), role.getRole()));
		}

		logger.info("reloadRoles done");
	}
	
	/**
	 * Adds a role to list of roles if it does not exist already.
	 * 
	 * @param kernelRoles
	 * @param kernelRole
	 */
	private void addKernelRoleToRoles(List<KernelRole> kernelRoles, KernelRole kernelRole) {
		if (kernelRoles == null || kernelRole == null) {
			return;
		}
		
		for (KernelRole role : kernelRoles) {
			if (role.getRole().equals(kernelRole.getRole())) {
				return;
			}
		}
		
		kernelRoles.add(kernelRole);
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_roleAccessAuthorization() {
		Map<Object, Object> returnParameter = new HashMap<Object, Object>();
		returnParameter.put(SELECTED_ROLES, selectedRoleIds);

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CONTINUE, returnParameter);
	}

	public List<SelectItem> getRoles() {
		return roles;
	}

	public void setRoles(List<SelectItem> roles) {
		this.roles = roles;
	}

	public List<Integer> getSelectedRoleIds() {
		return selectedRoleIds;
	}

	public void setSelectedRoleIds(List<Integer> selectedRoleIds) {
		this.selectedRoleIds = selectedRoleIds;
	}

	public String getSelectedUserId() {
		return selectedUserId;
	}

	public void setSelectedUserId(String selectedUserId) {
		this.selectedUserId = selectedUserId;
		if (selectedUserId != null && !selectedUserId.isEmpty()) {
			try {
				selectedRoleIds = userRoleMgtLogic.getAuthorizedRoleIds(selectedUserId);
			} catch (UserRoleMgtLogicException e) {
				logger.error("Cannot load role access authorization for selected users[" + selectedUserId + "].", e);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						MESSAGE_DATA_RETRIEVAL_FAILED);
				roles.clear();
			}
		}
	}
}
