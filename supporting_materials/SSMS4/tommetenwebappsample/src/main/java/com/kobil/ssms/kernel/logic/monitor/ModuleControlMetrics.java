package com.kobil.ssms.kernel.logic.monitor;

import com.kobil.ssms.kernel.logic.Constants;

public class ModuleControlMetrics {
	
	private ModuleControlMetrics() {
	}
	
	public static final String SSMS_VERSION = "SSMS-Version";
	public static final String NODE_STARTED_ON = "Node started on";
	public static final String SYSTEM_DEFAULT_LANGUAGE = "System Default Language";
	public static final String SYSTEM_DEFAULT_CHARSET = "System Default Charset";
	public static final String SYSTEM_TIME = "System Time";
	public static final String DB_LAST_CONNECTION_TEST_FAILURE = "DB-LastConnectionTestFailure";
	public static final String INSTALL_PATH = "Install Path";
	public static final String CONFIGURATION_PATH = "Configuration Path";
	public static final String TASK_POOL_POOL_SIZE = "TaskPool-PoolSize";
	public static final String TASK_POOL_POOL_ONE_SHOT_TASK_SIZE = "TaskPool-OneShotTask-PoolSize";
	public static final String TASK_POOL_LARGEST_POOL_SIZE = "TaskPool-LargestPoolSize";
	public static final String TASK_POOL_ONE_SHOT_TASK_LARGEST_POOL_SIZE = "TaskPool-OneShotTask-LargestPoolSize";
	public static final String SYSTEM_PROPERTIES = "System Properties";
	public static final String DB_THREAD_POOL_SIZE = "DB-ThreadPoolSize";
	public static final String AVAILABLE_PROCESSORS = "Available Processors";
	public static final String DB_POOL_NAME = "DB-Pool-Name";
	public static final String MAX_MEMORY = "Max. Memory" + Constants.MONITORING_SEPERATOR_COUNT;
	public static final String TOTAL_MEMORY = "Total Memory" + Constants.MONITORING_SEPERATOR_COUNT;
	public static final String FREE_MEMORY = "Free Memory" + Constants.MONITORING_SEPERATOR_COUNT;
	public static final String TOTAL_FREE_MEMORY = "Total Free Memory" + Constants.MONITORING_SEPERATOR_COUNT;
	public static final String ACTIVE_THREADS = "Active Threads" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String DB_NUM_BUSY_CONNECTIONS = "DB-NumBusyConnections" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String DB_NUM_IDLE_CONNECTIONS = "DB-NumIdleConnections" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String DB_NUM_CONNECTIONS = "DB-NumConnections" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String DB_NUM_USER_POOLS = "DB-NumUserPools" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String DB_THREAD_POOL_NUM_ACTIVE_THREADS = "DB-ThreadPoolNumActiveThreads" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_ACTIVE = "TaskPool-Active" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_ONE_SHOT_TASK_ACTIVE = "TaskPool-OneShotTask-Active" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_COMPLETED_TASK = "TaskPool-CompletedTask" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_ONE_SHOT_TASK_COMPLETED_TASK = "TaskPool-OneShotTask-CompletedTask" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_TASK = "TaskPool-Task" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String TASK_POOL_ONE_SHOT_TASK = "TaskPool-OneShotTask" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;

