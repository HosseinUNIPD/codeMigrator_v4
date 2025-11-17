package com.kobil.ssms.kernel.logic.logic.rolepermission;

/**
 * 
 * @author Roman Trenda
 */
public class RolePermissionLogicException extends Exception {

	private static final long serialVersionUID = 1L;

	public static enum RolePermissionErrorCode {
		OK(0),
		GENERAL_ERROR(1),
		NON_UNIQUE_RESULT(2),
		ENTITY_EXISTS(3),
		ROLE_EXISTS(4),
		ROLE_ASSIGNED(5),
		ROLE_NAME_MISSING(6),
		NEW_ROLE_NAME_MISSING(7),
		ROLE_DOES_NOT_EXIST(8),
		NEW_ROLE_NAME_EXISTS(9),
		MISSING_PARAMETER(11),
		ADDING_ROLE_FAILED(12),
		DELETE_SYSTEMROLE_FORBIDDEN(13),
		ACTIVATE_ROLE_FAILED(14),
		DEACTIVATE_ROLE_FAILED(15),
		DELETE_ROLE_FAILED(16),
		ROLE_ASSIGNED_CERTIFICATE(17),
		ROLE_ALREADY_ACTIVE(18),
		ROLE_ALREADY_DEACTIVE(19),
		ROLE_PERMISSION_ALREADY_EXIST(20),
		ROLE_IS_NOTACTIVE(21),
		ADD_ROLE_PERMISSION_FAILED(22),
		ROLE_HAS_ASSIGNED_PERMISSIONS(23),
		DELETE_ROLE_IS_USERROLE_FORBIDDEN(24),
		DEACTIVATE_ROLE_IS_USERROLE_FORBIDDEN(25),
		SYSTEM_ROLE_MUST_HAVE_ACCESS_TO_ALL_USERS(26),
		ROLE_HAS_ASSIGNED_USERS(27),
		ROLE_NAME_TOO_LONG(28),
		FAILED_LOADING_FILE(29),
		FAILED_CREATING_EXPORT_DATA(30),
		ROLE_PERMISSION_IMPORT_FAILED(31),
		ROLE_NAME_TOO_SHORT(32),
		ROLE_NAME_INVALIED(33)
		;

		private int id;

		private RolePermissionErrorCode(int id) {
			this.id=id;
		}
		
		public int getID() {
			return id;
		}
	}
	
	private RolePermissionErrorCode errorCode;

	public RolePermissionLogicException(RolePermissionErrorCode errorCode) {
		super();
		this.errorCode = errorCode;
	}

	public RolePermissionLogicException(RolePermissionErrorCode errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public RolePermissionLogicException(RolePermissionErrorCode errorCode, String message, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public RolePermissionErrorCode getErrorCode() {
		return errorCode;
	}
}
