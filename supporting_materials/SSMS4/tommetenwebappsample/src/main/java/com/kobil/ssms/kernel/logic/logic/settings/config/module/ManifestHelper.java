package com.kobil.ssms.kernel.logic.logic.settings.config.module;

import java.io.File;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;

/**
 * 
 * @author tdesai
 *
 */
public class ManifestHelper {
	
	private final static Logger logger = LogManager.getLogger(ManifestHelper.class);
	
	
	
	public static ModuleManifest readModuleManifest(File parent) throws LogicLayerInternalErrorException {
		File manifestFile = new File(parent, "manifest.xml");
		if (!manifestFile.exists()) {
			// For example the folder '.svn' in the test-environment has no manifest.xml -> ignore this folder/module.
			String message = "Manifest file does not exist in folder " + parent.getAbsolutePath()
					+ ". Module is ignored: " + parent.getName();
			logger.warn(message);
			// throw new ConfigurationUtilityException(ErrorCode.INTERNAL_SERVER_ERROR, message);
			return null;
		}
		if (!manifestFile.isFile()) {
			String message = "Cannot read manifest file for module " + parent.getName() + " in folder "
					+ parent.getAbsolutePath() + ". Manifest file is not a file.";
			throw new LogicLayerInternalErrorException(message);
		}

		return convertManifestFileToModuleManifest(manifestFile);
	}


	public static ModuleManifest convertManifestFileToModuleManifest(File manifestFile) throws LogicLayerInternalErrorException {
		ModuleManifest manifest;
		try {
			JAXBContext jc = JAXBContext.newInstance(ModuleManifest.class);
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			manifest = (ModuleManifest) unmarshaller.unmarshal(manifestFile);
		} catch (JAXBException e) {
			String message = "Exception reading manifest file: " + manifestFile.getAbsolutePath();
			throw new LogicLayerInternalErrorException(message, e);
		}
		
		return manifest;
	}
}
