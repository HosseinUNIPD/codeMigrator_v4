package com.kobil.ssms.kernel.presentation.jsf.licencing;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.UploadedFile;
import org.apache.myfaces.trinidad.util.ComponentReference;
import org.w3c.dom.Node;

import com.kobil.ssms.kernel.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.XMLException;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.licencing.LicenceComponent;
import com.kobil.ssms.kernel.logic.licencing.LicenceDifference;
import com.kobil.ssms.kernel.logic.licencing.LicenceException;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceManagementLogic;
import com.kobil.ssms.kernel.logic.licencing.LicencePublicKey;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.licencing.LicenceService.ModuleLicenceInfo;
import com.kobil.ssms.kernel.logic.licencing.LicenceUtils;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * This class allows to manage the ssms licence.
 * 
 * @author Christian Valentin
 * 
 */
@Named("licenceManagementBean")
@SessionScoped
public class LicenceManagementBean implements Serializable {

	private static final String MESSAGE_INFO_UPDATED = "view.licenceManagement.info.licence.updated";
	private static final String MESSAGE_INFO_LICENCE_NODIFFERENCES = "view.licenceManagement.info.licence.nodifferences";
	private static final String MESSAGE_WARN_CANCELED = "view.licenceManagement.warning.canceled";
	private static final String MESSAGE_ERROR_SPECIFY_XML_FILE = "view.licenceManagement.error.specifyXMLFile";
	private static final String MESSAGE_ERROR_SIZE_LIMIT = "view.licenceManagement.error.sizeLimit";
	private static final String MESSAGE_ERROR_READ_LICENCE = "view.licenceManagement.error.readLicence";
	private static final String MESSAGE_ERROR_LICENCE_COMPARE_ERROR = "view.licenceManagement.error.licenceCompareError";
	private static final String MESSAGE_ERROR_LICENCE_SIGNATURE_ERROR = "view.licenceManagement.error.licenceSignatureError";
	private static final String MESSAGE_ERROR_LICENCE_SIGNATURE_INVALID = "view.licenceManagement.error.licenceSignatureInvalid";
	private static final String MESSAGE_ERROR_LICENCE_CHECK_FAILED = "view.licenceManagement.error.licenceCheckFailed";
	private static final String MESSAGE_ERROR_LICENCE_CUSTOMER_MATCH_CHECK_FAILED = "view.licenceManagement.error.customerMatchCheckFailed";
	private static final String MESSAGE_ERROR_DBWRITING = "view.licenceManagement.error.writeLicenceToDatabaseError";

	private static final Logger logger = Logger.getLogger(LicenceManagementBean.class);

	private static final long serialVersionUID = 1L;

	private ComponentReference<UIXComponent> messageDisplay;

	private transient UploadedFile licenceFile;

	private List<LicenceComponent> licenceComponents;

	@Inject
	transient LicenceService licenceService;

	@Inject
	protected transient KernelCommunicationInterface kernelCommunication;

	@Inject
	transient LicenceManagementLogic licenceManagementLogic;

	@Inject
	private LicenceLogic licenceLogic;

	@Inject
	protected transient JSFKernelBean jsfKernelBean;

	@Inject
	transient LocaleBean locale;

	@Inject
	transient EntityManager em;

	/**
	 * @return the licenceFile
	 */
	public UploadedFile getLicenceFile() {
		return licenceFile;
	}

