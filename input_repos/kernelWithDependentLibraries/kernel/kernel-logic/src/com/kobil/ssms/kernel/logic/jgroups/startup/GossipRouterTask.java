package com.kobil.ssms.kernel.logic.jgroups.startup;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.GossipRouterManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.task.OneShotSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.utils.ThreadUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

/**
 * 
 * @author Simon Kulessa
 * @deprecated - do not use for now
 */
@Deprecated
public class GossipRouterTask extends OneShotSsmsTask {

	private static final Logger logger = Logger.getLogger(GossipRouterTask.class);
	
	public GossipRouterTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "GossipRouter-StartUp-Task", "");
		setSingleExecutionTask(false);
	}

	public static boolean isRegistrationNode() throws LogicLayerException {
		// Check whether the node is proberly registered inside of the database
		logger.debug("Checking jgroup gossipRouter start up-precondition");

		LocalConfigProvider localConfigProvider = CDIUtils.getReference(LocalConfigProvider.class);
		MembershipLogic membershipLogic = CDIUtils.getReference(MembershipLogic.class);
		
		String nodeID = localConfigProvider.getLocalNodeID();
		SsmsNodeType nodeType = SettingsProducer.getNodeType();

		// Check whether this node is a registration node
		return membershipLogic.isRegistrationNode(nodeID, nodeType);
	}
	
	@Override
	public void runTask() {

		try {
			if (!isRegistrationNode()) {
				return;
			}
		} catch (LogicLayerException e1) {
			throw new RuntimeException("Failed to check this node's configuration", e1);
		}

		int startupCount = 0;
		boolean gossipRouterStarted = false;

		try {			
			GossipRouterManager gossipRouterManager = CDIUtils.getReference(GossipRouterManager.class);
			KernelSettings kernelSettings = CDIUtils.getReference(KernelSettings.class);

			while (true) {
				startupCount++;
				logger.debug("[" + startupCount + "] Starting GossipRouter");

				Scope scope = getAndStartMainTraceScopedSpan();
				try {
					// If an exception occurs the server shall start without jgroups
					gossipRouterManager.init();
					gossipRouterStarted = true;
					return;

				} catch (LogicLayerException e) {
					traceManager.setStatus(Status.INTERNAL);
					String message = "Failed to initialize the gossip router (" + e.getErrorCode() + ")";
					logger.error(message, e);
				} finally {
					if (scope != null) {
						scope.close();
					}
				}

				// Wait for next try
				int timeout = kernelSettings.getClusterStartupRetryDelay();
				logger.debug("[" + startupCount + "] next try to start the GossipRouter in : " + timeout + " seconds");

				// Note: if the JVM decides to interrupt the thread before the timeout is expired, 
				//       the retry will be earlier that configured
				ThreadUtils.sleep(timeout * 1000l);
			}
		} finally {
			logger.info("GossipRouter was started: " + gossipRouterStarted);
		}
	}

}
