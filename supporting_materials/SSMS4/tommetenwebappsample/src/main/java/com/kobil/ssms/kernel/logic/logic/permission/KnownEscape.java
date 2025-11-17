package com.kobil.ssms.kernel.logic.logic.permission;

public class KnownEscape {
	/**
	 * The Management login certificate will be X509 verified, but will always get a Super Admin Role 
	 * 
	 */
	public final static String ESCAPE_SUPER_ADMIN_CERT = "SUPER_ADMIN_CERT";
	/**
	 * 
	 * If set the licence restrictions will be ignored, but NOT for TRANSACTION_QUEUEING
	 */
	public final static String ESCAPE_LICENCES = "LICENCES";
	/**
	 * 
	 * If set the licence restrictions will be ignored TRANSACTION_QUEUEING licence
	 */
	public final static String ESCAPE_LICENCES_TRANSASCTION_QUEUEING = "LICENCES_TRANSACTION_QUEUEING";
	/**
	 * 
	 *  If set the licence upload file restrictions will be ignored
	 */
	public final static String ESCAPE_LICENCES_IMPORT_CHECK = "LICENCES_IMPORT_CHECK";
	/**
	 * 
	 * The ASM Activation Code will not be deleted after use.
	 */
	public final static String ESCAPE_DELETE_ASM_ACTIVATION_CODE = "ASM_ACTIVATION_CODE";
	
	/**
	 * 
	 *  If set, SSMS will accept commands AppBinding/AppStartup/AppReactivation on noSSL-connections.
	 */
	public final static String ESCAPE_ASM_CHECK_FOR_SSL_CONNECTION = "ASM_SSL_CONNECTION";
	
	/**
	 * 
	 *  If set, SSMS will NOT send an acknowledgment to a received transaction response.
	 */
	public final static String ESCAPE_ASM_SEND_TRANSACTION_ACKNOWLEDGMENT = "ASM_SEND_TRANSACTION_ACKNOWLEDGMENT";
	
	/**
	 * 
	 *  If set, SSMS will NOT check the digest of the app.
	 */
	public final static String ESCAPE_ASM_APP_VERSION_DIGEST_CHECK = "ASM_APP_VERSION_DIGEST_CHECK";

	/**
	 * 
	 *  If set, you can view the DB Statistics with hibernate-jconsole
	 */
	public final static String DB_STATISTICS = "DB_STATISTICS";
	/**
	 * 
	 *  This is only used in portal ast lib. If set portal Lib SOAP will accept all Hosts and certificates.
	 */
	public final static String HOST_TRUST_ALL = "TRUST_ALL";
	
	/**
	 * When getting only permitted actions in FCM, all actions will be returned.
	 */
	public final static String FCM_ACTIONS_ALL = "FCM_ACTIONS_ALL";
	
	/**
	 * Ignoring the role check when checking the permission for executing an FCM action.
	 */
	public final static String FCM_ACTIONS_ROLE_ALWAYS_PERMITTED = "FCM_ACTIONS_ROLE_ALWAYS_PERMITTED";
	
	/**
	 * Display button for sending push notifications.
	 */
	public final static String DISPLAY_SEND_PUSH_NOTIFICATION_BUTTON = "DISPLAY_SEND_PUSH_NOTIFICATION_BUTTON";
	
	/**
	 * 
	 * If set, the RestLoginFilter is not restricted to a certain SSL-port.
	 */
	public final static String ALLOW_REST_LOGIN_NOSSL = "ALLOW_REST_LOGIN_NOSSL";
}
