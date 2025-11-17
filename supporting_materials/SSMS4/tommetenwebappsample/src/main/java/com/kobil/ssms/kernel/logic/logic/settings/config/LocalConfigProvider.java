package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.File;
import java.io.InputStream;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;

@ApplicationScoped
public class LocalConfigProvider {

	private static final Logger logger = LogManager.getLogger(LocalConfigProvider.class);
	
	protected volatile LocalConfig localConfig;
	
	public LocalConfig getLocalConfig() {
		return localConfig;
	}	

	public String getLocalNodeID() {

		NodeConfig nodeConfig = getLocalConfig().getNode();
		assert (nodeConfig != null);

		return nodeConfig.getNodeID();
	}

	@PostConstruct
	void init() {
		localConfig = readConfig();
	}

	private LocalConfig readConfig() {
		LocalConfig config;
		
		File configFile = new File(SettingsProducer.getSsmsHome(), "/configutil/config.xml");
		
		if (configFile.exists()) {
			try {
				JAXBContext jc = JAXBContext.newInstance(LocalConfig.class);
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				config = (LocalConfig) unmarshaller.unmarshal(configFile);
				
			} catch (JAXBException e) {
				config = new LocalConfig();
				logger.warn("Exception reading configuration file - " + configFile.getAbsolutePath() , e);
			}
		} else {
			logger.info("/configutil/config.xml not found. Starting with default configuration");
			config = new LocalConfig();  
		}

		return config;
	}
	
	public LocalConfig readConfig(InputStream inputStream) throws JAXBException {
		LocalConfig config;
		
		JAXBContext jc = JAXBContext.newInstance(LocalConfig.class);
		Unmarshaller unmarshaller = jc.createUnmarshaller();
		config = (LocalConfig) unmarshaller.unmarshal(inputStream);

		return config;
	}
	
	public void writeConfig(NodeConfig nodeConfig) throws LogicLayerInternalErrorException {
		
		try {
			LocalConfig localConfigClone = (LocalConfig) localConfig.clone();
			localConfigClone.setNode(nodeConfig);
			writeConfig(localConfigClone);
		} catch (CloneNotSupportedException e) {
			throw new LogicLayerInternalErrorException("Error writing config file", e);
		} 
		
	}
	
	public void writeConfig(SetupConfig setupConfig) throws LogicLayerInternalErrorException {

		try {
			LocalConfig localConfigClone = (LocalConfig) localConfig.clone();
			localConfigClone.setSetup(setupConfig);
			writeConfig(localConfigClone);
		} catch (CloneNotSupportedException e) {
			throw new LogicLayerInternalErrorException("Error writing config file", e);
		} 

	}

	public void writeConfig(DatabaseConfig databaseConfig) throws LogicLayerInternalErrorException {
		
		try {
			LocalConfig localConfigClone = (LocalConfig) localConfig.clone();
			localConfigClone.setDatabase(databaseConfig);
			writeConfig(localConfigClone);
		} catch (CloneNotSupportedException e) {
			throw new LogicLayerInternalErrorException("Error writing config file", e);
		} 
	}
	
	/**
	 * @param configObject
	 * @throws LogicLayerInternalErrorException
	 * @throws JAXBException
	 */
	public synchronized void writeConfig(LocalConfig configObject) throws LogicLayerInternalErrorException {
		
		File configFile = null;
		try {
			File configUtilDir = new File(SettingsProducer.getSsmsHome(), "configutil");
			
			if(!configUtilDir.exists()) {
				boolean flag = configUtilDir.mkdir();
				if (!flag) {
					throw new LogicLayerInternalErrorException
							("Error creating the directory: " + configUtilDir.getAbsolutePath());
				}
			}

			configFile = new File(configUtilDir, "config.xml");

			JAXBContext jc = JAXBContext.newInstance(LocalConfig.class);
			Marshaller marshaller = jc.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			marshaller.marshal(configObject, configFile);
			
			localConfig = configObject;

		} catch (JAXBException e) {
			throw new LogicLayerInternalErrorException("Error writing config file - " + configFile.getAbsolutePath(), e);
		}
	}
}
