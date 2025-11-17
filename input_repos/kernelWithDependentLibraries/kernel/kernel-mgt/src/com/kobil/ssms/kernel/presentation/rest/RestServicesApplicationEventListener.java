package com.kobil.ssms.kernel.presentation.rest;

import org.apache.log4j.Logger;
import org.glassfish.jersey.server.monitoring.ApplicationEvent;
import org.glassfish.jersey.server.monitoring.ApplicationEventListener;
import org.glassfish.jersey.server.monitoring.RequestEvent;
import org.glassfish.jersey.server.monitoring.RequestEventListener;

import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * 
 * @author Tarana Desai
 *
 */
public class RestServicesApplicationEventListener implements ApplicationEventListener {
	
	private static final Logger logger = Logger.getLogger(RestServicesApplicationEventListener.class);

	@Override
	public void onEvent(ApplicationEvent event) {
		switch (event.getType()) {
		    case INITIALIZATION_FINISHED:
	    		logger.debug("Rest services application listener was initialized.");
		        break;
		    case DESTROY_FINISHED:
		    	logger.debug("Rest services application listener destroyed.");
		        break;
		case INITIALIZATION_APP_FINISHED:
		case INITIALIZATION_START:
		case RELOAD_FINISHED:
		default:
			break;
		}
	}

	@Override
	public RequestEventListener onRequest(RequestEvent requestEvent) {
		return CDIUtils.getReference(RestServicesRequestEventListener.class);
	}
}
