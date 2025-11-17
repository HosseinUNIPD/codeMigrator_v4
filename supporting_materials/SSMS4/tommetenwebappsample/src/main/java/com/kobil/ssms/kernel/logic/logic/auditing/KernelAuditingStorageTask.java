package com.kobil.ssms.kernel.logic.logic.auditing;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import org.apache.commons.lang.math.NumberUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.task.AlwaysRunningSsmsTask;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 * @author emil
 *
 */
public class KernelAuditingStorageTask extends AlwaysRunningSsmsTask {
	
	private static final Logger logger = LogManager.getLogger(KernelAuditingStorageTask.class);
	private static final Logger auditingLogger = LogManager.getLogger("auditingLogger");
	
	public static final String TASK_NAME = "KernelAuditingStorageTask";
	private static final int SLEEP_TIME = 1000;
	
	private EntityManagerProducer entityManagerProducer;
	private KernelAuditingBuffer kernelAuditingBuffer;
	private long waitingSince;
	
	public KernelAuditingStorageTask() {
		super(CDIUtils.getReference(MasterTenant.class).getKsTenantId(), TASK_NAME);
	}
	
	@Override
	protected void init() {
		entityManagerProducer = CDIUtils.getReference(EntityManagerProducer.class);
		kernelAuditingBuffer = CDIUtils.getReference(KernelAuditingBuffer.class);
	}

	@Override
	protected void processStep() {
		storeAuditings();
		sleep();
	}
	
	@Override
	protected void afterShutDown() {
		storeRemainedAuditingEntries();
		super.afterShutDown();
	}

	private void storeRemainedAuditingEntries() {
		logger.info("Remained Auditing Entries storing...");
		storeBatch(kernelAuditingBuffer.getSize());
	}

	private void storeAuditings() {

		int storeAtOnce = kernelAuditingBuffer.getMaximumAuditingsToStore();
		int maximumTimeToWaitForStorage = kernelAuditingBuffer.getMaximumTimeToWaitForStorage();
		int queueSize = kernelAuditingBuffer.getSize();
		int storedAuditings = 0;
		
		do {
			if(kernelAuditingBuffer.getSize() == NumberUtils.INTEGER_ZERO) {
				break;
			}
			
			if (kernelAuditingBuffer.getSize() < storeAtOnce
					&& (System.currentTimeMillis() - waitingSince) < maximumTimeToWaitForStorage) {
				break;
			}
			
			storedAuditings += storeBatch(storeAtOnce);
			
		} while(!shutDown);

		traceManager.putAttribute(Constants.TRACING_TOTAL_AUDITING_ENTRIES_NUMBER, getAttributeValue(queueSize));
		traceManager.putAttribute(Constants.TRACING_STORED_AUDITING_ENTRIES_NUMBER, getAttributeValue(storedAuditings));
		
	}

	private int storeBatch(int storeAtOnce) {
		
		if (storeAtOnce == NumberUtils.INTEGER_ZERO)
			return 0;
		
		List<KernelAuditing> auditingsFromQueue = new ArrayList<>(storeAtOnce);

		for (int i = 0; i < storeAtOnce; i++) {
			KernelAuditing kernelAuditing = kernelAuditingBuffer.getOne();
			if(kernelAuditing == null) {
				break;
			}
			auditingsFromQueue.add(kernelAuditing);
		}

		if (!auditingsFromQueue.isEmpty()) {
			EntityManager entityManager = null;
			try {
				entityManager = entityManagerProducer.getUnmanagedEntitymanager();
				EntityTransaction transaction = entityManager.getTransaction();
				transaction.begin();
				for (KernelAuditing kernelAuditing : auditingsFromQueue) {
					entityManager.persist(kernelAuditing);
				}
				transaction.commit();
			} catch (Exception e) {
				logger.error("Exception during kernel auditings persistence", e);
				logger.info("Storing into log-file started...");
				for(KernelAuditing kernelAuditing : auditingsFromQueue) {
					auditingLogger.info(KernelAuditingUtils.convertToCsvFormat(kernelAuditing));
				}
				logger.info("Storing into log-file completed.");
			} finally {
				EntityManagerHelper.close(entityManager);
			}
		}

		waitingSince = System.currentTimeMillis();
		return auditingsFromQueue.size();
	}

	private void sleep() {
		try {
			Thread.sleep(SLEEP_TIME);
		} catch (InterruptedException e) {
			interrupt();
		}
	}
}
