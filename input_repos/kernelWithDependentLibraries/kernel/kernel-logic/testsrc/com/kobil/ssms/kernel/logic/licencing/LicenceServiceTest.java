package com.kobil.ssms.kernel.logic.licencing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Query;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.Test;
import org.xml.sax.SAXException;

import com.kobil.ssms.kernel.entity.KernelConfig;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceService.ModuleLicenceInfo;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

import iaik.security.provider.IAIK;

/**
 * This test class contains test cases for {@link LicenceService}.
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * @author Markus Alberstadt / KOBIL
 * 
 */
public class LicenceServiceTest {
	private static final String KERNEL_MODULE_ID = KernelModuleControl.ID;

	private static final String ASM_MODULE_ID = "asm";

	private static final File licenceFile1 = new File(
			"testdata/licencing/licence_1.xml");
	
	private static final File licenceFile_signed = new File(
			"testdata/licencing/licence_77.xml");

	private static final File prodRootCertFile = new File(
			"testdata/licencing/prod-ssms-ca-internaltest.crt");
		
	@Test
	public void readLicence() throws Exception {
		Security.addProvider(new IAIK());
		/**
		 * setup KernelConfig entity bean
		 */
		KernelConfig config = new KernelConfig();
		config.setValue(UnitTestUtils.readFileIntoString(licenceFile_signed));
		/**
		 * 
		 */
		KernelX509Certificate cert = mock(KernelX509Certificate.class);
		when(cert.getCert()).thenReturn(UnitTestUtils.readBinaryFromFile(prodRootCertFile));
		Query query = mock(Query.class);
		when(query.getSingleResult()).thenReturn(cert);
		
		KernelConfigLogic kernelConfigLogic = mock(KernelConfigLogic.class);
		when(kernelConfigLogic.getKernelConfig(any(EntityManager.class), anyString(), anyString(),
						anyString(), anyBoolean())).thenReturn(config);
		
		/**
		 * entitymanager
		 */
		EntityTransaction et = mock(EntityTransaction.class);
		EntityManager em = mock(EntityManager.class);
		EntityManagerProducer emp = mock(EntityManagerProducer.class);
		when(emp.getUnmanagedEntitymanager()).thenReturn(em);
		when(em.getTransaction()).thenReturn(et);
		when(em.createQuery("SELECT c FROM KernelX509Certificate c WHERE c.profile = 'X509_CA'")).thenReturn(query);
		
		/**
		 * setup licenceService
		 */
		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		licenceService.licenceLogic = new LicenceLogic();
		licenceService.licenceLogic.kernelConfigLogic = kernelConfigLogic;

		licenceService.init();
		/**
		 * run licenceService
		 */
		assertEquals(10000, licenceService.getRestrictionValue("som", "assignedTokens"));

	}
	
	
	@Test
	public void getRestrictionValueFromLic1() throws Exception {

		LicenceService licenceService = setupLicenceService(licenceFile1);

		/**
		 * run licenceService
		 */
		assertEquals(1000, licenceService.getRestrictionValue("som", "assignedTokens"));
		assertEquals(100000, licenceService.getRestrictionValue("um", "maxDevices"));
		Calendar calendar = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		calendar.set(Calendar.SECOND, calendar.getMaximum(Calendar.SECOND));
		calendar.set(Calendar.MINUTE, calendar.getMaximum(Calendar.MINUTE));
		calendar.set(Calendar.HOUR_OF_DAY, calendar.getMaximum(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.DAY_OF_MONTH, 31);
		calendar.set(Calendar.MONTH, 11);
		calendar.set(Calendar.YEAR, 2011);
		Calendar umExpiresOn = licenceService.getModuleExpiresOn("um");
		validateExpireDate(calendar, umExpiresOn);
	}

	@Test
	public void expired() throws Exception {
		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.add(Calendar.DAY_OF_YEAR, -1);
		String moduleId = KERNEL_MODULE_ID;
		LicenceService licenceService = setupLicenceServiceWithoutMocking(licenceExpiresOn, moduleId, Locale.GERMAN);

		try {
			licenceService.checkExpired(moduleId);
			fail("Exception expected");
		} catch (LicenceException e) {
			assertEquals("wrong error message", "Licence expired on: " + getFormatGermanGmt(licenceExpiresOn) + ". For module kernel",
					e.getMessage());
		}
	}
	
	@Test
	public void notExpired() throws Exception {
		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
		moduleLicenceInfo.expiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		moduleLicenceInfo.expiresOn.add(Calendar.DAY_OF_YEAR, +1);
		licenceService.licenceInfos = new HashMap<String, ModuleLicenceInfo>();
		licenceService.licenceInfos.put ("ModuleID", moduleLicenceInfo);
		boolean out = licenceService.checkExpired("ModuleID");
		assertTrue("licence must not be expired", out);
	}
	
	@Test
	public void isMaxDevicesOK() throws LicenceException {
		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
		Map<String, Integer> restrictions = new HashMap<String, Integer>();
		restrictions.put("restrictionId", 10);
		moduleLicenceInfo.values = restrictions;
		licenceService.licenceInfos = new HashMap<String, ModuleLicenceInfo>();
		licenceService.licenceInfos.put ("ModuleID", moduleLicenceInfo);
		ModuleManager moduleManager = mock(ModuleManager.class);
		ModuleControl moduleControl = new ModuleControl() {
			@Override
			public void init() {
			}
			
			@Override
			public int getCurrentNumberOfDevices(EntityManager em, String restrictionId) {
				return 9;
			}
			
			
			public String getResourceClassName() {
				return "test";
			}
		};
		licenceService.moduleManager = moduleManager;
		when (moduleManager.getModuleControl(any(String.class))).thenReturn(moduleControl);
		try {
			licenceService.isMaxDevices("ModuleID", "restrictionId");
		} catch (LicenceException e) {
			fail("Exception not expected");
		}		
	}
	
	@Test
	public void isMaxDevicesExceeded() throws LicenceException {
		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
		Map<String, Integer> restrictions = new HashMap<String, Integer>();
		restrictions.put("restritionId", 10);
		moduleLicenceInfo.values = restrictions;
		licenceService.licenceInfos = new HashMap<String, ModuleLicenceInfo>();
		licenceService.licenceInfos.put ("ModuleID", moduleLicenceInfo);
		ModuleManager moduleManager = mock(ModuleManager.class);
		ModuleControl moduleControl = new ModuleControl() {
			@Override
			public void init() {
			}
			
			@Override
			public int getCurrentNumberOfDevices(EntityManager em, String restrictionId) {
				return 11;
			}
			
			public String getResourceClassName() {
				return "test";
			}
		};
		licenceService.moduleManager = moduleManager;
		when (moduleManager.getModuleControl(any(String.class))).thenReturn(moduleControl);
		try {
			licenceService.isMaxDevices("ModuleID", "restritionId");
			fail("Exception expected");
		} catch (LicenceException e) {
			assertNotNull("Exception must not be null", e);
		}
	}

	@Test
	public void getModuleExpiresOn_success()
			throws FileNotFoundException, ParserConfigurationException, SAXException, IOException {
		LicenceService licenceService = setupLicenceService(licenceFile_signed);

		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.set(Calendar.SECOND, licenceExpiresOn.getMaximum(Calendar.SECOND));
		licenceExpiresOn.set(Calendar.MINUTE, licenceExpiresOn.getMaximum(Calendar.MINUTE));
		licenceExpiresOn.set(Calendar.HOUR_OF_DAY, licenceExpiresOn.getMaximum(Calendar.HOUR_OF_DAY));
		licenceExpiresOn.set(Calendar.DAY_OF_MONTH, 31);
		licenceExpiresOn.set(Calendar.MONTH, 11);
		licenceExpiresOn.set(Calendar.YEAR, 2022);

		Calendar kernelExpiresOn = licenceService.getModuleExpiresOn(KERNEL_MODULE_ID);
		assertNotNull("kernelExpiresOn must not be null", kernelExpiresOn);
		validateExpireDate(licenceExpiresOn, kernelExpiresOn);
	}

	@Test
	public void getModuleExpiresOn_licenceInfosNull() {
		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		licenceService.licenceLogic = new LicenceLogic();

		try {
			licenceService.getModuleExpiresOn(KERNEL_MODULE_ID);
			fail("Exception expected");
		} catch (LicenceException e) {
			assertEquals("wrong error message", LicenceService.NO_LICENCE_INFORMATION_AVAILABLE, e.getMessage());
		}
	}

	@Test
	public void getModuleExpiresOn_licenceInfosNotExistForModule() {
		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.set(Calendar.SECOND, licenceExpiresOn.getMaximum(Calendar.SECOND));
		licenceExpiresOn.set(Calendar.MINUTE, licenceExpiresOn.getMaximum(Calendar.MINUTE));
		licenceExpiresOn.set(Calendar.HOUR_OF_DAY, licenceExpiresOn.getMaximum(Calendar.HOUR_OF_DAY));
		licenceExpiresOn.add(Calendar.MONTH, 2);

		LicenceService licenceService = setupLicenceService(licenceExpiresOn, KERNEL_MODULE_ID);

		try {
			licenceService.getModuleExpiresOn(ASM_MODULE_ID);
			fail("Exception expected");
		} catch (LicenceException e) {
			assertEquals("wrong error message",
					"Expiration date for module [" + ASM_MODULE_ID
							+ "] was not found in licence - is there a licence for this module installed?",
					e.getMessage());
		}
	}

	@Test
	public void expiredSoon_licenceExpiresSoon()
			throws FileNotFoundException, ParserConfigurationException, SAXException, IOException {
		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.set(Calendar.SECOND, licenceExpiresOn.getMaximum(Calendar.SECOND));
		licenceExpiresOn.set(Calendar.MINUTE, licenceExpiresOn.getMaximum(Calendar.MINUTE));
		licenceExpiresOn.set(Calendar.HOUR_OF_DAY, licenceExpiresOn.getMaximum(Calendar.HOUR_OF_DAY));
		licenceExpiresOn.add(Calendar.DAY_OF_YEAR, 14);

		LicenceService licenceService = setupLicenceService(licenceExpiresOn, KERNEL_MODULE_ID);

		Date kernelExpiresOn = licenceService.expiredSoon(KERNEL_MODULE_ID);
		assertNotNull("kernelExpiresOn must not be null", kernelExpiresOn);
		Calendar kernelExpiresOnCalendar = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT"))
				.clone();
		kernelExpiresOnCalendar.setTime(kernelExpiresOn);
		validateExpireDate(licenceExpiresOn, kernelExpiresOnCalendar);
	}

	@Test
	public void expiredSoon_licenceDoesntExpiresSoon()
			throws FileNotFoundException, ParserConfigurationException, SAXException, IOException {
		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.set(Calendar.SECOND, licenceExpiresOn.getMaximum(Calendar.SECOND));
		licenceExpiresOn.set(Calendar.MINUTE, licenceExpiresOn.getMaximum(Calendar.MINUTE));
		licenceExpiresOn.set(Calendar.HOUR_OF_DAY, licenceExpiresOn.getMaximum(Calendar.HOUR_OF_DAY));
		licenceExpiresOn.add(Calendar.MONTH, 2);

		LicenceService licenceService = setupLicenceService(licenceExpiresOn, KERNEL_MODULE_ID);

		Date kernelExpiresOn = licenceService.expiredSoon(KERNEL_MODULE_ID);
		assertNull("kernelExpiresOn must be null", kernelExpiresOn);
	}

	@Test
	public void expiredSoon_licenceExpired() throws Exception {
		Calendar licenceExpiresOn = (Calendar) GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT")).clone();
		licenceExpiresOn.set(Calendar.SECOND, licenceExpiresOn.getMaximum(Calendar.SECOND));
		licenceExpiresOn.set(Calendar.MINUTE, licenceExpiresOn.getMaximum(Calendar.MINUTE));
		licenceExpiresOn.set(Calendar.HOUR_OF_DAY, licenceExpiresOn.getMaximum(Calendar.HOUR_OF_DAY));
		licenceExpiresOn.add(Calendar.DAY_OF_YEAR, -1);
		String expectedExpireDate = getFormatGermanGmt(licenceExpiresOn);

		LicenceService licenceService = setupLicenceServiceWithoutMocking(licenceExpiresOn, KERNEL_MODULE_ID, Locale.GERMAN);

		try {
			licenceService.expiredSoon(KERNEL_MODULE_ID);
			fail("Exception expected");
		} catch (LicenceException e) {
			assertEquals("wrong error message", "Licence expired on: " + expectedExpireDate + ". For module kernel",
					e.getMessage());
		}
	}

	private static LicenceService setupLicenceService(final File licenceFile)
			throws ParserConfigurationException, SAXException, IOException, FileNotFoundException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		FileInputStream fis = null;
		LicenceService licenceService = null;
		try {
			fis = new FileInputStream(licenceFile);
			licenceService = new LicenceService();
			licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
			licenceService.licenceLogic = new LicenceLogic();
			licenceService.licence = builder.parse(fis);
			licenceService.licenceInfos = licenceService.licenceLogic.parseLicenceDocument(licenceService.licence);
		} finally {
			StreamUtils.close(fis);
		}
		return licenceService;
	}

