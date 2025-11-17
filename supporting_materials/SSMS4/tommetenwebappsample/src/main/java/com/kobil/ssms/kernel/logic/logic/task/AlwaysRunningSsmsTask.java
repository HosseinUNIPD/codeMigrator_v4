/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.task;

import java.util.UUID;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelRole;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.opencensus.common.Scope;

/**
 * @author emil
 *
 */
public abstract class AlwaysRunningSsmsTask extends SsmsTask {

	private static final Logger logger = LogManager.getLogger(AlwaysRunningSsmsTask.class);

	private static final long SLEEP_TIME_AFTER_EXCEPTION = 1000;

	protected boolean shutDown = false;

	public AlwaysRunningSsmsTask(UUID ksTenantId, String groupName) {
		super(ksTenantId, groupName);
		setSingleExecutionTask(false);
		setParentSpan(null);
	}
	
	public AlwaysRunningSsmsTask(UUID ksTenantId, String groupName, String name) {
		super(ksTenantId, groupName, name);
		setSingleExecutionTask(false);
		setParentSpan(null);
	}
	
	public AlwaysRunningSsmsTask(UUID ksTenantId, String groupName, String name, KernelRole kernelRole, String commonName) {
		super(ksTenantId, groupName, name, kernelRole, commonName);
		setSingleExecutionTask(false);
		setParentSpan(null);
	}

	@Override
	public SsmsTaskExecutionType getSsmsTaskExecutionType() {
		return SsmsTaskExecutionType.ALWAYS_RUNNING;
	}

	@Override
	public void runTask() {
		logger.info("{} for {} started", getTaskName(), getContextNodeType());
		init();
		while(!shutDown) {
			try(Scope scope = getAndStartMainTraceScopedSpan()) {

				processStep();

			} catch (Exception e) {
				logger.warn(String.format("%s for %s step throw exception:", getTaskName(), getContextNodeType()), e);
				try {
					Thread.sleep(SLEEP_TIME_AFTER_EXCEPTION);
				} catch (InterruptedException ex) {
					//skip it
				}
			}
		}
		afterShutDown();
	}

	/**
	 * When called, the thread will be stopped after the current run.
	 */
	public void shutdown() {
		shutDown = true;
	}

	protected abstract void processStep();
	protected abstract void init();

	protected void afterShutDown() {
		logger.info("{} for {} is shutdown", getTaskName(), getContextNodeType());
	}

	protected void interrupt() {
		if (shutDown) {
			Thread.currentThread().interrupt();
		}
	}
}
