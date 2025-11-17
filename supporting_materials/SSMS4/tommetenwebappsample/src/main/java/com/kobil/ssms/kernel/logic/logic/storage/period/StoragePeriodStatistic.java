package com.kobil.ssms.kernel.logic.logic.storage.period;

import java.util.Date;

/**
 * The statistics created by {@link StoragePeriodCleanerTask}.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StoragePeriodStatistic {

	private Date time;

	private long amountOfRemovedObjects;

	private int storagePeriod;

	private boolean dryRun;

	public StoragePeriodStatistic(Date time, long amountOfRemovedObjects, int storagePeriod, boolean dryRun) {
		super();
		this.time = time;
		this.amountOfRemovedObjects = amountOfRemovedObjects;
		this.storagePeriod = storagePeriod;
		this.dryRun = dryRun;
	}

	public Date getTime() {
		return time;
	}

	public void setTime(Date time) {
		this.time = time;
	}

	public long getAmountOfRemovedObjects() {
		return amountOfRemovedObjects;
	}

	public void setAmountOfRemovedObjects(long amountOfRemovedObjects) {
		this.amountOfRemovedObjects = amountOfRemovedObjects;
	}

	public int getStoragePeriod() {
		return storagePeriod;
	}

	public void setStoragePeriod(int storagePeriod) {
		this.storagePeriod = storagePeriod;
	}

	public boolean isDryRun() {
		return dryRun;
	}

	public void setDryRun(boolean dryRun) {
		this.dryRun = dryRun;
	}
}