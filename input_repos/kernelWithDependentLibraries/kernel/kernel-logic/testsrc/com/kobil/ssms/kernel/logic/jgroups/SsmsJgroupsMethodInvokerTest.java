package com.kobil.ssms.kernel.logic.jgroups;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.UUID;

import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author emil
 *
 */
public class SsmsJgroupsMethodInvokerTest {

	private static final SsmsJgroupsMethodInvoker ssmsJgroupsMethodInvoker = new SsmsJgroupsMethodInvoker();

	@BeforeClass
	public static void beforeClass() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
	}

	@Test
	public void methodId1() throws Exception {
		UUID tenantUuid = UUID.randomUUID();
		ServerLogic serverLogic = Mockito.mock(ServerLogic.class);
		Mockito.when(serverLogic.rpc("moduleId", SsmsRpcScope.LOGIC, (short) 5, null, tenantUuid)).thenReturn("methodId1Result");
		Object result = ssmsJgroupsMethodInvoker.invoke(serverLogic, (short) 1,
				new Object[] { "moduleId", SsmsRpcScope.LOGIC, (short) 5, null, tenantUuid, new Object[] {} });
		
		assertEquals("Unexpected value", "methodId1Result", (String)result);

	}
	
	@Test
	public void methodId0() throws Exception {
		UUID tenantUuid = UUID.randomUUID();
		ServerLogic serverLogic = Mockito.mock(ServerLogic.class);
		Mockito.when(serverLogic.rpc("moduleId", SsmsRpcScope.LOGIC, (short) 5, null, tenantUuid)).thenReturn("methodId1Result");
		
		try {
			ssmsJgroupsMethodInvoker.invoke(serverLogic, (short) 0,
					new Object[] { "moduleId", SsmsRpcScope.LOGIC, (short) 5, null, tenantUuid, new Object[] {} });
			fail("Exception must be thrown...");
		} catch (Exception e) {
			assertEquals("Unexpected exception msg", "no method found for 0", e.getMessage());
		}
	}
}
