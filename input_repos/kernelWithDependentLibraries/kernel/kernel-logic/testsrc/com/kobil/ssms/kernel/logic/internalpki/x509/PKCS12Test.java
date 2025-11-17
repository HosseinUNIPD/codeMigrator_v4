package com.kobil.ssms.kernel.logic.internalpki.x509;

import static org.junit.Assert.assertEquals;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Security;
import java.security.cert.CertificateException;

import org.junit.Test;

import iaik.pkcs.PKCSException;
import iaik.pkcs.pkcs12.PKCS12;
import iaik.security.provider.IAIK;

/**
 * This class illustrates the usage of IAIK PKSC12 class.
 * 
 * @author Christian Valentin
 * 
 */
public class PKCS12Test {

	@Test
	public void workWithPKCS12() throws PKCSException,
			NoSuchAlgorithmException, CertificateException,
			FileNotFoundException, IOException, KeyStoreException,
			NoSuchProviderException {

		String password = "123456";

		Security.insertProviderAt(new IAIK(), 2);

		PKCS12 p12 = new PKCS12(new FileInputStream(
				"testdata/pkcs12/IPSec.7.p12"));

		// decrypt the PKCS#12 object
		p12.decrypt(password.toCharArray());	

		assertEquals("Expecting two certificates", 2, p12.getCertificateBags().length);
		
		assertEquals("Expecting one private key",1,p12.getKeyBags().length);
	}
}
