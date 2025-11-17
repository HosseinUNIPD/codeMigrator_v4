package com.kobil.ssms.kernel.presentation.jsf.licencing;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.PKCS12;
import org.apache.log4j.Logger;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * This class allows to manage the ssms ca.
 * 
 * @author Roman Trenda
 * 
 */
@Named("ssmsCaManagementBean")
@SessionScoped
public class SsmsCaManagementBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(SsmsCaManagementBean.class);

	public static final String DOWNLOAD_CA_FAILED_CA_NOT_UNIQUE = "view.licenceManagement.error.caNotUnique";
	public static final String DOWNLOAD_CA_FAILED_CA_NOT_FOUND = "view.licenceManagement.error.caNotFound";
	public static final String CA_PASSWORD_SAVED_SUCCESS = "view.licenceManagement.info.CASaved";
	public static final String CA_PASSWORD_REMOVED_SUCCESS = "view.licenceManagement.info.CARemoved";
	public static final String CA_PASSWORD_REMOVED_ERROR = "view.licenceManagement.info.CANotRemoved";
	public static final String CA_PASSWORD_NOT_VALID = "dialog.serverSSLCert.error.wrongCaPassword";
	public static final String CA_PASSWORD_NULL_OR_EMPTY = "dialog.serverSSLCert.error.noCaPassword";
	public static final String CA_PARSING_ERROR = "view.licenceManagement.info.ParsingCA";
	public static final String CA_DATABASE_ERROR = "dialog.group.error.database.operation.failed";

	private static final String ssmsCaFileName = "ssms-ca.crt"; 

	private ComponentReference<UIXComponent> messageDisplay;

	FacesContext context;

	@Inject
	protected transient JSFKernelBean jsfKernelBean;
	
	@Inject
	transient RoleCertificateManager roleCertificateManager;

	@Inject
	LicenceLogic licenceLogic;

	@Inject
	KernelConfigLogic kernelConfigLogic;

	private String CApass;

	/**
	* ssms-ca password is saved.
	*/
	private boolean saved;

	@PostConstruct
	public void init() {
		reloadSsmsCAInformation();
	}
	
	/**
	 * Downloads the SSMS-CA certificate.
	 */
	public void action_downloadSsmsCa() {
		LOGGER.info("downloadSsmsCa");
		KernelX509Certificate ssmsCaCert = null;
		reloadSsmsCAInformation();
		try {
			if(!saved && !certIsValid()) {
				return;
			}
			ssmsCaCert = roleCertificateManager.getSsmcCACertificate();
		} catch (RoleCertificateLogicException e) {
            LOGGER.warn("Could not download SSMS-CA:", e);
            
            if (RoleCertificateErrorCode.CERTIFICATE_NOT_UNIQUE.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, DOWNLOAD_CA_FAILED_CA_NOT_UNIQUE);
            } else if (RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND.equals(e.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, DOWNLOAD_CA_FAILED_CA_NOT_FOUND);
            }
            return;
		}

		byte[] cert = ssmsCaCert.getCert();
				
		if(this.context == null) {
			this.context = FacesContext.getCurrentInstance();
		}

		ExternalContext externalContext = context.getExternalContext();
		// Note: try-with-resources statement does not correctly close the outputstream, so we do it old-style.
		OutputStream outStream = null;
		try {
			// store the properties
			externalContext.responseReset();
			externalContext.setResponseContentType("text/plain");
			externalContext.addResponseHeader("Content-Disposition", "attachment;filename=\"" + ssmsCaFileName + "\"");
			
			outStream = externalContext.getResponseOutputStream();
			outStream.write(cert);
			outStream.flush();

			context.responseComplete();
			LOGGER.info("downloadSsmsCa done");
		} catch (IOException e) {
			LOGGER.error("Can't write file " + ssmsCaFileName, e);
		}	finally {
			StreamUtils.close(outStream);
		}
	}

	public void action_saveSsmsCa() {
		LOGGER.info("saveSsmsCa");

		try {
			if (certIsValid()) {
				licenceLogic.saveSsmsCAPassword(CApass);
				saved=true;
			} else {
				LOGGER.info("cert is not valid");
				return;
			}
		}catch (DatabaseEncryption.DatabaseDecryptionException e){
			LOGGER.warn("Could not save SSMS-CA:", e);
			jsfKernelBean
					.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_DATABASE_ERROR);
			return;
		}catch (RoleCertificateLogicException e){
			LOGGER.warn("Could not save SSMS-CA:", e);
			jsfKernelBean
					.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_PASSWORD_REMOVED_ERROR);
			return;
		}
		LOGGER.info("saveSsmsCa succeeded");
		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, CA_PASSWORD_SAVED_SUCCESS);
	}

	public void action_removeSsmsCa() {
		LOGGER.info("removeSsmsCa");

		try {
			if (certIsValid()) {
				licenceLogic.removeSsmsCAPassword();
				setSaved(false);
			} else {
				LOGGER.info("cert is not valid");
				return;
			}
		} catch (RoleCertificateLogicException e) {
			LOGGER.warn("Could not remove SSMS-CA:", e);
			jsfKernelBean
				.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_PASSWORD_REMOVED_ERROR);
			return;
		}
		LOGGER.info("removeSsmsCa succeeded");
		jsfKernelBean
				.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, CA_PASSWORD_REMOVED_SUCCESS);
	}

	private boolean certIsValid() throws RoleCertificateLogicException {
		KernelX509Certificate cert = roleCertificateManager.getSsmcCACertificate();
		try {
			PKCS12 p12 = new PKCS12(new ByteArrayInputStream(cert.getPrivateKey()));
			PKIUtils.extractSignerKeyData(p12, CApass).getSignerPrivateKey();
		} catch (IOException | PKCSParsingException e) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_PARSING_ERROR);
			return false;
		} catch (PKCSException e) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_PASSWORD_NOT_VALID);
			return false;
		} catch (IllegalArgumentException e){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, CA_PASSWORD_NULL_OR_EMPTY);
			return false;
		}
		return true;
	}

	private void reloadSsmsCAInformation() {
		LOGGER.info("reloadSsmsCAInformation");

		KernelConfig config = kernelConfigLogic
				.getKernelConfig(null, KernelModuleControl.ID, KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE,
						true);
		if (config == null) {
			LOGGER.info("reloadSsmsCAInformation: no config found.");
			saved = false;
			return;
		}
		setSaved(saved = kernelConfigLogic.getSsmsCaPassPhrase() != null);
		setCApass(CApass = kernelConfigLogic.getSsmsCaPassPhrase());
		LOGGER.info("reloadSsmsCAInformation done");
	}

	public String getCApass() {
		return CApass;
	}

	public void setCApass(String CApass) {
		this.CApass = CApass;
	}

	public boolean isSaved() {
		return kernelConfigLogic
				.getKernelConfig(null, KernelModuleControl.ID, KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE,
						true) != null;
	}

	public void setSaved(boolean saved) {
		this.saved = saved;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}
}	
