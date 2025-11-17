package com.kobil.ssms.kernel.presentation.b2b;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.InvalidParameterException;
import java.security.Permission;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.event.Observes;
import javax.jws.HandlerChain;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.persistence.PersistenceException;
import javax.security.auth.x500.X500Principal;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.ws.Holder;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.constants.KernelOperatorMessageConstants;
import com.kobil.ssms.kernel.entity.KernelAuditing_;
import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelGroup;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelMonitoring;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelRolePermission;
import com.kobil.ssms.kernel.entity.KernelRolePermissionPK;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.entity.KernelTextResource;
import com.kobil.ssms.kernel.entity.KernelUserBase_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509CertificatePK_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.AdvancedSettingsWsProxy;
import com.kobil.ssms.kernel.logic.KernelAuditingWSLogicWrapper;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.cert.KernelCertificateLogic;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.dbresources.DbTextResources;
import com.kobil.ssms.kernel.logic.dbresources.LocaleUtils;
import com.kobil.ssms.kernel.logic.dbresources.TextResourceLogicException;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticUtils;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEvent;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.errors.SSMSErrorCodes;
import com.kobil.ssms.kernel.logic.eventrequest.BundleRequest;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequest;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestModel;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.eventrequest.MessageRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.OperatorRequest;
import com.kobil.ssms.kernel.logic.eventrequest.RenewCertificateRequest;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterStringExpression;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.OrderInput;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.SimplePermission;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.PortalService;
import com.kobil.ssms.kernel.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodStatistic;
import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodTaskManager;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantCertificateException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.user.KernelUserException;
import com.kobil.ssms.kernel.logic.user.KernelUserException.ErrorCode;
import com.kobil.ssms.kernel.logic.user.RenameUserLogic;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.util.ServletUtils;
import com.kobil.ssms.kernel.presentation.jsf.KernelJSFModule;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantRoleHelper;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.utils.ValidationUtils;

/**
 * This web service provides the KERNEL management methods.
 * 
 * @author Markus Alberstadt / Kobil Systems GmbH
 * 
 */
@WebService(serviceName = "KernelManagementWs", targetNamespace = "http://ws.kernel.ssms.kobil.com/")
@HandlerChain(file = "handler-chain.xml")
public class KernelManagementWs {

	private static final String CRLF = "\r\n";

	private static final Logger logger = LogManager.getLogger(KernelManagementWs.class);

	static final String SVC_URL_PATTERN = "/soap/svc/kernel/KernelServicesWs?wsdl";

	static final String MGT_URL_PATTERN = "/soap/mgt/kernel/KernelManagementWs?wsdl";

	private static final String WEBPARAM_USER_ID = "userID";
	private static final String WEBPARAM_NEW_USER_ID = "newUserID";
	
	private static final String WEBPARAM_GROUP_NAME 	= "groupName";
	private static final String WEBPARAM_ROLE  			= "role";
	private static final String WEBPARAM_SYSTEM_ROLE	= "systemRole";
	private static final String WEBPARAM_ACTIVE_ROLE 	= "active";
	private static final String WEBPARAM_ROLE_ACCESS_TO_ALL = "accessToAllUsers";
	private static final String WEBPARAM_CREATE_DATE 	= "createDate";
	private static final String WEBPARAM_REQUEST_TYPE 	= "requestType";
	private static final String WEBPARAM_REQUEST_STATUS = "requestStatus";
	private static final String WEBPARAM_REQUEST_ID = "requestId";
	private static final String WEBPARAM_LAST_UPDATE = "lastUpdate";
	private static final String WEBPARAM_OWNER_NAME = "ownerName";
	private static final String WEBPARAM_REQUEST_OWNER_TENANT_ID = "ownerTenantId";
	private static final String WEBPARAM_REQUEST_OWNER_TENANT_LOGIN_ID = "ownerTenantLoginId";
	private static final String WEBPARAM_REQUEST_RECIPIENT_TENANT_ID = "recipientTenantId";
	private static final String WEBPARAM_REQUEST_RECIPIENT_TENANT_LOGIN_ID = "recipientTenantLoginId";
	
	private static final String WEBPARAM_TENANT_ID = "id";
	private static final String WEBPARAM_TENANT_TENANTID = "tenantId";
	private static final String WEBPARAM_TENANT_STATUS = "status";

	private static final String EMAIL_REGEX = "^(.+)@(.+)$";
	private static final String[] MODULE_LIST = {"kernel", "svm", "asm", "secovid", "som", "pam"};

	private static final String ERROR_CANNOT_GET_USERS_FOR_FILTER = "Error, cannot get users for filter ";

	private static final String EMPTY_EMAIL_FIELD_MSG = "Email field could not be empty.";
	private static final String INVALID_EMAIL_FIELD_MSG = "Invalid Email format.";
	private static final String EMPTY_KEYPASS_FIELD_MSG = "Keypass field could not be empty.";
	private static final String EMPTY_NAME_FIELD_MSG = "Name field could not be empty.";

	static final String S_ASM_ADVANCED_SETTINGS = "ASM_ADVANCED_SETTINGS_VIEW";
	static final String S_PAM_ADVANCED_SETTINGS = "PAM_ADVANCED_SETTINGS_VIEW";
	static final String S_SECOVID_ADVANCED_SETTINGS = "SECOVID_ADVANCED_SETTINGS_VIEW";
	static final String S_SOM_ADVANCED_SETTINGS = "SOM_ADVANCED_SETTINGS_VIEW";

	private static final String WEBPARAM_ROLE_ID = "roleId";
	private static final String WEBPARAM_SUBJECT_DN = "subjectDN";
	private static final String WEBPARAM_CERT_SN = "certSN";

	private static final String WEBPARAM_AUDIT_ACTION 			= "auditAction";
	private static final String WEBPARAM_AUDIT_OPERATOR_NAME 	= "auditOperatorName";
	private static final String WEBPARAM_AUDIT_SUBJECT 			= "auditSubject";
	private static final String WEBPARAM_AUDIT_OPERATOR_ROLE_ID = "auditOperatorRoleId";
	private static final String WEBPARAM_AUDIT_DETAILS 			= "auditDetails";

	private static final String COLON_CHAR = ":";

	// Cannot be injected in WebServices !!!

	UserSession userSession;

	UserManager userManager;

	RenameUserLogic renameUserLogic;

	KernelCommunicationInterface kernelCommunicationInterface;

	RolePermissionLogic rolePermissionLogic;

	MonitorLogic monitorLogic;

	KernelAuditingWSLogicWrapper kernelAuditingWSLogicWrapper;
	
    RoleCertificateManager roleCertificateManager;
    
    KernelGroupLogic kernelGroupLogic;
    
    KernelUserGroupLogic kernelUserGroupLogic; 
    
    KernelCertificateLogic kernelCertificateLogic;
    
	KernelTenantLogic kernelTenantLogic;

	TenantManager tenantManager;

	KernelTenantRoleHelper kernelTenantRoleHelper;

	ModuleManager moduleManager;

	DbTextResources dbTextResources;

	AdvancedSettingsWsProxy advancedSettingsWsProxy;

	KernelRoleLogic kernelRoleLogic;

	LicenceService licenceService;

	private KernelSettings kernelSettings;

	EventRequestLogic eventRequestLogic;

	EventRequestManager requestManager;

	private KernelConfigLogic configLogic;

	StoragePeriodTaskManager storagePeriodTaskManager;

	Map<String, JPAFilterColumnInfo> allowedFilters = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedGroupFilters = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedRoleSortColumns = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedEventRequestFilters = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedTenantSortColumns = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedOperatorSortColumns = new HashMap<>();
    Map<String, JPAFilterColumnInfo> allowedAuditingSortColumns = new HashMap<>();


    TenantContext tenantCtx;

	protected KernelConfigLogic kernelConfigLogic;

	/**
	 * Enum with all possible error codes listed.
	 */
	public enum ErrorCodes {
		/**
		 * Internal error. See SSMS log files for details.
		 */
		GENERAL_ERROR,
		/**
		 * Permission to several actions denied. See SSMS log files for details.
		 */
		PERMISSION_DENIED,
		/**
		 * The given user ID parameter is null, empty or otherwise invalid.
		 */
		USERID_INVALID,
		/**
		 * User ID cannot be changed
		 */
		USERID_CHANGE_NOT_ALLOWED,
		/**
		 * The given user ID does not exist.
		 */
		USER_NOT_FOUND,
		/**
		 * The given user ID already exists.
		 */
		USER_ALREADY_EXISTS,
		/**
		 * The given user ID cannot be removed because one or more existing assignments prohibit the user to be deleted.
		 */
		USER_DELETION_PROHIBITED,
		/**
		 * Some parameters are null or empty which is not expected
		 */
		MISSING_PARAMETER,
		/**
		 * A given parameter is null or invalid due to validation
		 */
		PARAMETER_INVALID,
		/**
		 * The given group name parameter is null, empty or otherwise invalid.
		 */
		GROUP_NAME_INVALID,
		/**
		 * The given group name must not start with 'AUTO_GROUP'.
		 */
		GROUP_NAME_NOT_START_WITH_AUTO_GROUP,
		/**
		 * The given group name is already exist.
		 */
		GROUP_ALREADY_EXIST,
		/**
		 * The given group name is not found.
		 */		
		GROUP_NOT_FOUND,
		/**
		 * It is not allowed to create auto-group manually. It is only performed via Auto-Grouping button on Management GUI.
		 */		
		SET_AUTO_GROUP_NOT_ALLOWED,
		/**
		 * User with given User ID is already assigned to a group.  
		 */
		USER_ALREADY_ASSIGNED_TO_GROUP,
		/**
		 * User with given User ID is already unassigned from a group.  
		 */
		USER_ALREADY_UNASSIGNED_FROM_GROUP,
		/**
		 * The given filter format is invalid. 
		 * Filter examples:<br>
		 *  - Search for users in group named 'testGroup' -> (groupName=testGroup)
		 */
		FILTER_INVALID,
		/**
		 * Common name (SubjectCN) is null or empty in certificateRequest
		 */
		INVALID_SUBJECT_CN,
		/**
		 * IP address is invalid.
		 */
		INVALID_IP_ADDRESS,
		/**
		 * SSMS CA password is invalid
		 */
		INVALID_PIN_FOR_CA,
		/**
		 * Event Request status is invalid
		 */
		INVALID_EVENT_REQUEST_STATUS,
		/**
		 * The CSR is invalid, e.g. bad encoding, no subject provided
		 */
		CERTIFICATE_SIGNING_REQUEST_INVALID,
		/**
		 * The signature of provided CSR is invalid
		 */
		CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE,
		/**
		 * An error occured during certificate creation
		 */
		CERT_CREATION_FAILED,
		/**
		 * Given data could not be parsed
		 */
		FAILED_PARSING_DATA,
		/**
		 * The role permission import failed
		 */
		ROLE_PERMISSION_IMPORT_FAILED,
		/**
		 * The creation of role permission XML data failed.
		 */
		ROLE_PERMISSION_EXPORT_FAILED,
		/**
		 * The deactivation of role was  failed.
		 */
		ROLE_DEACTIVATE_FAILED,
		/**
		 * The activation of role was  failed.
		 */
		ROLE_ACTIVATE_FAILED,
		/**
		 * The module ID is invalid or the module is not installed
		 */
		INVALID_MODULE_ID,
		/**
		 * Format transformation error. For example when converting String to Integer
		 */
		INVALID_FORMAT,
		/**
		 * The given language is null, empty or invalid.
		 */
		LANGUAGE_INVALID,
		/**
		 * The text resource for given module ID and language not found
		 */
		TEXT_RESOURCE_NOT_FOUND,
		/**
		 * The given key for text resource is null, empty or invalid.
		 */
		TEXT_RESOURCE_KEY_INVALID,
		/**
		 * The given value for text resource is null, empty or invalid.
		 */
		TEXT_RESOURCE_VALUE_INVALID,
		/**
		 * The given contents is null or empty or too short.
		 */
		CONTENTS_INVALID,
		/**
		 * A portal service was not added because the maximum number of portal services (given in license file) would be exceeded.
		 */
		PORTAL_EXCEEDS_MAX_COUNT_LICENCE,
		/**
		 * The new role name is null or empty, contains invalid characters or has a wrong size.<br>
		 * A role with the same name already exists.<br>
		 * The new role was successfully added but the permissions could not be created.
		 */
		ADD_ROLE_FAILED,
		/**
		 * The new role name is already assigned to a different role.<br>
		 * The new role name contains invalid characters or has a wrong size.
		 */
		EDIT_ROLE_FAILED,
		/**
		 * The role is a system role. System roles must not be changed.
		 */
		EDIT_ROLE_HAS_NOT_CHANGE_SYSTEM_ROLE,
		/**
		 * The meaning of the error code depends on the SOAP method. For more information, see the documentation of the specific SOAP method.
		 */
		INVALID_TENANT_ID,
		/**
		 * The new tenant login Id exceeds the maximum number of 64 characters or contains invalid characters.
		 */
		INVALID_NEW_TENANT_ID,
		/**
		 * A tenant with the given tenant login Id already exists.
		 */
		TENANT_ALREADY_EXIST,
		/**
		 * The tenant shall be set as the default tenant, but another tenant is already set as default tenant.
		 */
		DEFAULT_TENANT_ALREADY_EXIST,
		/**
		 * The meaning of the error code depends on the SOAP method. For more information, see the documentation of the specific SOAP method.
		 */
		TENANT_ALREADY_ACTIVED,
		/**
		 * The tenant login Id is null or empty or a tenant with this id cannot be found in database.
		 */
		TENANT_NOT_FOUND,
		/**
		 * The tenant is in 'suspended' state.
		 */
		TENANT_SUSPENDED,
		/**
		 * The creation of the operator certificate failed.
		 */
		ADD_OPERATOR_FAILED,
		/**
		 * The operator certificate does not exist.
		 */
		FAILED_OPERATOR_FOUND,
		/**
		 * The operator certificate couldn't be removed.
		 */
		FAILED_OPERATOR_REMOVE,
		/**
		 * The operator certificate is already locked.
		 */
		FAILED_OPERATOR_ALREADY_LOCKED,
		/**
		 * The operator certificate is already unlocked.
		 */
		FAILED_OPERATOR_ALREADY_UNLOCKED,
		/**
		 * The portal service already exists.
		 */
		PORTAL_SERVICE_ALREADY_EXIST,
		/**
		 * The portal service couldn't be found.
		 */
		PORTAL_SERVICE_NOT_FOUND,
		/**
		 * The common name is invalid.
		 */
		INVALID_COMMON_NAME,
		/**
		 * The country code is invalid.
		 */
		INVALID_COUNTRY_CODE,
		/**
		 * The organization is invalid.
		 */
		INVALID_ORGANIZATION,
		/**
		 * The email is invalid.
		 */
		INVALID_EMAIL,
		/**
		 * The pass phrase is invalid.
		 */
		INVALID_PASS_PHRASE,
		/**
		 * Note: This error code is not used.
		 */
		INVALID_ROLE_ID,
		/**
		 * The role name is empty or whitespace.
		 */
		INVALID_ROLE_NAME,
		/**
		 * Neither the operator's roleName nor the roleId matches an existing role.
		 */
		INVALID_ROLE_ID_OR_ROLE_NAME,
		/**
		 * The given confirm pass phrase is different from the given pass phrase.
		 */
		PASS_PHRASES_NOT_SAME,
		/**
		 * The CA key store is invalid.
		 */
		INVALID_CA_KEY_STORE,
		/**
		 * The phone number is invalid.
		 */
		INVALID_CONTACT_PHONE,
		/**
		 * Note: This error code is not used.
		 */
		MODIFY_ROLE_FAILED,
		/**
		 * The role couldn't be removed.
		 */
		REMOVE_ROLE_FAILED,
		/**
		 * Note: This error code is not used.
		 */
		ROLE_NAME_MISSED,
		/**
		 * Note: This error code is not used.
		 */
		PERMISSION_ROLE_MISSED,
		/**
		 * The role does not exist.
		 */
		PERMISSION_ROLE_NOT_FOUND,
		/**
		 * No role exists in database for the given role name.
		 */
		ROLE_NAME_NOT_FOUND,
		/**
		 * The role name is invalid.
		 */
		ROLE_NAME_INVALIED,
		/**
		 * The role name is too short. Minimum length is 3 characters.
		 */
		ROLE_NAME_TOO_SHORT,
		/**
		 * The meaning of the error code depends on the SOAP method. For more information, see the documentation of the specific SOAP method.
		 */
		INVALID_TENANT_ACCESS,
		/**
		 * A tenant shall be made to the efault tenant. If this tenant is inactive or a deactivation request exists for this tenant,
		 * this error code will be returned.
		 */
		NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT,
		/**
		 * The role is not active.<br>
		 * The permission is already assigned to role.<br>
		 * The permission couldn't be added.
		 */
		ROLE_PERMISSION_ADD_FAILED,
		/**
		 * The permission couldn't be removed.
		 */
		ROLE_PERMISSION_DELETE_FAILED,
		/**
		 * Adding an operator request failed.
		 */
		ADD_OPERATOR_REQUEST_FAILED,
		/**
		 * Adding a renew certificate request failed.
		 */
		ADD_RENEW_CERTIFICATE_REQUEST_FAILED,
		/**
		 * Adding a bundle request failed.
		 */
		ADD_BUNDLE_REQUEST_FAILED,
		/**
		 * The meaning of the error code depends on the SOAP method. For more information, see the documentation of the specific SOAP method.
		 */
		UPDATE_EVENT_REQUEST_STATUS_FAILED,
		/**
		 * The reject reason is null or empty.
		 */
		INVALID_REJECT_REASON,
		/**
		 * The event request couldn't be found.
		 */
		EVENT_REQUEST_NOT_FOUND,
		/**
		 * The range value 'from' is less than 0.
		 * The range value 'limit' is less than 1.
		 * The range value 'limit' has exceeded the maximum number.
		 */
		INVALID_RANGE,
		/**
		 * The order is invalid.
		 */
		INVALID_ORDER,
		/**
		 * If an inactive tenant contains portal services, the activation of this tenant can lead to exceeding the over-all limit of allowed portal licenses.
		 */
		FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS;
	}

	/**
	 * Own exception class for the KernelManagementWs soap interface.
	 */
	public static class KernelManagementWSFault extends Exception implements Serializable {

		private static final long serialVersionUID = 1L;

		private ErrorCodes errorCode;

		public KernelManagementWSFault(ErrorCodes errorCode, String message) {
			super(message);
			this.errorCode = errorCode;
		}

		/**
		 * @return the {@link ErrorCodes} code of this exception containing its reason

		 */
		public ErrorCodes getErrorCode() {
			return errorCode;
		}

	}

	@PostConstruct
	void init() {

		if (userSession == null) {
			userSession = CDIUtils.getReference(UserSession.class);
		}

		if (userManager == null) {
			userManager = CDIUtils.getReference(UserManager.class);
		}

		if (renameUserLogic == null) {
			renameUserLogic = CDIUtils.getReference(RenameUserLogic.class);
		}

		if (kernelCommunicationInterface == null) {
			kernelCommunicationInterface = CDIUtils.getReference(KernelCommunicationInterface.class);
		}

		if (monitorLogic == null) {
			monitorLogic = CDIUtils.getReference(MonitorLogic.class);
		}

		if (kernelAuditingWSLogicWrapper == null) {
			kernelAuditingWSLogicWrapper = CDIUtils.getReference(KernelAuditingWSLogicWrapper.class);
		}
		
		if (roleCertificateManager == null) {
			roleCertificateManager = CDIUtils.getReference(RoleCertificateManager.class);
		}

		if (kernelGroupLogic == null) {
			kernelGroupLogic = CDIUtils.getReference(KernelGroupLogic.class);
		}
		
		if (kernelUserGroupLogic == null) {
			kernelUserGroupLogic = CDIUtils.getReference(KernelUserGroupLogic.class);
		}
		
		if (kernelCertificateLogic == null) {
			kernelCertificateLogic = CDIUtils.getReference(KernelCertificateLogic.class);
		}
		
		if (rolePermissionLogic == null) {
			rolePermissionLogic = CDIUtils.getReference(RolePermissionLogic.class);
		}

		if (moduleManager == null) {
			moduleManager = CDIUtils.getReference(ModuleManager.class);
		}

		if (dbTextResources == null) {
			dbTextResources = CDIUtils.getReference(DbTextResources.class);
		}

		if (advancedSettingsWsProxy == null) {
			advancedSettingsWsProxy = CDIUtils.getReference(AdvancedSettingsWsProxy.class);
		}

		if (kernelTenantLogic == null) {
			kernelTenantLogic = CDIUtils.getReference(KernelTenantLogic.class);
		}

		if (kernelConfigLogic == null) {
			kernelConfigLogic = CDIUtils.getReference(KernelConfigLogic.class);
		}

		if (kernelTenantRoleHelper == null) {
			kernelTenantRoleHelper = CDIUtils.getReference(KernelTenantRoleHelper.class);
		}

		if (kernelSettings == null) {
			kernelSettings = CDIUtils.getReference(KernelSettings.class);
		}

		if (tenantCtx == null) {
			tenantCtx = CDIUtils.getReference(TenantContext.class);
		}
		if(kernelRoleLogic == null) {
			kernelRoleLogic = CDIUtils.getReference(KernelRoleLogic.class);
		}

		if(licenceService == null) {
			licenceService = CDIUtils.getReference(LicenceService.class);
		}

		if (tenantManager == null) {
			tenantManager = CDIUtils.getReference(TenantManager.class);
		}

		if(eventRequestLogic == null)  {
			eventRequestLogic = CDIUtils.getReference(EventRequestLogic.class);
		}

		if(requestManager == null) {
			requestManager = CDIUtils.getReference(EventRequestManager.class);
		}

		if(configLogic == null) {
			configLogic = CDIUtils.getReference(KernelConfigLogic.class);
		}

		if (storagePeriodTaskManager == null) {
			storagePeriodTaskManager = CDIUtils.getReference(StoragePeriodTaskManager.class);
			storagePeriodTaskManager.init();
		}


		fillAllowedFilters();
	}

	private void fillAllowedFilters() {
		allowedFilters.put(WEBPARAM_USER_ID, new JPAFilterColumnInfo(KernelUserBase_.userLoginId, FilterType.STRING));
		allowedFilters.put(WEBPARAM_GROUP_NAME, new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));

		allowedGroupFilters
				.put(WEBPARAM_GROUP_NAME, new JPAFilterColumnInfo(KernelGroup_.groupName, FilterType.STRING));

		allowedTenantSortColumns.put(WEBPARAM_TENANT_TENANTID, new JPAFilterColumnInfo(KernelTenant_.tenantId, FilterType.STRING));
		allowedTenantSortColumns.put(WEBPARAM_TENANT_ID, new JPAFilterColumnInfo(KernelTenant_.id, FilterType.STRING));
		allowedTenantSortColumns.put(WEBPARAM_TENANT_STATUS, new JPAFilterColumnInfo(KernelTenant_.status, FilterType.STRING));

		allowedRoleSortColumns.put(WEBPARAM_ROLE, new JPAFilterColumnInfo(KernelRole_.role, FilterType.STRING));
		//Columns below - In case of big size of table possible it'll require additional indexes for improve performance
		allowedRoleSortColumns.put(WEBPARAM_SYSTEM_ROLE, new JPAFilterColumnInfo(KernelRole_.systemRole, FilterType.BOOLEAN));
		allowedRoleSortColumns.put(WEBPARAM_ACTIVE_ROLE, new JPAFilterColumnInfo(KernelRole_.active, FilterType.BOOLEAN));
		allowedRoleSortColumns.put(WEBPARAM_ROLE_ACCESS_TO_ALL, new JPAFilterColumnInfo(KernelRole_.accessToAllUsers, FilterType.BOOLEAN));

