package com.kobil.ssms.codec.asn1.cv;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.Security;
import java.util.Arrays;

import org.junit.BeforeClass;
import org.junit.Test;

import iaik.asn1.ASN;
import iaik.asn1.CodingException;
import iaik.pkcs.PKCSParsingException;
import iaik.security.provider.IAIK;

/**
 * 
 * @author Christian Valentin, Kobil Group
 *
 */
public class CVCertificateChainTest {
		
	/**
	 * cv certificate chain reference data file
	 */
	private static final File cvCertificateChainProfileSignerReferenceFile=new File("testdata/cvcertificates/cvcertificatechain/profileSignerChain.crt.chain.der");


	@BeforeClass
	public static void beforeClass() throws PKCSParsingException, FileNotFoundException, IOException {
		Security.insertProviderAt(new IAIK(), 2);
		
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
	}
	
	/**
	 * Decodes a DER encoded CVCertificateChaib from a stream (file).
	 * Tests the decoded structure via getters versus the reference data.
	 * @throws CodingException 
	 * @throws IOException 
	 * @throws FileNotFoundException 
	 * 
	 */
	@Test
	public void testStreamBasedCreation() throws FileNotFoundException, IOException, CodingException{
		
		CVCertificateChain chain = new CVCertificateChain(new FileInputStream(cvCertificateChainProfileSignerReferenceFile));
		
		FileInputStream fis = new FileInputStream(cvCertificateChainProfileSignerReferenceFile);
		byte[] encodedFile = new byte[fis.available()];
		fis.read(encodedFile);
		fis.close();
		
		assertTrue(Arrays.equals(encodedFile, chain.getEncoded()));
		
		CVCertificate eeCert = chain.getEECertificate();
		
		CVCertificate caCert = chain.getCACertificate();
		
		assertTrue(eeCert.getCARValue().equals(caCert.getCHRValue()));
		
		assertFalse(eeCert.getCHRValue().equals(caCert.getCHRValue()));
	}

//	/**
//	 * file name of the reference root key file (p12)
//	 */
//	private static final File rootP12FilePath = new File("testdata/pkcs12/IPSec.7.p12");
//
//	/**
//	 * Root key store object (PKCS#12). 
//	 */
//	private static PKCS12 rootP12;
//	
//	/**
//	 * pass phrase for the root key store.
//	 */
//	private static final String rootP12PassPhrase = "123456";
//		
//	/**
//	 * pass phrase for the ca PKCS#8 EncryptedKeyInfo
//	 */
//	private static final String caEncP8PassPhrase = "123456";
//	
//	/**
//	 * pass phrase for the key recovery PKCS#8 EncryptedKeyInfo
//	 */
//	private static final String recoveryEncP8PassPhrase = "123456";
//	
//	/**
//	 * pass phrase for the profile signer PKCS#8 EncryptedKeyInfo
//	 */
//	private static final String profileSignerEncP8PassPhrase = "123456";
//	
//	/**
//	 * base directory for internal pki testdata
//	 */
//	private static final File internalPKItestDataDir = new File("testdata/cvcertificates/internalcvpki/");
//	
//	/**
//	 * directory for cv certificate chain test data
//	 */
//	private static final File certificateChainTestDataDir =  new File("testdata/cvcertificates/cvcertificatechain/");
//	
//	/**
//	 * file name for cv certificate chain reference data
//	 */
//	private static final File cvCertificateChainProfileSignerReferenceFileName =  new File("testdata/cvcertificates/cvcertificatechain/profileSignerChain.crt.chain.der");
//
	/**
	 * ATTENTION: this function is used for initial test data creation. DO NOT
	 * delete it even it is yellow marked as unused.
	 * 
	 * TODO: This method requires kernel classes which must not be dependent on
	 * from this lib. So either the code needs to be relocated to kernel or
	 * completely removed.
	 * 
	 * @throws IOException
	 * @throws PKCSException
	 * @throws CodingException
	 * @throws IllegalArgumentException
	 * @throws GeneralSecurityException
	 * 
	 */
//	protected void createTestData() throws IOException, IllegalArgumentException, CodingException, PKCSException, GeneralSecurityException {
//      rootP12 = new PKCS12(new FileInputStream(rootP12FilePath)); // taken from static constructor
//		
//		//root creation from an existing p12
//		CVCertificateDataObject rootCDO = InternalCVCA.getRoot(this.rootP12, this.rootP12PassPhrase);
//		
//		FileOutputStream fos = new FileOutputStream(this.internalPKItestDataDir+"cv_root.crt");
//		fos.write(rootCDO.getCert().getEncoded());
//		fos.flush();
//		fos.close();
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"root_enc_privatekey.der");
//		fos.write(DerCoder.encode(rootCDO.getEncryptedPrivateKey().toASN1Object()));
//		fos.flush();
//		fos.close();
//		
//		//ca creation with the new created root as signer
//		CVCertificateDataObject caCDO = InternalCVCA.getCA(this.caEncP8PassPhrase, rootCDO);
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"cv_ca.crt");
//		fos.write(caCDO.getCert().getEncoded());
//		fos.flush();
//		fos.close();
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"ca_enc_privatekey.der");
//		fos.write(DerCoder.encode(caCDO.getEncryptedPrivateKey().toASN1Object()));
//		fos.flush();
//		fos.close();
//		
//		//key recovery creation with the new created ca as signer
//		CVCertificateDataObject keyRecoveryCDO = InternalCVCA.getRecoveryKey(this.recoveryEncP8PassPhrase, caCDO);
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"cv_recovery_key.crt");
//		fos.write(keyRecoveryCDO.getCert().getEncoded());
//		fos.flush();
//		fos.close();
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"ee_recovery_key_privatekey.der");
//		fos.write(DerCoder.encode(keyRecoveryCDO.getEncryptedPrivateKey().toASN1Object()));
//		fos.flush();
//		fos.close();
//		
//		CVCertificateDataObject profileSignerCDO = InternalCVCA.getProfileSigner(this.profileSignerEncP8PassPhrase, caCDO);
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"cv_profile_signer.crt");
//		fos.write(profileSignerCDO.getCert().getEncoded());
//		fos.flush();
//		fos.close();
//		
//		fos = new FileOutputStream(this.internalPKItestDataDir+"ee_profile_signer_privatekey.der");
//		fos.write(DerCoder.encode(profileSignerCDO.getEncryptedPrivateKey().toASN1Object()));
//		fos.flush();
//		fos.close();
//		
//		//chain with profile signer and ca cert
//		CVCertificateChain chain = new CVCertificateChain(new INTEGER(0), caCDO.getCert(), profileSignerCDO.getCert());
//
//
//		fos = new FileOutputStream(this.certificateChainTestDataDir+"profileSignerChain.crt.chain.der");
//		fos.write(chain.getEncoded());
//		fos.flush();
//		fos.close();
//		
//		//chain with profile signer and ca cert
//
//		chain = new CVCertificateChain(new INTEGER(0), caCDO.getCert(), keyRecoveryCDO.getCert());
//
//		fos = new FileOutputStream(this.certificateChainTestDataDir+"keyRecoveryChain.crt.chain.der");
//		fos.write(chain.getEncoded());
//		fos.flush();
//		fos.close();
//	}
}
