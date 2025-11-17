package com.kobil.ssms.kernel.logic.jgroups.server;

import java.io.Serializable;

import com.kobil.ssms.kernel.logic.jgroups.tracing.SsmsSpanContext;

/**
 * Encapsulates the parameters for executing a RPC call in a target module. The
 * parameters are sent over jgroups RPC mechanism to the target node using the
 * generic function {@link ServerLogic#rpc(SsmsRpcMethodCall)}. The receiving
 * implementation would then call the respective method by means of reflection.
 * 
 * @author Simon Kulessa
 */
public class SsmsRpcMethodCall implements Serializable {

	private static final long serialVersionUID = 5547972135744658232L;

	private SsmsSpanContext ssmsSpanContext;

	private final String moduleID;
	private final SsmsRpcScope ssmsRpcScope;
	private short methodId;

	private Class<?>[] parameterTypes;
	private Object[] args;

	public SsmsRpcMethodCall(String moduleID, SsmsRpcScope ssmsRpcScope, short methodId) {
		this.moduleID = moduleID;
		this.ssmsRpcScope = ssmsRpcScope;
		this.methodId = methodId;
	}

	public SsmsRpcScope getSsmsRpcScope() {
		return ssmsRpcScope;
	}

	public String getModuleID() {
		return moduleID;
	}

	public String getMethodIdForLog() {
		return moduleID + "-" + methodId;
	}

	public Class<?>[] getParameterTypes() {
		return parameterTypes;
	}

	public void setParameterTypes(Class<?>... parameterTypes) {
		this.parameterTypes = parameterTypes;
	}

	public Object[] getArgs() {
		return args;
	}

	public void setArgs(Object... args) {
		this.args = args;
	}

	public void addArg(Object newArg) {
		if (this.args == null) {
			this.args = new Object[] {};
		}
		Object[] extendedArgs = new Object[this.args.length + 1];
		System.arraycopy(this.args, 0, extendedArgs, 0, this.args.length);
		extendedArgs[this.args.length] = newArg;
		this.setArgs(extendedArgs);
	}

	public short getMethodId() {
		return methodId;
	}

	public void setSsmsSpanContext(SsmsSpanContext ssmsSpanContext) {
		this.ssmsSpanContext = ssmsSpanContext;
	}

	public SsmsSpanContext getSsmsSpanContext() {
		return ssmsSpanContext;
	}
}
