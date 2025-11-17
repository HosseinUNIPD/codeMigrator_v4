package com.kobil.ssms.kernel.logic.jgroups;

import java.io.IOException;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.enterprise.inject.Instance;
import javax.inject.Inject;

import org.jgroups.blocks.RequestOptions;

import com.kobil.ssms.kernel.logic.diagnostics.DiagnosticsEventListener;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcMethodCall;
import com.kobil.ssms.kernel.logic.jgroups.server.core.KernelRemoteLogic;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

public class KernelCommunicationLogicFake extends KernelCommunicationLogicAbstract {
	
	private static SsmsNodeType nodeType;

	public static boolean isActiveMember = false;
	
	@Inject
	Instance<KernelRemoteLogic> kernelRemoteLogic;
	
	@Override
	public Set<SsmsNode> getNodes() throws LogicLayerException {
		return Collections.emptySet();
	}

	@Override
	public List<NodeResponse<SsmsNodeSystemInfo>> getNodeSystemInformations() throws LogicLayerException {
		return Collections.emptyList();
	}

	@Override
	public List<NodeResponse<Boolean>> triggerClusterEvent(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException {
		if (kernelRemoteLogic.isUnsatisfied()) {
			return Collections.emptyList();
		}
		
		return Arrays.asList(new NodeResponse<>(getNodeID(), getNodeType(),
				kernelRemoteLogic.get().clusterEvent(moduleID, clusterEvent, obj)));
	}
	
	@Override
	public List<NodeResponse<Boolean>> triggerClusterEventWithoutMe(String moduleID, int clusterEvent, Object obj)
			throws LogicLayerException {
		// always do nothing: We're not meant
		return Collections.emptyList();
	}

	@Override
	public List<NodeResponse<Boolean>> triggerClusterEventToMgtNodes(String moduleID, int clusterEvent, Object obj,
			boolean online, boolean withoutMe) throws LogicLayerException {
		if (kernelRemoteLogic.isUnsatisfied() || withoutMe || SsmsNodeType.MGT != nodeType) {
			return Collections.emptyList();
		}
		return Arrays.asList(new NodeResponse<>(getNodeID(), getNodeType(),
				kernelRemoteLogic.get().clusterEvent(moduleID, clusterEvent, obj)));
	}

	@Override
	public void getDiagnostics(DiagnosticsEventListener diagnosticEventListener, Date logDate)
			throws LogicLayerException, IOException {
	}

	@Override
	public void triggerEvict2ndCache(Class<?> enttiyClass, Serializable id, String... queryRegions)
			throws LogicLayerException {
	}

	@Override
	public void triggerEvict2ndCache(Class<?> enttiyClass, Serializable id, boolean meToo, String... queryRegions)
			throws LogicLayerException {
	}

	@Override
	public <T> List<NodeResponse<T>> multicastServicesOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {
		return Collections.emptyList();
	}

	@Override
	public <T> List<NodeResponse<T>> multicastManagementOnline(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {
		return Collections.emptyList();
	}

	@Override
	public <T> List<NodeResponse<T>> multicastServicesAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {
		return Collections.emptyList();
	}

	@Override
	public <T> List<NodeResponse<T>> multicastManagementAll(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {
		return Collections.emptyList();
	}

	@Override
	public <T> T triggerUnicastManagementAny(SsmsRpcMethodCall methodCall, String exceptionMessage)
			throws LogicLayerException {
		return null;
	}

	@Override
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage)
			throws LogicLayerException {
		return null;
	}

	@Override
	public <T> T triggerUnicast(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage,
			RequestOptions options) throws LogicLayerException {
		return null;
	}

	@Override
	public boolean isStandaloneWebapp() {
		return false;
	}

	@Override
	public boolean isCommunicatorAvailable() {
		return false;
	}

	@Override
	public boolean isMaster() {
		return true;
	}

	@Inject
	LocalConfigProvider localConfigProvider;
	
	@Override
	public String getNodeID() {
		return localConfigProvider.getLocalNodeID();
	}

	@Override
	public SsmsNodeType getNodeType() {
		return nodeType;
	}

	@Override
	public boolean isActiveMember(String nodeID, SsmsNodeType nodeType) throws LogicLayerException {
		return isActiveMember;
	}

	public static void setActiveMember(boolean activeMember) {
		isActiveMember = activeMember;
	}

	@Override
	public void multicastServicesOnlineNoWait(SsmsRpcMethodCall methodCall, boolean withoutMe)
			throws LogicLayerException {
	}

	@Override
	public void triggerUnicastNoResponse(SsmsRpcMethodCall methodCall, String memberName, String exceptionMessage)
			throws LogicLayerException {
	}

	@Override
	public void notifyChangedTenant(UUID tenantId) {
		// nothing to do here in tests
		
	}

	@Override
	public void triggerDefaultTenantRefresh() {
		// TODO Auto-generated method stub
		
	}
}
