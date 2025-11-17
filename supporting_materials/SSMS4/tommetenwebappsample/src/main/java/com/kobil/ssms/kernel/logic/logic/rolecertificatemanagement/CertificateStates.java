package com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement;

/**
 * 
 * @author Simon Kulessa
 */
public enum CertificateStates {

    PRODUCED("cert.state.produced"),
    DELIVERED("cert.state.delivered");

    private String value;

    private CertificateStates(final String key) {
        this.value = key;
    }

    public String getKey() {
        return this.value;
    }

}
