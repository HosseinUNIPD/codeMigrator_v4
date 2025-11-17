package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.List;

/**
 * Container class (data transfer object) containing the informations about the latest data removal for all modules.
 * 
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StorageCleanupNewestResult implements Serializable {

	private static final long serialVersionUID = 1L;

	private List<StorageCleanupNewestModuleResult> newestModuleResults;

	public StorageCleanupNewestResult() {
	}

	public StorageCleanupNewestResult(List<StorageCleanupNewestModuleResult> newestModuleResults) {
		super();
		this.newestModuleResults = newestModuleResults;
	}

	/**
	 * A list of {@link StorageCleanupNewestModuleResult} objects.
	 * 
	 * @return A list of {@link StorageCleanupNewestModuleResult} objects.
	 */
	public List<StorageCleanupNewestModuleResult> getNewestModuleResults() {
		return newestModuleResults;
	}

	public void setNewestModuleResults(List<StorageCleanupNewestModuleResult> newestModuleResults) {
		this.newestModuleResults = newestModuleResults;
	}

}