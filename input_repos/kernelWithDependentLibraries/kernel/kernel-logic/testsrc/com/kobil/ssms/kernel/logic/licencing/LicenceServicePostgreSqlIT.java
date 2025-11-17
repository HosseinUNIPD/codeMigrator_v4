package com.kobil.ssms.kernel.logic.licencing;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerPostgreSqlProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * 
 * @author Markus Alberstadt / KOBIL
 *
 */
public class LicenceServicePostgreSqlIT extends LicenceServiceAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(
				ShrinkWrap.create(JavaArchive.class, "test.jar").addClass(EntityManagerPostgreSqlProducer.class));
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
	}
}
