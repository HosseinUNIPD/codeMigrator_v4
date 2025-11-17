package com.kobil.ssms.kernel.presentation.jsf.tenant;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.google.common.collect.Lists;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantDto;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

@Named("kernelTenantDeletionBean")
@SessionScoped
public class KernelTenantDeletionBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(KernelTenantDeletionBean.class);
	
	private static final String MESSAGE_SELECT_AT_LEAST_ONE_ITEM = "view.tenants.warning.selectOne.text";
	private static final String MESSAGE_INFO_DEACTIVATION_INFO_SEND = "view.tenants.info.deactivation.info.send";
	private static final String MESSAGE_INFO_TENANT_ACTIVATED = "view.tenants.info.tenant.activated";
	private static final String MESSAGE_WARN_MASTER_CHANGE_STATUS = "view.tenants.warn.master.change.status";
	private static final String MESSAGE_WARN_DEFAULT_CHANGE_STATUS = "view.tenants.warn.default.change.status";
	private static final String MESSAGE_WARN_CAN_NOT_DEACTIVATED_ALL = "view.tenants.warn.can.not.deactivated.all";
	private static final String MESSAGE_ERROR_CAN_NOT_DEACTIVATED = "view.tenants.error.can.not.deactivated";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED = "view.tenants.error.can.not.activated";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED_INVALID_ACCESS = "view.tenants.error.can.not.activated.invalid.access";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED_NOT_FOUND = "view.tenants.error.can.not.activated.not.found";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED_INVALID_ID = "view.tenants.error.can.not.activated.invalid.id";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED_MAX_PORTAL_RESTRICTIONS = "view.tenants.error.can.not.activated.max.portal.restrictions";
	private static final String MESSAGE_ERROR_CAN_NOT_ACTIVATED_ALREADY_ACTIVE = "view.tenants.error.can.not.activated.already.active";

	private static final int ACTIVATION_DIALOG = 0;
	private static final int DEACTIVATION_DIALOG = 1;

	@Inject
	JSFKernelBean jsfKernelBean;

	@Inject
	TenantManager tenantManager;
	
	@Inject
	KernelCommunicationInterface kernelCommunication;

	@Inject
	private KernelTenantBean kernelTenantBean;
	
	private int currentDialogMode = ACTIVATION_DIALOG;

	private List<KernelTenant> tenantsScheduledForDeactivation;
	private List<KernelTenant> tenantsScheduledForActivation;

	private ComponentReference<UIXTable> dataTable;

	public UIXTable getDataTable() {
		return dataTable.getComponent();
	}

	public void setDataTable(UIXTable dataTable) {
		this.dataTable = ComponentReference.newUIComponentReference(dataTable);
	}

	/**
	 * This method checks whether tenants(s) is selected in GUI.
	 * If it is selected, then return confirmation dialog window's outcome.
	 * Otherwise, return null.
	 * 
	 * @return String containing outcome
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_deactivateTenant() {
		logger.info("deactivateTenant");

		tenantsScheduledForDeactivation = new ArrayList<>();

		boolean selectionEnable = jsfKernelBean.processSelection(dataTable.getComponent(),
				(TableSelectionProcessingInterface<KernelTenantDto>) selectedTenantDto -> tenantsScheduledForDeactivation
						.add(selectedTenantDto.getKernelTenant()), MESSAGE_SELECT_AT_LEAST_ONE_ITEM, SSMSMessages.class);
		if (selectionEnable == false) {
			return null;
		}
		
		for (KernelTenant kernelTenant : tenantsScheduledForDeactivation) {
			if (kernelTenant.isMaster()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
						SSMSMessages.class, MESSAGE_WARN_MASTER_CHANGE_STATUS, kernelTenant.getTenantId());
				return null;
			}
			if(kernelTenant.isDefaultTenant()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
						SSMSMessages.class, MESSAGE_WARN_DEFAULT_CHANGE_STATUS, kernelTenant.getTenantId());
				return null;
			}
		}
		
		boolean allActive = tenantsScheduledForDeactivation.stream().allMatch(KernelTenant::isTenantActive);
		if (allActive == false) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
					SSMSMessages.class, MESSAGE_WARN_CAN_NOT_DEACTIVATED_ALL);
			return null;
		}

		setCurrentDialogMode(DEACTIVATION_DIALOG);
		return SSMSNavigationRules.DIALOG_CONFIRMATION_TENANT_DELETION.getKey();
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_deactivateTenant(ReturnEvent event) {
		List<String> deactivatedTenants = Lists.newArrayList();
		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {
			boolean updated = false;
			for (KernelTenant kernelTenant : tenantsScheduledForDeactivation) {
				try {
					tenantManager.createTenantDeactivationRequest(kernelTenant.getId());
					kernelCommunication.notifyChangedTenant(kernelTenant.getId());
					deactivatedTenants.add(kernelTenant.getTenantId());
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO,
							SSMSMessages.class, MESSAGE_INFO_DEACTIVATION_INFO_SEND, kernelTenant.getTenantId());
					updated = true;
				} catch (KernelTenantException | EventRequestException e) {
					logger.warn(() -> String.format("Error during attempt to deactivate tenant: %s. ", kernelTenant.getTenantId()), e);
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
							SSMSMessages.class, MESSAGE_ERROR_CAN_NOT_DEACTIVATED, kernelTenant.getTenantId());
				}
			}
			logger.info(() -> "De-activate requests were sent for tenants: " + String.join(",", deactivatedTenants));

			if (updated) {
				kernelTenantBean.reloadTenants();
			}
		}
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_activateTenant() {
		logger.info("activateTenant");

		tenantsScheduledForActivation = new ArrayList<>();

		boolean selectionEnable = jsfKernelBean.processSelection(dataTable.getComponent(),
				(TableSelectionProcessingInterface<KernelTenantDto>) selectedTenantDto -> tenantsScheduledForActivation
						.add(selectedTenantDto.getKernelTenant()), MESSAGE_SELECT_AT_LEAST_ONE_ITEM, SSMSMessages.class);
		if (selectionEnable == false) {
			return null;
		}

		for (KernelTenant kernelTenant : tenantsScheduledForActivation) {
			if (kernelTenant.isMaster()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
						SSMSMessages.class, MESSAGE_WARN_MASTER_CHANGE_STATUS, kernelTenant.getTenantId());
				return null;
			}

			if(kernelTenant.isDefaultTenant()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
						SSMSMessages.class, MESSAGE_WARN_DEFAULT_CHANGE_STATUS, kernelTenant.getTenantId());
				return null;
			}
		}

		setCurrentDialogMode(ACTIVATION_DIALOG);
		return SSMSNavigationRules.DIALOG_CONFIRMATION_TENANT_DELETION.getKey();
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_activateTenant(ReturnEvent event) {
		List<String> activatedTenants = Lists.newArrayList();
		if (ConfirmationBean.CONTINUE.equals(event.getReturnValue())) {
			boolean updated = false;
			for (KernelTenant kernelTenant : tenantsScheduledForActivation) {
				try {
					tenantManager.activateTenant(kernelTenant.getId());
					kernelCommunication.notifyChangedTenant(kernelTenant.getId());
					activatedTenants.add(kernelTenant.getTenantId());
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO,
							SSMSMessages.class, MESSAGE_INFO_TENANT_ACTIVATED, kernelTenant.getTenantId());
					updated = true;
				} catch (KernelTenantException e) {
					logger.warn(() -> "Error at activating tenant: " + kernelTenant.getTenantId(), e);
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
							SSMSMessages.class, getErrorMessagePropertyKey(e), kernelTenant.getTenantId());
				}
			}
			logger.info(() -> "Activated tenants:" + String.join(",", activatedTenants));

			if (updated) {
				kernelTenantBean.reloadTenants();
			}
		}
	}

	private String getErrorMessagePropertyKey(KernelTenantException kernelTenantException) {
		KernelTenantException.ErrorCode errorCode = kernelTenantException.getErrorCode();
		String errorMessagePropertyKey;

		switch (errorCode){
			case INVALID_TENANT_ACCESS:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED_INVALID_ACCESS;
				break;
			case TENANT_NOT_FOUND:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED_NOT_FOUND;
				break;
			case INVALID_TENANT_ID:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED_INVALID_ID;
				break;
			case FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED_MAX_PORTAL_RESTRICTIONS;
				break;
			case TENANT_ALREADY_ACTIVED:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED_ALREADY_ACTIVE;
				break;
			default:
				errorMessagePropertyKey = MESSAGE_ERROR_CAN_NOT_ACTIVATED;
		}

		return  errorMessagePropertyKey;
	}

	public List<String> getSelectedTenantNames() {
		if (ACTIVATION_DIALOG == this.currentDialogMode) {
			return retrieveSelectedTenantNames(tenantsScheduledForActivation);
		}

		return retrieveSelectedTenantNames(tenantsScheduledForDeactivation);
	}

	private List<String> retrieveSelectedTenantNames(List<KernelTenant> source) {
		return source.stream()
				.map(KernelTenant::getTenantId)
				.collect(Collectors.toList());
	}

	public String continueAction() {
        RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CONTINUE, null);
        return ConfirmationBean.CONTINUE;
    }

	public String cancel() {
        RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
        return ConfirmationBean.CANCEL;
	}

	public void setCurrentDialogMode(int currentDialogMode) {
		this.currentDialogMode = currentDialogMode;
	}
}