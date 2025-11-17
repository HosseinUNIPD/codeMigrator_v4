package com.kobil.ssms.kernel.presentation.jsf.roles;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException.RolePermissionErrorCode;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * This bean controls the creation of role certificates.
 * 
 * @author DM KOBIL Systems GmbH
 */
@Named("roleManagementBean")
@ApplicationScoped
public class RoleManagementBean extends AbstractSearchFilterBean implements Serializable {

	private static final Logger logger = Logger.getLogger(RoleManagementBean.class);

	private static final String DEFAULT_SELECTED = "*";
	public static final String FILTERS = "kernelRole.filters";
	public static final String FILTER_GROUP = "kernelRole.filterGroup";

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.kernelRole.error.dataRetrievalFailed";

	private static final String MESSAGE_SELECT_AT_LEAST_ONE_ROLE = "view.roleView.warning.selectOne.text";
	private static final String ROLE_ACTIVATED = "view.roleView.info.roleActivated";
	private static final String ROLE_ACTIVATEDROLE = "view.roleView.info.roleActivatedRole";// with role info
	private static final String ROLE_DEACTIVATED = "view.roleView.info.roleDeactivated";
	private static final String ROLE_DEACTIVATEDROLE = "view.roleView.info.roleDeactivatedRole";// with role info
	private static final String ROLE_DEACTIVATE_FAILED_ASSIGNED = "view.roleView.info.roleDeactivateFailedAssigned";
	private static final String ROLE_DEACTIVATING_FAILED_ASSIGNED = "view.roleView.info.roleDeactivatingFailedAssigned"; // with
																															// role
																															// info
	private static final String ROLE_DELETED = "view.roleView.info.roleDeleted";
	private static final String ROLE_DELETING_FAILED = "view.roleView.info.roleDeletingFailed";// with role info
	private static final String ROLE_DELETING_FAILED_REASONSYSTEMROLE = "view.roleView.info.roleDeletingFailed.isSystemRoleReason";// with
																																	// role
																																	// info
	private static final String DELETING_FAILED_REASONSYSTEMROLE = "view.roleView.info.roleDeleteFailed.isSystemRoleReason";
	private static final String ROLE_DELETING_FAILED_ASSIGNED = "view.roleView.info.roleDeletingFailed.roleAssigned"; // with role info
	private static final String DELETING_FAILED_ASSIGNED = "view.roleView.info.roleDeleteFailed.roleAssigned";
	private static final String ROLE_DELETING_FAILED_HASPERMISSIONS = "view.roleView.info.roleDeletingFailed.roleHasPermissions";// with role info
	private static final String ROLE_DELETING_FAILED_HASUSERASSIGNED = "view.roleView.info.roleDeletingFailed.roleHasUsersAssigned"; // with role info
	private static final String ROLE_DELETE_FAILED_HASUSERASSIGNED = "view.roleView.info.roleDeleteFailed.roleHasUsersAssigned";
	private static final String DELETING_FAILED_HASPERMISSIONS = "view.roleView.info.roleDeleteFailed.roleHasPermissions";
	private static final String DELETE_ROLE_IS_USERROLE_FORBIDDEN = "view.roleView.info.deleteRoleIsUserRoleForbidden";
	private static final String DELETEING_ROLE_IS_USERROLE_FORBIDDEN = "view.roleView.info.deleteingRoleIsUserRoleForbidden"; // with role info
	private static final String ROLE_ALREADY_ACTIVE = "view.roleView.info.alreadyActive";
	private static final String ROLE_ALREADY_ACTIVEROLE = "view.roleView.info.alreadyActiveRole"; // with role info
	private static final String ROLE_ALREADY_DEACTIVE = "view.roleView.info.alreadyDeactive";
	private static final String ROLE_ALREADY_DEACTIVEROLE = "view.roleView.info.alreadyDeactiveRole"; // with role info
	private static final String ROLE_DOES_NOT_EXIST = "view.roleView.info.roleDoesNotExistRole"; // with role info
	private static final String DEACTIVATEING_ROLE_IS_USERROLE_FORBIDDEN = "view.roleView.info.deactivatingRoleIsUserRoleForbidden";// with
																																	// role
																																	// info
	private static final String DEACTIVATE_ROLE_IS_USERROLE_FORBIDDEN = "view.roleView.info.deactivateRoleIsUserRoleForbidden";

	private static final String STATE_OK = "application.icon.ok";

	private static final long serialVersionUID = 1L;

	/**
	 * role search term of the table search input field
	 */
	private String selectedRoleName;

	/**
	 * list of all searched roles in role table (according to filters)
	 */
	private List<KernelRole> kernelRoleList = new ArrayList<KernelRole>();
	private List<KernelRole> groups = new ArrayList<KernelRole>();

