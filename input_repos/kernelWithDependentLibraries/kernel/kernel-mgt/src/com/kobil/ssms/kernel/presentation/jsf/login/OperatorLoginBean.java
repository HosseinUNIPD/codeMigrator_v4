package com.kobil.ssms.kernel.presentation.jsf.login;

import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import com.kobil.ssms.kernel.logic.exception.LoginException;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.util.LoginUtils;
import com.kobil.ssms.kernel.presentation.jsf.ModuleNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.string.StringUtils;

@Named("operatorLoginBean")
@RequestScoped
public class OperatorLoginBean implements Serializable {
	private static final long serialVersionUID = 3082161903989778275L;

	private static final Logger logger = Logger.getLogger(OperatorLoginBean.class);

	private static final String MESSAGE_PASSWORD_EMPTY = "view.login.mgs.password_empty";
	private static final String MESSAGE_OPERATOR_BLOCKED = "view.login.mgs.operatorBlocked";
	private static final String MESSAGE_WRONG_CREDENTIALS = "view.login.mgs.wrong_credentials";
	private static final String MESSAGE_WRONG_CREDENTIALS_WITH_BLOCKING_DURATION = "view.login.mgs.wrong_credentials_withBlockingDuration";
	private static final String MESSAGE_FAILED = "view.login.mgs.failed";
	private static final String MESSAGE_GUI_LOGIN_NOT_ALLOWED = "view.login.mgs.notAllowed";
	private static final String MESSAGE_TENANT_PASSIVE = "view.login.mgs.tenant.passive";
	private static final String MESSAGE_TENANT_NOT_FOUND = "view.login.mgs.tenant.not.found";
	  

	private static final String NAVIGATE_LOGIN = "login_dialog";

	@Inject
	private UserSession userSession;

	@Inject
	private transient JSFKernelBean jsfKernelBean;

	@Inject
	private ModuleNavigationBean moduleNavigationBean;

	@Inject
	private LocaleBean localeBean;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	private TemporaryBlockedOperators temporaryBlockedOperators;

	@Inject
	private DefaultTenant defaultTenant;

	private String operatorName;
	private String password;
	private String tenantName;
	private ComponentReference<UIXComponent> messageDisplay;

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	@PostConstruct
	public void init() {
		HttpServletRequest httpServletRequest;
		try {

			// reset the input values
			userSession.reset();
			httpServletRequest = (HttpServletRequest) jsfKernelBean.getFacesContext().getExternalContext().getRequest();
			operatorName = LoginUtils.getParameterFromUrl(Constants.OPERATOR, httpServletRequest);
		} catch (Exception e) {
			logger.warn("Login: could not get the HttpServletRequest", e);
		}
	}

	// TODO more log-outputs

	public String action_login() {
		try {
			if (kernelSettings.isEnableOperatorCredentialAuthentication() == false) {
				logger.info("OperatorCredentialAuthentication is disabled");
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_GUI_LOGIN_NOT_ALLOWED);
				return null;
			}

			if (StringUtils.isStringEmpty(password)) {
				logger.info("password is null or empty");
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_PASSWORD_EMPTY);
				return null;
			}

			LoginOperator operator = new LoginOperator();
			operator.operatorName = operatorName;
			operator.passPhrase = password.getBytes();
			operator.tenantName = tenantName;
			// delete the password for next input
			password = null;

			logger.info("Login with operatorName=" + operator.operatorName + "; tenant=" + operator.tenantName);

			if (operator.tenantName == null || operator.tenantName.isEmpty()) { // no tenantName was given
				KernelTenant defTenant = defaultTenant.get();
				if (defTenant != null) {
					String defaultTenantName = defTenant.getTenantId();
					logger.info("operator.tenantName set to defaultTenantName=" + defaultTenantName);
					operator.tenantName = defaultTenantName;
				}
			}

			String name = operator.getAsString();
			long remainingBlockTime = temporaryBlockedOperators.getRemainingBlockTime(name);
			if (remainingBlockTime > 0) { // An operator, who is currently blocked because he provided wrong credentials, tries to login.				
				logger.info(String.format("Operator %s tries to login, but is not accepted, because the blocking period remains for next %d seconds.", name, remainingBlockTime));
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						MESSAGE_OPERATOR_BLOCKED, name, remainingBlockTime);
				return null;
			}

			HttpServletRequest httpServletRequest = (HttpServletRequest) jsfKernelBean.getFacesContext()
					.getExternalContext().getRequest();
			
			boolean verified = userSession.verifyGuiLogin(operator, httpServletRequest);
			if (verified == false) {
				int blockDuration = temporaryBlockedOperators.getBlockDuration(name);
				logger.info("Login of operator=" + name + " failed (blockDuration=" + blockDuration + "sec)");
				if (blockDuration > 0) {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
							MESSAGE_WRONG_CREDENTIALS_WITH_BLOCKING_DURATION, blockDuration);
				} else {
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
							MESSAGE_WRONG_CREDENTIALS);
				}
			} else {
				// logged in!
				logger.info("Login of operator=" + name + " succeeded.");
				return moduleNavigationBean.restart();
			}
		} catch (KernelTenantException e) {
			switch (e.getErrorCode()) {
			case TENANT_NOT_FOUND:
				logger.warn("login failed - " + e.getMessage());
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
						MESSAGE_TENANT_NOT_FOUND);
				break;
			case TENANT_PASSIVE:
				logger.warn("login failed - " + e.getMessage());
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
						MESSAGE_TENANT_PASSIVE);
				break;
			default:
				logger.error("login failed", e);
				break;
			}
		} catch (LoginException e) {
			logger.warn("login failed - " + e.getMessage());
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_GUI_LOGIN_NOT_ALLOWED,
					e.toString());
		} catch (Exception e) {
			logger.warn("login failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_FAILED,
					e.toString());
		}
		return null;
	}

	public String getOperatorName() {
		return operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName.trim();
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		if (password != null) {
			password = password.trim();
		}
		this.password = password;
	}

	public String changeDe() {
		localeBean.changeDe();
		return NAVIGATE_LOGIN;
	}

	public String changeFr() {
		localeBean.changeFr();
		return NAVIGATE_LOGIN;
	}

	public String changeTr() {
		localeBean.changeTr();
		return NAVIGATE_LOGIN;
	}

	public String changeEn() {
		localeBean.changeEn();
		return NAVIGATE_LOGIN;
	}

	public String restart() {
		return NAVIGATE_LOGIN;
	}
	
	public boolean isEnableOperatorCredentialAuthentication () {
		return kernelSettings.isEnableOperatorCredentialAuthentication();
	}

	public String getTenantName() {
		return tenantName;
	}

	public void setTenantName(String tenantName) {
		this.tenantName = tenantName;
	}
}
