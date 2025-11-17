package com.kobil.ssms.kernel.logic.logic.permission;

import java.io.Serializable;
import java.security.Permission;
import java.security.cert.X509Certificate;
import java.util.UUID;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.exception.LoginException;
import com.kobil.ssms.kernel.logic.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.VerifyLoginResult.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.ManagementLoginResult;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.util.ConnectionUtils;
import com.kobil.ssms.kernel.logic.logic.util.IPAddressUtils;
import com.kobil.ssms.kernel.logic.logic.util.LoginOperator;
import com.kobil.ssms.kernel.logic.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldRequestContext;
import com.kobil.utils.string.StringUtils;

@Named("userSession")
@SessionScoped
public class UserSession implements Serializable {

	private static final long serialVersionUID = -4014989166253704243L;

	private static final Logger logger = LogManager.getLogger(UserSession.class);

	public static final char PERCENTAGE_CHAR = '%';

	private static final String URL_SOAP = "/soap";

	private final String ERROR_MISSING_PERMISSION = "Missing permission for SSMS_VIEW";

	@Inject
	RoleCertificateManager roleCertificateManager;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	private IamConfigHolder iamConfigHolder;

	@Inject
	private RolePermissionAssignment rolePermissionAssignment;

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	UpdateLoginDate updateLoginDate;

	@Inject
	TenantContext tenantCtx;

	@Inject
	MasterTenant masterTenant;

	@Inject
	private KernelTenantLogic kernelTenantLogic;

	@Inject
	private IamLogin iamLogin;

	@Inject
	SsmsAudit ssmsAudit;

	@Inject
	TemporaryBlockedOperators temporaryBlockedOperators;

	private boolean loggedIn = false;

	private String principalName;
	private String commonName = "";
	private KernelRole role;
	private int rowsPerPage;
	private String ipAddress;
	private UUID tenantId;
	private KernelX509Certificate operatorCert;
	String sslId = null;
	String mySessionId = null;

	private boolean isSoapRequest;

	private boolean isIamLogin=false;

	@PostConstruct
	public void init() {
		rowsPerPage = 0x00;
	}

	@PreDestroy
	public void logout() {
		WeldRequestContext requestContext = null;
		try {
			requestContext = WeldContextUtils.activateRequestContext();
			if (isLoggedIn() == true) {
				// We come here, when
				// 1) an administrator pressed button 'logout' in GUI
				// 2) when the timeout occurred on a GUI- or SOAP-connection (means: this is a logout forced by SSMS!)
				auditWithTenant(isSoapRequest ? KernelAuditingAction.SSMSLOGOUT_SOAP : KernelAuditingAction.SSMSLOGOUT);
			}
		} finally {
			if(requestContext != null) {
				WeldContextUtils.deactivateRequestContext(requestContext);
			}
		}
	}

	/**
	 * Audits the login/logout process of an ssms operator.
	 * 
	 * Unmanaged EntityManager is used, because we have no request scope in case the session timed out.
	 * 
	 * @param action
	 */
	private void auditWithTenant(KernelAuditingAction action) {
		auditWithTenant(action, getName(), getPrincipalName(), getName());
	}

	private void auditWithTenant(KernelAuditingAction action, String subjectId, String details, String operatorName) {
		ssmsAudit.doAuditOutsideCDI(KernelAuditingSubject.SSMSOPERATOR.getKey(), action.getKey(),
				KernelModuleControl.ID, subjectId, details, operatorName, tenantCtx.getKsTenantId(),
				(getRole() == null) ? null : getRole().getId(), getIpAddress());
	}

	/**
	 * Audits the given action with details on master-tenant scope
	 *
	 * @param action
	 * @param subjectId
	 * @param details
	 * @param operatorName
	 * @param initMaster if system does not have default-tenant, to read kernelSettings, masterTenant must be initialized.
	 */
	public void auditOnMasterTenant(KernelAuditingAction action, String subjectId, String details, String operatorName, boolean initMaster) {
		try {
			if (initMaster) {
				tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
			}
			ssmsAudit.doAuditOutsideCDI(KernelAuditingSubject.SSMSOPERATOR.getKey(), action.getKey(),
					KernelModuleControl.ID, subjectId, details, operatorName, masterTenant.getKsTenantId(),
					(getRole() == null) ? null : getRole().getId(), getIpAddress());
		} catch (Exception e) {
			logger.warn("In case of non-default tenant system, audit entry could not be written: " + e.getMessage());
		}
	}

