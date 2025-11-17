package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.Serializable;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.util.SaltEncryption;

/**
 * @author Tarana Desai, FlexSecure GmbH (Kobil Group)
 * @author Christian Valentin, FlexSecure GmbH (Kobil Group)
 *
 */

@XmlType
@XmlRootElement (name ="database")
public class DatabaseConfig implements Cloneable, Serializable {
	
	private static final long serialVersionUID = 1L;
	
	public static final String DEFAULT_HOST_NAME = "127.0.0.1";
	public static final String DEFAULT_DATABASE_NAME = "ssms_db";
	public static final String DEFAULT_USER_NAME = "root";

	private boolean databaseConfigured = false;

	private boolean isInstallationHeadless = false;

	@NotNull(message = "{database.config.databaseType.notNull}")
	private String databaseType = DatabaseTypes.MYSQL.name();
	
	@NotNull(message = "{database.config.databaseName.notNull}")
	private String databaseName = DEFAULT_DATABASE_NAME;
	
	@NotNull(message = "{database.config.ipAddress.notNull}")
	private String ipAddress = DEFAULT_HOST_NAME;
	
	@NotNull(message = "{database.config.port.notNull}")
	@DecimalMin(value = "1", message = "{database.config.port.invalid}")
	@DecimalMax(value = "65535", message = "{database.config.port.invalid}")
	@Digits(fraction = 0, integer = 5, message = "{database.config.port.invalid}")
	private int port = DatabaseTypes.MYSQL.getDefaultPort();
	
	private boolean jdbcURLDirect = false;
	
	private String jdbcURL = null;
	
	private String additionalParameters = DatabaseTypes.MYSQL.getAdditionalParameters();
	
	private String jpaHibernateProperties;
	
	@NotNull(message = "{database.config.msgUserName.notNull}")
	private String mgtUserName = DEFAULT_USER_NAME;
	
	@Size(min = 0, message = "{database.config.mgtPassword.invalid}")
	private String mgtPassword;
	
	private String encryptedMgtPassword;
	
	private String decryptedMgtPassword;

	private String encryptedAdminPassword;

	private String decryptedAdminPassword;

	public String getEncryptedAdminPassword() {
		return encryptedAdminPassword;
	}

	public void setEncryptedAdminPassword(String encryptedAdminPassword) {
		this.encryptedAdminPassword = encryptedAdminPassword;
	}

	public boolean isInstallationHeadless() {
		return isInstallationHeadless;
	}

	public void setInstallationHeadless(boolean installationHeadless) {
		isInstallationHeadless = installationHeadless;
	}

	@NotNull(message = "{database.config.svcUserName.notNull}")
	private String svcUserName = DEFAULT_USER_NAME;
	
	@Size(min = 0, message = "{database.config.svcPassword.invalid}")
	private String svcPassword;	
	
	private String encryptedSvcPassword;
	
	private String decryptedSvcPassword;

	@NotNull(message = "{database.config.adminName.notNull}")
	private String adminName = DEFAULT_USER_NAME;

	private String databaseEncryptionKey;

	@Size(min = 0, message = "{database.config.adminPassword.invalid}")
	private String adminPassword;

	MgtDbConnectionPoolConfig mgtConPoolConfig = new MgtDbConnectionPoolConfig();
	SvcDbConnectionPoolConfig svcConPoolConfig = new SvcDbConnectionPoolConfig();

	public MgtDbConnectionPoolConfig getMgtConPoolConfig() {
		return mgtConPoolConfig;
	}

	public void setMgtConPoolConfig(MgtDbConnectionPoolConfig mgtConPoolConfig) {
		this.mgtConPoolConfig = mgtConPoolConfig;
	}

	public SvcDbConnectionPoolConfig getSvcConPoolConfig() {
		return svcConPoolConfig;
	}

	public void setSvcConPoolConfig(SvcDbConnectionPoolConfig svcConPoolConfig) {
		this.svcConPoolConfig = svcConPoolConfig;
	}

	@Override
	public Object clone() throws CloneNotSupportedException {
		DatabaseConfig databaseConfigClone = (DatabaseConfig) super.clone();
		databaseConfigClone.mgtConPoolConfig = (MgtDbConnectionPoolConfig) databaseConfigClone.getMgtConPoolConfig().clone();
		databaseConfigClone.svcConPoolConfig = (SvcDbConnectionPoolConfig) databaseConfigClone.getSvcConPoolConfig().clone();
		return databaseConfigClone;
	}
	 
