package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.AssertTrue;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.validator.constraints.Range;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.util.SaltEncryption;
import com.kobil.ssms.kernel.logic.logic.validators.AllowedIpAddressValidator;
import com.kobil.ssms.kernel.logic.logic.validators.SaveSetupTask;

@XmlType
@XmlRootElement(name = "Setup")
public class SetupConfig implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(SetupConfig.class);

	@Deprecated
	private String password = "";

	private String encryptedPassword;

	private String decryptedPassword;

	@Range(groups = { SaveSetupTask.class }, min = 1, max = 65535, message = "{setup.bean.port}")
	private int port = 9000;

	private Set<String> ipAddresses = new HashSet<String>(); // if null accept all incoming IP Addresses

	@AssertTrue(groups = { SaveSetupTask.class }, message = "{setup.bean.allowedIpAddresses}")
	public boolean isIpAddressesValid() {

		if (ipAddresses.isEmpty()) {
			return true;
		}

		for (String ipAddress : ipAddresses) {

			if (AllowedIpAddressValidator.containsInvalidCharacter(ipAddress)) {
				return false;
			}

			if (!AllowedIpAddressValidator.validateIpAddress(ipAddress.trim())) {
				return false;
			}
		}

		return true;
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	@Deprecated
	public String getPassword() {
		return password;
	}

	@Deprecated
	public void setPassword(String password) {
		this.password = password;
	}

	public int getPort() {
		return port;
	}

	public void setPort(int port) {
		this.port = port;
	}

	public Set<String> getIpAddresses() {
		return ipAddresses;
	}

	public void setIpAddresses(Set<String> ipAddresses) {
		this.ipAddresses = ipAddresses;
	}

	public String getEncryptedPassword() {
		return encryptedPassword;
	}

	public void setEncryptedPassword(String encryptedPassword) {
		this.encryptedPassword = encryptedPassword;
	}

	@XmlTransient
	public String getDecryptedPassword() {

		if (encryptedPassword != null && !encryptedPassword.trim().isEmpty()) {
			try {
				decryptedPassword = SaltEncryption.decryptData(encryptedPassword);
			} catch (LogicLayerInternalErrorException e) {
				logger.error("Cannot decrypt CU password.", e);
				throw new RuntimeException("Cannot decrypt CU password.", e);
			}
		}

		return decryptedPassword;
	}

}