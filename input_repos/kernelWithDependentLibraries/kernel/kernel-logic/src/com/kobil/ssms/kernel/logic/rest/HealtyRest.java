package com.kobil.ssms.kernel.logic.rest;


import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

import org.apache.log4j.Logger;

//import com.kobil.ssms.kernel.HealtyManager;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 *
 * @author Akın Turgut / FlexSecure GmbH
 *
 */
@ApplicationScoped
@Path("/kernel")
public class HealtyRest  {

	private static final Logger logger = Logger.getLogger(HealtyRest.class);

     
	ModuleManager moduleManager;
	
	HealtyUtil healtyUtil;
	
	public HealtyRest() {
		moduleManager =  CDIUtils.getReference(ModuleManager.class);
		healtyUtil =  CDIUtils.getReference(HealtyUtil.class);
		
	}


	 @GET
	 @Path("/_liveness")
	 public Response livenessCheck() {
		 if(moduleManager.isAlive()) {
			 logger.debug("Liveness Check Success");
			 return Response
				      .status(Response.Status.OK)
				      .build();
		 }else {
			 logger.debug("Liveness Check Failed ");
			 return Response
				      .status(Response.Status.INTERNAL_SERVER_ERROR)
				      .build();
		 }
	  
	 }
	 
	 @GET
	 @Path("/_readiness")
	 public Response readinessCheck() {
		 if(healtyUtil.isReady()) {
			 logger.debug("Readiness Check Success");
			 return Response
				      .status(Response.Status.OK)
				      .build();
		 }else {
			 logger.debug("Readiness Check Failed");
			 return Response
				      .status(Response.Status.INTERNAL_SERVER_ERROR)
				      .build();
		 }
	 }
	 


}