package com.kobil.ssms.kernel.presentation.jsf.licencing;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.LaunchEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * Implements the edit ssms ca dialog logic.
 * 
 * @author Roman Trenda
 *
 */
@SessionScoped
@Named("editSsmsCaBean")
public class EditSsmsCaBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(EditSsmsCaBean.class);

	public static final String MUST_ENTER_PASSWORD = "view.licenceManagement.editSsmsCa.error.passPhrase.blank";
	public static final String MUST_ENTER_OLD_PASSWORD = "view.licenceManagement.editSsmsCa.error.oldPassPhrase.blank";
	public static final String PASSWORD_TOO_SHORT = "view.licenceManagement.editSsmsCa.error.passPhrase.tooShort";
	public static final String PASSWORT_REPETIION_NOT_EQUAL = "view.licenceManagement.editSsmsCa.error.pwdRepetitionNotEqual";
	public static final String PASSWORD_CHANGED = "view.licenceManagement.editSsmsCa.info.passwordChanged";
	public static final String PASSWORD_CHANGE_FAILED_CA_NOT_UNIQUE = "view.licenceManagement.editSsmsCa.error.caNotUnique";
	public static final String PASSWORD_CHANGE_FAILED_CA_NOT_FOUND = "view.licenceManagement.editSsmsCa.error.caNotFound";
	public static final String PASSWORD_NOT_CHANGED_WRONG_PWD = "view.licenceManagement.editSsmsCa.error.wrongPassword";
	public static final String PASSWORD_MUST_NOT_MATCH_OLD = "view.licenceManagement.editSsmsCa.error.oldAndNewPasswordsMatch";

	private ComponentReference<UIXComponent> messageDisplay;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	transient RoleCertificateManager roleCertificateManager;

	private String passPhrase;

	private String passPhraseConfirmation;

	private String oldPassPhrase;

	private boolean showClientPassword;
	
	// this flag determines if a save message is displayed in the dialog
	private boolean saved;
	
	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	/**
	 * Changes the password. 
	 * 
	 * @return	
	 */
	public String action_changePassword() {
		saved = false;
		
		if (!checkInput()) {
			return null;
		}

		changePassword();

		return null;
	}

	private void changePassword() {
		LOGGER.info("changePassword");

		try {
            roleCertificateManager.changeCaPassword(oldPassPhrase, passPhrase);
            
            LOGGER.info("SSMS CA password changed.");

            saved = true;
        } catch (RoleCertificateLogicException e) {
            LOGGER.error("Could not change SSMS-CA password:", e);
            
            if (RoleCertificateErrorCode.WRONG_PASSWORD.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_NOT_CHANGED_WRONG_PWD);
            } else if (RoleCertificateErrorCode.CERTIFICATE_NOT_UNIQUE.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_CHANGE_FAILED_CA_NOT_UNIQUE);
            } else if (RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_CHANGE_FAILED_CA_NOT_FOUND);
            } else if (RoleCertificateErrorCode.DECRYPTING_FAILED.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_NOT_CHANGED_WRONG_PWD);
            } 
        }
	}
	
	/**
	 * Cleans all values.
	 */
	private void cleanValues() {
		// clean the values
		passPhrase = null;
		passPhraseConfirmation = null;
		oldPassPhrase = null;
		saved = false;
	}

	/**
	 * Checks the entered data.
	 * 
	 * @return
	 */
	private boolean checkInput() {
		if (passPhrase == null || passPhrase.isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_PASSWORD);

			return false;
		}

		if (passPhrase.length() < 4) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_TOO_SHORT);
			
			return false;				
		}

		if (oldPassPhrase == null || oldPassPhrase.isEmpty()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MUST_ENTER_OLD_PASSWORD);
			
			return false;
		}
				
		if (!showClientPassword && !passPhrase.equals(passPhraseConfirmation)) {
			jsfKernelBean
					.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORT_REPETIION_NOT_EQUAL);

			return false;
		}

		if (passPhrase.equals(oldPassPhrase)) {
			jsfKernelBean
					.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, PASSWORD_MUST_NOT_MATCH_OLD);

			return false;
		}

		return true;
	}

	/**
	 * When using the windows close button in the upper right corner it can be that the members of this bean are not cleaned up, 
	 * because it is a session scoped bean.  
	 * @param event
	 */
	public void launchListener_clean(LaunchEvent event) {
		cleanValues();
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

	/**
	 * @param showClientPassword the showClientPassword to set
	 */
	public boolean isShowClientPassword() {
		return showClientPassword;
	}

	/**
	 * @param showClientPassword the showClientPassword to set
	 */
	public void setShowClientPassword(boolean showClientPassword) {
		this.showClientPassword = showClientPassword;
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
	 * @return the saved
	 */
	public boolean isSaved() {
		return saved;
	}

	/**
	 * @param saved the saved to set
	 */
	public void setSaved(boolean saved) {
		this.saved = saved;
	}
}