	private String getCommonName(String principalName) {
		try {
			LdapName name = new LdapName(principalName);
			for (Rdn rdn : name.getRdns()) {
				if (rdn.getType().equals("CN")) {
					return rdn.getValue().toString();
				}
			}
		} catch (InvalidNameException e) {
			// DN not devideable, falling back to using the DN instead of the CN
		}
		return getPrincipalName();
	}

	private void loggedIn(HttpServletRequest httpServletRequest) {
		String requestSslId = (String) httpServletRequest.getAttribute("jakarta.servlet.request.ssl_session_id");
		if (requestSslId == null) { // for backward compatibility
			requestSslId = (String) httpServletRequest.getAttribute("javax.servlet.request.ssl_session");
		}
		setSslId(requestSslId);

		// SSMSMAINT-2020: Change SessionId to prevent Session-Fixation.
		String newSessionId = httpServletRequest.changeSessionId();
		mySessionId = newSessionId;

		setLoggedIn(true);
		setMaxInactiveInterval(httpServletRequest);

		logger.info("Operator login" + (isSoapRequest ? " (SOAP): " : ": ") + principalName + "; newSessionId=" + newSessionId + "; IP=" + httpServletRequest.getRemoteAddr());
	}

	private VerifyLoginResult loginHttpBasic(HttpServletRequest httpServletRequest, boolean isSoapRequest, boolean absSyncRequest) {
		logger.info("try login with http Basic Authorization" + (isSoapRequest ? " (SOAP)" : "") + "; absSyncRequest=" + absSyncRequest);

		boolean auditFailures = isSoapRequest || absSyncRequest; // TODO why ??
		boolean failureWasAudited = false;
		KernelAuditingAction auditAction = isSoapRequest
				? KernelAuditingAction.SSMSLOGIN_SOAP_FAILED
				: KernelAuditingAction.SSMSLOGIN_FAILED;

		LoginOperator operator;
		try {
			operator = ConnectionUtils.getHttpBasicAuthentication(httpServletRequest);
			if (operator.operatorName.isEmpty() || operator.passPhrase.length == 0) {
				String details = "Basic Authorization Error: Empty operator " + (operator.operatorName.isEmpty() ? "name" : "password");
				logger.warn(details);
				if (auditFailures) {
					KernelTenant tenant = resolveTenant(operator);
					ssmsAudit.doAuditOutsideCDI(KernelAuditingSubject.SSMSOPERATOR.getKey(),
							auditAction.getKey(), KernelModuleControl.ID,
							operator.operatorName, details + (isSoapRequest ? " (SOAP)" : ""), operator.operatorName,
							(tenant == null ? null :tenant.getId()),
							(getRole() == null) ? null : getRole().getId(), getIpAddress());
					failureWasAudited = true;
				}
				VerifyLoginResult result = new VerifyLoginResult(false, false, ErrorCode.HTTP_BASICAUTH_INVALID_DATA, details, failureWasAudited);
				if (operator.operatorName != null && operator.operatorName.isEmpty() == false) {
					result.setOperatorName(operator.operatorName);
				}
				return result;
			}
		} catch (LoginException le) {
			String msg = "Basic Authorization Error: " + (isSoapRequest ? "(SOAP) " : "") + le.getMessage();
			logger.warn(msg);
			if (auditFailures) {
				auditBasicAuthLoginException(le, auditAction);
				failureWasAudited = true;
			}
			return new VerifyLoginResult(false, false, ErrorCode.HTTP_BASICAUTH_INVALID_DATA, msg, failureWasAudited);
		} catch (Exception e) {
			String msg = "http Basic Authorization with invalid data" + (isSoapRequest ? " (SOAP): " : ": ") + e.getMessage();
			logger.info(msg, e);
			return new VerifyLoginResult(false, false, ErrorCode.HTTP_BASICAUTH_INVALID_DATA, msg);
		}

		logger.info("HttpBasicAuth: operatorName=" + operator.operatorName + "; tenantName=" + operator.tenantName);

		try {
			tenantCtx.initTenantInSessionContext(operator.tenantName);
		} catch (KernelTenantException e) {
			if (auditFailures) {
				auditBasicAuthLoginException(
						new LoginException(operator.operatorName, operator.tenantName, e.getMessage()),
						auditAction);
				failureWasAudited = true;
			}
			return new VerifyLoginResult(false, false, ErrorCode.HTTP_BASICAUTH_INVALID_DATA, e.getMessage(), failureWasAudited);
		}

		VerifyLoginResult loginResult = new VerifyLoginResult(false, false);
		try {
			loginResult = verifyAndSetCredentials(operator, httpServletRequest);
		} catch (LoginException le) {
			if (auditFailures) {
				auditBasicAuthLoginException(le, auditAction);
				failureWasAudited = true;
			} else {
				loginResult.setErrorDetails(le.getMessage()); // otherwise the details get lost when audit is written outside!!
				loginResult.setOperatorName(le.getOperatorName());
			}
		}

		loginResult.setFailureAudited(failureWasAudited);
		return loginResult;
	}

