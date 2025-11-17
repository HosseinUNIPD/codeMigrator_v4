package com.kobil.ssms.kernel.presentation.jsf;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author Joachim Frank
 *
 */
public class KernelGroupHelperHSqlTest extends KernelGroupHelperAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(
				ShrinkWrap.create(JavaArchive.class, "test.jar").addClass(EntityManagerHSQLProducer.class));
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}
}
