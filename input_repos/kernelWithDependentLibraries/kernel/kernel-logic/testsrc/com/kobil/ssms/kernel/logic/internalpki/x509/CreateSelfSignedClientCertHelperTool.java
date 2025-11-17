package com.kobil.ssms.kernel.logic.internalpki.x509;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import com.kobil.ssms.kernel.logic.codec.Utils;
import com.kobil.ssms.kernel.logic.util.PKIUtils;

import iaik.asn1.CodingException;
import iaik.asn1.ObjectID;
import iaik.asn1.structures.AlgorithmID;
import iaik.asn1.structures.Name;
import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.security.provider.IAIK;
import iaik.x509.V3Extension;
import iaik.x509.X509Certificate;
import iaik.x509.X509ExtensionException;
import iaik.x509.X509Extensions;
import iaik.x509.extensions.AuthorityKeyIdentifier;
import iaik.x509.extensions.ExtendedKeyUsage;
import iaik.x509.extensions.KeyUsage;
import iaik.x509.extensions.SubjectKeyIdentifier;

/**
 * class used to generate self sigend test certs quite easy.
 * 
 * @author christian valentin
 *
 */
public class CreateSelfSignedClientCertHelperTool {

	protected static X509Certificate createSSLClientCertificate(Name subjectDN,
			V3Extension subAltNameExt, Date notBefore, Date notAfter,
			PublicKey certificatePubKey, AlgorithmID signerAlgorithm,
			PrivateKey signerKey) throws X509ExtensionException,
			NoSuchAlgorithmException, CodingException, InvalidKeyException,
			CertificateException {

		X509Extensions extensions = new X509Extensions();
		BigInteger certSerial = PKIUtils
				.generateSerialNumberFromTimeStampAndRandom();

		extensions.addExtension(new SubjectKeyIdentifier(certificatePubKey));
		extensions.addExtension(new AuthorityKeyIdentifier(
				new SubjectKeyIdentifier(certificatePubKey).get()));

		KeyUsage ku = new KeyUsage(KeyUsage.digitalSignature
				| KeyUsage.dataEncipherment | KeyUsage.keyAgreement
				| KeyUsage.keyEncipherment);
		ku.setCritical(true);
		extensions.addExtension(ku);

		ExtendedKeyUsage ext = new ExtendedKeyUsage();
		ext.addKeyPurposeID(ExtendedKeyUsage.clientAuth);
		extensions.addExtension(ext);

		if (subAltNameExt != null) {
			extensions.addExtension(subAltNameExt);
		}

		return X509CertificateCreator.createCertificate(subjectDN, subjectDN,
				certSerial, certificatePubKey, extensions, signerAlgorithm,
				signerKey, notBefore, notAfter);
	}

	public static void main(String[] args) throws NoSuchAlgorithmException, InvalidKeyException, X509ExtensionException, CertificateException, CodingException, SignatureException, NoSuchProviderException, PKCSException, FileNotFoundException, IOException {

		String outfile = "test.p12";
		
		Security.insertProviderAt(new IAIK(), 2);
		int validityInMonths = 108;
		GregorianCalendar date = (GregorianCalendar) Calendar.getInstance();
		date.add(Calendar.MONTH, validityInMonths);				

		Name subjectDN = new Name();
		subjectDN.addRDN(ObjectID.commonName, "EACCLIENT");
		subjectDN.addRDN(ObjectID.organization, "FlexSecure GmbH");
		subjectDN.addRDN(ObjectID.country, "DE");
		
		KeyPair keyPair = Utils.createRSAKeyPair(1024);
		
		X509Certificate cert = createSSLClientCertificate(subjectDN, null, new Date(), date.getTime(),keyPair.getPublic(), PKIUtils.SHA256_WITH_RSA, keyPair.getPrivate());
		cert.verify();
		PKCS12 p12 = KeyStoreCreator.createPKCS12(keyPair.getPrivate(), cert, "123456");
		p12.writeTo(new FileOutputStream(new File(outfile)));
	}
}