	/**
	 * @param licenceFile
	 *            the licenceFile to set
	 */
	public void setLicenceFile(UploadedFile licenceFile) {
		this.licenceFile = licenceFile;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * 
	 * @return
	 */
	@CheckPermission(value = KernelPermissions.S_SSMS_LICENCE_UPLOAD, messageFaces = MessagingStrategy.EXCEPTION)
	public String uploadLicenceFile() {
		logger.info("uploadLicenceFile");

		// check if getLicenceFile != null
		if (this.getLicenceFile() == null) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_SPECIFY_XML_FILE, locale.getLocale()));
			return null;
		}
		if (getLicenceFile().getLength() > Integer.MAX_VALUE) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_SIZE_LIMIT, locale.getLocale()));

			return null;
		}

		byte[] licenceFileBytes = new byte[(int) getLicenceFile().getLength()];
		DataInputStream dis = null;
		try {
			dis = new DataInputStream(getLicenceFile().getInputStream());
			dis.readFully(licenceFileBytes);
		} catch (IOException e) {
			logger.warn("reading licence file failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_READ_LICENCE, locale.getLocale()));
			return null;
		} finally {
			StreamUtils.close(dis);
		}

		// check the xml file versus the xsd
		boolean error = false;

		InputStream is = null;
		try {
			UploadedFile licenceFile = getLicenceFile();
			if (licenceFile == null) {
				// TODO: change error message
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
						SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_CHECK_FAILED, locale.getLocale()));
				return null;
			}

			is = licenceFile.getInputStream();
			LicenceUtils.checkLicenceSchema(is);
		} catch (XMLException e) {
			logger.warn("licence check failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_CHECK_FAILED, locale.getLocale()));
			return null;
		} catch (IOException e) {
			logger.warn("licence check failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_CHECK_FAILED, locale.getLocale()));
			return null;
		} finally {
			StreamUtils.close(is);
		}

		// verify the licence's signature
		if (!error) {
			try {
				if (!LicenceUtils.verifySignature(
						Utils.generateRSAPublicKeyFromDEREncoding(Base64.decode(LicencePublicKey.base64EncodedPubKey)),
						new ByteArrayInputStream(licenceFileBytes))) {
					if (!LicenceUtils.verifySignature(Utils.generateRSAPublicKeyFromDEREncoding(Base64
							.decode(LicencePublicKey.base64EncodedProductionRootPublicKey)), new ByteArrayInputStream(
							licenceFileBytes))) {
						if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES_IMPORT_CHECK) == false) {
							logger.warn("invalid signature");
							jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.getMessage(
									MESSAGE_ERROR_LICENCE_SIGNATURE_INVALID, locale.getLocale()));
							return null;
						}
					}
				}

				// FIXME: do not catch exception
			} catch (Exception e) {
				logger.warn("verification of signature failed", e);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
						SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_SIGNATURE_ERROR, locale.getLocale()));
				return null;
			}
			if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES_IMPORT_CHECK) == false) {
				if (!licenceService.isLicenceMatchingCustomer(new ByteArrayInputStream(licenceFileBytes))) {
					logger.info("Licence does not match customer.");
					jsfKernelBean.addFacesMessage(
							FacesMessage.SEVERITY_ERROR,
							SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_CUSTOMER_MATCH_CHECK_FAILED,
									locale.getLocale()));
					return null;
				}
			}
		}

		Node licence = licenceService.getActiveLicence();
		if (licence == null) {
			logger.info("No active licence file found. Uploaded licence will be stored.");
			writeLicenceToDB(licenceFileBytes);
			return null;
		} else {
			/**
			 * compare licences
			 */
			List<LicenceDifference> differences;
			try {
				differences = licenceLogic.compareLicences(licence, licenceFileBytes);
			} catch (IOException e) {
				logger.warn("Error during comparison of current and new licence.");
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
						SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_COMPARE_ERROR, locale.getLocale()));
				return null;
			}
			/**
			 * if there are no differences, just print a message
			 */
			if (differences.size() == 0) {
				logger.info("Current and new licence are equal.");
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO,
						SSMSMessages.getMessage(MESSAGE_INFO_LICENCE_NODIFFERENCES, locale.getLocale()));
				return null;
			}
			licenceService.licenceUpdated();
			logger.info("Licence successfully updated.");

			/**
			 * put parameter into dialogue and return dialogue outcome
			 */
			Map<String, Object> pageFlowScope = RequestContext.getCurrentInstance().getPageFlowScope();
			pageFlowScope.put(LicenceConfirmationBean.P_DIFFERENCES, differences);
			pageFlowScope.put(LicenceConfirmationBean.P_LICENCEBYTES, licenceFileBytes);
			return SSMSNavigationRules.DIALOG_LICENCE_CONFIRMATION.getKey();
		}
	}

	public List<LicenceComponent> getLicencedComponents() {

		return licenceComponents;
	}

	public void reloadLicenceInformation() {
		logger.info("reload LicenceInformation");

		Map<String, ModuleLicenceInfo> licenceInfos = licenceService.getLicenceInfos();
		
		// if there is no licence available - show nothing
		if (licenceInfos == null) {
			logger.info("No licenceComponents found.");
			licenceComponents = new ArrayList<LicenceComponent>();
			return;
		}

		licenceComponents = licenceLogic.getComponentList(licenceInfos);
		logger.info("Number of found licenceComponents: " + this.licenceComponents.size());
	}

	/**
	 * 
	 * @param event
	 */
	public void returnLicenceConfirmation(ReturnEvent event) {
		if (LicenceConfirmationBean.OK.equals(event.getReturnValue())) {
			Map<Object, Object> parameters = event.getReturnParameters();
			byte[] licenceFileBytes = (byte[]) parameters.get(LicenceConfirmationBean.P_LICENCEBYTES);

			writeLicenceToDB(licenceFileBytes);
		} else {
			logger.info("Operator cancelled licence update.");
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN,
					SSMSMessages.getMessage(MESSAGE_WARN_CANCELED, locale.getLocale()));
		}
	}

	/**
	 * @param licenceFileBytes
	 */
	private void writeLicenceToDB(byte[] licenceFileBytes) {
		try {
			licenceManagementLogic.writeLicenceToDB(new String(licenceFileBytes, StandardCharsets.UTF_8));
			logger.info("Uploaded licence was successfully stored.");

			triggerLicenceUpdate();
		} catch (LicenceException e) {
			logger.warn("Failed to trigger licence update - licence signature invalid.", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_LICENCE_SIGNATURE_INVALID, locale.getLocale()));
			return;
		} catch (Exception e) {
			logger.warn("Uploaded licence could not be stored.", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.getMessage(MESSAGE_ERROR_DBWRITING, locale.getLocale()));
		}
	}

	private void triggerLicenceUpdate() {
		licenceService.licenceUpdated(); // the local
		try {
			List<NodeResponse<Boolean>> responseList = kernelCommunication.triggerClusterEvent(KernelModuleControl.ID, ClusterEvent.LICENCE_UPDATE, null);
			String msg = KernelCommunicationLogic.getUpdatedMessage(responseList, locale.getLocale());
			if (msg.length() > 0) {
				logger.info("Triggering the licence update to other nodes got following answer: " + msg);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, msg);
				return;
			}
		} catch (LogicLayerException e) {
			logger.warn("Failed to trigger the licence update to other nodes", e);
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Failed to trigger the licence", null));
			return;
		}

		logger.info("Triggered the licence update to other nodes.");
		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO,
				SSMSMessages.getMessage(MESSAGE_INFO_UPDATED, locale.getLocale()));
	}
}
