package com.kobil.ssms.kernel.logic.jgroups;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.test.ArquillianTestUtils;
import com.kobil.ssms.test.UnitTestUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;

@RunWith(Arquillian.class)
public class KernelCommunicationLogicITPostgreSql extends KernelCommunicationLogicIT {

	@Deployment
	public static JavaArchive createTestArchive() {
		return addGenericDependencies(ArquillianTestUtils.createPostgreSqlArchive());
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.POSTGRESQL, KernelModuleControl.ID);
	}

}
