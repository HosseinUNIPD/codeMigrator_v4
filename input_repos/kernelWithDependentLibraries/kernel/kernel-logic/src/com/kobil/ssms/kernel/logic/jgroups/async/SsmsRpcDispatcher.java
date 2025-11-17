package com.kobil.ssms.kernel.logic.jgroups.async;

import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.blocks.Response;
import org.jgroups.blocks.RpcDispatcher;

import com.kobil.ssms.kernel.logic.jgroups.server.ServerLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * @author emil
 *
 */
public class SsmsRpcDispatcher extends RpcDispatcher {

	private JgroupsCallsThreadPoolExecutor executor;

	public SsmsRpcDispatcher(JChannel channel, ServerLogic serverLogic) {
		super(channel, serverLogic);
		executor = CDIUtils.getReference(JgroupsCallsThreadPoolExecutor.class);
	}

	@Override
	public void handle(Message request, Response response) {
		executor.execute(() -> {
			Object retVal;
			try {
				retVal = handle(request);
				if (response != null) {
					response.send(retVal, false);
				}
			} catch (Exception e) {
				if (response != null) {
					try {
						response.send(e, true);
					} catch (Exception ex) {
						log.error("Could not send response with exception:" + e.getMessage(), ex);
					}
				}
			}
		});
	}
}