	public static final String DEPLOYED_VERSION = "Deployed-Version";
	public static final String SCM_VERSION = "SCM-Version";
	public static final String BUILT_ON = "Built-On";
	public static final String REPORT_BUFFER_ENTRIES = "ReportBufferEntries" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String REPORT_BUFFER_SKIPPED_REPORTS = "ReportBufferSkippedReports" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNT;
	public static final String CURRENT_SESSION = "CurrentSession" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNTALL;
	public static final String CURRENT_LOGIN_OTP = "CurrentLoginOtp" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_COUNTALL;
	public static final String ACTIVATIONS = "Activations" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String TRANSACTIONS = "Transactions" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String CANCEL_TRANSACTIONS = "CancelTransactions" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String DISPLAY_MESSAGES= "DisplayMessages" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGINS = "SoapLogins" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGINS_SUCCESS_LOCAL = "SoapLoginsSuccessLocal" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGINS_SUCCESS_REMOTE = "SoapLoginsSuccessRemote" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGINS_FORWARDED = "SoapLoginsForwarded" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String APP_LOGINS = "AppLogins" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String AST_LOGINS_STEP1 = "AstLoginsStep1" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String AST_LOGINS_STEP2= "AstLoginsStep2" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String AST_LOGOFFS = "AstLogoffs" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGOFF_DEVICE = "SOAPLogoffDevice" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SOAP_LOGOFF_USER = "SOAPLogoffUser" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SET_PROPERTIES = "SetProperties" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String GET_PROPERTIES = "GetProperties" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String TRANSACTIONS_FAILED_ON_SESSION_DISPOSE = "TransactionsFailedOnSessionDispose" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String TRANSACTIONS_FAILED_WHILE_SENDING = "TransactionsFailedWhileSending" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String TRANSACTIONS_FAILED_BY_UNEXPECTED_CLIENT_IDLE = "TransactionsFailedByUnexpectedClientIdle" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String WAITING_LIST_UPDATES_FAILED_AFTER_SENDING_FAILED = "WaitingListUpdatesFailedAfterSendingFailed" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String DISPLAY_MESSAGES_DISCARDED_ON_SESSION_DISPOSE = "DisplayMessagesDiscardedOnSessionDispose" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String DISPLAY_MESSAGES_FAILED_WHILE_SENDING = "DisplayMessagesFailedWhileSending" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String CONNECTION_LOST_TO_CLIENT = "ConnectionLostToClient" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String GIVEDIRECTIONS_FAILED_WHILE_SENDING = "GiveDirectionsFailedWhileSending" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String DUPLICATE_REQUEST_RECEIVED = "DuplicateRequestReceived" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String DUPLICATE_CLIENT_BID_WITHOUT_KNOWN_RESPONSE = "DuplicateClientBidWithoutKnownResponse" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SERVER_IDLE_ON_DUPLICATE_REQUEST = "ServerIdleOnDuplicateRequest" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String RECONNECT_VIA_DUPLICATE_REQUEST_FAILED = "ReconnectViaDuplicateRequestFailed" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String FAILED_TO_OBTAIN_LOCK_FOR_RECONNECT_VIA_DUPLICATE_REQUEST = "FailedToObtainLockForReconnectViaDuplicateRequest" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String RECONNECTED_VIA_DUPLICATE_REQUEST = "ReconnectedViaDuplicateRequest" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String RECONNECTED_VIA_CLIENT_IDLE = "ReconnectedViaClientIdle" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String INVALID_CRYPTO_COUNTER_IN_CLIENT_REQUEST = "InvalidCryptoCounterInClientRequest" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String INVALID_CRYPTO_COUNTER_IN_SERVER_RESPONSE = "InvalidCryptoCounterInServerResponse" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String FAILED_TO_OBTAIN_LOCK_FOR_SESSION_DISPOSAL = "FailedToObtainLockForSessionDisposal" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String REQUEST_RECEIVED_ON_WRONG_NODE = "RequestReceivedOnWrongNode" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String SENDING_FAILED_WITHOUT_ASYNC = "SendingFailedWithoutAsync" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String APP_STARTUP_NOT_PROCESSED_DURING_LOGIN = "AppStartupNotProcessedDuringLogin" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String APP_STARTUP_PROCESSED_TOO_LONG_AGO = "AppStartupProcessedTooLongAgo" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
	public static final String ENTRIES_REMOVED_FROM_CLUSTER_STORAGE = "EntriesRemovedFromClusterStorage" + Constants.MONITORING_SEPERATOR + Constants.MONITORING_ACCUMULATED;
}
