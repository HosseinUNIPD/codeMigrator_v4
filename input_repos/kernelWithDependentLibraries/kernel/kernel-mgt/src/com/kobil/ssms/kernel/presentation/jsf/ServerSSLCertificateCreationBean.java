package com.kobil.ssms.kernel.presentation.jsf;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;

import javax.enterprise.context.Conversation;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.LaunchEvent;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.UploadedFile;

import com.kobil.ssms.kernel.logic.cert.KernelCertificateLogic;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.util.ByteUtils;
import com.kobil.ssms.kernel.logic.util.CertificateHelper;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.StreamUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.Name;

/**
 * 
 * @author Tarana Desai
 * 
 */
@ConversationScoped
@Named("serverSSLCertificateCreationBean")
public class ServerSSLCertificateCreationBean implements Serializable {

	private static final long serialVersionUID = 2830048890517723924L;

	private static final Logger logger = LogManager.getLogger(ServerSSLCertificateCreationBean.class);

	private static final String MESSAGE_NO_FILE_SELECTED = "dialog.serverSSLCert.error.noFileSelected";
	private static final String MESSAGE_ERROR_WHILE_READING_FILE = "dialog.serverSSLCert.error.errorWhileReadingFile";
	private static final String MESSAGE_CERTIFICATE_CREATED = "dialog.serverSSLCert.info.certificateCreated";
	private static final String MESSAGE_CERT_DOWNLOAD_FAILED = "dialog.serverSSLCert.error.errorWhileDownloadingCertificate";
	private static final String MESSAGE_CERTIFICATE_SIGNING_REQUEST_INVALID = "dialog.serverSSLCert.error.invalidRequest";
	private static final String MESSAGE_CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE = "dialog.serverSSLCert.error.invalidRequestSignature";
	private static final String MESSAGE_ERROR_INVALID_SUBJECT_CN = "dialog.serverSSLCert.error.invalidSubjectCN";
	private static final String MESSAGE_ERROR_WHILE_CREATION = "dialog.serverSSLCert.error.certificateCreationFailed";
	private static final String MESSAGE_ERROR_NO_CA_PASS = "dialog.serverSSLCert.error.caPasswordEmpty";
	private static final String MESSEAGE_ERROR_WRONG_CA_PASS = "dialog.serverSSLCert.error.wrongCaPassword";

	private boolean certificateCreated = false;

	private transient UploadedFile pkcs10File;

	private transient X509Certificate certificate;

	private String caPassPhrase;

	@Inject
	transient KernelCertificateLogic certLogic;

	@Inject
	transient JSFKernelBean jsfKernelBean;

	@Inject
	transient Conversation conversation;
	
