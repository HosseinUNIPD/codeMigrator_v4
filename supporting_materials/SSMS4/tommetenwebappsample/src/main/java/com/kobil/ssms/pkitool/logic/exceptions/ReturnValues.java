package com.kobil.ssms.pkitool.logic.exceptions;

/** List of possible return values.
  * 
  * @author Simon Kulessa
  */
// TODO: Rewrite values
public enum ReturnValues {

	SUCCESFULL_CreateRootTask(0),
	SUCCESFULL_CreateCATask(0),
	SUCCESFULL_CreateSSLServerTask(0),
	SUCCESFULL_CreateSSLClientInternalTask(0),
	SUCCESFULL_CreateSSLClientTask(0),
	SUCCESFULL_CreateCVCATask(0),
	SUCCESFULL_CreateProfileSignerTask(0),
	SUCCESFULL_CreateKeyRecoveryTask(0),
	SUCCESFULL_InitRoles_Task(0),
	SUCCESFULL_CreateKeyStoreTask(0),
	SUCCESFULL_CreateChainTask(0),
	SUCCESFULL_CleanCertificates(0),
	SUCCESSFULL_Create_Certification_Request(0),
	SUCCESSFULL_Import_Certificates_ExternalPKI(0),
	
	ERROR_INVALID_NUMBER_OF_ARGUMENTS(-1),
	ERROR_UNKNOWN_PARAMETER(-2),

	CONFIGURATION_FILE_NOT_FOUND (-5, "Configuration file not found."),
	ERROR_WHILE_READING_CONFIGURATION_FILE (-6, "Error reading the configuration file."),

	ERROR_SETUP_OF_X509_CONNECTOR_FAILED (-7),
	ERROR_SETUP_OF_CV_CONNECTOR_FAILED (-8),
	ERROR_CONNECTOR_INITALISATION_FAILED (-9),

	ERROR_InvalidCN(-10),
	ERROR_InvalidOrg(-11),
	ERROR_InvalidCountry(-12),
	ERROR_InvalidOrgUnit(-13),
	ERROR_InvalidRoleName(-14),
	ERROR_InvalidOutputPath(-15),
	
	ERROR_WRITECERT_PEM_FileNotFoundException(-121),
	ERROR_WRITECERT_PEM_IOException(-122),
	ERROR_WRITECERT_PEM_CertificateEncodingException(-123),

	ERROR_WRITECERT_P12_FileNotFoundException(-131),
	ERROR_WRITECERT_P12_IOException(-132),
	ERROR_WRITECERT_P12_PKCSException(-133),

	ERROR_WRITECVCERT_FileNotFoundException(-134),
	ERROR_WRITECVCERT_IOException(-135),

	ERROR_WRITECERTANDKEY_PEM_FileNotFoundException(-141),
	ERROR_WRITECERTANDKEY_PEM_IOException(-142),
	ERROR_WRITECERTANDKEY_PEM_CertificateEncodingException(-143),
	ERROR_WRITECERTANDKEY_PEM_PKCSException(-144),
	ERROR_WRITECERTANDKEY_PEM_InvalidKeyException(-145),
	ERROR_WRITECERTANDKEY_PEM_CodingException(-146),
	ERROR_WRITECERTANDKEY_PEM_NoSuchAlgorithmException(-147),
	ERROR_WRITECERTANDKEY_PEM_GeneralSecurityException(-148),

	ERROR_CreateRootTask_InternalCA_InvalidKeyException(-20),
	ERROR_CreateRootTask_InternalCA_X509ExtensionException(-21),
	ERROR_CreateRootTask_InternalCA_NoSuchAlgorithmException(-22),
	ERROR_CreateRootTask_InternalCA_CertificateException(-23),
	ERROR_CreateRootTask_InternalCA_CodingException(-24),
	ERROR_CreateRootTask_InternalCA_PKCSException(-25),
	
	ERROR_CreateRootTask_ADDCERTIFICATE_DBConnectorException(-26),

	ERROR_CreateCATask_InternalCA_InvalidKeyException(-30),
	ERROR_CreateCATask_InternalCA_X509ExtensionException(-31),
	ERROR_CreateCATask_InternalCA_NoSuchAlgorithmException(-32),
	ERROR_CreateCATask_InternalCA_CertificateException(-33),
	ERROR_CreateCATask_InternalCA_CodingException(-34),
	ERROR_CreateCATask_InternalCA_PKCSException(-35),

	ERROR_CreateCATask_GETKEYANDSUBJECTDN_DBConnectorException(-36),
	ERROR_CreateCATask_ADDCERTIFICATE_DBConnectorException(-37),

