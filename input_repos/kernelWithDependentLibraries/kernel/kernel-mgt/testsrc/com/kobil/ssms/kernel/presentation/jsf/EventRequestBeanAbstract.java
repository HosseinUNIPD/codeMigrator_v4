package com.kobil.ssms.kernel.presentation.jsf;

import static com.kobil.utils.ReflectionUtils.setPrivateStaticFinalField;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.invokeMethod;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Iterator;
import java.util.Optional;
import java.util.UUID;

import javax.enterprise.inject.Instance;
import javax.faces.application.Application;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.metamodel.SingularAttribute;

import org.apache.myfaces.trinidad.context.RequestContext;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.jboss.weld.interceptor.util.proxy.TargetInstanceProxy;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import com.kobil.ssms.kernel.entity.KernelAuditing_;
import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelEventRequest_;
import com.kobil.ssms.kernel.entity.KernelGroup_;
import com.kobil.ssms.kernel.entity.KernelMonitoring_;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.entity.KernelUser_;
import com.kobil.ssms.kernel.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.entity.KernelX509Certificate_;
import com.kobil.ssms.kernel.logic.auditing.ITTestAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.eventrequest.BundleRequest;
import com.kobil.ssms.kernel.logic.eventrequest.BundleRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestModel;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.eventrequest.MessageRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.OperatorRequest;
import com.kobil.ssms.kernel.logic.eventrequest.RenewCertificateRequest;
import com.kobil.ssms.kernel.logic.filter.FilterRegistry;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.interfaces.asm.AsmInterface;
import com.kobil.ssms.kernel.logic.interfaces.asm.AsmInterface.Modules;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.MultiTenantInjects;
import com.kobil.ssms.kernel.logic.tenant.Operator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tracing.SpanInformationLogicKernel;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.jsf.common.AdvancedSearchBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.PagerBean;
import com.kobil.ssms.kernel.presentation.jsf.portalServices.PortalServicesBean;
import com.kobil.ssms.kernel.presentation.jsf.settings.AutoSettingsBean;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantBean;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantRoleHelper;
import com.kobil.ssms.kernel.presentation.jsf.tenant.KernelTenantStatisticHelper;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.ssms.utilities.KernelTestHelper;

import iaik.pkcs.pkcs12.PKCS12;

