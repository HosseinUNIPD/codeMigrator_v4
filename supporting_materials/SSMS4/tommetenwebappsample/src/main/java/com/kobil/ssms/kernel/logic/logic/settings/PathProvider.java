package com.kobil.ssms.kernel.logic.logic.settings;

import java.io.File;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * 
 * @author Simon Kulessa
 *
 */
@ApplicationScoped
public class PathProvider {

	public File getJGroupsConfigurationFile() {
		return SettingsProducer.getJGroupsConfigurationFile();
	}
	private static final String EH_CACHE = "ehcache";
	private static final String EH_CACHE_MGT = "ehcache3-MGT.xml";
	private static final String EH_CACHE_SVC = "ehcache3-SVC.xml";

	public File getEhCacheMgtFile() {
		return new File(new File(SettingsProducer.getSsmsHome(), EH_CACHE), EH_CACHE_MGT);
	}
	
	public File getEhCacheSvcFile() {
		return new File (new File(SettingsProducer.getSsmsHome(), EH_CACHE), EH_CACHE_SVC);
	}
}
