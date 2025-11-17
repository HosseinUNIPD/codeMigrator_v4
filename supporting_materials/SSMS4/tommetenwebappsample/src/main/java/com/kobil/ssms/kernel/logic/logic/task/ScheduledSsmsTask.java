/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.task;

import java.time.LocalDateTime;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author emil
 *
 */
public class ScheduledSsmsTask {
	private SsmsTask ssmsTask;
	private Future<?> future;

	public ScheduledSsmsTask(SsmsTask ssmsTask, Future<?> future) {
		this.ssmsTask = ssmsTask;
		this.future = future;
	}

	public SsmsTask getSsmsTask() {
		return ssmsTask;
	}
	
	public Future<?> getFuture() {
		return future;
	}

	public Information getInformation() {
		LocalDateTime lastExecution = null;
		LocalDateTime nextExecution = null;
		if (SsmsTaskExecutionType.INTERVAL.equals(ssmsTask.getSsmsTaskExecutionType())) {
			lastExecution = ((IntervalSsmsTask) ssmsTask).getLastExecution();
			nextExecution = LocalDateTime.now().plusSeconds(((ScheduledFuture<?>)future).getDelay(TimeUnit.SECONDS));
		}
		return new Information(ssmsTask.getTaskName(), ssmsTask.getSsmsTaskExecutionType(), nextExecution, lastExecution);
	}
	
	
	public class Information {
		private String name;
		private SsmsTaskExecutionType ssmsTaskExecutionType;
		private LocalDateTime nextExecution;
		private LocalDateTime lastExecution;
		
		public Information(String name, SsmsTaskExecutionType ssmsTaskExecutionType, LocalDateTime nextExecution,
				LocalDateTime lastExecution) {
			this.name = name;
			this.ssmsTaskExecutionType = ssmsTaskExecutionType;
			this.nextExecution = nextExecution;
			this.lastExecution = lastExecution;
		}

		public String getName() {
			return name;
		}

		public SsmsTaskExecutionType getSsmsTaskExecutionType() {
			return ssmsTaskExecutionType;
		}

		public LocalDateTime getNextExecution() {
			return nextExecution;
		}

		public LocalDateTime getLastExecution() {
			return lastExecution;
		}

		@Override
		public String toString() {
			return "Information [name=" + name + ", ssmsTaskExecutionType=" + ssmsTaskExecutionType + ", nextExecution="
					+ nextExecution + ", lastExecution=" + lastExecution + "]";
		}
	}
}
