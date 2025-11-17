package com.kobil.ssms.kernel.logic.syncservice.consumer;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SyncServiceLogger;
import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;

import io.opencensus.common.Scope;

@ApplicationScoped
public class ThreadedBufferProcessor {

	private static Logger logger = Logger.getLogger(ThreadedBufferProcessor.class);
	
	@Inject
	SsmsSyncServiceProcessor processor;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	SyncServicesMonitor monitoring;
	
	@Inject
	TraceManager traceManager;

	private BlockingQueue<Runnable> blockingQueue;
	private ThreadPoolExecutor poolExecutor;
	
	public void initProcessor() {
		int maxThreads = kernelSettings.getAddressBookTaskHandlers();
		blockingQueue = new ArrayBlockingQueue<>(maxThreads * 2);
		poolExecutor = new ThreadPoolExecutor(10, maxThreads, 1, TimeUnit.MINUTES, blockingQueue);
	}

	private class ConsumerThread<T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> implements Runnable {

		private String threadName;
		private T task;
		private Scope syncServiceConsumerScope;
		
		public ConsumerThread(String threadName, T task, Scope syncServiceConsumerScope) {
			this.threadName = threadName;
			this.task = task;
			this.syncServiceConsumerScope = syncServiceConsumerScope;
		}

		@Override
		public void run() {
			WeldRequestContext requestContext = null;
			WeldSessionContext sessionContext = null;
			
			try {
				monitoring.decrQueueSize();
				Thread.currentThread().setName(threadName);
				
				requestContext = WeldContextUtils.activateRequestContext();
				sessionContext = WeldContextUtils.activateSessionContext();
				
				TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
				tenantCtx.initTenantByTenantLoginId(task.getTenantId());

				processor.process(task);
				
			} catch (Exception e) {
				SyncServiceLogger.writeToLog(task);
				logger.warn("Failed to process synchronization task. See synchronization log files for list of aborted task.", e);
			} finally {
				try {
					WeldContextUtils.deactivateRequestContext(requestContext);
				} finally {
					try {
						WeldContextUtils.deactivateSessionContext(sessionContext);
					} finally {
						if(syncServiceConsumerScope != null) {
							syncServiceConsumerScope.close();
						}

						if (task.getRootScope() != null) {
							task.getRootScope().close();
						}					
					}
				}
			}
		}
	}

	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> void process(T task, Scope syncServiceConsumerScope) {

		boolean rejected = false;
		int blockCount = 0;
		
		do {
			try {
				String threadName = "SsmsSyncService:MessageProcessor" + SettingsProducer.getNodeType().name();
				poolExecutor.execute(traceManager.withSpan(task.getCurrentSpan(),
						new ConsumerThread<T, P>(threadName, task, syncServiceConsumerScope)));

				rejected = false;
			} catch (RejectedExecutionException e) {
				rejected = true;

				blockCount++;
				if (logger.isDebugEnabled()) {
					logger.debug("execution is blocked : " + blockCount);
				} else if (blockCount % 10 == 0) {
					logger.warn("execution is blocked : " + blockCount);
				}

				try {
					Thread.sleep(1000);
				} catch (InterruptedException e1) {
				}
			}
		} while (rejected);
	}

	public void shutdown() {
		
		// Tell poolExecutor to finish off.
		poolExecutor.shutdown();
		
		try {
			// Wait for everything to finish.
			while (!poolExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
				logger.info("Some oustanding tasks could not be processed because of timeout. These will be stored in log file.");
				writeOutstandingTasksToLogfile();
			}

			poolExecutor = null;
			blockingQueue = null;

			logger.info("All oustanding tasks were processed.");
		} catch (InterruptedException e) {
			logger.warn("Unexpected interruption during shutdown.", e);
			logger.warn("Some oustanding tasks might not be stored to file.");
			writeOutstandingTasksToLogfile();
		}
	}

	@SuppressWarnings("unchecked")
	private <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> void writeOutstandingTasksToLogfile() {
		ConsumerThread<T, P> consumerThread = (ConsumerThread<T, P>) poolExecutor.getQueue().poll();
		while (consumerThread != null) {
			SyncServiceLogger.writeToLog(consumerThread.task);
			counterTaskWrittenToLog++;
			consumerThread = (ConsumerThread<T, P>) poolExecutor.getQueue().poll();
		}
	}

	// for unit test only
	private int counterTaskWrittenToLog = 0;
	public int getCounterTaskWrittenToLog() {
		return counterTaskWrittenToLog;
	}
}
