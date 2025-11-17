package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;

/**
 * Container class (data transfer object) containing the combined informations about all data removals for one module, done since the last SSMS start.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StorageCleanupCombinedModuleResult implements Serializable {

	private static final long serialVersionUID = 1L;

	private String moduleId;

	private long amountOfRemovedObjects;

	public StorageCleanupCombinedModuleResult() {
	}

	public StorageCleanupCombinedModuleResult(String moduleId, long amountOfRemovedObjects) {
		super();
		this.moduleId = moduleId;
		this.amountOfRemovedObjects = amountOfRemovedObjects;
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
	 * The amount of removed objects, according to the {@link #moduleId}, combined since the last SSMS start.
	 * 
	 * @return The amount of removed objects, according to the {@link #moduleId}, combined since the last SSMS start.
	 */
	public long getAmountOfRemovedObjects() {
		return amountOfRemovedObjects;
	}

	public void setAmountOfRemovedObjects(long amountOfRemovedObjects) {
		this.amountOfRemovedObjects = amountOfRemovedObjects;
	}

}
