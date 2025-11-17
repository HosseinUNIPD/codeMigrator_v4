package com.kobil.ssms.test;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicatorFake;

public class CommunicationManagerFake extends CommunicationManager {
	
	CommunicatorFake communicatorFake;

	public Communicator retrieveCommunicator() throws LogicLayerException {
		return communicatorFake;
	}

	public void setCommunicatorFake(CommunicatorFake communicatorFake) {
		this.communicatorFake = communicatorFake;
	}
}
