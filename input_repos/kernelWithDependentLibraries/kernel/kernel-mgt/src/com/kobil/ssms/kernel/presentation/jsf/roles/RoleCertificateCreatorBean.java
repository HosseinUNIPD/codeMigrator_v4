package com.kobil.ssms.kernel.presentation.jsf.roles;


import java.io.Serializable;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.core.input.CoreInputText;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.util.RandomUtils;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * 
 * @author Simon Kulessa
 * @author Jens Zoerkler
 * @author Christian Valentin
 *
 */
@Named("roleCertificateCreatorBean")
@ApplicationScoped
public class RoleCertificateCreatorBean implements Serializable {

	private static final Logger logger = Logger.getLogger(RoleCertificateCreatorBean.class);
	
	private static final long serialVersionUID = 1L;

	public static final String OK = "ok";
    
    public static final String NO = "no";

    public static final String NAME = "certmanagement.name";

    public static final String EMAIL = "certmanagement.email";

    public static final String ROLE = "certmanagement.role";

    public static final String KEY_PWD1 = "certmanagement.keyPWD1";
    
    public static final String KEY_PWD2 = "certmanagement.keyPWD2";

    public static final String SIGNER_KEY_PWD = "certmanagement.SignerKeyPWD";

    public static final String RENEW = "certmanagement.renew";

    public static final String CERT_TO_RENEW = "certmanagement.certToRenew";

    public static final String CREATE_INPUT_NAME = "certmanagement.create.input.name";
    
    public static final String CREATE_PASS_PHRASE = "certmanagement.create.pass.phrase";
    
    public static final String CREATE_PASS_PHRASE_TEXT = "certmanagement.create.pass.phrase.text";
    
    private static final String BLOCK_OLD = "certmanagement.renew.block.old";
    
    public static final String REMEMBER_PASSPHRASE_KEY = "view.certManagement.warning.remember.passphrase";
    
    public static final String PASSWORD_INPUT_MANUAL_ACTIVATED = "certmanagement.create.pass.changed";

    public static final String CONFIG_ROLES_EMAIL_ADDRESS_PATTERN = "roles.email.address.pattern";
    
    public static final String MUST_ENTER_NAME = "view.certManagement.error.name.blank";
    public static final String MUST_ENTER_EMAIL = "view.certManagement.error.email.blank";
    public static final String MUST_SELECT_ROLE = "view.certManagement.error.role.blank";
    private static final String MESSAGE_BLOCK_OLD_CERT_FAILED_CURRENT_USER_ASSIGNED_ID = "view.certManagement.warn.block.oldcert.failed.user.assigned.withid";
    private static final String MESSAGE_BLOCK_OLD_CERT_OK_ID = "view.certManagement.warn.block.oldcert.ok.withid";
    private static final String MESSAGE_CREATE_CERT_OK_ID = "view.certManagement.info.create.cert.ok.withid";

    @Inject
    transient RoleCertificateManager rcm;
    
    @Inject
    transient RolePermissionAssignment rolePermissionAssignment;
    
	@Inject
	@Named("kernelSettings")
	transient KernelSettings kernelSettings;
	
    @Inject
    UserSession userSession;

    @Inject
    private transient KernelRoleLogic kernelRoleLogic;
	
	@Inject
	private transient JSFKernelBean jsfKernelBean;
	
	@Inject
	LocaleBean localeBean;
	
	@Inject
	TenantContext tenantCtx;
    
    /****************************************************************************************************/

