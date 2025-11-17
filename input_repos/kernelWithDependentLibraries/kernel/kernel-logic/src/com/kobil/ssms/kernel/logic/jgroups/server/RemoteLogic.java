package com.kobil.ssms.kernel.logic.jgroups.server;

import java.io.IOException;

import javax.validation.constraints.NotNull;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 
 * @author Simon Kulessa
 *
 */
public abstract class RemoteLogic {
	
	private static final Logger LOGGER = LogManager.getLogger(RemoteLogic.class);
	
	protected String[] methodList;

	public abstract String getModuleID();

	public abstract SsmsRpcScope getRpcScope();
	
	public abstract Object handle(short methodId, Object[] parameterValues) throws LogicLayerException, IOException;
	
	/**
	 * Puts methods names to array (Used for logging/JMX statistics). Please see {@link RemoteLogic#findMethodName(short)} usage.
	 *  
	 * @param methodId
	 * @param name of the method
	 */
	protected void putMethod(short methodId, @NotNull String name) {
		methodList[methodId] = name;
		LOGGER.debug("{}: Registered method lookup of '{}' on position {}.", getModuleID(), name, methodId);
	}

	public String findMethodName(short id) {
		return methodList[id];
	}
}
