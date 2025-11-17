package com.kobil.ssms.kernel.presentation.rest;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ws.rs.ApplicationPath;

import org.glassfish.jersey.logging.LoggingFeature;
import org.glassfish.jersey.server.ResourceConfig;

import org.glassfish.jersey.jackson.internal.jackson.jaxrs.json.JacksonJsonProvider;



/**
 * The REST resource configuration class that returns the implementation of the end points of the REST services.
 * 
 * @author Roman Trenda
 */
@ApplicationPath(value = "/rest")
public class RestServicesResourceConfig extends ResourceConfig {
	
	private static RestServicesResourceConfig restServicesRegister = null;
	
	/**
	 * Initializes the REST resource configuration. 
	 */
	public RestServicesResourceConfig() {
		if (false) { // set to true if you want REST request logged by Jersey (for testing) 
			// redirect java Loging to log4j logging
			//LogManager.getLogManager().getLogger("").addHandler(new SLF4JBridgeHandler());
			// enable Jersey logging
			register(new LoggingFeature(Logger.getLogger(getClass().getName()), Level.INFO, null, null));
		}
		
		restServicesRegister = this;
				
	    // use MOXy JSON provider
		// (replaced by Jackson, but only commented out because I am not sure, if Jackson replaces MOXy completely. if we find
		// no issues, we can remove MOXy. (also from pom))
//		register(new MoxyJsonFeature());
		// use Jackson JSON provider
	    register(new JacksonJsonProvider());
	    register(new DateParamProvider());
	    
	    // the rest services classes
	    for (Class<?> clazz : RestServiceRegistrationHandler.getClassesToRegister()) {
	    	registerClass(clazz);
	    }
	}
	
	public static RestServicesResourceConfig getRestServicesRegister() {
		return restServicesRegister;
	}

	public void registerClass(Class<?> clazz) {
		if (!getClasses().contains(clazz)) {
			registerClasses(clazz);
		}
	}
}
