package com.kobil.ssms.kernel.logic.jgroups.tracing;

import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.COLON;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.JGROUPS_CALL_RESULT;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.METHOD_ID;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.METHOD_PARAMETERS;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.MODULE_INFO;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.OPERATION_ERROR;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.OPERATION_SUCCESS;
import static com.kobil.ssms.kernel.logic.jgroups.tracing.JgroupsTraceHandler.getMethodParameters;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.Interceptor;
import javax.interceptor.InvocationContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.jgroups.server.SsmsRpcScope;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.logic.tracing.TraceManager;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;

import io.opencensus.common.Scope;
import io.opencensus.trace.AttributeValue;
import io.opencensus.trace.SpanContext;
import io.opencensus.trace.Status;

@JGroupTrace
@Interceptor
public class JgroupsTraceRemoteCallInterceptor {

	private static final String SPAN_NAME = "Jgroups incoming message";
	private static final String RPC_SCOPE = "Rpc scope";

	@Inject
	TraceManager traceManager;

	private static final Logger logger = LogManager.getLogger(JgroupsTraceRemoteCallInterceptor.class);

	/**
	 * greps the trace context provided by the caller of the remote method and sets
	 * it for tracing. If no trace context is found, a new context is created.
	 * 
	 * @param ic invocation target
	 * @return original result of the method that was intercepted
	 * @throws Exception any exception thrown by the method that was intercepted
	 */
	@AroundInvoke
	public Object aroundInvoke(InvocationContext ic) throws Exception {
		WeldRequestContext requestContext = null;
		try {
			requestContext = WeldContextUtils.activateRequestContext();

			Object[] params = ic.getParameters();

			UUID ksTenantId = (UUID) params[4];
			TenantContext tenantCtx = CDIUtils.getReference(TenantContext.class);
			tenantCtx.initTenantWithoutRestriction(ksTenantId);

			if (!traceManager.isTracingEnable()) {
				return ic.proceed();
			}

			SpanContext spanContext;
			Map<String, AttributeValue> spanAttributes;
			try {
				logger.debug("Configured Tracing Scope for multi-param rpc method.");
				SsmsSpanContext ssmsSpanContext = (SsmsSpanContext) params[3];
				if (ssmsSpanContext != null) {
					spanContext = ssmsSpanContext.getContext();
				} else {
					spanContext = null;
					logger.warn("Did not receive trace context. Continuing with new context.");
				}

				spanAttributes = createBaseAttributes((String) params[0], (SsmsRpcScope) params[1], (short) params[2],
						(Object[]) params[5]);
			} catch (Exception e) {
				logger.warn("Error retrieving trace context and base attributes. Continuing without.");
				spanContext = null;
				spanAttributes = new HashMap<>();
			}

			Scope rcvMsgScope;
			if (spanContext != null) {
				rcvMsgScope = traceManager.startScopedSpanWithRemoteParent(SPAN_NAME, spanContext);
			} else {
				rcvMsgScope = traceManager.startScopedSpan(SPAN_NAME);
			}

			try {
				Object ret = ic.proceed();
				spanAttributes.put(JGROUPS_CALL_RESULT, AttributeValue.stringAttributeValue(OPERATION_SUCCESS));
				return ret;
			} catch (Exception ex) {
				spanAttributes.put(JGROUPS_CALL_RESULT,
						AttributeValue.stringAttributeValue(OPERATION_ERROR + COLON + ex.getMessage()));
				traceManager.setStatus(Status.INTERNAL);
				throw ex;
			} finally {
				final Map<String, AttributeValue> attributes = new HashMap<>(spanAttributes);
				traceManager.putAttributes(() -> attributes);
				rcvMsgScope.close();
			}
		} finally {
			WeldContextUtils.deactivateRequestContext(requestContext);
		}
	}

	private Map<String, AttributeValue> createBaseAttributes(String moduleId, SsmsRpcScope ssmsRpcScope, short s,
			Object[] args) {
		return new TraceAttributesBuilder().add(METHOD_ID, s).add(MODULE_INFO, moduleId)
				.add(RPC_SCOPE, ssmsRpcScope.name()).add(METHOD_PARAMETERS, getMethodParameters(args)).build();
	}

}
