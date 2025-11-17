package com.kobil.ssms.kernel.logic.jgroups.server.core;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.entity.KernelNodePK;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;
import com.kobil.ssms.test.UnitTestUtils;
import com.kobil.utils.ReflectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

import java.io.Serializable;
import java.util.Date;

public class KernelRemoteLogicTest {

	@Before
	public void setup() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
	}
	
	@Test
	public void test_basic() {
		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
		String nodeID = "nodeX";
		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		assertEquals(KernelModuleControl.ID,remoteLogic.getModuleID());
		assertEquals(nodeID,remoteLogic.getNodeID());
		assertTrue(remoteLogic.isReachable());
	}

	@Test
	public void test_setNodeState_ToShutdown() throws Exception {

		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
		remoteLogic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(remoteLogic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		EntityTransaction transaction = mock(EntityTransaction.class);
		when(em.getTransaction()).thenReturn(transaction);

		ModuleManager moduleManager = mock(ModuleManager.class);
		remoteLogic.moduleManager = moduleManager;
		
		KernelNodeLogic kernelNodeLogic = mock(KernelNodeLogic.class);
		remoteLogic.kernelNodeLogic = kernelNodeLogic;

		String nodeID = "nodeX";
		SsmsNodeType nodeType = SsmsNodeType.SVC;
		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		ReflectionUtils.setPrivateField(remoteLogic, "nodeType", nodeType);

		KernelNode node = new KernelNode();
		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, SsmsNodeType.SVC);
		node.setId(kernelNodePK);
		node.setNodeState(SsmsNodeState.ENABLED);

		when(kernelNodeLogic.retrieveKernelNode(em, nodeID, SsmsNodeType.SVC)).thenReturn(node);

		ArgumentCaptor<String> arg1 = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<SsmsNodeType> arg2 = ArgumentCaptor.forClass(SsmsNodeType.class);
		ArgumentCaptor<SsmsNodeState> arg3 = ArgumentCaptor.forClass(SsmsNodeState.class);

		remoteLogic.setNodeState(SsmsNodeState.SHUTDOWN);

		verify(kernelNodeLogic).updateKernelNodeState(any(EntityManager.class), arg1.capture(), arg2.capture(), arg3.capture());

		assertEquals(nodeID, arg1.getValue());
		assertEquals(SsmsNodeState.SHUTDOWN, arg3.getValue());

		verify(moduleManager, times(0)).startModules();
		verify(moduleManager, times(0)).stopModules();
	}

	@Test
	public void test_setNodeState_ToOff() throws Exception {

		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
		remoteLogic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(remoteLogic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		EntityTransaction transaction = mock(EntityTransaction.class);
		when(em.getTransaction()).thenReturn(transaction);

		ModuleManager moduleManager = mock(ModuleManager.class);
		remoteLogic.moduleManager = moduleManager;
		
		KernelNodeLogic kernelNodeLogic = mock(KernelNodeLogic.class);
		remoteLogic.kernelNodeLogic = kernelNodeLogic;

		String nodeID = "nodeX";
		SsmsNodeType nodeType = SsmsNodeType.SVC;
		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		ReflectionUtils.setPrivateField(remoteLogic, "nodeType", nodeType);
		KernelNode node = new KernelNode();
		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, SsmsNodeType.SVC);
		node.setId(kernelNodePK);
		node.setNodeState(SsmsNodeState.SHUTDOWN);

		when(kernelNodeLogic.retrieveKernelNode(em, nodeID, SsmsNodeType.SVC)).thenReturn(node);

		ArgumentCaptor<String> arg1 = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<SsmsNodeState> arg2 = ArgumentCaptor.forClass(SsmsNodeState.class);
		ArgumentCaptor<SsmsNodeType> arg3 = ArgumentCaptor.forClass(SsmsNodeType.class);

		remoteLogic.setNodeState(SsmsNodeState.DISABLED);

		verify(kernelNodeLogic).updateKernelNodeState(any(EntityManager.class), arg1.capture(), arg3.capture(), arg2.capture());
		assertEquals(nodeID, arg1.getValue());
		assertEquals(SsmsNodeState.DISABLED, arg2.getValue());

		verify(moduleManager, times(0)).startModules();
		verify(moduleManager, times(1)).stopModules();
	}

	@Test
	public void test_setNodeState_ToActive() throws Exception {

		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
				remoteLogic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(remoteLogic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		EntityTransaction transaction = mock(EntityTransaction.class);
		when(em.getTransaction()).thenReturn(transaction);

		ModuleManager moduleManager = mock(ModuleManager.class);
		remoteLogic.moduleManager = moduleManager;
		
		KernelNodeLogic kernelNodeLogic = mock(KernelNodeLogic.class);
		remoteLogic.kernelNodeLogic = kernelNodeLogic;

		String nodeID = "nodeX";
		SsmsNodeType nodeType = SsmsNodeType.SVC;
		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		ReflectionUtils.setPrivateField(remoteLogic, "nodeType", nodeType);
		KernelNode node = new KernelNode();
		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, SsmsNodeType.SVC);
		node.setId(kernelNodePK);
		node.setNodeState(SsmsNodeState.DISABLED);

		when(kernelNodeLogic.retrieveKernelNode(em, nodeID, SsmsNodeType.SVC)).thenReturn(node);

		ArgumentCaptor<String> arg1 = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<SsmsNodeState> arg2 = ArgumentCaptor.forClass(SsmsNodeState.class);
		ArgumentCaptor<SsmsNodeType> arg3 = ArgumentCaptor.forClass(SsmsNodeType.class);

		remoteLogic.setNodeState(SsmsNodeState.ENABLED);

		verify(kernelNodeLogic).updateKernelNodeState(any(EntityManager.class), arg1.capture(), arg3.capture(), arg2.capture());
		assertEquals(nodeID, arg1.getValue());
		assertEquals(SsmsNodeState.ENABLED, arg2.getValue());

		verify(moduleManager, times(1)).startModules();
		verify(moduleManager, times(0)).stopModules();
	}
		
	@Test
	public void test_setNodeState_ActiveUnchanged() throws Exception {

		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
		remoteLogic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(remoteLogic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		EntityTransaction transaction = mock(EntityTransaction.class);
		when(em.getTransaction()).thenReturn(transaction);

		ModuleManager moduleManager = mock(ModuleManager.class);
		remoteLogic.moduleManager = moduleManager;

		KernelNodeLogic kernelNodeLogic = mock(KernelNodeLogic.class);
		remoteLogic.kernelNodeLogic = kernelNodeLogic;

		String nodeID = "nodeX";
		SsmsNodeType nodeType = SsmsNodeType.SVC;
		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		ReflectionUtils.setPrivateField(remoteLogic, "nodeType", nodeType);
		KernelNode node = new KernelNode();
		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, SsmsNodeType.SVC);
		node.setId(kernelNodePK);
		node.setNodeState(SsmsNodeState.ENABLED);

		when(kernelNodeLogic.retrieveKernelNode(em, nodeID, SsmsNodeType.SVC)).thenReturn(node);

		remoteLogic.setNodeState(SsmsNodeState.ENABLED);

		verify(kernelNodeLogic, times(0)).updateKernelNodeState(any(EntityManager.class), any(String.class), any(SsmsNodeType.class), any(SsmsNodeState.class));
		verify(moduleManager, times(0)).startModules();
		verify(moduleManager, times(0)).stopModules();
	}

	@Test
	public void test_setNodeState_OffUnchanged() throws Exception {

		KernelRemoteLogic remoteLogic = new KernelRemoteLogic();
		remoteLogic.emp = mock(EntityManagerProducer.class);
		
		EntityManager em = mock(EntityManager.class);
		when(remoteLogic.emp.getUnmanagedEntitymanager()).thenReturn(em);
		
		EntityTransaction transaction = mock(EntityTransaction.class);
		when(em.getTransaction()).thenReturn(transaction);

		ModuleManager moduleManager = mock(ModuleManager.class);
		remoteLogic.moduleManager = moduleManager;

		KernelNodeLogic kernelNodeLogic = mock(KernelNodeLogic.class);
		remoteLogic.kernelNodeLogic = kernelNodeLogic;

		String nodeID = "nodeX";
		SsmsNodeType nodeType = SsmsNodeType.SVC;

		ReflectionUtils.setPrivateField(remoteLogic, "nodeID", nodeID);
		ReflectionUtils.setPrivateField(remoteLogic, "nodeType", nodeType);
		KernelNode node = new KernelNode();
		KernelNodePK kernelNodePK = new KernelNodePK(nodeID, SsmsNodeType.SVC);
		node.setId(kernelNodePK);
		node.setNodeState(SsmsNodeState.DISABLED);

		when(kernelNodeLogic.retrieveKernelNode(em, nodeID, SsmsNodeType.SVC)).thenReturn(node);

		remoteLogic.setNodeState(SsmsNodeState.DISABLED);

		verify(kernelNodeLogic, times(0)).updateKernelNodeState(any(EntityManager.class), any(String.class), any(SsmsNodeType.class), any(SsmsNodeState.class));
		verify(moduleManager, times(0)).startModules();
		verify(moduleManager, times(0)).stopModules();
	}
	
	@Test
	public void handle0() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).setNodeState(any(SsmsNodeState.class));
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 0, new Object[] {SsmsNodeState.ENABLED});
		verify(remoteLogic).setNodeState(any(SsmsNodeState.class));
		
	}
	
	@Test
	public void handle1() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).getNodeSystemInformations();
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 1, null);
		verify(remoteLogic).getNodeSystemInformations();
		
	}
	
	@Test
	public void handle2() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).clusterEvent(anyString(), anyInt(), anyObject());
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 2, new Object[] {"XYZ", 77, new Object()});
		verify(remoteLogic).clusterEvent(anyString(), anyInt(), anyObject());
		
	}
	
	@Test
	public void handle3() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).diagnostics(any(Date.class));
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 3, new Object[] {new Date()});
		verify(remoteLogic).diagnostics(any(Date.class));
		
	}
	
	@Test
	public void handle4() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).evict2ndCache(any(Class.class), any(Serializable.class), anyString());
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 4, new Object[] {Object.class, "Serializable", new String[] {"region"}});
		verify(remoteLogic).evict2ndCache(any(Class.class), any(Serializable.class), anyString());
		
	}
	
	@Test
	public void handle5() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).subTenantDiagnostics();
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 5, null);
		verify(remoteLogic).subTenantDiagnostics();
		
	}
	
	@Test
	public void handle6() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		verify(remoteLogic, never()).handleAutoGroupingRequest();
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		remoteLogic.handle((short) 6, null);
		verify(remoteLogic).handleAutoGroupingRequest();
		
	}
	
	@Test
	public void handle7() throws Exception {

		KernelRemoteLogic remoteLogic = mock(KernelRemoteLogic.class);
		when(remoteLogic.handle(anyShort(), any(Object[].class))).thenCallRealMethod();
		try {
			remoteLogic.handle((short) 7, null);
			fail("Exception MUST BE THROWN");
		} catch (Exception e) {
			assertEquals("Unexpected exception msg", "Unexpected methodId: 7", e.getMessage());
		}


		verify(remoteLogic, never()).setNodeState(any(SsmsNodeState.class));
		verify(remoteLogic, never()).getNodeSystemInformations();
		verify(remoteLogic, never()).clusterEvent(anyString(), anyInt(), anyObject());
		verify(remoteLogic, never()).diagnostics(any(Date.class));
		verify(remoteLogic, never()).evict2ndCache(any(Class.class), any(Serializable.class), anyString());
		verify(remoteLogic, never()).subTenantDiagnostics();
		verify(remoteLogic, never()).handleAutoGroupingRequest();
		
	}
	
	
}
