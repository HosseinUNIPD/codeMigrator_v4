package com.kobil.ssms.kernel.presentation.rest;

import javax.inject.Inject;

import org.glassfish.jersey.server.monitoring.RequestEvent;
import org.glassfish.jersey.server.monitoring.RequestEventListener;

import com.kobil.ssms.kernel.logic.syncservice.monitoring.SyncServicesMonitor;

/**
 * 
 * @author Tarana Desai
 *
 */
public class RestServicesRequestEventListener implements RequestEventListener {
	
	@Inject
	private SyncServicesMonitor syncServicesMonitor;
	
	@Override
	public void onEvent(RequestEvent event) {
        switch (event.getType()) {
        case RESOURCE_METHOD_START:
        	syncServicesMonitor.incTotalNoOfRequest();
            break;
        }
		
	}

}
