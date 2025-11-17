package com.kobil.ssms.kernel.logic.logic.task;

import java.util.UUID;

import com.kobil.ssms.kernel.logic.entity.KernelRole;

/**
 * @author emil
 *
 */
public abstract class OneShotSsmsTask extends SsmsTask {

	public OneShotSsmsTask(UUID ksTenantId, String groupName, String name) {
		super(ksTenantId, groupName, name);
	}
	
	public OneShotSsmsTask(UUID ksTenantId, String groupName, String name, KernelRole kernelRole, String commonName) {
		super(ksTenantId, groupName, name, kernelRole, commonName);
	}
	
	@Override
	public SsmsTaskExecutionType getSsmsTaskExecutionType() {
		return SsmsTaskExecutionType.ONE_SHOT;
	}

}
