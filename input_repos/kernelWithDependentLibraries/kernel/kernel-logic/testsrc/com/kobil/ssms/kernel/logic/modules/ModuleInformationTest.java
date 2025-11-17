package com.kobil.ssms.kernel.logic.modules;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Date;
import java.util.List;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.info.KsEntry;


/**
 *@author Husam Albaroudi
 */

public class ModuleInformationTest {

	private ModuleInformation moduleInformation = new ModuleInformation();

	private String deployedModuleVersion = "3.3.0-SNAPSHOT";

	@Test
	public void getModulePropertiesTextExcludeDeployedModuleVersion_emptyPropertiesList() throws Exception {

		assertNotNull(moduleInformation.moduleProperties);
		assertEquals(0, moduleInformation.moduleProperties.size());

		List<KsEntry> moduleProperties = moduleInformation.getModulePropertiesTextExcludeDeployedModuleVersion();

		assertNotNull(moduleProperties);
		assertEquals(0, moduleProperties.size());
	}

	@Test
	public void getModulePropertiesTextExcludeDeployedModuleVersion_expectedList() throws Exception {

		setupModulePropertiesList();

		assertNotNull(moduleInformation.moduleProperties);
		assertNotEquals(0, moduleInformation.moduleProperties.size());
		assertTrue(isKeyInList(moduleInformation.getModuleProperties(), ModuleControl.DEPLOYED_VERSION));

		List<KsEntry> modulePropertiesTextExcludeDeployedModuleVersion = moduleInformation
				.getModulePropertiesTextExcludeDeployedModuleVersion();

		assertNotNull(modulePropertiesTextExcludeDeployedModuleVersion);
		assertNotEquals(0, modulePropertiesTextExcludeDeployedModuleVersion.size());
		assertFalse(isKeyInList(modulePropertiesTextExcludeDeployedModuleVersion, ModuleControl.DEPLOYED_VERSION));
	}

	@Test
	public void getDeployedModuleVersion_expectedDeployedModuleVersionValue() throws Exception {

		setupModulePropertiesList();
		
		assertNotNull(moduleInformation.moduleProperties);
		assertNotEquals(0, moduleInformation.moduleProperties.size());

		String deployedModuleVersionFromList = moduleInformation.getDeployedModuleVersion();

		assertNotNull(deployedModuleVersionFromList);
		assertEquals(deployedModuleVersion, deployedModuleVersionFromList);
	}
	
	@Test
	public void getDeployedModuleVersion_emptyPropertiesList() throws Exception {

		assertNotNull(moduleInformation.moduleProperties);
		assertEquals(0, moduleInformation.moduleProperties.size());

		String deployedModuleVersion = moduleInformation.getDeployedModuleVersion();

		assertNotNull(deployedModuleVersion);
		assertEquals("", deployedModuleVersion);
	}

	private void setupModulePropertiesList() {
		moduleInformation.addProperty("key", "value");
		moduleInformation.addProperty(ModuleControl.DEPLOYED_VERSION, deployedModuleVersion);
		moduleInformation.addProperty("SCM-Version", "555444");
		moduleInformation.addProperty("Built-On", (new Date()).toString());
	}

	private static boolean isKeyInList(List<KsEntry> moduleProperties, String key) {
		for (KsEntry ksEntry : moduleProperties) {
			if (key.equals(ksEntry.getName()) == true) {
				return true;
			}
		}
		return false;
	}
}