	@PostConstruct
	public void init() {
		setSortBy("role");
	}

	@Override
	public void reload() {
		reloadData();
	}

	private KernelRole selectedKernelRole;

	/**
	 * id of the selected role in role table
	 */
	private Integer selectedRoleID;

	@Inject
	transient RolePermissionAssignment rolePermissionAssignment;

	@Inject
	transient UserSession userSession;

	@Inject
	transient KernelRoleLogic kernelRoleLogic;

	@Inject
	transient RolePermissionLogic rolePermissionLogic;

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	transient LocaleBean localeBean;

	@Inject
	private EditRolesBean editRolesBean;

	private ComponentReference<UIXTable> table;

	private ComponentReference<UIXComponent> messageDisplay;

	private boolean updated = false;

	public boolean isUpdated() {
		return updated;
	}

	public void setUpdated(boolean updated) {
		this.updated = updated;
	}

	@Override
	protected String getPageFlowFilterCollectionKey() {
		return FILTERS;
	}

	@Override
	protected String getPageFlowFilterGroupKey() {
		return FILTER_GROUP;
	}

	@Override
	protected void setSelectedElements(Object o) {
		setSelectedRoleName((String) o);
	}

	public void setDataTable(UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	@Override
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_ROLE;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getDataTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {
		UsableSearchFilter roleNameFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
				KernelViewConstants.VIEW_ROLE, KernelRole_.role, FilterConditionType.EQUALS, selectedElement);
		addFilter(roleNameFilter, true);

		setLogicalConnector(LogicalOperators.OR);
	}

	@Override
	public String getSelectedDefault() {
		return this.getSelectedRoleName();
	}

	public void setSelectedRoleName(String selectedRoleName) {
		this.selectedRoleName = selectedRoleName;
	}

	public String getSelectedRoleName() {
		return (this.selectedRoleName == null || this.selectedRoleName.isEmpty()) ? DEFAULT_SELECTED
				: this.selectedRoleName;
	}

	/**
	 * @return the selectedRoleID
	 */
	public Integer getSelectedRoleID() {
		return selectedRoleID;
	}

	/**
	 * @param selectedRoleID the selectedRoleID to set
	 */
	public void setSelectedRoleID(Integer selectedRoleID) {
		this.selectedRoleID = selectedRoleID;
	}

	/**
	 * @return the selectedKernelRole
	 */
	public KernelRole getSelectedKernelRole() {
		return selectedKernelRole;
	}

	/**
	 * @param selectedKernelRole the selectedKernelRole to set
	 */
	public void setSelectedKernelRole(KernelRole selectedKernelRole) {
		this.selectedKernelRole = selectedKernelRole;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	public List<KernelRole> getRoles() {
		return this.kernelRoleList;
	}

	/**
	 * result indicators in table view column
	 * @return
	 */
	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}


	@Override
	public boolean isDataExists() {
		return kernelRoleList.size() > 0;
	}

