package com.kobil.ssms.kernel.logic.logic.storage.period;

/**
 * The result of a {@link StoragePeriodCleaner}.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StoragePeriodResult {

	private String moduleId;

	private long amountOfRemovedObjects;

	public StoragePeriodResult(String moduleId, long amountOfRemovedObjects) {
		super();
		this.moduleId = moduleId;
		this.amountOfRemovedObjects = amountOfRemovedObjects;
	}

	public String getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	public long getAmountOfRemovedObjects() {
		return amountOfRemovedObjects;
	}

	public void setAmountOfRemovedObjects(long amountOfRemovedObjects) {
		this.amountOfRemovedObjects = amountOfRemovedObjects;
	}

}