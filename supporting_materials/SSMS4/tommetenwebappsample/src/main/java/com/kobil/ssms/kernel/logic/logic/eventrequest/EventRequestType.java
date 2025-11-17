package com.kobil.ssms.kernel.logic.logic.eventrequest;

public enum EventRequestType {
	OPERATOR_REQUEST((byte) 0, OperatorRequest.class, null, true),
	RENEW_CERTIFICATE_REQUEST((byte) 1, RenewCertificateRequest.class, null, true),
	BUNDLE_REQUEST((byte) 2, BundleRequest.class, BundleRequestResult.class, true),
	TENANT_DEACTIVATE_REQUEST((byte) 3, TenantDeactivateRequest.class, null, false);

	private final byte type;
	private final Class requestClass;
	private final Class resultClass;
	private boolean caPassPhraseRequired;

	EventRequestType(byte type, Class requestClass, Class resultClass, boolean caPassPhraseRequired) {
		this.type = type;
		this.requestClass = requestClass;
		this.resultClass = resultClass;
		this.caPassPhraseRequired = caPassPhraseRequired;
	}

	public int getType() {
		return type;
	}

	public Class getRequestClass() {
		return requestClass;
	}

	public Class getResultClass() {
		return resultClass;
	}
	
	public boolean isCaPassPhraseRequired() {
		return caPassPhraseRequired;
	}

	public static EventRequestType valueOf(final byte type) {
		for (EventRequestType enumState : EventRequestType.values()) {
			if (enumState.getType() == type) {
				return enumState;
			}
		}
		return null;
	}

	public static EventRequestType valueOf(final EventRequest request) {
		for (EventRequestType enumState : EventRequestType.values()) {
			if (enumState.requestClass == request.getClass()) {
				return enumState;
			}
		}
		return null;
	}
}