    public String getName() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (String) pageFlow.get(NAME);
    }

    public void setName(String cn) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(NAME, cn);
    }

    public String getEmail() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (String) pageFlow.get(EMAIL);
    }

    public void setEmail(String email) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(EMAIL, email);
    }

    public KernelRole getRole() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (KernelRole)pageFlow.get(ROLE);
    }

    public void setRole(KernelRole role) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(ROLE, role);
    }

    public String getKeyPass1() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (String) pageFlow.get(KEY_PWD1);
    }

    public void setKeyPass1(String keyPass1) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(KEY_PWD1, keyPass1);
    }

    public String getKeyPass2() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (String) pageFlow.get(KEY_PWD2);
    }

    public void setKeyPass2(String keyPass2) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(KEY_PWD2, keyPass2);
    }
    
    public boolean getPassPhraseSet(){
    	// TODO: remove the pageflow usage
    	 Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
         .getPageFlowScope();
    	 if(pageFlow.get(KEY_PWD2) != null && pageFlow.get(KEY_PWD1) != null){
    		 return true;
    	 }
    	return false;
    }
    
	public String getSignerKeyPass() {
		// TODO: remove the pageflow usage
		Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
				.getPageFlowScope();
		return (String) pageFlow.get(SIGNER_KEY_PWD);
	}

    public void setSignerKeyPass(String signerKeyPass) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(SIGNER_KEY_PWD, signerKeyPass);
    }

    public CertificateInfoObject getCertToRenew() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (CertificateInfoObject) pageFlow.get(CERT_TO_RENEW);
    }

    public void setCertToRenew(CertificateInfoObject cert) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(CERT_TO_RENEW, cert);
    }

    public String createPassPhrase(){

    	setPassPhrase(RandomUtils.generateRandomAlphaNumericString(10));

    	setPassPhraseText("view.certManagement.warning.remember.passphrase");
    	
    	setKeyPass1(this.getPassPhrase());
    	setKeyPass2(this.getPassPhrase());
    	
        return null;
    }
    
    public CoreInputText getCreateInputName() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (CoreInputText) pageFlow.get(CREATE_INPUT_NAME);
    }

    public void setCreateInputName(CoreInputText input) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(CREATE_INPUT_NAME, input);
    }
    
    public String getPassPhrase() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();

        if(pageFlow.get(CREATE_PASS_PHRASE) == null){
        	return "";
        } else if (getManualPasswordInputActivated()) {
        	setPassPhrase(null);
        	return "";
        } else {
        	return (String)pageFlow.get(CREATE_PASS_PHRASE);
        }
    }

    public void setManualPasswordInputActivated(final boolean changed) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = 
        	RequestContext.getCurrentInstance().getPageFlowScope();

        pageFlow.put(PASSWORD_INPUT_MANUAL_ACTIVATED, changed);
    }
    
    public boolean getManualPasswordInputActivated() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = 
        	RequestContext.getCurrentInstance().getPageFlowScope();

        Object o = pageFlow.get(PASSWORD_INPUT_MANUAL_ACTIVATED);
        if (o == null) {
        	return false;
        }
        
        return ((Boolean) o).booleanValue();
    }

    public String getPassPhraseText() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();

        if(pageFlow.get(CREATE_PASS_PHRASE) == null){
        	return "";
        } else if (getManualPasswordInputActivated()) {
             return "";
        } else {
        	return (String)pageFlow.get(CREATE_PASS_PHRASE_TEXT);
        }
    }
    
    public void setPassPhrase(String input){
    	// TODO: remove the pageflow usage
    	Map<String, Object> pageFlow = RequestContext.getCurrentInstance().getPageFlowScope();
    	pageFlow.put(CREATE_PASS_PHRASE, input);
    }
    
    public void setPassPhraseText(String input){
    	// TODO: remove the pageflow usage
    	Map<String, Object> pageFlow = RequestContext.getCurrentInstance().getPageFlowScope();
    	pageFlow.put(CREATE_PASS_PHRASE_TEXT, input);
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public String createCertificateCheck() {
    	boolean isblank = false;
    	String mailStringToCheck = getEmail();
    	
    	if(this.getName() == null || this.getName().isEmpty()){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	MUST_ENTER_NAME,"");
    		isblank = true;
    	}
    	
    	if(mailStringToCheck == null || mailStringToCheck.isEmpty()){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	MUST_ENTER_EMAIL,"");    		
    		isblank = true;
    	}
    	
    	if(this.getRole() == null){
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	MUST_SELECT_ROLE,"");      		
    		isblank = true;
    	}
    	
    	// Return, if any of the input field is blank.
    	if(isblank){
    		// FacesContext.getCurrentInstance().renderResponse();
    		jsfKernelBean.renderJSFResponse();
    		return null;
    	}
    	
        if(!getKeyPass1().equals(getKeyPass2())) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	"view.certManagement.error.pwdRepetitionNotEqual","Nothing"); // FIXME why "nothing", should it be "" instead of null
			jsfKernelBean.renderJSFResponse();
     	
        	return null;
        }
      
        //check the email field, if it seems to be filled with a valid email string (not null, empty, contains at least
        //one '@' and one '.'.
        if (!RoleCertificateManager.checkStringForVaildEmailFormat(
				kernelSettings.getRolesEmailAddressPattern(),
				mailStringToCheck)) {
        	logger.warn("Invalid email field contents "+mailStringToCheck);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	"view.certManagement.error.invalid.email.text","");
			jsfKernelBean.renderJSFResponse();
        	
            return null;
        }
                
        return "dialog:caPwd";
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public void createCertificate(ReturnEvent event) {
    	logger.info("createCertificate");

        if (event.getReturnValue() != null) {

            setSignerKeyPass((String) event.getReturnValue());

            CertificateDataObject creationData = new CertificateDataObject();
            creationData.setCn(getName());
            creationData.setEmail(getEmail());
            creationData.setKeyPass(getKeyPass1());
            creationData.setRoleId(getRole().getId());
            creationData.setName(getName());
            creationData.setSignerKeyPass(getSignerKeyPass());
            CertificateInfoObject certOld = null;
            try {
                // create the new certificate
                this.rcm.addCertificate(creationData);
                logger.info("New certificate for " + getName() + " and role "
                        + getRole() + " created by "
                        + userSession.getPrincipal());

                // block the old certificate if renew and required
                if (isRenew() && isBlockOld() && getCertToRenew() != null) {
                    certOld = getCertToRenew();
                    rcm.changeCertificateBlocked(certOld.getIssuerDN(),
                            certOld.getCertSN(), true);
            		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, MESSAGE_BLOCK_OLD_CERT_OK_ID,
            				certOld.getCertSN());
                    RequestResults.addStatus(certOld.getNormalizedCertSN(), RequestResults.STATE_OK, 
                    		MESSAGE_BLOCK_OLD_CERT_OK_ID, String.valueOf(certOld.getCertSN().longValue()));
                }

                // clean the values
                setName(null);
                setEmail(null);
                setRole(null);
                setKeyPass1(null);
                setKeyPass2(null);
                setSignerKeyPass(null);
                setCertToRenew(null);
                setRenew(false);
                setBlockOld(false);
                setPassPhrase(null);

                jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, MESSAGE_CREATE_CERT_OK_ID,
                		creationData.getNormalizedCertSN());
                RequestResults.addStatus(creationData.getNormalizedCertSN(),
                        RequestResults.STATE_OK);

            	logger.info("createCertificate done");
            } 
            catch (RuntimeException dbe) {
                logger.warn(dbe.getMessage(), dbe);
    			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
    					SSMSMessages.class,	"view.certManagement.error.create.text","");                
            } catch (RoleCertificateLogicException dbe) {
            	if(dbe.getErrorCode().equals(RoleCertificateErrorCode.IS_USER_CERTIFICATE)) {
            		// during changeCertificateBlocked user of session was identified to be assigned to this certificate - not allowed to block it
            		logger.warn("Unable to block old certificate " + certOld.getCertSN() + ". Currently you are assigned to this certificate.");
            		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, MESSAGE_BLOCK_OLD_CERT_FAILED_CURRENT_USER_ASSIGNED_ID,
            				certOld.getCertSN());
            		RequestResults.addStatus(certOld.getNormalizedCertSN(), RequestResults.STATE_WARN, 
            				MESSAGE_BLOCK_OLD_CERT_FAILED_CURRENT_USER_ASSIGNED_ID, String.valueOf(certOld.getCertSN().longValue()));            		
            	} else {
	                logger.warn(dbe.getMessage(), dbe);
	    			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
	    					SSMSMessages.class,	"view.certManagement.error.create.text","");
            	}
			}
        }
    }
    
    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public String renewCertificate() {
    	logger.info("renewCertificate");

        CertificateInfoObject cert = getCertToRenew();

        setName(cert.getName());
        setEmail(cert.getEmail());
        try {
			setRole(kernelRoleLogic.getKernelRoleById(cert.getRoleId())); // is the roleid to be used here or the role name??
		} catch (RolePermissionLogicException e) {
			logger.warn("Failed to retrieve kernel role for id: " + cert.getRoleId().toString());
			// TODO what to do when error????
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR,
					SSMSMessages.class,	"view.certManagement.error.renew.text","");  // TODO add renew resource

			// TODO is it correct, when we go on ??????
		}

        setRenew(true);

        // refresh the value in the non submitted subform (the create form) see
        // http://mail-archives.apache.org/mod_mbox/myfaces-users/200809.mbox/%3C8bf03ded0809210534u7e7f71a3l9172a770e42e3753@mail.gmail.com%3E

    	logger.info("renewCertificate done");
        return "dialog:confirmation"; // TODO: use the navigation rule constant, first create RoleCertificateNavigationBean
    }

    public void returnRenew(ReturnEvent event) {

        if (ConfirmationBean.OK.equals(event.getReturnValue())) {
            setBlockOld(true);
        } else {
            setBlockOld(false);
        }

    }

    public void setBlockOld(boolean block) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(BLOCK_OLD, block);
    }

    public boolean isBlockOld() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        if (pageFlow.get(BLOCK_OLD) == null
                || !(pageFlow.get(BLOCK_OLD) instanceof Boolean)) {
            return false;
        }
        return (Boolean) pageFlow.get(BLOCK_OLD);
    }

    public boolean isRenew() {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        if (pageFlow.get(RENEW) == null
                || !(pageFlow.get(RENEW) instanceof Boolean)) {
            return false;
        }
        return (Boolean) pageFlow.get(RENEW);
    }

    public void setRenew(boolean renew) {
    	// TODO: remove the pageflow usage
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(RENEW, renew); 
    }

    /**
     * Action called when ok is pressed.
     * 
     * @return {@link ConfirmationBean#OK}
     */
    public String ok() {
        RequestContext.getCurrentInstance().returnFromDialog(
                getSignerKeyPass(), null);
        return OK;
    }

    /**
     * Action called when no is pressed.
     * 
     * @return {@link ConfirmationBean#NO}
     */
    public String no() {
        RequestContext.getCurrentInstance().returnFromDialog(null, null);
        return NO;
    }

    /**
     * Cleans the values stored in the page flow that are no more needed when
     * leaving the page. This method should be called by the methods in the
     * {@link UMNavigationBean} when a navigation action other than
     * {@link UMNavigationBean#goCertificates()} is executed.
     */
    public static void cleanPageFlow() {

        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.remove(NAME);
        pageFlow.remove(CREATE_PASS_PHRASE);
        pageFlow.remove(EMAIL);
        pageFlow.remove(ROLE);
        pageFlow.remove(CREATE_INPUT_NAME);
        pageFlow.remove(KEY_PWD1);
        pageFlow.remove(KEY_PWD2);
        pageFlow.remove(SIGNER_KEY_PWD);
        pageFlow.remove(RENEW);
    }
}
