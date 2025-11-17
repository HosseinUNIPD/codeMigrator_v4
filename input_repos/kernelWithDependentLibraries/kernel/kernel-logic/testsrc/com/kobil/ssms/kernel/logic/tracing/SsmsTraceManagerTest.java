package com.kobil.ssms.kernel.logic.tracing;

import static io.opencensus.trace.Tracing.getPropagationComponent;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.sql.rowset.serial.SerialException;
import javax.xml.bind.JAXBException;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.shrinkwrap.api.ArchivePaths;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.kobil.ssms.kernel.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelJunitTestAuditingLogic;
import com.kobil.ssms.kernel.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.cvcert.KernelCVCertificateLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.group.KernelGroupLogic;
import com.kobil.ssms.kernel.logic.group.KernelUserGroupLogic;
import com.kobil.ssms.kernel.logic.iam.IamConfigHolder;
import com.kobil.ssms.kernel.logic.iam.IamDataManager;
import com.kobil.ssms.kernel.logic.iam.IamLogin;
import com.kobil.ssms.kernel.logic.iam.TokenVerifier;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogic;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelNodeLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.ssms.kernel.logic.jpa.transaction.EntityTransactionInterceptor;
import com.kobil.ssms.kernel.logic.jpa.transaction.TransactionMethodStackProducer;
import com.kobil.ssms.kernel.logic.licencing.LicenceLogic;
import com.kobil.ssms.kernel.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KernelAuthorizationRequirements;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.TemporaryBlockedOperators;
import com.kobil.ssms.kernel.logic.permission.UpdateLoginDate;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.rolepermission.RolePermissionLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.PathProvider;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantContextMock;
import com.kobil.ssms.kernel.logic.tenant.TenantSessionContext;
import com.kobil.ssms.kernel.logic.tracing.exporter.TraceExporterType;
import com.kobil.ssms.kernel.logic.user.UserManager;
import com.kobil.ssms.kernel.logic.userrolemgt.UserRoleMgtLogic;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.jsf.KernelTimeZoneBean;
import com.kobil.ssms.test.EntityManagerHSQLProducer;
import com.kobil.ssms.test.UnitTestUtils;

import io.opencensus.trace.SpanContext;
import io.opencensus.trace.SpanId;
import io.opencensus.trace.TraceId;
import io.opencensus.trace.TraceOptions;
import io.opencensus.trace.Tracestate;
import io.opencensus.trace.propagation.SpanContextParseException;
import io.opencensus.trace.propagation.TextFormat.Getter;

/**
 * 
 * @author Tarana Desai
 *
 */
@RunWith(Arquillian.class)
public class SsmsTraceManagerTest {

	@Deployment
	public static JavaArchive createTestArchive() {
		return ShrinkWrap.create(JavaArchive.class, "test.jar")
				.addClasses(CommunicationManager.class,
				EntityTransactionInterceptor.class, InformationManager.class, KernelAuditingLogic.class,
				KernelAuthorizationRequirements.class, KernelCommunicationLogic.class, KernelConfigLogic.class,
				KernelJunitTestAuditingLogic.class, KernelNodeLogic.class, KernelRemoteLogic.class,
				KernelRoleLogic.class, KernelSettingsProducer.class, LicenceLogic.class, LicenceService.class,
				LocalConfigProvider.class, LocaleBean.class, MembershipLogic.class, ModuleManager.class,
				PathProvider.class, RoleCertificateManager.class, RolePermissionAssignment.class,
				RolePermissionLogic.class, ServerLogic.class, TransactionMethodStackProducer.class, UserManager.class,
				UserRoleMgtLogic.class, UserSession.class, X509CertificateLogic.class, UpdateLoginDate.class,
				SsmsTraceManager.class, TraceTestHandler.class, SpanInformationLogicKernel.class,
				EntityManagerHSQLProducer.class, TenantSessionContext.class, MasterTenant.class, ReadonlyEntityManager.class, 
				KernelCVCertificateLogic.class, KernelTenantLogic.class, TenantContextMock.class, DefaultTenant.class,
				IamSettingsProducer.class, IamLogin.class, SsmsMonitorManager.class, EventRequestLogic.class,
				KernelGroupLogic.class, KernelUserGroupLogic.class, IamDataManager.class, KernelTimeZoneBean.class,
				LocaleBean.class, TemporaryBlockedOperators.class, IamConfigHolder.class, TokenVerifier.class)
				.addAsManifestResource(
						new StringAsset(("<beans><interceptors><class>" + EntityTransactionInterceptor.class.getName()
								+ "</class></interceptors></beans>")),
						ArchivePaths.create("beans.xml"));
	}

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	@Inject
	KernelSettingsProducer kernelSettingsProducer;

	@Inject
	TraceManager traceManager;

