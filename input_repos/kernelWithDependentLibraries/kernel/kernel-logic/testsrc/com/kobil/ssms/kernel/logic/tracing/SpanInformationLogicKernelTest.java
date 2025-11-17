package com.kobil.ssms.kernel.logic.tracing;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.function.Supplier;

import javax.inject.Named;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.entity.KernelAuditing;
import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;

import io.opencensus.trace.AttributeValue;

@RunWith(MockitoJUnitRunner.class)
public class SpanInformationLogicKernelTest extends SpanInformationLogicTestBase {

	public static final String KS_UID = "ssms.ksUid";
	public static final String USER_ID = "ssms.userId";

	private static final String VALUE_NOT_FOUND = "Added value was not found under expected key.";
	private static final String WRONG_VALUE_FOUND = "Stored value is of wrong type or was semantically changed.";

	private static KernelUser user;

	@InjectMocks
	private SpanInformationLogicKernel spanInfoKernel;
	
	@Mock
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@BeforeClass
	public static void setUpBeforeClass() {
		final String expKsUid = "myCoolKsUid";
		final String expUserId = "myCoolUserLoginId";
		user = new KernelUser();
		user.setUid(expKsUid);
		user.setUserLoginId(expUserId);
	}

	@Before
	public void setUp() {
		// default for test
		when(traceManager.isTracingEnable()).thenReturn(true);
	}

	@Test
	public void addUser() {
		spanInfoKernel.add(user);

		verify(traceManager).isTracingEnable();
		verify(traceManager).putAttribute(eq(KS_UID), attrVal.capture());
		AttributeValue actualKsUid = attrVal.getValue();
		assertNotNull(VALUE_NOT_FOUND, actualKsUid);
		assertTrue(WRONG_VALUE_FOUND, actualKsUid.match(s -> user.getUid().equals(s), this::letMeFail, this::letMeFail,
				this::letMeFail, this::letMeFail));

		verify(traceManager).putAttribute(eq(USER_ID), attrVal.capture());
		AttributeValue actualUserId = attrVal.getValue();
		assertNotNull(VALUE_NOT_FOUND, actualUserId);
		assertTrue(WRONG_VALUE_FOUND, actualUserId.match(s -> user.getUserLoginId().equals(s), this::letMeFail,
				this::letMeFail, this::letMeFail, this::letMeFail));
	}

	@Test
	public void addUser_TracingDisabled() {
		when(traceManager.isTracingEnable()).thenReturn(false);
		spanInfoKernel.add(user);

		verify(traceManager).isTracingEnable();
		verifyNoMoreInteractions(traceManager);
	}

	@Test
	public void addUserNull() {
		spanInfoKernel.add((KernelUser) null);
		verify(traceManager).isTracingEnable();
		verifyNoMoreInteractions(traceManager);
	}

	@Test
	public void addUserLoginId() {
		spanInfoKernel.addUserLoginId(user.getUserLoginId());

		verify(traceManager).putAttribute(eq(USER_ID), attrVal.capture());
		AttributeValue actualUserId = attrVal.getValue();
		assertNotNull(VALUE_NOT_FOUND, actualUserId);
		assertTrue(WRONG_VALUE_FOUND, actualUserId.match(s -> user.getUserLoginId().equals(s), this::letMeFail,
				this::letMeFail, this::letMeFail, this::letMeFail));
	}

	@Test
	public void addUserLoginId_TracingDisabled() {
		when(traceManager.isTracingEnable()).thenReturn(false);
		spanInfoKernel.addUserLoginId(user.getUserLoginId());

		verify(traceManager).isTracingEnable();
		verifyNoMoreInteractions(traceManager);
	}

	@Test
	public void addUserLoginIdNull() {
		spanInfoKernel.addUserLoginId(null);
		verify(traceManager).isTracingEnable();
		verifyNoMoreInteractions(traceManager);
	}

	@Test
	public void addAnnotationDoesNothingForNullAudit() {
		spanInfoKernel.addAnnotation(null, "any");
		verifyNoMoreInteractions(traceManager);
	}

	@SuppressWarnings("unchecked")
	@Test
	public void addAnnotation_TracingDisabled() {
		when(traceManager.isTracingEnable()).thenReturn(false);
		when(kernelSettings.isTraceAuditing()).thenReturn(true);
		spanInfoKernel.addAnnotation(new KernelAuditing(), "any");

		verify(traceManager).addAnnotation(any(Supplier.class), any(Supplier.class));
		verifyNoMoreInteractions(traceManager);
	}

	@SuppressWarnings("unchecked")
	@Test
	public void addAnnotation_correctDescription() {
		when(kernelSettings.isTraceAuditing()).thenReturn(true);
		spanInfoKernel.addAnnotation(new KernelAuditing(), "any");
		verify(traceManager).addAnnotation(any(Supplier.class), any(Supplier.class));
	}
	
	@Test
	public void addAnnotation_TraceAuditingDisabled() {
		when(traceManager.isTracingEnable()).thenReturn(false);
		when(kernelSettings.isTraceAuditing()).thenReturn(false);
		spanInfoKernel.addAnnotation(new KernelAuditing(), "any");

		verifyNoMoreInteractions(traceManager);
	}
}
