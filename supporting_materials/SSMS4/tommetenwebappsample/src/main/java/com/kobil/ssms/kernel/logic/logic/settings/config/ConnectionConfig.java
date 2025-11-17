package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;

import com.kobil.ssms.kernel.logic.logic.codec.Base64;
import com.kobil.ssms.kernel.logic.logic.codec.CorruptedCodeException;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.validators.NotNullOrEmptyString;

/**
 * 
 * @author tdesai
 *
 */
@XmlType
@XmlRootElement (name ="connection")
public class ConnectionConfig implements Cloneable, Serializable {

	private static final long serialVersionUID = 1L;

	public static final int DEFAULT_MANGEMENT_PORT = 8443;
	public static final int DEFAULT_SERVICES_PORT = 8445;
	
	private boolean tomcatEnableAJP = false;
	
	@NotNull(message = "{connection.config.port.notNull}")
	@DecimalMin(value = "1", message = "{connection.config.port.invalid}")
	@DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
	@Digits(fraction = 0, integer = 5, message = "{connection.config.port.invalid}")
	private int tomcatAJPPort = 8009;
	
	/**
	 * If this attribute is true, the AJP Connector will only start if the secret attribute is configured with a non-null, non-zero length value. 
	 * This attribute only controls whether the secret attribute is required to be specified for the AJP Connector to start. 
	 * It does not control whether workers are required to provide the secret. The default value is true. 
	 * This attribute should only be set to false when the Connector is used on a trusted network.
	 */
	private boolean tomcatAjpSecretRequired = false;
			
	/**
	 * Only requests from workers with this secret keyword will be accepted. The default value is null. This attribute must be specified with a non-null, 
	 * non-zero length value unless secretRequired is explicitly configured to be false. If this attribute is configured with a non-null, 
	 * non-zero length value then the workers must provide a matching value else the request will be rejected irrespective of the setting of secretRequired.
	 */
	private String tomcatAjpSecret = null;
	
	private String encryptedTomcatAjpSecret = null;
	
	private String decryptedTomcatAjpSecret = null;
	
	@NotNullOrEmptyString(message = "{connection.config.mgtWebAppName.notNull}")
	private String mgtWebAppName = "ssms-gui";
	
	@NotNull(message = "{connection.config.port.notNull}")
	@DecimalMin(value = "1", message = "{connection.config.port.invalid}")
	@DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
	@Digits(fraction = 0, integer = 5, message = "{connection.config.port.invalid}")
	private int mgtWebAppPort = DEFAULT_MANGEMENT_PORT;
	
	@NotNullOrEmptyString(message = "{connection.config.svcWebAppName.notNull}")
	private String svcWebAppName = "ssms-services";
	
	@NotNull(message = "{connection.config.port.notNull}")
	@DecimalMin(value = "1", message = "{connection.config.port.invalid}")
	@DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
	@Digits(fraction = 0, integer = 5, message = "{connection.config.port.invalid}")
	private int svcWebAppPort = DEFAULT_SERVICES_PORT;
	
	@NotNull(message = "{connection.config.port.notNull}")
	@DecimalMin(value = "1", message = "{connection.config.port.invalid}")
	@DecimalMax(value = "65535", message = "{connection.config.port.invalid}")
	@Digits(fraction = 0, integer = 5, message = "{connection.config.port.invalid}")
	private int externalServicesSecurePort = 443;
	
	@NotNullOrEmptyString(message = "{connection.config.ciphers.notNull}")
	private String ciphers = "TLS_RSA_WITH_AES_256_CBC_SHA, "
			+ "TLS_RSA_WITH_AES_256_CBC_SHA256,"
			+ " TLS_RSA_WITH_AES_128_CBC_SHA";

	private boolean enableSessionCookiePath = false;
	
	private String sessionCookiePath = "/";
	
	@NotNullOrEmptyString(message = "{connection.config.uriEncoding.notNull}")
	private String uriEncoding = "UTF-8";
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	public boolean isTomcatEnableAJP() {
		return tomcatEnableAJP;
	}

	public void setTomcatEnableAJP(boolean tomcatEnableAJP) {
		this.tomcatEnableAJP = tomcatEnableAJP;
	}

