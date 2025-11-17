package com.kobil.ssms.kernel.logic.settings.config;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import com.kobil.ssms.kernel.logic.DatabaseTypes;

/**
 * fake implementation of {@link LocalConfigProvider}. 
 */
@ApplicationScoped
public class LocalConfigProviderFake extends LocalConfigProvider {
	public static final String NODE_ID = "TestNode";

	@PostConstruct
	public void setup() {
		NodeConfig nodeConfig = new NodeConfig();
		nodeConfig.setNodeID(NODE_ID);
		this.localConfig = new LocalConfig();
		localConfig.setNode(nodeConfig);
	}
	
	@Override
	public String getLocalNodeID() {
		return localConfig.getNode().getNodeID();
	}
	
	public void setDbData(DatabaseTypes dbType, String schema) {
		DatabaseConfig databaseConfig = getLocalConfig().getDatabase();
		databaseConfig.setDatabaseType(dbType.name());
		databaseConfig.setAdminName(schema);		
	}
}
