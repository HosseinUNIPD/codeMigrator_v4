package com.kobil.ssms.kernel.logic.jgroups.server;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.enterprise.inject.Instance;
import javax.enterprise.util.TypeLiteral;

import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;

import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;

public class ServerLogicTest {
	
	@BeforeClass
	public static void setupBeforeTests() {
		UnitTestUtils.ensureIaikIsInstalled();
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		setPermissionEscape(new String[] { KnownEscape.ESCAPE_LICENCES });
	}
	
	private static void setPermissionEscape(String[] escapes) {
		Set<String> escapeSet = null;
		if (escapes != null) {
			escapeSet = new HashSet<String>();
			for (int i = 0; i < escapes.length; i++) {
				escapeSet.add(escapes[i]);
			}
		}
		ReflectionUtils.setPrivateStaticField(PermissionEscape.class, "escapeSet", escapeSet);
	}
	
	@Test
	public void testRpc_wrongParameters() throws Exception {//emil

		ServerLogic serverLogic = new ServerLogic();
		try {
			serverLogic.rpc(null, SsmsRpcScope.LOGIC, (short) 555, null, UUID.randomUUID());
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Unexpected error message", "Parameter moduleId must not be null", e.getMessage());
		}
		
		try {
			serverLogic.rpc(KernelModuleControl.ID, null, (short) 555, null, UUID.randomUUID());
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Unexpected error message", "Parameter ssmsRpcScope must not be null", e.getMessage());
		}
		
	}
	
	@Test
	public void testRpc_UnknownModule() throws Exception {

		ServerLogic serverLogic = new ServerLogic();
		serverLogic.ssmsMonitorManager = new SsmsMonitorManager();
		serverLogic.list = new Instance<RemoteLogic>() {
			
			@Override
			public RemoteLogic get() {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public Iterator<RemoteLogic> iterator() {
				return Collections.emptyIterator();
			}
			
			@Override
			public <U extends RemoteLogic> Instance<U> select(
					TypeLiteral<U> subtype, Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public <U extends RemoteLogic> Instance<U> select(
					Class<U> subtype, Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public Instance<RemoteLogic> select(Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public boolean isUnsatisfied() {
				// TODO Auto-generated method stub
				return false;
			}
			
			@Override
			public boolean isAmbiguous() {
				// TODO Auto-generated method stub
				return false;
			}

			@Override
			public void destroy(RemoteLogic arg0) {
				// TODO Auto-generated method stub
				
			}
		};
		LocalConfigProvider localConfigProviderMock = Mockito.mock(LocalConfigProvider.class);
		Mockito.when(localConfigProviderMock.getLocalNodeID()).thenReturn("testNode");
		serverLogic.localConfigProvider = localConfigProviderMock;
		SettingsProducer.setSvcRunning(true);
		serverLogic.setup();

		String errorMessage = String.format("No remote logic registered for module '%s' and scope '%s'", "nonExistingModule", SsmsRpcScope.LOGIC.toString());
		
		try {		
			serverLogic.rpc("nonExistingModule", SsmsRpcScope.LOGIC, (short) 123, null, UUID.randomUUID());
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(errorMessage, e.getMessage());
		}
	}

	@Test
	public void testRpc_UnknownMethod() throws Exception {

		ServerLogic serverLogic = new ServerLogic();
		serverLogic.ssmsMonitorManager = new SsmsMonitorManager();
		serverLogic.list = new Instance<RemoteLogic>() {
			
			private List<RemoteLogic> list;

			@Override
			public RemoteLogic get() {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public Iterator<RemoteLogic> iterator() {

				if (list == null) {
					list = new ArrayList<RemoteLogic>();
					KernelRemoteLogic kernelRemoteLogic = new KernelRemoteLogic();
					kernelRemoteLogic.methodList = new String[100];
					kernelRemoteLogic.putMethod((short) 0, "setNodeState");
					list.add(kernelRemoteLogic);
				}

				return list.iterator();
			}
			
			@Override
			public <U extends RemoteLogic> Instance<U> select(
					TypeLiteral<U> subtype, Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public <U extends RemoteLogic> Instance<U> select(
					Class<U> subtype, Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public Instance<RemoteLogic> select(Annotation... qualifiers) {
				// TODO Auto-generated method stub
				return null;
			}
			
			@Override
			public boolean isUnsatisfied() {
				// TODO Auto-generated method stub
				return false;
			}
			
			@Override
			public boolean isAmbiguous() {
				// TODO Auto-generated method stub
				return false;
			}

			@Override
			public void destroy(RemoteLogic arg0) {
				// TODO Auto-generated method stub
				
			}
		};
		
		LocalConfigProvider localConfigProviderMock = Mockito.mock(LocalConfigProvider.class);
		Mockito.when(localConfigProviderMock.getLocalNodeID()).thenReturn("testNode");
		serverLogic.localConfigProvider = localConfigProviderMock;
		SettingsProducer.setSvcRunning(true);
		serverLogic.setup();

		String errorMessage = KernelRemoteLogic.class.getCanonicalName() + ": Cannot execute method.";
		ServerLogic spy = spy(serverLogic);
		doReturn(null).when(spy).activateRequestContext();
		doReturn(null).when(spy).activateSessionContext();

		try {
			spy.rpc(KernelModuleControl.ID, SsmsRpcScope.LOGIC, (short) 10, null, UUID.randomUUID(), SsmsNodeState.ENABLED);
			fail("Exception expected");

		} catch (LogicLayerException e) {
			assertEquals(errorMessage, e.getMessage());
		}
	}
}
