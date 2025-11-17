package com.kobil.ssms.kernel.logic.jgroups.communicator;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfig;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.settings.config.NodeConfig;
import com.kobil.utils.ReflectionUtils;
import org.jgroups.stack.GossipRouter;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GossipRouterManagerTest {
	
	private GossipRouterManager manager;

	@Before
	public void setup() {
		manager = new GossipRouterManager();
		manager.kernelSettings = mock(KernelSettings.class);
		manager.localConfigProvider = mock(LocalConfigProvider.class);
	}

	@Test
	public void testInit_IllegalPort() throws Exception {
		GossipRouter router = mock(GossipRouter.class);
		when(router.running()).thenReturn(true);
		ReflectionUtils.setPrivateField(manager, "gossipRouter", router);
		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals(CommunicationErrorCodes.GOSSIPROUTER_IS_ALREADY_ACTIVE, e.getErrorCode());
		}
	}
	
	@Test
	public void testInit_Localhost() throws Exception {
		when(manager.kernelSettings.getClusterRegistrationPort()).thenReturn(-1);
		LocalConfig config = mock(LocalConfig.class);
		when(manager.localConfigProvider.getLocalConfig()).thenReturn(config);
		NodeConfig node = mock(NodeConfig.class);
		when(config.getNode()).thenReturn(node);
		when(node.getNetworkAdapterIP()).thenReturn("127.0.0.1");
		ReflectionUtils.setPrivateField(manager, "gossipRouter", null);
		try {
			manager.init();
			fail("Exception expected");
		} catch (LogicLayerException e) {
			assertEquals("port out of range:-1", e.getCause().getMessage());
		}
	}

	@Test
	public void isInitiallyNotActive() throws Exception {
		assertFalse(manager.isActive());
	}
	
	@Test
	public void testIsActiveWhenRouterIsActive() throws Exception {
		GossipRouter router = mock(GossipRouter.class);
		when(router.running()).thenReturn(false);
		ReflectionUtils.setPrivateField(manager, "gossipRouter", router);
		assertFalse(manager.isActive());
	}
	
	@Test
	public void testIsNotActiveWhenRouterIsNotActive() throws Exception {
		GossipRouter router = mock(GossipRouter.class);
		when(router.running()).thenReturn(true);
		ReflectionUtils.setPrivateField(manager, "gossipRouter", router);
		assertTrue(manager.isActive());
	}
}