	/**
	 * This method calls the logic layer to retrieve the filtered data from the database.
	 * 
	 * SideEffects:
	 * - if no filter was given the default filters are created and used
	 * 
	 * - certain elements will be triggered for re rendering
	 *   + data table
	 *   + filter display
	 *   + message display
	 * 
	 * - if the data exceeded the MaxLoad capacity a message will be added to the context
	 * - if the retrieval of the data failed a message will be added to the context
	 * 
	 * Note:
	 * !!! This method should only be called by the SSMSPhaseControlBean !!!
	 * !!! once per life cycle - at the beginning of the render phase    !!!
	 *
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_VIEW, messageFaces = MessagingStrategy.FACES_MESSAGE)
	public void reloadData() {
		logger.info("reload of role data");

		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			kernelRoleList.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				groups.clear();
				logger.debug("retrieving filter informations");

				FilterCollection<UsableSearchFilter> roleFilter = this.getFilterCollection();

				if (roleFilter == null || roleFilter.isEmpty()) {
					addDefaultFilter();
					roleFilter = this.getFilterCollection();

					assert (roleFilter != null);

					logger.debug("no filters found - use default filters: " + roleFilter.toString());

				} else {
					logger.debug("use predefined filters: " + roleFilter.toString());
				}

				JPASortingColumnInfo jpaSortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());

				// If sorted field dose not exists in FiltersForView for current table so need to create jpaSortingColumnInfo manually
				if (jpaSortingColumnInfo == null) {
				    if ("accessToAllUsers".equals(getSortBy())) {
                        jpaSortingColumnInfo = new JPASortingColumnInfo(new JPAFilterColumnInfo(KernelRole_.accessToAllUsers, FilterType.BOOLEAN), isAscending());
                    }
                }
				RangeResponse<KernelRole> rangeResult = kernelRoleLogic.getRoleList(roleFilter, false, rangeParams, jpaSortingColumnInfo);
                groups = rangeResult.getValues();
				logger.info("Number of paged role data: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}

			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			kernelRoleList = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found role data: " + this.kernelRoleList.size());
		} catch (RolePermissionLogicException e) {
			logger.warn("Reloading of kernel role data has failed", e);

			// clear the old data
			this.kernelRoleList.clear();

			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getFilterGroup());
		jsfKernelBean.addPartialTarget(getMessageDisplay());
		addPartialTarget(pagerBean.getPagerData());
	}

	/**
	 * after successful rename of the role the success information has to be set at the selected user
	 * in data table 
	 * @param event
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_renameRole(ReturnEvent event) {
		
		// End the conversation
		if (!conversation.isTransient()) {
			conversation.end();
		}
		
		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {
			// get selected user from the PageFlowScope which is set in the jsp site which this bean manages
			Map<String, Object> pageFlow = jsfKernelBean.getPageFlowScope();

			this.setSelectedRoleID((Integer) pageFlow.get("selectedRoleID"));
			RequestResults.addStatus(this.getSelectedRoleID(), STATE_OK);
			addDefaultFilter();
		}
		editRolesBean.checkUpdate(event);
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_openEditRolesDialog() {
		if (conversation.isTransient()) {
			conversation.begin();
		}

		return SSMSNavigationRules.DIALOG_EDIT_ROLES.getKey();
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_returnEditRolesDialog(ReturnEvent event) {

		// End the conversation
		if (!conversation.isTransient()) {
			conversation.end();
		}
		editRolesBean.checkUpdate(event);
	}	

	/**
	 * Removes a role. 
	 * 
	 * @return	
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_removeRole() {
		logger.info("removeRole");

		jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<KernelRole>() {

			@Override
			public void process(KernelRole selectedRole) {
				String errmsg = " ";
				try {
					if (selectedRole.getId() == userSession.getRole().getId()) {
						throw new RolePermissionLogicException(
								RolePermissionErrorCode.DELETE_ROLE_IS_USERROLE_FORBIDDEN, "");
					} else if (selectedRole.isSystemRole()) {
						// check whether the role has assigned permissions
						throw new RolePermissionLogicException(RolePermissionErrorCode.DELETE_SYSTEMROLE_FORBIDDEN, "");
					} else {
						kernelRoleLogic.removeRole(selectedRole);

						logger.info("Role [" + selectedRole.getRole() + "] deleted.");
						addFacesMessage(FacesMessage.SEVERITY_INFO, ROLE_DELETED, selectedRole.getRole());
					}
				} catch (RolePermissionLogicException e) {
					logger.warn("Deleting role [" + selectedRole.getRole() + "] failed.", e);
					if (e.getErrorCode() == RolePermissionErrorCode.ROLE_ASSIGNED) {
						// Append exception deletion to jsf message. get localized message
						errmsg += SSMSMessages.getMessage(ROLE_DELETING_FAILED_ASSIGNED, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								DELETING_FAILED_ASSIGNED);
					} else if (e.getErrorCode() == RolePermissionErrorCode.DELETE_SYSTEMROLE_FORBIDDEN) {
						errmsg += SSMSMessages.getMessage(ROLE_DELETING_FAILED_REASONSYSTEMROLE,
								localeBean.getLocale(), selectedRole.getRole());
						// RequestResults.addStatus(selectedRole.getId(),
						// RequestResults.STATE_NOK, ROLE_DELETING_FAILED_REASONSYSTEMROLE, selectedRole.getRole()); //
						// error the arg will not be displayed any more with new trinidad, only its reference
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								DELETING_FAILED_REASONSYSTEMROLE);
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_DOES_NOT_EXIST) {
						addFacesMessage(FacesMessage.SEVERITY_INFO, ROLE_DELETED, selectedRole.getRole());
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_HAS_ASSIGNED_PERMISSIONS) {
						errmsg += SSMSMessages.getMessage(ROLE_DELETING_FAILED_HASPERMISSIONS, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								DELETING_FAILED_HASPERMISSIONS);
					} else if (e.getErrorCode() == RolePermissionErrorCode.DELETE_ROLE_IS_USERROLE_FORBIDDEN) {
						errmsg += SSMSMessages.getMessage(DELETEING_ROLE_IS_USERROLE_FORBIDDEN, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								DELETE_ROLE_IS_USERROLE_FORBIDDEN);
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_HAS_ASSIGNED_USERS) {
						errmsg += SSMSMessages.getMessage(ROLE_DELETING_FAILED_HASUSERASSIGNED, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								ROLE_DELETE_FAILED_HASUSERASSIGNED);
					} else {
						errmsg = SSMSMessages.getMessage(ROLE_DELETING_FAILED, localeBean.getLocale(),
								selectedRole.getRole());
					}
					addFacesTextMessage(FacesMessage.SEVERITY_ERROR, errmsg);
				}
			}
		}, MESSAGE_SELECT_AT_LEAST_ONE_ROLE, getMessageClass());

		return null;
	}

	/**
	 * Activate a role. 
	 * 
	 * @return	
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_activateRole() {
		logger.info("activateRole");

		jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<KernelRole>() {

			@Override
			public void process(KernelRole selectedRole) {
				String errmsg = " ";
				try {
					// check whether the role is already active
					if (selectedRole.isActive()) {
						throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ALREADY_ACTIVE, "");
					}
					kernelRoleLogic.activateRole(selectedRole, true);
					addFacesMessage(FacesMessage.SEVERITY_INFO, ROLE_ACTIVATEDROLE,	selectedRole.getRole());
					RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_OK, ROLE_ACTIVATED);
					updated = true;
					logger.info("activateRole done");
				} catch (RolePermissionLogicException e) {
					logger.warn("Activating role failed: " + selectedRole.toString(), e);
					if (e.getErrorCode() == RolePermissionErrorCode.ROLE_ALREADY_ACTIVE) {
						// Append exception deletion to jsf message. get localized message
						errmsg += SSMSMessages.getMessage(ROLE_ALREADY_ACTIVEROLE, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK, ROLE_ALREADY_ACTIVE);
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_DOES_NOT_EXIST) {
						errmsg += SSMSMessages.getMessage(ROLE_DOES_NOT_EXIST, localeBean.getLocale(),
								selectedRole.getRole());
					}
					addFacesTextMessage(FacesMessage.SEVERITY_ERROR, errmsg);
				}
			}

		}, MESSAGE_SELECT_AT_LEAST_ONE_ROLE, getMessageClass());

		checkUpdate();

		return null;
	}

	public void checkUpdate() {
		if (updated) {
			updated = false;
			reloadData();
		}
	}
	/**
	 * Deactivate a role. 
	 * 
	 * @return	
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_ROLE_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_deactivateRole() {
		logger.info("deactivateRole");

		jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<KernelRole>() {

			@Override
			public void process(KernelRole selectedRole) {
				String errmsg = " ";
				try {
					if (selectedRole.getId() == userSession.getRole().getId()) {
						// check whether the role to delete is the user role. This would cause GUI display reload
						// problems
						throw new RolePermissionLogicException(
								RolePermissionErrorCode.DEACTIVATE_ROLE_IS_USERROLE_FORBIDDEN, "");
					} else if (!selectedRole.isActive()) {
						// check whether the role is already active
						throw new RolePermissionLogicException(RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE, "");
					}
					kernelRoleLogic.deactivateRole(selectedRole, true);
					addFacesMessage(FacesMessage.SEVERITY_INFO, ROLE_DEACTIVATEDROLE, selectedRole.getRole());
					RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_OK, ROLE_DEACTIVATED);
					updated = true;
					logger.info("deactivateRole done");
				} catch (RolePermissionLogicException e) {
					logger.warn("Deactivating role failed: " + selectedRole.toString(), e);
					if (e.getErrorCode() == RolePermissionErrorCode.ROLE_ALREADY_DEACTIVE) {
						// Append exception deletion to jsf message. get localized message
						errmsg += SSMSMessages.getMessage(ROLE_ALREADY_DEACTIVEROLE, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK, ROLE_ALREADY_DEACTIVE);
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_ASSIGNED) {
						errmsg += SSMSMessages.getMessage(ROLE_DEACTIVATING_FAILED_ASSIGNED, localeBean.getLocale(),
								selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								ROLE_DEACTIVATE_FAILED_ASSIGNED);
					} else if (e.getErrorCode() == RolePermissionErrorCode.ROLE_DOES_NOT_EXIST) {
						errmsg += SSMSMessages.getMessage(ROLE_DOES_NOT_EXIST, localeBean.getLocale(),
								selectedRole.getRole());
					} else if (e.getErrorCode() == RolePermissionErrorCode.DEACTIVATE_ROLE_IS_USERROLE_FORBIDDEN) {
						errmsg += SSMSMessages.getMessage(DEACTIVATEING_ROLE_IS_USERROLE_FORBIDDEN,
								localeBean.getLocale(), selectedRole.getRole());
						RequestResults.addStatus(selectedRole.getId(), RequestResults.STATE_NOK,
								DEACTIVATE_ROLE_IS_USERROLE_FORBIDDEN);
					}
					addFacesTextMessage(FacesMessage.SEVERITY_ERROR, errmsg);
				}
			}

		}, MESSAGE_SELECT_AT_LEAST_ONE_ROLE, getMessageClass());

		checkUpdate();

		return null;
	}
}
