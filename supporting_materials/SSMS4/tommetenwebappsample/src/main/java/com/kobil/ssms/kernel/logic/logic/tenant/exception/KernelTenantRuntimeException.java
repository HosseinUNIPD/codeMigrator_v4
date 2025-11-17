package com.kobil.ssms.kernel.logic.logic.tenant.exception;

public class KernelTenantRuntimeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private KernelTenantRuntimeException.ErrorCode errorCode;

    public enum ErrorCode {
        OK(0),
        GENERAL_ERROR(1),
        TENANT_ID_NOT_FOUND(2),
        TENANT_KS_ID_NOT_FOUND(3),
        TENANT_NOT_FOUND(4),
        MASTER_TENANT_NOT_FOUND(5),
        DEFAULT_TENANT_NOT_FOUND(6),
        TENANT_NOT_INITIALIZED(7),
        TENANT_PASSIVE(8),
        TENANT_SUSPENDED(9);

        private int id;

        private ErrorCode(int id) {
            this.id = id;
        }

        public int getID() {
            return id;
        }

        static ErrorCode findBy(KernelTenantException.ErrorCode errorCode) {
            for (ErrorCode value : values()) {
                if (value.name().equalsIgnoreCase(errorCode.name())) {
                    return value;
                }
            }
            return GENERAL_ERROR;
        }
    }

    public KernelTenantRuntimeException(KernelTenantRuntimeException.ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public KernelTenantRuntimeException(KernelTenantRuntimeException.ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public KernelTenantRuntimeException(KernelTenantException.ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = ErrorCode.findBy(errorCode);
    }

    public KernelTenantRuntimeException.ErrorCode getErrorCode() {
        return errorCode;
    }
}
