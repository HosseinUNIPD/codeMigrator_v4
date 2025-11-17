package com.kobil.ssms.kernel.logic;

public class Constants {

	private Constants() {
	}

	public static final String MONITORING_SEPERATOR = "##";
	public static final String MONITORING_COUNT = "Count";
	public static final String MONITORING_SEPERATOR_COUNT = MONITORING_SEPERATOR + MONITORING_COUNT;
	public static final String MONITORING_COUNTALL = "CountAll";
	public static final String MONITORING_ACCUMULATED = "Accumulated";
	public static final String MONITORING_START_TIME = "MONITORING_START_TIME";

	/**When the method's name starts with this prefix, the method can be performed without any authentication.
	 */
	public static final String RESTLOGIN_PREFIX_UNAUTHORIZED_METHOD = "_";
	public static final String RESTLOGIN_SESSION_ID = "sessionId";
	public static final String RESTLOGIN_METHOD_LOGIN = "login";
	public static final String RESTLOGIN_METHOD_LOGOUT = "logout";
	public static final String RESTLOGIN_METHOD_HELLO = "hello";
	public static final String SERVER_ADDR = "SERVER_ADDR";

	public static final String RESTLOGIN_SESSION_TIMEOUT = "sessionTimeout";

	/**Maximum count of characters, which a propertyKey can have (after trimming) 
	 */
	public static final int MAX_LENGTH_PROPERTY_KEY = 32;

	/**#34659: When a device wants to get a property, the length is restricted to 64000 bytes for software devices.
	 */
	public static final int MAX_LENGTH_GETPROPERTY_AST_SOFTWARE = 64000;

	/**#34659: When a device wants to get a property, the length is restricted to 1980 bytes for hardware devices.
	 */
	public static final int MAX_LENGTH_GETPROPERTY_AST_HARDWARE = 1980;
	
	/**#33729: DisplayData for hardware devices is limited to 256 bytes.
	 */
	public static final int MAX_LENGTH_DISPLAYDATA_HARDWARE = 256;

	/**#33729: DisplayData for software devices is limited to 62kB.
	 */
	public static final int MAX_LENGTH_DISPLAYDATA_SOFTWARE = 62000;
	
	public static final int MIN_LENGTH_SSMS_PASSWORD = 4;
	public static final int MAX_LENGTH_EMAIL = 32;
	public static final int MAX_LENGTH_PHONE = 32;
	public static final int MAX_LENGTH_OPERATOR_NAME = 64;
	public static final int MAX_LENGTH_TENANT_LOGIN_ID = 64;
	public static final int MAX_LENGTH_ORGANIZATION = 65;
	
	/**
	 * #SSMSMAINT-220: Timeout (in ms) the GUI is waiting for a query result in case of an user input dialog.
	 */
	public static final int GUI_FIND_TASK_TIMEOUT = 900;
	
	/**
	 * separator underscore
	 */
	public static final String SEP_US = "_";
	public static final String SEP_SEMI = ";";  	
	public static final String SEP_EQU = "="; 
	public static final String DOT = ".";

	public static final String OPERATOR = "ksOperator";	
	
	public static final String JPA_SEARCH_STR = "*";
	public static final char JPA_SEARCH_CHAR = '*';
	public static final char JPA_ESCAPE_CHAR = '\\';

	public static final String DEFAULT_SELECTED = JPA_SEARCH_STR;
	
	public static final String MASTER_TENANT = "MASTER";
	public static final String MASTER_SIGN = "(MASTER)";
	
	public static final String TENANT_ID = "ksTenantId";
	
	public static final String FORWARD_SLASH = "/";
	
	public static final String ERROR_CODE_TAG = "errorCode";
	public static final String SSMS_IN_NAMESPACE = ".ssms";
	
