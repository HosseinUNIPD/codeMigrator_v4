package com.kobil.ssms.kernel.presentation.jsf.group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.task.SsmsTasksManager;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.tasks.FindMatchingGroupNamesTask;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Tarana Desai / Peter Sammer
 * @author Markus Alberstadt / KOBIL Systems GmbH
 */
@Named("kernelGroupSelectionBean")
@ConversationScoped
public class KernelGroupSelectionBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(KernelGroupSelectionBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.groups.error.dataRetrievalFailed";

	private static final String MESSAGE_SELECTED_GROUP_DOES_NOT_EXIST = "view.groups.error.selectedGroup.doesNotExist";

	private static final String MESSAGE_SELECTED_GROUP_BLANK = "view.groups.error.selectedGroup.blank";

	private static final String MESSAGE_GROUP_NOT_SELECTED = "view.groups.error.groupNotSelected";

	public static final String SELECTED_GROUP = "SELECTED_GROUP";

	@Inject
	private SsmsTasksManager taskExecutor;

	@Inject
	private UserSession userSession;

	@Inject
	private JSFKernelBean jsfKernelBean;

	@Inject
	transient TenantContext tenantContext;

	private ComponentReference<UIXComponent> messageDisplay;

	private List<KernelGroup> selectableGroups = new ArrayList<KernelGroup>();

	private String selectedGroup;

	private String groupNameInput;

	private String filteredGroupname;

	private boolean displayMessage = false;

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	public List<KernelGroup> getSelectableGroups() {
		return selectableGroups;
	}

	public String getSelectedGroup() {
		return selectedGroup;
	}

	public void setSelectedGroup(String selectedGroup) {
		this.selectedGroup = selectedGroup;
	}

	public String getGroupNameInput() {
		return groupNameInput;
	}

	public void setGroupNameInput(String groupNameInput) {
		this.groupNameInput = groupNameInput;
	}

	public boolean isSelectableGroupsAvailable() {
		return !this.selectableGroups.isEmpty();
	}

	public boolean isGroupSelected() {
		return this.selectedGroup != null && !this.selectedGroup.isEmpty();
	}

	private String resolveGroupName(KernelGroup group) {
		return group.getGroupName();
	}

	private Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	public void resetGroupSelection() {
		this.selectableGroups = new ArrayList<KernelGroup>();
		this.selectedGroup = null;
		this.groupNameInput = null;
		this.filteredGroupname = null;
		displayMessage = false;
	}

	public String getGroupInputMessage() {
		if (displayMessage == false && groupNameInput != null && groupNameInput.isEmpty() == false) {
			displayMessage = true;
			if (this.selectableGroups.isEmpty()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
						MESSAGE_SELECTED_GROUP_DOES_NOT_EXIST);
			} else {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(),
						MESSAGE_GROUP_NOT_SELECTED);
			}

			jsfKernelBean.addPartialTarget(getMessageDisplay());
		}

		return null;
	}

	public void action_reloadGroup() {
		logger.info("reload group");
		displayMessage = false;

		if (groupNameInput == null || groupNameInput.isEmpty()) {
			this.filteredGroupname = null;
			this.selectedGroup = null;
			this.selectableGroups = new ArrayList<KernelGroup>();

			displayMessage = true;
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_SELECTED_GROUP_BLANK);
		} else if (filteredGroupname == null || filteredGroupname.equals(groupNameInput) == false) {
			try {
				this.selectableGroups.clear();
				this.selectableGroups = findMatchingGroupNames();
				if (this.selectableGroups.isEmpty()) {
					this.selectedGroup = null;
				} else {
					this.selectedGroup = resolveGroupName(this.selectableGroups.get(0));
				}

				logger.info("Group list retrieved for pattern (" + groupNameInput + "*) - result size: "
						+ this.selectableGroups.size());
				this.filteredGroupname = groupNameInput;

			} catch (Exception e) { // this is on purpose!
				logger.warn("The retrieval of the group list failed", e);

				this.filteredGroupname = null;
				this.selectedGroup = null;
				this.selectableGroups = new ArrayList<KernelGroup>();

				displayMessage = true;
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(),
						MESSAGE_DATA_RETRIEVAL_FAILED);
			}
		}

		jsfKernelBean.addPartialTarget(getMessageDisplay());
	}

	public String action_assignGroup() {
		if (selectedGroup == null || selectedGroup.isEmpty()) {
			displayMessage = true;
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_GROUP_NOT_SELECTED);
			return null;
		}

		String selectedGroupId = null;
		for (KernelGroup group : selectableGroups) {
			if (selectedGroup.equals(group.getGroupName())) {
				selectedGroupId = Integer.toString(group.getGroupId());
				break;
			}
		}

		if (selectedGroupId == null) {
			displayMessage = true;
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
					MESSAGE_SELECTED_GROUP_DOES_NOT_EXIST);
			return null;
		}

		Map<Object, Object> returnParameter = new HashMap<Object, Object>();
		returnParameter.put(SELECTED_GROUP, selectedGroupId);

		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CONTINUE, returnParameter);
		return null;
	}

	public String action_cancelDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
		return null;
	}

	@SuppressWarnings("unchecked")
	private List<KernelGroup> findMatchingGroupNames() throws LogicLayerException {
		FindMatchingGroupNamesTask task = new FindMatchingGroupNamesTask(tenantContext.getKsTenantId(),userSession.getRole(), userSession.getName(),
				groupNameInput);
		Future<?> future = taskExecutor.submit(task);
		List<KernelGroup> groups = new ArrayList<KernelGroup>();
		try {
			groups = (List<KernelGroup>) future.get(Constants.GUI_FIND_TASK_TIMEOUT, TimeUnit.MILLISECONDS);
		} catch (InterruptedException | ExecutionException | TimeoutException e) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR,
					"Failed to retrieve group data from database.", e);
		}

		return groups;
	}
}