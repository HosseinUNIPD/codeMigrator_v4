package com.kobil.ssms.kernel.logic.jgroups.tracing;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.jgroups.Address;
import org.jgroups.blocks.RequestOptions;
import org.jgroups.util.RspList;
import org.jgroups.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;

import com.google.common.collect.ImmutableMap;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicFake;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.TestTraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.tracing.TraceTestHandler;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.test.EntityManagerHSQLProducer;

import io.opencensus.trace.export.SpanData;

@RunWith(Arquillian.class)
public class JgroupsKernelTraceTest extends JgroupsTraceTestAbstract {

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(TraceTestHandler.class, TestTraceManager.class, TenantSessionContext.class,
						MasterTenant.class, EntityManagerHSQLProducer.class, ReadonlyEntityManager.class,
						KernelTenantLogic.class,  LocaleBean.class, X509CertificateLogic.class,
						KernelRoleLogic.class, KernelCommunicationLogicFake.class, KernelJunitTestAuditingLogic.class,
						UserRoleMgtLogic.class, RolePermissionLogic.class, RolePermissionAssignment.class,
						KernelSettingsProducer.class, UserManager.class, UserSession.class,
						RoleCertificateManager.class, KernelCVCertificateLogic.class, UpdateLoginDate.class,
						KernelConfigLogic.class, KernelAuditingLogic.class, LocalConfigProvider.class,
						KernelNodeLogic.class, TenantContextMock.class, DefaultTenant.class, IamSettingsProducer.class,
						IamLogin.class, EventRequestLogic.class, IamDataManager.class, TemporaryBlockedOperators.class,
						IamConfigHolder.class, TokenVerifier.class)
				.addAsManifestResource(new StringAsset(("<beans></beans>")), ArchivePaths.create("beans.xml"));
	}
	
	@Inject
	TraceManager traceManager;

	@Inject
	TraceTestHandler testTraceHandler;
	
	@Before
	public void setup() throws Exception {
		super.setup();
		
		setField(mockCommunicator, "traceManager", traceManager);
	}	

	@Test
	public void getNodeInformation() throws Exception {
		doCallRealMethod().when(mockKernelCommunicationLogic).getNodeSystemInformations();
		doCallRealMethod().when(mockCommunicator).multicast(any());
		doCallRealMethod().when(mockCommunicator).multicast(Matchers.any(), any(SsmsRpcMethodCall.class), any(RequestOptions.class));

		RspList<Object> response = (RspList<Object>)mock(RspList.class);
		when(mockRpcDispatcher.callRemoteMethods(any(), any(), any())).thenReturn(response);

		setField(mockCommunicator, "timeout", 2);
		setField(mockCommunicator, "clusterMembershipManager", mockMembershipManager);

		mockKernelCommunicationLogic.getNodeSystemInformations();

		List<SpanData> traces = testTraceHandler.waitForExport(1);

		ImmutableMap<String, Object> expResult = ImmutableMap.of(MODULE_INFO, "kernel", METHOD_ID,
				mIdV(KernelRemoteLogic.GET_NODE_SYSTEM_INFORMATION), RESPONSE_MODE, "GET_ALL", CALL_TYPE,
				"Multicast / WithMe", RECEIVING_METHOD, "all / all");
		checkTraces(traces, 1, 8, expResult);
	}

	@Test
	public void triggerEvict2ndCache() throws Exception {
		String region = "query.kernelUserConfig";
		int id = 2;

		doCallRealMethod().when(mockKernelCommunicationLogic).triggerEvict2ndCache(any(), any(), anyBoolean(), any());
		doCallRealMethod().when(mockKernelCommunicationLogic).triggerEvict2ndCache(any(), any(), anyString());

		mockKernelCommunicationLogic.triggerEvict2ndCache(KernelUser.class, id, region);

		List<SpanData> traces = testTraceHandler.waitForExport(1);

		ImmutableMap<String, Object> result = ImmutableMap.of(MODULE_INFO, "kernel", METHOD_ID,
				mIdV(KernelRemoteLogic.EVICT_2ND_CACHE), RESPONSE_MODE, "GET_NONE", CALL_TYPE,
				"Multicast / WithoutMe", RECEIVING_METHOD, "all / all");
		checkTraces(traces, 1, 8, result);
	}

	@Test
	public void getDiagnostics() throws Exception {
		DiagnosticsEventListener mockEventListener = mock(DiagnosticsEventListener.class);

		Address addr = new UUID(1, 1);
		Date testDate = new Date();

		doCallRealMethod().when(mockKernelCommunicationLogic).triggerUnicast(any(), any(), any(), any());
		doCallRealMethod().when(mockKernelCommunicationLogic).triggerUnicast(any(), any(), any());
		doCallRealMethod().when(mockKernelCommunicationLogic).getDiagnostics(any(), any());

		mockKernelCommunicationLogic.getDiagnostics(mockEventListener, testDate);

		List<SpanData> traces = testTraceHandler.waitForExport(2);

		ImmutableMap<String, Object> result = ImmutableMap.of(MODULE_INFO, "kernel", METHOD_ID,
				mIdV(KernelRemoteLogic.DIAGNOSTICS), RESPONSE_MODE, "GET_FIRST", CALL_TYPE, "Unicast", RECEIVER,
				addr.toString());
		checkTraces(traces, 2, 9, result);
	}

}