	ERROR_CreateSSLServerTask_InternalCA_InvalidKeyException(-40),
	ERROR_CreateSSLServerTask_InternalCA_X509ExtensionException(-41),
	ERROR_CreateSSLServerTask_InternalCA_NoSuchAlgorithmException(-42),
	ERROR_CreateSSLServerTask_InternalCA_CertificateException(-43),
	ERROR_CreateSSLServerTask_InternalCA_CodingException(-44),
	ERROR_CreateSSLServerTask_InternalCA_PKCSException(-45),

	ERROR_CreateSSLServerTask_GETKEYANDSUBJECTDN_DBConnectorException(-46),
	ERROR_CreateSSLServerTask_ADDCERTIFICATE_DBConnectorException(-47),
	
	ERROR_CreateSSLClientInternalTask_InternalCA_InvalidKeyException(-50),
	ERROR_CreateSSLClientInternalTask_InternalCA_X509ExtensionException(-51),
	ERROR_CreateSSLClientInternalTask_InternalCA_NoSuchAlgorithmException(-52),
	ERROR_CreateSSLClientInternalTask_InternalCA_CertificateException(-53),
	ERROR_CreateSSLClientInternalTask_InternalCA_CodingException(-54),
	ERROR_CreateSSLClientInternalTask_InternalCA_PKCSException(-55),

	ERROR_CreateSSLClientInternalTask_GETKEYANDSUBJECTDN_DBConnectorException(-56),
	ERROR_CreateSSLClientInternalTask_ADDCERTIFICATE_DBConnectorException(-57),

	ERROR_CreateCVCATask_InternalCVCA_InvalidKeyException(-60),
	ERROR_CreateCVCATask_InternalCVCA_NoSuchAlgorithmException(-62),
	ERROR_CreateCVCATask_InternalCVCA_CertificateException(-63),
	ERROR_CreateCVCATask_InternalCVCA_CodingException(-64),
	ERROR_CreateCVCATask_InternalCVCA_PKCSException(-65),
	ERROR_CreateCVCATask_GETCVCERTIFICATE_DBConnectorException(-66),
	ERROR_CreateCVCATask_ADDCERTIFICATE_DBConnectorException(-67),

	ERROR_CreateCVCATask_InternalCVCA_GeneralSecurityException(-68),

	ERROR_CreateProfileSignerTask_InternalCVCA_InvalidKeyException(-70),
	ERROR_CreateProfileSignerTask_InternalCVCA_NoSuchAlgorithmException(-72),
	ERROR_CreateProfileSignerTask_InternalCVCA_CertificateException(-73),
	ERROR_CreateProfileSignerTask_InternalCVCA_CodingException(-74),
	ERROR_CreateProfileSignerTask_InternalCVCA_PKCSException(-75),
	ERROR_CreateProfileSignerTask_GETCVCERTIFICATE_DBConnectorException(-76),
	ERROR_CreateProfileSignerTask_ADDCERTIFICATE_DBConnectorException(-77),

	ERROR_CreateProfileSignerTask_InternalCVCA_GeneralSecurityException(-78),
	
	ERROR_CreateKeyRecoveryTask_InternalCVCA_InvalidKeyException(-80),
	ERROR_CreateKeyRecoveryTask_InternalCVCA_NoSuchAlgorithmException(-82),
	ERROR_CreateKeyRecoveryTask_InternalCVCA_CertificateException(-83),
	ERROR_CreateKeyRecoveryTask_InternalCVCA_CodingException(-84),
	ERROR_CreateKeyRecoveryTask_InternalCVCA_PKCSException(-85),
	ERROR_CreateKeyRecoveryTask_GETCVCERTIFICATE_DBConnectorException(-86),
	ERROR_CreateKeyRecoveryTask_ADDCERTIFICATE_DBConnectorException(-87),

	ERROR_CreateKeyRecoveryTask_InternalCVCA_GeneralSecurityException(-88),

	ERROR_CreateRootTask_InternalCVCA_InvalidKeyException(-90),
	ERROR_CreateRootTask_InternalCVCA_NoSuchAlgorithmException(-92),
	ERROR_CreateRootTask_InternalCVCA_CertificateException(-93),
	ERROR_CreateRootTask_InternalCVCA_CodingException(-94),
	ERROR_CreateRootTask_InternalCVCA_PKCSException(-95),
	ERROR_CreateRootTask_CreateCVRoot_PKCSException(-96),
	ERROR_CreateRootTask_ADDCVCERTIFICATE_DBConnectorException(-97),

	ERROR_CreateRootTask_InternalCVCA_SignatureException(-98),
	
