package com.kobil.ssms.kernel.presentation.jsf.roles;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.LaunchEvent;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.constants.KernelOperatorMessageConstants;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequest;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.OperatorRequest;
import com.kobil.ssms.kernel.logic.eventrequest.RenewCertificateRequest;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.util.RandomUtils;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Implements the operator add/change dialog logic.
 * <br>FIXME - refactor it to conversation scoped
 * 
 * @author Roman Trenda
 * @author Markus Alberstadt / Kobil Systems GmbH
 *
 *
 */
@SessionScoped
@Named("editOperatorBean")
public class EditOperatorBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(EditOperatorBean.class);

	private static final String MUST_ENTER_NAME = "view.certManagement.error.name.blank";
	private static final String MUST_ENTER_EMAIL = "view.certManagement.error.email.blank";
	private static final String MUST_SELECT_ROLE = "view.certManagement.error.role.blank";
	private static final String MUST_ENTER_PASSWORD = "view.certManagement.error.passPhrase.blank";
	private static final String MUST_ENTER_OLD_PASSWORD = "view.certManagement.error.oldPassPhrase.blank";
	private static final String MUST_ENTER_CA_PASSWORD = "view.certManagement.error.caPassPhrase.blank";
	private static final String PASSWORD_TOO_SHORT = "view.certManagement.error.passPhrase.tooShort";
	private static final String PASSWORD_REPETITION_NOT_EQUAL = "view.certManagement.error.pwdRepetitionNotEqual";
	private static final String INVALID_EMAIL_FORMAT = "view.certManagement.error.invalid.email.text";
	private static final String OPERATOR_ADDED = "view.certManagement.info.operatorAdded";
	private static final String OPERATOR_REQUEST = "view.certManagement.info.operatorRequest";
	private static final String RENEW_CERTIFICATE_REQUEST = "view.certManagement.info.renewCertificateRequest";
	private static final String OPERATOR_CHANGED = "view.certManagement.info.operatorChanged";
	private static final String OPERATOR_NOT_CHANGED = "view.certManagement.info.operatorNotChanged";
	private static final String OPERATOR_NOT_CHANGED_WRONG_PWD = "view.certManagement.info.operatorNotChanged.wrongPassword";
	private static final String INTERNAL_ERROR = "application.text.error";
	private static final String CHANGE_ROLE_OF_CURRENT_OPERATOR_FORBIDDEN = "view.certManagement.error.changeOperatorRole.equals.CurrentOperator";

	private static final String REQUEST_ERROR = "view.certManagement.error.request.text";


	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	@Named("kernelSettings")
	transient KernelSettings kernelSettings;

	@Inject
	transient RoleCertificateManager roleCertificateManager;

	@Inject
	private transient UserSession userSession;

	@Inject
	private transient KernelRoleLogic kernelRoleLogic;

	@Inject
	private transient KernelConfigLogic kernelConfigLogic;

	@Inject
	private transient EventRequestLogic eventRequestLogic;

	@Inject
	private transient TenantContext tenantCtx;
	
	@Inject
	private transient EventRequestManager requestManager;

	@Inject
	private RoleCertificateManagementBean roleCertificateManagementBean;


	private Boolean editMode;

	/**RoleId, which is selected in the Edit-dialog (not in the dialog Administration--AccessManagement--OperatorManagement!)
	 * 
	 */
	private Integer selectedRoleId;

	private String email;

	private String name;

	private String passPhrase;

	private String passPhraseConfirmation;

	private String caPassPhrase;
	
	private String oldPassPhrase;

	private boolean showClientPassword;

	/**Data of the item selected in the dialog Administration--AccessManagement--OperatorManagement
	 * 
	 */
	private CertificateInfoObject certificateInfoObject;
	
	private CertificateInfoObject certToRenew;
	
	private boolean reNew = false;
	
	private boolean lockOldCert = false;
	
	private boolean requestCreated;
	private boolean operatorChanged;

	private List<KernelRole> activeRoles; 	

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * @return the addMode
	 */
	public Boolean getEditMode() {
		return editMode;
	}

	/**
	 * @param editMode the addMode to set
	 */
	public void setEditMode(Boolean editMode) {
		this.editMode = editMode;
	}
	


	/**
	 * Saves a new or changed operator. 
	 * 
	 * @return	
	 */
	public String action_changeOperator() {
		if (!checkInput()) {
			return null;
		}

		LOGGER.info("changeOperator with editMode=" + editMode);
		if (editMode) {
			changeCertificate();
		} else {
			createCertificate();
		}

		return null;
	}

	private void changeCertificate() {
		X500Principal issuerDN = certificateInfoObject.getIssuerDN();
		BigInteger certSN = certificateInfoObject.getCertSN();
		String scn = certificateInfoObject.getSubjectCN();
		if(isUserChangingHisOwnRole()){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CHANGE_ROLE_OF_CURRENT_OPERATOR_FORBIDDEN, scn);
		} else {
			try {
				KernelRole selectedRole =  getKernelRoleByIdFromAvailable(this.getSelectedRoleId());
				if (selectedRole == null) {
					LOGGER.info("The selected role [RoleId=" + this.getSelectedRoleId() + "] does not exist.");
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, INTERNAL_ERROR);
					return;
				}
	            if (roleCertificateManager.changeCertificateRoleAndPassword(issuerDN, certSN, selectedRole, oldPassPhrase, passPhrase, email)) {
					LOGGER.info("Certificate changed to role " + selectedRole.getRole() + " and email " + email
							+ " for certificate (" + issuerDN + "," + certSN + ") by " + userSession.getPrincipal());

		            jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, OPERATOR_CHANGED, name);
		            operatorChanged = true;
	            } else {
	            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, OPERATOR_NOT_CHANGED, name);
	            }
	        } catch (RoleCertificateLogicException e) {
	            LOGGER.warn("Could not change certificate for operator [" + name + "]:", e);

	            if (RoleCertificateErrorCode.WRONG_PASSWORD.equals(e.getErrorCode())) {
	            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, OPERATOR_NOT_CHANGED_WRONG_PWD, name);
	            } else if (RoleCertificateErrorCode.DECRYPTING_FAILED.equals(e.getErrorCode())) {
	            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, OPERATOR_NOT_CHANGED_WRONG_PWD, name);
	            } else {
	            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, INTERNAL_ERROR);
	            }
	        }
		}
	}

	/**
	 * Creates a request for new operator or renew certificate.
	 *
	 */
	public void action_doRequest() {
		if (!checkInput()) {
			return;
		}

		EventRequest eventRequest;

		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName(getName());
		operatorRequest.setEmail(getEmail());
		operatorRequest.setPassword(passPhrase);
		operatorRequest.setRoleId(getSelectedRoleId());

		if (reNew) {
			RenewCertificateRequest renewCertificateRequest = new RenewCertificateRequest(operatorRequest);
			if (lockOldCert) {
				renewCertificateRequest.setIssuerDN(certToRenew.getIssuerDN().getName());
				renewCertificateRequest.setCertSN(certToRenew.getCertSN());
			}
			eventRequest = renewCertificateRequest;
		} else {
			eventRequest = operatorRequest;
		}

		try {
			LOGGER.info("Request for " + (reNew ? "renew certificate for operator " : "new operator ") + name + " was created.");
			eventRequestLogic.addRequest(eventRequest);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, reNew ? RENEW_CERTIFICATE_REQUEST : OPERATOR_REQUEST, name);
			requestCreated = true;
		} catch (Exception ex) {
			LOGGER.warn(ex.getMessage(), ex);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, REQUEST_ERROR);
		}
	}

	private boolean isUserChangingHisOwnRole() {
		return certificateInfoObject.getSubjectCN().equals(userSession.getCommonName())
				&& !Objects.equals(this.getSelectedRoleId(), certificateInfoObject.getRoleId());
	}

	public boolean isNeedCreateRequest() {
		return !tenantCtx.isCurrentTenantMaster()
				&& kernelConfigLogic.getSsmsCaPassPhrase() == null;
	}

	private void createCertificate() {
		CertificateDataObject creationData = new CertificateDataObject();
		creationData.setCn(getName());
		creationData.setEmail(getEmail());
		creationData.setKeyPass(passPhrase);
		creationData.setRoleId(getSelectedRoleId());
		creationData.setName(getName());
		if(kernelConfigLogic.getSsmsCaPassPhrase() == null) {
			creationData.setSignerKeyPass(caPassPhrase);
		}
		else {
			creationData.setSignerKeyPass(kernelConfigLogic.getSsmsCaPassPhrase());
		}
		try {
			// create the new certificate
			roleCertificateManager.addCertificate(creationData);
			LOGGER.info("New certificate for " + getName() + " and role id " + this.getSelectedRoleId() + " created by "
					+ userSession.getPrincipal());

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, OPERATOR_ADDED, name);
			
			if (lockOldCert) {
				requestManager.lockCertificate(certToRenew);
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, KernelOperatorMessageConstants.CERTIFICATE_BLOCKED, certToRenew.getIssuerDN(),
						String.valueOf(certToRenew.getCertSN()));
			}
			
			cleanValues();
			operatorChanged = true;
		} catch (RuntimeException dbe) {
			LOGGER.warn(dbe.getMessage(), dbe);

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, KernelOperatorMessageConstants.CREATION_ERROR);
		} catch (RoleCertificateLogicException dbe) {
			LOGGER.warn(dbe.getMessage(), dbe);
			
			if( dbe.getErrorCode().equals(RoleCertificateErrorCode.IS_USER_CERTIFICATE) ) {  			
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
						KernelOperatorMessageConstants.LOCK_CERT_FAILED_USER_ASSIGNED, String.valueOf(certToRenew.getCertSN()));
			}  else 

			// not really nice this check but we have no other possibility to check for decrypting error
			if (dbe.getMessage().contains("decrypt")) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, KernelOperatorMessageConstants.INVALID_CA_PASSWORD);
			} else {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, KernelOperatorMessageConstants.CREATION_ERROR);
			}
		}
	}
	
	/**
	 * It should be used one from EventRequestManager
	 * 
	 * @param certToLock
	 */
	@Deprecated
	public void lockCertificate(CertificateInfoObject certToLock) {
		X500Principal issuerDn = certToLock.getIssuerDN();
		BigInteger serialNumber = certToLock.getCertSN();

		try {
			roleCertificateManager.changeCertificateBlocked(issuerDn, serialNumber, true);

			LOGGER.info("Certificate with issuerDN=" + issuerDn + " and serial number=" + serialNumber
					+ " locked successful.");

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, KernelOperatorMessageConstants.CERTIFICATE_BLOCKED, issuerDn,
					serialNumber);
		} catch (RoleCertificateLogicException re) {
			LOGGER.warn(re.getMessage());
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
					KernelOperatorMessageConstants.LOCK_CERT_FAILED_USER_ASSIGNED, String.valueOf(serialNumber.longValue()));
		} catch (RuntimeException e) {
			LOGGER.warn(
					"Failed to lock certificate with issuerDN=" + issuerDn + " and serial number=" + serialNumber + ".",
					e);

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, INTERNAL_ERROR);
		}

	}
	
	/**
	 * when using the windows close button in the upper right corner it can be that the members of this bean are not cleaned up, 
	 * because it is a session scoped bean.  
	 * @param event
	 */
	public void launchListener_clean(LaunchEvent event) {
		cleanValues();
	}
	
	/**
	 * Cleans all values.
	 */
	private void cleanValues() {
		// clean the values
		name = null;
		email = null;
		selectedRoleId = null;
		passPhrase = null;
		passPhraseConfirmation = null;
		caPassPhrase = null;
		oldPassPhrase = null;
		showClientPassword = false;
		reNew = false;
		certToRenew = null;
		lockOldCert = false;
		requestCreated = false;
	}

	private boolean checkInput() {
		if (name == null || name.trim().isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_NAME);

			return false;
		}

		if (email == null || email.trim().isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_EMAIL);

			return false;
		}

		// check the email field, if it seems to be filled with a valid email string (not null, empty, contains at least
		// one '@' and one '.'.
		if (!RoleCertificateManager.checkStringForVaildEmailFormat(kernelSettings.getRolesEmailAddressPattern(), email)) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, INVALID_EMAIL_FORMAT);

			return false;
		}

		if (selectedRoleId == null || selectedRoleId <= 0) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_SELECT_ROLE);
			return false;
		}
		
		if (editMode) {
			if (passPhrase != null && !passPhrase.isEmpty() 
				&& (oldPassPhrase == null || oldPassPhrase.trim().isEmpty())) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_OLD_PASSWORD);
				return false;
			}
			if (oldPassPhrase != null && !oldPassPhrase.isEmpty()){
				// in edit mode and given old password the user has also chosen to change password
				if (passPhrase == null || passPhrase.trim().isEmpty()) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_PASSWORD);
					return false;
				}
				if (passPhrase.length() < 4) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_TOO_SHORT);
					return false;
				}			
			}
		}
		
		if (!editMode) {
			if (passPhrase == null || passPhrase.trim().isEmpty()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_PASSWORD);
				return false;
			}
			if (passPhrase.length() < 4) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_TOO_SHORT);
				return false;
			}
		}
					
		/*
		 * if showPassword is true never check if passphrases and passphraseconfirmation are equal (#32359, 16.05.)
		 */
		if (!showClientPassword && passPhrase != null && !passPhrase.equals(passPhraseConfirmation)) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_REPETITION_NOT_EQUAL);
			return false;
		}

		if (!editMode && kernelConfigLogic.getSsmsCaPassPhrase() == null && tenantCtx.isCurrentTenantMaster()) {
			if (caPassPhrase == null || caPassPhrase.trim().isEmpty()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_CA_PASSWORD);
				return false;
			}
		}

		return true;
	}

	/**
	 * Cancel the add or change of a push notification configuration.
	 * 
	 * @return	null
	 */
	public String action_cancel() {
		cleanValues();
		
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
		return ConfirmationBean.CANCEL;
	}

	/**
	 * Generates a password.
	 */
	public void action_createPassPhrase() {
		LOGGER.info("createPassPhrase");
		passPhrase = RandomUtils.generateRandomAlphaNumericString(10);
		LOGGER.info("createPassPhrase done");

		/*
		 * it will be not possible to toggle showClientPassword to off so do not display generated password in 
		 * disabled password confirmation field. It then will never be needed 
		 */
		passPhraseConfirmation = ""; 
		showClientPassword = true;
	}

	/**
	 * @return the role
	 */
	public Integer getSelectedRoleId() {
		return selectedRoleId;
	}

	/**
	 * @param roleId the role to set
	 */
	public void setSelectedRoleId(Integer roleId) {
		this.selectedRoleId = roleId;
	}

	/**
	 * @return the email
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * @param email the email to set
	 */
	public void setEmail(String email) {
		this.email = email;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the passPhrase
	 */
	public String getPassPhrase() {
		return passPhrase;
	}

	/**
	 * @param passPhrase the passPhrase to set
	 */
	public void setPassPhrase(String passPhrase) {
		this.passPhrase = passPhrase;
	}

	/**
	 * @return the passPhraseConfirmation
	 */
	public String getPassPhraseConfirmation() {
		return passPhraseConfirmation;
	}

	/**
	 * @param passPhraseConfirmation the passPhraseConfirmation to set
	 */
	public void setPassPhraseConfirmation(String passPhraseConfirmation) {
		this.passPhraseConfirmation = passPhraseConfirmation;
	}

	public boolean isShowClientPassword() {
		return showClientPassword;
	}

	/**
	 * @param showClientPassword the showClientPassword to set
	 */
	public void setShowClientPassword(boolean showClientPassword) {
		this.showClientPassword = showClientPassword;
		
		// we need to delete the password, which was typed the second time for confirmation, to avoid displaying
		// the previously typed password 
		passPhraseConfirmation = "";
	}

	/**
	 * @return the caPassPhrase
	 */
	public String getCaPassPhrase() {
		return caPassPhrase;
	}

	/**
	 * @param caPassPhrase the caPassPhrase to set
	 */
	public void setCaPassPhrase(String caPassPhrase) {
		this.caPassPhrase = caPassPhrase;
	}

	/**
	 * @return the getCertificateInfoObject
	 */
	public CertificateInfoObject getCertificateInfoObject() {
		return certificateInfoObject;
	}

	/**
	 * @param certificateInfoObject the certificateInfoObject to set
	 */
	public void setCertificateDataObject(CertificateInfoObject certificateInfoObject) {
		this.certificateInfoObject = certificateInfoObject;
		
		name = certificateInfoObject.getName();
		email = certificateInfoObject.getEmail();
		selectedRoleId = certificateInfoObject.getRoleId();
	}

	/**
	 * @return the oldPassPhrase
	 */
	public String getOldPassPhrase() {
		return oldPassPhrase;
	}

	/**
	 * @param oldPassPhrase the oldPassPhrase to set
	 */
	public void setOldPassPhrase(String oldPassPhrase) {
		this.oldPassPhrase = oldPassPhrase;
	}
	
	/**
	 * Gets all available and active roles.
	 * 
	 * @return A list of all available and active roles or empty
	 */
	public List<KernelRole> getActiveRoles() {
		this.activeRoles = kernelRoleLogic.getActiveKernelRoles();
		return this.activeRoles;
	}
	
	private KernelRole getKernelRoleByIdFromAvailable(int roleId){
		for(KernelRole role : this.activeRoles) {
			if (role.getId() == roleId) {
				return role;
			}
		}
		return null;
	}

	public CertificateInfoObject getCertToRenew() {
		return certToRenew;
	}

	public void setCertToRenew(CertificateInfoObject certToRenew) {
		this.certToRenew = certToRenew;
		name = certToRenew.getName();
		email = certToRenew.getEmail();
		selectedRoleId = certToRenew.getRoleId();
	}

	public boolean isReNew() {
		return reNew;
	}

	public void setReNew(boolean reNew) {
		this.reNew = reNew;
	}

	public boolean isLockOldCert() {
		return lockOldCert;
	}

	public void setLockOldCert(boolean lockOldCert) {
		this.lockOldCert = lockOldCert;
	}

	public boolean isRequestCreated() {
		return requestCreated;
	}

	public void setRequestCreated(boolean requestCreated) {
		this.requestCreated = requestCreated;
	}

	public void checkUpdate(ReturnEvent event) {
		if (operatorChanged) {
			operatorChanged = false;
			roleCertificateManagementBean.reload();
		}
	}
}
