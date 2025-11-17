package com.kobil.ssms.kernel.logic.licencing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.Before;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import com.kobil.ssms.kernel.logic.licencing.LicenceDifference.Grade;
import com.kobil.ssms.kernel.logic.licencing.LicenceService.ModuleLicenceInfo;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsMaster;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.utils.ReflectionUtils;

/**
 * This test class contains test cases for {@link LicenceLogic}.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class LicenceLogicTest {

	private static final String LICENCE_10_PATH = "testdata/licencing/licence_10.xml";
	private static final String LICENCE_11_PATH = "testdata/licencing/licence_11.xml";
	private static final String LICENCE_12_PATH = "testdata/licencing/licence_12.xml";
	private static final String LICENCE_18_PATH = "testdata/licencing/licence_18.xml";
	private static final String LICENCE_27_PATH = "testdata/licencing/licence_27.xml";
	private static final String LICENCE_77_PATH = "testdata/licencing/licence_77.xml";
	private static final String LICENCE_651_PATH = "testdata/licencing/licence_651.xml";

	private LicenceLogic licenceLogic;

	@Before
	public void setUp() {
		licenceLogic = setupLicenceLogic("GMT", Locale.GERMAN);
	}

	@Test
	public void getComponentList_success() throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(LICENCE_77_PATH);
			Document licence = dbf.newDocumentBuilder().parse(fis);
			Map<String, ModuleLicenceInfo> licenceInfos = licenceLogic.parseLicenceDocument(licence);

			List<LicenceComponent> componentInfoObjects = licenceLogic.getComponentList(licenceInfos);
			String dateString = "31.12.2022 23:59:59";
			validateComponentList(componentInfoObjects, 7, dateString, "assignedTokens", "10000", "maxDevices", "10000",
					"maxTokens", "10000", "maxDevices", "10000000");
		} finally {
			StreamUtils.close(fis);
		}
	}

	@Test
	public void checkLicenceFileComponentsForChanges_noChanges() throws Exception {
		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_77_PATH);
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_77_PATH);
		LicenceLogic licenceLogic = setupLicenceLogic("GMT", Locale.GERMAN);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList(licenceDifferences, 0, null, null, null, (String[])null);
	}

	@Test
	public void checkLicenceFileComponentsForChanges_upgradeExpireDate() throws Exception {
		String oldDateString = "31.01.2023 23:59:59";
		String newDateString = "04.02.2025 23:59:59";

		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_651_PATH);
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_27_PATH);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList(licenceDifferences, 5, Grade.UPGRADE, oldDateString, newDateString, "kernel", "svm", "asm", "secovid", "pam");
	}

	@Test
	public void checkLicenceFileComponentsForChanges_downgradeExpireDate() throws Exception {
		String oldDateString = "04.02.2025 23:59:59";
		String newDateString = "31.01.2023 23:59:59";

		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_27_PATH);
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_651_PATH);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList(licenceDifferences, 5, Grade.DOWNGRADE, oldDateString, newDateString, "kernel", "svm", "asm", "secovid", "pam");
	}

	@Test
	public void checkLicenceFileComponentsForChanges_upgradeRestrictionValue() throws Exception {
		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_18_PATH); // um: restriction 100
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_10_PATH); // um: restriction 100000
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList(licenceDifferences, 1, Grade.UPGRADE, "100", "100000", "um");
	}

	@Test
	public void checkLicenceFileComponentsForChanges_downgradeRestrictionValue() throws Exception {
		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_10_PATH); // um: restriction 100000
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_18_PATH); // um: restriction 100
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList(licenceDifferences, 1, Grade.DOWNGRADE, "100000", "100", "um");
	}

	@Test
	public void checkLicenceFileComponentsForChanges_upgradeModule() throws Exception {
		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_11_PATH);
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_12_PATH);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		Map<String, Grade> expectedModuleDifferences = new HashMap<>();
		expectedModuleDifferences.put("um", Grade.UPGRADE);
		validateDifferenceList(licenceDifferences, expectedModuleDifferences);
	}

	@Test
	public void checkLicenceFileComponentsForChanges_downgradeModule() throws Exception {
		List<LicenceComponent> oldComponents = getLicenceComponents(LICENCE_12_PATH);
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_11_PATH);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		Map<String, Grade> expectedModuleDifferences = new HashMap<>();
		expectedModuleDifferences.put("um", Grade.DOWNGRADE);
		validateDifferenceList(licenceDifferences, expectedModuleDifferences);
	}

	@Test
	public void checkLicenceFileComponentsForChanges_noOldComponents() throws Exception {
		List<LicenceComponent> oldComponents = new ArrayList<>();
		List<LicenceComponent> newComponents = getLicenceComponents(LICENCE_77_PATH);
		LicenceLogic licenceLogic = setupLicenceLogic("GMT", Locale.GERMAN);
		List<LicenceDifference> licenceDifferences = licenceLogic.checkLicenceFileComponentsForChanges(oldComponents,
				newComponents);
		validateDifferenceList_CompleteChangedModuleDifferenceObjects(licenceDifferences, 7, Grade.UPGRADE, "kernel", "svm", "asm", "secovid", "som", "dsm", "um");
	}

	@Test
	public void compareLicences_noDiffs() throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		FileInputStream fis = null;

		// Read file to Node
		Node node = null;
		try {
			fis = new FileInputStream(LICENCE_77_PATH);
			Document licence = dbf.newDocumentBuilder().parse(fis);
			node = licence.cloneNode(true);
		} finally {
			StreamUtils.close(fis);
		}

		// Read same file to byte[]
		byte[] fileContent = null;
		File file = new File(LICENCE_77_PATH);
		try {
			fis = new FileInputStream(LICENCE_77_PATH);
			fileContent = new byte[(int)file.length()];
	        fis.read(fileContent);
		} finally {
			StreamUtils.close(fis);
		}

		LicenceLogic licenceLogic = setupLicenceLogic("GMT", Locale.GERMAN);
		List<LicenceDifference> licenceDifferences = licenceLogic.compareLicences(node, fileContent);
		validateDifferenceList(licenceDifferences, 0, null, null, null, (String[])null);
	}

	/**Note: the returned LicenceComponent.expirationDate is always in format "YYYY-MM-dd" as it is written in licence file.
	 * @param licencePath
	 * @return
	 * @throws Exception
	 */
	private List<LicenceComponent> getLicenceComponents(final String licencePath) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(licencePath);
			Document licence = dbf.newDocumentBuilder().parse(fis);
			Node node = licence.cloneNode(true);
			List<LicenceComponent> licenceComponents = LicenceUtils.getComponentList(node);
			return licenceComponents;
		} finally {
			StreamUtils.close(fis);
		}
	}

	private static void validateComponentList(final List<LicenceComponent> componentInfoObjects, final int expectedSize,
			final String expectedExpirationDate, final String expectedSomResName, final String expectedSomResValue,
			final String expectedUmResName, final String expectedUmResValue, final String expectedSecovidResName,
			final String expectedSecovidResValue, final String expectedAsmResName, final String expectedAsmResValue) {
		assertNotNull("componentInfoObjects must not be null", componentInfoObjects);
		assertEquals("Expected size is wrong", expectedSize, componentInfoObjects.size());
		for (LicenceComponent component : componentInfoObjects) {
			assertEquals("wrong expiration date for " + component.getComponentID(), expectedExpirationDate,
					component.getExpirationDate());
			if ("som".equals(component.getComponentID())) {
				RestrictionInfoObject restrictionInfoObject = component.getRestrictions()[0];
				assertEquals("som - wrong restriction name", expectedSomResName,
						restrictionInfoObject.getRestrictionName());
				assertEquals("som - wrong restriction value", expectedSomResValue,
						restrictionInfoObject.getRestrictionValue());
			}
			if ("um".equals(component.getComponentID())) {
				RestrictionInfoObject restrictionInfoObject = component.getRestrictions()[0];
				assertEquals("um - wrong restriction name", expectedUmResName,
						restrictionInfoObject.getRestrictionName());
				assertEquals("um - wrong restriction value", expectedUmResValue,
						restrictionInfoObject.getRestrictionValue());
			}
			if ("secovid".equals(component.getComponentID())) {
				RestrictionInfoObject restrictionInfoObject = component.getRestrictions()[0];
				assertEquals("secovid - wrong restriction name", expectedSecovidResName,
						restrictionInfoObject.getRestrictionName());
				assertEquals("secovid - wrong restriction value", expectedSecovidResValue,
						restrictionInfoObject.getRestrictionValue());
			}
			if ("asm".equals(component.getComponentID())) {
				RestrictionInfoObject restrictionInfoObject = component.getRestrictions()[0];
				assertEquals("asm - wrong restriction name", expectedAsmResName,
						restrictionInfoObject.getRestrictionName());
				assertEquals("asm - wrong restriction value", expectedAsmResValue,
						restrictionInfoObject.getRestrictionValue());
			}
		}
	}

	/**
	 * Validate if values (e.g. expire date or restriction value) are increased or decreased for modules. The differences are the same for all modules.
	 * 
	 * @param licenceDifferences
	 * 			A list of all differences that could be detected between old and new license.
	 * @param expectedSize
	 * 			The expected number of license differences between old and new license.
	 * @param expectedGrade
	 * 			The expected grade (e.g. UPGRADE) of the license update.
	 * @param expectedOldValue
	 * 			The expected old value. 
	 * @param expectedNewValue
	 * 			The expected new value.
	 * @param expectedModuleIds
	 *          Names of the changed modules.
	 */
	private static void validateDifferenceList(final List<LicenceDifference> licenceDifferences, final int expectedSize,
			final Grade expectedGrade, final String expectedOldValue, final String expectedNewValue, String... expectedModuleIds) {
		assertNotNull("licenceDifferences must not be null", licenceDifferences);
		assertEquals("Expected size is wrong", expectedSize, licenceDifferences.size());

		validateModuleIds(licenceDifferences, expectedSize, expectedModuleIds);

		for (LicenceDifference difference : licenceDifferences) {
			String moduleId = difference.getName();
			assertEquals(moduleId + ": wrong grade for differences", expectedGrade, difference.getChangeGrade());
			assertNotNull(moduleId + ": differences must not be null", difference.getChildren());
			assertEquals(moduleId + ": wrong size for differences", 1, difference.getChildren().size());
			// verify children
			assertEquals(moduleId + ": wrong grade for children differences", expectedGrade,
					difference.getChildren().get(0).getChangeGrade());
			assertNotNull(moduleId + ": children differences must not be null",
					difference.getChildren().get(0).getChildren());
			assertEquals(moduleId + ": wrong size for children differences", 0,
					difference.getChildren().get(0).getChildren().size());
			assertEquals(moduleId + ": wrong old value for children differences", expectedOldValue,
					difference.getChildren().get(0).getOldValue());
			assertEquals(moduleId + ": wrong new value for children differences", expectedNewValue,
					difference.getChildren().get(0).getNewValue());
		}
	}

	private static void validateDifferenceList_CompleteChangedModuleDifferenceObjects(
			final List<LicenceDifference> licenceDifferences, final int expectedSize, final Grade expectedGrade,
			String... expectedModuleIds) {
		assertNotNull("licenceDifferences must not be null", licenceDifferences);
		assertEquals("Expected size is wrong", expectedSize, licenceDifferences.size());

		validateModuleIds(licenceDifferences, expectedSize, expectedModuleIds);

		for (LicenceDifference difference : licenceDifferences) {
			String moduleId = difference.getName();
			assertEquals(moduleId + ": wrong grade for differences", expectedGrade, difference.getChangeGrade());
			assertNotNull(moduleId + ": differences must not be null", difference.getChildren());
			assertEquals(moduleId + ": wrong size for differences", 0, difference.getChildren().size());
		}
	}

	private static void validateModuleIds(final List<LicenceDifference> licenceDifferences, final int expectedSize,
			String... expectedModuleIds) {
		if (expectedModuleIds != null) {
			List<String> listModuleIds = Arrays.asList(expectedModuleIds);
			assertEquals("Wrong number of moduleIds.", expectedSize, listModuleIds.size());
			for (String id : listModuleIds) {
				boolean found = false;
				for (LicenceDifference difference : licenceDifferences) {
					if (id.equals(difference.getName())) {
						found = true;
						break;
					}
				}
				assertTrue("moduleId " + id + " not contained in differences", found);
			}
		}
	}

	/**
	 * Validate if modules are added or removed from license.
	 * 
	 * @param licenceDifferences
	 * 			A list of all differences that could be detected between old and new license.
	 * @param expectedModuleDifferences
	 * 			The expected differences between old and new license.
	 */
	private static void validateDifferenceList(final List<LicenceDifference> licenceDifferences,
			final Map<String, Grade> expectedModuleDifferences) {
		assertNotNull("licenceDifferences must not be null", licenceDifferences);
		assertEquals("Expected size is wrong", expectedModuleDifferences.size(), licenceDifferences.size());
		for (Entry<String, Grade> entry : expectedModuleDifferences.entrySet()) {
			String moduleId = entry.getKey();
			boolean moduleFound = false;
			boolean gradeCorrect = false;
			for (LicenceDifference difference : licenceDifferences) {
				if (moduleId.equals(difference.getName())) {
					moduleFound = true;

					if (entry.getValue().equals(difference.getChangeGrade())) {
						gradeCorrect = true;
						break;
					}
				}
			}
			assertTrue(moduleId + ": module not found", moduleFound);
			assertTrue(moduleId + ": grade wrong", gradeCorrect);
		}
	}

	private LicenceLogic setupLicenceLogic(String serverTimeZone, Locale locale) {
		LicenceLogic licenceLogic1 = new LicenceLogic();
		licenceLogic1.kernelTimeZoneBean = new KernelTimeZoneBean();
		KernelSettings kernelSettings = new KernelSettingsMaster();
		kernelSettings.setServerTimeZone(serverTimeZone);
		ReflectionUtils.setPrivateField(licenceLogic1.kernelTimeZoneBean, "kernelSettings", kernelSettings);
		LocaleBean localeBean = new LocaleBean();
		localeBean.setLocale(locale);
		ReflectionUtils.setPrivateField(licenceLogic1.kernelTimeZoneBean, "locale", localeBean);
		licenceLogic1.kernelTimeZoneBean.listenKernelSettings(kernelSettings);
		return licenceLogic1;
	}
}