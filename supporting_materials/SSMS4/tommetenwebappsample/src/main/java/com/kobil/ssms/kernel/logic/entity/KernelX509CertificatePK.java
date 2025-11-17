package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The primary key class for the kernel_x509certificates database table.
 * 
 * @author Alberstadt
 * 
 */
@Embeddable
public class KernelX509CertificatePK implements Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull
	@Size(max = 255)
	private String issuerDN;

	@NotNull
	@Size(max = 32)
	private String certSN;

	public KernelX509CertificatePK() {
    }

    public KernelX509CertificatePK(String issuerDN, String certSN) {
		this.issuerDN = issuerDN;
		this.certSN = certSN;
	}
	
	public String getIssuerDN() {
		return issuerDN;
	}

	public void setIssuerDN(String issuerDN) {
		this.issuerDN = issuerDN;
	}

	public String getCertSN() {
		return certSN;
	}

	public void setCertSN(String certSN) {
		this.certSN = certSN;
	}
	
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof KernelX509CertificatePK)) {
			return false;
		}
		KernelX509CertificatePK castOther = (KernelX509CertificatePK)other;
		return 
			this.issuerDN.equals(castOther.issuerDN)
			&& this.certSN.equals(castOther.certSN);

    }
    
	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.issuerDN.hashCode();
		hash = hash * prime + this.certSN.hashCode();
		return hash;
    }

}