	public void setDefaultState() {
		certificateCreated = false;
		pkcs10File = null;
		caPassPhrase = null;
		certificate = null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_SERVER_SSL_CERT_CREATE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_createServerSSLCertificate() {
		logger.info("create ServerSSLCertificate");

		if (validateInput() == false) {
			return;
		}

		InputStream stream = null;
		try {
			stream = getPkcs10File().getInputStream();
			byte[] encoded = ByteUtils.toByteArray(stream);

			certificate = certLogic.createServerSSLCertificate(encoded, caPassPhrase.getBytes());

			logger.info(
					() -> String.format("Created SERVER SSL X509 certificate for subjectDN=[%s], serialNumber=[%s]",
							certificate.getSubjectDN(), certificate.getSerialNumber()));

			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_CERTIFICATE_CREATED);
			certificateCreated = true;
		} catch (IOException e) {
			certificate = null;
			certificateCreated = false;
			logger.warn("Failed to process the input stream of the request file", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ERROR_WHILE_READING_FILE);
		} catch (LogicLayerException e) {
			certificate = null;
			certificateCreated = false;
			switch ((KernelErrorCodes)e.getErrorCode()) {
			case CERTIFICATE_SIGNING_REQUEST_INVALID:
				logger.warn("Error while creating / signing the certificate: certification request is invalid", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERTIFICATE_SIGNING_REQUEST_INVALID);
				break;
			case CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE:
				logger.warn(
						"Error while creating / signing the certificate: certification request has an invalid signature",
						e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE);
				break;
			case INVALID_SUBJECT_CN:
				logger.warn("Error while creating / signing the certificate: invalid subject common name", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ERROR_INVALID_SUBJECT_CN);
				break;
			case INVALID_PIN_FOR_CA:
				logger.warn("Error while creating / signing the certificate: invalid CA password", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSEAGE_ERROR_WRONG_CA_PASS);
				break;
			default:
				logger.warn("Error while creating / signing the certificate", e);
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ERROR_WHILE_CREATION);
			}
		} catch (RuntimeException e) {
			certificate = null;
			certificateCreated = false;
			logger.warn("Error while creating / signing the certificate", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ERROR_WHILE_CREATION);
		} finally {
			StreamUtils.close(stream);
			caPassPhrase = null;
		}
	}

	private boolean validateInput() {
		if (getPkcs10File() == null) {
			logger.info("No PKCS#10 file uploaded.");
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_NO_FILE_SELECTED);
			return false;
		}
		if (caPassPhrase == null || caPassPhrase.isEmpty() == true) {
			logger.info("CA password is null or empty.");
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ERROR_NO_CA_PASS);
			return false;
		}
		return true;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_SERVER_SSL_CERT_CREATE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_downloadServerSSLCertificate() {
		logger.info("downloadServerSSLCertificate");

		if (certificate == null) {
			return;
		}

		FacesContext facesContext = FacesContext.getCurrentInstance();
		OutputStream out = null;
		try {
			byte[] encoded = certificate.getEncoded();

			X509Certificate javaCert = CertificateHelper.createX509Certificate(encoded);
			Name subjectDN = new Name(javaCert.getSubjectX500Principal().getEncoded());
			String filename = subjectDN.getRDN(ObjectID.commonName);

			ExternalContext externalContext = facesContext.getExternalContext();
			externalContext.responseReset();
			externalContext.setResponseContentType("application/octet-stream");
			externalContext.setResponseHeader("Content-Disposition", "attachment; filename=\"" + filename
					+ ".crt\"");

			out = externalContext.getResponseOutputStream();
			out.write(encoded);

			// We should not close the stream, since the trinidad component
			// handles the stream by itself.
			// The flush operation is optional as well, since the component
			// should take care of it.
			out.flush();
			facesContext.responseComplete();

			logger.info("downloadServerSSLCertificate done. length=" + encoded.length);
		} catch (IOException e) {
			logger.warn("Error downloading the certificate file: ", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERT_DOWNLOAD_FAILED);
		} catch (GeneralSecurityException e) {
			logger.warn("Error downloading the certificate file: ", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERT_DOWNLOAD_FAILED);
		} catch (CodingException e) {
			logger.warn("Error downloading the certificate file: ", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERT_DOWNLOAD_FAILED);
		} catch (RuntimeException e) {
			logger.warn("Error downloading the certificate file: ", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_CERT_DOWNLOAD_FAILED);
		} finally {
			StreamUtils.close(out);
		}
	}

	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	public void action_closeDialog() {
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
	}

	private void addFacesMessage(final Severity severity, final String messageKey, final Object... data) {
		jsfKernelBean.addFacesMessage(severity, getMessageClass(), messageKey, data);
	}

	public void launchListener_createServerSSL(LaunchEvent event) {
		beginConversation();
		setDefaultState();
	}

	public void returnListener_createServerSSL(ReturnEvent e) {
		endConversation();
	}

	public void beginConversation() {
		if (conversation.isTransient() == true) {
			conversation.begin();
		}
	}

	public void endConversation() {
		if (conversation.isTransient() == false) {
			conversation.end();
		}
	}

	public String getCaPassPhrase() {
		return caPassPhrase;
	}

	public void setCaPassPhrase(String caPassPhrase) {
		this.caPassPhrase = caPassPhrase;
	}

	public boolean isCertificateCreated() {
		return certificateCreated;
	}

	public void setCertificateCreated(boolean certificateCreated) {
		this.certificateCreated = certificateCreated;
	}

	public UploadedFile getPkcs10File() {
		return pkcs10File;
	}

	public void setPkcs10File(UploadedFile pkcs10File) {
		this.pkcs10File = pkcs10File;
	}
}