	protected static void setupBeforeDatabaseInitialization() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}

	@BeforeClass
	public static void createDatabaseTable() throws Exception {
		setupBeforeDatabaseInitialization();
		UnitTestUtils.createDatabaseTable(DatabaseTypes.HSQL, KernelModuleControl.ID);
	}

	@Test
	public void configureTraceExporterWithInvalidTypeSettings() {

		kernelSettings.setTraceExporter("InvalidType");

		try {
			((SsmsTraceManager) traceManager).configureTraceExporter();
			fail("Exception Expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Invalid Trace Exporter.", e.getMessage());
		}
	}

	@Test
	public void configureTraceExporterWithNoneSettings() {

		kernelSettings.setTraceExporter("None");

		boolean result = ((SsmsTraceManager) traceManager).configureTraceExporter();

		assertFalse(result);
	}

	@Test
	public void configureTraceSamplerWithInvalidTypeSettings() {

		kernelSettings.setTraceSampler("InvalidSampler");

		try {
			((SsmsTraceManager) traceManager).configureTraceSampler();
			fail("Exception Expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Invalid Trace Sampler.", e.getMessage());
		}
	}

	@Test
	public void testTraceExporterUrlNotSet()
			throws SerialException, JAXBException, SettingsException, LogicLayerException {

		kernelSettings.setTraceExporter("Jaeger");
		kernelSettings.setTraceSampler("Probabilistic");
		kernelSettings.setProbability(1.0d);
		kernelSettings.setTraceExporterUrl("");

		try {
			kernelSettingsProducer.writeConfig(kernelSettings, false);
			fail("Exception Expected");
		} catch (SettingsException e) {
			assertEquals("Trace exporter url is missing.", e.getMessage());
		}
	}

	@Test
	public void testNegativeProbabilitySettings() throws SerialException, JAXBException, LogicLayerException {

		kernelSettings.setTraceExporter("Jaeger");
		kernelSettings.setTraceSampler("Probabilistic");
		kernelSettings.setTraceExporterUrl("https://kobil.com");
		kernelSettings.setProbability(-1.0d);

		try {
			kernelSettingsProducer.writeConfig(kernelSettings, false);
			fail("Exception Expected");
		} catch (SettingsException e) {
			assertEquals("Probability - Cannot be less than 0.0. ", e.getMessage());
		}
	}

	@Test
	public void testHigherProbabilitySettings() throws SerialException, JAXBException, LogicLayerException {

		kernelSettings.setTraceExporter("Jaeger");
		kernelSettings.setTraceSampler("Probabilistic");
		kernelSettings.setProbability(2.0d);

		try {
			kernelSettingsProducer.writeConfig(kernelSettings, false);
			fail("Exception Expected");
		} catch (SettingsException e) {
			assertEquals("Probability - Max value is 1.0. ", e.getMessage());
		}
	}

	@Test
	public void testMoreFractionDigitsProbabilitySettings() throws SerialException, JAXBException, LogicLayerException {

		kernelSettings.setTraceExporter("Jaeger");
		kernelSettings.setTraceSampler("Probabilistic");
		kernelSettings.setTraceExporterUrl("https://kobil.com");
		kernelSettings.setProbability(0.12d);

		try {
			kernelSettingsProducer.writeConfig(kernelSettings, false);
			fail("Exception Expected");
		} catch (SettingsException e) {
			assertEquals(
					"Probability - Maximum 1 digit is accepted as integer and fractional digit, E.g. 0.1, 0.5 or 1.0. ",
					e.getMessage());
		}
	}

	@Test
	public void testMoreIntegerDigitsProbabilitySettings() throws SerialException, JAXBException, LogicLayerException {

		kernelSettings.setTraceExporter("Jaeger");
		kernelSettings.setTraceSampler("Probabilistic");
		kernelSettings.setTraceExporterUrl("https://kobil.com");
		kernelSettings.setProbability(02.0d);

		try {
			kernelSettingsProducer.writeConfig(kernelSettings, false);
			fail("Exception Expected");
		} catch (SettingsException e) {
			assertEquals("Probability - Max value is 1.0. ", e.getMessage());
		}
	}

	@Test
	public void propagateSpanContext() throws Exception {
		enableTracing();

		Random rnd = new Random();
		final TraceId traceId = TraceId.generateRandomId(rnd);
		final SpanId spanId = SpanId.generateRandomId(rnd);
		final TraceOptions traceOptions = TraceOptions.builder().setIsSampled(true).build();
		final Tracestate tracestate = Tracestate.builder().build();

		SpanContext contextToBeSend = SpanContext.create(traceId, spanId, traceOptions, tracestate);
		MyHttpServletResponse response = new MyHttpServletResponse();
		traceManager.propagateSpanContext(contextToBeSend, response);

		SpanContext receivedCtx = getPropagationComponent().getTraceContextFormat().extract(response,
				extractor);
		assertEquals("TraceId wrongly propagated", traceId, receivedCtx.getTraceId());
		assertEquals("SpanId wrongly propagated", spanId, receivedCtx.getSpanId());
		assertEquals("TraceOptions wrongly propagated", traceOptions, receivedCtx.getTraceOptions());
		assertEquals("Tracestate wrongly propagated", tracestate, receivedCtx.getTracestate());
	}

	private void enableTracing() throws Exception {
		kernelSettings.setTraceExporter(TraceExporterType.JAEGER.getDisplayName());
		kernelSettings.setTraceSampler(TraceSamplerType.NEVER.getDisplayName());
		kernelSettings.setProbability(0);
		kernelSettings.setTraceExporterUrl("http://localhost/myTraceBackend");
		kernelSettingsProducer.writeConfig(kernelSettings, false);
	}

	Getter<MyHttpServletResponse> extractor = new Getter<MyHttpServletResponse>() {
		@Override
		public String get(MyHttpServletResponse carrier, String key) {
			return carrier.getHeader(key);
		}
	};

	@Test(expected = SpanContextParseException.class)
	public void propagateSpanContextIsSkippedWhenTracingDisbled() throws Exception {
		disableTracing();

		Random rnd = new Random();
		final TraceId traceId = TraceId.generateRandomId(rnd);
		final SpanId spanId = SpanId.generateRandomId(rnd);
		final TraceOptions traceOptions = TraceOptions.builder().setIsSampled(true).build();
		final Tracestate tracestate = Tracestate.builder().build();

		SpanContext contextToBeSend = SpanContext.create(traceId, spanId, traceOptions, tracestate);
		MyHttpServletResponse response = new MyHttpServletResponse();

		traceManager.propagateSpanContext(contextToBeSend, response); // must not have any effect

		getPropagationComponent().getTraceContextFormat().extract(response, extractor);
		// exception expected
	}

	private void disableTracing() throws JAXBException, SerialException, SettingsException, LogicLayerException {
		kernelSettings.setTraceExporter(TraceExporterType.NONE.getDisplayName());
		kernelSettings.setTraceSampler(TraceSamplerType.NEVER.getDisplayName());
		kernelSettings.setProbability(0);
		kernelSettings.setTraceExporterUrl("");
		kernelSettingsProducer.writeConfig(kernelSettings, false);
	}

	private class MyHttpServletResponse implements HttpServletResponse {
		private Map<String, String> headers = new HashMap<>();

		@Override
		public void flushBuffer() throws IOException {

		}

		@Override
		public int getBufferSize() {

			return 0;
		}

		@Override
		public String getCharacterEncoding() {

			return null;
		}

		@Override
		public String getContentType() {

			return null;
		}

		@Override
		public Locale getLocale() {

			return null;
		}

		@Override
		public ServletOutputStream getOutputStream() throws IOException {

			return null;
		}

		@Override
		public PrintWriter getWriter() throws IOException {

			return null;
		}

		@Override
		public boolean isCommitted() {

			return false;
		}

		@Override
		public void reset() {

		}

		@Override
		public void resetBuffer() {

		}

		@Override
		public void setBufferSize(int paramInt) {

		}

		@Override
		public void setCharacterEncoding(String paramString) {

		}

		@Override
		public void setContentLength(int paramInt) {

		}

		@Override
		public void setContentType(String contentType) {

		}

		@Override
		public void setLocale(Locale paramLocale) {

		}

		@Override
		public void addCookie(Cookie paramCookie) {

		}

		@Override
		public void addDateHeader(String paramString, long paramLong) {
			headers.put(paramString, Long.toString(paramLong));
		}

		@Override
		public void addHeader(String paramString1, String paramString2) {
			headers.put(paramString1, paramString2);
		}

		@Override
		public void addIntHeader(String paramString, int paramInt) {
			headers.put(paramString, Integer.toString(paramInt));
		}

		@Override
		public boolean containsHeader(String paramString) {
			return headers.containsKey(paramString);
		}

		@Override
		public String encodeRedirectURL(String paramString) {

			return null;
		}

		@Override
		public String encodeRedirectUrl(String paramString) {

			return null;
		}

		@Override
		public String encodeURL(String paramString) {

			return null;
		}

		@Override
		public String encodeUrl(String paramString) {

			return null;
		}

		@Override
		public String getHeader(String paramString) {
			return headers.get(paramString);
		}

		@Override
		public Collection<String> getHeaderNames() {
			return headers.keySet();
		}

		@Override
		public Collection<String> getHeaders(String paramString) {
			return Collections.singleton(headers.get(paramString));
		}

		@Override
		public int getStatus() {
			return 200;
		}

		@Override
		public void sendError(int statusCode) throws IOException {

		}

		@Override
		public void sendError(int statusCode, String message) throws IOException {

		}

		@Override
		public void sendRedirect(String redirectUrl) throws IOException {

		}

		@Override
		public void setDateHeader(String paramString, long paramLong) {
			headers.put(paramString, Long.toString(paramLong));
		}

		@Override
		public void setHeader(String paramString1, String paramString2) {
			headers.put(paramString1, paramString2);
		}

		@Override
		public void setIntHeader(String paramString, int paramInt) {
			headers.put(paramString, Integer.toString(paramInt));
		}

		@Override
		public void setStatus(int statusCode) {

		}

		@Override
		public void setStatus(int paramInt, String paramString) {

		}

		@Override
		public void setContentLengthLong(long len) {
			// TODO Auto-generated method stub
			
		}

	}
}
