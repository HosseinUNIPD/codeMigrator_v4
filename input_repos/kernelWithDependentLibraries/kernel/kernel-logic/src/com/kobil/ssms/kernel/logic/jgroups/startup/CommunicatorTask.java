package com.kobil.ssms.kernel.logic.jgroups.startup;

import javax.enterprise.event.Event;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.task.OneShotSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.utils.ThreadUtils;

import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

/**
 * Task for initializing the Communicator of JGroups
 *
 * This task will run till the Communicator is started successfully.
 *
 * In case there is a 'real' error related to the JGroups configuration 
 * this Thread will run infinite.
 *
 * @author Simon Kulessa
 * @deprecated - do not use for now
 */
@Deprecated
public class CommunicatorTask extends OneShotSsmsTask {

	private Logger logger = Logger.getLogger(CommunicatorTask.class);
	
	public CommunicatorTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "JGroups-StartUp-Task", "");
		setSingleExecutionTask(false);
	}

	@Override
	public void runTask() {

		int startupCount = 0;
		boolean communicatorStarted = false;
		Event<JGroupsStartupEvent> startup = null;

		try {
			startup = CDIUtils.getReference(Event.class);

			CommunicationManager communicationManager = CDIUtils.getReference(CommunicationManager.class);
			KernelSettings kernelSettings = CDIUtils.getReference(KernelSettings.class);

			while (true) {
				startupCount++;
				logger.debug("[" + startupCount + "] Starting JGroups");
	
				Scope scope = getAndStartMainTraceScopedSpan();
				try {
					// If an exception occurs the server shall start without jgroups
					communicationManager.init();
					communicatorStarted = true;
					return;
	
				} catch (LogicLayerException e) {
					traceManager.setStatus(Status.INTERNAL);
					String message = "Failed to initialize the jgroups communication (" + e.getErrorCode() + ")";
					logger.error(message, e);
				} finally {
					if (scope != null) {
						scope.close();
					}
				}

				JGroupsStartupEvent event = new JGroupsStartupEvent();
				event.setStarted(false);

				startup.fire(event);
				
				// Wait for next try
				int timeout = kernelSettings.getClusterStartupRetryDelay();
				logger.debug("[" + startupCount + "] next try to start JGroups in : " + timeout + " seconds");
	
				// Note: if the JVM decides to interrupt the thread before the timeout is expired, 
				//       the retry will be earlier that configured
				ThreadUtils.sleep(timeout * 1000l);
			}
		} finally {
			logger.info("JGroups was started: " + communicatorStarted);

			if (startup != null) {
				JGroupsStartupEvent event = new JGroupsStartupEvent();
				event.setStarted(communicatorStarted);
	
				startup.fire(event);
			}
		}
	}
	
}
