package com.kobil.ssms.kernel.presentation.jsf.user;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.RowKeySet;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.KernelUserException.ErrorCode;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogicException;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogicException.UserRoleMgtErrorCode;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.JSFModule;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.RequestStatuses;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.common.EntityMode;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Tarana Desai
 *
 */
@Named("kernelUserBean")
@SessionScoped
public class KernelUserBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelUserBean.class);

	private static final String MESSAGE_APPLICATION_TEXT_ERROR = "application.text.error";
	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.users.error.dataRetrievalFailed";
	static final String MESSAGE_SELECT_AT_LEAST_ONE_ITEM = "view.users.warning.selectOne.text";
	private static final String STATE_OK = "application.icon.ok";
	private static final String MESSAGE_USER_ADDED = "dialog.user.info.user.added";
	private static final String MESSAGE_USER_NOT_ADDED = "dialog.user.error.user.notadded";
	private static final String MESSAGE_USER_INVALID = "dialog.user.error.user.invalid";
	private static final String MESSAGE_USER_ALREADY_EXISTS = "dialog.user.error.user.already.exists";
	private static final String MESSAGE_USER_SAVED = "dialog.user.info.user.saved";
	private static final String MESSAGE_USER_NOT_FOUND = "dialog.user.error.userNotFound";
	private static final String MESSAGE_USER_NOT_SAVED = "dialog.user.error.userNotSaved";
	private static final String MESSAGE_USERID_CHANGE_NOT_ALLOWED = "dialog.user.error.userIDChangeNotAllowed";
	private static final String DEFAULT_SELECTED = "*";
	private static final String FILTERS = "kernelUser.filters";
	private static final String FILTER_GROUP = "kernelUser.filterGroup";
	private static final String MESSAGE_ROLE_DOES_NOT_EXIST = "view.users.error.roleNotExist";
	private static final String MESSAGE_FAILED_GETTING_ROLE = "view.users.error.failedGettingRole";
	private static final String MESSAGE_USER_ALREADY_HAS_NO_ACCESS_AUTH = "view.users.error.userAlreadyHasNoAccessAuth";
	private static final String MESSAGE_USER_ALREADY_HAS_NO_ACCESS_AUTH_ID = "view.users.error.userAlreadyHasNoAccessAuth.withid";
	private static final String MESSAGE_USER_ROLE_ACCESS_SET_OK_ID = "view.users.info.set.roleaccess.ok.withid";
	private static final String COMMA_CHAR = ",";
	private static final String SPACE_CHAR = " ";
	private static final String MESSAGE_USER_WITHOUT_ASSIGNED_MODULES ="view.users.warn.assigned.modules.no.withid";
	
	private ComponentReference<UIXTable> table;

	private ComponentReference<UIXComponent> messageDisplay;

	private String selectedUser;

	private String selectedUserID;

	private String oldUserLoginID;
	
	private String newUserLoginID;
	
	private EntityMode mode = EntityMode.ADD;

	private List<KernelUser> users = new ArrayList<KernelUser>();
	private List<KernelUser> groups = new ArrayList<KernelUser>();

	private boolean userAdded = false;


	@Inject
	private transient UserManager userManager;

	@Inject
	private transient UserRoleMgtLogic userRoleMgtLogic;

	@Inject
	private transient KernelUserRoleAccessAuthBean kernelUserRoleAccessAuthBean;
	
	@Inject
	private transient RenameUserLogic renameUserLogic;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	@Any
	transient Instance<JSFModule> allModules;

	@Inject
	private KernelUserDeletionBean kernelUserDeletionBean;

    @Override
    public void reload() {
        reloadUsers();
    }

	@Override
	public boolean isDataExists() {
		return users.size() > 0;
	}

	@PostConstruct
	public void init() {
        setSortBy("userLoginId");
	}

	private void setDefaultToAllInputParameter() {
		this.selectedUserID = null;
		this.newUserLoginID = null;
		this.oldUserLoginID = null;
		this.mode = EntityMode.ADD;
	}

	private CombinedFilter createCombinedFilter() {

		FilterCollection<UsableSearchFilter> userFilter = this.getFilterCollection();
		if (userFilter == null || userFilter.isEmpty()) {

			addDefaultFilter();

			userFilter = this.getFilterCollection();
			if (userFilter == null) {
				userFilter = new FilterCollection<UsableSearchFilter>(LogicalOperators.AND);
			}
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, userFilter);

		return cFilter;
	}

	public void reloadUsers() {
		logger.info("reload users");

		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			users.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				groups.clear();
				CombinedFilter userFilter = createCombinedFilter();
                JPASortingColumnInfo jpaSortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());
				RangeResponse<KernelUser> rangeResult = userManager.getKernelUsersWithRoles(userFilter, rangeParams, jpaSortingColumnInfo);
				groups = rangeResult.getValues();
				logger.info("Number of paged users: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}
			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			users = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found users: " + this.users.size());
		} catch (KernelUserException e) {
			logger.warn("Reloading of users has failed", e);

			// clear the old data
			this.users.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		addPartialTarget(getDataTable());
		addPartialTarget(getFilterGroup());
		addPartialTarget(getMessageDisplay());
		addPartialTarget(pagerBean.getPagerData());
	}

	public void returnListener_removeUser(ReturnEvent event) {
		kernelUserDeletionBean.returnListener_removeUser(event);
		if (kernelUserDeletionBean.isUserRemoved()) {
			kernelUserDeletionBean.setUserRemoved(false);
			reloadUsers();
		}
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_prepareUserDialog() {
        RequestStatuses.preventDataReload();
		setDefaultToAllInputParameter();
		return SSMSNavigationRules.DIALOG_USER.getKey();
	}

	public String action_prepareUserModulesDialog(String id) {
		RequestStatuses.preventDataReload();
		setSelectedUserID(id);
		return SSMSNavigationRules.DIALOG_USER_MODULES.getKey();
	}

	/**
	 * Adds the given user into the database.
	 * 
	 * @return {@link UMUsersBean#OUTCOME}
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_addUser() {
		logger.info("addUser");

		try {
			if (userManager.addUser(getNewUserLoginID()) != null) {
                userAdded = true;
                String message = "User [userId: " + getNewUserLoginID() + "] added.";
				logger.info(message);
				RequestResults.addStatus(getNewUserLoginID(), STATE_OK);

				addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_USER_ADDED, getNewUserLoginID());
			} else {
				logger.warn("User already exists [userId: " + getNewUserLoginID()+ "]");
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_ALREADY_EXISTS, getNewUserLoginID());
			}
		} catch (KernelUserException e) {
			logger.warn("Exception during adding user", e);

			if (e.getErrorCode() == ErrorCode.USERID_INVALID) {
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_INVALID, getNewUserLoginID());

			} else {
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_NOT_ADDED, getNewUserLoginID());
			}
		} catch (PersistenceException e) {
			logger.warn("Exception during adding user", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_NOT_ADDED);
		}

		setNewUserLoginID(null);
	}
	
	public void setUserForModification(KernelUser user) {
		RequestStatuses.preventDataReload();
		this.selectedUserID = user.getUid();
		this.oldUserLoginID = user.getUserLoginId();
		this.newUserLoginID = user.getUserLoginId();
		this.mode = EntityMode.EDIT;
	}
	
	/**
	 * Modifies the given user into the database.
	 * 
	 * @return {@link UMUsersBean#OUTCOME}
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_saveUser() {
		logger.info("saveUser");

		try {
			this.newUserLoginID = this.newUserLoginID.trim();
			renameUserLogic.renameUser(this.oldUserLoginID, this.newUserLoginID);

			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_USER_SAVED, getNewUserLoginID());
			reloadUsers();
		} catch (KernelUserException e) {
			logger.warn("Exception saving user. errorCode=" + e.getErrorCode().name(), e);

			switch (e.getErrorCode()) {
			case USERID_INVALID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_INVALID, getNewUserLoginID());
				break;

			case USER_NOT_FOUND:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_NOT_FOUND);
				break;

			case USERID_CHANGE_NOT_ALLOWED:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USERID_CHANGE_NOT_ALLOWED);
				break;
				
			case USER_ALREADY_EXISTS:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_ALREADY_EXISTS);
				break;				
				
			default:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_NOT_SAVED);
				break;
			}
		} catch (PersistenceException e) {
			logger.warn("saving user failed", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_USER_NOT_SAVED);
		}
	}


	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_addUser(ReturnEvent event) {
		jsfKernelBean.addPartialTarget(getDataTable());
		if (userAdded) {
		    userAdded = false;
		    reloadUsers();
        }
	}

	public String action_cancelDialog() {

		setDefaultToAllInputParameter();
		
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);

		return null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_roleAccessAuthorizationDialog() {

        RequestStatuses.preventDataReload();

		// get the selected rows
		RowKeySet keys = getDataTable().getSelectedRowKeys();

		assert (keys != null);

		if (jsfKernelBean.checkSelected(keys, MESSAGE_SELECT_AT_LEAST_ONE_ITEM, getMessageClass())) {

			if (conversation.isTransient()) {
				conversation.begin();
			}

			if (keys.size() == 1) {
				UIXTable table = getDataTable();
				table.setRowKey(keys.iterator().next());
				KernelUser user = (KernelUser) table.getRowData();
				kernelUserRoleAccessAuthBean.setSelectedUserId(user.getUid());
			} else {
				kernelUserRoleAccessAuthBean.setSelectedUserId("");
			}

			return SSMSNavigationRules.DIALOG_ROLE_ACCESS_AUTHORIZATION.getKey();
		}

		return null;
	}

	@SuppressWarnings("unchecked")
	@CheckPermission(value = KernelPermissions.S_SSMS_USER_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_roleAccessAuthorization(ReturnEvent event) {
		// End the conversation
		if (!conversation.isTransient()) {
			conversation.end();
		}

		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {
			final boolean[] updated = {false};
			final List<Integer> selectedRoleIds = (List<Integer>) event.getReturnParameters().get(
					KernelUserRoleAccessAuthBean.SELECTED_ROLES);

			jsfKernelBean.processSelection((UIXTable) getDataTable(),

			new TableSelectionProcessingInterface<KernelUser>() {

				@Override
				public void process(KernelUser kernelUser) {

					if (kernelUser != null) {

						logger.debug("try to give access authorization to [" + kernelUser.getUid() + "]");

						try {

							userRoleMgtLogic.userRoleAccessAuthorization(kernelUser.getUid(), selectedRoleIds);
							addFacesMessage(FacesMessage.SEVERITY_INFO,MESSAGE_USER_ROLE_ACCESS_SET_OK_ID, kernelUser.getUid());
							RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_OK);
							updated[0] = true;

						} catch (UserRoleMgtLogicException e) {
							String message = "Failed to give access authorization to user [" + kernelUser.getUid()
									+ "].";

							switch ((UserRoleMgtErrorCode) e.getErrorCode()) {

							case USER_ALREADY_HAS_NO_ACCESS_AUTH:
								logger.warn(e.getMessage());
								addFacesMessage(FacesMessage.SEVERITY_WARN,MESSAGE_USER_ALREADY_HAS_NO_ACCESS_AUTH_ID, kernelUser.getUid());								
								RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_WARN,
										MESSAGE_USER_ALREADY_HAS_NO_ACCESS_AUTH, e.getMessage());
								break;

							case ROLE_DOES_NOT_EXIST:
								logger.warn(e);
								addFacesMessage(FacesMessage.SEVERITY_ERROR,MESSAGE_ROLE_DOES_NOT_EXIST, kernelUser.getUid());								
								RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_NOK,
										MESSAGE_ROLE_DOES_NOT_EXIST, e.getMessage());
								break;

							case FAILED_GETTING_ROLE:
								logger.warn(e);
								addFacesMessage(FacesMessage.SEVERITY_ERROR,MESSAGE_FAILED_GETTING_ROLE, kernelUser.getUid());								
								RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_NOK,
										MESSAGE_FAILED_GETTING_ROLE, e.getMessage());
								break;

							default:
								logger.warn(message, e);
								addFacesMessage(FacesMessage.SEVERITY_FATAL,MESSAGE_APPLICATION_TEXT_ERROR);
								RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_NOK,
										MESSAGE_APPLICATION_TEXT_ERROR);
								break;
							}
						} catch (PersistenceException e) {
							String message = "Failed to give access authorization to user [" + kernelUser.getUid()
									+ "].";
							logger.warn(message, e);
							addFacesMessage(FacesMessage.SEVERITY_FATAL,MESSAGE_APPLICATION_TEXT_ERROR);
							RequestResults.addStatus(kernelUser.getUid(), RequestResults.STATE_NOK,
									MESSAGE_APPLICATION_TEXT_ERROR);

						}
					}
				}
			}, MESSAGE_SELECT_AT_LEAST_ONE_ITEM, SSMSMessages.class);

			if (updated[0]) {
				reloadUsers();
			}
		}
	}
	
	/**
	 * List of modules for a single user. Called by users.jsp command link id doShowModules
	 * @return String - comma separated list of modules to which the selected user is assigned to
	 */
	public String getUserModules() {
		Iterator<JSFModule> modules = allModules.iterator();

		StringBuilder userExistInModules = new StringBuilder();

		while (modules.hasNext()) {
			JSFModule module = modules.next();
			if (KernelModuleControl.ID.equals(module.getModuleName())) {
				continue;
			}
			if (module.isUserExist(selectedUserID)) {
				if (userExistInModules.length() == 0) {
					userExistInModules.append(module.getDisplayName());
				} else {
					userExistInModules.append(COMMA_CHAR);
					userExistInModules.append(SPACE_CHAR);
					userExistInModules.append(module.getDisplayName());
				}
			}
		}
		if (userExistInModules.length() == 0){
			userExistInModules.append(jsfKernelBean.getMessage(SSMSMessages.class, MESSAGE_USER_WITHOUT_ASSIGNED_MODULES, this.selectedUserID));
		}

		return userExistInModules.toString();
	}
	
	public boolean isAllowToChangeUserID() {
		return kernelSettings.isAllowToChangeUserID();
	}

	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}

	public List<KernelUser> getUsers() {
		return users;
	}

	public void setSelectedUser(String selectedUser) {
		this.selectedUser = selectedUser;
	}

	public void setSelectedUserID(String selectedUserID) {
		this.selectedUserID = selectedUserID;
	}

	public String getSelectedUser() {
		return (this.selectedUser == null || this.selectedUser.isEmpty()) ? DEFAULT_SELECTED : this.selectedUser;
	}

	public String getSelectedUserID() {
		return selectedUserID;
	}

	public String getNewUserLoginID() {
		return newUserLoginID;
	}

	public void setNewUserLoginID(String newUID) {
		this.newUserLoginID = newUID;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getPageFlowFilterCollectionKey()
	 */
	@Override
	protected String getPageFlowFilterCollectionKey() {
		return FILTERS;
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getPageFlowFilterGroupKey()
	 */
	@Override
	protected String getPageFlowFilterGroupKey() {
		return FILTER_GROUP;
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#setSelectedElements(java.lang.Object)
	 */
	@Override
	protected void setSelectedElements(Object o) {
		setSelectedUser((String) o);
	}

	public void setDataTable(UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getDataTable()
	 */
	@Override
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getViewConstant()
	 */
	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_USERS;
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getMessageClass()
	 */
	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#cleanSelected(javax.faces.event.ActionEvent)
	 */
	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getDataTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#createDefaultFilter(java.lang.String)
	 */
	@Override
	protected void createDefaultFilter(String selectedElement) {
		UsableSearchFilter userIDFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
				KernelViewConstants.VIEW_USERS, KernelUser_.uid, FilterConditionType.EQUALS, selectedElement);
		
		UsableSearchFilter userLoginIDFilter = JPAFilterHelper.createStringUsableSearchFilter(2,
				KernelViewConstants.VIEW_USERS, KernelUser_.userLoginId, FilterConditionType.EQUALS, selectedElement);
		
		addFilter(userIDFilter, true);
		addFilter(userLoginIDFilter, false);
		setLogicalConnector(LogicalOperators.OR);
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getSelectedDefault()
	 */
	@Override
	public String getSelectedDefault() {
		return this.getSelectedUser();
	}
	
    
    public void closeDetail() {
		RequestContext.getCurrentInstance().returnFromDialog(null, null);
	}
    
    public String getMode() {
    	return mode.name();
    }
}