	private KernelTenant resolveTenant(LoginOperator operator) {
		KernelTenant tenant = null;
		try {
			tenant = kernelTenantLogic.getKernelTenantByTenantId(operator.tenantName);
		} catch (Exception e) {
			logger.info("Could not find tenant=" + operator.tenantName + "for operator=" + operator.operatorName);
		}
		return tenant;
	}

	private void auditBasicAuthLoginException(LoginException le, KernelAuditingAction loginFailureKernelAuditingAction) {
		UUID ksTenantId = null;
		String details = le.getMessage();
		try {
			if (StringUtils.isStringEmpty(le.getTenantName())) {
				details = "Tenant cannot be null or empty. Original failure: " + details; 
			} else {
				ksTenantId = kernelTenantLogic.getKernelTenantByTenantId(le.getTenantName()).getId();
			}
		} catch (Exception e) {
			logger.warn("Unable to get tenant ID for tenant: " + le.getTenantName());
			details = "Tenant does not exist: " + le.getTenantName() + ". Original failure: " + details;
		}
		ssmsAudit.doAuditOutsideCDI(KernelAuditingSubject.SSMSOPERATOR.getKey(),
				loginFailureKernelAuditingAction.getKey(), KernelModuleControl.ID, le.getOperatorName(), details + (isSoapRequest ? " (SOAP)" : ""),
				le.getOperatorName(), ksTenantId, (getRole() == null) ? null : getRole().getId(), getIpAddress());
	}

	private VerifyLoginResult loginCertificate(HttpServletRequest httpServletRequest, X509Certificate userCertificate) {

		ManagementLoginResult mgtLoginResult = roleCertificateManager.verifyManagementLoginWithUserCert(userCertificate, isSoapRequest);
		return setDataInUserSession(mgtLoginResult, httpServletRequest);
	}

	private ManagementLoginResult verifyManagementLoginWithUserCert(X509Certificate userCertificate) {
		return roleCertificateManager.verifyManagementLoginWithUserCert(userCertificate, isSoapRequest);
	}

	private VerifyLoginResult setDataInUserSession(ManagementLoginResult mgtLoginResult, HttpServletRequest httpServletRequest) {
		// give more details in audit to the user, who tries to login
		this.principalName = mgtLoginResult.getPrincipalName();
		this.operatorCert = mgtLoginResult.getKernelX509Certificate();
		if (ipAddress == null) {
			setIpAddressFromRequest(httpServletRequest);
		}

		if (!mgtLoginResult.isSuccessfulLogin()) {
			return new VerifyLoginResult(false, false, ErrorCode.CERTIFICATE_ERROR, mgtLoginResult.getDetails());
		}

		this.role = mgtLoginResult.getKernelX509Certificate().getRole();
		this.commonName = getCommonName(principalName);
		this.tenantId = mgtLoginResult.getKernelX509Certificate().getKsTid();

		return new VerifyLoginResult(false, true);
	}

