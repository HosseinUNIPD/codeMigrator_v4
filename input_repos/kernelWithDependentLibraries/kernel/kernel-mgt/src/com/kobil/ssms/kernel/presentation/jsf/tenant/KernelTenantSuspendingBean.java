package com.kobil.ssms.kernel.presentation.jsf.tenant;

import java.io.IOException;
import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.presentation.jsf.KernelNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

@Named("kernelTenantSuspendingBean")
@SessionScoped
public class KernelTenantSuspendingBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelTenantSuspendingBean.class);

	@Inject
	JSFKernelBean jsfKernelBean;

	@Inject
	TenantContext tenantCtx;

	@Inject
	TenantManager tenantManager;

	@Inject
	KernelNavigationBean kernelNavigationBean;

	@Inject
	KernelTenantLogic kernelTenantLogic;
	
	@Inject 
	private KernelCommunicationInterface kernelCommunication;

	private UIXComponent messageDisplay;

	public UIXComponent getMessageDisplay() {
		return messageDisplay;
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = messageDisplay;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_SUSPEND, messageFaces = CheckPermission.MessagingStrategy.EXCEPTION)
	public void returnListener_suspendTenant() throws KernelTenantException {

		UUID ksTenantId = tenantCtx.getKsTenantId();
		KernelTenant tenantFromDB = kernelTenantLogic.getKernelTenantByKsTenantId(ksTenantId);

		try {
			tenantManager.suspendTenant(ksTenantId);
			kernelCommunication.notifyChangedTenant(ksTenantId);

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,
					"Tenant " + tenantFromDB.getTenantId() + " is suspended!");
			logger.info("Suspended tenantId: " + tenantFromDB.getTenantId());
		} catch (KernelTenantException e) {

			if (e.getErrorCode() == KernelTenantException.ErrorCode.TENANT_SUSPENDED) {
				logger.warn("Tenant is already in 'suspended' state.");
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
						"Tenant is already in 'suspended' state.");
			} else {
				logger.warn("Error at suspending tenant: " + tenantFromDB.getTenantId(), e);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						"Tenant couldn't suspended !");
			}
		}
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_RESUME, messageFaces = CheckPermission.MessagingStrategy.EXCEPTION)
	public void returnListener_resumeTenant() throws KernelTenantException {

		UUID ksTenantId = tenantCtx.getKsTenantId();
		KernelTenant tenantFromDB = kernelTenantLogic.getKernelTenantByKsTenantId(ksTenantId);

		if(!tenantFromDB.isSuspended()){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					"Tenant is not in 'suspended' state!");
			return;
		}
		try {
			tenantManager.resumeTenant(ksTenantId);
			kernelCommunication.notifyChangedTenant(ksTenantId);

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,
					"Tenant " + tenantFromDB.getTenantId() + " is activated!");
			logger.info("Activated tenantId: " + tenantFromDB.getTenantId());
		} catch (KernelTenantException e) {
			logger.warn("Error at activating tenant: " + tenantFromDB.getTenantId(), e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					"Tenant couldn't be activated !");
		}
	}

	/**
	 * returns selected tenants loginId to suspend confirmation dialog
	 */
	public void continueAction() throws KernelTenantException {
		returnListener_suspendTenant();
	}

	public void cancel() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	public void continueResumeAction() throws KernelTenantException {
		returnListener_resumeTenant();
	}

	public void cancelResume() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	public void redirectToSelf(ReturnEvent event) throws IOException {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		sessionMap.remove("selectedModule");
		kernelNavigationBean.goInfo();

		FacesContext context = FacesContext.getCurrentInstance();
		ExternalContext eContext = context.getExternalContext();

		String contextPath = eContext.getRequestContextPath();
		String servletPath = eContext.getRequestServletPath();
		String viewId = context.getViewRoot().getViewId();
		eContext.redirect(eContext.encodeActionURL(contextPath + servletPath + viewId));
	}

	public boolean isTenantSuspended() throws KernelTenantException {
		UUID ksTenantId = tenantCtx.getKsTenantId();
		KernelTenant tenantFromDB = kernelTenantLogic.getKernelTenantByKsTenantId(ksTenantId);
		return tenantFromDB.isSuspended();
	}
}
