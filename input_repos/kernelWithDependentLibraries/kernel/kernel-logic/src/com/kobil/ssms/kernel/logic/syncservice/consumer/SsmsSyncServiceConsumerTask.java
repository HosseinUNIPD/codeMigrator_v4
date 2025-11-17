package com.kobil.ssms.kernel.logic.syncservice.consumer;

import com.kobil.ssms.kernel.Constants;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTask;
import com.kobil.ssms.kernel.logic.syncservice.SsmsDataSyncTaskHandler;
import com.kobil.ssms.kernel.logic.syncservice.SsmsSyncServiceBuffer;
import com.kobil.ssms.kernel.logic.task.AlwaysRunningSsmsTask;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.opencensus.common.Scope;
import io.opencensus.trace.Status;

/**
 * Thread for triggering the {@link SsmsSyncServiceProcessor} to process an {@link SsmsDataSyncTask}. 
 */
public class SsmsSyncServiceConsumerTask extends AlwaysRunningSsmsTask {

	private static final String PROCESSING_TASK_SPAN_NAME = "Processing Synchronization Task: %s";

	SsmsSyncServiceBuffer syncServiceBuffer;
	
	ThreadedBufferProcessor messageProcessor;

	public SsmsSyncServiceConsumerTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), "SsmsSyncService",
				"TaskConsumer" + SettingsProducer.getNodeType().name(), null, null);
	}

	@Override
	protected void init() {
		syncServiceBuffer = CDIUtils.getReference(SsmsSyncServiceBuffer.class);
		assert (syncServiceBuffer != null);
		
		syncServiceBuffer.initSyncServiceBuffer();
		
		messageProcessor = CDIUtils.getReference(ThreadedBufferProcessor.class);
		assert (messageProcessor != null);
		
		messageProcessor.initProcessor();
	}

	@Override
	protected void processStep() {
		try {
			processTask();
		} catch (Exception e) {
			traceSSException();
			throw e;
		}
	}

	@SuppressWarnings("unchecked")
	public <T extends SsmsDataSyncTask<P, T>, P extends SsmsDataSyncTaskHandler<T, P>> void processTask() {
		T task = (T) syncServiceBuffer.getTask();
		
		if (task != null) {
			// This scope span will be closed after finishing processing in {@link ThreadedBufferProcessor#ConsumerThread }
			Scope syncServiceConsumerScope = null;
			if (traceManager.isTracingEnable()) {
				syncServiceConsumerScope = traceManager.startScopedSpanWithExplicitParent(
						String.format(PROCESSING_TASK_SPAN_NAME, task.getTaskName()), task.getCurrentSpan());

				task.setCurrentSpan(traceManager.getCurrentSpan());

				traceManager.putAttributes(() -> new TraceAttributesBuilder()
						.add(Constants.TRACING_TASK_ID, task.getTaskId())
						.add(Constants.TRACING_TASK_NAME, task.getTaskName())
						.add(Constants.TRACING_TENANT_ID, task.getTenantId())
						.add(Constants.TRACING_RESOURCE_ID, task.getResourceId())
						.add(Constants.TRACING_RESOURCE_NAME, task.getResourceName())
						.add(Constants.TRACING_TASK_ACTION, task.getAction().name())
						.add(Constants.TRACING_ROOT_SPAN_CONTEXT,
								(task.getCurrentSpan() == null) ? null : task.getCurrentSpan().getContext().toString())
						.build());
			}

			messageProcessor.process(task, syncServiceConsumerScope);
		}
	}

	private void processAllTasks() {
		while (!syncServiceBuffer.isEmpty()) {
			processTask();
		}
	}

	private void traceSSException() {
		String errMgs = "Error, executing Sync Service Task Consumer";
		traceManager.setStatus(Status.INTERNAL);
		traceManager.putAttribute(Constants.TRACING_INFO_ATTR, getAttributeValue(errMgs));
		traceManager.addAnnotation("ERROR:" + errMgs);
	}

	@Override
	protected void afterShutDown() {
		processAllTasks();
		messageProcessor.shutdown();
		syncServiceBuffer.destroySyncServiceBuffer();
		super.afterShutDown();
	}
}