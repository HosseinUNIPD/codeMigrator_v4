package com.kobil.ssms.utilities.tests;

import java.io.IOException;
import java.util.Properties;

import junit.framework.TestCase;
import org.junit.Before;

import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.logic.util.LoggerUtils;
import com.kobil.ssms.test.UnitTestUtils;

import iaik.asn1.ASN;

/**
 * An abstract TestCase implements for tests with operation system dependency (e.g. filenames for logging, testdata output)
 * 
 * @author Jens Zoerkler
 *
 */
public abstract class TestCaseOperationSystem {

	static {
		UnitTestUtils.setSSMSHomeIfnotSet();
		ASN.register(CVCertificate.private_type, CVCertificate.class);
		ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
		ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
		ASN.register(CVSignature.private_type, CVSignature.class);
		ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
		ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
		ASN.register(CertificateBody.private_type, CertificateBody.class);
		ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);
	}

}
