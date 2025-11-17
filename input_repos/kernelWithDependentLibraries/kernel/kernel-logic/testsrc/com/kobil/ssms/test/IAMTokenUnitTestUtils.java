package com.kobil.ssms.test;

import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.util.PropertiesUtils;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class IAMTokenUnitTestUtils {
	
	private static final Logger logger = Logger.getLogger(UnitTestUtils.class);
	
	public static final String IAM_SERVER_URL = "iam.url";

	public static Properties getIAMProperties() throws IOException {
		UnitTestUtils.setSSMSHomeIfnotSet();
		
		File configFile;
		if ((System.getenv("HUDSON_URL") != null) || (System.getenv("JENKINS_URL") != null)) {
			// running in hudson
			configFile = new File(SettingsProducer.getSsmsHome(), "jenkins-iam-ssms-config.properties");
		} else {
			configFile = new File(SettingsProducer.getSsmsHome(), "junit-iam-ssms-config.properties");
		}
		logger.debug("loading IAM configuration from " + configFile.getAbsolutePath());
		
		return PropertiesUtils.loadProp(configFile);
	}
}