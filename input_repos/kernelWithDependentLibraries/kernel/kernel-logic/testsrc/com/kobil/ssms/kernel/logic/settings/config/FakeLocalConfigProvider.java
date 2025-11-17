package com.kobil.ssms.kernel.logic.settings.config;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

/**
 * fake implementation of {@link LocalConfigProvider}
 * 
 * @deprecated use {@link LocalConfigProviderFake} instead.
 */
@ApplicationScoped
@Deprecated
public class FakeLocalConfigProvider extends LocalConfigProvider {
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
}
