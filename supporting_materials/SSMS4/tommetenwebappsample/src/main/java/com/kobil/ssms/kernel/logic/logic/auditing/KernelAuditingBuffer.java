package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.concurrent.ConcurrentLinkedQueue;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tracing.SpanInformationLogicKernel;

@ApplicationScoped
public class KernelAuditingBuffer {
	
	private static final Logger auditingLogger = LogManager.getLogger("auditingLogger");

	@Inject
	TenantContext tenantCtx;
	
	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;
	
	@Inject
	SpanInformationLogicKernel spanInfoLogic;

	private ConcurrentLinkedQueue<KernelAuditing> queue;

	@PostConstruct
	public void init() {
		queue = new ConcurrentLinkedQueue<>();
	}

	/**
	 * Tries to add {@link KernelAuditing} object to {@link KernelAuditingBuffer}'s queue for subsequent saving into DB
	 * 
	 * @param kernelAuditing - {@link KernelAuditing} object to be placed to {@link KernelAuditingBuffer}'s queue
	 * @return true(if {@link KernelAuditing} object has been added to the queue), otherwise - false;
	 */
	public boolean add(KernelAuditing kernelAuditing) {
		
		if (kernelAuditing.getKsTid() == null) {
			kernelAuditing.setKsTid(tenantCtx.getKsTenantId());
		}
		
		if (queue.size() >= kernelSettings.getAuditingsBufferSize()) {
			//if queue is full
			spanInfoLogic.addAnnotation(kernelAuditing, SpanInformationLogicKernel.KERNEL_AUDITING_ENTRY_WRITTEN_TO_REPORT_LOG);
			auditingLogger.info(KernelAuditingUtils.convertToCsvFormat(kernelAuditing));
			return false;
		}
		
		spanInfoLogic.addAnnotation(kernelAuditing, SpanInformationLogicKernel.KERNEL_AUDITING_ENTRY_BUFFERED);
		return queue.add(kernelAuditing);
	}

	public KernelAuditing getOne() {
		return queue.poll();
	}

	public int getSize() {
		return queue.size();
	}
	
	public int getMaximumAuditingsToStore() {
		return kernelSettings.getMaximumAuditingsToStoreAtOnce();
	}

	public int getMaximumTimeToWaitForStorage() {
		return kernelSettings.getAuditingsStorageTime() * 1000;
	}

}
