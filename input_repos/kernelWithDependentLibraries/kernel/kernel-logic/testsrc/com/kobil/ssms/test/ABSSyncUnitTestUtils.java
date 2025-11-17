package com.kobil.ssms.test;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.util.PropertiesUtils;

public class ABSSyncUnitTestUtils {
	
	private static final Logger logger = Logger.getLogger(UnitTestUtils.class);
	
	public static final String ABSv3_URLS = "absv3.urls";
	public static final String ABSv3_USER_NAME = "absv3.userName";
	public static final String ABSv3_PASSWORD = "absv3.password";
	
	public static Properties getABSv3Properties() throws IOException {
		UnitTestUtils.setSSMSHomeIfnotSet();
		
		File configFile;
		if ((System.getenv("HUDSON_URL") != null) || (System.getenv("JENKINS_URL") != null)) {
			// running in hudson
			configFile = new File(SettingsProducer.getSsmsHome(), "jenkins-absv3-ssms-config.properties");
		} else {
			configFile = new File(SettingsProducer.getSsmsHome(), "junit-absv3-ssms-config.properties");
		}
		logger.debug("loading ABSv3 configuration from " + configFile.getAbsolutePath());
		
		return PropertiesUtils.loadProp(configFile);
	}
}