		allowedOperatorSortColumns.put(WEBPARAM_ROLE_ID, new JPAFilterColumnInfo(KernelX509Certificate_.roleId, FilterType.NUMERIC));
		allowedOperatorSortColumns.put(WEBPARAM_ROLE, new JPAFilterColumnInfo(KernelX509Certificate_.role, FilterType.STRING));
		allowedOperatorSortColumns.put(WEBPARAM_SUBJECT_DN, new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING));
		allowedOperatorSortColumns.put(WEBPARAM_CERT_SN, new JPAFilterColumnInfo(KernelX509Certificate_.id, KernelX509CertificatePK_.certSN, FilterType.STRING));

		allowedAuditingSortColumns.put(WEBPARAM_AUDIT_ACTION, new JPAFilterColumnInfo(KernelAuditing_.auditAction, FilterType.NUMERIC));
		allowedAuditingSortColumns.put(WEBPARAM_AUDIT_OPERATOR_ROLE_ID, new JPAFilterColumnInfo(KernelAuditing_.auditOperatorRoleId, FilterType.NUMERIC));
		allowedAuditingSortColumns.put(WEBPARAM_AUDIT_OPERATOR_NAME, new JPAFilterColumnInfo(KernelAuditing_.auditOperatorName, FilterType.STRING));
		allowedAuditingSortColumns.put(WEBPARAM_AUDIT_SUBJECT, new JPAFilterColumnInfo(KernelAuditing_.auditSubject, FilterType.NUMERIC));
		allowedAuditingSortColumns.put(WEBPARAM_AUDIT_DETAILS, new JPAFilterColumnInfo(KernelAuditing_.auditDetails, FilterType.STRING));

		allowedEventRequestFilters.put(WEBPARAM_REQUEST_ID, KernelJSFModule.REQUEST_ID);
		allowedEventRequestFilters.put(WEBPARAM_REQUEST_TYPE, KernelJSFModule.REQUEST_TYPE);
		allowedEventRequestFilters.put(WEBPARAM_REQUEST_STATUS, KernelJSFModule.REQUEST_STATUS);
		allowedEventRequestFilters.put(WEBPARAM_CREATE_DATE,  KernelJSFModule.REQUEST_CREATE_DATE);

		allowedEventRequestFilters.put(WEBPARAM_LAST_UPDATE, KernelJSFModule.REQUEST_LAST_UPDATE);
		allowedEventRequestFilters.put(WEBPARAM_OWNER_NAME, KernelJSFModule.REQUEST_OWNER);

		allowedEventRequestFilters.put(WEBPARAM_REQUEST_OWNER_TENANT_ID, KernelJSFModule.REQUEST_OWNER_TENANT_ID);
		allowedEventRequestFilters.put(WEBPARAM_REQUEST_OWNER_TENANT_LOGIN_ID, KernelJSFModule.REQUEST_OWNER_TENANT_LOGIN_ID);

		allowedEventRequestFilters.put(WEBPARAM_REQUEST_RECIPIENT_TENANT_ID, KernelJSFModule.REQUEST_RECIPIENT_TENANT_ID);
		allowedEventRequestFilters.put(WEBPARAM_REQUEST_RECIPIENT_TENANT_LOGIN_ID, KernelJSFModule.REQUEST_RECIPIENT_TENANT_LOGIN_ID);
	}

	void listenKernelSettings(@Observes KernelSettings settings) {
		kernelSettings = settings;
	}

	/**
	 * Adds a new user to the database.
	 * 
	 * @param userID
	 *            A new user ID that does not exist in SSMS yet. Must not be null or empty.
	 * 
	 * @return <code>true</code> if the user was added to the database.<br>
	 *         <code>false</code> if the user already exists.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is SSMS_USER_MANAGE.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.<br>
	 *             {@link ErrorCodes#USERID_INVALID} 
	 *             <ul>
	 *             <li>if the userID is null or empty
	 *             <li>if the length of the userID is longer than 64 characters
	 *             <li>if userID contains invalid characters, e.g. ISO control characters are not allowed
	 *             </ul>
	 */
	@WebMethod
	public boolean addUser(@WebParam(name = WEBPARAM_USER_ID) String userID) throws KernelManagementWSFault {

		logger.info("addUser {}", userID);
		
		hasPermission(KernelPermissions.SSMS_USER_MANAGE, "addUser");

		try {
			String uid = userManager.addUser(userID);
			logger.info("user [userId: " + userID + (uid != null ? "] was added with uid=" + uid : "] already exists"));
			return (uid != null);
		} catch (KernelUserException e) {
			throw generateErrorMessageAndLog("Error, cannot add user [userId: " + userID + "].", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot add user [userId: " + userID + "].", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Rename a user.
	 * 
	 * @param userID
	 *            The name of user to be renamed.
	 * @param newUserID
	 *            The new user name.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is SSMS_USER_MANAGE.<br>
	 *             {@link ErrorCodes#USERID_CHANGE_NOT_ALLOWED} if change of userID is not allowed by SSMS.<br>
	 *             {@link ErrorCodes#USER_NOT_FOUND} if a user with given userID is not found in the SSMS database.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.<br>
	 *             {@link ErrorCodes#USER_ALREADY_EXISTS} if a user with given newUserID already exists in the SSMS database.<br>
	 *             {@link ErrorCodes#USERID_INVALID}
	 *             <ul>
	 *             <li>if the userID/newUserID is null or empty.
	 *             <li>if the length of the newUserID is longer than 64 characters.
	 *             <li>if newUserID contains invalid characters, e.g. ISO control characters are not allowed.
	 *             </ul>
	 */
	@WebMethod
	public void renameUser(@WebParam(name = WEBPARAM_USER_ID) String userID,
			@WebParam(name = WEBPARAM_NEW_USER_ID) String newUserID) throws KernelManagementWSFault {

		logger.info("renameUser from userID={} to newUserID={}", userID, newUserID);
		
		hasPermission(KernelPermissions.SSMS_USER_MANAGE, "modifyUser");

		try {
			renameUserLogic.renameUser(userID, newUserID);
			logger.info("renameUser succeeded for userID={}; newUserID={}", userID, newUserID);
		} catch (KernelUserException e) {
			throw generateErrorMessageAndLog("Error, cannot modify user " + userID + ". ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot modify user " + userID + ". ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Retrieve information about all SSMS nodes.
	 * 
	 * @return A list of {@link SsmsNode} objects.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is KERNEL_VIEW.<br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occur.
	 */
	@WebMethod
	public List<SsmsNode> getNodes() throws KernelManagementWSFault {

		logger.info("getNodes called");
		
		hasPermission(KernelPermissions.KERNEL_VIEW, "getNodes");

		try {
			List<SsmsNode> nodes = new ArrayList<>(kernelCommunicationInterface.getNodes());
			List<SsmsNode> result = addUrlSuffix(nodes);
			logger.info(LoggerUtils.createListForLog(result, "getNodes returned", 20));
			return result;
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot retrieve node list. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot retrieve node list. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Deletes a user from the database.
	 * 
	 * @param userID
	 *            The userID of an existing user in SSMS.
	 * 
	 * @return <code>true</code> if the user was successfully removed from the database<br>
	 *         <code>false</code> if the user does not exist in the database
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is SSMS_USER_MANAGE.<br>
	 *             {@link ErrorCodes#USERID_INVALID} if the userID is null or empty.<br>
	 *             {@link ErrorCodes#USER_DELETION_PROHIBITED} if one or more existing assignments prohibit the deletion of the user.
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public boolean removeUser(@WebParam(name = WEBPARAM_USER_ID) String userID) throws KernelManagementWSFault {

		logger.info("removeUser {}", userID);
		
		hasPermission(KernelPermissions.SSMS_USER_MANAGE, "removeUser");

		// The given userID is the userLoginId
		String userLoginId = userID;
		validateUserID(userLoginId);

		try {
			boolean userRemoved = userManager.removeUserByLoginId(userLoginId);
			logger.info("removeUser user={} returned: userRemoved={}", userID, userRemoved);
			return userRemoved;
		} catch (KernelUserException e) {
			throw generateErrorMessageAndLog("Error, cannot modify user " + userID + ". ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot modify user " + userID + ". ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns a list of all or range of userIDs that are matching to the given filter. The list is empty if no matching userIDs can be
	 * found and flag that indicates whether additional user login ids are available after current range
	 *
	 * @param filter <br>
	 *           Filter examples: <br>
	 *            - Search for the exact userID 'testuser' -> (userID=testuser) to get the userID of this user. <br>
	 *            - Search for the exact group name 'testGroup' -> (groupName=testGroup) to get all userIDs from this group. <br>
	 *            Note: <br>
	 *            It is allowed to use wildcards (See SSMS KERNEL handbook for allowed wildcards) for a search. <br>
	 *            If a userID or a group name contains a wildcard or a backslash in it and you want to search for exactly this value but not for wildcards,
	 *            it is required to escape this characters with a backslash. <br>
	 *            Wildcard examples: <br>
	 *            - Search for all users with prefix 'test' -> (userID=test*). <br>
	 *            - Search for exact userID 'test*' -> (userID=test\*). <br>
	 *            - Search for exact userID 'test\' -> (userID=test\\). <br>
	 *
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *                   from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *                   limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *                   field - field name by which the result will be sorted. If it does not specified and
	 *                   	rangeInput is pointed the default value is "userID".  If rangeInput and orderInput are not
	 *                   	specified the result list will not be sorted. <br>
	 *                   ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data are available in database after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *
	 * @return a list containing the matching userIDs.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#FILTER_INVALID} if the filter is null, empty or invalid. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public List<String> getUsers(@WebParam(name = "filter") String filter,
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelManagementWSFault {

		logger.info("getUsers with filter={}, range={} and order={}", filter, rangeInput, orderInput);

		// Note : Here userId is userLoginId
		hasPermission(KernelPermissions.KERNEL_USER_VIEW, "getUsers");

		if (filter == null || filter.trim().isEmpty()) {
			throw generateErrorMessageAndLog("getUsers: Error, the filter is null or empty.", ErrorCodes.FILTER_INVALID);
		}

		RangeParams rangeParams = createRangeParams(rangeInput);

		validateOrderInput(orderInput, allowedFilters);

		try {
			RangeResponse<String> usersRangeResponse = userManager.getUserLoginIdsList(allowedFilters, filter, rangeParams, orderInput);
			List<String> userLoginIds = usersRangeResponse.getValues();

			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, usersRangeResponse);
			logger.info(LoggerUtils.createListForLog(userLoginIds, "getUsers returned", 20));
			return userLoginIds;
		} catch (KernelUserException e) {
			throw generateErrorMessageAndLog(ERROR_CANNOT_GET_USERS_FOR_FILTER + filter + ". ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog(ERROR_CANNOT_GET_USERS_FOR_FILTER + filter + ". ", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns {@link RangeResponseDto} containing a list of matching userIDs and flag that indicates
	 * whether additional user login ids are available on the next page.
	 *
	 * @param filter <br>
	 *           Filter examples: <br>
	 *            - Search for the exact userID 'testuser' -> (userID=testuser) to get the userID of this user. <br>
	 *            - Search for the exact group name 'testGroup' -> (groupName=testGroup) to get all userIDs from this group. <br>
	 *            Note: <br>
	 *            It is allowed to use wildcards (See SSMS KERNEL handbook for allowed wildcards) for a search. <br>
	 *            If a userID or a group name contains a wildcard or a backslash in it and you want to search for exactly this value but not for wildcards,
	 *            it is required to escape this characters with a backslash. <br>
	 *            Wildcard examples: <br>
	 *            - Search for all users with prefix 'test' -> (userID=test*). <br>
	 *            - Search for exact userID 'test*' -> (userID=test\*). <br>
	 *            - Search for exact userID 'test\' -> (userID=test\\). <br>
	 *
	 * @param currentPageNo - index of page. <strong>Numerations starts from 1.</strong>
	 * @param elementsPerPage - max number of userLoginIds in each page
	 *
	 * @return {@link RangeResponseDto} - DTO with list of users and flag whether next page will be empty
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#FILTER_INVALID} if the filter is null, empty or invalid. <br>
	 *             {@link ErrorCodes#PARAMETER_INVALID} if currentPageNo and/or elementsPerPage are null or <0. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	@Deprecated //("For getting pagable result getUsers should be used instead. Will be removed in next releases.")
	public RangeResponse<String> getUsersPageable(@WebParam(name = "filter") String filter,
			@WebParam(name = "currentPageNo") @XmlElement(required = true) Integer currentPageNo,
			@WebParam(name = "elementsPerPage") @XmlElement(required = true) Integer elementsPerPage)
			throws KernelManagementWSFault {

		logger.info("getUsersPageable with filter={}; currentPageNo={}; elementsPerPage={}", filter, currentPageNo,
				elementsPerPage);

		// Note : Here userId is userLoginId
		hasPermission(KernelPermissions.KERNEL_USER_VIEW, "getUsersPageable");

		if (filter == null || filter.trim().isEmpty()) {
			throw generateErrorMessageAndLog("getUsersPageable: Error, the filter is null or empty.", ErrorCodes.FILTER_INVALID);
		}

		if ((currentPageNo == null) || (currentPageNo < 0)) {
			String message = "Invalid pagination parameters: No currentPage is given or currentPageNo is 0 or negative number.";
			throw generateErrorMessageAndLog(message, ErrorCodes.PARAMETER_INVALID);
		}
		if ((elementsPerPage == null) || (elementsPerPage <= 0)) {
			String message = "Invalid pagination parameters: No elementsPerPage is given or elementsPerPage is 0 or negative number.";
			throw generateErrorMessageAndLog(message, ErrorCodes.PARAMETER_INVALID);
		}

		try {
			RangeParams rangeParams = new RangeParams(currentPageNo, elementsPerPage);
			RangeResponse<String> response = userManager.getUserLoginIdsList(allowedFilters, filter, rangeParams, null);
			logger.info("getUsersPageable returned list with size={}",
					response.getValues() == null ? 0 : response.getValues().size());
			return response;
		} catch (KernelUserException e) {
			throw generateErrorMessageAndLog(ERROR_CANNOT_GET_USERS_FOR_FILTER + filter + ". ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog(ERROR_CANNOT_GET_USERS_FOR_FILTER + filter + ". ", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Adds a group to SSMS.
	 * 
	 * @param groupName
	 *            Unique name of a new group. <br>
	 *            Note: The group name must not start with the name "AUTO_GROUP". This is a reserved name.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#GROUP_NAME_INVALID} if group name is empty. <br>
	 *             {@link ErrorCodes#GROUP_NAME_NOT_START_WITH_AUTO_GROUP} if group name starts with the String "AUTO_GROUP". <br>
	 *             {@link ErrorCodes#GROUP_ALREADY_EXIST} if given group already exists in SSMS. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public void addGroup(@WebParam(name = "groupName") String groupName) throws KernelManagementWSFault {

		logger.info("addGroup with name={}", groupName);
		
		hasPermission(KernelPermissions.SSMS_GROUP_MANAGE, "addGroup");

		try {
			kernelGroupLogic.addGroup(groupName);
			logger.info("addGroup succeeded for name={}", groupName);
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot add group. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot add group. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Modify Group name and "auto group" flag of the given group. <br>
	 * "Auto groups" are internally used to automatically assign users to a group.
	 * 
	 * @param oldGroupName
	 *            Unique name of group
	 * @param newGroupName
	 *            New unique name of group
	 * @param removeAutoGroup
	 *            boolean flag to remove the "auto group" flag. Set to @true@ to remove the flag.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#GROUP_NAME_INVALID} if old/new group name is empty. <br>
	 *             {@link ErrorCodes#GROUP_NAME_NOT_START_WITH_AUTO_GROUP} if new group name start with the String "AUTO_GROUP". <br>
	 *             {@link ErrorCodes#GROUP_NOT_FOUND} if the given group does not exist in SSMS. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public void modifyGroup(@WebParam(name = "oldGroupName") String oldGroupName,
			@WebParam(name = "newGroupName") String newGroupName,
			@WebParam(name = "removeAutoGroup") boolean removeAutoGroup) throws KernelManagementWSFault {

		logger.info("modifyGroup: oldGroupName={}; newGroupName={}; removeAutoGroup={}", oldGroupName, newGroupName, removeAutoGroup);

		hasPermission(KernelPermissions.SSMS_GROUP_MANAGE, "modifyGroup");

		try {
			kernelGroupLogic.updateGroup(oldGroupName, newGroupName, removeAutoGroup);
			logger.info("modifyGroup succeeded for oldGroupName={}; newGroupName={}", oldGroupName, newGroupName);
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot modify group. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot modify group. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Removes a group from SSMS.
	 * 
	 * @param groupName
	 *            Name of an existing group
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#GROUP_NAME_INVALID} if group name is empty. <br>
	 *             {@link ErrorCodes#GROUP_NOT_FOUND} if the given group does not exist in SSMS. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public void removeGroup(@WebParam(name = "groupName") String groupName) throws KernelManagementWSFault {

		logger.info("removeGroup: groupName={}", groupName);
		
		hasPermission(KernelPermissions.SSMS_GROUP_MANAGE, "removeGroup");

		try {
			kernelGroupLogic.removeGroup(groupName);
			logger.info("removeGroup succeeded for groupName={}", groupName);
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot remove group. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot remove group. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}
	
	/**
	 * Returns a list of all group names in the database that are matching to the filter. The list is empty if no matching group name can be
	 * found.
	 * 
	 * @param filter <br>
	 *            Filter examples:<br>
	 *            - Search for the exact group name 'testGroup' -> (groupName=testGroup) to get the group name of this group. <br> 
	 *            Note: <br>
	 *            It is allowed to use wildcards (See SSMS KERNEL handbook for allowed wildcards) for a search. <br>
	 *            If a group name contains a wildcard or a backslash in it and you want to search for exactly this value but not for wildcards, 
	 *            it is required to escape this characters with a backslash. <br>
	 *            Wildcard examples: <br>
	 *            - Search for all groups with prefix 'test' -> (groupName=test*). <br>
	 *            - Search for exact group name 'test*' -> (groupName=test\*). <br>
	 *            - Search for exact group name 'test\' -> (groupName=test\\). <br>
	 * 
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *           from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *           limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *           field - field name by which the result will be sorted. If it does not specified and
	 *           		rangeInput is pointed the default value is "groupName". If rangeInput and orderInput are not
	 *                  specified the result list will not be sorted. <br>
	 *                  ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data available in DB after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *
	 * @return a list containing the matching group names.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 			   {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#FILTER_INVALID} if the filter is null, empty or invalid. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public List<String> getGroups(@WebParam(name = "filter") String filter,
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelManagementWSFault {

		logger.info("getGroups with filter={}, range={} and order={}", filter, rangeInput, orderInput);
		
		hasPermission(KernelPermissions.SSMS_GROUP_VIEW, "getGroups");

		if (filter == null || filter.trim().isEmpty()) {
			throw generateErrorMessageAndLog("getGroups: Error, the filter is null or empty.", ErrorCodes.FILTER_INVALID);
		}

		try {
			RangeParams rangeParams = createRangeParams(rangeInput);

			validateOrderInput(orderInput, allowedGroupFilters);

			//==================
			RangeResponse<KernelGroup> groupsRangeResponse = kernelGroupLogic.getGroupList(allowedGroupFilters, filter, rangeParams, orderInput);
			List<String> groupNames = createGroupList(groupsRangeResponse.getValues());

			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, groupsRangeResponse);

			logger.info(LoggerUtils.createListForLog(groupNames, "getGroups returned", 20));

			return groupNames;
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot get groups for filter " + filter + ". ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get groups for filter " + filter + ". ", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	private RangeParams createRangeParams(RangeInput rangeInput) throws KernelManagementWSFault {
		if (rangeInput == null) {
			return null;
		}
		validateRangeInput(rangeInput);
		Integer from = Optional.ofNullable(rangeInput.getFrom()).orElse(Constants.DEFAULT_FROM_FOR_RANGE_REQUESTS);
		Integer limit = Optional.ofNullable(rangeInput.getLimit()).orElse(Constants.DEFAULT_LIMIT_FOR_RANGE_REQUESTS);
		return new RangeParams(from, limit);
	}

	/**
	 * Retrieves the group name to which the given user is assigned to.
	 * 
	 * @param userID
	 *            The user ID of an existing user in SSMS.
	 * 
	 * @return The name of the group the user is assigned to. {@code null} is returned, if the user is not assigned to any group. 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 			   {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#USERID_INVALID} if userID is empty. <br>
	 *             {@link ErrorCodes#USER_NOT_FOUND} if the requested user cannot be found. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public String getUserGroup(@WebParam(name = WEBPARAM_USER_ID) String userID) throws KernelManagementWSFault {

		logger.info("getUserGroup for user [userId: " + userID +"]");
		
		hasPermission(KernelPermissions.SSMS_GROUP_VIEW, "getUserGroup");

		// Note : Here userId is userLoginId
		try {
			KernelGroup group = kernelUserGroupLogic.getUserGroupByLoginId(userID);

			if (group == null) {
				logger.info("getUserGroup: user [userId: " + userID + "] is not assigned to a group.");
				return null;
			} 
				
			logger.info("getUserGroup: user [userId: " + userID + "] is assigned to group " + group.getGroupName());
			return group.getGroupName();
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot get group of user [userId: " + userID + "].", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get group of user [userId: " + userID + "].", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Assigns a user to a group.
	 * 
	 * @param groupName
	 *            The group name of an existing group in SSMS.
	 * @param userID
	 *            The user ID of an existing user in SSMS.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 			   {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#GROUP_NAME_INVALID} if group name is empty. <br>
	 *             {@link ErrorCodes#GROUP_NOT_FOUND} if given group does not exist in SSMS. <br>
	 *             {@link ErrorCodes#USERID_INVALID} if userID is empty. <br>
	 *             {@link ErrorCodes#USER_NOT_FOUND} if the requested user cannot be found. <br>
	 *             {@link ErrorCodes#USER_ALREADY_ASSIGNED_TO_GROUP} if user is already assigned to a group. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public void assignGroupToUser(@WebParam(name = "groupName") String groupName,
			@WebParam(name = WEBPARAM_USER_ID) String userID) throws KernelManagementWSFault {

		logger.info("assignGroupToUser: for user [userId: " + userID + "]; group=" + groupName);
		
		hasPermission(KernelPermissions.SSMS_GROUP_MANAGE, "assignGroupToUser");

		// Note : Here userId is userLoginId
		try {
			kernelUserGroupLogic.assignGroupToUser(groupName, userID);
			logger.info("assignGroupToUser succeeded for user [userId: " + userID + "]; group=" + groupName);
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot assign group to user. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot assign group to user. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Unassigns a user from a group.
	 * 
	 * @param userID
	 *            The user ID of an existing user in SSMS.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 			   {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *             {@link ErrorCodes#USERID_INVALID} if userID is empty. <br>
	 *             {@link ErrorCodes#USER_NOT_FOUND} if the requested user cannot be found. <br>
	 *             {@link ErrorCodes#USER_ALREADY_UNASSIGNED_FROM_GROUP} if the user not assigned to any group. <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public void unassignGroupFromUser(@WebParam(name = WEBPARAM_USER_ID) String userID) throws KernelManagementWSFault {

		logger.info("unassignGroupFromUser: for user [userId: " + userID +"]");
		
		hasPermission(KernelPermissions.SSMS_GROUP_MANAGE, "unassignGroupFromUser");

		// Note : Here userId is userLoginId
		try {
			kernelUserGroupLogic.unassignGroupFromUser(userID);
			logger.info("unassignGroupFromUser succeeded for user [userId: " + userID +"]");
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Error, cannot unassign user from group. ", e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot unassign user from group. ", e, ErrorCodes.GENERAL_ERROR);
		}
	}
	
	/**
	 * This method creates an X.509 Server SSL certificate based on provided certificate signing request (CSR).
     *
	 * <p>
	 * Access to this function requires permission {@linkplain KernelPermissions#SSMS_SERVER_SSL_CERT_CREATE}.
	 * 
	 * @param certificateRequest <br>
	 * 				The CSR(pkcs10) containing data for which a Server SSL certificate will be created. 
	 * 				It must be Base64 encoded and must have SubjectDN with minimum one Common Name (SubjectCN) and a Public Key.
	 * 				Currently we are ignoring attributes from CSR.
	 * @param caPassphrase <br>
	 * 				Array of bytes for SSMS-CA password.
	 * 
	 * @return The created X.509 certificate in DER format.
	 * @throws KernelManagementWSFault <br>
	 * 				<li>{@link ErrorCodes#PERMISSION_DENIED} <br>
	 * 				if the permission is denied. <br>
	 * 				<li>{@link ErrorCodes#PARAMETER_INVALID} <br>
	 * 				if the certificate profile parameter is null or empty, or<br>
	 * 				if the pkcs10B64 parameter is null or empty <br>
	 * 				<li>{@link ErrorCodes#CERTIFICATE_SIGNING_REQUEST_INVALID} <br>
	 * 				if the CSR is invalid, e.g. bad encoding, no subject provided <br>
	 * 				<li>{@link ErrorCodes#CERTIFICATE_SIGNING_REQUEST_INVALID_SIGNATURE}<br>
	 * 			    if signature of provided CSR is invalid
	 * 				<li>{@link ErrorCodes#INVALID_SUBJECT_CN} <br>
	 * 				if common name (SubjectCN) is null or empty in certificateRequest <br>
	 * 				<li>{@link ErrorCodes#INVALID_IP_ADDRESS} <br>
	 * 				if an IP address is invalid in certificateRequest <br>
	 * 				<li>{@link ErrorCodes#INVALID_PIN_FOR_CA} <br>
	 * 				if given SSMS CA password is invalid <br>
	 * 				<li>{@link ErrorCodes#CERT_CREATION_FAILED} <br>
	 * 				if an error during certificate creation or signing occurs (e.g. signer not available, encoding) <br>
	 * 				<li>{@link ErrorCodes#GENERAL_ERROR} <br>
	 * 				if an internal error occurs.
	 */
	@WebMethod
	public byte[] createServerSSLCertificate(
			@WebParam(name = "certificateRequest") @XmlElement(required = true) byte[] certificateRequest,
			@WebParam(name = "caPassphrase") @XmlElement(required = true) byte[] caPassphrase)
			throws KernelManagementWSFault {

		logger.info("createServerSSLCertificate called");
		
		hasPermission(KernelPermissions.SSMS_SERVER_SSL_CERT_CREATE, "createServerSSLCertificate");

		validateNonEmptyArray(certificateRequest, "certificateRequest");
		validateNonEmptyArray(caPassphrase, "caPassphrase");

		try {
			
			X509Certificate certificate = kernelCertificateLogic.createServerSSLCertificate(certificateRequest, caPassphrase);
			
			logger.info(
					() -> String.format("Created SERVER SSL X509 certificate for subjectDN=[%s], serialNumber=[%s]",
							certificate.getSubjectDN(), certificate.getSerialNumber()));
			// TODO why no audit is written ??
			return certificate.getEncoded();
			
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Failed to create Server SSL certificate", e, getError(e));
		} catch (GeneralSecurityException e) {
			throw generateErrorMessageAndLog("Failed to encode Server SSL certificate", e,
					ErrorCodes.CERT_CREATION_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Failed to create Server SSL certificate", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}
	
	private void validateNonEmptyArray(byte[] parameter, String parameterName) throws KernelManagementWSFault {
		if (parameter == null || parameter.length == 0) {
			String message = "Error, the '" + parameterName + "' is null or empty.";
			throw generateErrorMessageAndLog(message, ErrorCodes.PARAMETER_INVALID);
		}
	}

	/**
	 * Validates an userID.
	 * 
	 * @param userID
	 *            The given userID.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#USERID_INVALID} if the userID is null or empty.
	 */
	private static void validateUserID(String userID) throws KernelManagementWSFault {

		if (userID == null || userID.trim().isEmpty()) {
			throw generateErrorMessageAndLog("Error, the userID is null or empty.", ErrorCodes.USERID_INVALID);
		}
	}

	private static void  validateRangeInput(RangeInput rangeInput) throws KernelManagementWSFault {
		if (rangeInput != null) {
			if (rangeInput.getFrom() != null && rangeInput.getFrom() < 0) {
				throw generateErrorMessageAndLog("Error, the from range value is less than 0.", ErrorCodes.INVALID_RANGE);
			}
			if (rangeInput.getLimit() !=null && rangeInput.getLimit() < 1) {
				throw generateErrorMessageAndLog("Error, the limit range value is less than 1.", ErrorCodes.INVALID_RANGE);
			}
			if(rangeInput.getLimit()!=null && rangeInput.getLimit() > Constants.MAX_LIMIT_FOR_RANGE_REQUESTS) {
				throw generateErrorMessageAndLog(String.format("Error, the limit range value is more than [%s].",  Constants.MAX_LIMIT_FOR_RANGE_REQUESTS),
						ErrorCodes.INVALID_RANGE);
			}
		}
	}


	/**
	 * Creates a list, containing the group names from the given KernelGroup list.
	 * 
	 * @param kernelGroups
	 *            a list, containing KernelGroup
	 * 
	 * @return a list, containing the group names from the given KernelGroup list
	 */
	static List<String> createGroupList(List<KernelGroup> kernelGroups) {

		assert (kernelGroups != null) : "Kernel user list must not be null.";

		List<String> groupList = new ArrayList<>();

		for (KernelGroup kernelGroup : kernelGroups) {
			groupList.add(kernelGroup.getGroupName());
		}

		return groupList;
	}

	/**
	 * Clone all nodes inside the node list and add an url suffix for internalUrl and externalUrl.
	 * 
	 * @param nodes
	 *            A list of {@link SsmsNode} objects.
	 * 
	 * @return A cloned list of {@link SsmsNode} objects, that have a suffix for internalUrl and externalUrl.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#GENERAL_ERROR} if an internal error occur.
	 */
	static List<SsmsNode> addUrlSuffix(List<SsmsNode> nodes) throws KernelManagementWSFault {

		assert (nodes != null) : "nodes must not be null";

		/**
		 * Clone all nodes inside the node list
		 */
		List<SsmsNode> clonedNodes = new ArrayList<>();
		for (SsmsNode node : nodes) {
			try {
				SsmsNode clonedNode = (SsmsNode) node.clone();
				clonedNodes.add(clonedNode);
			} catch (CloneNotSupportedException e) {
				throw generateErrorMessageAndLog("Error, cannot add url suffix,", e, ErrorCodes.GENERAL_ERROR);
			}
		}

		/**
		 * Add url suffix
		 */
		for (SsmsNode clonedNode : clonedNodes) {
			String urlSuffix = null;
			switch (clonedNode.getNodeType()) {
			case MGT:
				urlSuffix = MGT_URL_PATTERN;
				break;
			case SVC:
				urlSuffix = SVC_URL_PATTERN;
				break;
			default:
				throw new RuntimeException("invalid node type: " + clonedNode.getNodeType());
			}

			String internalUrl = clonedNode.getInternalUrl().toString() + urlSuffix;
			String externalUrl = clonedNode.getExternalUrl().toString() + urlSuffix;

			try {
				MembershipLogic.validateUrl(internalUrl);
				MembershipLogic.validateUrl(externalUrl);
				clonedNode.setInternalUrl(new URL(internalUrl));
				clonedNode.setExternalUrl(new URL(externalUrl));
			} catch (MalformedURLException e) {
				throw generateErrorMessageAndLog("Error, no valid url.,", e, ErrorCodes.GENERAL_ERROR);
			} catch (URISyntaxException e) {
				throw generateErrorMessageAndLog("Error, no valid url.,", e, ErrorCodes.GENERAL_ERROR);
			}
		}

		return clonedNodes;

	}

	/**
	 * Checks the permission for an operation.
	 * 
	 * @param permission
	 *            Permission to check.
	 * @param method
	 *            Method name.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied.
	 */
	private void hasPermission(Permission permission, String method) throws KernelManagementWSFault {

		/**
		 * check permissions
		 */
		if (userSession.isUserinRole(permission) == false) {
			logger.warn(userSession.getPrincipalName() + " has no sufficient role to use method " + method + ". Missing permission: " + permission.getName());
			throw new KernelManagementWSFault(ErrorCodes.PERMISSION_DENIED, "Permission denied.");
		}

	}

	/**
	 * Transforms logic errors to web service errors.
	 * 
	 * @param t
	 *            Logic error.
	 * 
	 * @return Web service error.
	 */
	private static ErrorCodes getError(Throwable t) {

		if (t instanceof LogicLayerException) {
			LogicLayerException logicLayerException = (LogicLayerException) t;
			SSMSErrorCodes errorCode = logicLayerException.getErrorCode();
			if (errorCode instanceof KernelErrorCodes) {
				try {
					return ErrorCodes.valueOf(((KernelErrorCodes) logicLayerException.getErrorCode()).name());
				} catch (IllegalArgumentException e) {
					return ErrorCodes.GENERAL_ERROR;
				}
			}
		}

		if (t instanceof KernelUserException) {
			KernelUserException kernelUserException = (KernelUserException) t;
			ErrorCode errorCode = kernelUserException.getErrorCode();
			assert (errorCode != null);
			try {
				return ErrorCodes.valueOf(errorCode.name());
			} catch (IllegalArgumentException e) {
				return ErrorCodes.GENERAL_ERROR;
			}
		}

		if (t instanceof KernelTenantException) {
			KernelTenantException kernelTenantException = (KernelTenantException) t;
			KernelTenantException.ErrorCode errorCode = kernelTenantException.getErrorCode();
			assert (errorCode != null);
			try {
				return ErrorCodes.valueOf(errorCode.name());
			} catch (IllegalArgumentException e) {
				return ErrorCodes.GENERAL_ERROR;
			}
		}

		return ErrorCodes.GENERAL_ERROR;
	}

	/**
	 * Logs the error message and return the web service exception with the specific error code.
	 * 
	 * @param errorDescription
	 *            Description of the occurred error.
	 * @param exception
	 *            Occurred exception.
	 * @param errorCode
	 *            The specific web service error.
	 * 
	 * @return The web service exception with the specific error code.
	 */
	private static KernelManagementWSFault generateErrorMessageAndLog(String errorDescription,
			Exception exception, ErrorCodes errorCode) {

		if (exception != null) {
			logger.warn(errorDescription, exception);
		} else {
			logger.warn(errorDescription);
		}

		return new KernelManagementWSFault(errorCode, errorDescription);

	}

	/**
	 * Logs the error message and return the web service exception with the specific error code.
	 * 
	 * @param errorDescription
	 *            Description of the occurred error.
	 * @param errorCode
	 *            The specific web service error.
	 * 
	 * @return The web service exception with the specific error code.
	 */
	private static KernelManagementWSFault generateErrorMessageAndLog(String errorDescription,
			ErrorCodes errorCode) {
		return generateErrorMessageAndLog(errorDescription, null, errorCode);
	}

	/**
	 * Returns the monitoring data collected by the SSMS during the given time period.<br>
	 * See SSMS administration GUI, view "Monitoring" for details of the returned data. 
	 * 
	 * @param monitoringParam
	 *        A {@link MonitoringParam} object, containing all parameters needed to return the monitoring results.
	 *        For example you can specify the time period (from - to) of the monitoring results to be returned.
	 * 
	 * @return A {@link MonitoringResult} object, monitoring result information.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is KERNEL_MONITORING_VIEW.<br>
	 *            {@link ErrorCodes#MISSING_PARAMETER} if the monitoringParam is null.<br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public MonitoringResult getMonitoring(@WebParam(name = "monitoringParam") MonitoringParam monitoringParam)
			throws KernelManagementWSFault {
		
		logger.info(
				"getMonitoring: monitoringParam:" + (monitoringParam != null ? monitoringParam.toString() : "<null>"));
		
		hasPermission(KernelPermissions.KERNEL_MONITORING_VIEW, "getMonitoring");
		
		if (monitoringParam == null) {
			throw generateErrorMessageAndLog("getMonitoring: monitoringParam must not be null.", ErrorCodes.MISSING_PARAMETER);
		}
		
		MonitoringResult monitoringResult = new MonitoringResult();
		int rowLimit = monitoringParam.getRowLimit();
		if (rowLimit == 0) {
			rowLimit = kernelSettings.getTableMaximumLength();
		}
		rowLimit = Math.min (kernelSettings.getTableMaximumLength(), rowLimit);
		monitoringParam.setRowLimit(rowLimit + 1);
		
		try {
			List<KernelMonitoring> kernelMonitorings = monitorLogic.getKernelMonitoring(monitoringParam);
						
			if (kernelMonitorings.size() > rowLimit) {
				kernelMonitorings.remove(kernelMonitorings.size()-1); // remove the last one
				monitoringResult.setMoreDateAvailable(true);
			}
			monitoringResult.setMotoringDTOs(convertMonitoringRecords(kernelMonitorings));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot retrieve monitoring records", e, ErrorCodes.GENERAL_ERROR);
		}
		
		logger.info("getMonitoring returned list with size=" + monitoringResult.getMotoringDTOs().size());
		return monitoringResult;
	}

	/**
	 * @param kernelMonitorings
	 * @return
	 */
	private List<MonitoringDto> convertMonitoringRecords(List<KernelMonitoring> kernelMonitorings) {

		if (kernelMonitorings == null) {
			return Collections.emptyList();
		}

		List<MonitoringDto> monitoringDtos = new ArrayList<MonitoringDto>(kernelMonitorings.size());
		for (KernelMonitoring kernelMonitoring : kernelMonitorings) {
			monitoringDtos.add(new MonitoringDto(kernelMonitoring.getTimestamp(), kernelMonitoring.getData()));
		}
		return monitoringDtos;
	}

	/**
	 * Returns entries of the SSMS auditing.<br>
	 * You can filter the returned results by specifying a {@link KernelAuditingFilter}.
	 * 
	 * @param auditingFilter
	 *            A {@link KernelAuditingFilter} object to filter the returned results. This filter must not be null.
	 *
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *                   field - field name by which the result will be sorted. If it does not specified and
	 *                   	rangeInput is pointed the default value is "id".
	 *                   	Allowed fields: auditOperatorRoleId, auditSubject, auditDetails, auditOperatorName, auditAction <br>
	 *                   ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about order.
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *
	 * @return A list of {@link KernelAuditingInfo} entries.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *         	  {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is KERNEL_AUDITING_VIEW.<br>
	 *            {@link ErrorCodes#MISSING_PARAMETER} if the auditingFilter is null, or if the both dates KernelAuditingFilter.from and KernelAuditingFilter.to are null<br>
	 *            {@link ErrorCodes#PARAMETER_INVALID} if date KernelAuditingFilter.to is before date KernelAuditingFilter.from<br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public KernelAuditingInfo getAuditingItems(
			@WebParam(name = "kernelAuditingFilter") KernelAuditingFilter auditingFilter,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination )
					throws KernelManagementWSFault {

		logger.info("getAuditingItems: auditingFilter={} and order={}",
				auditingFilter != null ? auditingFilter.toString() : "<null>", orderInput);

		hasPermission(KernelPermissions.KERNEL_AUDITING_VIEW, "getAuditingItems");

		if (auditingFilter == null) {
			String message = "auditingFilter must not be null.";
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.MISSING_PARAMETER, message);
		}
		if(auditingFilter.getFrom() == null && auditingFilter.getTo() == null ) {
			String message = "auditingFilter: either 'from date' or 'to date' (or both) must be set.";
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.MISSING_PARAMETER, message);	
		}

		validateOrderInput(orderInput, allowedAuditingSortColumns);

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(orderInput !=null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedAuditingSortColumns.get(orderInput.getField());
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		try {
			KernelAuditingInfo result = kernelAuditingWSLogicWrapper.getKernelAuditingItems(auditingFilter, jpaSortingColumnInfo);
			logger.info("getAuditingItems returned list with size={}", result.getAuditingInfoItems().size());
			if (pagination != null) {
				pagination.value = new Pagination();
				pagination.value.setMoreExist(result.isMoreResultsAvailable());
				if (orderInput != null) {
					pagination.value.setOrder(new OrderResult(orderInput));
				}
			}
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get reporting items.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Delete an operator certificate from the database.
	 * 
	 * @param issuerDn
	 * 			The issuerDn of the operator certificate.
	 * @param certSN
	 * 			The serial number of the operator certificate.
	 * 
	 * @return <code>true</code> if the operator certificate has been successfully removed.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_OPERATOR_MANAGE. <br>
	 *  	{@link ErrorCodes#MISSING_PARAMETER} 				if the issuerDn is null or empty. <br>
	 *  														if the certSN is null. <br>
	 *  	{@link ErrorCodes#FAILED_OPERATOR_FOUND} 			if the operator certificate does not exist. <br>
	 *  	{@link ErrorCodes#PARAMETER_INVALID}				if the operator tries to delete his own certificate. <br>
	 *  	{@link ErrorCodes#FAILED_OPERATOR_REMOVE} 			if the operator certificate couldn't be removed. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurs. <br>
	 */
	@WebMethod
	public boolean deleteOperator(@WebParam(name = "issuerDn") @XmlElement(required = true) String issuerDn,
			@WebParam(name = "certSN") @XmlElement(required = true) BigInteger certSN) throws KernelManagementWSFault {

		logger.info("deleteOperator: issuerDn={}; certSN={}", issuerDn, certSN);

		hasPermission(KernelPermissions.SSMS_OPERATOR_MANAGE, "deleteOperator");

		validateOperator(issuerDn, certSN);

		// An invalid issuerDn should throw a meaningful error code.
		// For backward compatibility we continue to throw error code FAILED_OPERATOR_FOUND.
		X500Principal x500Principal;
		try {
			x500Principal = new X500Principal(issuerDn);
		} catch (IllegalArgumentException e) {
			throw generateErrorMessageAndLog("Operator not found.", ErrorCodes.FAILED_OPERATOR_FOUND);
		}

		try {
			roleCertificateManager.removeCertificate(x500Principal, certSN);
			logger.info("deleteOperator succeeded for issuerDn={}; certSN={}", issuerDn, certSN);
			return true;
		} catch (RoleCertificateLogicException e) {
			switch (e.getErrorCode()) {
			case CERTIFICATE_NOT_FOUND:
				throw generateErrorMessageAndLog("Operator not found.", ErrorCodes.FAILED_OPERATOR_FOUND);
			case IS_USER_CERTIFICATE:
				throw generateErrorMessageAndLog("Operator cannot delete his own certificate.",
						ErrorCodes.PARAMETER_INVALID);
			default:
				throw generateErrorMessageAndLog("Error, failed to delete operator.", e, ErrorCodes.GENERAL_ERROR);
			}
		} catch (PersistenceException | IllegalArgumentException e) {
			throw generateErrorMessageAndLog("Error, failed to delete operator.", e, ErrorCodes.FAILED_OPERATOR_REMOVE);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, failed to delete operator.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Add an operator certificate to the database.
	 * 
	 * @param operator
	 * 			An {@link KernelOperator} object that contains the parameters required for operator certificate creation.
	 *  
	 * @return <code>true</code> if the operator certificate has been successfully added.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_OPERATOR_MANAGE. <br>
	 *  	{@link ErrorCodes#MISSING_PARAMETER} 				if the operator object is null. <br>
	 *  	{@link ErrorCodes#INVALID_EMAIL}					if operator's email is null or empty. <br>
	 *  	{@link ErrorCodes#INVALID_PASS_PHRASE}				if operator's password is null or empty. <br>
	 *  	{@link ErrorCodes#INVALID_COMMON_NAME}				if operator's name is null or empty. <br>
	 *  	{@link ErrorCodes#INVALID_CA_KEY_STORE}				if operator's signerKeyPass is null or empty and SSMS CA password is not stored in database. <br>
	 *  	{@link ErrorCodes#INVALID_ROLE_ID_OR_ROLE_NAME} 	if neither the operator's roleName nor roleId matches an existing role. <br>
	 *  	{@link ErrorCodes#ADD_OPERATOR_FAILED} 				if the creation of the operator certificate failed. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurs. <br>
	 */
	@WebMethod
	public boolean addOperator(@WebParam(name = "operator") @XmlElement(required = true) KernelOperator operator)
			throws KernelManagementWSFault {

		logger.info("addOperator: operator={}", operator != null ? operator.toString() : "<null>");

		hasPermission(KernelPermissions.SSMS_OPERATOR_MANAGE, "addOperator");

		if (operator == null) {
			throw generateErrorMessageAndLog("operator must not be null.", ErrorCodes.MISSING_PARAMETER);
		}

		String caPassPhrase = kernelConfigLogic.getSsmsCaPassPhrase();
		if (caPassPhrase != null) {
			logger.info("addOperator: use the SignerKeyPass from database");
			operator.setSignerKeyPass(caPassPhrase);
		}
		validateOperator(operator);

		CertificateDataObject cerDataObject = new CertificateDataObject();
		cerDataObject.setCn(operator.getName());
		cerDataObject.setEmail(operator.getEmail());
		cerDataObject.setKeyPass(operator.getKeyPass());
		cerDataObject.setRoleId(getRoleIdForCurrentTenant(operator.getRoleName(), operator.getRoleId()));
		cerDataObject.setName(operator.getName());
		cerDataObject.setSignerKeyPass(operator.getSignerKeyPass());

		try {
			roleCertificateManager.addCertificate(cerDataObject);
			logger.info("Operator was successfully added.");
		} catch (RoleCertificateLogicException e) {
			throw generateErrorMessageAndLog("Error, creating operator failed: " + e.getMessage(), e,
					ErrorCodes.ADD_OPERATOR_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, creating operator failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;

	}

	/**
	 * Changes the role, password and email of an operator certificate referenced by issuerDN and serial number.
	 * 
	 * @param operator
	 * 			An {@link EditOperatorParam} object that contains the parameters that identify an operator (issuerDN and serial number) 
	 * 			and the operator parameters that can be customized (role, password and email).
	 *
	 * @return <code>true</code> if the method was processed without any exception.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 		if the permission is denied. Required role permission is SSMS_OPERATOR_MANAGE. <br>
	 *  	{@link ErrorCodes#MISSING_PARAMETER} 		if the operator object is null or its attributes are missing or invalid. <br>
	 *  	{@link ErrorCodes#PARAMETER_INVALID} 		if an operator attempts to change its own role or the new role does not exist or the old operator password is wrong. <br>
	 *  	{@link ErrorCodes#FAILED_OPERATOR_FOUND}	if the operator certificate does not exist. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 			if an internal error occurs.
	 */
	@WebMethod
	public boolean editOperator(@WebParam(name = "operator") @XmlElement(required = true) EditOperatorParam operator)
			throws KernelManagementWSFault {

		hasPermission(KernelPermissions.SSMS_OPERATOR_MANAGE, "editOperator");

		try {
			// Note: method 'checkAndSetOperatorParameters(operator)' will not validate the existence of the given role, if the roleId was given as int value.
			checkAndSetOperatorParameters(operator);

			logger.info("editOperator [issuerDN=" + operator.getIssuerDn() + "; serialNumber=" + operator.getCertSN()
				+ "; roleId=" + (operator.getRoleId() == null ? "<null>" : operator.getRoleId())
				+ "; email=" + (operator.getEmail() == null ? "<null>" : operator.getEmail()) + "]");

			KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(Integer.valueOf(operator.getRoleId()));
			if (kernelRole == null) {
				throw generateErrorMessageAndLog("Role information not found.", ErrorCodes.PARAMETER_INVALID);
			}

			X500Principal x500Principal = new X500Principal(operator.getIssuerDn());
			boolean certChanged = roleCertificateManager.changeCertificateRoleAndPassword(x500Principal,
					operator.getCertSN(), kernelRole, operator.getOldPassword(), operator.getNewPassword(),
					operator.getEmail());

			logger.info("Operator was " + (certChanged == true ? "changed." : "not changed."));
		} catch (RoleCertificateLogicException e) {
			switch (e.getErrorCode()) {
			case CERTIFICATE_NOT_FOUND:
				throw generateErrorMessageAndLog("operator certificate does not exist.",
						ErrorCodes.FAILED_OPERATOR_FOUND);
			case WRONG_PASSWORD:
				throw generateErrorMessageAndLog(e.getMessage(), ErrorCodes.PARAMETER_INVALID);
			default:
				throw generateErrorMessageAndLog("Failed to edit operator.", e, ErrorCodes.GENERAL_ERROR);
			}
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog("Failed to edit operator.", e, ErrorCodes.GENERAL_ERROR);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Failed to edit operator.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Lock an operator certificate.
	 *
	 * @param issuerDN
	 * 			The issuer DN of the operator certificate.
	 * @param certSN
	 * 			The serial number of the operator certificate.
	 * 
	 * @return <code>true</code> if the operator was successfully locked.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_OPERATOR_MANAGE. <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 				if issuerDN is null or empty or the serial number is null. <br>
	 * 		{@link ErrorCodes#FAILED_OPERATOR_ALREADY_LOCKED}	if the operator certificate is already locked. <br>
	 *  	{@link ErrorCodes#FAILED_OPERATOR_FOUND} 			if the operator certificate does not exist. <br>
	 *  	{@link ErrorCodes#PARAMETER_INVALID}				if the operator tries to lock his own certificate. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurs.
	 */
	@WebMethod
	public boolean lockOperator(@WebParam(name = "issuerDn") @XmlElement(required = true) String issuerDN,
			@WebParam(name = "certSN") @XmlElement(required = true) BigInteger certSN) throws KernelManagementWSFault {

		hasPermission(KernelPermissions.SSMS_OPERATOR_MANAGE, "lockOperator");

		validateOperator(issuerDN, certSN);

		logger.info("lockOperator [issuerDN=" + issuerDN + "; serialNumber=" + certSN + "]");

		try {
			KernelX509Certificate currentRoleCertificate = roleCertificateManager.getOperatorCertificate(issuerDN,
					certSN);

			if (currentRoleCertificate.getBlocked()) {
				throw generateErrorMessageAndLog(
						"Operator certificate [issuerDn=" + issuerDN + "; certSN="
								+ currentRoleCertificate.getId().getCertSN() + "] is already locked",
						ErrorCodes.FAILED_OPERATOR_ALREADY_LOCKED);
			}

			X500Principal x500Principal = new X500Principal(issuerDN);
			roleCertificateManager.changeCertificateBlocked(x500Principal, certSN, true);

			logger.info("Operator was locked.");

		} catch (RoleCertificateLogicException e) {
			switch (e.getErrorCode()) {
			case CERTIFICATE_NOT_FOUND:
				throw generateErrorMessageAndLog("operator certificate does not exist.",
						ErrorCodes.FAILED_OPERATOR_FOUND);
			case IS_USER_CERTIFICATE:
				throw generateErrorMessageAndLog("operator cannot lock his own certificate.",
						ErrorCodes.PARAMETER_INVALID);
			default:
				throw generateErrorMessageAndLog("Failed to lock operator.", e, ErrorCodes.GENERAL_ERROR);
			}
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Failed to lock operator.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Unlock an operator certificate.
	 *
	 * @param issuerDN
	 * 			The issuer DN of the operator certificate.
	 * @param certSN
	 * 			The serial number of the operator certificate.
	 * 
	 * @return <code>true</code> if the operator was successfully unlocked.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_OPERATOR_MANAGE. <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 				if issuerDN is null or empty or the serial number is null. <br>
	 * 		{@link ErrorCodes#FAILED_OPERATOR_ALREADY_UNLOCKED}	if the operator certificate is already unlocked. <br>
	 * 		{@link ErrorCodes#FAILED_OPERATOR_FOUND} 			if the operator certificate does not exist. <br>
	 *		{@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurs.
	 */
	@WebMethod
	public boolean unLockOperator(@WebParam(name = "issuerDn") @XmlElement(required = true) String issuerDN,
			@WebParam(name = "certSN") @XmlElement(required = true) BigInteger certSN) throws KernelManagementWSFault {

		hasPermission(KernelPermissions.SSMS_OPERATOR_MANAGE, "unLockOperator");

		validateOperator(issuerDN, certSN);

		logger.info("unLockOperator [issuerDN=" + issuerDN + "; serialNumber=" + certSN + "]");

		try {
			KernelX509Certificate currentRoleCertificate = roleCertificateManager.getOperatorCertificate(issuerDN,
					certSN);

			if (currentRoleCertificate.getBlocked() == false) {
				throw generateErrorMessageAndLog(
						"Operator certificate [issuerDn=" + issuerDN + "; certSN="
								+ currentRoleCertificate.getId().getCertSN() + "] is already unlocked",
						ErrorCodes.FAILED_OPERATOR_ALREADY_UNLOCKED);
			}

			X500Principal x500Principal = new X500Principal(issuerDN);
			roleCertificateManager.changeCertificateBlocked(x500Principal, certSN, false);

			logger.info("Operator was unlocked.");

		} catch (RoleCertificateLogicException e) {
			switch (e.getErrorCode()) {
			case CERTIFICATE_NOT_FOUND:
				throw generateErrorMessageAndLog("operator certificate does not exist.",
						ErrorCodes.FAILED_OPERATOR_FOUND);
			default:
				throw generateErrorMessageAndLog("Failed to unlock operator.", e, ErrorCodes.GENERAL_ERROR);
			}
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Failed to unlock operator.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Returns list of kernelRole based on the filter provided.<br>
	 *
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *           from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *           limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *           field - field name by which the result will be sorted. If it does not specified and
	 *           		rangeInput is pointed the default value is "role". Accepted values: "role", "systemRole", "active", "accessToAllUsers".
	 *                  If rangeInput and orderInput are not
	 *                  specified the result list will not be sorted. <br>
	 *                  ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data available in DB after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 * @return
	 * 		A list of {@link KernelRoleDto} entries containing KernelRoles information.
	 *
	 * @throws KernelManagementWSFault
	 *  <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is SSMS_ROLE_VIEW.<br>
	 * 		{@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public List<KernelRoleDto> getRoles(
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination
			) throws KernelManagementWSFault {

		logger.info("getRoles with range={} and order={}", rangeInput, orderInput);

		hasPermission(KernelPermissions.SSMS_ROLE_VIEW, "getRoles");

		try {
			RangeParams rangeParams = createRangeParams(rangeInput);

			JPASortingColumnInfo jpaSortingColumnInfo = validateAndGetOrder(orderInput, allowedRoleSortColumns);

			FilterCollection<InternalSearchFilter> roleFilter = new FilterCollection<InternalSearchFilter>(
					LogicalOperators.OR);
			RangeResponse<KernelRole> rolesRangeResponse = kernelRoleLogic.getRoleList(roleFilter , true, rangeParams, jpaSortingColumnInfo);

			List<KernelRoleDto> result = null;
			if(rolesRangeResponse.getValues()!=null) {
				result = rolesRangeResponse.getValues().stream()
					.map(role -> new KernelRoleDto(role.getRole(),role.isActive(),role.isSystemRole(),role.isAccessToAllUsers()))
					.collect(Collectors.toList());
			}
			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, rolesRangeResponse);
			logger.info("getRoles returned " + (result != null ? "list with size=" + result.size() : "<null>"));
			return result;
		} catch (KernelManagementWSFault e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.GENERAL_ERROR);
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error,Could not get roles", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns a list of operators based on the provided filter.<br>
	 * By using filter, you can limit results and get operators whose last login date is before a specific date.
	 * 
	 * @param operatorFilter
	 * 		An {@link OperatorFilter} object to filter the returned results. The filter is optional, and so can be null.<br>
	 * 		Detailed information about possible filter values can be found in {@link OperatorFilter}.
	 * 
	 * @param orderInput - OrderInput object with information about sorting field name and sorting mode. This parameter can be null. <br>
	 *                   field - field name by which the result will be sorted. If it is not specified,
	 *                   the default is the "roleId" of the underlying operator certificate. Allowed fields: roleId, subjectDN, role, certSN. <br>
	 *                   ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order. This parameter can be null.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from OperatorFilter.offset value <br>
	 *                   limit - number of requested values. Copied from OperatorFilter.fetchLimit value <br>
	 *                   moreExist - flag, true - if more data are available in database after current range <br>
	 *          order is an object with information about sorting field name and sorting mode. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling if the sorting of the records is in ascending order.<br>
	 * @return
	 * 		A list of {@link OperatorDto} entries containing operator information. The result can be empty.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. Required role permission is SSMS_OPERATOR_VIEW.<br>
	 *      {@link ErrorCodes#INVALID_ORDER} 		if the OrderInput.field is null, empty, whitespace or invalid.<br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public List<OperatorDto> getOperators(
			@WebParam(name = "operatorFilter") OperatorFilter operatorFilter,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelManagementWSFault {

		logger.info("getOperators: operatorFilter={} and order={}",	operatorFilter, orderInput);

		hasPermission(KernelPermissions.SSMS_OPERATOR_VIEW, "getOperators");
		
		if (operatorFilter == null) {
			operatorFilter = new OperatorFilter();
		}
		RangeParams rangeParams = new RangeParams(operatorFilter.getOffset(), operatorFilter.getFetchLimit());

		validateOrderInput(orderInput, allowedOperatorSortColumns);

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if (orderInput != null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedOperatorSortColumns.get(orderInput.getField());
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		try {
			RangeResponse<KernelX509Certificate> certificateResponse = roleCertificateManager
					.getCertificateEntriesByProfileAndLastUsedBefore(CertificateProfiles.X509_SSL_CLIENT,
					operatorFilter.getLastLoginBefore(), rangeParams, jpaSortingColumnInfo);

			List<OperatorDto> result = convertCertificateEntitiesToOperatorList(certificateResponse.getValues());
			
			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, certificateResponse);

			logger.info("getOperators returned list with size={}", result.size());
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get operator list.", e, ErrorCodes.GENERAL_ERROR);
		}
	}
	
	private List<OperatorDto> convertCertificateEntitiesToOperatorList(List<KernelX509Certificate> certificates) {
		List<OperatorDto> opList = new ArrayList<>();

		if (certificates == null) {
			return opList;
		}

		for(KernelX509Certificate cert: certificates) {
			OperatorDto operatorDto = new OperatorDto();

			operatorDto.setName(cert.getName());
			operatorDto.setRole(cert.getRole().getRole());
			operatorDto.setState(cert.getState());
			operatorDto.setNotBefore(cert.getNotBefore());
			operatorDto.setNotAfter(cert.getNotAfter());
			operatorDto.setSubjectDN(cert.getSubjectDN());
			operatorDto.setIssuerDN(cert.getId().getIssuerDN());
			operatorDto.setCertSN(cert.getId().getCertSN());
			operatorDto.setLastLogin(cert.getLastUsed());
			operatorDto.setFailedLogins(cert.getFailedLogins());

			opList.add(operatorDto);
		}

		return opList;
	}

	/**
	 * Returns an XML byte array containing information about SSMS role permissions.
	 * This information includes all existing permissions and an indication of which role each permission is assigned to.
	 * <br>format of the xml-data:
	 * <pre>
	 * &lt;rolePermissions&gt;
	 *    &lt;rolePermission&gt;
	 *        &lt;permission&gt;SSMS_AUTO_GROUPING&lt;/permission&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;false&lt;/assigned&gt;
	 *            &lt;role&gt;HELPDESK&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;true&lt;/assigned&gt;
	 *            &lt;role&gt;SUPER_ADMIN&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;false&lt;/assigned&gt;
	 *            &lt;role&gt;REVIEWER&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;true&lt;/assigned&gt;
 	 *           &lt;role&gt;ADMIN&lt;/role&gt;
	 *        &lt;/role&gt;
	 *    &lt;/rolePermission&gt;
	 *    &lt;rolePermission&gt;
	 *        &lt;permission&gt;SSMS_SYSTEMINFO&lt;/permission&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;false&lt;/assigned&gt;
 	 *           &lt;role&gt;HELPDESK&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;true&lt;/assigned&gt;
	 *            &lt;role&gt;SUPER_ADMIN&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;false&lt;/assigned&gt;
	 *            &lt;role&gt;REVIEWER&lt;/role&gt;
	 *        &lt;/role&gt;
	 *        &lt;role&gt;
	 *            &lt;assigned&gt;true&lt;/assigned&gt;
	 *            &lt;role&gt;ADMIN&lt;/role&gt;
	 *        &lt;/role&gt;
	 *    &lt;/rolePermission&gt;
	 * &lt;/rolePermissions&gt;
	 * </pre>
	 * 
	 * Note: Each SSMS GUI / MGT SOAP action can only be performed by an SSMS operator with sufficient permissions.
	 * Therefore each SSMS operator is assigned to a role (e.g. SUPER_ADMIN) and for each role there is a set of allowed permissions. <br>
	 * 
	 * @return A byte array, containing information about SSMS role permissions in XML format.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_VIEW. <br>
	 * 		{@link ErrorCodes#ROLE_PERMISSION_EXPORT_FAILED}		if the creation of role permission XML data failed. <br>
	 * 		{@link ErrorCodes#GENERAL_ERROR}						if an internal error occurs.
	 */
	@WebMethod
	public byte[] exportRolePermissions() throws KernelManagementWSFault {
		logger.info("exportRolePermissions");

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_VIEW, "exportRolePermissions");
		
		try {
			byte[] exportData = rolePermissionLogic.createExportData().getBytes(StandardCharsets.UTF_8);
			logger.info("exportRolePermissions returns " + exportData.length + " bytes");
			return exportData;
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog("Error, creating role permission XML data failed.", e, ErrorCodes.ROLE_PERMISSION_EXPORT_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, creating role permission XML data failed.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Add the given SSMS permission, for SSMS GUI / MGT SOAP access, to the given operator role. <br>
	 * 
	 * Note: Each SSMS GUI / MGT SOAP action can only be performed by an SSMS operator with sufficient permissions.
	 * Therefore each SSMS operator is assigned to a role (e.g. SUPER_ADMIN) and for each role there is a set of allowed permissions. <br>
	 *
	 * <br> ATTENTION: Below permissions are changed or divided to sub-role permissions so they are deprecated and will be removed in coming releases:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW </li>
	 * </ul>
	 *
	 * <br> Please use new role permissions instead of deprecated ones:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW --> KERNEL_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW --> Each module has its own advanced settings permissions (KERNEL_ADVANCED_SETTINGS_VIEW,
	 * 	ASM_ADVANCED_SETTINGS_VIEW, PAM_ADVANCED_SETTINGS_VIEW, SECOVID_ADVANCED_SETTINGS_VIEW, SOM_ADVANCED_SETTINGS_VIEW). </li>
	 * </ul>
	 * 
	 * @param permission
	 * 			The name of the permission to be added (e.g. ASM_APP_BUNDLE, ASM_APP_VERSIONS_MANAGE).
	 *
	 * @param roleName
	 * 			The name of the operator role (e.g. SUPER_ADMIN, ADMIN, HELPDESK and REVIEWER).
	 *
	 * @return <code>true</code> if the permission was successfully added to the given operator role.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 				{@link ErrorCodes#PERMISSION_DENIED} 			if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_MANAGE. <br>
	 * 				{@link ErrorCodes#PARAMETER_INVALID} 			if permission or roleName is null or empty. <br>
	 * 													 			if permission does not exist. <br>
	 * 															 	if role does not exist. <br>
	 * 				{@link ErrorCodes#ROLE_PERMISSION_ADD_FAILED	if role is not active. <br>
	 * 																if the permission is already assigned to role. <br>
	 * 																if the permission could't be added. <br>
	 * 				{@link ErrorCodes#GENERAL_ERROR} 				if an internal error occurs.
	 */
	@WebMethod
	public boolean addRolePermissions(@WebParam(name = "permission") @XmlElement(required = true) String permission,
			@WebParam(name = "roleName") @XmlElement(required = true) String roleName) throws KernelManagementWSFault {
		logger.info("addRolePermissions [permission=" + permission + "; roleName=" + roleName + "]");

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "addRolePermissions");

		if (permission == null || permission.isEmpty()) {
			throw generateErrorMessageAndLog("Error, permission must not be null or empty.",
					ErrorCodes.PARAMETER_INVALID);
		}

		if (roleName == null || roleName.isEmpty()) {
			throw generateErrorMessageAndLog("Error, role must not be null or empty.", ErrorCodes.PARAMETER_INVALID);
		}

		HashMap<String, List<String>> deprecatedPermissionMap = new HashMap<>();
		List<String> advancedSettingsPermissions = Arrays.asList(KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS, S_SOM_ADVANCED_SETTINGS);

		deprecatedPermissionMap.put(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW, advancedSettingsPermissions);
		deprecatedPermissionMap.put(KernelPermissions.S_SSMS_USER_VIEW, Arrays.asList(KernelPermissions.S_KERNEL_USER_VIEW));
		try {
			if (isPermissionValid(permission) == false && deprecatedPermissionMap.containsKey(permission) == false) {
				throw generateErrorMessageAndLog("Error, permission hasn't matched any current permission information",
						ErrorCodes.PARAMETER_INVALID);
			}
			int roleId = getRoleTypeNumber(roleName);
			logger.info("roleName=" + roleName + " is resolved to roleId=" + roleId);
			if (roleId <= 0) {
				throw generateErrorMessageAndLog("Error, roleName hasn't matched any role number",
						ErrorCodes.PARAMETER_INVALID);
			}

			List<KernelRolePermissionPK> kernelRolePermissionPKs = new ArrayList<>();
			if (permission.equals(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW)) {
				for (String changedPermission : advancedSettingsPermissions) {
					kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, changedPermission));
				}
			} else if (permission.equals(KernelPermissions.S_SSMS_USER_VIEW)) {
				kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, KernelPermissions.S_KERNEL_USER_VIEW));
			} else {
				kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, permission));
			}

			Set<Integer> addRolePermission = rolePermissionLogic.addRolePermissions(kernelRolePermissionPKs);
			logger.info("addRolePermissions added new permission to roleId " + addRolePermission);
			rolePermissionLogic.triggerRolePermissionUpdate(Collections.singletonList(roleId));
			return true;
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog("Error, failed to add role permission.", e,
					ErrorCodes.ROLE_PERMISSION_ADD_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, failed to add role permission.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Delete the given SSMS permission, for SSMS GUI / MGT SOAP access, for the given operator role. <br>
	 *
	 * Note: Each SSMS GUI / MGT SOAP action can only be performed by an SSMS operator with sufficient permissions.
	 * Therefore each SSMS operator is assigned to a role (e.g. SUPER_ADMIN) and for each role there is a set of allowed permissions. <br>
	 * 
	 * <br> ATTENTION: Below permissions are changed or divided to sub-role permissions so they are deprecated and will be removed in coming releases:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW </li>
	 * </ul>
	 *
	 * <br> Please use new role permissions instead of deprecated ones:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW --> KERNEL_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW --> Each module has its own advanced settings permissions (KERNEL_ADVANCED_SETTINGS_VIEW,
	 * 	ASM_ADVANCED_SETTINGS_VIEW, PAM_ADVANCED_SETTINGS_VIEW, SECOVID_ADVANCED_SETTINGS_VIEW, SOM_ADVANCED_SETTINGS_VIEW). </li>
	 * </ul>
	 * 
	 * @param permission
	 * 			The name of the permission to be deleted (e.g. ASM_APP_BUNDLE, ASM_APP_VERSIONS_MANAGE).
	 *
	 * @param roleName
	 * 			The name of the operator role (e.g. SUPER_ADMIN, ADMIN, HELPDESK and REVIEWER).
	 *
	 * @return <code>true</code> if the permission was successfully deleted for the given operator role.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 				{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_MANAGE. <br>
	 * 				{@link ErrorCodes#PARAMETER_INVALID} 				if permission or roleName is null or empty. <br>
	 * 													 				if permission does not exist. <br>
	 * 															 		if role does not exist. <br>
	 * 				{@link ErrorCodes#ROLE_PERMISSION_DELETE_FAILED}	if the permission could't be removed. <br>
	 * 				{@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurs.
	 */
	@WebMethod
	public boolean deleteRolePermissions(@WebParam(name = "permission") @XmlElement(required = true) String permission,
			@WebParam(name = "roleName") @XmlElement(required = true) String roleName) throws KernelManagementWSFault {
		logger.info("deleteRolePermissions [permission=" + permission + "; roleName=" + roleName + "]");

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "deleteRolePermissions");

		if (permission == null || permission.isEmpty()) {
			throw generateErrorMessageAndLog("Error, permission must not be null or empty.",
					ErrorCodes.PARAMETER_INVALID);
		}

		if (roleName == null || roleName.isEmpty()) {
			throw generateErrorMessageAndLog("Error, role must not be null or empty.", ErrorCodes.PARAMETER_INVALID);
		}

		HashMap<String, List<String>> deprecatedPermissionMap = new HashMap<>();
		List<String> advanceSettingsPermissions = Arrays.asList(KernelPermissions.S_KERNEL_ADVANCED_SETTINGS_VIEW,
				S_ASM_ADVANCED_SETTINGS, S_PAM_ADVANCED_SETTINGS, S_SECOVID_ADVANCED_SETTINGS, S_SOM_ADVANCED_SETTINGS);

		deprecatedPermissionMap.put(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW, advanceSettingsPermissions);
		deprecatedPermissionMap.put(KernelPermissions.S_SSMS_USER_VIEW,	Arrays.asList(KernelPermissions.S_KERNEL_USER_VIEW));
		try {
			if (isPermissionValid(permission) == false && deprecatedPermissionMap.containsKey(permission) == false) {
				throw generateErrorMessageAndLog("Error, permission hasn't matched any current permission information",
						ErrorCodes.PARAMETER_INVALID);
			}
			int roleId = getRoleTypeNumber(roleName);
			logger.info("roleName=" + roleName + " is resolved to roleId=" + roleId);
			if (roleId <= 0) {
				throw generateErrorMessageAndLog("Error, roleName hasn't matched any role number",
						ErrorCodes.PARAMETER_INVALID);
			}

			List<KernelRolePermissionPK> kernelRolePermissionPKs = new ArrayList<>();
			if (permission.equals(KernelPermissions.S_SSMS_ADVANCED_SETTINGS_VIEW)) {
				for (String changedPermission : advanceSettingsPermissions) {
					kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, changedPermission));
				}
			} else if (permission.equals(KernelPermissions.S_SSMS_USER_VIEW)) {
				kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, KernelPermissions.S_KERNEL_USER_VIEW));
			} else {
				kernelRolePermissionPKs.add(new KernelRolePermissionPK(roleId, permission));
			}

			List<KernelRolePermission> kernelRolePermissions = new ArrayList<>();
			for (KernelRolePermissionPK pk : kernelRolePermissionPKs) {
				kernelRolePermissions.add(new KernelRolePermission(pk));
			}

			rolePermissionLogic.removePermissions(kernelRolePermissions);
			logger.info("deleteRolePermissions successful");
			return true;
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog("Error, failed to delete role permission.", e,
					ErrorCodes.ROLE_PERMISSION_DELETE_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, failed to delete role permission.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Imports role permissions from an XML byte array. This array must contain information about the SSMS role permissions to be customized. <br>
	 * New role permissions can be added to the database (add permissions to a role; assigned must be true). <br>
	 * Existing role permissions can be removed (remove permissions from a role; assigned must be false). <br>
	 * format of the xml-data:
	 * <pre>
	 * &lt;rolePermissions&gt;
	 *     &lt;rolePermission&gt;
	 *         &lt;permission&gt;SSMS_GROUP_VIEW&lt;/permission&gt;
	 *         &lt;role&gt;
	 *              &lt;assigned&gt;false&lt;/assigned&gt;
     *              &lt;role&gt;REVIEWER&lt;/role&gt;
     *        &lt;/role&gt;
     *    &lt;/rolePermission&gt;
     *    &lt;rolePermission&gt;
     *        &lt;permission&gt;SSMS_LICENCE_UPLOAD&lt;/permission&gt;
     *        &lt;role&gt;
     *            &lt;assigned&gt;true&lt;/assigned&gt;
     *            &lt;role&gt;REVIEWER&lt;/role&gt;
     *        &lt;/role&gt;
     *    &lt;/rolePermission&gt;
	 * &lt;/rolePermissions&gt;
	 * </pre>
	 * 
	 * Note: Each SSMS GUI / MGT SOAP action can only be performed by an SSMS operator with sufficient permissions.
	 * Therefore each SSMS operator is assigned to a role (e.g. SUPER_ADMIN) and for each role there is a set of allowed permissions. <br>
	 * 
	 * <br> ATTENTION: Below permissions are changed or divided to sub-role permissions so they are deprecated and will be removed in coming releases:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW </li>
	 * </ul>
	 *
	 * <br> Please use new role permissions instead of deprecated ones:
	 * <ul>
	 * 	<li> SSMS_USER_VIEW --> KERNEL_USER_VIEW </li>
	 * 	<li> SSMS_ADVANCED_SETTINGS_VIEW --> Each module has its own advanced settings permissions (KERNEL_ADVANCED_SETTINGS_VIEW,
	 * 	ASM_ADVANCED_SETTINGS_VIEW, PAM_ADVANCED_SETTINGS_VIEW, SECOVID_ADVANCED_SETTINGS_VIEW, SOM_ADVANCED_SETTINGS_VIEW). </li>
	 * </ul>
	 * 
	 * @param rolePermissions
	 * 			A byte array, containing information about required SSMS role permissions in XML format.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_MANAGE. <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER}                if rolePermissions is null or empty. <br>
	 * 															if rolePermissions contains invalid permission (null or empty). <br>
	 * 		{@link ErrorCodes#FAILED_PARSING_DATA}				if the given XML data could not be parsed. <br>
	 * 		{@link ErrorCodes#ROLE_PERMISSION_IMPORT_FAILED}	if the role permissions couldn't be adjusted. <br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					if an internal error occurs.
	 *  
	 */
	@WebMethod
	public void importRolePermissions(
			@WebParam(name = "rolePermissions") @XmlElement(required = true) byte[] rolePermissions)
			throws KernelManagementWSFault {
		logger.info("importRolePermissions");

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "importRolePermissions");

		if (rolePermissions == null || rolePermissions.length == 0) {
			throw generateErrorMessageAndLog("rolePermissions must not be null or empty.",
					ErrorCodes.MISSING_PARAMETER);
		}

		try {
			rolePermissionLogic.importRolePermissions(rolePermissions);
			logger.info("importRolePermissions succeeded");
		} catch (RolePermissionLogicException e) {
			switch (e.getErrorCode()) {
			case FAILED_LOADING_FILE:
				throw generateErrorMessageAndLog("Error, parsing of role permission XML data failed.", e,
						ErrorCodes.FAILED_PARSING_DATA);
			case MISSING_PARAMETER:
				throw generateErrorMessageAndLog("Error, rolePermissions contains invalid permission (null or empty).",
						e, ErrorCodes.MISSING_PARAMETER);
			default:
				throw generateErrorMessageAndLog("Error, import of role permission XML data failed.", e,
						ErrorCodes.ROLE_PERMISSION_IMPORT_FAILED);
			}
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, import of role permission XML data failed.", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	private void validateOperator(KernelOperator operator) throws KernelManagementWSFault {

		if (ValidationUtils.checkNullOrEmpty(operator.getEmail())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_EMAIL, EMPTY_EMAIL_FIELD_MSG);
		}

		if (ValidationUtils.checkNullOrEmpty(operator.getKeyPass())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_PASS_PHRASE, EMPTY_KEYPASS_FIELD_MSG);
		}

		if (ValidationUtils.checkNullOrEmpty(operator.getName())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_COMMON_NAME, EMPTY_NAME_FIELD_MSG);
		}

		if (ValidationUtils.checkNullOrEmpty(operator.getSignerKeyPass())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_CA_KEY_STORE,
					"SignerKeyPass field could not be empty.");
		}
	}

	private void validateOperatorRequest(KernelOperatorRequest operatorReq) throws KernelManagementWSFault{

		if (ValidationUtils.checkNullOrEmpty(operatorReq.getEmail())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_EMAIL, EMPTY_EMAIL_FIELD_MSG);
		}

		if ( !operatorReq.getEmail().matches(LocaleUtils.EMAIL_PATTERN)) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_EMAIL, INVALID_EMAIL_FIELD_MSG);
		}

		if( ValidationUtils.checkNullOrEmpty(operatorReq.getKeyPass())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_PASS_PHRASE, EMPTY_KEYPASS_FIELD_MSG);
		}

		if (ValidationUtils.checkNullOrEmpty(operatorReq.getName())) {
			throw new KernelManagementWSFault(ErrorCodes.INVALID_COMMON_NAME, EMPTY_NAME_FIELD_MSG);
		}
	}

	private int getRoleIdForCurrentTenant(String roleName, Integer roleId) throws KernelManagementWSFault {
		// first check, roleName
		if (StringUtils.isNotBlank(roleName)) {
			List<KernelRole> roles = kernelRoleLogic.getKernelRolesByName(roleName);
			if (!roles.isEmpty() && roles.get(0) != null) {
				logger.debug(() -> String.format(
						"roleName is considered from provided input roleName:%s and roleId:%s.", roleName, roleId));
				return roles.get(0).getId();
			}
		}

		if (roleId != null && roleId > 0 && roleId < 5) {
			List<KernelRole> roles = kernelRoleLogic.getKernelRolesByName(RoleType.fromValue(roleId).getName());
			if (!roles.isEmpty() && roles.get(0) != null) {
				logger.debug(() -> String.format("roleId is considered from provided input roleName:%s and roleId:%s.",
						roleName, roleId));
				return roles.get(0).getId();
			}
		}

		throw new KernelManagementWSFault(ErrorCodes.INVALID_ROLE_ID_OR_ROLE_NAME,
				"Role not found for provided roleName or roleId. RoleId is optional and must be between 1 and 4.");
	}

	/**
	 * Add a new tenant and an according operator (with role SUPER_ADMIN) to the database.
	 *
	 * @param kernelTenantParam The {@link AddKernelTenantParam} object holds all required data for the new tenant.
	 *
	 * @return true, if the tenant has been successfully added.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_TENANT_MANAGE.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}				If the given TenantLoginId is invalid.<br>
	 * 		{@link ErrorCodes#TENANT_ALREADY_EXIST} 			If a tenant with the given TenantLoginId already exists.<br>
	 * 		{@link ErrorCodes#INVALID_EMAIL} 					If the given Email is invalid.<br>
	 * 		{@link ErrorCodes#INVALID_CONTACT_PHONE} 			If the given Phone is invalid.<br>
	 * 		{@link ErrorCodes#INVALID_PASS_PHRASE} 				If the given Passphrase is invalid.<br>
	 * 		{@link ErrorCodes#PASS_PHRASES_NOT_SAME} 			If the given ConfirmPassPhrase is different from the given Passphrase.<br>
	 * 		{@link ErrorCodes#INVALID_CA_KEY_STORE} 			If the given CA-Keystore Passphrase is invalid.<br>
	 * 		{@link ErrorCodes#INVALID_COMMON_NAME} 				If the given CommonName is invalid.<br>
	 * 		{@link ErrorCodes#INVALID_ORGANIZATION} 			If the given Organization is invalid.<br>
	 * 		{@link ErrorCodes#INVALID_COUNTRY_CODE}				If the given CountryCode is invalid.<br>
	 * 		{@link ErrorCodes#DEFAULT_TENANT_ALREADY_EXIST}		If the new tenant shall be set as the default tenant, but another tenant is already set as default tenant.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean addTenant(
			@WebParam(name = "tenant") @XmlElement(required = true) AddKernelTenantParam kernelTenantParam)
			throws KernelManagementWSFault {

		hasPermission(KernelPermissions.SSMS_TENANT_MANAGE, "addTenant");

		if (kernelTenantParam == null) {
			throw generateErrorMessageAndLog("AddKernelTenantParam must not be null.", ErrorCodes.GENERAL_ERROR);
		}

		logger.info("add tenant with " + kernelTenantParam.toString());

		try {
			KernelTenantOperator kernelTenantOperator = generateKernelTenantOperator(kernelTenantParam);

			UUID uuidSavedTenant = kernelTenantRoleHelper.addTenant(kernelTenantOperator);
			logger.info("Tenant={} added with id={}", kernelTenantOperator.getKernelTenant().getTenantId(),
					uuidSavedTenant);
		} catch (KernelTenantException e) {
			if (e.getErrorCode() != KernelTenantException.ErrorCode.GENERAL_ERROR) {
				throw generateErrorMessageAndLog(e.getMessage(), e, getError(e));
			}
			throw generateErrorMessageAndLog("Error, adding tenant failed.", e, ErrorCodes.GENERAL_ERROR);
		} catch (CACreationLogicException | KernelTenantCertificateException | RolePermissionLogicException |
				TextResourceLogicException | RuntimeException e) {
			throw generateErrorMessageAndLog("Error, adding tenant failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Update attributes of an existing tenant. <br>
	 * 
	 * ATTENTION: Activated apps, which belong to the tenant to be changed, must be reactivated when the tenantId gets changed!
	 *
	 * @param editKernelTenantParam The {@link EditKernelTenantParam} object holds the data for updating the tenant.
	 *
	 * @return <code>true</code>, if the tenant has been successfully updated.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					If the permission is denied. Required role permission is SSMS_TENANT_MANAGE. <br>
	 * 		{@link ErrorCodes#INVALID_NEW_TENANT_ID}				If newTenantLoginId exceeds maximum limit of 64 characters. <br>
	 * 																If newTenantLoginId contains invalid characters. <br>
	 * 		{@link ErrorCodes#TENANT_ALREADY_EXIST} 				If a tenant with newTenantLoginId already exists. <br>
	 * 		{@link ErrorCodes#NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT}	If an attempt is made to make an inactive tenant the default tenant. <br>
	 * 																If tenant is already selected for deactivation. <br>
	 * 		{@link ErrorCodes#INVALID_EMAIL} 						If contactEmail is null, empty or exceeds maximum limit of 32 characters. <br>
	 * 																If contactEmail does not match eMail format. <br>
	 * 		{@link ErrorCodes#INVALID_CONTACT_PHONE} 				If contactPhone is null, empty or exceeds maximum limit of 32 characters. <br>
	 * 																If contactPhone contains invalid characters. <br>
	 * 		{@link ErrorCodes#DEFAULT_TENANT_ALREADY_EXIST}			If the tenant shall be set as the default tenant, but another tenant is already set as default tenant. <br>
	 * 		{@link ErrorCodes#TENANT_NOT_FOUND}		 				If tenantLoginId is null, empty or cannot be found. <br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}						If an internal error occurs. <br>
	 */
	@WebMethod
	public boolean editTenant(
			@WebParam(name = "tenant") @XmlElement(required = true, nillable = false) EditKernelTenantParam editKernelTenantParam)
			throws KernelManagementWSFault {

		hasPermission(KernelPermissions.SSMS_TENANT_MANAGE, "editTenant");

		logger.info("editTenant: editKernelTenantParam={}", editKernelTenantParam);

		if (editKernelTenantParam == null) {
			throw generateErrorMessageAndLog("EditKernelTenantParam must not be null.", ErrorCodes.GENERAL_ERROR);
		}

		try {
			KernelTenantOperator kernelTenantOperator = generateKernelTenantOperator(editKernelTenantParam);
			UUID ksTenantId = kernelTenantLogic.updateTenant(kernelTenantOperator);
			if (StringUtils.isBlank(kernelTenantOperator.getNewTenantLoginId())) {
				logger.info(String.format("Tenant[%s] with id[%s] updated.",
						kernelTenantOperator.getKernelTenant().getTenantId(), ksTenantId));
			} else {
				logger.info(String.format("Tenant with id [%s] was renamed from [%s] to [%s].", ksTenantId,
						kernelTenantOperator.getKernelTenant().getTenantId(),
						kernelTenantOperator.getNewTenantLoginId()));
			}
			kernelCommunicationInterface.notifyChangedTenant(ksTenantId);
		} catch (KernelTenantException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, editing tenant failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * This operation is only available at master-tenant scope. When a master-tenant wants to deactivate a tenant, he calls this method.
	 * Then a Deactivation Request is sent to the specified tenant. When an operator of this tenant approves the requests, the tenant will get deactivated.
	 *
	 * @param subTenantId name of the tenant to deactivate.
	 *
	 * @return true, if deactivation request has been successfully sent to according tenant.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_TENANT_MANAGE.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}				If a tenant, which is already inactive, shall be deactivated or if a master-tenant tries to deactivate himself or
	 * 															a deactivation request is in progress.<br>
	 * 		{@link ErrorCodes#TENANT_NOT_FOUND}		 			If the specified tenant is null or empty or cannot be found.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ACCESS}		 	If a sub-tenant tries to deactivate other tenants. This is not allowed.<br> 
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean deactivateTenant(@WebParam(name = "subTenantId") @XmlElement(required = true) String subTenantId)
			throws KernelManagementWSFault {
		logger.info("deactivateTenant {}", subTenantId);

		hasPermission(KernelPermissions.SSMS_TENANT_MANAGE, "deactivateTenant");

		// Note: The original code does not validate the given subTenantId (for null, empty, whitespace).
		//       The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) will do a check for null. If null the code will return a TENANT_NOT_FOUND.
		//       For backward compatibility the code flow was not changed.

		try {
			KernelTenant kernelTenant = kernelTenantLogic.getKernelTenantByTenantId(subTenantId);
			if (kernelTenant == null) {
				throw generateErrorMessageAndLog("Tenant not found.", ErrorCodes.TENANT_NOT_FOUND);
			}

			UUID uuid = tenantManager.createTenantDeactivationRequest(kernelTenant.getId());
			kernelCommunicationInterface.notifyChangedTenant(kernelTenant.getId());
			logger.info("deactivateTenant succeeded for tenant={}. Deactivation request was launched with uuid={}", subTenantId, uuid);
		} catch (KernelTenantException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, getError(e));
		} catch (EventRequestException e) {
			throw generateErrorMessageAndLog("Error, deactivating tenant failed: " + e.getMessage(), e, ErrorCodes.GENERAL_ERROR);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, deactivating tenant failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Activate a tenant in database. This operation is only available at master-tenant scope.
	 *
	 * @param subTenantId tenantId (means name) of the sub-tenant which shall be activated.
	 *
	 * @return true, if activate process has been completed successfully.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 						If the permission is denied. Required role permission is SSMS_TENANT_MANAGE.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}						If a master tenant tries to activate itself (this is not allowed).<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ACCESS}					If a sub-tenant tries to activate another tenant (this is not allowed).<br>
	 * 		{@link ErrorCodes#TENANT_NOT_FOUND}		 					If tenant with the given subTenantId could not be found in database or if the given subTenantId was null.<br>
	 * 		{@link ErrorCodes#TENANT_ALREADY_ACTIVED}		 			If the specified tenant is already active.<br>
	 *      {@link ErrorCodes#FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS}	If a tenant contains portal services, the activation of this tenant can lead to exceeding the over-all limit of allowed portal licenses.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}							If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean activateTenant(@WebParam(name = "subTenantId") @XmlElement(required = true) String subTenantId)
			throws KernelManagementWSFault {
		logger.info("activateTenant {}", subTenantId);

		hasPermission(KernelPermissions.SSMS_TENANT_MANAGE, "activateTenant");

		// Note: The original code does not validate the given subTenantId (for null, empty, whitespace).
		//       The call to kernelTenantLogic.getKernelTenantByTenantId(subTenantId) will do a check for null. If null the code will return a TENANT_NOT_FOUND.
		//       For backward compatibility the code flow was not changed.

		try {
			KernelTenant kernelTenant = kernelTenantLogic.getKernelTenantByTenantId(subTenantId);
			if (kernelTenant == null) {
				throw generateErrorMessageAndLog("Tenant not found.", ErrorCodes.TENANT_NOT_FOUND);
			}

			tenantManager.activateTenant(kernelTenant.getId());
			kernelCommunicationInterface.notifyChangedTenant(kernelTenant.getId());
			logger.info("activateTenant succeeded for {}", subTenantId);
		} catch (KernelTenantException ex) {
			throw generateErrorMessageAndLog(ex.getMessage(), ex, getError(ex));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, activating tenant failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * This operation is only available at sub-tenant scope. When a master-tenant wants to deactivate a tenant, he launches a deactivation
	 * request by calling the method deactivateTenant. An operator of the according sub-tenant must then approve this request by calling 
	 * the method acceptTenantDeactivation. This will switch the tenant's state to INACTIVE.
	 *
	 * @return true, if the tenant's state was switched to INACTIVE.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					If the permission is denied. Required role permissions: SSMS_TENANT_DELETE_MANAGE, SSMS_EVENT_REQUEST_MANAGE.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ACCESS}				If a master-tenant tries to accept a deactivation request (this is not allowed).<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}					If there is no deactivation request to accept.<br>
	 * 		{@link ErrorCodes#UPDATE_EVENT_REQUEST_STATUS_FAILED}	If an error occurs during event request approval.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}						If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean acceptTenantDeactivation() throws KernelManagementWSFault {
		logger.info("acceptTenantDeactivation called");

		hasPermission(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, "acceptTenantDeactivation");
		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE, "acceptTenantDeactivation");

		try {
			KernelEventRequest kernelEventRequest = requestManager.getPendingDeactivationEventRequest();
			EventRequestModel eventRequestModel = requestManager.convertToModel(kernelEventRequest);
			requestManager.acceptTenantDeactivationRequest(eventRequestModel);
			logger.info("acceptTenantDeactivation succeeded");
		} catch (KernelTenantException ex) {
			throw generateErrorMessageAndLog(ex.getMessage(), ex, getError(ex));
		} catch (EventRequestException | WrongArgumentException e) {
			throw generateErrorMessageAndLog(
					"Error, updating status of tenant deactivation request failed: " + e.getMessage(), e,
					ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, accepting tenant deactivation failed.", e,
					ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * This operation is only available at sub-tenant scope. When a master-tenant wants to deactivate a tenant, he launches a deactivation
	 * request by calling the method deactivateTenant. An operator of the according sub-tenant must then either approve this request by calling 
	 * the method acceptTenantDeactivation or he can reject the request by calling the method rejectTenantDeactivation.
	 *
	 * @return true, if deactivation process was successfully rejected.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					If the permission is denied. Required role permissions: SSMS_TENANT_DELETE_MANAGE, SSMS_EVENT_REQUEST_MANAGE.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ACCESS}				If a master-tenant tries to reject a deactivation request (this is not allowed).<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}					If there is no deactivation request to reject.<br>
	 * 		{@link ErrorCodes#UPDATE_EVENT_REQUEST_STATUS_FAILED}	If an error occurs during event request rejection.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}						If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean rejectTenantDeactivation() throws KernelManagementWSFault {
		logger.info("rejectTenantDeactivation called");

		hasPermission(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, "rejectTenantDeactivation");
		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE, "rejectTenantDeactivation");

		try {
			KernelEventRequest kernelEventRequest = requestManager.getPendingDeactivationEventRequest();
			MessageRequestResult defaultMessageRequestResult = new MessageRequestResult();
			defaultMessageRequestResult.setMessage("Rejected by SOAP KernelManagementWs::rejectTenantDeactivation");
			eventRequestLogic.updateRequest(kernelEventRequest.getId(), EventRequestStatus.REJECTED, defaultMessageRequestResult);
			logger.info("rejectTenantDeactivation succeeded");
		} catch (KernelTenantException ex) {
			throw generateErrorMessageAndLog(ex.getMessage(), ex, getError(ex));
		} catch (EventRequestException | WrongArgumentException e) {
			throw generateErrorMessageAndLog("Error, rejecting tenant deactivation request failed: " + e.getMessage(),
					e, ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, rejecting tenant deactivation failed.", e,
					ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Add a new role to the database. <br> <br>
	 *
	 * ATTENTION:
	 * <ul>
	 *  <li> New role names must match pattern: [a-zA-Z0-9\\_\\-]+ </li>
	 *  <li> New role names must be between 3 and 128 characters long </li>
	 * </ul>
	 * 
	 * @param addRoleParam 
	 * 			An {@link AddRoleParam} object containing the attributes to create a new role.
	 *
	 * @return <code>true</code> if a new role was successfully added to database.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_MANAGE. <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 				if addRoleParam is null. <br>
	 * 		{@link ErrorCodes#PERMISSION_ROLE_NOT_FOUND} 		if the role specified by addRoleParam.permissionsOfRole does not exist. <br>
	 * 	    {@link ErrorCodes#ADD_ROLE_FAILED}					if addRoleParam.newRoleName is null or empty. <br>
	 * 															if addRoleParam.newRoleName contains invalid characters. <br>
	 * 															if addRoleParam.newRoleName has a wrong size. <br>
	 * 															if a role with the same name already exist. <br>
	 * 															if the new role was successfully added but the permissions could not be created. <br>
	 * 		{@link ErrorCodes#GENERAL_ERROR}					if an internal error occurs.
	 */
	@WebMethod
	public boolean addRole(
			@WebParam(name = "role") @XmlElement(required = true, nillable = false) AddRoleParam addRoleParam)
					throws KernelManagementWSFault {
		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "addRole");

		if (addRoleParam == null) {
			throw generateErrorMessageAndLog("Parameter 'AddRoleParam' is missing.", ErrorCodes.MISSING_PARAMETER);
		}

		logger.info("add role [roleName=" + addRoleParam.getNewRoleName() + "; permissionsOfRole=" + addRoleParam.getPermissionsOfRole()
			+ "; accessToAllUsers=" + addRoleParam.isAccessToAllUsers() + "]");

		try {
			KernelRole sourceRole = null;
			if (addRoleParam.getPermissionsOfRole() != null) {
				List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(addRoleParam.getPermissionsOfRole());
				if (kernelRoles.isEmpty()) {
					throw generateErrorMessageAndLog("The role specified by AddRoleParam.permissionsOfRole does not exist.", ErrorCodes.PERMISSION_ROLE_NOT_FOUND);
				}
				sourceRole = kernelRoles.get(0); // duplicated role names are not allowed
			}

			kernelRoleLogic.addRole(addRoleParam.getNewRoleName(), true, false, addRoleParam.isAccessToAllUsers());
			logger.info("Role [" + addRoleParam.getNewRoleName() + "] was successfully added.");

			if (sourceRole != null) {
				copyRolePermissions(sourceRole, addRoleParam.getNewRoleName());
			}
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.ADD_ROLE_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, adding role failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Modify an existing role. The following attributes can be changed:
	 * <ul>
	 * 	<li> The name of the role </li>
	 * 	<li> The flag accessToAllUsers </li>
	 * </ul>
	 *
	 * ATTENTION:
	 * <ul>
	 * 	<li> It is not allowed to modify system roles </li>
	 *  <li> New role names must match pattern: [a-zA-Z0-9\\_\\-]+ </li>
	 *  <li> New role names must be between 3 and 128 characters long </li>
	 * </ul>
	 *
	 * @param modifyRoleParam
	 * 			An {@link ModifyRoleParam} object containing the attributes to adjust a role.
	 *
	 * @return <code>true</code> if the role was successful modified.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					if the permission is denied. Required role permission is SSMS_ROLEPERMISSION_MANAGE. <br>
	 *		{@link ErrorCodes#MISSING_PARAMETER} 					if modifyRoleParam is null. <br>
	 *																if modifyRoleParam.oldRoleName is null or empty. <br>
	 * 		{@link ErrorCodes#ROLE_NAME_NOT_FOUND} 					if role does not exist. <br>
	 * 		{@link ErrorCodes#EDIT_ROLE_HAS_NOT_CHANGE_SYSTEM_ROLE}	if role is a system role. <br>
	 * 	    {@link ErrorCodes#EDIT_ROLE_FAILED}						if the new role name is already assigned to a different role. <br>
	 * 																if the new role name contains invalid characters. <br>
	 * 																if the new role name has a wrong size. <br>
	 * 		{@link ErrorCodes#GENERAL_ERROR}						if an internal error occurs.
	 */
	@WebMethod
	public boolean modifyRole(
			@WebParam(name = "role") @XmlElement(required = true, nillable = false) ModifyRoleParam modifyRoleParam)
			throws KernelManagementWSFault {
		logger.info(
				"modifyRole method called with: " + (modifyRoleParam != null ? modifyRoleParam.toString() : "null"));

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "modifyRole");

		if (modifyRoleParam == null) {
			throw generateErrorMessageAndLog("Parameter modifyRoleParam is null.", ErrorCodes.MISSING_PARAMETER);
		}

		if (modifyRoleParam.getOldRoleName() == null || modifyRoleParam.getOldRoleName().isEmpty()) {
			throw generateErrorMessageAndLog("OldRoleName must not be null or empty.", ErrorCodes.MISSING_PARAMETER);
		}

		try {
			List<KernelRole> kernelRoleList = kernelRoleLogic.getKernelRolesByName(modifyRoleParam.getOldRoleName());
			if (kernelRoleList == null || kernelRoleList.isEmpty())
				throw generateErrorMessageAndLog("Role does not exist.", ErrorCodes.ROLE_NAME_NOT_FOUND);

			KernelRole kernelRole = kernelRoleList.get(0);
			if (kernelRole.isSystemRole()) {
				throw generateErrorMessageAndLog("System roles must not be changed.",
						ErrorCodes.EDIT_ROLE_HAS_NOT_CHANGE_SYSTEM_ROLE);
			}

			if (modifyRoleParam.getNewRoleName() == null || modifyRoleParam.getNewRoleName().isEmpty())
				modifyRoleParam.setNewRoleName(modifyRoleParam.getOldRoleName());

			kernelRoleLogic.modifyRole(kernelRole, modifyRoleParam.getNewRoleName(),
					modifyRoleParam.isAccessToAllUsers());
			logger.info("Role changed successfully.");
		} catch (RolePermissionLogicException e) {
			switch (e.getErrorCode()) {
			case GENERAL_ERROR:
				throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.GENERAL_ERROR);
			default:
				throw generateErrorMessageAndLog(e.getMessage(), ErrorCodes.EDIT_ROLE_FAILED);
			}
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, failed to modify role.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * Remove Role.
	 *
	 * @param ksRole The string.
	 *
	 * @return true, if Role has been remove successfully.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 				Parameter is not missing.<br>
	 * 		{@link ErrorCodes#ROLE_NAME_NOT_FOUND} 				Role not found.<br>
	 * 	    {@link ErrorCodes#REMOVE_ROLE_FAILED}				Error, deleting role failed.<br>
	 */
	@WebMethod
	public boolean removeRole(@WebParam(name = "ksRole") @XmlElement(required = true, nillable = false) String ksRole)
			throws KernelManagementWSFault {

		logger.info("removeRole {}", ksRole);

		hasPermission(KernelPermissions.SSMS_ROLEPERMISSION_MANAGE, "removeRole");

		if(ksRole == null) {
			throw generateErrorMessageAndLog("Parameter is not missing.", ErrorCodes.MISSING_PARAMETER);
		}

		try {
			List<KernelRole> kernelRole = kernelRoleLogic.getKernelRolesByName(ksRole);
			if(!kernelRole.isEmpty()) {
				kernelRoleLogic.removeRole(kernelRole.get(0));
				logger.info("removeRole succeeded");
			} else {
				throw generateErrorMessageAndLog("Role not found.", ErrorCodes.ROLE_NAME_NOT_FOUND);
			}

		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog(e.getMessage(),e, ErrorCodes.REMOVE_ROLE_FAILED);
		}
		return true;
	}

	/**
	 * Deactivate an existing role.
	 *
	 * @param roleName The name of the role to deactivate.
	 * @return true, if the role has been deactivated.
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 		if the permission is denied. Required role permission is SSMS_ROLE_MANAGE.<br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 		if the given roleName is null.<br>
	 * 		{@link ErrorCodes#INVALID_ROLE_NAME} 		if the given roleName is empty or whitespace.<br>
	 * 		{@link ErrorCodes#ROLE_NAME_NOT_FOUND}      if no role exists in database for the given role name.<br>
	 * 		{@link ErrorCodes#ROLE_DEACTIVATE_FAILED}   if deactivation failed for some reason.<br>
	 * 		{@link ErrorCodes#GENERAL_ERROR}      		if an internal error occurred.<br>
	 */
	@WebMethod
	public boolean deactivateRole(
			@WebParam(name = "roleName") @XmlElement(required = true, nillable = false) String roleName)
					throws KernelManagementWSFault {
		logger.info("deactivateRole {}", roleName);

		hasPermission(KernelPermissions.SSMS_ROLE_MANAGE, "deactivateRole");

		validateRoleName(roleName);

		try {
			List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(roleName);
			if (kernelRoles.isEmpty()) {
				throw generateErrorMessageAndLog("Specified role does not exist.", ErrorCodes.ROLE_NAME_NOT_FOUND);
			}

			kernelRoleLogic.deactivateRole(kernelRoles.get(0), true);
			logger.info("deactivateRole succeeded for roleName=" + roleName);
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.ROLE_DEACTIVATE_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, deactivating role failed.", e, ErrorCodes.GENERAL_ERROR);
		}
		return true;
	}

	/**
	 * Activate an existing role.
	 *
	 * @param roleName The name of the role to activate.
	 * @return true, if the role has been activated.
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 		if the permission is denied. Required role permission is SSMS_ROLE_MANAGE.<br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 		if the given roleName is null.<br>
	 * 		{@link ErrorCodes#INVALID_ROLE_NAME} 		if the given roleName is empty or whitespace.<br>
	 * 		{@link ErrorCodes#ROLE_NAME_NOT_FOUND}      if no role exists in database for the given role name.<br>
	 * 		{@link ErrorCodes#ROLE_ACTIVATE_FAILED}     if activation failed for some reason.<br>
	 * 		{@link ErrorCodes#GENERAL_ERROR}      		if an internal error occurred.<br>
	 * 
	 */
	@WebMethod
	public boolean activateRole(
			@WebParam(name = "roleName") @XmlElement(required = true, nillable = false) String roleName)
					throws KernelManagementWSFault {
		logger.info("activateRole {}", roleName);

		hasPermission(KernelPermissions.SSMS_ROLE_MANAGE, "activateRole");

		validateRoleName(roleName);

		try {
			List<KernelRole> kernelRoles = kernelRoleLogic.getKernelRolesByName(roleName);
			if (kernelRoles.isEmpty()) {
				throw generateErrorMessageAndLog("Specified role does not exist.", ErrorCodes.ROLE_NAME_NOT_FOUND);
			}

			kernelRoleLogic.activateRole(kernelRoles.get(0), true);
			logger.info("activateRole succeeded for roleName=" + roleName);
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.ROLE_ACTIVATE_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, activating role failed.", e, ErrorCodes.GENERAL_ERROR);
		}
		return true;
	}

	/**
	 * Suspends the Current Tenant.
	 *
	 * @return true, if Tenant has been suspended successfully.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_TENANT_SUSPEND.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}				If invalid Tenant Id.<br>
	 * 		{@link ErrorCodes#TENANT_NOT_FOUND}		 			If tenant not found.<br>
	 * 		{@link ErrorCodes#TENANT_SUSPENDED}		 			If tenant is in 'suspended' state.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean suspendTenant() throws KernelManagementWSFault {

		logger.info("suspendTenant called");

		hasPermission(KernelPermissions.SSMS_TENANT_SUSPEND, "suspendTenant");

		try {
			UUID currentTenantId = tenantCtx.getKsTenantId();
			tenantManager.suspendTenant(currentTenantId);
			kernelCommunicationInterface.notifyChangedTenant(currentTenantId);
			logger.info("suspendTenant succeeded");
		} catch (KernelTenantException ex) {
			if(ex.getErrorCode() != KernelTenantException.ErrorCode.GENERAL_ERROR) {
				throw generateErrorMessageAndLog(ex.getMessage(), ex, getError(ex));
			} else {
				throw generateErrorMessageAndLog("Error, suspending tenant failed.", ex, ErrorCodes.GENERAL_ERROR);
			}
		}
		return true;
	}

	/**
	 * Resumes the current tenant.
	 *
	 * @return true, if Tenant has been resumed successfully.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_TENANT_RESUME.<br>
	 * 		{@link ErrorCodes#INVALID_TENANT_ID}				If invalid Tenant Id.<br>
	 * 		{@link ErrorCodes#TENANT_NOT_FOUND}		 			If tenant not found.<br>
	 * 		{@link ErrorCodes#TENANT_ALREADY_ACTIVED}		 	If tenant is not in 'suspended' state.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public boolean resumeTenant() throws KernelManagementWSFault {

		logger.info("resumeTenant called");

		hasPermission(KernelPermissions.SSMS_TENANT_RESUME, "resumeTenant");

		try {
			UUID currentTenantId = tenantCtx.getKsTenantId();
			tenantManager.resumeTenant(currentTenantId);
			kernelCommunicationInterface.notifyChangedTenant(currentTenantId);
			logger.info("resumeTenant succeeded");
		}catch (KernelTenantException ex) {
			if(ex.getErrorCode() != KernelTenantException.ErrorCode.GENERAL_ERROR) {
				throw generateErrorMessageAndLog(ex.getMessage(), ex, getError(ex));
			} else {
				throw generateErrorMessageAndLog("Error, resuming tenant failed.", ex, ErrorCodes.GENERAL_ERROR);
			}
		}

		return true;
	}

	/**
	 * Returns list of Tenants.
	 *
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *                   from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *                   limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *                   field - field name by which the result will be sorted. If it does not specified and
	 *                   	rangeInput is pointed the default value is "id". Accepted values: "id", "tenantId", "status".
	 *                   	If rangeInput and orderInput are not
	 *                   	specified the result list will not be sorted. <br>
	 *                   ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data available in DB after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *
	 * @return The list of {@link KernelTenantDto} objects
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_TENANT_VIEW.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 *
	 */
	@WebMethod
	public List<KernelTenantDto> getTenants(
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelManagementWSFault {

		logger.info("getTenants with range={} and order={}", rangeInput, orderInput);

		hasPermission(KernelPermissions.SSMS_TENANT_VIEW, "getTenants");

		RangeParams rangeParams = createRangeParams(rangeInput);

		validateOrderInput(orderInput, allowedTenantSortColumns);

		try {
			RangeResponse<KernelTenant> tenantsResponse = kernelTenantLogic.getAllKernelTenantsWithoutFilter(allowedTenantSortColumns, rangeParams, orderInput);

			List<KernelTenantDto> tenants = null;

			if (tenantsResponse.getValues() != null)
				tenants = tenantsResponse.getValues().stream()
					.map(tenant -> new KernelTenantDto(tenant.getId(), tenant.getTenantId(), tenant.getContactEmail(),
							tenant.getContactPhone(), tenant.getDeactivateDate(), tenant.getStatus(), tenant.isShared(),
							tenant.isDefaultTenant(), tenant.isMaster(), tenant.isSuspended()))
					.collect(Collectors.toList());

			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, tenantsResponse);
			logger.info("getTenants returned " + (tenants != null ? "list with size=" + tenants.size() : "<null>"));
			return tenants;
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, retrieving tenants.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	private KernelTenantOperator generateKernelTenantOperator(KernelTenantParamInterface kernelTenantParam) {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();

		//populate tenant details
		KernelTenant kernelTenant = kernelTenantOperator.getKernelTenant();
		kernelTenant.setTenantId(kernelTenantParam.getTenantLoginId());
		kernelTenant.setShared(kernelTenantParam.isShared());
		kernelTenant.setContactEmail(kernelTenantParam.getContactEmail());
		kernelTenant.setContactPhone(kernelTenantParam.getContactPhone());
		kernelTenant.setDefaultTenant(kernelTenantParam.isDefaultTenant());

		//populate details of the initial operator (if we add a new tenant)
		if (kernelTenantParam instanceof AddKernelTenantParam) {
			AddKernelTenantParam addKernelTennatParam = (AddKernelTenantParam) kernelTenantParam;
			Operator operator = kernelTenantOperator.getOperator();
			operator.setCommonName(addKernelTennatParam.getCommonName());
			operator.setOrganization(addKernelTennatParam.getOrganization());
			operator.setCountryCode(addKernelTennatParam.getCountryCode());
			operator.setPassPhrase(addKernelTennatParam.getPassPhrase());
			operator.setConfirmPassPhrase(addKernelTennatParam.getConfirmPassPhrase());
			operator.setCaKeyStorePassphrase(addKernelTennatParam.getCaKeyStorePassphrase());
		}

		if (kernelTenantParam instanceof EditKernelTenantParam) {
			kernelTenantOperator.setNewTenantLoginId(((EditKernelTenantParam) kernelTenantParam).getNewTenantLoginId());
		}

		return kernelTenantOperator;
	}

	/**
	 * Returns list of Portal Services.
	 *
	 * @return The list of {@link String}
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_PORTAL_SERVICES_VIEW.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public List<String> getPortalServices() throws KernelManagementWSFault {
		logger.info("getPortalServices called");

		hasPermission(KernelPermissions.SSMS_PORTAL_SERVICES_VIEW, "getPortalServices");

		try {
			List<String> portalList = new ArrayList<>();
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
			if(portalServicesConfig != null) {
				portalServicesConfig.getPortals().forEach((portalName, portal) -> {
					portalList.add(portalName);
				});
			}
			logger.info("getPortalServices returned list with size={}", portalList.size());
			return portalList;
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, retrieving Portal Services.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns Portal Service for the given Portal-ID.
	 *
	 * @param portal the Portal-ID, for which the information shall be fetched
	 * @return The {@link PortalServiceParam} object. Is null, when no portal services are configured or the requested portal service cannot be found.
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_PORTAL_SERVICES_VIEW.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public PortalServiceParam getPortalService(
			@WebParam(name = "portalService") @XmlElement(required = true, nillable = false) String portal)
			throws KernelManagementWSFault {
		logger.info("getPortalService for " + portal);

		hasPermission(KernelPermissions.SSMS_PORTAL_SERVICES_VIEW, "getPortalService");

		try {
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
			if (portalServicesConfig != null) { // JF: portalServicesConfig can never be null
				PortalService portalService = portalServicesConfig.getPortals().get(portal);
				if (portalService != null) {
					logger.info("Portal service found for portalId= " + portal + " with comment=" + portalService.getComments());
					return new PortalServiceParam(portalService.getPortalId(),
							(userSession.isPortalServicesManagePermission() ? portalService.getSharedSecret() : ""),
							portalService.getComments());
				}
			}

			logger.info("Portal service not found: " + portal);
			return null;
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, retrieving Portal Service.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Adds Portal Service.
	 *
	 * @param newPortal The {@link PortalServiceParam} object.
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_PORTAL_SERVICES_MANAGE.<br>
	 * 	    {@link ErrorCodes#PORTAL_SERVICE_ALREADY_EXIST}		If Portal service already exists.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public void addPortalService(
			@WebParam(name = "portalService") @XmlElement(required = true, nillable = false) PortalServiceParam newPortal)
			throws KernelManagementWSFault {
		hasPermission(KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE, "addPortalService");

		if (newPortal.getPortalId() == null || newPortal.getSharedSecret() == null) {
			throw generateErrorMessageAndLog("addPortalService: portalId and sharedSecret must not be null.",
					ErrorCodes.MISSING_PARAMETER);
		}

		if (newPortal.getPortalId().trim().isEmpty() || newPortal.getPortalId().trim().equals("?") || newPortal
				.getSharedSecret().trim().isEmpty()) {
			throw generateErrorMessageAndLog("addPortalService: portalId and sharedSecret must not be empty.",
					ErrorCodes.MISSING_PARAMETER);
		}

		logger.info("addPortalService {}", newPortal.getPortalId());

		try {
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
			List<PortalServicesConfig> portalServicesConfigs = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();

			int totalPortalCount = portalServicesConfigs.stream()
					.map(aPortalServicesConfig -> aPortalServicesConfig.getPortals().size()).mapToInt(Integer::intValue)
					.sum();

			if (portalServicesConfig == null) {
				portalServicesConfig = new PortalServicesConfig();
			}
			int maxPortals = licenceService.getRestrictionValue(KernelModuleControl.ID, KernelModuleControl.RESTRICTION_MAX_PORTAL);
			if (totalPortalCount >= maxPortals) {
				throw generateErrorMessageAndLog("Error, creating portal service failed cause of Licence max limit.",
						ErrorCodes.PORTAL_EXCEEDS_MAX_COUNT_LICENCE);
			}
			PortalService portalService = createPortalService(newPortal);
			portalServicesConfig.getPortals().put(portalService.getPortalId(), portalService);

			kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
			logger.info("addPortalService succeeded");
		} catch (KernelManagementWSFault e) {
			throw e;
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, creating portal service failed.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	private PortalService createPortalService(PortalServiceParam portalServiceParam) {
		PortalService portalService = new PortalService();
		portalService.setPortalId(portalServiceParam.getPortalId());
		portalService.setSharedSecret(portalServiceParam.getSharedSecret());
		portalService.setComments(portalServiceParam.getComments());
		return portalService;
	}

	/**
	 * Updates Portal-Service information.
	 *
	 * @param newPortal The {@link PortalServiceParam} object.
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_PORTAL_SERVICES_MANAGE.<br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER}				If the {@link PortalServiceParam} object is null.<br>
	 * 		{@link ErrorCodes#PARAMETER_INVALID}				If portalId is null, empty or contains invalid characters. Only standard ASCII characters are allowed. The character ':' is not allowed.<br>
	 * 															If sharedSecret is null, empty or contains invalid characters. Only standard ASCII characters are allowed.<br>
	 * 	    {@link ErrorCodes#PORTAL_SERVICE_NOT_FOUND}			If Portal-Service not found.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 */
	@WebMethod
	public void updatePortalService(
			@WebParam(name = "portalService") @XmlElement(required = true, nillable = false) PortalServiceParam newPortal)
			throws KernelManagementWSFault {
		hasPermission(KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE, "updatePortalService");

		validatePortalServiceParam(newPortal);

		logger.info("updatePortalService for portalId " + newPortal.getPortalId());

		try {
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();

			if (portalServicesConfig == null || portalServicesConfig.getPortals().get(newPortal.getPortalId()) == null) {
				throw generateErrorMessageAndLog("Portal-Service not found.", ErrorCodes.PORTAL_SERVICE_NOT_FOUND);
			}

			PortalService portalService = createPortalService(newPortal);
			portalServicesConfig.getPortals().put(portalService.getPortalId(), portalService);

			kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
			logger.info("Portal-Service was updated for portalId " + portalService.getPortalId());
		} catch (RuntimeException | JAXBException | DatabaseDecryptionException e) {
			throw generateErrorMessageAndLog("Error, updating Portal-Service failed.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	private static void validatePortalServiceParam(PortalServiceParam newPortal) throws KernelManagementWSFault {
		if (newPortal == null) {
			throw generateErrorMessageAndLog("Parameter newPortal must not be null.", ErrorCodes.MISSING_PARAMETER);
		}

		if (com.kobil.utils.string.StringUtils.isNonEmptyAsciiString(newPortal.getPortalId()) == false) {
			throw generateErrorMessageAndLog(
					"Portal-ID is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					ErrorCodes.PARAMETER_INVALID);
		}

		if (newPortal.getPortalId().contains(COLON_CHAR)) {
			throw generateErrorMessageAndLog("The character '" + COLON_CHAR + "' is not allowed in Portal-ID.",
					ErrorCodes.PARAMETER_INVALID);
		}

		if (com.kobil.utils.string.StringUtils.isNonEmptyAsciiString(newPortal.getSharedSecret()) == false) {
			throw generateErrorMessageAndLog(
					"Shared-Secret is null, empty or contains invalid characters. Only standard ASCII characters are allowed.",
					ErrorCodes.PARAMETER_INVALID);
		}
	}

	/**
	 * Deletes Portal Service information.
	 *
	 * @param portalService The {@link PortalServiceParam} object.
	 *
	 * @throws KernelManagementWSFault
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 				If the permission is denied. Required role permission is SSMS_PORTAL_SERVICES_MANAGE.<br>
	 * 	    {@link ErrorCodes#PORTAL_SERVICE_NOT_FOUND}			If Portal Service not found.<br>
	 * 	    {@link ErrorCodes#GENERAL_ERROR}					If an internal error occurs.<br>
	 *
	 */
	@WebMethod
	public void deletePortalService(
			@WebParam(name = "portalService") @XmlElement(required = true, nillable = false) String portalService)
			throws KernelManagementWSFault {
		logger.info("deletePortalService {}", portalService);

		hasPermission(KernelPermissions.SSMS_PORTAL_SERVICES_MANAGE, "deletePortalService");

		try {
			PortalServicesConfig portalServicesConfig = kernelConfigLogic.getPortalServicesConfig();
			if (portalServicesConfig == null || portalServicesConfig.getPortals().get(portalService) == null) {
				throw generateErrorMessageAndLog("Portal Service not found.", ErrorCodes.PORTAL_SERVICE_NOT_FOUND);
			}

			portalServicesConfig.getPortals().remove(portalService);

			kernelConfigLogic.storeUpdatePortalServicesConfig(portalServicesConfig);
			logger.info("deletePortalService succeeded");
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, deleting portal service failed.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Set the value of a module's Advanced Setting variable. <br>
	 *
	 * @param setAdvancedSettingParam
	 *            A {@link SetAdvancedSettingParam} object to define the module and variable name and value.
	 *
	 * @return  If null the setting was saved and all nodes were updated.
	 *          If return contains a String, then this is a warning. For example the setting was saved but not all nodes could be updated due to
	 *          network problems.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *  	{@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *      {@link ErrorCodes#INVALID_FORMAT} 		if the value could not be transformed to the variable format or the setting type is not supported.<br>
	 *      {@link ErrorCodes#INVALID_MODULE_ID} 	if module ID is invalid or not installed. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the SettingParam is invalid (SettingParam null; moduleId null or empty; settingName null or empty),
	 *      										the settingName does not exist or the value is null or not valid.<br>
	 *      {@link ErrorCodes#MISSING_PARAMETER} 	if setAdvancedSettingParam is null. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public void setAdvancedSetting(
			@WebParam(name = "setAdvancedSettingParam") @XmlElement(required = true) SetAdvancedSettingParam setAdvancedSettingParam)
			throws KernelManagementWSFault {

		logger.info("setAdvancedSetting request: {}", setAdvancedSettingParam != null ? setAdvancedSettingParam : "<null>");

		hasPermission(KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE, "setAdvancedSetting");

		if (setAdvancedSettingParam == null) {
			throw generateErrorMessageAndLog("setAdvancedSetting: setAdvancedSettingParam must not be null.",
					ErrorCodes.MISSING_PARAMETER);
		}

		advancedSettingsWsProxy.updateAdvancedSettings(Arrays.asList(setAdvancedSettingParam));

		logger.info("setAdvancedSetting has been completed successfully");
	}

	/**
	 * Set the values for modules' Advanced Setting variables. <br>
	 *
	 * @param setAdvancedSettingParams
	 * 			  A {@link List} of {@link SetAdvancedSettingParam} to define the modules and variable-names and values.
	 *
	 * @return  If null the setting was saved and all nodes were updated.
	 *          If return contains a String, then this is a warning. For example the setting was saved but not all nodes could be updated due to
	 *          network problems.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *      {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *      {@link ErrorCodes#INVALID_FORMAT} 		if the value could not be transformed to the variable format or the setting type is not supported. <br>
	 *      {@link ErrorCodes#INVALID_MODULE_ID} 	if module ID is invalid or not installed. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the SettingParam is invalid (SettingParam null; moduleId null or empty; settingName null or empty),
	 *      									 	the settingName does not exist or the value is null or not valid.<br>
	 *      {@link ErrorCodes#MISSING_PARAMETER} 	if setAdvancedSettingParams is null. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public void setAdvancedSettings(
			@WebParam(name = "setAdvancedSettingParams") @XmlElement(required = true) List<SetAdvancedSettingParam> setAdvancedSettingParams)
			throws KernelManagementWSFault {

		logger.info("setAdvancedSettings request: {}", setAdvancedSettingParams != null ? setAdvancedSettingParams : "<null>");

		hasPermission(KernelPermissions.SSMS_ADVANCED_SETTINGS_MANAGE, "setAdvancedSettings");

		if (setAdvancedSettingParams == null) {
			throw generateErrorMessageAndLog("setAdvancedSettings: setAdvancedSettingParams must not be null.",
					ErrorCodes.MISSING_PARAMETER);
		}

		advancedSettingsWsProxy.updateAdvancedSettings(setAdvancedSettingParams);

		logger.info("setAdvancedSettings has been completed successfully");
	}

	// TDOD javadoc tells about a not existing return value
	/**
	 * Set the values for IAM settings variables. <br>
	 * 
	 * @param setIamSettingParams
	 * 			  A {@link List} of {@link SetIamSettingParam} to define the variable-names and values.
	 *            
	 * @return  If null the setting was saved and all nodes were updated.
	 *          If return contains a String, then this is a warning. For example the setting was saved but not all nodes could be updated due to 
	 *          network problems.            
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *      {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *      {@link ErrorCodes#INVALID_FORMAT} 		if the value could not be transformed to the variable format or the setting type is not supported. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the settingName is null, whitespace or does not exist. <br>
													if the value is null or not valid.<br>
	 *      {@link ErrorCodes#MISSING_PARAMETER} 	if setIamSettingParams is null. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public void setIamSettings(
			@WebParam(name = "setIamSettingParams") @XmlElement(required = true) List<SetIamSettingParam> setIamSettingParams)
			throws KernelManagementWSFault {
		
		logger.info("setIamSettings request: {}", setIamSettingParams != null ? setIamSettingParams : "<null>");
		
		hasPermission(KernelPermissions.KERNEL_IAM_SETTINGS_MANAGE, "setIamSettings");

		if (setIamSettingParams == null) {
			throw generateErrorMessageAndLog("setIamSettings: setIamSettingParams must not be null.",
					ErrorCodes.MISSING_PARAMETER);
		}
		
		advancedSettingsWsProxy.updateIamSettings(setIamSettingParams);
		
		logger.info("setIamSettings has been completed successfully");
	}
	
	/**
	 * Returns the values of the requested IAM settings. <br>
	 * 
	 * @param settingNames
	 *            A {@link List} of String to define the setting names.
	 *            
	 * @return A {@link List} of {@link IamSettingDto}.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 *      {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. Required role permission is KERNEL_IAM_SETTINGS_VIEW. <br>
	 *      {@link ErrorCodes#MISSING_PARAMETER} 	if settingNames is null. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the setting name is null, whitespace or does not exist. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public List<IamSettingDto> getIamSettings(
			@WebParam(name = "settingNames") @XmlElement(required = true) List<String> settingNames)
					throws KernelManagementWSFault {

		logger.info("getIamSettings request: " + (settingNames != null ? settingNames : "null"));

		hasPermission(KernelPermissions.KERNEL_IAM_SETTINGS_VIEW, "getIamSettings");

		if (settingNames == null) {
			throw generateErrorMessageAndLog("getIamSettings: settingNames must not be null.",
					ErrorCodes.MISSING_PARAMETER);
		}

		List<IamSettingDto> iamSettingDtos = new ArrayList<>();

		try {
			for (String settingName : settingNames) {
				if (StringUtils.isBlank(settingName)) {
					throw generateErrorMessageAndLog("Error, settingName is null or blank.", ErrorCodes.PARAMETER_INVALID);
				}

				iamSettingDtos.add(new IamSettingDto(settingName, advancedSettingsWsProxy.getIamSettingValueAsString(settingName)));
			}
			logger.info("getIamSettings response successful for " + iamSettingDtos); // Do not log the value, can be a password.
			return iamSettingDtos;
		} catch (RuntimeException | IllegalAccessException e) {
			throw generateErrorMessageAndLog("Error, Failed to get IAM settings: " + e.getMessage(), e,
					ErrorCodes.GENERAL_ERROR);
		}
	}
	
	/**
	 * Returns the value of a module's Advanced Setting. <br>
	 * The return value is always converted to a String.
	 *
	 * @param settingParam
	 *            A {@link SettingParam} object to define the module and variable-name.
	 *
	 * @return A {@link String} representation of the variable-value.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *      {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *      {@link ErrorCodes#INVALID_MODULE_ID} 	if module ID is invalid or not installed. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the SettingParam is invalid (SettingParam null; moduleId null or empty; settingName null or empty)
	 *      									 	or the settingName does not exist. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 	 	if an internal error occurs.
	 */
	@WebMethod
	public String getAdvancedSetting(
			@WebParam(name = "settingParam") @XmlElement(required = true) SettingParam settingParam)
					throws KernelManagementWSFault {

		logger.info("getAdvancedSetting request: " + (settingParam != null ? settingParam : "null"));

		List<SettingParam> settingParams = Arrays.asList(settingParam);
		List<Permission> AdvanceSettingsPermissions = Arrays.asList(KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW,
				new SimplePermission(S_ASM_ADVANCED_SETTINGS), new SimplePermission(S_PAM_ADVANCED_SETTINGS),
				new SimplePermission(S_SECOVID_ADVANCED_SETTINGS), new SimplePermission(S_SOM_ADVANCED_SETTINGS));

		AdvancedSettingsWsProxy.validateSettingParam(settingParams);
		for (Permission permission : AdvanceSettingsPermissions) {
			boolean isAllowed = AdvanceSettingsPermissions.stream().anyMatch(permission1 ->
					permission.getName().contains(settingParam.getModuleId().toUpperCase()));
			if (isAllowed)
				hasPermission(permission, "getAdvancedSetting");
		}

		try {
			String advancedSettingValue = advancedSettingsWsProxy.getAdvancedSettingValueAsString(settingParam);
			logger.info("getAdvancedSetting response successful for [moduleId=" + settingParam.getModuleId()
					+ ", settingName=" + settingParam.getSettingName() + "]"); // Do not log the value, can be a password.
			return advancedSettingValue;
		} catch (RuntimeException | IllegalAccessException e) {
			throw generateErrorMessageAndLog("Error, Failed to get an advanced setting: " + e.getMessage(), e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns the values of Advanced Settings. <br>
	 *
	 * @param settingParams
	 *            A {@link List} of {@link SettingParam} to define the modules and variable-names.
	 *
	 * @return A {@link List} of {@link AdvancedSettingDto}.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *      {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *      {@link ErrorCodes#INVALID_MODULE_ID} 	if module ID is invalid or not installed. <br>
	 *      {@link ErrorCodes#PARAMETER_INVALID} 	if the SettingParam is invalid (SettingParam null; moduleId null or empty; settingName null or empty)
	 *      									 	or the settingName does not exist. <br>
	 *      {@link ErrorCodes#MISSING_PARAMETER} 	if settingParams is null. <br>
	 *      {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurs.
	 */
	@WebMethod
	public List<AdvancedSettingDto> getAdvancedSettings(
			@WebParam(name = "settingParams") @XmlElement(required = true) List<SettingParam> settingParams)
					throws KernelManagementWSFault {

		logger.info("getAdvancedSettings request: " + (settingParams != null ? settingParams : "null"));

		List<Permission> AdvanceSettingsPermissions = Arrays.asList(KernelPermissions.KERNEL_ADVANCED_SETTINGS_VIEW,
				new SimplePermission(S_ASM_ADVANCED_SETTINGS), new SimplePermission(S_PAM_ADVANCED_SETTINGS),
				new SimplePermission(S_SECOVID_ADVANCED_SETTINGS), new SimplePermission(S_SOM_ADVANCED_SETTINGS));

		AdvancedSettingsWsProxy.validateSettingParam(settingParams);

		for (Permission permission : AdvanceSettingsPermissions) {
			boolean isAllowed = settingParams.stream().anyMatch(param ->
					permission.getName().contains(param.getModuleId().toUpperCase()));
			if (isAllowed)
				hasPermission(permission, "getAdvancedSettings");
		}

		List<AdvancedSettingDto> advancedSettingDtos = new ArrayList<>();

		try {
			for (SettingParam settingParam : settingParams) {
				advancedSettingDtos.add(new AdvancedSettingDto(settingParam.getModuleId(),
						settingParam.getSettingName(), advancedSettingsWsProxy.getAdvancedSettingValueAsString(settingParam)));
			}
			logger.info("getAdvancedSettings response successful for " + advancedSettingDtos); // Do not log the value, can be a password.
			return advancedSettingDtos;
		} catch (RuntimeException | IllegalAccessException e) {
			throw generateErrorMessageAndLog("Error, Failed to get advanced settings: " + e.getMessage(), e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Saves a resource bundle to the database.<br>
	 * If a matching entry already exists, the resource bundle will be replaced.
	 *
	 * @param language
	 *            The language for which the resource bundle shall be saved (Must be a 2-letter language code defined in
	 *            ISO 639), e.g. "en" or "de". If language is null, the default will be used.
	 *
	 * @param contents
	 *            The resource bundle which shall be saved (given as byte array).
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is empty or invalid. <br>
	 *            {@link ErrorCodes#CONTENTS_INVALID} if the contents is null or empty or too short. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurred. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} if a module does not exist. <br>
	 */
	@WebMethod
	public void storeTextResources(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language,
			@WebParam(name = "contents") byte[] contents) throws KernelManagementWSFault {

		String langForLog = language == null ? DbTextResources.LANGUAGE_DEFAULT : language;
		logger.info("storeTextResources for moduleId: {} with language = {}", moduleId, langForLog);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, "storeTextResources");

		if (moduleManager.getModuleControl(moduleId) == null) {
			throw generateErrorMessageAndLog("Error, invalid moduleId " + moduleId, ErrorCodes.INVALID_MODULE_ID);
		}

		if (language != null) {
			validateLanguage(language);
		}

		validateContents(contents);

		if (endsWithCRLF(contents) == false) {
			contents = addCrLfAsPostfix(contents);
		}

		try {
			dbTextResources.saveDbTextResource(moduleId, language, null, null, contents);
			logger.info("Text resources (language={}) stored successfully.", langForLog);
		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot store text resources (language=" + langForLog + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot store text resources (language=" + langForLog + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * This method can be delete language from Text Resource tab on the Advance Settings page
	 *
	 * @param moduleId
	 *            You can enter module name include this method (For instance: kernel, secovid etc.)
	 *
	 * @param language
	 *            The language for which the resource bundle shall be saved (Must be a 2-letter language code defined in
	 *            ISO 639), e.g. "en" or "de".
	 *
	 *	@return boolean
	 *			  Returns true if current text resource was found and removed and false if resource was not found.
	 *			  But If you can encounter different some things during running time. You can encountered error message.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is null or empty or invalid. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurred. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} if a module does not exist. <br>
	 */
	@WebMethod
	public boolean deleteTextResourcesLanguage(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language) throws KernelManagementWSFault {

		logger.info("deleteTextResourcesLanguage for moduleId: {} with language = {}", moduleId, language);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, "deleteTextResourcesLanguage");

		if (moduleManager.getModuleControl(moduleId) == null) {
			throw generateErrorMessageAndLog("Error, invalid moduleId " + moduleId, ErrorCodes.INVALID_MODULE_ID);
		}

		validateLanguage(language);
		boolean result;
		try {
			result = dbTextResources.removeDbTextResource(moduleId, language, null, null);
			logger.info("deleteTextResourcesLanguage (language={}) successfully.", language);
		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot delete language for text resources (language=" + language + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot delete language for text resources (language=" + language + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}

		return result;
	}

	/**
	 * Add a key-value pair to an existing text resource (also known as 'resource bundle').
	 *
	 * @param moduleId
	 *            Name of the module (for example: kernel, secovid etc.) of the concerned text resource.
	 *
	 * @param language
	 *            The language of the concerned text resource (must be a 2-letter language code as defined in
	 *            ISO 639, e.g. "en" or "de"). If language is null, the default will be used.
	 *
	 * @param key
	 *            Key of the new entry in text resource.
	 *
	 * @param value
	 *            Value of the new entry in text resource.
	 *
	 * @return boolean
	 *			  true if this method succeeded.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 				if the permission is denied. Required role permission is DB_TEXT_RESOURCE_MANAGE. <br>
	 *            {@link ErrorCodes#TEXT_RESOURCE_KEY_INVALID} 		if the given key is null, empty or whitespace. <br>
	 *            {@link ErrorCodes#TEXT_RESOURCE_VALUE_INVALID} 	if the given value is null, empty or whitespace. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} 				if the given language is empty or whitespace or not a 2-letter language code as defined in ISO 639. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} 				if no module exists with the given moduleId. <br>
	 *  		  {@link ErrorCodes#TEXT_RESOURCE_NOT_FOUND} 		if no text resource exists for the given moduleId and language. <br>
	 *  		  {@link ErrorCodes#CONTENTS_INVALID} 				if the actual content of the specified text resource is null or empty. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 					if an internal error occurred. <br>
	 *
	 */
	@WebMethod
	public boolean addTextResourcesKey(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language,
			@WebParam(name = "key") String key,
			@WebParam(name = "value") String value) throws KernelManagementWSFault {
		logger.info("addTextResourcesKey key={} with value={} for moduleId={} with language={}", key, value, moduleId, language);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, "addTextResourcesKey");

		if (StringUtils.isBlank(key)) {
			throw generateErrorMessageAndLog("Error, key is null or empty", ErrorCodes.TEXT_RESOURCE_KEY_INVALID);
		}

		if (StringUtils.isBlank(value)) {
			throw generateErrorMessageAndLog("Error, value mustn't be empty.", ErrorCodes.TEXT_RESOURCE_VALUE_INVALID);
		}

		if (language != null) {
			validateLanguage(language);
		}
		String langForLog = language == null ? DbTextResources.LANGUAGE_DEFAULT : language;

		try {
			if (moduleManager.getModuleControl(moduleId) == null) {
				throw generateErrorMessageAndLog("Error, invalid moduleId: " + moduleId, ErrorCodes.INVALID_MODULE_ID);
			}

			KernelTextResource kernelTextResource = dbTextResources.getTextResource(moduleId, language, null);
			if (kernelTextResource == null) {
				throw generateErrorMessageAndLog("Error, the text resource for given module ID and language was not found",
						ErrorCodes.TEXT_RESOURCE_NOT_FOUND);
			}

			kernelTextResource.setContent(prepareNewContentData(kernelTextResource.getContent(), key, value, true));

			dbTextResources.saveDbTextResource(moduleId, language, null, null, kernelTextResource.getContent());
			logger.info("addTextResourcesKey (language={}) successfully.", langForLog);
		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot add key for text resources (language=" + langForLog + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot add key for text resources (language=" + langForLog + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}
		return true;
	}

	/**
	 * This method can be delete key from Text Resource tab on the Advance Settings page
	 *
	 * @param moduleId
	 *            You can enter module name include this method (For instance: kernel, secovid etc.)
	 *
	 * @param language
	 *            The language for which the resource bundle shall be saved (Must be a 2-letter language code defined in
	 *            ISO 639), e.g. "en" or "de". If language is null, the default will be used.
	 *
	 * @param key
	 *            You must enter key
	 *
	 *	@return boolean
	 *			  If all params are correct values and this method is success. This method can return true value.
	 *			  But If you can encounter different some things during running time. You can encountered error message.
	 *
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is empty or invalid. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurred. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} if a module does not exist. <br>
	 *            {@link ErrorCodes#TEXT_RESOURCE_KEY_INVALID} if a key is null or empty. <br>
	 *  		  {@link ErrorCodes#TEXT_RESOURCE_NOT_FOUND} if the text resource for given module ID and language not found. <br>
	 *  		  {@link ErrorCodes#CONTENTS_INVALID} if the contents is null or empty. <br>
	 */
	@WebMethod
	public boolean deleteTextResourcesKey(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language,
			@WebParam(name = "key") String key) throws KernelManagementWSFault {

		String langForLog = language == null ? DbTextResources.LANGUAGE_DEFAULT : language;
		logger.info("deleteTextResourcesKey for moduleId: {} with language = {}", moduleId, langForLog);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, "deleteTextResourcesKey");

		if (moduleManager.getModuleControl(moduleId) == null) {
			throw generateErrorMessageAndLog("Error, invalid moduleId " + moduleId, ErrorCodes.INVALID_MODULE_ID);
		}

		if(StringUtils.isBlank(key)) {
			throw generateErrorMessageAndLog("Error, key is null or empty", ErrorCodes.TEXT_RESOURCE_KEY_INVALID);
		}

		if(language != null) {
			validateLanguage(language);
		}

		try {
			KernelTextResource kernelTextResource = dbTextResources.getTextResource(moduleId, language, null);

			if (kernelTextResource == null) {
				throw generateErrorMessageAndLog("Error, the text resource for given module ID and language not found",
						ErrorCodes.TEXT_RESOURCE_NOT_FOUND);
			}

			kernelTextResource.setContent(prepareNewContentData(kernelTextResource.getContent(), key, null, false));

			dbTextResources.saveDbTextResource(moduleId, language, null, null, kernelTextResource.getContent());
			logger.info("deleteTextResourcesKey (language={}) successfully.", langForLog);
		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot delete key for text resources (language=" + langForLog + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot delete key for text resources (language=" + langForLog + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	/**
	 * This method can be export text resource data on the Advance Settings page
	 *
	 * @param moduleId
	 *            You can enter module name include this method (For instance: kernel, secovid etc.)
	 *
	 * @param language
	 *            The language for which the resource bundle shall be saved (Must be a 2-letter language code defined in
	 *            ISO 639), e.g. "en" or "de". If language is null, the default will be used.
	 *
	 *	@return byte
	 *			  If all params are correct values and this method is success. This method create a byte array data for export.
	 *			  But If you can encounter different some things during running time. You can encountered error message.
	 *
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is empty or invalid. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurred. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} if a module does not exist. <br>
	 *  		  {@link ErrorCodes#TEXT_RESOURCE_NOT_FOUND} if the text resource for given module ID and language not found. <br>
	 */
	@WebMethod
	public byte[] exportTextResources(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language) throws KernelManagementWSFault {

		String langForLog = language == null ? DbTextResources.LANGUAGE_DEFAULT : language;
		logger.info("exportTextResources for moduleId: {} with language = {}", moduleId, langForLog);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_MANAGE, "exportTextResources");

		if (moduleManager.getModuleControl(moduleId) == null) {
			throw generateErrorMessageAndLog("Error, invalid moduleId " + moduleId, ErrorCodes.INVALID_MODULE_ID);
		}

		if(language != null) {
			validateLanguage(language);
		}

		try {
			KernelTextResource kernelTextResource = dbTextResources.getTextResource(moduleId, language, null);

			if (kernelTextResource == null) {
				throw generateErrorMessageAndLog("Error, the text resource for given module ID and language not found",
						ErrorCodes.TEXT_RESOURCE_NOT_FOUND);
			}

			logger.info("exportTextResources (language={}) successfully.", langForLog);
			return kernelTextResource.getContent();

		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot export text resources (language=" + langForLog + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot export text resources (language=" + langForLog + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns a resource bundle from the database.
	 *
	 * @param language
	 *            This is an optional parameter. Set it to null to receive the default language. The language for which
	 *            the resource bundle shall be returned (Must be a 2-letter language code defined in ISO 639), e.g. "en"
	 *            or "de". If language is null, the default will be used.
	 *
	 * @return the resource bundle if a single matching entry was found
	 *         in the database or null if no entry was found.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is empty or invalid. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} if an internal error occurs. <br>
	 *            {@link ErrorCodes#INVALID_MODULE_ID} if a module does not exist. <br>
	 */
	@WebMethod
	public byte[] getTextResources(@WebParam(name = "moduleId") String moduleId,
			@WebParam(name = "language") String language) throws KernelManagementWSFault {

		String langForLog = language == null ? DbTextResources.LANGUAGE_DEFAULT : language;
		logger.info("getTextResources for moduleId: {} with language = {}", moduleId, langForLog);

		hasPermission(KernelPermissions.DB_TEXT_RESOURCE_VIEW, "getTextResources");

		if (moduleManager.getModuleControl(moduleId) == null) {
			throw generateErrorMessageAndLog("Error, invalid moduleId " + moduleId, ErrorCodes.INVALID_MODULE_ID);
		}

		if (language != null) { //null is for default language
			validateLanguage(language);
		}

		try {
			byte[] contents = dbTextResources.getDbTextResourceAsBytes(moduleId, language, null);
			if (contents == null) {
				logger.info("getTextResources for language={}: no resources found", langForLog);
			} else {
				logger.info("getTextResources for language={}: returned array with length={}", langForLog, contents.length);
			}
			return contents;
		} catch (TextResourceLogicException e) {
			throw generateErrorMessageAndLog("Error, cannot get text resources (language=" + langForLog + ").", e,
					getError(e));
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get text resources (language=" + langForLog + ").", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/** Create diagnostic information about the nodes in SSMS cluster.
	 * 
	 * @return the byte[] represents a zip file containing data of all nodes in SSMS cluster.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 		if the permission is denied. Required role permission is KERNEL_VIEW. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 			if an internal error occurs.
	 */
	@WebMethod
	public byte [] getDiagnostic() throws KernelManagementWSFault {
		logger.info("getDiagnostic called");
		hasPermission(KernelPermissions.KERNEL_VIEW, "getDiagnostic");

		try {
			DiagnosticsEventListener diagnosticEventListener = new DiagnosticsEventListener() {
				@Override
				public void diagnosticsUpdate(DiagnosticsEvent diagnosticsEvent) {
					 logger.info("diagnostic creation state: " + diagnosticsEvent.getDiagnosticsEventType().name());
				}
			};

			Date currentDate = new Date(System.currentTimeMillis());
			kernelCommunicationInterface.getDiagnostics(diagnosticEventListener, currentDate);

			File file = DiagnosticUtils.getLatestCreatedDiagnostics();
			if (file == null) {
				throw generateErrorMessageAndLog("Failed to read diagnostic file.", ErrorCodes.GENERAL_ERROR);
			}
			byte[] data = Files.readAllBytes(file.toPath());
			logger.info("Diagnostic data created with length=" + data.length);
			return data;
		} catch (LogicLayerException e) {
			throw generateErrorMessageAndLog("Failed to create diagnostic data.", e, getError(e));
		} catch (RuntimeException | IOException e) {
			throw generateErrorMessageAndLog("Failed to create diagnostic data.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Returns list of event requests based on the filter provided.<br>
	 * By using filter, you can limit results and get event requests by last Update/Create date.
	 *
	 * @param filter <br>
	 * 			  Filter examples: <br>
	 *            - Search for the exact request Type 'OPERATOR_REQUEST' -> (requestType=OPERATOR_REQUEST) to get the event request that has 'OPERATOR_REQUEST' type. <br>
	 *            - Search for the exact request Status 'WAITING' -> (requestStatus=WAITING) to get all event request with this status. <br>
	 *
	 *               List of all the available filter parameters:
	 *
	 *               requestId - id of the event request (String)
	 *               requestType - the type of event request(String), the value can be one of the following: OPERATOR_REQUEST, RENEW_CERTIFICATE_REQUEST, BUNDLE_REQUEST
	 *               requestStatus - the status of event request(String), the value can be one of the following: WAITING, APPROVED, REJECTED
	 *               createDate - the date when event request was created (Date)
	 *               lastUpdate - the date when event request was updated (Date)
	 *               ownerName - the name of owner (String)
	 *               ownerTenantId - the tenant UUID of owner (UUID)
	 *               ownerTenantLoginId - the tenant Id of owner (String)
	 *               recipientTenantId - the tenant UUID of recipient (UUID)
	 *               recipientTenantLoginId - the tenant Id of recipient (String)
	 *
	 * @param rangeInput - RangeInput object with information about range with "from" and "limit" values <br>
	 *           from - offset of requested range. Starts with 0. Accepted values: null, empty, 0 or more <br>
	 *           limit - number of requested values. Accepted values: null, empty, 1 or more <br>
	 * @param orderInput - OrderInput object with information about sorting field name and direction <br>
	 *           field - field name by which the result will be sorted. If it does not specified and
	 *           		rangeInput is pointed the default value is "createDate". List of available fields is the same as for filter.
	 *                  If rangeInput and orderInput are not specified the result list will not be sorted. <br>
	 *                  ascending - boolean telling to sort the records in ascending order. Accepted values: true, false <br>
	 * @param pagination - Holder for Pagination with information about range and order.
	 * 		 	range is an object with "from", "limit" and "moreExist" values <br>
	 *                   from - offset of returned range. Copied from rangeInput "from" value <br>
	 *                   limit - number of requested values. Copied from rangeInput "limit" value <br>
	 *                   moreExist - flag, true - if more data available in DB after current range <br>
	 *          order is an object with information about sorting field name and direction. <br>
	 *                   field - field name by which the result is sorted. <br>
	 *                   ascending - boolean telling is the sort of the records in ascending order.<br>
	 *
	 * @return
	 * 		A list of {@link KernelEventRequest} entries containing event request information. The result can be empty.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} if the permission is denied. Required role permission is SSMS_OPERATOR_VIEW.<br>
	 * 		{@link ErrorCodes#GENERAL_ERROR} if an internal error occurs.
	 */
	@WebMethod
	public List<EventRequestDTO> getEventRequests(
			@WebParam(name = "filter") @XmlElement(required = true) String filter,
			@WebParam(name = "range") RangeInput rangeInput,
			@WebParam(name = "order") OrderInput orderInput,
			@WebParam(name = "pagination", mode = WebParam.Mode.OUT) Holder<Pagination> pagination ) throws KernelManagementWSFault {

		logger.info("getEventRequests with filter={}, range={} and order={}", filter, rangeInput, orderInput);

		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_VIEW, "getEventRequests");

		if (filter == null || filter.trim().isEmpty()) {
			throw generateErrorMessageAndLog("Error, the filter is null or empty.", ErrorCodes.FILTER_INVALID);
		}

		FilterCollection<InternalSearchFilter> evReqFilter = FilterStringExpression.parseString(allowedEventRequestFilters, filter);

		if (evReqFilter == null) {
			throw new KernelManagementWSFault(ErrorCodes.FILTER_INVALID, "Syntax error in " + filter + ".");
		}

		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(LogicalOperators.OR);
		CombinedFilter cFilters = new CombinedFilter(LogicalOperators.AND, internalFilters, evReqFilter);

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(orderInput !=null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedEventRequestFilters.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw new KernelManagementWSFault(ErrorCodes.INVALID_ORDER, "sorting field [" + orderInput.getField() + "] is not allowed");
			}
			jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		try {
			RangeParams rangeParams = createRangeParams(rangeInput);

			validateOrderInput(orderInput, allowedEventRequestFilters);

			//==================
			RangeResponse<KernelEventRequest> rangeResponse = eventRequestLogic.getRequestsWithAssociations(cFilters, rangeParams, jpaSortingColumnInfo);
			List<KernelEventRequest> kerList = rangeResponse.getValues();

			List<EventRequestDTO> result = convertToEventRequestDTOList(kerList);

			ServletUtils.fillPaginationResult(pagination, rangeParams, orderInput, rangeResponse);
			logger.info("getEventRequests returned list with size = {}", result.size());
			return result;
		} catch (EventRequestException e) {
			throw generateErrorMessageAndLog("Error, cannot get operator list.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	private List<EventRequestDTO> convertToEventRequestDTOList(List<KernelEventRequest> kerList) throws EventRequestException {
		List<EventRequestDTO> erList = new ArrayList<>();

		if ( kerList == null ) {
			return  erList;
		}

		for(KernelEventRequest ker: kerList) {
			EventRequestDTO erDto = new EventRequestDTO(ker.getId(), ker.getType(), ker.getStatus(), ker.getCreateDate());
			erDto.setOwnerName( ker.getOwner().getName() );
			erDto.setRecipientId(ker.getRecipientId());
			erDto.setLastUpdate( ker.getLastUpdate() );
			EventRequestDetails details = createDetailsDTO(ker) ;
			erDto.setDetails( details );
			erList.add(erDto);
		}
		return erList;
	}

	private EventRequestDetails createDetailsDTO(KernelEventRequest eventReq) throws EventRequestException {
		EventRequestType eventRequestType = eventReq.getType();
		EventRequest request = null;
		try {
			JAXBContext jc = JAXBContext.newInstance(eventReq.getType().getRequestClass());
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			request = (EventRequest) unmarshaller.unmarshal(new StringReader(eventReq.getData()));
		} catch (JAXBException ex) {
			logger.error("Settings could not be read, using default settings instead", ex);
		}
		String stringResult = eventReq.getResult();
		EventRequestResult result = null;
		if (!StringUtils.isBlank(stringResult)) {
			try {
				JAXBContext jc = JAXBContext.newInstance(eventReq.isRejected() ? MessageRequestResult.class : eventReq.getType().getResultClass());
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				result = (EventRequestResult) unmarshaller.unmarshal(new StringReader(stringResult));
			} catch (JAXBException ex) {
				logger.error("Settings could not be read, using default settings instead", ex);
			}
		}


		EventRequestDetails details = new EventRequestDetails();
		switch (eventRequestType) {
		case BUNDLE_REQUEST:
			BundleRequest bundleRequest = (BundleRequest) request;
			if(bundleRequest.getWebPortalSecureUrl()!=null)
				details.setWebPortalSecureUrl(bundleRequest.getWebPortalSecureUrl().toString());
			details.setSecureAsmUrl(bundleRequest.getSecureAsmUrl().toString());
			details.setIsTrustStoreUsed(bundleRequest.isTrustStoreUsed());
			break;
		case OPERATOR_REQUEST:
			OperatorRequest operatorRequest = (OperatorRequest) request;
			details.setName( operatorRequest.getName());
			details.setEmail( operatorRequest.getEmail());
			details.setRoleName( requestManager.getRoleName(eventReq.getOwnerTenantId(), operatorRequest.getRoleId()));
			break;
		case RENEW_CERTIFICATE_REQUEST:
			operatorRequest = (OperatorRequest) request;
			details.setName( operatorRequest.getName());
			details.setEmail( operatorRequest.getEmail());
			details.setRoleName( requestManager.getRoleName(eventReq.getOwnerTenantId(), operatorRequest.getRoleId()));
			details.setLockOldCert(((RenewCertificateRequest) request).isLockOldCert());
			break;
		}

		if(eventReq.isRejected()) {
			MessageRequestResult message = (MessageRequestResult) result;
			details.setRejectReason(message.getMessage());
		}

		return details;
	}

	/**
	 *
	 * @param KernelOperatorRequest
	 * @return
	 * @throws KernelManagementWSFault
	 *  ErrorCodes.MISSING_PARAMETER if operator object  or  missing parameters of operator  null
	 *  ErrorCodes.ADD_OPERATOR_FAILED dont create operator
	 *  ErrorCodes.GENERAL_ERROR if an internal error occurs.
	 *  ErrorCodes.INVALID_ROLE_ID_OR_ROLE_NAME if roleName or roleId is incorrect
	 */
	@WebMethod
	public boolean addOperatorRequest(@WebParam(name = "operatorRequest") @XmlElement(required = true) KernelOperatorRequest operatorReq)
			throws KernelManagementWSFault {
		logger.info(
				"addOperatorRequest method called with: " + (operatorReq != null ? operatorReq.toString() : "null"));

		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE, "addOperatorRequest");

		if (operatorReq == null) {
			String message = "operator request must not be null.";
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.MISSING_PARAMETER, message);
		}

		validateOperatorRequest(operatorReq);

		operatorReq.setRoleId(getRoleIdForCurrentTenant(operatorReq.getRoleName(), operatorReq.getRoleId()));

		OperatorRequest operatorRequest = new OperatorRequest();
		operatorRequest.setName(operatorReq.getName());
		operatorRequest.setEmail(operatorReq.getEmail());
		operatorRequest.setPassword(operatorReq.getKeyPass());
		operatorRequest.setRoleId(operatorReq.getRoleId());

		try {
			eventRequestLogic.addRequest(operatorRequest);
			logger.info("Operator request added successfully.");
		} catch (EventRequestException e) {
			logger.info("Failed to create Operator Request: " + e.getMessage(), e);
			throw generateErrorMessageAndLog("Error, creating operator request failed.", e, ErrorCodes.ADD_OPERATOR_REQUEST_FAILED);
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, creating operator request failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;

	}

	/**
	 * Add a RENEW_CERTIFICATE_REQUEST to initiate the renewal of an operator certificate. <br>
	 * 
	 * ATTENTION: A tenant can only apply for the renewal of his own certificates.
	 * 
	 * @param requestParam
	 * 			An {@link AddRenewEventRequestParams} object containing the attributes for the renewal of an operator certificate.
	 * 
	 * @return <code>true</code> if the RENEW_CERTIFICATE_REQUEST was successfully added.
	 * 
	 * @throws KernelManagementWSFault
	 * <br>
	 * 		{@link ErrorCodes#PERMISSION_DENIED} 					if the permission is denied. Required role permission is SSMS_EVENT_REQUEST_MANAGE. <br>
	 * 																if a certificate renewal of another tenant is requested. <br>
	 * 		{@link ErrorCodes#MISSING_PARAMETER} 					if requestParam is null. <br>
	 * 																if requestParam.issuerDn is null or empty. <br>
	 * 																if requestParam.certSN is null. <br>
	 * 																if requestParam.newPassword is null, empty or has a size less than six characters. <br>
	 * 																if the certificate to be renewed does not exist. <br>
	 *  	{@link ErrorCodes#ADD_RENEW_CERTIFICATE_REQUEST_FAILED} if the RENEW_CERTIFICATE_REQUEST could't be added. <br>
	 *  	{@link ErrorCodes#GENERAL_ERROR} 						if an internal error occurs.
	 */
	@WebMethod
	public boolean addRenewCerticicateRequest(
			@WebParam(name = "operator") @XmlElement(required = true) AddRenewEventRequestParams requestParam)
			throws KernelManagementWSFault {
		logger.info("addRenewCerticicateRequest method called with: "
				+ (requestParam != null ? requestParam.toString() : "null"));

		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE, "addRenewCerticicateRequest");

		RenewCertificateRequest eventRequest = new RenewCertificateRequest();
		checkAndSetRenewCertParameters(requestParam, eventRequest);

		try {
			eventRequestLogic.addRequest(eventRequest);
			logger.info("Renew certificate request added successfully.");
		} catch (EventRequestException e) {
			throw generateErrorMessageAndLog(e.getMessage(), e, ErrorCodes.ADD_RENEW_CERTIFICATE_REQUEST_FAILED);
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, creating renew certificate request failed.", e,
					ErrorCodes.GENERAL_ERROR);
		}

		return true;

	}

	/**
	 *
	 * @param requestId - string  (required)
	 * @param requestStatus - string  (required)
	 * @param signerKeyPass - string
	 * @param rejectReason - string
	 * @return - boolean
	 * @throws KernelManagementWSFault
	 *  ErrorCodes.MISSING_PARAMETER if parameters not have null
	 *  ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED
	 *  ErrorCodes.INVALID_EVENT_REQUEST_STATUS invalid value of new status
	 *  ErrorCodes.PERMISSION_DENIED only recipient user has permission to update status
	 */
	@WebMethod
	public boolean updateEventRequestStatus(@WebParam(name = "requestId") @XmlElement(required = true) String requestId,
			@WebParam(name = "requestStatus") @XmlElement(required = true) String requestStatus,
			@WebParam(name = "signerKeyPass") @XmlElement(required = false) String signerKeyPass,
			@WebParam(name = "rejectReason") @XmlElement(required = false) String rejectReason) throws KernelManagementWSFault {
		logger.info("updateEventRequestStatus with requestId={}, requestStatus={} and rejectReason={}", requestId,
				requestStatus, rejectReason);

		hasPermission(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE, "updateEventRequestStatus");

		KernelEventRequest kernelEventRequest;
		try {
			UUID uuid =  UUID.fromString(requestId);
			kernelEventRequest = eventRequestLogic.getRequest(uuid);
		} catch (IllegalArgumentException e) {
			throw generateErrorMessageAndLog("requestId ["+requestId+"] is invalid.", e, ErrorCodes.GENERAL_ERROR);
		} catch (WrongArgumentException e) {
			throw generateErrorMessageAndLog("Error, updating status of event request failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		if(kernelEventRequest == null) {
			String message = "Event request with id " +requestId+ " does not esist.";
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.EVENT_REQUEST_NOT_FOUND, message);
		}

		EventRequestType eventRequestType = kernelEventRequest.getType();
		if (eventRequestType == EventRequestType.TENANT_DEACTIVATE_REQUEST) {
			hasPermission(KernelPermissions.SSMS_TENANT_DELETE_MANAGE, "updateEventRequestStatus:TENANT_DEACTIVATE_REQUEST");
		}

		validateAndSetUpdateEventRequest(kernelEventRequest, requestStatus, signerKeyPass, rejectReason);

		ErrorCodes errorCode = ErrorCodes.ADD_OPERATOR_FAILED;
		String renewCertSN = null;
		EventRequestModel eventRequestModel = null;
		try {
			if( EventRequestStatus.APPROVED == kernelEventRequest.getStatus() ) {
				switch (eventRequestType) {
				case OPERATOR_REQUEST:
					kernelEventRequest.setResult(null);
					eventRequestModel = requestManager.convertToModel(kernelEventRequest);
					requestManager.createOperator( eventRequestModel, signerKeyPass);
					break;
				case RENEW_CERTIFICATE_REQUEST:
					kernelEventRequest.setResult(null);
					eventRequestModel = requestManager.convertToModel(kernelEventRequest);
					requestManager.createOperator( eventRequestModel, signerKeyPass);

					RenewCertificateRequest renewCertificateRequest = (RenewCertificateRequest) eventRequestModel.getRequest();
					if (renewCertificateRequest.isLockOldCert()) {
						CertificateInfoObject lockCertificate = new CertificateInfoObject();
						lockCertificate.setIssuerDN(new X500Principal(renewCertificateRequest.getIssuerDN()));
						renewCertSN = String.valueOf(renewCertificateRequest.getCertSN());
						lockCertificate.setCertSN(renewCertificateRequest.getCertSN());
						requestManager.lockCertificate(lockCertificate);
					}

					break;
				case BUNDLE_REQUEST:
					errorCode = ErrorCodes.ADD_BUNDLE_REQUEST_FAILED;
					requestManager.createBundle(requestManager.convertToModel(kernelEventRequest), signerKeyPass);
					break;
				case TENANT_DEACTIVATE_REQUEST:
					kernelEventRequest.setResult(null);
					eventRequestModel = requestManager.convertToModel(kernelEventRequest);
					requestManager.acceptTenantDeactivationRequest(eventRequestModel);
					break;
				default:
					throw new Exception("EventRequest has unsupported type ["+kernelEventRequest.getType()+"].");
				}
			} else { //REJECTED status is processed here
				MessageRequestResult eventRequestResult = new MessageRequestResult();
				eventRequestResult.setMessage(rejectReason);
				eventRequestLogic.updateRequest(kernelEventRequest.getId(), kernelEventRequest.getStatus(), eventRequestResult);
			}

			logger.info("updateEventRequestStatus has been completed successfully");
		} catch (RuntimeException dbe) {
			String message = "Error adding new operator: "+ dbe.getMessage();
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.ADD_OPERATOR_FAILED, message);
		} catch (RoleCertificateLogicException dbe) {
			String message = "Error adding new operator: "+ dbe.getMessage();
			logger.warn(message);
			if( dbe.getErrorCode().equals(RoleCertificateErrorCode.IS_USER_CERTIFICATE) ) {
				message = SSMSMessages.getMessage(KernelOperatorMessageConstants.LOCK_CERT_FAILED_USER_ASSIGNED, Locale.ENGLISH, renewCertSN);
				throw new KernelManagementWSFault(errorCode, message);
			}
			// not really nice this check but we have no other possibility to check for decrypting error
			if (dbe.getMessage().contains("decrypt")) {
				throw new KernelManagementWSFault(ErrorCodes.INVALID_CA_KEY_STORE, message);
			} else {
				throw new KernelManagementWSFault(errorCode, message);
			}
		} catch (EventRequestException e) {
			logger.info("Failed to update status of Kernel Event Request: " + e.getMessage(), e);
			throw generateErrorMessageAndLog("Error, updating status of event request failed: " + e.getMessage(), e, ErrorCodes.UPDATE_EVENT_REQUEST_STATUS_FAILED);
		} catch (Exception e) {
			throw generateErrorMessageAndLog("Error, updating status of event request failed.", e, ErrorCodes.GENERAL_ERROR);
		}

		return true;
	}

	private void validateAndSetUpdateEventRequest(KernelEventRequest kernelEventRequest, String requestStatus,
			String signerKeyPass, String rejectReason) throws KernelManagementWSFault {

		EventRequestStatus newStatus;

		try {
			newStatus = EventRequestStatus.valueOf(requestStatus);
		} catch (IllegalArgumentException e) {
			String message = "EventRequestStatus has invalid value: " + requestStatus;
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.INVALID_EVENT_REQUEST_STATUS, message);
		}

		if (EventRequestStatus.APPROVED.equals(kernelEventRequest.getStatus())) {
			String message = "The status of APPROVED Event Request could not be changed.";
			logger.warn(message);
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, message);
		}

		switch (newStatus) {
			case APPROVED:
				if (kernelEventRequest.getType().isCaPassPhraseRequired() && StringUtils.isEmpty(signerKeyPass)) {
					throw new KernelManagementWSFault(ErrorCodes.INVALID_CA_KEY_STORE,
							"SignerKeyPass field could not be empty.");
				}
				break;
			case REJECTED:
				if (StringUtils.isEmpty(rejectReason)) {
					String message = "rejectReason must not be empty.";
					logger.warn(message);
					throw new KernelManagementWSFault(ErrorCodes.INVALID_REJECT_REASON, message);
				}
				break;
			case WAITING:
				String message = "The Event Request status could not be set to " + newStatus.toString();
				logger.warn(message);
				throw new KernelManagementWSFault(ErrorCodes.INVALID_EVENT_REQUEST_STATUS, message);
			default:
				break;
		}

		/**
		 * check that current user is a recipient of the event request
		 */
		UUID currTenantUUID = tenantCtx.getKsTenantId();
		if (!currTenantUUID.equals(kernelEventRequest.getRecipientId())) {
			logger.warn("{} has no permission to update status of Event Request with id: {}",
					userSession.getPrincipalName(), kernelEventRequest.getId());
			throw new KernelManagementWSFault(ErrorCodes.PERMISSION_DENIED,
					"You don't have permission to update status of this Event Request.");
		}

		if (kernelEventRequest.isExpired()) {
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, "Event Request is too old to update.");
		}
		kernelEventRequest.setStatus(newStatus);
	}

	/**
	 * Validate the language code (Must be a 2-letter language code defined in ISO 639).
	 *
	 * @param language
	 *            2-letter language code.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#LANGUAGE_INVALID} if the language is null, empty or invalid.
	 */
	private static void validateLanguage(String language) throws KernelManagementWSFault {

		if (StringUtils.isBlank(language)) {
			throw generateErrorMessageAndLog("language must not be empty", ErrorCodes.LANGUAGE_INVALID);
		}

		try {
			LocaleUtils.validateIso2CharLanguage(language);
		} catch (InvalidParameterException ipe) {
			throw generateErrorMessageAndLog("unknown language: " + language, ErrorCodes.LANGUAGE_INVALID);
		}
	}

	/**
	 * Validate the contents of a text resource.
	 *
	 * @param contents
	 *            the given contents.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *             {@link ErrorCodes#CONTENTS_INVALID} if the contents is null or empty or too short.
	 */
	private static void validateContents(byte[] contents) throws KernelManagementWSFault {
		if (contents == null || contents.length < 2) {
			throw generateErrorMessageAndLog("contents must not be null or empty or too short", ErrorCodes.CONTENTS_INVALID);
		}
	}

	private byte [] prepareNewContentData(byte[] content, String key, String value, boolean addFlag) throws KernelManagementWSFault {
		if (content == null || content.length == 0) {
			throw generateErrorMessageAndLog("content must not be null or empty", ErrorCodes.CONTENTS_INVALID);
		}

		String tempContent = new String(content);

		if (addFlag) {
			String newEntry = key + "=" + value + CRLF;
			if (tempContent.endsWith(CRLF) == false && tempContent.endsWith("\r") == false && tempContent.endsWith("\n") == false) {
				newEntry = CRLF + newEntry;
				logger.info("Linefeed was added at the end of text resources.");
			}
			return (tempContent + newEntry).getBytes();
		}

		String newContentStr = "";
		String[] tempArray = tempContent.split(CRLF);

		for (String temp : tempArray) {
			if(temp != null && temp.charAt(0) !='#') {
				String[] tempKey = temp.split("=");
				if(tempKey[0].compareTo(key) !=0) {
					newContentStr = newContentStr + temp + CRLF;
				}
			}
			else
				newContentStr = newContentStr +  temp + CRLF;
		}

		return newContentStr.getBytes();
	}

	private int getRoleTypeNumber(String roleName) throws KernelManagementWSFault {
		if (roleName == null || roleName.isEmpty()) {
			throw generateErrorMessageAndLog("Error, role name mustn't be empty.", ErrorCodes.PARAMETER_INVALID);
		}

		try {
			FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(LogicalOperators.AND);
			internalFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(2, KernelRole_.role,
					FilterConditionType.EQUALS, roleName));

			List<KernelRole> roleList = kernelRoleLogic.getRoleList(internalFilters, false, null, null).getValues();

			if(roleList == null) {
				return -1;
			}

			for (KernelRole kernelRole : roleList) {
				if (kernelRole.getRole().equalsIgnoreCase(roleName)) {
					return kernelRole.getId();
				}
			}
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog(e.getMessage(), ErrorCodes.GENERAL_ERROR);
		}
		return -2;
	}

	private AddRenewEventRequestParams checkAndSetRenewCertParameters(AddRenewEventRequestParams params,
			RenewCertificateRequest eventRequest) throws KernelManagementWSFault {

		if (params == null) {
			throw generateErrorMessageAndLog("requestParam must not be null", ErrorCodes.MISSING_PARAMETER);
		}

		if (params.getIssuerDn() == null || params.getIssuerDn().isEmpty()) {
			throw generateErrorMessageAndLog("issuerDn must not be null or empty", ErrorCodes.MISSING_PARAMETER);
		}

		if (params.getCertSN() == null) {
			throw generateErrorMessageAndLog("certSN must not be null", ErrorCodes.MISSING_PARAMETER);
		}

		if (params.getNewPassword() == null || params.getNewPassword().isEmpty()
				|| params.getNewPassword().length() < 6) {
			throw generateErrorMessageAndLog("newPassword must not be null, empty or less than six characters",
					ErrorCodes.MISSING_PARAMETER);
		}

		KernelX509Certificate currentRoleCertificate;
		try {
			currentRoleCertificate = roleCertificateManager.getOperatorCertificate(params.getIssuerDn(),
					params.getCertSN());
		} catch (RoleCertificateLogicException e) {
			throw generateErrorMessageAndLog("Operator certificate to be renewed does not exist.",
					ErrorCodes.MISSING_PARAMETER);
		}

		UUID currTenantUUID = tenantCtx.getKsTenantId();
		if (currTenantUUID.equals(currentRoleCertificate.getKsTid()) == false) {
			throw generateErrorMessageAndLog("You don't have permission to renew Certificate from another tenant.",
					ErrorCodes.PERMISSION_DENIED);
		}

		eventRequest.setName(currentRoleCertificate.getName());
		eventRequest.setEmail(currentRoleCertificate.getEmail());
		eventRequest.setPassword(params.getNewPassword());
		eventRequest.setRoleId(currentRoleCertificate.getRoleId());

		if (params.isLockOldCertificate()) {
			eventRequest.setIssuerDN(params.getIssuerDn());
			eventRequest.setCertSN(params.getCertSN());
		}

		return params;
	}

	private EditOperatorParam checkAndSetOperatorParameters(EditOperatorParam operator)
			throws KernelManagementWSFault, RoleCertificateLogicException {

		if (operator == null) {
			throw generateErrorMessageAndLog("operator must not be null.", ErrorCodes.MISSING_PARAMETER);
		}

		validateOperator(operator.getIssuerDn(), operator.getCertSN());

		KernelX509Certificate currentRoleCertificate = roleCertificateManager
				.getOperatorCertificate(operator.getIssuerDn(), operator.getCertSN());

		passwordControl(operator);

		validateAndSetRole(operator, currentRoleCertificate);

		validateAndSetEmail(operator, currentRoleCertificate);

		return operator;
	}

	private void validateAndSetEmail(EditOperatorParam operator, KernelX509Certificate currentRoleCertificate)
			throws KernelManagementWSFault {
		if (operator.getEmail() != null && operator.getEmail().isEmpty() == false) {
			if (!isMailValid(operator.getEmail())) {
				throw generateErrorMessageAndLog("email format not suitable.", ErrorCodes.MISSING_PARAMETER);
			}
		} else {
			logger.info("email is not specified. Set to " + currentRoleCertificate.getEmail());
			operator.setEmail(currentRoleCertificate.getEmail());
		}
	}

	private void validateAndSetRole(EditOperatorParam operator, KernelX509Certificate currentRoleCertificate)
			throws KernelManagementWSFault {
		String roleIdAsString = operator.getRoleId();
		if (roleIdAsString != null && roleIdAsString.isEmpty() == false) {
			failIfAttemptToUpdateOwnRole(operator);

			int roleNumber = resolveRoleNumber(roleIdAsString);
			if (roleNumber > 0) {
				operator.setRoleId(String.valueOf(roleNumber));
			} else {
				throw generateErrorMessageAndLog("Error, roleNumber not found.", ErrorCodes.PARAMETER_INVALID);
			}
		} else {
			logger.info("roleId is not specified. Set to " + currentRoleCertificate.getRoleId().toString());
			operator.setRoleId(currentRoleCertificate.getRoleId().toString());
		}
	}

	/**Resolve the given String (e.g. "ADMIN" or "2") to the ks_id in table 'kernel_role'.
	 * <br>If the String represents an int, we directly convert the value otherwise we must look into database.
	 * @param roleIdAsString can represent an int or a String (e.g. "ADMIN")
	 * @return The role Id.
	 * @throws KernelManagementWSFault
	 */
	private int resolveRoleNumber(String roleIdAsString) throws KernelManagementWSFault {
		int roleNumber = 0;
		try {
			roleNumber = Integer.valueOf(roleIdAsString);
		} catch (NumberFormatException e) {
			roleNumber = getRoleTypeNumber(roleIdAsString);
		}
		logger.info("roleId=" + roleIdAsString + " is resolved to roleNumber=" + roleNumber);
		return roleNumber;
	}

	private void failIfAttemptToUpdateOwnRole(EditOperatorParam operator) throws KernelManagementWSFault {
		if (userSession.getOperator().getId().getIssuerDN().equals(operator.getIssuerDn())
				&& userSession.getOperator().getId().getCertSN().equals(String.format("%032d", operator.getCertSN()))
				&& !operator.getRoleId().equals(String.valueOf(userSession.getRole().getId()))) {
			// operator is trying to update its own role which is not allowed
			throw generateErrorMessageAndLog(
					"Changing the role of the operator [" + userSession.getCommonName()
							+ "] failed. It is not possible to change the role of your own current operator.",
					ErrorCodes.PARAMETER_INVALID);
		}
	}

	private static void passwordControl(EditOperatorParam operator) throws KernelManagementWSFault {
		// TODO: Do we have a setting for the password length?
		if (operator.getOldPassword() != null && operator.getNewPassword() != null) {
			if (operator.getNewPassword().equals(operator.getConfirmNewPassword()) == false
					|| operator.getOldPassword().length() < 6 || operator.getNewPassword().length() < 6) {
				throw generateErrorMessageAndLog("Either newPassword and confirmNewPassword are different or the password minimum length of 6 is not maintained.",
						ErrorCodes.MISSING_PARAMETER);
			}
		}
	}

	private boolean isMailValid(String email) {
		 Pattern pattern = Pattern.compile(EMAIL_REGEX);
		 Matcher matcher = pattern.matcher(email);
		 return matcher.matches();
	}

	private boolean isPermissionValid(String permission) {
		for (String module : MODULE_LIST) {
			List<String> rolePermissionList = rolePermissionLogic.getPermissionNames(module);
			for (String currentPermission : rolePermissionList) {
				if(currentPermission.equalsIgnoreCase(permission))
					return true;
			}
		}
		return false;
	}

	private static void validateRoleName(String roleName) throws KernelManagementWSFault {
		if (roleName == null) {
			throw generateErrorMessageAndLog("Parameter roleName is missing.", ErrorCodes.MISSING_PARAMETER);
		}
		if (roleName.trim().isEmpty()) {
			throw generateErrorMessageAndLog("Parameter roleName must not be empty.", ErrorCodes.INVALID_ROLE_NAME);
		}
	}

	private static void validateOperator(String issuerDN, BigInteger certSN) throws KernelManagementWSFault {
		if (issuerDN == null || issuerDN.isEmpty()) {
			throw generateErrorMessageAndLog("issuerDn must not be null or empty.", ErrorCodes.MISSING_PARAMETER);
		}

		if (certSN == null) {
			throw generateErrorMessageAndLog("certSN must not be null.", ErrorCodes.MISSING_PARAMETER);
		}
	}

	private void validateOrderInput(OrderInput orderInput, Map<String, JPAFilterColumnInfo> allowedFilters) throws KernelManagementWSFault {
		if (orderInput != null) {
			if(StringUtils.isBlank(orderInput.getField())) {
				throw generateErrorMessageAndLog("Error, the value of order.field is empty", ErrorCodes.INVALID_ORDER);
			}
			if( "?".equals(orderInput.getField().trim()) || allowedFilters.get(orderInput.getField()) == null ) {
				throw generateErrorMessageAndLog("Error, the value of order.field is invalid", ErrorCodes.INVALID_ORDER);
			}
		}
	}

	private JPASortingColumnInfo validateAndGetOrder(OrderInput orderInput, Map<String, JPAFilterColumnInfo> allowedFilters) throws KernelManagementWSFault {
		validateOrderInput(orderInput, allowedFilters);

		JPASortingColumnInfo jpaSortingColumnInfo = null;
		if(orderInput !=null) {
			JPAFilterColumnInfo jpaFilterColumnInfo = allowedFilters.get(orderInput.getField());
			if (jpaFilterColumnInfo == null) {
				throw generateErrorMessageAndLog("Sorting field [" + orderInput.getField() + "] is not allowed", ErrorCodes.INVALID_ORDER);
			}
			jpaSortingColumnInfo  = new JPASortingColumnInfo(jpaFilterColumnInfo, orderInput.isAscending());
		}

		return jpaSortingColumnInfo;
	}

	private void copyRolePermissions(final KernelRole sourceRole, final String targetRoleName)
			throws KernelManagementWSFault {
		logger.info("Copy permissions from source role " + sourceRole.getRole() + " to new role " + targetRoleName + ".");

		List<KernelRole> newRoleList = kernelRoleLogic.getKernelRoles(targetRoleName, true, false);
		if (newRoleList.isEmpty()) {
			throw generateErrorMessageAndLog(
					"Failed to copy permissions. The new role " + targetRoleName + " could not be found.",
					ErrorCodes.ADD_ROLE_FAILED);
		}
		KernelRole newRole = newRoleList.get(0); // duplicated role names are not allowed

		List<Permission> permsOfRoleToCopyFrom = rolePermissionLogic.getAssignedPermissionsOfRole(sourceRole.getId());
		if (permsOfRoleToCopyFrom == null || permsOfRoleToCopyFrom.isEmpty()) {
			throw generateErrorMessageAndLog(
					"Failed to copy permissions. The source role " + sourceRole.getRole() + " has no permissions.",
					ErrorCodes.ADD_ROLE_FAILED);
		}

		List<KernelRolePermissionPK> newRolePermissions = new ArrayList<>();
		for (Permission copyPerm : permsOfRoleToCopyFrom) {
			newRolePermissions.add(new KernelRolePermissionPK(newRole.getId(), copyPerm.getName()));
		}

		try {
			rolePermissionLogic.addRolePermissions(newRolePermissions);
		} catch (RolePermissionLogicException e) {
			throw generateErrorMessageAndLog("Failed to copy permissions. Error: " + e.getMessage(),
					ErrorCodes.ADD_ROLE_FAILED);
		}

		rolePermissionLogic.triggerRolePermissionUpdate(Collections.singletonList(newRole.getId()));

		logger.info("Permissions copied successfully.");
	}

	/**
	 * Remove data from SSMS database according to the storage period. <br>
	 *
	 * ATTENTION: Decreasing the storage period (e.g. compared to {@link KernelSettings#getStoragePeriod()}) can lead to a huge amount of data to be removed!
	 *
	 * @param storagePeriod
	 * 			The storage period in years (older data will be removed). <br>
	 * 			If set to -1 take the storage period from the {@link KernelSettings#getStoragePeriod()}
	 * @param dryRun
	 * 			<code>true</code>	A dry run doesn't remove any data. A dry run just calculates how much entries will be removed. <br>
	 * 			<code>false</code>  No dry run. Data will be removed.
	 *
	 * @return <code>true</code> 	if storage cleanup was started successfully. <br>
	 *         <code>false</code>  	if storage cleanup is already running.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *            {@link ErrorCodes#PARAMETER_INVALID}	if storage period is less than two and not -1. <br>
	 *            										if storage period in greater than 99. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurred.
	 */
	@WebMethod
	public boolean startStorageCleanup(
			@WebParam(name = "storagePeriod") @XmlElement(required = true) int storagePeriod,
			@WebParam(name = "dryRun") @XmlElement(required = true) boolean dryRun) throws KernelManagementWSFault {

		logger.info("startStorageCleanup request: storagePeriod=" + storagePeriod + "; dryRun=" + dryRun);

		hasPermission(KernelPermissions.SSMS_STORAGE_PERIOD_MANAGE, "startStorageCleanup");

		validateStoragePeriod(storagePeriod);

		try {
			boolean result = storagePeriodTaskManager.startDataRemoval(
					storagePeriod != -1 ? storagePeriod : kernelSettings.getStoragePeriod(), dryRun);
			logger.info(result == true ? "Start storage cleanup."
					: "Failed to start storage cleanup. Storage cleanup already running.");
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot start storage cleanup.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Stop the data removal.
	 *
	 * @return <code>true</code> 	if storage cleanup was stopped successfully. <br>
	 *         <code>false</code>  	if storage cleanup is not running.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurred.
	 */
	@WebMethod
	public boolean stopStorageCleanup() throws KernelManagementWSFault {

		logger.info("stopStorageCleanup request");

		hasPermission(KernelPermissions.SSMS_STORAGE_PERIOD_MANAGE, "stopStorageCleanup");

		try {
			boolean result = storagePeriodTaskManager.stopDataRemoval();
			logger.info(result == true ? "Stop storage cleanup."
					: "Failed to stop storage cleanup. Storage cleanup not running.");
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot stop storage cleanup.", e, ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Receive information if a cleanup task is currently running to remove data.
	 *
	 * @return <code>true</code> 	if a task is currently running. <br>
	 *         <code>false</code>	if no task is currently running.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurred.
	 */
	@WebMethod
	public boolean isStorageCleanupRunning() throws KernelManagementWSFault {

		logger.info("isStorageCleanupRunning request");

		hasPermission(KernelPermissions.SSMS_STORAGE_PERIOD_VIEW, "isStorageCleanupRunning");

		try {
			boolean result = storagePeriodTaskManager.isDataRemovalTaskRunning();
			logger.info(result == true ? "Storage cleanup is running." : "Storage cleanup is not running.");
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot determine if storage cleanup is running.", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Receive the combined informations about all data removals, done since the last SSMS start.
	 *
	 * @return A {@link StorageCleanupCombinedResult} object containing the combined informations about all data removals, done since the last SSMS start.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurred.
	 */
	@WebMethod
	public StorageCleanupCombinedResult getStorageCleanupCombinedStatistic() throws KernelManagementWSFault {

		logger.info("getStorageCleanupCombinedStatistic request");

		hasPermission(KernelPermissions.SSMS_STORAGE_PERIOD_VIEW, "getStorageCleanupCombinedStatistic");

		try {
			Map<String, Integer> internalResult = storagePeriodTaskManager.getCombinedStatistic();
			StorageCleanupCombinedResult result = convertToStorageCleanupCombinedResult(internalResult);
			logger.info("getStorageCleanupCombinedStatistic finished successfully.");
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get storage cleanup combined statistic.", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	/**
	 * Receive informations about the latest data removal.
	 *
	 * @return A {@link StorageCleanupNewestResult} object containing informations about the latest data removal.
	 *
	 * @throws KernelManagementWSFault
	 * <br>
	 *            {@link ErrorCodes#PERMISSION_DENIED} 	if the permission is denied. <br>
	 *            {@link ErrorCodes#GENERAL_ERROR} 		if an internal error occurred.
	 */
	@WebMethod
	public StorageCleanupNewestResult getStorageCleanupNewestStatistic() throws KernelManagementWSFault {

		logger.info("getStorageCleanupNewestStatistic request");

		hasPermission(KernelPermissions.SSMS_STORAGE_PERIOD_VIEW, "getStorageCleanupNewestStatistic");

		try {
			Map<String, StoragePeriodStatistic> internalResult = storagePeriodTaskManager.getNewestStatistic();
			StorageCleanupNewestResult result = convertToStorageCleanupNewestResult(internalResult);
			logger.info("getStorageCleanupNewestStatistic finished successfully.");
			return result;
		} catch (RuntimeException e) {
			throw generateErrorMessageAndLog("Error, cannot get storage cleanup newest statistic.", e,
					ErrorCodes.GENERAL_ERROR);
		}
	}

	private static void validateStoragePeriod(final int storagePeriod) throws KernelManagementWSFault {
		if ((storagePeriod < 2 && storagePeriod != -1) || storagePeriod > 99) {
			throw generateErrorMessageAndLog("Error, storage period (" + storagePeriod + ") is invalid.",
					ErrorCodes.PARAMETER_INVALID);
		}
	}

	private static StorageCleanupCombinedResult convertToStorageCleanupCombinedResult(
			final Map<String, Integer> internalResult) {
		List<StorageCleanupCombinedModuleResult> combinedModuleResults = new ArrayList<>();

		for (Entry<String, Integer> entry : internalResult.entrySet()) {
			combinedModuleResults.add(new StorageCleanupCombinedModuleResult(entry.getKey(), entry.getValue()));
		}

		return new StorageCleanupCombinedResult(combinedModuleResults);
	}

	private static StorageCleanupNewestResult convertToStorageCleanupNewestResult(
			final Map<String, StoragePeriodStatistic> internalResult) {
		List<StorageCleanupNewestModuleResult> newestModuleResults = new ArrayList<>();

		for (Entry<String, StoragePeriodStatistic> entry : internalResult.entrySet()) {
			StoragePeriodStatistic storagePeriodStatistic = entry.getValue();
			newestModuleResults.add(new StorageCleanupNewestModuleResult(entry.getKey(),
					storagePeriodStatistic.getAmountOfRemovedObjects(), storagePeriodStatistic.getStoragePeriod(),
					storagePeriodStatistic.isDryRun(), storagePeriodStatistic.getTime()));
		}

		return new StorageCleanupNewestResult(newestModuleResults);
	}

    /**Method ensures that given data end with "\r\n" or "\r" or "\n".
     * @param data The data for which the last bytes shall be checked.
     * <br>Note: The method assumes that the given data are not null and have a minimum length of 2.
     * @return true if data end with "\r\n" or "\r" or "\n", false otherwise
     */
    private static boolean endsWithCRLF(byte[] data) {
    	int len = data.length;
        if (data[len - 2] == 0x0D && data[len - 1] == 0x0A) {
            return true;
        }

        if (data[len - 1] == 0x0D) {
            return true;
        }

        if (data[len - 1] == 0x0A) {
            return true;
        }

        return false;
    }

	/**
	 * Add the postfix "\r\n" to the given contents.
	 * 
	 * @param contents
	 * 			The raw data.
	 *          <br>Note: The method assumes that the given data are not null.
	 * 
	 * @return The raw data extended with postfix "\r\n".
	 */
	private static byte[] addCrLfAsPostfix(byte[] contents) {
		byte[] crlf = new byte[] { 0x0D, 0x0A }; // '\r' = 0x0D, '\n' = 0x0A
		byte[] newData = new byte[contents.length + crlf.length];
		System.arraycopy(contents, 0, newData, 0, contents.length);
		System.arraycopy(crlf, 0, newData, contents.length, crlf.length);
		logger.info("Linefeed was added to the given data.");
		return newData;
	}
}