	private static LicenceService setupLicenceService(final Calendar expiresOn, final String moduleId) {
		ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
		moduleLicenceInfo.expiresOn = expiresOn;

		Map<String, ModuleLicenceInfo> licenceInfos = new HashMap<>();
		licenceInfos.put(moduleId, moduleLicenceInfo);

		LicenceService licenceService = new LicenceService();
		licenceService.kernelTimeZoneBean = mock(KernelTimeZoneBean.class);
		licenceService.licenceLogic = new LicenceLogic();
		licenceService.licenceInfos = licenceInfos;
		return licenceService;
	}

	private static void validateExpireDate(final Calendar expected, final Calendar current) {
		assertEquals("year wrong", expected.get(Calendar.YEAR), current.get(Calendar.YEAR));
		assertEquals("month wrong", expected.get(Calendar.MONTH), current.get(Calendar.MONTH));
		assertEquals("day of month wrong", expected.get(Calendar.DAY_OF_MONTH), current.get(Calendar.DAY_OF_MONTH));
		assertEquals("hour of day wrong", expected.get(Calendar.HOUR_OF_DAY), current.get(Calendar.HOUR_OF_DAY));
		assertEquals("minute wrong", expected.get(Calendar.MINUTE), current.get(Calendar.MINUTE));
		assertEquals("second wrong", expected.get(Calendar.SECOND), current.get(Calendar.SECOND));
	}

