package org.example.application;


public enum TenantStatus {
    ACTIVE((byte) 0),
    INACTIVE((byte) 1);

    private byte code;

    TenantStatus(byte code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static TenantStatus valueOf(final byte code) {
        for (TenantStatus enumState : TenantStatus.values()) {
            if (enumState.getCode() == code) {
                return enumState;
            }
        }
        return null;
    }

}
