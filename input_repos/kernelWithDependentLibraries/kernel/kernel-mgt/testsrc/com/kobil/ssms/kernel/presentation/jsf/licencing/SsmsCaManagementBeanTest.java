package com.kobil.ssms.kernel.presentation.jsf.licencing;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.*;

import java.io.*;
import java.security.cert.CertificateException;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.ssms.test.UnitTestUtils;
import iaik.asn1.DerCoder;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.x509.X509Certificate;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;

@RunWith(MockitoJUnitRunner.class)
public class SsmsCaManagementBeanTest {


    @Mock
    transient RoleCertificateManager roleCertificateManager;

    @Mock
    LicenceLogic licenceLogic;

    @Mock
    KernelConfigLogic kernelConfigLogic;

    @InjectMocks
    SsmsCaManagementBean managementBean;

    @Mock
    private JSFKernelBean jsfKernelBean;

    private X509Certificate asmCACertificate;
    private static final String SSMS_CA_CERTIFICATE_FILE_PATH = "testdata/asmca/ssms-test-asmca.crt";
    public static final String CA_PASSWORD_SAVED_SUCCESS = "view.licenceManagement.info.CASaved";
    public static final String CA_PASSWORD_REMOVED_SUCCESS = "view.licenceManagement.info.CARemoved";

    @BeforeClass
    public static void ensureIaikIsInstalled() {
        UnitTestUtils.ensureIaikIsInstalled();
    }

    @Test
    public void action_downloadSsmsCa_certDownload() throws Exception {
        PKCS12 p12 = new PKCS12(new FileInputStream("testdata/pkcs12/test-ssms-root-ca.p12"));
        asmCACertificate = new X509Certificate(new FileInputStream(SSMS_CA_CERTIFICATE_FILE_PATH));
        KernelX509Certificate asmCACertEntity = new KernelX509Certificate();
        asmCACertEntity.setCert(asmCACertificate.getEncoded());
        asmCACertEntity.setPrivateKey(DerCoder.encode(p12.toASN1Object()));

        byte[] certByes = new byte[]{1,2,3,4,5};
        asmCACertEntity.setCert(certByes);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        FacesContext context = mock(FacesContext.class);
        ExternalContext externalContext = mock(ExternalContext.class);
        when(context.getExternalContext()).thenReturn(externalContext);
        when(externalContext.getResponseOutputStream()).thenReturn(baos);

        managementBean.context = context;
        managementBean.setCApass("123456");
        when(roleCertificateManager.getSsmcCACertificate()).thenReturn(asmCACertEntity);
        when(kernelConfigLogic.getKernelConfig(null, KernelModuleControl.ID, KernelConfigLogic.SSMSCA_ENCRYPTED_PRIVATEKEY_PASSPHRASE,
                true)).thenReturn(new KernelConfig());
        when(kernelConfigLogic.getSsmsCaPassPhrase()).thenReturn(managementBean.getCApass());
        managementBean.action_downloadSsmsCa();
        assertArrayEquals(certByes, baos.toByteArray());
    }

    @Test
    public void action_save_CA_pass_success()
            throws RoleCertificateLogicException, IOException, PKCSException, CertificateException,
            DatabaseEncryption.DatabaseDecryptionException {
        PKCS12 p12 = new PKCS12(new FileInputStream("testdata/pkcs12/test-ssms-root-ca.p12"));
        asmCACertificate = new X509Certificate(new FileInputStream(SSMS_CA_CERTIFICATE_FILE_PATH));
        KernelX509Certificate asmCACertEntity = new KernelX509Certificate();
        asmCACertEntity.setCert(asmCACertificate.getEncoded());
        asmCACertEntity.setPrivateKey(DerCoder.encode(p12.toASN1Object()));
        when(roleCertificateManager.getSsmcCACertificate()).thenReturn(asmCACertEntity);
        when(licenceLogic.saveSsmsCAPassword("123456")).thenReturn("123456");
        doNothing().when(jsfKernelBean).addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, CA_PASSWORD_SAVED_SUCCESS);
        managementBean.setCApass("123456");
        managementBean.action_saveSsmsCa();
    }

    @Test
    public void action_remove_CA_pass_success()
            throws RoleCertificateLogicException, IOException, PKCSException, CertificateException {
        PKCS12 p12 = new PKCS12(new FileInputStream("testdata/pkcs12/test-ssms-root-ca.p12"));
        asmCACertificate = new X509Certificate(new FileInputStream(SSMS_CA_CERTIFICATE_FILE_PATH));

        KernelX509Certificate asmCACertEntity = new KernelX509Certificate();
        asmCACertEntity.setCert(asmCACertificate.getEncoded());
        asmCACertEntity.setPrivateKey(DerCoder.encode(p12.toASN1Object()));

        when(roleCertificateManager.getSsmcCACertificate()).thenReturn(asmCACertEntity);
        doNothing().when(licenceLogic).removeSsmsCAPassword();
        doNothing().when(jsfKernelBean).addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class, CA_PASSWORD_REMOVED_SUCCESS);

        managementBean.setCApass("123456");
        managementBean.action_removeSsmsCa();
    }


}