	/**Calculate for a given Calender the GMT-date as string in German time format.
	 * @param cal
	 * @return
	 */
	private static String getFormatGermanGmt(Calendar cal) {
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss"); // German date format
		sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
		String dateString = sdf.format(cal.getTime());
		return dateString;
	}

	private static LicenceService setupLicenceServiceWithoutMocking(final Calendar expiresOn, final String moduleId, Locale locale) {
		ModuleLicenceInfo moduleLicenceInfo = new ModuleLicenceInfo();
		moduleLicenceInfo.expiresOn = expiresOn;

		Map<String, ModuleLicenceInfo> licenceInfos = new HashMap<>();
		licenceInfos.put(moduleId, moduleLicenceInfo);

		LicenceService licenceService = new LicenceService();
		licenceService.licenceLogic = new LicenceLogic();
		licenceService.licenceInfos = licenceInfos;

		licenceService.kernelTimeZoneBean = new KernelTimeZoneBean();
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone("GMT");
		ReflectionUtils.setPrivateField(licenceService.kernelTimeZoneBean, "kernelSettings", kernelSettings);
		LocaleBean localeBean = new LocaleBean();
		localeBean.setLocale(locale);
		ReflectionUtils.setPrivateField(licenceService.kernelTimeZoneBean, "locale", localeBean);
		licenceService.kernelTimeZoneBean.listenKernelSettings(kernelSettings);
		return licenceService;
	}

}
