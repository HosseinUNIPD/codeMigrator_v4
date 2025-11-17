package com.kobil.ssms.kernel.logic.logic.task;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class IntervalSsmsTask extends SsmsTask {
	
	private LocalDateTime lastExecution;

	public IntervalSsmsTask(UUID ksTenantId, String groupName) {
		super(ksTenantId, groupName);
	}
	
	public IntervalSsmsTask(UUID ksTenantId, String groupName, String name) {
		super(ksTenantId, groupName, name);
	}

	@Override
	public void runTask() {
		execute();
		lastExecution = LocalDateTime.now();
	}
	
	public abstract void execute();
	
	@Override
	public SsmsTaskExecutionType getSsmsTaskExecutionType() {
		return SsmsTaskExecutionType.INTERVAL;
	}

	public LocalDateTime getLastExecution() {
		return lastExecution;
	}
}
