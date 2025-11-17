package com.kobil.ssms.kernel.presentation.jsf.settings;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.EntityManagerOracleProducer;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

public class AutoSettingsBeanOracleIT extends AutoSettingsBeanAbstract {
	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(
				ShrinkWrap.create(JavaArchive.class, "test.jar").addClass(EntityManagerOracleProducer.class));
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.ORACLE, KernelModuleControl.ID);
	}
}
