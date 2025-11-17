package com.kobil.ssms.kernel.logic.tenant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.validation.constraints.NotNull;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.permission.KernelRoles;
import com.kobil.ssms.kernel.logic.role.KernelRoleException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantCertificateException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.test.UnitTestUtils;

import iaik.pkcs.PKCSException;
import iaik.pkcs.PKCSParsingException;
import iaik.pkcs.pkcs12.PKCS12;

public class KernelTenantLogicTest {
	private static final UUID masterTenantName = UUID.randomUUID();
	private static final String commonName = "commonName";
	private static final String organization = "organization";
	private static final String countryCode = "tr";
	private static final String passPhrase = "123456";
	private static final String caKeyStorePassphrase = "123456";
	private static final String email = "email";
	private static final UUID tenantID = UUID.randomUUID();
	private static PKCS12 asmCA;
	private static int superAdminRoleId;
	private KernelTenantLogic kernelTenantLogic=new KernelTenantLogic();

	@Before
	public void setUp() throws Exception {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
	}

	@Test
	public void generateSuperAdminSSLClientCertificateNullParemeters() throws Exception {
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, null, null, null, null, null, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "commonName must not be null or empty", e.getMessage());
		}
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, null, null, null, null, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "organization must not be null or empty", e.getMessage());
		}
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, organization, null, null, null,
					null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "countryCode must not be null or empty", e.getMessage());
		}
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, organization, countryCode, null,
					null, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "passPhrase must not be null or empty", e.getMessage());
		}
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, organization, countryCode,
					passPhrase, null, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "caKeyStorePassphrase must not be null or empty", e.getMessage());
		}
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, organization, countryCode,
					passPhrase, caKeyStorePassphrase, null);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("wrong message", "email must not be null or empty", e.getMessage());
		}

	}
	
	@Test
	public void shouldNotgetKeySubjectInfo_unsuccesfull() throws LogicLayerInternalErrorException {
		kernelTenantLogic.x509CertificateLogic = mock(X509CertificateLogic.class);
		when(kernelTenantLogic.x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA))
				.thenThrow(new LogicLayerInternalErrorException(
						"Cannot retrieve key and subjectDN for X509 certificate."));

		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(masterTenantName, commonName, organization, countryCode,
					passPhrase, caKeyStorePassphrase, email);
			fail("Exception expected");
		} catch (Exception e) {
			assertEquals("wrong message",
					"Failed to retrieve the ca certificate private key",
					e.getMessage());
			assertEquals("wrong message",
					"Cannot retrieve key and subjectDN for X509 certificate.",
					e.getCause().getMessage());
		}

	}
	
	@Test
	public void shouldNotbesuperadminRoleIdlittleZero() throws LogicLayerInternalErrorException, PKCSException,
			IOException {
		superAdminRoleId=-1;
		X509CertificateLogic x509CertificateLogic = mock(X509CertificateLogic.class);
		KeySubjectInfo keySubjectInfo = new KeySubjectInfo();
		KernelRoleLogic kernelRoleLogic = mock(KernelRoleLogic.class);
		asmCA = new PKCS12(new FileInputStream(new File("./testdata/pkcs12/test-ssms-ca.p12")));
		keySubjectInfo.setKey(asmCA);
		kernelTenantLogic.x509CertificateLogic = x509CertificateLogic;

		TenantContext tenantCtx = mock(TenantContextMock.class);
		when(tenantCtx.getKsTenantId()).thenReturn(UUID.randomUUID());

		kernelTenantLogic.tenantCtx = tenantCtx;

		kernelTenantLogic.kernelRoleLogic = kernelRoleLogic;
		when(kernelTenantLogic.x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA))
				.thenReturn(keySubjectInfo);
		when(kernelRoleLogic.getRoleIDByName(KernelRoles.SUPER_ADMIN, true, true)).thenReturn(superAdminRoleId);
		try {
			kernelTenantLogic.generateSuperAdminSSLClientCertificate(tenantID, commonName, organization, countryCode,
					passPhrase, caKeyStorePassphrase, email);
			fail("Exception expected");
		} catch (Exception e) {
			assertEquals("wrong message", "Failed to fetch id of SuperAdmin.", e.getMessage());
		}
	}
	
	@Test
	public void shouldstoreCertificateOnFileSystem_success()
			throws PKCSParsingException, IOException, LogicLayerInternalErrorException,
			KernelTenantCertificateException {

		superAdminRoleId = 1;
		X509CertificateLogic x509CertificateLogic = mock(X509CertificateLogic.class);

		EntityManager entityManager = mock(EntityManager.class);
		
		MasterTenant masterTenant = mock(MasterTenant.class);
		KernelTenant dummyMasterTenant = KernelTenantTestHelper.createMasterTenant();
		dummyMasterTenant.setTenantId("MASTER");
		when(masterTenant.getMasterTenant()).thenReturn(dummyMasterTenant);
		
		KeySubjectInfo keySubjectInfo = new KeySubjectInfo();
		KernelRoleLogic kernelRoleLogic = mock(KernelRoleLogic.class);
		asmCA = new PKCS12(new FileInputStream(new File("./testdata/pkcs12/test-ssms-ca.p12")));
		keySubjectInfo.setKey(asmCA);
		kernelTenantLogic.x509CertificateLogic = x509CertificateLogic;

		TenantContext tenantCtx = mock(TenantContextMock.class);
		when(tenantCtx.isCurrentTenantMaster()).thenReturn(false);

		kernelTenantLogic.tenantCtx = tenantCtx;

		kernelTenantLogic.kernelRoleLogic = kernelRoleLogic;
		kernelTenantLogic.em = entityManager;
		kernelTenantLogic.masterTenant = masterTenant;
		when(kernelTenantLogic.x509CertificateLogic.retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA))
				.thenReturn(keySubjectInfo);
		when(kernelRoleLogic.getRoleIDByName(KernelRoles.SUPER_ADMIN, true, true)).thenReturn(superAdminRoleId);

		PKCS12 masterSSLCert = kernelTenantLogic
				.generateSuperAdminSSLClientCertificate(tenantID, commonName, organization, countryCode, passPhrase,
						caKeyStorePassphrase, email);

		assertNotNull(masterSSLCert);
		verify(kernelTenantLogic.x509CertificateLogic).retrieveKeyAndSubjectDN(CertificateProfiles.X509_CA);
		verify(kernelTenantLogic.kernelRoleLogic).getRoleIDByName(KernelRoles.SUPER_ADMIN, true, true);
		verify(kernelTenantLogic.tenantCtx, times(1)).isCurrentTenantMaster();
		verify(kernelTenantLogic.tenantCtx).switchTenant(tenantID);
		verify(kernelTenantLogic.tenantCtx).switchBackToCurrentTenant();
		verify(kernelTenantLogic.em, times(1)).persist(any(KernelX509Certificate.class));
	}

	@Ignore
	public void getAllRolesByTenantTest() throws RolePermissionLogicException, KernelRoleException {
		EntityManager entityManager = mock(EntityManager.class);
		kernelTenantLogic.em = entityManager;
		CriteriaBuilder cb = mock(CriteriaBuilder.class);
		when(entityManager.getCriteriaBuilder()).thenReturn(cb);
		CriteriaQuery<KernelRole> cq=mock(CriteriaQuery.class);
		when(cb.createQuery(KernelRole.class)).thenReturn(cq);

		TenantContext tenantCtx = mock(TenantContextMock.class);
		when(tenantCtx.getKsTenantId()).thenReturn(UUID.randomUUID());

		kernelTenantLogic.tenantCtx = tenantCtx;

//		when(tenantContext.getCurrentTenantID()).thenReturn(null);
		when(cq.from(KernelRole.class)).thenReturn(mock(Root.class));
		TypedQuery<KernelRole> typeQuery=mock(TypedQuery.class);
		//when(typeQuery.getResultList()).thenReturn(mock(ArrayList.class));
		doReturn(typeQuery).when(entityManager).createQuery(cq);
//		kernelTenantLogic.getAllRolesByTenant(null, null, null); 
	}
	
	@Test
	public void validateTenantId_success() {
		assertNotThrowing("TenantId 'someTenantId' shall be accepted",
				() -> kernelTenantLogic.validateTenantId("someTenantId"));
		assertNotThrowing("TenantId 'My-Bank-AG' shall be accepted",
				() -> kernelTenantLogic.validateTenantId("My-Bank-AG"));
	}

	@Test
	public void validateTenantId_illegalCharacters() {
		assertThrowing("TenantId must not allow '_'", () -> kernelTenantLogic.validateTenantId("My_Bank_AG"),
				KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Invalid tenant Id: My_Bank_AG");
		assertThrowing("TenantId must not allow 'ä'", () -> kernelTenantLogic.validateTenantId("My-Bänk-AG"),
				KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Invalid tenant Id: My-Bänk-AG");
		assertThrowing("TenantId must not be longer than 64 characters",
				() -> kernelTenantLogic
						.validateTenantId("01234567890123456789012345678901234567890123456789012345678901234"),
				KernelTenantException.ErrorCode.INVALID_TENANT_ID,
				"Tenant-ID exceeds maximum limit of 64 characters.");
		assertThrowing("TenantId must not be null", () -> kernelTenantLogic.validateTenantId(null),
				KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Invalid tenant Id.");
	}

	private void assertNotThrowing(String message, ThrowingRunnable function) {
		try {
			function.run();
		} catch (KernelTenantException ex) {
			fail(message +": "+ ex.getLocalizedMessage());
		}
	}
	
	private void assertThrowing(String message, ThrowingRunnable function, KernelTenantException.ErrorCode errorCode, @NotNull String expectedMessage) {
		try {
			function.run();
			fail(message);
		} catch (KernelTenantException ex) {
			assertEquals(message+": Invalid error code", errorCode, ex.getErrorCode());
			assertEquals(message+": Invalid error message", expectedMessage, ex.getMessage());
		}
	}
	
	private interface ThrowingRunnable {
		void run() throws KernelTenantException;
	}
}
	
