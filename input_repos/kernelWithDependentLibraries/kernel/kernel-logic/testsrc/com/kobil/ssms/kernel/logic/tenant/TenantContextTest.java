package com.kobil.ssms.kernel.logic.tenant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Optional;
import java.util.UUID;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;

/**
 * Basically tests switching functionality. TODO: If validation steps in
 * {@link TenantContext} could be separated, mocking would be less invasive.
 * 
 * @author Marcus Lippert, KOBIL Systems GmbH
 *
 */
public class TenantContextTest {
	private static final UUID KS_MASTER_TENANT_ID = new UUID(42l, 42l);
	private static final UUID KS_TENANT_ID_1 = new UUID(0l, 1l);
	private static final UUID KS_TENANT_ID_2 = new UUID(0l, 2l);

	/**
	 * for testing executeAs functions, we can used mock.
	 */
	private TenantContext tenantContext;

	private String expectedString;
	private int expectedInteger;
	private boolean expectedBool;

	@Before
	public void setup() {
		this.tenantContext = new TenantContextUTMock(KS_MASTER_TENANT_ID);
		expectedString = "Welcome All!' the Royal Jester Chuckles issues his greeting inside the entrance to the castle of Lord British.";
		expectedInteger = 42;
		expectedBool = false; // Murphy was an optimist

	}

	@Test
	public void executeAs_noCurrent() {
		assertNull("No tenant initially set.", tenantContext.getKsTenantId());
		
		tenantContext.executeAs(Optional.of(KS_TENANT_ID_1),
				() -> dummyMethod(tenantContext, KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));
		
		assertNull("No tenant is set afterwards.", tenantContext.getKsTenantId());
	}

	@Test
	public void executeAs_master() throws KernelTenantException {
		tenantContext.initTenantByKsTenantId(KS_MASTER_TENANT_ID);

		assertEquals("Master is initially set.", KS_MASTER_TENANT_ID, tenantContext.getKsTenantId());
		tenantContext.executeAs(Optional.of(KS_TENANT_ID_1),
				() -> dummyMethod(tenantContext, KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));

		assertEquals("Master is set afterwards.", KS_MASTER_TENANT_ID, tenantContext.getKsTenantId());
	}

	@Test
	public void executeAs_someTenant() throws KernelTenantException {

		tenantContext.initTenantByKsTenantId(KS_TENANT_ID_2);

		assertEquals("Some tenant is initially set.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
		tenantContext.executeAs(Optional.of(KS_TENANT_ID_1),
				() -> dummyMethod(tenantContext, KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));

		assertEquals("Same tenant is set afterwards.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
	}
	
	@Test
	public void executeAs_someNoChange() throws KernelTenantException {

		tenantContext.initTenantByKsTenantId(KS_TENANT_ID_2);

		assertEquals("Some tenant is initially set.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
		tenantContext.executeAs(Optional.empty(),
				() -> dummyMethod(tenantContext, KS_TENANT_ID_2, expectedString, expectedInteger, expectedBool));

		assertEquals("Same tenant is set afterwards.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
	}


	@Test
	public void executeWithResultAs_noCurrent() {
		assertNull("No tenant initially set.", tenantContext.getKsTenantId());
		
		String result = tenantContext.executeWithResultAs(KS_TENANT_ID_1, () -> dummyResultingMethod(tenantContext,
				KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));
		
		assertEquals("Result must match", expectedString + expectedInteger + expectedBool, result);
		assertNull("No tenant is set afterwards.", tenantContext.getKsTenantId());
	}

	@Test
	public void executeWithResultAs_master() throws KernelTenantException {
		tenantContext.initTenantByKsTenantId(KS_MASTER_TENANT_ID);

		assertEquals("Master is initially set.", KS_MASTER_TENANT_ID, tenantContext.getKsTenantId());
		String result = tenantContext.executeWithResultAs(KS_TENANT_ID_1, () -> dummyResultingMethod(tenantContext,
				KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));

		assertEquals("Result must match", expectedString + expectedInteger + expectedBool, result);
		assertEquals("Master is set afterwards.", KS_MASTER_TENANT_ID, tenantContext.getKsTenantId());
	}

	@Test
	public void executeAsWithResultAs_someTenant() throws KernelTenantException {

		tenantContext.initTenantByKsTenantId(KS_TENANT_ID_2);

		assertEquals("Some tenant is initially set.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
		String result = tenantContext.executeWithResultAs(KS_TENANT_ID_1, () -> dummyResultingMethod(tenantContext,
				KS_TENANT_ID_1, expectedString, expectedInteger, expectedBool));

		assertEquals("Result must match", expectedString + expectedInteger + expectedBool, result);
		assertEquals("Same tenant is set afterwards.", KS_TENANT_ID_2, tenantContext.getKsTenantId());
	}

	private void dummyMethod(TenantContext context, UUID expectedUuid, String string, int integer, boolean bool) {
		assertEquals("Context must now have target ksTenantId.", expectedUuid, context.getKsTenantId());
		assertEquals(expectedString, string);
		assertEquals(expectedInteger, integer);
		assertEquals(expectedBool, bool);
	}

	private String dummyResultingMethod(TenantContext context, UUID expectedUuid, String string, int integer,
			boolean bool) {
		assertEquals("Context must now have target ksTenantId.", expectedUuid, context.getKsTenantId());
		return string + integer + bool;
	}
}