	ERROR_CreateSSLClientTask_InternalCA_InvalidKeyException(-100),
	ERROR_CreateSSLClientTask_InternalCA_X509ExtensionException(-101),
	ERROR_CreateSSLClientTask_InternalCA_NoSuchAlgorithmException(-102),
	ERROR_CreateSSLClientTask_InternalCA_CertificateException(-103),
	ERROR_CreateSSLClientTask_InternalCA_CodingException(-104),
	ERROR_CreateSSLClientTask_InternalCA_PKCSException(-105),

	ERROR_CreateSSLClientTask_GETKEYANDSUBJECTDN_DBConnectorException(-106),
	ERROR_CreateSSLClientTask_ADDCERTIFICATE_DBConnectorException(-107),
	
	ERROR_CreateCATask_WRITEKEYSTORE_NoSuchAlgorithmException(-150),
	ERROR_CreateCATask_WRITEKEYSTORE_FileNotFoundException(-151),
	ERROR_CreateCATask_WRITEKEYSTORE_IOException(-152),
	ERROR_CreateCATask_STOREKEYSTORE_KeyStoreException(-153),
	ERROR_CreateCATask_STOREKEYSTORE_CertificateException(-154),
	ERROR_CreateCATask_STOREKEYSTORE_NoSuchAlgorithmException(-155),
	ERROR_CreateCATask_STOREKEYSTORE_IOException(-156),

	ERROR_WRITECHAIN_PEM_FileNotFoundException(-160),
	ERROR_WRITECHAIN_PEM_IOException(-161),
	ERROR_WRITECHAIN_PEM_CertificateEncodingException(-162),

	ERROR_CreateCATask_GETROOTCERTIFICATE_DBConnectorException(-170),
	ERROR_CreateCATask_GETROOTCERTIFICATE_CertificateException(-171),

	ERROR_CreateChainTask_GETROOTCERTIFICATE_DBConnectorException(-180),
	ERROR_CreateChainTask_GETROOTCERTIFICATE_CertificateException(-181),
	ERROR_CreateChainTask_GETCACERTIFICATE_DBConnectorException(-182),
	ERROR_CreateChainTask_GETCACERTIFICATE_CertificateException(-183),
	
	ERROR_CleanCertificatesTask_DeleteX509Certificates_DBConnectorException(-190),
	ERROR_CleanCertificatesTask_DeleteCVCertificates_DBConnectorException(-191),
	
	ERROR_CreateCertificationRequest_CreationError(-192),
	ERROR_WriteCertificationRequest_IOError(-193),
	ERROR_WriteCertificationRequest_ParameterError(-194),
	
	ERROR_CreatePKCS12FromExternalPKI_LoadP12_NoKeyFound(-195),
	ERROR_CreatePKCS12FromExternalPKI_LoadP12_MoreThanOneKeyFound(-196),
	ERROR_CreatePKCS12FromExternalPKI_CompareX509PublicKeys_KeysDontMatch(-197),
	ERROR_CreatePKCS12FromExternalPKI_CompareCVPublicKeys_KeysDontMatch(-198),
	ERROR_CreatePKCS12FromExternalPKI_Verification_X509VerificationFailed(-199),
	ERROR_CreatePKCS12FromExternalPKI_Verification_CVCVerificationFailed(-200),
	ERROR_CreatePKCS12FromExternalPKI_AddCertificatesToDataBaseFailed(-201),
	ERROR_CreatePKCS12FromExternalPKI_ProcessInputData(-202),
	ERROR_CreatePKCS12FromExternalPKI_CompareCVPublicKeys_Error(-203),
	ERROR_CreatePKCS12FromExternalPKI_Verification_X509Error(-204),
	ERROR_CreatePKCS12FromExternalPKI_Verification_CVCError(-205),
	ERROR_CreatePKCS12FromExternalPKI_CreateNewPCKS12_CreationCerror(-206),
	
	ERROR_CREATE_DIRECTORY(-210),
	
	ERROR_UNEXPECTED_EXCEPTION(-999),
	UNREACHABLE(-1000);

	private final static String DEFAULT_MESSAGE = "No further information available.";
	
	private int value;
	
	private String message;

	private ReturnValues(final int value) {
		this.value = value;
		this.message = DEFAULT_MESSAGE;
	}
	
	private ReturnValues(final int value, final String message) {
		this.value = value;
		this.message = message;
	}
	
	public int getValue() {
		return this.value;
	}
	
	public String getMessage() {
		return this.message;
	}
	
	@Override
	public String toString() {
		
		StringBuilder result = new StringBuilder();
		result.append("Return value: ");
		result.append(String.valueOf(this.value));
		result.append("\n");
		result.append("Return message: ");
		result.append(this.message);
		result.append("\n");
		return result.toString();
	}
}