	public int getTomcatAJPPort() {
		return tomcatAJPPort;
	}

	public void setTomcatAJPPort(int tomcatAJPPort) {
		this.tomcatAJPPort = tomcatAJPPort;
	}

	public boolean isTomcatAjpSecretRequired() {
		return tomcatAjpSecretRequired;
	}

	public void setTomcatAjpSecretRequired(boolean tomcatAjpSecretRequired) {
		this.tomcatAjpSecretRequired = tomcatAjpSecretRequired;
	}

	@XmlTransient
	public String getTomcatAjpSecret() {
		return tomcatAjpSecret;
	}

	public void setTomcatAjpSecret(String tomcatAjpSecret) {
		this.tomcatAjpSecret = tomcatAjpSecret;
	}

	public String getEncryptedTomcatAjpSecret() {
		return encryptedTomcatAjpSecret;
	}

	public void setEncryptedTomcatAjpSecret(String encryptedTomcatAjpSecret) {
		this.encryptedTomcatAjpSecret = encryptedTomcatAjpSecret;
	}

	@XmlTransient
	public String getDecryptedTomcatAjpSecret() throws DatabaseDecryptionException, CorruptedCodeException {
		if (encryptedTomcatAjpSecret != null && encryptedTomcatAjpSecret.isEmpty() == false) {
			decryptedTomcatAjpSecret = new String(
					DatabaseEncryption.decryptDbData(Base64.decode(encryptedTomcatAjpSecret)), StandardCharsets.UTF_8);
		}

		return decryptedTomcatAjpSecret;
	}

	public String getMgtWebAppName() {
		return mgtWebAppName;
	}

	public void setMgtWebAppName(String mgtWebAppName) {
		this.mgtWebAppName = mgtWebAppName;
	}

	public int getMgtWebAppPort() {
		return mgtWebAppPort;
	}

	public void setMgtWebAppPort(int mgtWebAppPort) {
		this.mgtWebAppPort = mgtWebAppPort;
	}

	public String getSvcWebAppName() {
		return svcWebAppName;
	}

	public void setSvcWebAppName(String svcWebAppName) {
		this.svcWebAppName = svcWebAppName;
	}

	public int getSvcWebAppPort() {
		return svcWebAppPort;
	}

	public void setSvcWebAppPort(int svcWebAppPort) {
		this.svcWebAppPort = svcWebAppPort;
	}

	public int getExternalServicesSecurePort() {
		return externalServicesSecurePort;
	}

	public void setExternalServicesSecurePort(int externalServicesSecurePort) {
		this.externalServicesSecurePort = externalServicesSecurePort;
	}

	public String getCiphers() {
		return ciphers;
	}

	public void setCiphers(String ciphers) {
		this.ciphers = ciphers;
	}

	public boolean isEnableSessionCookiePath() {
		return enableSessionCookiePath;
	}

	public void setEnableSessionCookiePath(boolean enableSessionCookiePath) {
		this.enableSessionCookiePath = enableSessionCookiePath;
	}
	
	public String getSessionCookiePath() {
		return sessionCookiePath;
	}

	public void setSessionCookiePath(String sessionCookiePath) {
		this.sessionCookiePath = sessionCookiePath;
	}

	public String getUriEncoding() {
		return uriEncoding;
	}

	public void setUriEncoding(String uriEncoding) {
		this.uriEncoding = uriEncoding;
	}

	@Override
	public String toString() {
		return "ConnectionConfig [tomcatEnableAJP=" + tomcatEnableAJP + ", tomcatAJPPort=" + tomcatAJPPort
				+ ", tomcatAjpSecretRequired=" + tomcatAjpSecretRequired + ", mgtWebAppName=" + mgtWebAppName
				+ ", mgtWebAppPort=" + mgtWebAppPort + ", svcWebAppName=" + svcWebAppName + ", svcWebAppPort=" + svcWebAppPort
				+ ", externalServicesSecurePort=" + externalServicesSecurePort + ", ciphers=" + ciphers
				+ ", enableSessionCookiePath=" + enableSessionCookiePath + ", sessionCookiePath=" + sessionCookiePath
				+ ", uriEncoding=" + uriEncoding + "]";
	}

}
