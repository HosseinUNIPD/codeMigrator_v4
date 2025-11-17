package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.List;

/**
 * Container class (data transfer object) containing the combined informations about all data removals for all modules, done since the last SSMS start.
 *  
 * @author Markus Alberstadt / KOBIL Systems GmbH
 *
 */
public class StorageCleanupCombinedResult implements Serializable {

	private static final long serialVersionUID = 1L;

	private List<StorageCleanupCombinedModuleResult> combinedModuleResults;

	public StorageCleanupCombinedResult() {
	}

	public StorageCleanupCombinedResult(List<StorageCleanupCombinedModuleResult> combinedModuleResults) {
		super();
		this.combinedModuleResults = combinedModuleResults;
	}

	/**
	 * A list of {@link StorageCleanupCombinedModuleResult} objects.
	 * 
	 * @return A list of {@link StorageCleanupCombinedModuleResult} objects.
	 */
	public List<StorageCleanupCombinedModuleResult> getCombinedModuleResults() {
		return combinedModuleResults;
	}

	public void setCombinedModuleResults(List<StorageCleanupCombinedModuleResult> combinedModuleResults) {
		this.combinedModuleResults = combinedModuleResults;
	}

}