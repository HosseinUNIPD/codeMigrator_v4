package com.kobil.ssms.kernel.logic.internalpki.x509;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.CertificateException;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.util.PKIUtils;
import com.kobil.ssms.kernel.logic.util.StringUtils;

import iaik.asn1.CodingException;
import iaik.asn1.DerCoder;
import iaik.asn1.ObjectID;
import iaik.asn1.UTF8String;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.security.provider.IAIK;
import iaik.utils.RFC2253NameParserException;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;

/**
 * class used to generate new remote console certificate 
 * and display the data needed for data base scripts.
 * 
 * @author Christian Valentin, FlexSecure GmbH (Kobil Group)
 *
 */
public class InteralPKICertificateCreator {

	private static final String CA_PKCS12_FILE_NAME = "testdata/pkcs12/test-ssms-ca.p12";
	
	private static final String CA_PKCS12_PASSPHRASE = "123456";
	
	private PrivateKey signerKey;
	
	private X509Certificate signerCert;
	
	static {
		Security.insertProviderAt(new IAIK(), 2);
	}
	
	public InteralPKICertificateCreator() throws FileNotFoundException, IOException, PKCSException {
		
		PKCS12 signerP12 = new PKCS12(new FileInputStream(CA_PKCS12_FILE_NAME));
		signerKey = PKIUtils.extractPrivateKeyFromP12(signerP12, CA_PKCS12_PASSPHRASE);
		signerCert = PKIUtils.loadCertificateFromPKCS12File(new File(CA_PKCS12_FILE_NAME), CA_PKCS12_PASSPHRASE.toCharArray());
	}
	
	private void generateRemoteConsoleP12() throws NoSuchAlgorithmException, CodingException, X509ExtensionException,
			PKCSException, InvalidKeyException, CertificateException, FileNotFoundException, IOException,
			LogicLayerException, RFC2253NameParserException {

		KeyPair tbsKey;

		KeyPairGenerator kpg;

		kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(2048);


		tbsKey = kpg.generateKeyPair();

		Name subjectDN_SSL_Client = new Name();
		subjectDN_SSL_Client.addRDN(ObjectID.country, "DE");
		subjectDN_SSL_Client.addRDN(ObjectID.organization, new UTF8String("Developer Test SSMS"));
		subjectDN_SSL_Client.addRDN(ObjectID.organizationalUnit, new UTF8String("SOAP"));
		subjectDN_SSL_Client.addRDN(ObjectID.userid, "QNJ7Bd4TmO");
		subjectDN_SSL_Client.addRDN(ObjectID.commonName, new UTF8String("SSMS REMOTECONSOLE Client"));
		
		BigInteger certSerial = new BigInteger("201201301406509687671183", 10);
		
		X509Certificate remoteConsoleCert = X509CertificateCreator.createSSLClientCertificate(subjectDN_SSL_Client, signerCert, certSerial, tbsKey.getPublic(), PKIUtils.SHA256_WITH_RSA, signerKey);
		
		System.out.println(remoteConsoleCert.getSubjectX500Principal().getName());
		System.out.println(remoteConsoleCert.getSerialNumber());
		System.out.println(StringUtils.toHex(remoteConsoleCert.getEncoded()));
		PKCS12 remoteConsoleP12 = KeyStoreCreator.createPKCS12(tbsKey.getPrivate(), remoteConsoleCert, "123456");
		
		System.out.println(StringUtils.toHex(DerCoder.encode(remoteConsoleP12.toASN1Object())));
		//remoteConsoleP12.writeTo(new FileOutputStream("c:/temp/remoteconsole.p12"));
	}
	
	public static void main(String args[]) throws FileNotFoundException, IOException, PKCSException,
			InvalidKeyException, NoSuchAlgorithmException, X509ExtensionException, CertificateException,
			CodingException, LogicLayerException, RFC2253NameParserException {
		
		InteralPKICertificateCreator creator = new InteralPKICertificateCreator();
		
		creator.generateRemoteConsoleP12();
	}
}
