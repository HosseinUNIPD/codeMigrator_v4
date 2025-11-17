package com.kobil.ssms.kernel.logic.tracing;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.ArquillianTestUtils;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Tarana Desai / Joachim Frank
 *
 */
public class DbTracingHSQLTest extends DbTracingAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(ArquillianTestUtils.createHsqlArchive());
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}
}
