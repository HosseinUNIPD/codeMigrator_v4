package com.kobil.ssms.kernel.logic.logic.rest;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;

/**
 *
 * @author Akın Turgut / FlexSecure GmbH
 *
 */
@ApplicationScoped
@Path("/kernel")
public class HealtyRest  {

	private static final Logger logger = LogManager.getLogger(HealtyRest.class);

     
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