	public void setIpAddressFromRequest(HttpServletRequest httpServletRequest) {
		String remoteAddress = IPAddressUtils.getRemoteAddress(httpServletRequest);

		if (remoteAddress != null) {

			// for IPv6 in local network it gives for example : fe80::b5ac:d8cb:ed61:38d5%18
			if (remoteAddress.indexOf(PERCENTAGE_CHAR) != -1) {
				remoteAddress = remoteAddress.substring(0, remoteAddress.indexOf(PERCENTAGE_CHAR));
			}

			if (IPAddressUtils.isInetAddress(remoteAddress)) {
				this.ipAddress = remoteAddress;
			} else {
				logger.warn(logCallerInfo() + "Invalid remote IP-Address : " + remoteAddress);
			}

		} else {
			logger.warn(logCallerInfo() + "IP-Address is not contained in request.");
		}
	}

	public boolean loginEscape() {
		if (logger.isDebugEnabled()) {
			logger.debug("Login with ESCAPE");
		}
		if (this.role != null) {
			this.role = kernelRoleLogic.getKernelRoles(role.getRole(), role.isActive(), role.isSystemRole()).get(0);
			commonName = role.getRole();
			principalName = commonName;

			if (logger.isDebugEnabled()) {
				logger.debug("logged IN with as " + "ESCAPE_SUPER_ADMIN_CERT");
			}

			return true;
		}
		return false;
	}

	private VerifyLoginResult verifyAndSetCredentials(LoginOperator operator, HttpServletRequest httpServletRequest)
			throws LoginException {

		ManagementLoginResult mgtLoginResult = roleCertificateManager
				.verifyManagementLoginWithOperatorCredentials(operator.operatorName, operator.passPhrase, !isSoapRequest(httpServletRequest));

		String name = operator.getAsString();
		if (operator.tenantName == null || operator.tenantName.isEmpty()) { // no tenantName was given
			if (tenantCtx.getTenantId() != null) {
				String defaultTenantName = tenantCtx.getTenantId();
				logger.info("operator.tenantName set to defaultTenantName=" + defaultTenantName);
				name = name + "@" + defaultTenantName;
			}
		}
		if (StringUtils.isStringEmpty(mgtLoginResult.getErrorMessage()) == false) { // verification failed
			temporaryBlockedOperators.blockOperator(name);
			throw new LoginException(operator.operatorName, tenantCtx.getTenantId(), mgtLoginResult.getErrorMessage());
		}
		temporaryBlockedOperators.unblockOperator(name);

		return setDataInUserSession(mgtLoginResult, httpServletRequest);
	}

	private void setMaxInactiveInterval(HttpServletRequest httpServletRequest) {
		if (isSoapRequest) {
			httpServletRequest.getSession()
					.setMaxInactiveInterval(kernelSettings.getSoapSessionInactivityTimeout() * 60);
		} else {
			// Use clientInactivityTimeout + a grace period of 1 minute to avoid race conditions
			httpServletRequest.getSession().setMaxInactiveInterval(kernelSettings.getClientInactivityTimeout() + 60);
		}
	}

	public void reset() {
		logger.trace("reset called");
		setRole(null);
		setSslId(null);
		setLoggedIn(false);
		setPrincipalName(null);
		setOperator(null);
		setIpAddress(null);
		setMySessionId(null);
	}