	/**
	 * Tracing constants
	 */
	public static final char END_CURLY_BRACKET = '}';
	public static final String TRACING_N_A = "n/a";
	public static final String TRACING_TYPE_TAG = "type";
	public static final String TRACING_URL = "URL";
	public static final String TRACING_STATUS_CODE = "Status code";
	public static final String TRACING_WARN_ATTR = "Warning";
	public static final String TRACING_ERROR_ATTR = "Error";
	public static final String TRACING_BACKGROUND_TASK_PREFIX = "ssms.backgroundTask.";
	public static final String TRACING_INFO_ATTR = TRACING_BACKGROUND_TASK_PREFIX + "information";
	public static final String TRACING_EXECUTING_DETAILS = TRACING_INFO_ATTR + ".executingDetails";
	public static final String TRACING_NOTIFICATION_STATE_NODE_ID = TRACING_INFO_ATTR + ".pushNotification.state.runningNode";
	public static final String TRACING_RECIPIENTS_NUMBER = TRACING_INFO_ATTR + "pushNotification.recipientsNumber";
	public static final String TRACING_TOTAL_REPORTING_ENTRIES_NUMBER = TRACING_INFO_ATTR +  ".reporting.totalEntriesNumber";
	public static final String TRACING_STORED_REPORTING_ENTRIES_NUMBER = TRACING_INFO_ATTR +  ".reporting.storedEntriesNumber";
	public static final String TRACING_TOTAL_AUDITING_ENTRIES_NUMBER = TRACING_INFO_ATTR +  ".auditing.totalEntriesNumber";
	public static final String TRACING_STORED_AUDITING_ENTRIES_NUMBER = TRACING_INFO_ATTR +  ".auditing.storedEntriesNumber";
	public static final String TRACING_TASK_ID = TRACING_INFO_ATTR + ".task.id";
	public static final String TRACING_TASK_NAME = TRACING_INFO_ATTR + ".task.name";
	public static final String TRACING_TENANT_ID = TRACING_INFO_ATTR + ".tenant.id";
	public static final String TRACING_RESOURCE_ID = TRACING_INFO_ATTR + ".resource.id";
	public static final String TRACING_TASK_ACTION = TRACING_INFO_ATTR + ".task.action";
	public static final String TRACING_FORCED_DEACTIVATIONS = TRACING_INFO_ATTR + ".device.forcedDeactivations";
	public static final String TRACING_EXPIRED_SESSIONS_NUMBER = TRACING_INFO_ATTR + ".expiredSessionsNumber";
	public static final String TRACING_DEVICE_ID = TRACING_INFO_ATTR + ".device.id";
	public static final String TRACING_REMOVED_TRANSACTIONS = TRACING_INFO_ATTR + ".transactions.removed";
	public static final String TRACING_READY_TRANSACTIONS = TRACING_INFO_ATTR + ".transactions.ready";
	public static final String TRACING_THREAD_ID = TRACING_INFO_ATTR + ".thread.id";
	public static final String TRACING_REMOVED_MESSAGES = TRACING_INFO_ATTR + ".messages.removed";	
	public static final String TRACING_RESOURCE_NAME = TRACING_INFO_ATTR + ".resource.name";
	public static final String TRACING_ROOT_SPAN_CONTEXT = TRACING_INFO_ATTR + ".RootSpanContext";
	public static final String TRACING_RESPONSE_RESULT = TRACING_INFO_ATTR + ".response.result";
	public static final String TRACING_RESPONSE_TASK_NAME = TRACING_INFO_ATTR + ".response.task.name";
	public static final String TRACING_RESPONSE_TASK_ID = TRACING_INFO_ATTR + ".response.task.id";
	public static final String TRACING_RESPONSE_RESOURCE_ID = TRACING_INFO_ATTR + ".response.resource.id";
	public static final String TRACING_RESPONSE_RESULT_CODE = TRACING_INFO_ATTR + ".response.result.code";
	public static final String TRACING_RESPONSE_MESSAGE = TRACING_INFO_ATTR + ".response.message";
	public static final String TRACING_UPLOADED_USERS = TRACING_INFO_ATTR + ".groups.import.uploadedUsers";
	public static final String TRACING_GROUP_NAME = TRACING_INFO_ATTR + ".groups.import.groupName";
	public static final String TRACING_IMPORT_STATUS = TRACING_INFO_ATTR + ".groups.import.status";
	public static final String TRACING_PUSH_NOTIFICATION_DEVICE_ID = TRACING_INFO_ATTR + ".push.notification.device.id";
	public static final String TRACING_PUSH_NOTIFICATION_USER_LOGIN_ID = TRACING_INFO_ATTR + ".push.notification.user.login.id";
	public static final String TRACING_PUSH_NOTIFICATION_ERROR = TRACING_INFO_ATTR + ".push.notification.error";
	public static final String TRACING_SYNC_PREFIX = "ssms.syncService.input.";
	public static final String TRACING_DESCRIPTION_SSMS_TASK_EXECUTION = "Ssms Task execution";
	public static final String TRACING_ANNOTATION_TENANT_ID = "tenantId";
	public static final String TRACING_ANNOTATION_INFORMATION = "information";
	public static final String TRACING_DESCRIPTION_SSMS_TASKS_SCHEDULING = "Ssms Tasks Scheduling";

	public static final String TRACING_TRANSACTION = "Database Transaction";
	public static final String TRACING_DB_TRANSACTION_PREFIX = "ssms.dbTransaction.";
	public static final String TRACING_DB_TRANSACTION_CLASS = "class";
	public static final String TRACING_DB_TRANSACTION_METHOD = "method";
	public static final String TRACING_DB_TRANSACTION_STATUS = "status";

	public static final String UNDERSCORE = "_";
	public static final String SPACE = " ";
	public static final String COLON = ":";

	/**
	 * @deprecated Giving correct SOAP-responses will be SSMS's default behaviour in future versions.
	 * 
	 * In certain cases (e.g. when authentication did not succeed) SSMS answered
	 * SOAP-requests with a http-redirection to a HTML page. SSMS must provide a
	 * correct SOAP-response containing a SOAP Fault in these cases. <br>
	 * To be backward-compatible, this new behaviour can be deactivated by
	 * setting the special variable "correctSoapResponse=false" in
	 * Administration--AdvancedSettings.specialVariables.
	 */
	@Deprecated
	public static final String SPECIAL_VAR_CORRECT_SOAP_RESPONSE = "correctSoapResponse";

	public static final String SPECIAL_VAR_ALLOW_DEFINE_GLOBAL_PIN = "allowDefineGlobalPin";
	
	public static final String METRICS_ENDPOINT = "/metrics";

	public static final int DEFAULT_FROM_FOR_RANGE_REQUESTS = 0;
	public static final int DEFAULT_LIMIT_FOR_RANGE_REQUESTS = 100;
	
	public static final int MAX_LIMIT_FOR_RANGE_REQUESTS = 10000;

	/**
	 * Pager constants
	 */
	public static final int AMOUNT_OF_PAGE_FOR_GETTING_FROM_DB = 10;

	/**
	 * ORACLE does not allow 1000+ parameters in the IN clause. The following exception appear:
	 * 		ORA-01795: maximum number of expressions in a list is 1000
	 */
	public static final int MAX_NUM_OF_EXPRESSIONS_IN_CLAUSE = 1000; 
}
