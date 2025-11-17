package com.kobil.ssms.kernel.presentation.jsf.group;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.DefaultBoundedRangeModel;
import org.apache.myfaces.trinidad.model.UploadedFile;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.group.AutoGroupingState;
import com.kobil.ssms.kernel.logic.group.GroupImportEventListener;
import com.kobil.ssms.kernel.logic.group.GroupImportStatus;
import com.kobil.ssms.kernel.logic.group.GroupImportStatus.Status;
import com.kobil.ssms.kernel.logic.group.ImportGroupResult;
import com.kobil.ssms.kernel.logic.group.KernelGroupDto;
import com.kobil.ssms.kernel.logic.group.KernelGroupImportDataAnalysisTask;
import com.kobil.ssms.kernel.logic.group.KernelGroupImportDataAssigningTask;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupAssignment;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.task.SsmsTaskException;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.veto.VetoActionElement;
import com.kobil.ssms.kernel.logic.veto.VetoRequirement;
import com.kobil.ssms.kernel.logic.veto.VetoState;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.KernelUserGroupAssignmentInfo;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.RequestStatuses;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import com.kobil.ssms.kernel.presentation.jsf.veto.VetoDeletionRequirements;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.string.StringUtils;

/**
 * @author Tarana Desai
 *
 */
@SessionScoped
@Named("kernelGroupBean")
public class KernelGroupBean extends AbstractSearchFilterBean implements GroupImportEventListener, Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelGroupBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.groups.error.dataRetrievalFailed";

	private static final String MESSAGE_AUTO_GROUPING_SUCCESS = "dialog.group.info.autoGrouping.success";
	private static final String MESSAGE_GROUP_ALREADY_ASSIGNED = "dialog.group.warn.groupAlreadyAssigned";
	private static final String MESSAGE_GROUP_ALREADY_PROGRESS = "dialog.group.warn.groupAlreadyProgress"; 
	private static final String MESSAGE_GROUP_NOT_SUPPORTED = "dialog.group.warn.groupNotSupported";
	private static final String MESSAGE_GROUP_UNEXPECTED_ERROR = "dialog.group.warn.groupUnexpectedError";
	private static final String MESSAGE_GROUP_ADDED = "dialog.group.info.addGroup.success";
	private static final String MESSAGE_GROUP_ALREADY_EXISTS = "dialog.group.warn.groupAlreadyExist";
	private static final String MESSAGE_GROUP_EMPTY = "dialog.group.error.groupNameEmpty";
	private static final String MESSAGE_GROUP_INVALID = "dialog.group.error.groupNameInvalid";
	private static final String MESSAGE_DATABASE_OPERATION_FAILED = "dialog.group.error.database.operation.failed";

	private static final String MESSAGE_GROUP_UPDATED = "dialog.group.info.updateGroup.success";
	private static final String MESSAGE_GROUP_NOT_EXIST = "dialog.group.info.updateGroup.groupNotExists";
	private static final String MESSAGE_SET_AUTO_GROUP = "dialog.group.info.updateGroup.setAutoGroup";

	private static final String MESSAGE_GROUP_REMOVED = "view.group.info.removeGroup.success";
	
	private static final String MESSAGE_REQUIREMENT_STATE = "view.group.deletion.requirement.description";
	private static final String VETO_REASON_ITEM = "<br>- ";
	private static final String MESSAGE_REMOVAL_OF_GROUP_COMMENT = "view.group.error.removalOfGroup.WithComment";
	public static final String MESSAGE_SELECT_AT_LEAST_ONE_ITEM = "view.group.warning.selectOne.text";
	
	private static final String MESSAGE_SELECT_FILE = "view.groups.import.selectFile";
	private static final String MESSAGE_SELECT_IMPORT_GROUP = "view.groups.import.selectGroup";
	private static final String MESSAGE_IMPORT_GROUP_ASSIGNMENT_FAILED = "view.groups.import.assignmentFailed";
	private static final String MESSAGE_GROUP_ASSIGNED = "view.groups.import.assigned";
	private static final String MESSAGE_UPLOAD_INVALID_ASSIGNMENT_FILE = "view.groups.import.invalidFile";
	private static final String MESSAGE_IMPORT_CONFIRMATION_MESSAGE_KEY = "confirmationMessage";
	private static final String MESSAGE_GROUP_ANALYSING_ASSIGN = "view.groups.import.analysingAssign";
	private static final String MESSAGE_GROUP_ANALYSING_REMOVE = "view.groups.import.analysingRemove";
	private static final String MESSAGE_GROUP_CHANGING_ASSIGNMENT = "view.groups.import.changingAssignment";
	private static final String MESSAGE_IMPORT_CONFIRMATION_MESSAGE = "dialog.importGroupConfirmation.text";
	private static final String MESSAGE_IMPORT_FAILED = "view.groups.import.failed";

	private static final String CSV_FILE_EXTENSION = ".csv";
	private static final String CSV_COMMENT_MARKER = "#";

	static final String FILTERS = "group.filters";
	private static final String FILTER_GROUP = "group.filterGroup";
	private static final String DEFAULT_SELECTED = "*";

	private String newGroupName;

	private boolean autoGroup;

	private String mode;

	private KernelGroup selectedKernelGroup;

	private ComponentReference<UIXTable> groupTable;
	
	private ComponentReference<UIXTable> groupTableOnlyForViewing;

	private ComponentReference<UIXComponent> messageDisplay;
	
	private ComponentReference<UIXComponent> importGroupTable;

	private String selectedGroupName;

	private List<KernelGroupDto> groups = new ArrayList<>();
	private List<KernelGroupDto> rangeGroups = new ArrayList<>();

	private List<VetoActionElement<KernelGroup, VetoState>> groupsScheduledForDeletion;

	private List<VetoDeletionRequirements<KernelGroup>> deletionRequirementList;
	
	private transient UploadedFile importGroupFile;
	
	private int selectedImportGroup;
	
	private boolean removeImportGroupUsers;
	
	private List<SelectItem> selectableImportGroups;
	
	private Map<String, KernelUserGroupAssignment> uploadedUsers;
	
	private KernelUserGroupAssignmentInfo asmUserGroupAssignmentInfo;
	
	// for the group import progress bar
	private volatile DefaultBoundedRangeModel progressModel;
	
	boolean runGroupImportPoller;
	private String progressText;
	private GroupImportStatus groupImportStatus;
	private static Locale locale;
	

	@Inject
	private KernelGroupLogic kernelGroupLogic;

	@Inject
	private UserSession userSession;
	
	@Inject
	private SsmsTasksManager ssmsTasksManager;
	
	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	TenantContext tenantCtx;
	
	private boolean updated = false;

	public boolean isUpdated() {
		return updated;
	}

	public void setUpdated(boolean updated) {
		this.updated = updated;
	}

	@Override
	public void reload() {
		reloadGroups();
	}

	@PostConstruct
	public void init() {
		setSortBy("groupName");
	}

	@Override
	public boolean isDataExists() {
		return groups.size() > 0;
	}

	public void reloadGroups() {
		logger.info("reloadGroups");
		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			groups.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				rangeGroups.clear();
				CombinedFilter groupFilter = createCombinedFilter();
				JPASortingColumnInfo sortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());
				RangeResponse<KernelGroupDto> rangeResult = kernelGroupLogic.getGroupListWithUserCount(groupFilter, rangeParams, sortingColumnInfo);

				rangeGroups = rangeResult.getValues();
				logger.info("Number of paged groups: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), rangeGroups.size(), rangeResult.isMoreExist());
			}

			SubListParams subListParams = pagerBean.getSubListParams(rangeGroups.size());
			groups = new ArrayList<>(rangeGroups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found groups: " + this.groups.size());
		} catch (LogicLayerException e) {
			logger.error("Reloading of groups has failed", e);

			// clear the old data
			this.groups.clear();
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}
		
		// set group selection for import
		initImportGroups();

		addPartialTarget(getDataTable());
		addPartialTarget(getFilterGroup());
		addPartialTarget(getMessageDisplay());
		addPartialTarget(pagerBean.getPagerData());
	}
	
	private CombinedFilter createCombinedFilter() {

		FilterCollection<UsableSearchFilter> groupFilter = this.getFilterCollection();
		if (groupFilter == null || groupFilter.isEmpty()) {

			addDefaultFilter();

			groupFilter = this.getFilterCollection();
			if (groupFilter == null) {
				groupFilter = new FilterCollection<>(LogicalOperators.AND);
			}
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(
				LogicalOperators.AND);
		CombinedFilter cFilter = new CombinedFilter(LogicalOperators.AND, internalFilters, groupFilter);

		return cFilter;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_AUTO_GROUPING, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_autoGrouping() {
		RequestStatuses.preventDataReload();
		return SSMSNavigationRules.DIALOG_CONFIRMATION.getKey();
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_AUTO_GROUPING, messageFaces = MessagingStrategy.EXCEPTION)
	public String returnListener_autoGrouping(ReturnEvent event) {
		if(ConfirmationBean.OK.equals(event.getReturnValue())) {
			logger.info("Confirmation given to process auto-grouping.");
			try {
				AutoGroupingState autoGroupingState = kernelGroupLogic.autoGrouping();
				
				switch (autoGroupingState) {
				case ALREADY_RUNNING:
					logger.warn("AutoGrouping is already running for this tenant.");
					addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_GROUP_ALREADY_PROGRESS);
					return null;
				case NOT_SUPPORTED_BY_NODE:
					logger.warn("Could not determine master MGT node or the call didn't reach recipient or the node received a call is not master MGT");
					addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_GROUP_NOT_SUPPORTED);
					return null;
				case USER_ALREADY_ASSIGNED_TO_GROUP:
					logger.warn("All users are already assigned to a group(s).");
					addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_GROUP_ALREADY_ASSIGNED);
					return null;
				case FAILED:
					logger.warn("Unexpected error during autoGrouping.");
					addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_UNEXPECTED_ERROR);
					return null;
				case SUCCESSFULLY_PROCESSED:
					addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_AUTO_GROUPING_SUCCESS);
					reloadGroups();
					logger.info("Auto grouping is performed successfully.");
					return null;
				default:
					break;
				}
	
			} catch (LogicLayerException e) {
				logger.error("Error during auto grouping", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_UNEXPECTED_ERROR);
			} catch (PersistenceException e) {
				logger.error("Exception during auto grouping", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATABASE_OPERATION_FAILED);
			}
		} else {
			logger.info("Confirmation to process auto-grouping was not given.");
			RequestStatuses.preventDataReload();
		}
		return null;
	}

	/**
	 * Adds the given group into the database.
	 * 
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_addGroup() {
		String message;
		
		if (getNewGroupName() == null) {
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_EMPTY);
			return;
		}
		
		setNewGroupName(getNewGroupName().trim());
		try {
			kernelGroupLogic.addGroup(getNewGroupName());

			message = "Group[" + getNewGroupName() + "] is added successfully.";
			logger.info(message);

			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_GROUP_ADDED, getNewGroupName());
			updated = true;

		} catch (LogicLayerException e) {

			logger.error("Exception during adding group", e);
			
			switch ((KernelErrorCodes) e.getErrorCode()) {
			case GROUP_ALREADY_EXIST:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_ALREADY_EXISTS, getNewGroupName());
				break;

			case GROUP_NAME_INVALID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_EMPTY);
				break;
			case GROUP_NAME_NOT_START_WITH_AUTO_GROUP:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_INVALID, KernelGroupLogic.AUTO_GROUP);
				break;
			default:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATABASE_OPERATION_FAILED);
				break;
			}
		} catch (PersistenceException e) {
			logger.error("Exception during adding group", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATABASE_OPERATION_FAILED);
		}
	}

	/**
	 * Modify the given group into the database.
	 * 
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_modifyGroup() {

		if (getNewGroupName() == null) {
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_EMPTY);
			return;
		}

		setNewGroupName(getNewGroupName().trim());

		String message;
		try {
			kernelGroupLogic.updateGroup(selectedKernelGroup.getGroupName(), getNewGroupName(), !autoGroup);

			message = "Group[" + getNewGroupName() + "] is updated successfully.";
			logger.info(message);
			
			// hotfix for #38259
			selectedKernelGroup = kernelGroupLogic.getGroup(selectedKernelGroup.getGroupId());

			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_GROUP_UPDATED, getNewGroupName());
			updated = true;
		} catch (LogicLayerException e) {
			logger.error("Exception during updating group", e);
			
			switch ((KernelErrorCodes) e.getErrorCode()) {
			case GROUP_NOT_FOUND:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_NOT_EXIST);
				break;
			case SET_AUTO_GROUP_NOT_ALLOWED:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_SET_AUTO_GROUP);
				break;
			case GROUP_NAME_INVALID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_EMPTY);
				break;
			case GROUP_NAME_NOT_START_WITH_AUTO_GROUP:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_INVALID, KernelGroupLogic.AUTO_GROUP);
				break;	
			case GROUP_INVALID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_INVALID, MESSAGE_GROUP_EMPTY);
				break;
			case GROUP_ALREADY_EXIST:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_GROUP_ALREADY_EXISTS, getNewGroupName());
				break;
			default:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATABASE_OPERATION_FAILED);
				break;
			}
		} catch (PersistenceException e) {
			logger.error("Exception during updating group", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATABASE_OPERATION_FAILED);
		}
	}

	/**
	 * This method checks whether group(s) is selected in GUI.
	 * If it is selected, then return confirmation dialog window's outcome.
	 * Otherwise, return null.
	 * 
	 * @return String containing outcome
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_removeGroup() {

		groupsScheduledForDeletion = new ArrayList<VetoActionElement<KernelGroup, VetoState>>();

		final VetoDeletionRequirements<KernelGroup> permitted = new VetoDeletionRequirements<KernelGroup>(VetoState.PERMITTED);
		final VetoDeletionRequirements<KernelGroup> permittedWithComment = new VetoDeletionRequirements<KernelGroup>(VetoState.PERMITTED_WITH_COMMENT);

		jsfKernelBean.processSelection(getDataTable(), new TableSelectionProcessingInterface<KernelGroupDto>() {

			@Override
			public void process(KernelGroupDto selectedGroupDto) {

				VetoActionElement<KernelGroup, VetoState> requirement = kernelGroupLogic.askForDeletion(selectedGroupDto.getGroup());
				groupsScheduledForDeletion.add(requirement);
				
				boolean hasPermittedWithComment = false;
				
				for(VetoRequirement<VetoState> vetoRequirement : requirement.getRequirements()) {
					if(vetoRequirement.getType() == VetoState.PERMITTED_WITH_COMMENT) {
						hasPermittedWithComment = true;
						break;
					}
				}
				if(hasPermittedWithComment) {
					permittedWithComment.add(requirement);
				} else {
					permitted.add(requirement);
				}
			}
		}, MESSAGE_SELECT_AT_LEAST_ONE_ITEM, SSMSMessages.class);

		if (groupsScheduledForDeletion.isEmpty()) {
			logger.debug("No groups were scheduled for deletion.");
			return null;
		}

		deletionRequirementList = new ArrayList<VetoDeletionRequirements<KernelGroup>>();
		if (!permitted.isEmpty()) {
			deletionRequirementList.add(permitted);
		}
		
		if (!permittedWithComment.isEmpty()) {
			deletionRequirementList.add(permittedWithComment);
		}
		
		return SSMSNavigationRules.DIALOG_CONFIRMATION_GROUP_DELETION.getKey();
	}

	/**
	 * Remove the selected certificate and gives appropriate response message on GUI.
	 * 
	 * @param event
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_removeGroup(ReturnEvent event) {

		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {

			for (VetoActionElement<KernelGroup, VetoState> vetoActionElement : groupsScheduledForDeletion) {

				KernelGroup group = vetoActionElement.getID();

				assert (group != null);

				String groupName = group.getGroupName();
				try {
					kernelGroupLogic.removeGroup(group.getGroupName());

					logger.info("Group [" + groupName + "] is deleted succesfully.");
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, MESSAGE_GROUP_REMOVED,
							groupName);
					reloadGroups();
				} catch (LogicLayerException e) {
					// when group does not exist then it will come over here, but this message does not show to GUI
					// because group is already removed by other process.
					logger.error(e);
					addFacesMessage(FacesMessage.SEVERITY_FATAL, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
					RequestResults.addStatus(group.getGroupId(), RequestResults.STATE_NOK,  SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);

				} catch (PersistenceException e) {

					logger.error("deletion of group [" + groupName + "] failed", e);
					addFacesMessage(FacesMessage.SEVERITY_FATAL, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
					RequestResults.addStatus(group.getGroupId(), RequestResults.STATE_NOK,  SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);

				}
			}
			
			jsfKernelBean.addPartialTarget(getImportGroupTable());
		}
	}
	
	/**
	 * Uploads a file.
	 */
	public String action_uploadImportGroupFile() {
		runGroupImportPoller = true;
		locale = localeBean.getLocale();

		if (getSelectedImportGroup() == 0) {
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_SELECT_IMPORT_GROUP);
			return null;
		}
		
		String selectedFile = null;

		// get the selected file
		if (getImportGroupFile() == null) {
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_SELECT_FILE);
			return null;
		} else {
			selectedFile = getImportGroupFile().getFilename();
		}
		
		uploadedUsers = new HashMap<String, KernelUserGroupAssignment>();
		
		try (BufferedReader bufferedReader = new BufferedReader(
				new InputStreamReader(getImportGroupFile().getInputStream(), StringUtils.ENCODING_UTF8))) {
			int rowNo = 1;

			// read user lines
			String userRow = bufferedReader.readLine();
			while (userRow != null) {
				// skip comment lines
				if (userRow.startsWith(CSV_COMMENT_MARKER)) {
					userRow = bufferedReader.readLine();
					continue;
				}
				
				KernelUserGroupAssignment user = new KernelUserGroupAssignment(rowNo++, userRow, getSelectedImportGroupName(),
						null);
				uploadedUsers.put(userRow, user);

				userRow = bufferedReader.readLine();
			}
		} catch (IOException e) {
			logger.warn("Can't load file " + selectedFile, e);

			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_IMPORT_GROUP_ASSIGNMENT_FAILED, e.getMessage());
			
			return null;
		}
		
		// analyze read data
		groupImportStatus = new GroupImportStatus(Status.START, 0, 1, getSelectedImportGroupName());
		KernelGroupImportDataAnalysisTask kernelGroupImportDataAnalysisTask = new KernelGroupImportDataAnalysisTask(
				uploadedUsers, getSelectedImportGroupName(), isRemoveImportGroupUsers(), groupImportStatus, this,
				tenantCtx.getKsTenantId());
		
		try {
			ssmsTasksManager.execute(kernelGroupImportDataAnalysisTask);
		} catch (SsmsTaskException e) {
			logger.warn("Could not start KernelGroupImportDataAnalysisTask: " + e.getMessage());
			
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_IMPORT_GROUP_ASSIGNMENT_FAILED, e.getMessage());
			
			return null;
		}

		// set confirmation text in confirmation dialog
		Map<String, Object> pageFlow = RequestContext.getCurrentInstance().getPageFlowScope();
		pageFlow.put(MESSAGE_IMPORT_CONFIRMATION_MESSAGE_KEY, getImportConfirmationText());

		return SSMSNavigationRules.DIALOG_GROUP_IMPORT_CONFIRMATION.getKey();
	}
	
	public String getImportConfirmationText() {
		return SSMSMessages.getMessage(getMessageClass().getName(), MESSAGE_IMPORT_CONFIRMATION_MESSAGE,
				locale, asmUserGroupAssignmentInfo.getNumberOfUsersInFile(),
				asmUserGroupAssignmentInfo.getNumberOfErrors(), asmUserGroupAssignmentInfo.getNumberOfUsersToAdd(),
				groupImportStatus.getTargetGroup(), asmUserGroupAssignmentInfo.getNumberOfUsersToRemove(),
				asmUserGroupAssignmentInfo.getNumberOfUsersToMove(),
				asmUserGroupAssignmentInfo.getNumberOfUsersAlreadyInGroup());
	}
	
	/**
	 * Initializes import data.
	 */
	private void initImportGroups() {
		importGroupFile = null;
		selectedImportGroup = 0;
		removeImportGroupUsers = false;
		
		if (groups == null) {
			return;
		}

		selectableImportGroups = new ArrayList<SelectItem>();

		selectableImportGroups.add(new SelectItem(0, "-")); // default == no
															// selection
		int counter = 1;
		for (KernelGroupDto group : groups) {
			KernelGroup kernelGroup = group.getGroup();
			if (kernelGroup == null) {
				continue;
			}

			selectableImportGroups.add(new SelectItem(counter++, kernelGroup.getGroupName()));
		}

		asmUserGroupAssignmentInfo = new KernelUserGroupAssignmentInfo();
	}
	
	private String getSelectedImportGroupName() {
		return selectableImportGroups.get(getSelectedImportGroup()).getLabel();
	}
	
	/**
	 * Calculates some statistics about the group assignment file.
	 * 
	 * @param asmUserGroupAssignment
	 */
	private void setAsmUserGroupAssignmentInfo() {
		for (Entry<String, KernelUserGroupAssignment> userGroup : uploadedUsers.entrySet()) {
			KernelUserGroupAssignment userGroupAssignment = userGroup.getValue();

			// count number of file entries
			if (userGroupAssignment.getRowNumber() > -1) {
				asmUserGroupAssignmentInfo.increaseNumberOfUsersInFile();
			}

			if (userGroupAssignment.getError() != null) {
				// user can't be assigned to group
				asmUserGroupAssignmentInfo.increaseNumberOfErrors();
			} else if (userGroupAssignment.getAddToGroup() == null
					&& userGroupAssignment.getRemoveFromGroup() == null) {
				// user already in group
				asmUserGroupAssignmentInfo.increaseNumberOfUsersAlreadyInGroup();
			} else if (userGroupAssignment.getAddToGroup() != null
					&& userGroupAssignment.getRemoveFromGroup() != null) {
				// user currently in a different group
				asmUserGroupAssignmentInfo.increaseNumberOfUsersToAdd();
				asmUserGroupAssignmentInfo.increaseNumberOfUsersToMove();
			} else if (userGroupAssignment.getAddToGroup() != null) {
				// user currently not in any group
				asmUserGroupAssignmentInfo.increaseNumberOfUsersToAdd();
			} else if (userGroupAssignment.getRemoveFromGroup() != null) {
				// user in group but not in assignment file
				asmUserGroupAssignmentInfo.increaseNumberOfUsersToRemove();
			}
		}
	}
	
	/**
	 * Gets the file which contains the users that have to be assigned to a group. 
	 * 
	 * @return		The properties file.
	 */
	public UploadedFile getImportGroupFile() {
		return importGroupFile;
	}

	/**
	 * Sets the file which contains the users that have to be assigned to a group.
	 * 
	 * @param importGroupFile		The properties file.
	 */
	public void setImportGroupFile(final UploadedFile importGroupFile) {
		String fileName = importGroupFile.getFilename();

		if (fileName != null && !fileName.endsWith(CSV_FILE_EXTENSION)) {
			logger.warn("Invalid file name for group import: " + fileName);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_UPLOAD_INVALID_ASSIGNMENT_FILE);
			return;
		}
		
		this.importGroupFile = importGroupFile;
	}

	public String action_continue() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CONTINUE, null);
		return ConfirmationBean.CONTINUE;
	}

	public String action_cancelDialog() {

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);

		return null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_addGroup(ReturnEvent event) {
		jsfKernelBean.addPartialTarget(getDataTable());
		jsfKernelBean.addPartialTarget(getImportGroupTable());
		checkUpdate(event);
	}

	public void checkUpdate(ReturnEvent event) {
		if (updated) {
			updated = false;
			reloadGroups();
		}
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_importGroup(ReturnEvent event) {
		if (!ConfirmationBean.OK.equals(event.getReturnValue())) {
			runGroupImportPoller = false;
		} else {
			reloadGroups();
		}
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_GROUP_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_executeImportGroup() throws SsmsTaskException {
		KernelGroupImportDataAssigningTask kernelGroupImportDataAssigningTask = new KernelGroupImportDataAssigningTask(
				uploadedUsers, groupImportStatus.getTargetGroup(), groupImportStatus, this, tenantCtx.getKsTenantId(),
				userSession.getName(), (userSession.getRole() == null) ? null : userSession.getRole().getId(),
				userSession.getIpAddress());
		ssmsTasksManager.execute(kernelGroupImportDataAssigningTask);
	}
		
	public String getDescription(VetoDeletionRequirements<?> req) {
		return SSMSMessages.getMessage(MESSAGE_REQUIREMENT_STATE, localeBean.getLocale(), req.getState().name(), req.getSize());
	}
	
	public String getReasonDescription(VetoActionElement<?, VetoState> vetoActionElement) {

		StringBuilder builder = new StringBuilder();
		for (VetoRequirement<VetoState> delReq : vetoActionElement.getRequirements()) {

			if (delReq.getType() != VetoState.PERMITTED) {

				builder.append(VETO_REASON_ITEM);
				builder.append(delReq.getMessage());
			}
		}

		return SSMSMessages.getMessage(MESSAGE_REMOVAL_OF_GROUP_COMMENT, localeBean.getLocale(), builder.toString());
	}

	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}

	public String getSelectedGroupName() {
		return (this.selectedGroupName == null ? DEFAULT_SELECTED : this.selectedGroupName);
	}

	public void setSelectedGroupName(String selectedGroupName) {
		if (selectedGroupName == null || selectedGroupName.isEmpty()) {
			this.selectedGroupName = null;
		} else {
			this.selectedGroupName = selectedGroupName;
		}
	}

	public List<KernelGroupDto> getGroups() {
		return this.groups;
	}

	public UIXTable getGroupTable() {
		return groupTable == null ? null : groupTable.getComponent();
	}

	public void setGroupTable(UIXTable groupTable) {
		this.groupTable = ComponentReference.newUIComponentReference(groupTable);
	}

	public UIXTable getGroupTableOnlyForViewing() {
		return groupTableOnlyForViewing == null ? null : groupTableOnlyForViewing.getComponent();
	}

	public void setGroupTableOnlyForViewing(UIXTable groupTableOnlyForViewing) {
		this.groupTableOnlyForViewing = ComponentReference.newUIComponentReference(groupTableOnlyForViewing);
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}
	
	public UIXComponent getImportGroupTable() {
		return importGroupTable == null ? null : importGroupTable.getComponent();
	}

	public void setImportGroupTable(UIXComponent importGroupTable) {
		this.importGroupTable = ComponentReference.newUIComponentReference(importGroupTable);
	}

	public List<VetoDeletionRequirements<KernelGroup>> getDeletionRequirements() {
		return deletionRequirementList;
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
		this.setSelectedGroupName((String) o);

	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getDataTable()
	 */
	@Override
	public UIXTable getDataTable() {
		if(userSession.isGroupManagePermission()) {
			return getGroupTable();
		} else {
			return getGroupTableOnlyForViewing();
		}
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getViewConstant()
	 */
	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_GROUPS;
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
		UsableSearchFilter groupNameFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
				KernelViewConstants.VIEW_GROUPS, KernelGroup_.groupName, FilterConditionType.EQUALS, selectedElement);

		addFilter(groupNameFilter, true);

		setLogicalConnector(LogicalOperators.OR);
	}

	/* (non-Javadoc)
	 * @see com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean#getSelectedDefault()
	 */
	@Override
	public String getSelectedDefault() {
		return getSelectedGroupName();
	}

	public String getNewGroupName() {
		return newGroupName;
	}

	public void setNewGroupName(String newGroupName) {
		this.newGroupName = newGroupName;
	}

	public boolean isAutoGroup() {
		return autoGroup;
	}

	public void setAutoGroup(boolean autoGroup) {
		this.autoGroup = autoGroup;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public KernelGroup getSelectedKernelGroup() {
		return selectedKernelGroup;
	}

	public void setSelectedKernelGroup(KernelGroup selectedKernelGroup) {
		this.selectedKernelGroup = selectedKernelGroup;

		if (this.selectedKernelGroup == null) {
			this.newGroupName = null;
			this.autoGroup = false;
		} else {
			this.setNewGroupName(selectedKernelGroup.getGroupName());
			this.setAutoGroup(selectedKernelGroup.isAutoGroup());
		}
	}
	
	/**
	 * @return the removeImportGroupUsers
	 */
	public boolean isRemoveImportGroupUsers() {
		return removeImportGroupUsers;
	}

	/**
	 * @param removeImportGroupUsers the removeImportGroupUsers to set
	 */
	public void setRemoveImportGroupUsers(boolean removeImportGroupUsers) {
		this.removeImportGroupUsers = removeImportGroupUsers;
	}

	/**
	 * @return the selectedImportGroup
	 */
	public int getSelectedImportGroup() {
		return selectedImportGroup;
	}

	/**
	 * @param selectedImportGroup the selectedImportGroup to set
	 */
	public void setSelectedImportGroup(int selectedImportGroup) {
		this.selectedImportGroup = selectedImportGroup;
	}

	/**
	 * @return the selectableImportGroups
	 */
	public List<SelectItem> getSelectableImportGroups() {
		return selectableImportGroups;
	}

	/**
	 * @param selectableImportGroups the selectableImportGroups to set
	 */
	public void setSelectableImportGroups(List<SelectItem> selectableImportGroups) {
		this.selectableImportGroups = selectableImportGroups;
	}

	public DefaultBoundedRangeModel getProgressModel() {
		return progressModel;
	}

	public void setProgressModel(DefaultBoundedRangeModel progressModel) {
		this.progressModel = progressModel;
	}

	public String getProgressText() {
		return progressText;
	}

	public void setProgressText(String progressText) {
		this.progressText = progressText;
	}
	
	@Override
	public void updateProgress(GroupImportStatus groupImportStatus) {
		if (progressModel == null) {
			progressModel = new DefaultBoundedRangeModel(0, groupImportStatus.getMaxValue());
		} else {
			progressModel.setMaximum(groupImportStatus.getMaxValue());
		}
		progressModel.setValue(groupImportStatus.getCurrentValue());
		
		switch (groupImportStatus.getStatus()) {
		case START:
			// ignore
			break;
		case ANALYSING_ASSIGN:
			progressText = SSMSMessages.getMessage(MESSAGE_GROUP_ANALYSING_ASSIGN, locale, groupImportStatus.getCurrentValue(),
					groupImportStatus.getMaxValue());
			break;
		case ANALYSING_REMOVE:
			progressText = SSMSMessages.getMessage(MESSAGE_GROUP_ANALYSING_REMOVE, locale, groupImportStatus.getCurrentValue(),
					groupImportStatus.getMaxValue());
			break;
		case ANALYSIS_DONE:
			// set statistics
			setAsmUserGroupAssignmentInfo();
			progressText = getImportConfirmationText();
			break;
		case ASSIGNING:
			progressText = SSMSMessages.getMessage(MESSAGE_GROUP_CHANGING_ASSIGNMENT, locale, groupImportStatus.getCurrentValue(),
					groupImportStatus.getMaxValue());
			break;
		case ASSIGNING_DONE:
			ImportGroupResult importGroupResult = groupImportStatus.getImportGroupResult();
			if (importGroupResult != null) {
				progressText = SSMSMessages.getMessage(MESSAGE_GROUP_ASSIGNED, locale, importGroupResult.getAddedUsers(),
						groupImportStatus.getTargetGroup(), importGroupResult.getRemovedUsers(), importGroupResult.getMovedUsers());
			}
			
			initImportGroups();
			break;
		case FAILED:
			progressText = SSMSMessages.getMessage(MESSAGE_IMPORT_FAILED, locale, groupImportStatus.getError());
			break;
		}
	}

	public boolean isImportDataAnalysisFinished() {
		return (Status.ANALYSIS_DONE == groupImportStatus.getStatus());
	}
	
	public boolean isGroupImportNotFinished() {
		return (Status.ASSIGNING_DONE != groupImportStatus.getStatus()
				&& Status.ASSIGNING != groupImportStatus.getStatus() && Status.FAILED != groupImportStatus.getStatus());
	}
	
	public boolean isImportDataAssignmentFinished() {
		return (Status.ASSIGNING_DONE == groupImportStatus.getStatus() || Status.FAILED == groupImportStatus.getStatus());
	}
	
	public boolean isRunGroupImportPoller() {
		if (!runGroupImportPoller) {
			return false;
		}
		if (!isImportDataAssignmentFinished()) {
			return true;
		}
		
		runGroupImportPoller = false;
		return true;
	}
	
}