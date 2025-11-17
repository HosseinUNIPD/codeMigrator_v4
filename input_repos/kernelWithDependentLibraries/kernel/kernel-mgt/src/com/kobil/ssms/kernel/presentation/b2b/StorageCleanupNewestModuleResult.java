package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;

/**
 * Container class (data transfer object) containing the informations about the latest data removal for one module.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StorageCleanupNewestModuleResult implements Serializable {

	private static final long serialVersionUID = 1L;

	private String moduleId;

	private long amountOfRemovedObjects;

	private int storagePeriod;

	private boolean dryRun;

	private Date time;

	public StorageCleanupNewestModuleResult() {
	}

	public StorageCleanupNewestModuleResult(String moduleId, long amountOfRemovedObjects, int storagePeriod,
			boolean dryRun, Date time) {
		super();
		this.moduleId = moduleId;
		this.amountOfRemovedObjects = amountOfRemovedObjects;
		this.storagePeriod = storagePeriod;
		this.dryRun = dryRun;
		this.time = time;
	}

	/**
	 * The SSMS module Id (like KERNEL, SVM, ASM...).
	 * 
	 * @return The SSMS module Id (like KERNEL, SVM, ASM...).
	 */
	public String getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	/**
	 * The amount of removed objects from the last cleanup, according to the {@link #moduleId}.
	 * NOTE: 
	 * If the last cleanup was a dry run no data was removed. 
	 * In this case the {@link #amountOfRemovedObjects} shows the number of objects which fulfilled the cleanup requirements.
	 * 
	 * @return The amount of removed objects from the last cleanup, according to the {@link #moduleId}.
	 */
	public long getAmountOfRemovedObjects() {
		return amountOfRemovedObjects;
	}

	public void setAmountOfRemovedObjects(long amountOfRemovedObjects) {
		this.amountOfRemovedObjects = amountOfRemovedObjects;
	}

	/**
	 * Storage period (in years), after which the relevant data was removed.
	 * 
	 * @return Storage period (in years), after which the relevant data was removed.
	 */
	public int getStoragePeriod() {
		return storagePeriod;
	}

	public void setStoragePeriod(int storagePeriod) {
		this.storagePeriod = storagePeriod;
	}

	/**
	 * Shows if the according cleanup was a dry run or not.
	 * 
	 * @return <code>true</code>	If the according cleanup was a dry run. In this case no data was removed.
	 * 		   <code>false</code>	If the according cleanup was no dry run. In this case data was removed.
	 */
	public boolean isDryRun() {
		return dryRun;
	}

	public void setDryRun(boolean dryRun) {
		this.dryRun = dryRun;
	}

	/**
	 * Shows the time where the cleanup was started.
	 * 
	 * @return The time where the cleanup was started.
	 */
	public Date getTime() {
		return time;
	}

	public void setTime(Date time) {
		this.time = time;
	}

}