	/**We come here, when a user wants to login to admin-GUI with username/password.
	 * @return false if authentication fails
	 * @throws KernelTenantException
	 * @throws LoginException
	 */
	public boolean verifyGuiLogin(LoginOperator operator, HttpServletRequest httpServletRequest) throws KernelTenantException, LoginException {
		this.isSoapRequest = isSoapRequest(httpServletRequest);

		setIpAddressFromRequest(httpServletRequest);

		boolean loginVerified = false;
		try {
			tenantCtx.initTenantInSessionContext(operator.tenantName);
		} catch (KernelTenantException e) {
			auditOnMasterTenant(KernelAuditingAction.SSMSLOGIN_FAILED, operator.operatorName,
					"GUI login with username/password failed: " + e.getMessage(), operator.operatorName, false);
			throw e;
		}

		String details = "";
		try {
			// login with "ESCAPE"
			if (PermissionEscape.isEscape(KnownEscape.ESCAPE_SUPER_ADMIN_CERT)) {
				loginVerified = loginEscape();
			} else {
				VerifyLoginResult loginVerifiedResult = verifyAndSetCredentials(operator, httpServletRequest);
				loginVerified = loginVerifiedResult.isVerified();
				if (loginVerifiedResult.errorDetails != null) {
					details = details + loginVerifiedResult.errorDetails;
				}
			}
		} catch (LoginException e) {
			details = details + e.getMessage();
			// to prevent inform user about login not successful because of missing permissions. Other login exception
			// still show the same message to user thats why not throw exception.
			if (ERROR_MISSING_PERMISSION.equals(e.getMessage())) {
				auditWithTenant(KernelAuditingAction.SSMSLOGIN_FAILED, operator.operatorName,
						"GUI login with username/password failed: " + e.getMessage(), operator.operatorName);
				throw e;
			}
		} catch (Exception e) {
			logger.warn("GUI login with username/password failed: " + e.getMessage(), e);
		}

		if (loginVerified) {
			loggedIn(httpServletRequest);

			if (updateLoginDate.isUpdateLoginDate()) {
				auditWithTenant(KernelAuditingAction.SSMSLOGIN, getName(), "GUI login with username/password", getName());
			}

			return true;
		} else {
			String operatorName = StringUtils.isStringEmpty(operator.operatorName) ? "<not set>" : operator.operatorName;
			auditWithTenant(KernelAuditingAction.SSMSLOGIN_FAILED, operatorName, "GUI login with username/password" + (details.isEmpty() ? "" : ": " + details), operatorName);

			reset();
			return false;
		}
	}

