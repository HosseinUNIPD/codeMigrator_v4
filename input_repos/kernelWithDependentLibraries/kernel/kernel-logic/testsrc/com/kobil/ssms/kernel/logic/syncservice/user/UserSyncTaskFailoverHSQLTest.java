package com.kobil.ssms.kernel.logic.syncservice.user;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class UserSyncTaskFailoverHSQLTest extends UserSyncTaskFailoverAbstract {
    @Deployment
    public static JavaArchive createTestArchive() {
        return ShrinkWrap
                .create(JavaArchive.class, "test.jar")
                .addClasses(
                        addDependencies(EntityManagerHSQLProducer.class))
                .addClasses(TraceTestHandler.class, TestTraceManager.class)
                .addAsManifestResource(
                        new ByteArrayAsset(
                                ("<beans><interceptors><class>"
                                        + EntityTransactionInterceptor.class
                                        .getName()
                                        + "</class></interceptors></beans>")
                                        .getBytes()),
                        ArchivePaths.create("beans.xml"));
    }

    @BeforeClass
	public static void createDatabaseTables() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
		setupAfterDatabaseInitialization();
	}
    
    protected static void setupBeforeDatabaseInitialization() throws NoSuchFieldException, IllegalAccessException {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		setPermissionEscape(new String[] { KnownEscape.ESCAPE_LICENCES });
	}
    
    private static void setPermissionEscape(String[] escapes) {
		Set<String> escapeSet = null;
		if (escapes != null) {
			escapeSet = new HashSet<>();
			Collections.addAll(escapeSet, escapes);
		}
		ReflectionUtils.setPrivateStaticField(PermissionEscape.class, "escapeSet", escapeSet);
	}
    
    protected static void setupAfterDatabaseInitialization() throws Exception {
    	
    }

	@Override
	protected void createDatabaseTable() throws Exception {
		
	}

}
