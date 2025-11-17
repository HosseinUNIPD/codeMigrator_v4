package com.kobil.ssms.kernel.presentation.jsf.portalServices;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import javax.xml.bind.JAXBException;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.licencing.LicenceException;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.string.StringUtils;

/**
 * This class allows to read the product information.
 * 
 * @author Emanuel Galea
 * 
 */
@Named("portalServicesBean")
@SessionScoped
public class PortalServicesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(PortalServicesBean.class);

	@Inject
	private transient KernelCommunicationInterface kernelCommunicationInterface;

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	private transient KernelConfigLogic kernelConfigLogic;

	@Inject
	private transient LicenceService licenceService;

	@Inject
	transient LocaleBean locale;

	private static final String MESSAGE_PORTALID_EMPTY_OR_NONASCII = "view.portalServices.error.portalIDEmptyOrNonAscii";
	private static final String MESSAGE_SHAREDSECRET_EMPTY_OR_NONASCII = "view.portalServices.error.sharedSecretEmptyOrNonAscii";
	private static final String MESSAGE_PORTAL_LICENCE = "view.portalServices.error.portalLicence";
	private static final String MESSAGE_DUP_PORTALID = "view.portalServices.error.dupPortalId";
	private static final String MESSAGE_NOT_ALLOWED_CHAR_PORTALID = "view.portalServices.error.notAllowedCharPortalId";
    private	static final String MESSAGE_LICENCE_EXPIRED = "view.portalServices.error.licenceExpired";
	private static final String MESSAGE_SAVE_SUCCESS = "view.portalServices.info.saved";
	private static final String MESSAGE_ERROR_COMMON = "application.text.error";

	private static final String MESSAGE_SERVICES_DISABLED = "view.portalServices.warning.disabled";
	private static final String COLON_CHAR = ":";
	
	private ComponentReference<UIXComponent> messageDisplay;

	private ComponentReference<UIXTable> table;

	private boolean authenticationRequired = true;

	private List<PortalService> portalList;

	/**
	 * Sets the message component.
	 * 
	 * @param messageDisplay		The message component.
	 */
	public void setMessageDisplay(final UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * Gets the message component.
	 * 
	 * @return	The message component.
	 */
	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	/**
	 * Sets the data table.
	 * 
	 * @param table		The table.
	 */
	public void setDataTable(final UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	/**
	 * Gets the data table.
	 * 
	 * @return		The data table.
	 */
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	@PostConstruct
	void init() {
		action_reload();
	}

	/**
	 * Reloads the data.
	 */
	public void action_reload() {
		logger.info("reload PortalServices");
		PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
		Collection<PortalService> portals = portalServicesConfig.getPortals().values();
		portalList = new ArrayList<>();
		portalList.addAll(portals);
		authenticationRequired = portalServicesConfig.isAuthenticationRequired();
		logger.info("reload PortalServices done for " + portalList.size() + " items.");
	}
    
	@CheckPermission(value = KernelPermissions.S_SSMS_PORTAL_SERVICES_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_addPortal() {
		try {
			licenceService.checkExpired(KernelModuleControl.ID);
		} catch (LicenceException e) {
			String message = "Could not add portal service , expired licence";
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_LICENCE_EXPIRED);
			logger.warn(message, e);
			return;
		}
		portalList.add(new PortalService("*** NEW-PORTAL ***", "", ""));
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_PORTAL_SERVICES_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_removePortal() {
		logger.info("remove portalService");

		final List<PortalService> rowsForDeletion = new ArrayList<>();

		jsfKernelBean.processSelection(getDataTable(),
				(TableSelectionProcessingInterface<PortalService>) rowsForDeletion::add, "application.warning.selectOne.text", getMessageClass());

		for (PortalService portalService : rowsForDeletion) {
			logger.info("remove portalService " + portalService.getPortalId());
			portalList.remove(portalService);
		}
		logger.info("remove portalService done.");
	}

	/**
	 * 
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_PORTAL_SERVICES_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_save() {
		logger.info("save portalServices");

		PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
		int existingPortalsNumberOfTenant = portalServicesConfig.getPortals().size();
		
		int rowCount = table.getComponent().getRowCount();
		PortalService portalService;
		HashMap<String, PortalService> portalsToBeSavedByTenant = new HashMap<>(rowCount);
		for (int ind = 0; ind < rowCount; ind++) {
			portalService = (PortalService) table.getComponent().getRowData(ind);
			portalService.trimAll();
			String portalId = portalService.getPortalId();
			if (!StringUtils.isNonEmptyAsciiString(portalId)) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(),
						MESSAGE_PORTALID_EMPTY_OR_NONASCII, portalId);
				return;
			}
			if (!StringUtils.isNonEmptyAsciiString(portalService.getSharedSecret())) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(),
						MESSAGE_SHAREDSECRET_EMPTY_OR_NONASCII, portalId);
				return;
			}
			if (portalsToBeSavedByTenant.get(portalId) != null) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_DUP_PORTALID);
				return;
			}
			if (portalId.contains(COLON_CHAR)){
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_NOT_ALLOWED_CHAR_PORTALID , COLON_CHAR , portalId);
				return;
			}
			portalsToBeSavedByTenant.put(portalId, portalService);
		}
		if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES) == false) {
			int maxPortalsAllowed = licenceService.getRestrictionValue(KernelModuleControl.ID,
					KernelModuleControl.RESTRICTION_MAX_PORTAL);
			if (maxPortalsAllowed == 0) {
				maxPortalsAllowed = 1;
			}
			
			/*
			 * if portalsToBeSavedByTenant.size() < existingPortalsNumberOfTenant, means Portal-config has been removed
			 * from current tenant, so we don't check for license
			 */
			if (portalsToBeSavedByTenant.size() >= existingPortalsNumberOfTenant) {
				List<PortalServicesConfig> portalConfigsForAllTenants = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();

				int portalsTotalNumberInSSMS = portalConfigsForAllTenants.stream()
						.map(aPortalServicesConfig -> aPortalServicesConfig.getPortals().size())
						.mapToInt(Integer::intValue)
						.sum();
				
				if(portalsTotalNumberInSSMS - existingPortalsNumberOfTenant + portalsToBeSavedByTenant.size() > maxPortalsAllowed) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_PORTAL_LICENCE);
					return;
				}
			}
		}

		portalServicesConfig.setPortals(portalsToBeSavedByTenant);
		portalServicesConfig.setAuthenticationRequired(authenticationRequired);
		try {
			kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
		} catch (JAXBException e) {
			String message = "Could not marshal PortalServices";
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_ERROR_COMMON);
			logger.warn(message, e);
			return;
		} catch (DatabaseDecryptionException e) {
			String message = "Could not marshal PortalServices, invalid DB key";
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_ERROR_COMMON);
			logger.warn(message, e);
			return;
		}

		try {
			List<NodeResponse<Boolean>> responseList = kernelCommunicationInterface.triggerClusterEvent(
					KernelModuleControl.ID, ClusterEvent.PORTAL_SERVICES_UPDATE, null);
			String msg = KernelCommunicationLogic.getUpdatedMessage(responseList, locale.getLocale());
			if (msg.length() > 0) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, msg);
			}
			if (authenticationRequired == true && portalsToBeSavedByTenant.isEmpty()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(), MESSAGE_SERVICES_DISABLED);
			}
			logger.info("saving portalServices succeeded");
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_SAVE_SUCCESS);
		} catch (LogicLayerException e) {
			String message = "Could not notify cluster nodes";
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_ERROR_COMMON);
			logger.warn(message, e);
		}

	}

	public List<PortalService> getPortals() {
		if (portalList == null) {
			action_reload();
		}
		return portalList;
	}

	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

}
