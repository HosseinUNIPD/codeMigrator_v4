package com.kobil.ssms.kernel.presentation.jsf;

import java.io.IOException;
import java.lang.annotation.Annotation;

import javax.inject.Named;
import javax.servlet.ServletContext;

import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.codec.asn1.cv.CVCertificate;
import com.kobil.ssms.codec.asn1.cv.CVCertificateChain;
import com.kobil.ssms.codec.asn1.cv.CVRSAPublicKey;
import com.kobil.ssms.codec.asn1.cv.CVSignature;
import com.kobil.ssms.codec.asn1.cv.CertificateAuthorityReference;
import com.kobil.ssms.codec.asn1.cv.CertificateBody;
import com.kobil.ssms.codec.asn1.cv.CertificateHolderReference;
import com.kobil.ssms.codec.asn1.cv.CertificateProfileIdentifier;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.startup.CommonContextListener;

import iaik.asn1.ASN;

/**
 * This listener allows to initialize the application when the servlet context
 * is started. This listener is called before any Servlet is initialized.<br>
 * When the application is started, the configuration is loaded and the existing
 * modules are started.<br>
 * When the application is stopped, all the modules are properly stopped,
 * allowing to release the resources.
 * 
 * @author Marcus Lippert / FlexSecure GmbH 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
//WebListener This Web listener is configured in web.xml after WELD but before JAXWS
@UsedOutsideOfRequestScope
public class ServicesContextListener extends CommonContextListener {

	protected void initializeLogger(ServletContext context) throws IOException {
		SettingsProducer.setSvcRunning(true);
		KernelSettings kernelSettings = CDIUtils.getReference(KernelSettings.class, new Named() {

			@Override
			public Class<? extends Annotation> annotationType() {
				return Named.class;
			}

			@Override
			public String value() {
				return "kernelSettings";
			}});
		logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettings);
		
	}

	@Override
	protected void initializeWebAppSpecifics(ServletContext context) {
		
		try {
			ASN.register(CVCertificate.private_type, CVCertificate.class);
			ASN.register(CVCertificateChain.private_type, CVCertificateChain.class);
			ASN.register(CVRSAPublicKey.private_type, CVRSAPublicKey.class);
			ASN.register(CVSignature.private_type, CVSignature.class);
			ASN.register(CertificateProfileIdentifier.private_type, CertificateProfileIdentifier.class);
			ASN.register(CertificateHolderReference.private_type, CertificateHolderReference.class);
			ASN.register(CertificateBody.private_type, CertificateBody.class);
			ASN.register(CertificateAuthorityReference.private_type, CertificateAuthorityReference.class);		
			
			logger.info("running as services node with nodeID ["+nodeId+"]");
			
			startupNode();

		} catch (Exception e) {
			logger.error("unexpected exception occurred", e);
		}
	}

	@Override
	protected void initializeNodeType() {
		SettingsProducer.setSvcRunning(true);
	}
}