@RunWith(Arquillian.class)
public abstract class EventRequestBeanAbstract {
	protected static JavaArchive addGenericDependencies(JavaArchive archive) {
		return archive.addClasses(EntityTransactionInterceptor.class, TransactionMethodStackProducer.class,
				KernelNodeLogic.class, UserSession.class, RoleCertificateManager.class, KernelJSFModule.class,
				KernelAuthorizationRequirements.class, X509CertificateLogic.class, RolePermissionAssignment.class,
				PermissionEscape.class, DatabaseEncryption.class, RolePermissionLogic.class, KernelRoleLogic.class,
				InformationManager.class, LicenceLogic.class, UserRoleMgtLogic.class, UserManager.class,
				KernelConfigLogic.class, KernelAuditingLogic.class, KernelCommunicationLogic.class,
				MembershipLogic.class, KernelSettingsProducer.class, LocalConfigProvider.class,
				CommunicationManager.class, KernelRemoteLogic.class, ModuleManager.class, PathProvider.class,
				LicenceService.class, ServerLogic.class, ITTestAuditingLogic.class, UpdateLoginDate.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, TraceTestHandler.class, TestTraceManager.class,
				SpanInformationLogicKernel.class, KernelGroupHelper.class, LocaleBean.class,
				KernelCVCertificateLogic.class, KernelTenantBean.class, KernelTenantStatisticHelper.class,
				AdvancedSearchBean.class, JSFKernelBean.class, TenantManager.class, KernelNavigationBean.class,
				AutoSettingsBean.class, PortalServicesBean.class, KernelTenantRoleHelper.class, TenantContextMock.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				EventRequestBean.class, EventRequestManager.class, PagerBean.class, NavigationBean.class,
				IamDataManager.class, KernelTimeZoneBean.class, LocaleBean.class, TemporaryBlockedOperators.class,
				IamConfigHolder.class, TokenVerifier.class)
				.addClasses(MultiTenantInjects.INJECTIONS_MOCKED)
				.addAsManifestResource(new StringAsset(("<beans><interceptors><class>"
						+ EntityTransactionInterceptor.class.getName() + "</class></interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}
	
	@Mock
	protected JSFKernelBean jsfKernelBean;
	
	@Mock
	private ThreadLocal<RequestContext> currentContext;

	@Mock
	private RequestContext requestContext;
	
	@Mock
	private ExternalContext externalContext;
	
	@Mock
	private FacesContext facesContext;

	@Mock
	private Application application;
	
	@Mock
	private AsmInterface asmInterface;
		
	@Mock
	private FilterRegistry filterRegistry;
	
	@Inject
	private KernelTenantLogic kernelTenantLogic;
	
	@Inject
	private EntityManager em;	

	@Inject
	private EventRequestBean eventRequestBean;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private KernelTenantBean kernelTenantBean;

	@Inject
	private X509CertificateLogic x509CertificateLogic;
	
	static private boolean isFirst = true;
	
	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@After
	public void tearDown() {
		EntityManagerHelper.close(em);
	}
	

	@BeforeClass
	public static void setupClass() {
		isFirst = true;
		UnitTestUtils.ensureIaikIsInstalled();
	}

	@SuppressWarnings("rawtypes")
	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);

		KernelRole_.role = Mockito.mock(SingularAttribute.class);
		when(KernelRole_.role.getJavaType()).thenReturn(String.class);
		when(KernelRole_.role.getName()).thenReturn("role");

		KernelRole_.active = Mockito.mock(SingularAttribute.class);
		when(KernelRole_.active.getJavaType()).thenReturn(Boolean.class);
		when(KernelRole_.active.getName()).thenReturn("active");

		KernelRole_.systemRole = Mockito.mock(SingularAttribute.class);
		when(KernelRole_.systemRole.getJavaType()).thenReturn(Boolean.class);
		when(KernelRole_.systemRole.getName()).thenReturn("systemRole");

		KernelUser_.uid = Mockito.mock(SingularAttribute.class);
		when(KernelUser_.uid.getJavaType()).thenReturn(String.class);
		when(KernelUser_.uid.getName()).thenReturn("uid");

		KernelUser_.userLoginId = Mockito.mock(SingularAttribute.class);
		when(KernelUser_.userLoginId.getJavaType()).thenReturn(String.class);
		when(KernelUser_.userLoginId.getName()).thenReturn("userLoginId");

		KernelTenant_.id = Mockito.mock(SingularAttribute.class);
		when(KernelTenant_.id.getJavaType()).thenReturn(UUID.class);
		when(KernelTenant_.id.getName()).thenReturn("id");

		KernelTenant_.tenantId = Mockito.mock(SingularAttribute.class);
		when(KernelTenant_.tenantId.getJavaType()).thenReturn(String.class);
		when(KernelTenant_.tenantId.getName()).thenReturn("tenantId");

		KernelTenant_.shared = Mockito.mock(SingularAttribute.class);
		when(KernelTenant_.shared.getJavaType()).thenReturn(Boolean.class);
		when(KernelTenant_.shared.getName()).thenReturn("shared");

		KernelTenant_.suspended = Mockito.mock(SingularAttribute.class);
		KernelTenant_.defaultTenant = Mockito.mock(SingularAttribute.class);
		when(KernelTenant_.defaultTenant.getJavaType()).thenReturn(Boolean.class);
		when(KernelTenant_.defaultTenant.getName()).thenReturn("defaultTenant");

		KernelTenant_.status = Mockito.mock(SingularAttribute.class);
		when(KernelTenant_.status.getJavaType()).thenReturn(TenantStatus.class);
		when(KernelTenant_.status.getName()).thenReturn("status");

		KernelX509Certificate_.name = Mockito.mock(SingularAttribute.class);
		when(KernelX509Certificate_.name.getJavaType()).thenReturn(String.class);
		when(KernelX509Certificate_.name.getName()).thenReturn("name");

		KernelGroup_.groupName = Mockito.mock(SingularAttribute.class);
		KernelGroup_.autoGroup = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditAction = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditSubject = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditSubjectId = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditModuleId = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditOperatorName = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.kernelRole = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.auditTimestamp = Mockito.mock(SingularAttribute.class);
		KernelAuditing_.ipAddress = Mockito.mock(SingularAttribute.class);
		KernelMonitoring_.timestamp = Mockito.mock(SingularAttribute.class);

		KernelEventRequest_.id = Mockito.mock(SingularAttribute.class);
		KernelEventRequest_.createDate = Mockito.mock(SingularAttribute.class);
		KernelEventRequest_.lastUpdate = Mockito.mock(SingularAttribute.class);
		KernelEventRequest_.type = Mockito.mock(SingularAttribute.class);
		KernelEventRequest_.status = Mockito.mock(SingularAttribute.class);

		setPrivateStaticFinalField(FilterRegistry.class, "instance", filterRegistry);

		Object bean = ((TargetInstanceProxy) eventRequestBean).getTargetInstance();
		Whitebox.setInternalState(bean, "jsfKernelBean", jsfKernelBean);

		when(asmInterface.generateAppConfigurationBundle(anyObject(), anyObject(), anyObject(), anyObject()))
				.thenReturn("test".getBytes());

		when(asmInterface.getModuleID()).thenReturn(Modules.ASM);
		when(asmInterface.getAsmCa(anyObject())).thenReturn(Optional.empty());

		Instance instance = mock(Instance.class);
		when(instance.iterator()).thenReturn(new Iterator<AsmInterface>() {

			@Override
			public boolean hasNext() {
				return true;
			}

			@Override
			public AsmInterface next() {
				return asmInterface;
			}

		});
		bean = ((TargetInstanceProxy) kernelTenantLogic).getTargetInstance();
		Whitebox.setInternalState(bean, "asmInterface", instance);

		setPrivateStaticFinalField(RequestContext.class, "_CURRENT_CONTEXT", currentContext);
		when(currentContext.get()).thenReturn(requestContext);
		invokeMethod(FacesContext.class, "setCurrentInstance", facesContext);
		when(currentContext.get()).thenReturn(requestContext);
		when(facesContext.getExternalContext()).thenReturn(externalContext);
		when(facesContext.getApplication()).thenReturn(application);

		tenantCtx.initTenantByKsTenantId(masterTenant.getKsTenantId());
		if (isFirst) {
			isFirst = false;
			DatabaseEncryption.createDbCiphers(DatabaseEncryption.createNewEncryptedDbKey());

			createKernelX509CertificateFromFile("test-ssms-root-ca.crt", null, CertificateProfiles.X509_ROOT,
					CertificateStates.PRODUCED);
			createKernelX509CertificateFromFile("test-ssms-ca.crt", "test-ssms-ca.p12", CertificateProfiles.X509_CA,
					CertificateStates.PRODUCED);
		}
	}
	
	private UUID createTenant(String name) throws Exception {
		KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
		Operator operator = kernelTenantOperator.getOperator();
		operator.setCommonName("commonName");
		operator.setOrganization("organization");
		operator.setCountryCode("de");
		operator.setPassPhrase("123456");
		operator.setConfirmPassPhrase("123456");
		operator.setEmail("email@email.test");
		operator.setPhone("123456");
		operator.setTransportKeyPassPhrase("123456");
		operator.setCaKeyStorePassphrase("123456");
		kernelTenantOperator.getKernelTenant().setTenantId(name);
		kernelTenantOperator.getKernelTenant().setContactEmail("email@email.test");
		kernelTenantOperator.getKernelTenant().setContactPhone("123456");
		kernelTenantOperator.getKernelTenant().setShared(false);
		kernelTenantOperator.getKernelTenant().setDefaultTenant(false);
		kernelTenantBean.setKernelTenantOperator(kernelTenantOperator);
		kernelTenantBean.action_addTenant();
		UUID subTenant = kernelTenantLogic.getKsTenantIdByTenantId(name);
		assertNotNull(subTenant);
		return subTenant;
	}
	
	private KernelEventRequest createOperatorRequest(UUID subTenant) {
		tenantCtx.switchTenant(subTenant);
		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate("commonName");
		tenantCtx.switchBackToCurrentTenant();
		KernelEventRequest request = new KernelEventRequest(); 
		request.setOwnerTenantId(subTenant);
		request.setType(EventRequestType.OPERATOR_REQUEST);
		request.setRecipientId(masterTenant.getKsTenantId());
		request.setStatus(EventRequestStatus.WAITING);
		request.setOwner(operator);
		request.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><operator><email>eeee@eeee.com</email><name>eeeee</name><password>123456</password><roleId>10</roleId></operator>");
		em.getTransaction().begin();		
		em.persist(request);
		em.getTransaction().commit();
		return request;
	}
	
	private KernelEventRequest createRenewCertRequest(UUID subTenant) {
		tenantCtx.switchTenant(subTenant);
		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate("commonName");
		tenantCtx.switchBackToCurrentTenant();
		KernelEventRequest request = new KernelEventRequest(); 
		request.setOwnerTenantId(subTenant);
		request.setType(EventRequestType.RENEW_CERTIFICATE_REQUEST);
		request.setRecipientId(masterTenant.getKsTenantId());
		request.setStatus(EventRequestStatus.WAITING);
		request.setOwner(operator);
		request.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><operator><email>eeee@eeee.com</email><name>eeeee</name><password>123456</password><roleId>10</roleId></operator>");
		em.getTransaction().begin();		
		em.persist(request);
		em.getTransaction().commit();
		return request;
	}
	
	private KernelEventRequest createBundleRequest(UUID subTenant) {
		tenantCtx.switchTenant(subTenant);
		KernelX509Certificate operator = x509CertificateLogic.getOperatorCertificate("commonName");
		tenantCtx.switchBackToCurrentTenant();
		KernelEventRequest request = new KernelEventRequest(); 
		request.setOwnerTenantId(subTenant);
		request.setType(EventRequestType.BUNDLE_REQUEST);
		request.setRecipientId(masterTenant.getKsTenantId());
		request.setStatus(EventRequestStatus.WAITING);
		request.setOwner(operator);
		request.setData("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><bundle><asmUrl>http://localhost/ssms-services/asm/rest/device</asmUrl><secureAsmUrl>https://localhost/ssms-services/asm/rest/device</secureAsmUrl></bundle>");
		em.getTransaction().begin();		
		em.persist(request);
		em.getTransaction().commit();
		return request;
	}
	
	@Test
	public void action_approveRequest_requestModelIsNull() {
		eventRequestBean.setCaPassPhrase("test");
		eventRequestBean.setCurrentEventRequest(null);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,"view.requests.dialog.processRequest.error");
	}

	@Test
	public void action_approveRequest_passwordIsEmptyAndRequired() {
		eventRequestBean.setCaPassPhrase(null);
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		Whitebox.setInternalState(kernelEventRequest,"type", EventRequestType.OPERATOR_REQUEST);
		EventRequestModel eventRequestModel = new EventRequestModel(kernelEventRequest,null,null,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,"view.requests.dialog.processRequest.error.caPasswordEmpty");
	}

	@Test
	public void action_approveRequest_kernelEventRequestIsExpired() {
		eventRequestBean.setCaPassPhrase("test");
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		Whitebox.setInternalState(kernelEventRequest,"status", EventRequestStatus.EXPIRED);
		EventRequestModel eventRequestModel = new EventRequestModel(kernelEventRequest,null,null,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,"view.requests.dialog.processRequest.expired.error");
	}
	
	@Test
	public void action_approveRequest_requestModelOperatorSuccess() throws Exception {

		eventRequestBean.setCaPassPhrase("123456");
		KernelEventRequest kernelEventRequest = createOperatorRequest(createTenant("test1"));
		EventRequestModel eventRequestModel = new EventRequestModel(kernelEventRequest,newOperatorRequest(),null,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,"view.requests.dialog.processRequest.success.OPERATOR_REQUEST" );
	}
	
	@Test
	public void action_approveRequest_requestModelBundleSuccess() throws Exception {

		eventRequestBean.setCaPassPhrase("123456");
		KernelEventRequest kernelEventRequest = createBundleRequest(createTenant("test2"));
		EventRequestModel eventRequestModel = new EventRequestModel(kernelEventRequest,bundleRequest(),null,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,"view.requests.dialog.processRequest.success.BUNDLE_REQUEST" );
	}
	
	@Test
	public void action_approveRequest_requestModelRenewSuccess() throws Exception {

		eventRequestBean.setCaPassPhrase("123456");
		KernelEventRequest kernelEventRequest = createRenewCertRequest(createTenant("test3"));
		EventRequestModel eventRequestModel = new EventRequestModel(kernelEventRequest,newRenewCertRequest(),null,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		eventRequestBean.action_approveRequest();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,"view.requests.dialog.processRequest.success.RENEW_CERTIFICATE_REQUEST" );
	}
	
	@Test
	public void  action_downloadBundle() throws Exception {

		BundleRequestResult bundleRequestResult = new BundleRequestResult();
		bundleRequestResult.setBundle(DatabaseEncryption.encryptDbData("test".getBytes()));
		EventRequestModel eventRequestModel = new EventRequestModel(null,null,bundleRequestResult,null);
		eventRequestBean.setCurrentEventRequest(eventRequestModel);
		when(externalContext.getResponseOutputStream()).thenReturn(new ByteArrayOutputStream()); 
		
		eventRequestBean.action_downloadBundle();
		verify(externalContext, times(1)).responseReset();
		verify(externalContext, times(1)).setResponseContentType("application/octet-stream");
		verify(externalContext, times(1)).getResponseOutputStream();
		verify(facesContext, times(1)).responseComplete();
	}
	
	@Test
	public void action_rejectRequest_isEmpty() {
		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		eventRequestBean.setCurrentEventRequest(new EventRequestModel(kernelEventRequest,null,new MessageRequestResult(),null));
		eventRequestBean.action_rejectRequest();;
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,"view.requests.dialog.rejectRequest.required" );		
	}
	
