
package com.kobil.ssms.kernel.logic.jgroups;

import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.blocks.MethodInvoker;

import com.kobil.ssms.kernel.logic.jgroups.communicator.Communicator;
import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.jgroups.tracing.SsmsSpanContext;

/**
 * @author emil
 *
 */
public class SsmsJgroupsMethodInvoker implements MethodInvoker {

	private static final Logger logger = LogManager.getLogger(SsmsJgroupsMethodInvoker.class);

	@Override
	public Object invoke(Object target, short methodId, Object[] args) throws Exception {
		
		// SSMS now always sends methodId = 1
		ServerLogic serverLogic = (ServerLogic) target;
		if (methodId == Communicator.BY_METHOD_ID) {
			return serverLogic.rpc((String) args[0], (SsmsRpcScope) args[1], (short) args[2], (SsmsSpanContext) args[3],
					(UUID) args[4], (Object[]) args[5]);
		}
		
		logger.error("Cannot resolve RPC method with id '{}'", methodId);
		throw new Exception("no method found for " + methodId);
	}
}
