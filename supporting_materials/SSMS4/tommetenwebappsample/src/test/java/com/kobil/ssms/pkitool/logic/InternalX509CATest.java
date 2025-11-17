package com.kobil.ssms.pkitool.logic;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.cert.CertificateException;
import java.util.Collections;

import javax.naming.InvalidNameException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.internalpki.x509.SignerKeyPairInfoObject;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.KeySubjectInfo;
import com.kobil.ssms.kernel.logic.logic.util.PKIUtils;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.FileUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs10.CertificateRequest;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;

/**
 * This class contains test cases for {@link InternalX509CA}. 
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
class InternalX509CATest {

    private static byte[] caPass;
	private static KeySubjectInfo caInfo;
    private static CertificateRequest pkcs10Dns;
	private static CertificateRequest pkcs10Ip;

	@BeforeAll
	public static void setUp() throws IOException, PKCSException, InvalidNameException {
		UnitTestUtils.ensureIaikIsInstalled();

        PKCS12 testSsmsCA = new PKCS12(new FileInputStream("./testdata/pkcs12/test-ssms-ca.p12"));
		caPass = "123456".getBytes();
		SignerKeyPairInfoObject signerObject = PKIUtils.extractSignerKeyData(testSsmsCA, new String(caPass));

		// import ca signer with pass phrase "123456"
		caInfo = new KeySubjectInfo();
		caInfo.setKey(testSsmsCA);
		caInfo.setSubjectDN(signerObject.getSignerCertificate().getSubjectDN().getName());

        byte[] dns_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/testData1.der"));
        byte[] iPv4_CN_DER = FileUtils.readBinaryFromFile(new File("./testdata/pkcs10/iPv4_CN.der"));

		pkcs10Dns = new CertificateRequest(dns_CN_DER);
		pkcs10Ip = new CertificateRequest(iPv4_CN_DER);
	}

	@Test
    void getServerSSL_forDns_successfully()
			throws InvalidKeyException, NoSuchAlgorithmException, X509ExtensionException, CertificateException,
			PKCSException, CodingException, RFC2253NameParserException, LogicLayerException {
		String subjectCN = pkcs10Dns.getSubject().getRDN(ObjectID.commonName);
		String caOrg = caInfo.getOrg();
		String caCountry = caInfo.getCountry();
		String keyPass = "123456";
		PKCS12 signer = caInfo.getKey();
		String caPwd = new String(caPass);
		PKCS12 pkcs12 = InternalX509CA.getServerSSL(subjectCN, caOrg, caCountry, Collections.singletonList(subjectCN), Collections.emptyList(), keyPass, signer, caPwd);
		Assertions.assertNotNull(pkcs12, "PKCS12 must not be null.");
		pkcs12.decrypt(caPwd.toCharArray());
		X509Certificate certificate = pkcs12.getCertificateBags()[0].getCertificate();
		Assertions.assertNotNull(certificate, "Certificate must not be null.");
		PrivateKey privateKey = pkcs12.getKeyBags()[0].getPrivateKey();
		Assertions.assertNotNull(privateKey, "Private key must not be null.");
	}

	@Test
    void getServerSSL_forIp_successfully()
			throws InvalidKeyException, NoSuchAlgorithmException, X509ExtensionException, CertificateException,
			PKCSException, CodingException, RFC2253NameParserException, LogicLayerException, UnknownHostException {
		String subjectCN = pkcs10Ip.getSubject().getRDN(ObjectID.commonName);
		String caOrg = caInfo.getOrg();
		String caCountry = caInfo.getCountry();
		InetAddress address = InetAddress.getByName(subjectCN);
		String keyPass = "123456";
		PKCS12 signer = caInfo.getKey();
		String caPwd = new String(caPass);
		PKCS12 pkcs12 = InternalX509CA.getServerSSL(subjectCN, caOrg, caCountry, Collections.emptyList(), Collections.singletonList(address), keyPass, signer,
				caPwd);
		Assertions.assertNotNull(pkcs12, "PKCS12 must not be null.");
		pkcs12.decrypt(caPwd.toCharArray());
		X509Certificate certificate = pkcs12.getCertificateBags()[0].getCertificate();
		Assertions.assertNotNull(certificate, "Certificate must not be null.");
		PrivateKey privateKey = pkcs12.getKeyBags()[0].getPrivateKey();
		Assertions.assertNotNull(privateKey, "Private key must not be null.");
	}
}