package com.kobil.ssms.test;

import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;

import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.tracing.SpanContextLogic;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestSpanInformationLogic;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;

public class ArquillianTestUtils {

	public static final Class<?>[] KERNEL_DISTRIBUTED_TRACING_INJECTIONS = { TestTraceManager.class,
			TestSpanInformationLogic.class, SpanInformationLogicKernel.class, SpanContextLogic.class };

	private static final JavaArchive addBeansManifest(JavaArchive archive) {
		return archive.addAsManifestResource(new StringAsset(("<beans><interceptors><class>"
				+ EntityTransactionInterceptor.class.getName() + "</class>" + "</interceptors></beans>")),
				ArchivePaths.create("beans.xml"));
	}

	private static final JavaArchive createArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar");
	}

	public static final JavaArchive createHsqlArchive() {
		return addBeansManifest(createArchive().addClass(EntityManagerHSQLProducer.class));
	}

	public static final JavaArchive createMsSqlArchive() {
		return addBeansManifest(createArchive().addClass(EntityManagerMsSqlProducer.class));
	}

	public static final JavaArchive createMySqlArchive() {
		return addBeansManifest(createArchive().addClass(EntityManagerMySqlProducer.class));
	}

	public static final JavaArchive createOracleArchive() {
		return addBeansManifest(createArchive().addClass(EntityManagerOracleProducer.class));
	}

	public static final JavaArchive createPostgreSqlArchive() {
		return addBeansManifest(createArchive().addClass(EntityManagerPostgreSqlProducer.class));
	}

	private ArquillianTestUtils() {
		// avoid illegal instantiation
	}
}
