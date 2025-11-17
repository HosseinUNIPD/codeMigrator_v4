package com.kobil.ssms.kernel.logic.jgroups.startup;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Event;
import javax.inject.Inject;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.GossipRouterManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 *
 * @author Simon Kulessa
 */
@ApplicationScoped
@UsedOutsideOfRequestScope
public class JGroupsStartUp {

	private Logger logger = Logger.getLogger(JGroupsStartUp.class);

	@Inject
	LocalConfigProvider localConfigProvider;

	@Inject
	MembershipLogic membershipLogic;
	
	@Inject
	CommunicationManager communicationManager;
	
	@Inject
	GossipRouterManager gossipRouterManager;

	@Inject
	Event<JGroupsStartupEvent> startup;
	
	public boolean startupGossipRouter() {

		try {
			// Check whether the node is proberly registered inside of the database
			logger.debug("Checking jgroup gossipRouter start up-precondition");

			String nodeID = localConfigProvider.getLocalNodeID();
			SsmsNodeType nodeType = SettingsProducer.getNodeType();

			// Check whether this node is a registration node
			if (membershipLogic.isRegistrationNode(nodeID, nodeType) == false) {
				logger.info("This node is not a registration node. GossipRouter will not be started.");
				return false;
			}

			logger.info("Starting GossipRouter");

			// If an exception occurs the server shall start without jgroups
			gossipRouterManager.init();

			return true;

		} catch (LogicLayerException e) {

			String message = "Failed to initialize the gossip router (" + e.getErrorCode() + ")";
			logger.error(message, e);

			return false;
		}	
	}

	private boolean startupCommunicator() {

		// If an exception occurs the server shall start without jgroups
		try {
			communicationManager.init();
			return true;

		} catch (LogicLayerException e) {

			String message = "Failed to initialize the jgroups communication (" + e.getErrorCode() + ")";
			logger.error(message, e);

			return false;
		}
	}
	
	public void startupJGroups() {

		boolean communicatorStarted = false;
		try {
			boolean gossipRouterStarted = startupGossipRouter();
			logger.info("GossipRouter was " + (gossipRouterStarted ? "" : "not ") + "started.");

		} catch (Exception e) {
			String message = "Failed to initialize gossiprouter";
			logger.error(message, e);
		}

		try {
			communicatorStarted = startupCommunicator();
		} catch (Exception e) {

			String message = "Failed to initialize jgroups";
			logger.error(message, e);
		}

		logger.log(communicatorStarted ? Level.INFO : Level.ERROR, 
				   "Communicator was " + (communicatorStarted ? "" : "not ") + "started.");

		JGroupsStartupEvent event = new JGroupsStartupEvent();
		event.setStarted(communicatorStarted);

		startup.fire(event);
	}
}
