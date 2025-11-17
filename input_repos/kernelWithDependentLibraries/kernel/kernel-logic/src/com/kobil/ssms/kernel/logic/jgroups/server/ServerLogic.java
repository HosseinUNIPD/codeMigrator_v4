package com.kobil.ssms.kernel.logic.jgroups.server;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jgroups.blocks.MethodLookup;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.communicator.CommunicationManager;
import com.kobil.ssms.kernel.logic.jgroups.tracing.JGroupTrace;
import com.kobil.ssms.kernel.logic.jgroups.tracing.SsmsSpanContext;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.logic.weld.WeldSessionContext;
import com.kobil.ssms.kernel.monitor.SsmsMonitorManager;
import com.kobil.utils.ValidationUtils;

/**
 * RPC Server Interface for JGroups
 *
 * All JGroups clients will call this method if the want to invoke
 * something on another node. 
 *
 * The SsmsRpcMethodCall defines the 'real' method that is supposed to be called
 * on Server side. The method will be invoked with the use of reflections.
 *
 * All classes which implement the RemoteLogicInterface will be added as
 * available Server side logic interface into this class. Currently it is expected
 * that zero or one of these classes exists per module. 
 *
 * @author Simon Kulessa
 */
@ApplicationScoped
public class ServerLogic {

	private static final Logger logger = LogManager.getLogger(ServerLogic.class);

	@Inject
	@Any
	Instance<RemoteLogic> list;
	
	@Inject
	LocalConfigProvider localConfigProvider;
	
	@Inject
	SsmsMonitorManager ssmsMonitorManager;

	private final Map<String, RemoteLogic> remoteLogicClasses = new HashMap<>();

	private RpcSampler sampler;
	
	@PostConstruct
	public void setup() {
		sampler = new RpcSampler(CommunicationManager.constructMemberName(localConfigProvider.getLocalNodeID(),
				SettingsProducer.getNodeType()));

		ssmsMonitorManager.registerNewJmxMetric(sampler, RpcSamplerMBean.class);

		for (RemoteLogic logic : list) {
			remoteLogicClasses.put(buildKey(logic.getModuleID(), logic.getRpcScope()), logic);
		}
	}
	

	/**
	 * Creates the key for looking up remote logic interfaces.
	 *  
	 * @param scope the module is called in 
	 * @param moduleId of the module
	 * @return
	 */
	private static String buildKey(final String moduleId, final SsmsRpcScope scope) {
		return moduleId + scope.name();
	}

	/**
	 * RPC call for invoking methods implemented by modules' implementations of {@link RemoteLogic}. 
	 * 
	 * Instead of using {@code SsmsRpcMethodCall} to specifies target class and method, {@code moduleID, ssmsRpcScope and methodId} 
	 * are used.  
	 * 
	 * The implementation {@link RemoteLogic} is specified by means of the moduleId and the {@link SsmsRpcScope}. 
	 * If no implementation can be resolved, an {@link IllegalArgumentException} is thrown. This can happen, if the target
	 * module does not exist or the required interface had not been registered. 
	 *  
	 * The method is either specified by providing a {@code methodId} or the method's name and signature.
	 * 
	 * If the {@code methodId}s are used, the target {@link RemoteLogic} must implement the interface {@link MethodLookup}.
	 *  
	 * @param moduleID defines the target module
	 * @param ssmsRpcScope defines the target scope
	 * @param methodId relating to the instantiated {@link MethodLookup}
	 * @param ssmsSpanContext trace context that is passed from the sender. Needs to be defined here so that {@link JGroupTrace} interceptor can pick it up.
	 * @param parameterValues values to invoke target method with.
	 * @return result object 
	 * @throws LogicLayerException in case of an error. 
	 * @throws IOException 
	 */
	@JGroupTrace
	public Object rpc(@NotNull String moduleID, @NotNull SsmsRpcScope ssmsRpcScope, short methodId,
			SsmsSpanContext ssmsSpanContext, UUID tenantId, Object... parameterValues) throws LogicLayerException, IOException {
		ValidationUtils.validateNotNull(moduleID, "Parameter moduleId must not be null");
		ValidationUtils.validateNotNull(ssmsRpcScope, "Parameter ssmsRpcScope must not be null");
		
		sampler.inc("rpc");

		RemoteLogic logic = resolveRemoteLogic(moduleID, ssmsRpcScope);
		
		return executeByMethodId(logic, methodId, parameterValues);
	}

	private Object executeByMethodId(RemoteLogic logic, short methodId, Object[] parameterValues) throws LogicLayerException, IOException {
		WeldRequestContext requestContext = null;
		WeldSessionContext sessionContext = null;
		
		try {
			requestContext = activateRequestContext();
			sessionContext = activateSessionContext();
			
			String methodName = logic.findMethodName(methodId);
			
			sampler.inc(logic.getModuleID() + "-" + methodName);
			
			logger.debug(() -> String.format("RPC call %s (methodId=%d; parameters=%s) will be processed in class %s",
					methodName, methodId, Arrays.toString(parameterValues), logic.getClass().getName()));
			Object result = logic.handle(methodId, parameterValues);
			if (result != null) {
				logger.debug(() -> String.format("Processing %s returned %s", methodName, result));
			}

			return result;
		} catch (IllegalArgumentException e) {
			String message = logic.getClass().getCanonicalName() + ": Cannot execute method.";
			logger.error(message, e);
			throw new LogicLayerException(CommunicationErrorCodes.INTERNAL_ERROR, message, e);
		} finally {
			try {
				WeldContextUtils.deactivateRequestContext(requestContext);
			} finally {
				WeldContextUtils.deactivateSessionContext(sessionContext);
			}
		}
	}


	/**
	 * looks up target class for an RPC call.
	 *  
	 * @param moduleId specifies the target module
	 * @param scope specifies the scope (MGT, SVC or Logic), which together with {@code moduleId} uniquely identifies the 
	 * targeted implementation of {@link RemoteLogic} 
	 * @return target class for an RPC call.
	 */
	private RemoteLogic resolveRemoteLogic(String moduleId, SsmsRpcScope scope) {
		RemoteLogic logic = remoteLogicClasses.get(buildKey(moduleId, scope));
		if (logic == null) {
			throw new IllegalArgumentException(String.format("No remote logic registered for module '%s' and scope '%s'",
					moduleId, scope.toString()));
		}
		return logic;
	}
	
	/**
	 * This is implemented as method so that it can be overridden for tests
	 * @return activated context.
	 */
	protected WeldRequestContext activateRequestContext() {
		return WeldContextUtils.activateRequestContext();
	}
	
	/**
	 * This is implemented as method so that it can be overridden for tests
	 * @return activated context.
	 */
	protected WeldSessionContext activateSessionContext() {
		return WeldContextUtils.activateSessionContext();
	}

}