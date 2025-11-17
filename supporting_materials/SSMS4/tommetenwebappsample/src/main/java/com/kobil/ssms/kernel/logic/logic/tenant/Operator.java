package com.kobil.ssms.kernel.logic.logic.tenant;

import java.io.Serializable;

public class Operator implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5152660274436094248L;

	private String commonName;
	
	private String organization;
	
	private String countryCode;
	
	private String passPhrase;

	private String confirmPassPhrase;

	private String email;
	
	private String phone;
	
	private String transportKeyPassPhrase;

	private String caKeyStorePassphrase;
	
	public String getCommonName() {
		return commonName;
	}
	
	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}
	
	public String getOrganization() {
		return organization;
	}

	public String getCountryCode() {
		return countryCode;
	}
	
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	
	public String getPassPhrase() {
		return passPhrase;
	}

	public String getConfirmPassPhrase() {
		return confirmPassPhrase;
	}

	public String getEmail() {
		return email;
	}
	
	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
	
	public String getTransportKeyPassPhrase() {
		return transportKeyPassPhrase;
	}

	public void setTransportKeyPassPhrase(String transportKeyPassPhrase) {
		this.transportKeyPassPhrase = transportKeyPassPhrase;
	}
	
	public String getCaKeyStorePassphrase() {
		return caKeyStorePassphrase;
	}
	
	public void setCaKeyStorePassphrase(String caKeyStorePassphrase) {
		this.caKeyStorePassphrase = caKeyStorePassphrase;
	}
	
	public void setOrganization(String organization) {
		this.organization = organization;
	}
	
	public void setPassPhrase(String passPhrase) {
		this.passPhrase = passPhrase;
	}

	public void setConfirmPassPhrase(String confirmPassPhrase) {
		this.confirmPassPhrase = confirmPassPhrase;
	}
	
	public void setEmail(String email) {
		this.email = email;
	}
}