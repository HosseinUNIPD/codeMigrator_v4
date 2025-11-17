package com.kobil.ssms.codec.asn1.profiles;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.asn1.PrintableString;
import iaik.asn1.SEQUENCE;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.security.provider.IAIK;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.SignatureException;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;

public class SignedObjectTLVTest  {
	
	protected CVCertificateChain cvCertificateChain;	
	
	protected PrivateKey signerPrivateKey;	
			
	
	static {
		Security.insertProviderAt(new IAIK(), 2);
	}		
	
	public String getSignerPrivaterKeyFileName() {
		return "testdata/signedobjecttlv/signer.p12";
	}
	
	public String getSignerPrivaterKeyPassPhrase() {
		return "123456";
	}		
	
	public String getCvCertificateChainFileName() {
		return "testdata/signedobjecttlv/keyRecoveryChain.crt.chain.der";
	}		
	
	@Before
	public void setUp() throws Exception {
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		
		File signerPrivateKeyFile = new File(getSignerPrivaterKeyFileName());
		PKCS12 p12 = new PKCS12(new FileInputStream(signerPrivateKeyFile));
		p12.decrypt(getSignerPrivaterKeyPassPhrase().toCharArray());
		signerPrivateKey = p12.getKeyBags()[0].getPrivateKey();		
		
		File cvCertificateChainFile = new File(getCvCertificateChainFileName());
		cvCertificateChain = new CVCertificateChain(new FileInputStream(cvCertificateChainFile));		
	}
	
	@Test
	public void testCorrectWithUnSpecifiedSequence() throws IOException, SignatureException, CodingException, InvalidKeyException, NoSuchAlgorithmException{
		//this part will be created at service.init()
		SEQUENCE seq = new SEQUENCE();
		seq.addComponent(new PrintableString("This is a test case"));
		SignedObjectTLV pos = new SignedObjectTLV(signerPrivateKey, cvCertificateChain, SignedObjectTLV.DEFAULT_SIG_ALG);
		
		//this part will be executed for each profileUpdate request 	
		pos.sign(seq);

	}
}