	@Test
	public void  action_rejectRequest_success() throws Exception {
		KernelEventRequest kernelEventRequest = createOperatorRequest(createTenant("test4"));
		MessageRequestResult messageRequestResult = new MessageRequestResult();
		messageRequestResult.setMessage("test");
		eventRequestBean.setCurrentEventRequest(new EventRequestModel(kernelEventRequest,null,messageRequestResult,null));
		eventRequestBean.action_rejectRequest();
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.OK, null);		
	}
	
	private OperatorRequest newOperatorRequest() {
		OperatorRequest request = new OperatorRequest();
		request.setEmail("email@email.test");
		request.setPassword("password");
		request.setName("name");
		request.setRoleId(1);
		return request;
	}
	
	private RenewCertificateRequest newRenewCertRequest() {
		RenewCertificateRequest request = new RenewCertificateRequest();
		request.setEmail("email@email.test");
		request.setPassword("password");
		request.setName("name");
		request.setRoleId(1);
		return request;
	}
	
	private BundleRequest bundleRequest() throws Exception {
		BundleRequest request = new BundleRequest();
		request.setSecureAsmUrl(new URL("http://secureAsmUrl"));
		return request;
	}

	private KernelX509Certificate createKernelX509CertificateFromFile(String certFilename, String p12Filename,
			CertificateProfiles profile, CertificateStates state) throws Exception {

		CertificateFactory cf = CertificateFactory.getInstance("X.509");

		X509Certificate certificate = (X509Certificate) cf.generateCertificate(new FileInputStream(new File(
				SettingsProducer.getSsmsInstall() + "/init/", certFilename)));

		PKCS12 p12 = null;
		if (p12Filename != null) {
			p12 = new PKCS12(new FileInputStream(new File(SettingsProducer.getSsmsInstall() + "/init/",
					p12Filename)));
		}

		return KernelTestHelper.createKernelX509Certificate(certificate, p12, em, null, null, profile, state, false);
	}
}