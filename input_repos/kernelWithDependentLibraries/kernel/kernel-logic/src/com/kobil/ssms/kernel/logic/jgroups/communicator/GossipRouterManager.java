package com.kobil.ssms.kernel.logic.jgroups.communicator;

import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.stack.GossipRouter;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.NodeConfig;

/**
 * 
 * @author Simon Kulessa
 *
 */
@ApplicationScoped
public class GossipRouterManager {
	
	private static final Logger logger = LogManager.getLogger(GossipRouterManager.class);

	@Inject
	LocalConfigProvider localConfigProvider;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	private GossipRouter gossipRouter;

	public synchronized void init() throws LogicLayerException {
		logger.info("Starting gossip router");

		if (isActive()) {
			throw new LogicLayerException(CommunicationErrorCodes.GOSSIPROUTER_IS_ALREADY_ACTIVE,
					"An active gossip router already exists");
		}

		System.setProperty("java.net.preferIPv4Stack", "true");

		NodeConfig nodeConfig = localConfigProvider.getLocalConfig().getNode();

		String networkAdapterIp = nodeConfig.getNetworkAdapterIP();
		if (networkAdapterIp != null) {
			networkAdapterIp = networkAdapterIp.trim();
			if (networkAdapterIp.length() > 0) {
				logger.info("Network adapter IP for gossip router: " + networkAdapterIp);
			} else {
				logger.info("Network adapter IP for gossip router is not set. Will use any adapter.");
				networkAdapterIp = null;
			}
		} else {
			logger.info("Network adapter IP for gossip router is not set. Will use any adapter.");
		}
	
		int port = kernelSettings.getClusterRegistrationPort();
		this.gossipRouter = (new GossipRouter(networkAdapterIp, port).jmx(true));
		
		try {
			this.gossipRouter.start();
		} catch (Exception e) {
			throw new LogicLayerException(CommunicationErrorCodes.GOSSIPROUTER_FAILED_TO_START, "The gossip router could not be started", e);
		}
		logger.info("Gossip router started on port " + gossipRouter.port() + "; networkAdapterIp="
				+ (networkAdapterIp == null ? "any" : networkAdapterIp));
	}

	public synchronized boolean isActive() {
		if (this.gossipRouter != null) {
			return gossipRouter.running();
		}

		return false;
	}

	@PreDestroy
	public synchronized void close() {
		this.gossipRouter.stop();
	}
}
