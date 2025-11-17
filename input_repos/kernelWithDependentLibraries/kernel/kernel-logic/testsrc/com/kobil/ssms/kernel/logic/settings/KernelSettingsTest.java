package com.kobil.ssms.kernel.logic.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests are about settings of master, so we directly go for {@link KernelSettingsMaster} 
 * @author Marcus Lippert
 */
public class KernelSettingsTest {

	private KernelSettings kernelSettings;

	@Inject
	EntityManager entityManager;
	
	@Before
	public void setUp() throws Exception {
		kernelSettings = new KernelSettingsMaster();
	}
	
	@Test
	public void defaultValuesTenant() {
		assertEquals("wrong clusterResponseTimeout", 5000, kernelSettings.getClusterResponseTimeout());

		assertEquals("wrong enableSSL_SessionVerification", false, kernelSettings.isEnableSSL_SessionVerification());

		assertEquals("wrong monitoringHistory", 24*7, kernelSettings.getMonitoringHistory());

		assertEquals("wrong monitoringStatisticInterval", 1, kernelSettings.getMonitoringStatisticInterval());

//		assertEquals("wrong EnableStoragePeriodCleanerJob", false, kernelSettings.isEnableStoragePeriodCleanerJob());
//
//		assertEquals("wrong StartHourForStoragePeriodCleanerJob", 22, kernelSettings.getStartHourForStoragePeriodCleanerJob());
//
//		assertEquals("wrong StoragePeriod", 8, kernelSettings.getStoragePeriod());
//
//		assertEquals("wrong StoragePeriodCleanerBatchSize", 0, kernelSettings.getStoragePeriodCleanerBatchSize());
	}

	@Test
	public void should_abs_configured() {
		kernelSettings.setUrlsAddressBookServers("https://adressBookUrl");

		assertTrue(kernelSettings.isABSUrlConfigure());
	}

	@Test
	public void should_not_abs_configured_when_absUrl_empty() {
		kernelSettings.setUrlsAddressBookServers(StringUtils.EMPTY);

		assertFalse(kernelSettings.isABSUrlConfigure());
	}
}
