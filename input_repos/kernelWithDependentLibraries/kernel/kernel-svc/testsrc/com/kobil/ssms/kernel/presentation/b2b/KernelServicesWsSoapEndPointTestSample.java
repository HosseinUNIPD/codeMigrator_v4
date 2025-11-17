package com.kobil.ssms.kernel.presentation.b2b;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.xml.namespace.QName;
import javax.xml.ws.Endpoint;
import javax.xml.ws.Service;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.ByteArrayAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.TransactionLogic;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.properties.KernelSvcPropertyLogic;
import com.kobil.ssms.kernel.logic.property.GroupPropertyLogic;
import com.kobil.ssms.kernel.logic.property.UserPropertyLogic;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.b2b.KernelServicesWs.KernelServicesWSFault;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.EntityManagerProducerTest;
import com.kobil.ssms.test.UnitTestUtils;

@RunWith(Arquillian.class)
public class KernelServicesWsSoapEndPointTestSample {
	
	private static boolean firstTest = true;
	
	private final static String strValue1 = "property1";
	private static byte[] strValue1AsBytes;
	private final static String strValue2 = "property2";
	private final static byte[] int0x11223344AsBytes = new byte[] { 0x11, 0x22, 0x33, 0x44}; // 0x11223344 = 287454020
	private final static String dateString = "2056-11-23 17:42:09";
	private final static Boolean boolValue = Boolean.TRUE;
	private static byte[] dateStringAsBytes;
	
	private static Date expirationDate;
	
	public static Class<?>[] addDependencies(Class<? extends EntityManagerProducerTest> producerClass) {
		return new Class<?>[] { producerClass, KernelConfigLogic.class, KernelNodeLogic.class,
				EntityTransactionInterceptor.class, KernelSettingsProducer.class, UserSession.class, ServerLogic.class,
				CommunicationManager.class, KernelCommunicationLogicFake.class, MembershipLogic.class,
				KernelRemoteLogic.class, LicenceService.class, ModuleManager.class, PathProvider.class,
				LocalConfigProvider.class, TransactionMethodStackProducer.class,
				RoleCertificateManager.class, KernelAuthorizationRequirements.class, X509CertificateLogic.class,
				RolePermissionAssignment.class, PermissionEscape.class, DatabaseEncryption.class, KernelSettings.class, UserPropertyLogic.class,
				KernelGroupLogic.class, GroupPropertyLogic.class, TransactionLogic.class, RolePermissionLogic.class, KernelRoleLogic.class,
				LicenceLogic.class, InformationManager.class, KernelAuditingLogic.class, UserRoleMgtLogic.class, UserManager.class,
				SsmsAudit.class, KernelJunitTestAuditingLogic.class, UpdateLoginDate.class, KernelSvcPropertyLogic.class,
				KernelUserGroupLogic.class, IKernelServicesWs.class, KernelServicesWs.class, TestTraceManager.class, TraceTestHandler.class};
	}
	
	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap
				.create(JavaArchive.class, "test.jar")
				.addClasses(addDependencies(EntityManagerHSQLProducer.class))
				.addAsManifestResource(
						new ByteArrayAsset(
								("<beans><interceptors><class>"
										+ EntityTransactionInterceptor.class
												.getName() + "</class></interceptors></beans>")
										.getBytes()),
						ArchivePaths.create("beans.xml"));
	}
	
	@Inject
	EntityManager em;
	
	@Inject 
	TraceManager traceManager;
	
	@Inject
	TraceTestHandler traceHandler;
	
	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		firstTest = true;
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@Before
	public void prepareDatabase() throws Exception {
		if (firstTest == true) {
			try {
				DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());
			} catch (DatabaseDecryptionException e1) {
				throw new RuntimeException(("Couldn't get the database encryption key"));
			}
			Calendar greg = GregorianCalendar.getInstance();
			greg.add(Calendar.DAY_OF_MONTH, 5);
			expirationDate = new Timestamp(greg.getTime().getTime());
			dateStringAsBytes = dateString.getBytes(StandardCharsets.UTF_8);
			strValue1AsBytes = strValue1.getBytes(StandardCharsets.UTF_8);

			//prefillDatabase();

			firstTest = false;
		}
	}
	
	@After
	public void tearDown() throws Exception {
		EntityManagerHelper.close(em);
	}
	
	  @Test
	  public void soapEndpointTest() throws MalformedURLException, KernelServicesWSFault {

		  /**
		   * To Run this test,
		   * - Annotate {@link IKernelServicesWs} Interface with this
		   * <code>
		   * @WebService(serviceName = "KernelServicesWs", targetNamespace = "http://ws.kernel.ssms.kobil.com/")
		   * @HandlerChain(file = "handler-chain.xml")
		   * </code>
		   * 
		   * - Annotate {@link KernelServicesWs} with this
		   * <code>
		   * @WebService(endpointInterface = "com.kobil.ssms.kernel.presentation.b2b.IKernelServicesWs")
		   * </code>
		   * - Extend {@link KernelServicesWs} with {@link IKernelServicesWs}
		   * - Weld Request scope is not there at the Soap endPoint test, currently I have added following to the {@link TraceWsHandler}
		   * 	If we nned to implementes this end point tests of Soap, here we need to investigate more. Either activate request scope to
		   * <code>
		   * requestContext = WeldContextUtils.activateRequestContext();
		   * sessionContext = WeldContextUtils.activateSessionContext();
		   * </code>
		   * 
		   */
				
		// Publishes the SOAP Web Service
		Endpoint endpoint = Endpoint.publish("http://localhost:8080/KernelServicesWs", new KernelServicesWs());
		assertTrue(endpoint.isPublished());
		assertEquals("http://schemas.xmlsoap.org/wsdl/soap/http", endpoint.getBinding().getBindingID());
		
		// Data to access the web service
		URL wsdlDocumentLocation = new URL("http://localhost:8080/KernelServicesWs?wsdl");
		String namespaceURI = "http://b2b.presentation.kernel.ssms.kobil.com/";
		String servicePart = "KernelServicesWsService";
		String portName = "KernelServicesWsPort";
		QName serviceQN = new QName(namespaceURI, servicePart);
		QName portQN = new QName(namespaceURI, portName);
		
		// Creates a service instance
		Service service = Service.create(wsdlDocumentLocation, serviceQN);
		//service.get
		IKernelServicesWs servicesWs = service.getPort(portQN, IKernelServicesWs.class);
		
		List<SsmsNode> nodes = servicesWs.getNodes();
		
		assertEquals(1, nodes.size());
		
		
		// Unpublishes the SOAP Web Service
		endpoint.stop();
		assertFalse(endpoint.isPublished());
	  }

}
