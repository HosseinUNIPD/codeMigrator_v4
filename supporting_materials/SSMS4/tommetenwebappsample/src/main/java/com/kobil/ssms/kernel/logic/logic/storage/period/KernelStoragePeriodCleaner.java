package com.kobil.ssms.kernel.logic.logic.storage.period;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelAuditing;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;

/**
 * Class contains the KERNEL implementation of the {@link StoragePeriodCleaner} interface functions.
 * Remove {@link KernelAuditing} entries where storage period has elapsed.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
@RequestScoped
public class KernelStoragePeriodCleaner implements StoragePeriodCleaner {

	private static final Logger logger = LogManager.getLogger(KernelStoragePeriodCleaner.class);

	private static final String MODULE_ID = KernelModuleControl.ID;

	@Inject
	private KernelAuditingLogic kernelAuditingLogic;

	@Inject
	private EntityManager entityManager;

	@Override
	public StoragePeriodResult removeData(int storagePeriod, boolean dryRun, int hibernateBatchSize,
			StoragePeriodTaskManager storagePeriodTaskManager, long totalCountRemovedItems) {
		if (dryRun) {
			storagePeriodTaskManager.setCurrentState(MODULE_ID + ": DryRun started");
			logger.debug("Count the entries to be removed during the dry run.");
			long numberOfEntries = kernelAuditingLogic.getNumberOfKernelAudits(storagePeriod);
			logger.debug("Number of entries determined during the dry run: " + numberOfEntries);
			storagePeriodTaskManager.setCurrentState(MODULE_ID + ": DryRun detected " + numberOfEntries + " items to be removed");
			return new StoragePeriodResult(MODULE_ID, numberOfEntries);
		}

		logger.debug("Determine number of audits to be removed.");
		List<KernelAuditing> entriesToRemove = kernelAuditingLogic.getKernelAuditingList(storagePeriod,
				hibernateBatchSize);
		int size = entriesToRemove.size();
		logger.debug("Number of audits to be removed: " + size + "(hibernateBatchSize=" + hibernateBatchSize + ")");

		if (entriesToRemove.isEmpty()) {
			return new StoragePeriodResult(MODULE_ID, 0);
		}

		EntityTransaction transaction = entityManager.getTransaction();
		if (transaction != null && transaction.isActive() == false) {
			transaction.begin();
		}

		logger.debug("Start removal; already deleted items:" + totalCountRemovedItems);
		long start = System.currentTimeMillis();
		int itr = 0;
		for (KernelAuditing kernelAuditing : entriesToRemove) {
			entityManager.remove(kernelAuditing);
			++itr;
			totalCountRemovedItems = totalCountRemovedItems + 1;

			if ((itr % hibernateBatchSize) == 0) {
				entityManager.flush();
				entityManager.clear();
				storagePeriodTaskManager.setCurrentState(MODULE_ID + ": " + totalCountRemovedItems + " items removed");
			}
		}

		transaction.commit();
		logger.debug("Removal of " + size + " audits finished after "
				+ (System.currentTimeMillis() - start) + "ms (total removed items: " + totalCountRemovedItems + ")" );
		return new StoragePeriodResult(MODULE_ID, itr);
	}

	@Override
	public String getModuleId() {
		return MODULE_ID;
	}
}