	/**
	 * @param httpServletRequest
	 * @param isSoapRequest			When a login for a SOAP request is processed, this has to be set to true. If true, IAM login is skipped, because we don't want IAM login for SOAP yet.
	 *
	 * @return VerifyLoginResult	Contains the login result.
	 */
	public VerifyLoginResult verifyManagementLogin(HttpServletRequest httpServletRequest, boolean isSoapRequest, boolean absSyncRequest) {
		this.isSoapRequest = isSoapRequest;
		VerifyLoginResult loginVerifiedResult = new VerifyLoginResult(false, false);

		setIpAddressFromRequest(httpServletRequest);

		try {
			if (PermissionEscape.isEscape(KnownEscape.ESCAPE_SUPER_ADMIN_CERT)) {
				loginVerifiedResult = new VerifyLoginResult(loginEscape());
			} else {
				X509Certificate userCertificate = ConnectionUtils.extractUserCert(httpServletRequest);
				String cipherSuite = (String) httpServletRequest.getAttribute("jakarta.servlet.request.cipher_suite");
				if (cipherSuite != null) {
					X509Certificate[] certChain = (X509Certificate[]) httpServletRequest
							.getAttribute("jakarta.servlet.request.X509Certificate");
					if (certChain != null && certChain.length > 0) {
						userCertificate = certChain[0];
					} else {
						logger.info(logCallerInfo() + "certChain is null or empty for cipherSuite=" + cipherSuite);
					}
				} else {
					logger.info(logCallerInfo() + "cipherSuite is missing in request");
				}
				if (isSoapRequest == false && absSyncRequest == false && iamConfigHolder.isEnableIAM(tenantCtx.getTenantId())) { // no IAM for SOAP or REST(ABSSync)
					logger.info("Login is processed with IAM.");
					if (iamConfigHolder.isEnableOperatorLogin(tenantCtx.getTenantId())) {
						if (userCertificate != null) {
							// if IAM login is enabled, certificate login is still allowed for SUPER_ADMIN (only for SUPER_ADMIN !!!)
							ManagementLoginResult mgtLoginResult = verifyManagementLoginWithUserCert(userCertificate);

							if (mgtLoginResult.isSuccessfulLogin() && KernelRoles.SUPER_ADMIN.contentEquals(mgtLoginResult.getKernelX509Certificate().getRole().getRole())) {
								logger.info("IAM authentication skipped for superAdmin=" + mgtLoginResult.getPrincipalName());
								loginVerifiedResult = setDataInUserSession(mgtLoginResult, httpServletRequest);
							}
						}
					}

					if (loginVerifiedResult.isVerified() == false) {
						// if certificate login for SUPER_ADMIN failed, do the IAM login
						loginVerifiedResult = new VerifyLoginResult(true, false); // prepare a result to avoid NPE, when next statement ends with exception
						loginVerifiedResult = iamLogin.loginIam(httpServletRequest);

						if (iamLogin.isIamLoginFinished()) {
							setIamLogin(true);
							// IAM login process is finished, so set the login data in user session
							setDataInUserSession(iamLogin.getMgtLoginResult(), httpServletRequest);

							// reset the IAM login result so that it can't be used a second time without going through the IAM login process again.
							logger.info("will call resetIamLoginResult");
							iamLogin.resetIamLoginResult();
						}
					}
				} else if (userCertificate != null) {
					// login with SSL certificate, writes audit if cert not found
					// TODO JMX-count ? (consider isSoapRequest)
					loginVerifiedResult = loginCertificate(httpServletRequest, userCertificate);
				} else if (kernelSettings.isEnableOperatorCredentialAuthentication()) {
					// login with http basic authentication
					loginVerifiedResult = loginHttpBasic(httpServletRequest, isSoapRequest, absSyncRequest);
				}
			}
		} catch (Exception e) {
			logger.warn(logCallerInfo() + "login failed with exception: " + e.getMessage(), e);
			loginVerifiedResult.setErrorCode(ErrorCode.IAM_ERROR);
		}

		if (loginVerifiedResult.isVerified()) {
			loggedIn(httpServletRequest);

			if (updateLoginDate.isUpdateLoginDate()) {
				auditWithTenant(isSoapRequest ? KernelAuditingAction.SSMSLOGIN_SOAP : KernelAuditingAction.SSMSLOGIN);
			}
		} else {
			String name = resolveOperatorName(loginVerifiedResult);
			String details = resolveDetailsForAudit(loginVerifiedResult);

			if (iamConfigHolder.isEnableIAM(tenantCtx.getTenantId())) {
				if (loginVerifiedResult.getRedirectUrl() == null) {
					// Redirect URL is null in the following cases:
					// -SSMS was called for the first time and something went wrong.
					// -SSMS was called after redirect to IAM and something went wrong.
					// As long as the redirect URL is NOT null the IAM login is in progress and no audit is required.
					details = loginVerifiedResult.getErrorCode().toString() + ("<not set>".equals(details) ? "" : (": " + details));
					
					if (loginVerifiedResult.isFailureAudited() == false) {
						auditWithTenant(isSoapRequest ? KernelAuditingAction.SSMSLOGIN_SOAP_FAILED : KernelAuditingAction.SSMSLOGIN_FAILED, name, details, name);
					}
				}
			} else {
				if (loginVerifiedResult.isFailureAudited() == false) {
					auditWithTenant(isSoapRequest ? KernelAuditingAction.SSMSLOGIN_SOAP_FAILED : KernelAuditingAction.SSMSLOGIN_FAILED, name, details, name);
				}
			}

			reset();
		}

		return loginVerifiedResult;
	}

	private String resolveOperatorName(VerifyLoginResult loginVerifiedResult) {
		String operatorName = loginVerifiedResult.getOperatorName();
		if (operatorName != null && operatorName.isEmpty() == false) {
			return operatorName;
		}
		String name = StringUtils.isStringEmpty(getName()) ? "<not set>" : getName();
		return name;
	}

