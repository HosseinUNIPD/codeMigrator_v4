package com.kobil.ssms.kernel.logic.db;

import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.db.AbstractDBCreator;

/**
 * 
 * Kernel DBCreator - no dependency
 * 
 * @author Simon Kulessa
 *
 */
public class DBCreator extends AbstractDBCreator {

	public DBCreator() {
	}

	public String getModuleName() {
		return KernelModuleControl.ID;
	}
}