	public String getDatabaseType() {
		return databaseType;
	}
	
	public void setDatabaseType(String databaseType) {
		this.databaseType = databaseType;
	}
	
	public String getDatabaseName() {
		return databaseName;
	}
	
	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}
	
	public String getIpAddress() {
		return ipAddress;
	}
	
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	
	public String getDatabaseEncryptionKey() {
		return databaseEncryptionKey;
	}

	public void setDatabaseEncryptionKey(String databaseEncryptionKey) {
		this.databaseEncryptionKey = databaseEncryptionKey;
	}
	
	public int getPort() {
		return port;
	}
	
	public void setPort(int port) {
		this.port = port;
	}

	public boolean isJdbcURLDirect() {
		return jdbcURLDirect;
	}

	public void setJdbcURLDirect(boolean jdbcURLDirect) {
		this.jdbcURLDirect = jdbcURLDirect;
	}

	public String getJdbcURL() {
		return jdbcURL;
	}

	public void setJdbcURL(String jdbcURL) {
		this.jdbcURL = jdbcURL;
	}

	public String getAdditionalParameters() {
		return additionalParameters;
	}
	
	public void setAdditionalParameters(String additionalParameters) {
		if(additionalParameters != null) {
			this.additionalParameters = additionalParameters.trim();
		} else {
			this.additionalParameters = additionalParameters;
		}
	}
	
	public String getMgtUserName() {
		return mgtUserName;
	}
	
	public void setMgtUserName(String mgtUserName) {
		this.mgtUserName = mgtUserName;
	}
	
	public String getMgtPassword() {
		return mgtPassword;
	}
	
	public void setMgtPassword(String mgtUserPassword) {
		this.mgtPassword = mgtUserPassword;
	}
	
	public String getSvcUserName() {
		return svcUserName;
	}
	
	public void setSvcUserName(String svcUserName) {
		this.svcUserName = svcUserName;
	}
	
	public String getSvcPassword() {
		return svcPassword;
	}
	
	public void setSvcPassword(String svcUserPassword) {
		this.svcPassword = svcUserPassword;
	}

	public String getAdminName() {
		return adminName;
	}
	
	public void setAdminName(String adminName) {
		this.adminName = adminName;
	}
	
	@XmlTransient
	public String getAdminPassword() {
		return adminPassword;
	}
	
	public void setAdminPassword(String adminPassword) {
		this.adminPassword = adminPassword;
	}

	
	public boolean isDatabaseConfigured() {
		return databaseConfigured;
	}

	public void setDatabaseConfigured(boolean databaseConfigured) {
		this.databaseConfigured = databaseConfigured;
	}

	public String getEncryptedMgtPassword() {
		return encryptedMgtPassword;
	}

	public void setEncryptedMgtPassword(String encryptedMgtPassword) {
		this.encryptedMgtPassword = encryptedMgtPassword;
	}

	public String getEncryptedSvcPassword() {
		return encryptedSvcPassword;
	}

	public void setEncryptedSvcPassword(String encryptedSvcPassword) {
		this.encryptedSvcPassword = encryptedSvcPassword;
	}

	@XmlTransient
	public String getDecryptedAdminPassword() throws LogicLayerInternalErrorException {

		if (encryptedAdminPassword != null && !encryptedAdminPassword.trim().isEmpty()) {
			decryptedAdminPassword = SaltEncryption.decryptData(encryptedAdminPassword);
		}

		return decryptedAdminPassword;

	}

	@XmlTransient
	public String getDecryptedMgtPassword() throws LogicLayerInternalErrorException {

		if (encryptedMgtPassword != null && !encryptedMgtPassword.trim().isEmpty()) {
			decryptedMgtPassword = SaltEncryption.decryptData(encryptedMgtPassword);
		}

		return decryptedMgtPassword;
		
	}

	@XmlTransient
	public String getDecryptedSvcPassword() throws LogicLayerInternalErrorException {

		if (encryptedSvcPassword != null && !encryptedSvcPassword.trim().isEmpty()) {
			decryptedSvcPassword = SaltEncryption.decryptData(encryptedSvcPassword);
		}

		return decryptedSvcPassword;
		
	}

	public String getJpaHibernateProperties() {
		return jpaHibernateProperties;
	}

	public void setJpaHibernateProperties(String jpaHibernateProperties) {
		this.jpaHibernateProperties = jpaHibernateProperties;
	}
}