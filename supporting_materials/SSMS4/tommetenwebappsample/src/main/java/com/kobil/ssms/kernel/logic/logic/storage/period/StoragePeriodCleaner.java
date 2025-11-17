package com.kobil.ssms.kernel.logic.logic.storage.period;

/**
 * Interface to remove data from SSMS database after storage period has elapsed.
 * It has to be implemented for all modules that have to delete data in case storage period has elapsed.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public interface StoragePeriodCleaner {

	/**
	 * This method will remove the data.
	 *
	 * @param storagePeriod
	 * 			The storage period in years.
	 * @param dryRun
	 * 			<code>true</code>	A dry run doesn't remove any data. A dry run just calculates how much entries will be removed. <br>
	 * 			<code>false</code>  No dry run. Data will be removed.
	 * @param hibernateBatchSize
	 * 			Maximum number of statements Hibernate will batch together before asking the driver to execute the batch.
	 * @param storagePeriodTaskManager
	 * 			Used for writing live data of the current run.
	 * @param totalCountRemovedItems
	 * 			Number of items, which were already remove during this run.
	 *
	 * @return The result of the operation.
	 */
	StoragePeriodResult removeData(int storagePeriod, boolean dryRun, int hibernateBatchSize,
			StoragePeriodTaskManager storagePeriodTaskManager, long totalCountRemovedItems);

	/**
	 * Get the name of the module, on which the cleaner job runs.
	 *
	 * @return The name of the module, on which the cleaner job runs.
	 */
	String getModuleId();
}