	private String resolveDetailsForAudit(VerifyLoginResult loginVerifiedResult) {
		String details = loginVerifiedResult.getErrorDetails();
		if (details == null) {
			details = getPrincipalName();
			if (details == null) {
				details = "<not set>";
			}
		}
		return details;
	}

	public boolean isLoggedIn() {
		return loggedIn;
	}

	public void setLoggedIn(boolean loggedIn) {
		this.loggedIn = loggedIn;
	}

	public String getPrincipal() {
		return principalName;
	}

	public String getPrincipalName() {
		return principalName;
	}

	public void setPrincipalName(String principalName) {
		this.principalName = principalName;
	}

	public KernelX509Certificate getOperator() {
		return operatorCert;
	}

	public void setOperator(KernelX509Certificate cert) {
		this.operatorCert = cert;
	}

	public String getName() {
		return commonName;
	}

	public String getCommonName() {
		return commonName;
	}

	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}

	public KernelRole getRole() {
		return role;
	}

	public void setRole(KernelRole role) {
		this.role = role;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public boolean isUserinRole(Permission permission) {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), permission);
	}

	public boolean isOperatorViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_OPERATOR_VIEW);
	}

	public boolean isPortalServicesViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_PORTAL_SERVICES_VIEW);
	}

	public boolean isUserViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_USER_VIEW);
	}

	public boolean isTenantsViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_VIEW);
	}

	public boolean isUserManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_USER_MANAGE);
	}

	public boolean isTenantsDeleteViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_DELETE_VIEW);
	}

	public boolean isTenantsDeleteManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_DELETE_MANAGE);
	}

	public boolean isTenantManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_MANAGE);
	}

	public boolean isLicenceViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_LICENCE_VIEW);
	}

	public boolean isAdvancedSettingsViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW);
	}

	public boolean isSystemInfoPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_SYSTEMINFO);
	}

	public boolean isOperatorManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_OPERATOR_MANAGE);
	}

	public boolean isPortalServicesManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE);
	}

	public boolean isLicenceUploadPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_LICENCE_UPLOAD);
	}

	public boolean isAdvancedSettingsManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(),
				KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE);
	}

	public boolean isAutoGroupingPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_AUTO_GROUPING);
	}

	public boolean isGroupViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_GROUP_VIEW);
	}

	public boolean isGroupManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_GROUP_MANAGE);
	}

	public boolean isDbTextResourcesViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.DB_TEXT_RESOURCE_VIEW);
	}

	public boolean isDbTextManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.DB_TEXT_RESOURCE_MANAGE);
	}

	public boolean isRolePermissionManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_ROLEPERMISSION_MANAGE);
	}

	public boolean isRolePermissionViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_ROLEPERMISSION_VIEW);
	}

	public boolean isRoleManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_ROLE_MANAGE);
	}

	public boolean isRoleViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_ROLE_VIEW);
	}

	public boolean isSsmsViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_VIEW);
	}

	public boolean isSsmsCaManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_CA_MANAGE);
	}

	public boolean isAccessManagementViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_ACCESS_MANAGEMENT_VIEW);
	}

	public boolean isServerSSLCreatePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_SERVER_SSL_CERT_CREATE);
	}

	// used in jsp sides
	public boolean isAuditingViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_AUDITING_VIEW);
	}

	public boolean isSsmsOperatorCertDownloadPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_OPERATOR_CERT_DOWNLOAD);
	}

	public boolean isMonitoringViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_MONITORING_VIEW);
	}

	public boolean isIamSettingsViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_IAM_SETTINGS_VIEW);
	}

	public boolean isIamSettingsManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.KERNEL_IAM_SETTINGS_MANAGE);
	}

	public boolean isSsmsCaManagementViewPermission(){
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_CA_VIEW);
	}

	public boolean isEventRequestViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_EVENT_REQUEST_VIEW);
	}

	public boolean isEventRequestManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_EVENT_REQUEST_MANAGE);
	}

	public boolean isSsmsTenantResumePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_RESUME);
	}

	public boolean isSsmsTenantSuspendPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_TENANT_SUSPEND);
	}

	public boolean isStoragePeriodViewPermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_STORAGE_PERIOD_VIEW);
	}

	public boolean isStoragePeriodManagePermission() {
		return rolePermissionAssignment.isUserInRole(this.role.getId(), KernelPermissions.SSMS_STORAGE_PERIOD_MANAGE);
	}

	public int getRowsPerPage() {
		if (rowsPerPage == 0x00) {
			rowsPerPage = kernelSettings.getRowsPerPage();
		}
		return rowsPerPage;
	}

	public void setRowsPerPage25() {
		this.rowsPerPage = 25;
	}

	public void setRowsPerPage50() {
		this.rowsPerPage = 50;
	}

	public void setRowsPerPage100() {
		this.rowsPerPage = 100;
	}

	public void setRowsPerPage250() {
		this.rowsPerPage = 250;
	}

	public void setRowsPerPage500() {
		this.rowsPerPage = 500;
	}

	public boolean verifySslId(String requestSslId) {
		if (sslId == null) {
			if (logger.isDebugEnabled() == true) {
				logger.debug(logCallerInfo() + "sslId is null");
			}
			return false;
		}

		boolean sslIdMatches = sslId.equals(requestSslId);
		if (sslIdMatches == false) {
			logger.info(logCallerInfo() + "sslIdMatches=" + sslIdMatches);
			logger.info(logCallerInfo() + "sslId       =" + sslId);
			logger.info(logCallerInfo() + "requestSslId=" + requestSslId);
		} else {
			if (logger.isDebugEnabled() == true) {
				logger.debug(logCallerInfo() + "sslIdMatches=" + sslIdMatches);
			}
		}

		return sslIdMatches;
	}

	public String getMySessionId() {
		return mySessionId;
	}

	public void setMySessionId(String mySessionId) {
		this.mySessionId = mySessionId;
	}

	public String getSslId() {
		return sslId;
	}

	public void setSslId(String sslId) {
		logger.info("sslId set to=" + sslId);
		this.sslId = sslId;
	}

	public UUID getTenantId() {
		return tenantId;
	}

	public void setTenantId(UUID tenantId) {
		this.tenantId = tenantId;
	}

	public static boolean isSoapRequest(HttpServletRequest httpServletRequest) {
		String servletPath = httpServletRequest.getServletPath().toLowerCase();
		return servletPath.startsWith(URL_SOAP);
	}
	
	/** 
	 * marks in the session, whether operator's last login date shall be updated
	 * or not.
	 * @param b
	 */
	public void setUpdateLoginDate(boolean b) {
		updateLoginDate.setUpdateLoginDate(b);
	}

	/**
	 * Return a prefix ('SOAP: ') in case of a SOAP request.
	 * This method can be used to extend log messages. 
	 * 
	 * @return a prefix ('SOAP: ') in case of a SOAP request.
	 */
	private String logCallerInfo() {
		return isSoapRequest ? "SOAP: " : "";
	}

	public void applySwitch() {
		this.role = kernelRoleLogic.getKernelRoles(role.getRole(), role.isActive(), role.isSystemRole()).get(0);
		// If Master tenant switches to sub-tenant we should add Master tenant's name to operator name
		// to avoid any confusion on sub-tenant's side (for example in Auditing)
		modifyCommonNameTenantInfo(tenantCtx.isSubTenant());
	}

	private void modifyCommonNameTenantInfo(boolean isSwitchedToSubtenant) {
		commonName = getCommonName(principalName)
				+ (isSwitchedToSubtenant ? "(" + masterTenant.getMasterTenant().getTenantId() + ")"
						: org.apache.commons.lang.StringUtils.EMPTY);
	}

	public boolean isIamLogin() {
		return isIamLogin;
	}

	private void setIamLogin(boolean isIamLogin) {
		this.isIamLogin = isIamLogin;
	}
}
