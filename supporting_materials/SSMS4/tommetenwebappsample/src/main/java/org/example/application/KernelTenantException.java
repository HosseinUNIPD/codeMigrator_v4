package org.example.application;

/**
 * Exception is thrown, if an error occurs directly in the kernel tenant logic.
 */
public class KernelTenantException extends Exception {

    private static final long serialVersionUID = 1L;

    public enum ErrorCode {
        OK(0),
        GENERAL_ERROR(1),
        ADDING_TENANT_FAILED(2),
        DELETING_TENANT_FAILED(3),
        INVALID_TENANT_ID(4),
        TENANT_NOT_FOUND(5),
        DEFAULT_TENANT_ALREADY_EXIST(6),
        TENANT_ALREADY_EXIST(7),
        TENANT_DELETION_PROHIBITED(8),
        FILTER_INVALID(9),
        TENANT_ALREADY_ACTIVED(10),
        TENANT_SUSPENDED(11),
        TENANT_PASSIVE(12),
        INVALID_EMAIL(13),
        INVALID_CONTACT_PHONE(14),
        INVALID_PASS_PHRASE(15),
        PASS_PHRASES_NOT_SAME(16),
        INVALID_CA_KEY_STORE(17),
        INVALID_COMMON_NAME(18),
        INVALID_ORGANIZATION(19),
        INVALID_COUNTRY_CODE(20),
        INVALID_NEW_TENANT_ID(21),
        MASTER_MUST_BE_SHARED(22),
        INVALID_TENANT_ACCESS(23),
        NOT_ACTIVE_TENANT_CANNOT_BE_DEFAULT(24),
        ORDER_FIELD_INVALID(25),
        FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS(26);

        private int id;

        private ErrorCode(int id) {
            this.id = id;
        }

        public int getID() {
            return id;
        }
    }

    private ErrorCode errorCode;


    public KernelTenantException(String message) {
        super(message);
        this.errorCode = ErrorCode.GENERAL_ERROR;
    }

    public KernelTenantException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public KernelTenantException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
