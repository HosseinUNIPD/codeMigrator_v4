package com.kobil.ssms.kernel.logic.jgroups.communicator;

import java.io.File;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;

public class CommunicatorFake extends Communicator {

	public CommunicatorFake(String memberName, File config, ServerLogic serverLogic) throws LogicLayerException {
		super(memberName, config, serverLogic);
	}

	public ClusterMembershipManager getClusterMembershipManager() {
		return this.clusterMembershipManager;
	}

	public void setClusterMembershipManager(ClusterMembershipManager clusterMembershipManager) {
		this.clusterMembershipManager = clusterMembershipManager;
	}
}
