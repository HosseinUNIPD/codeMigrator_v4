package com.kobil.ssms.kernel.logic.logic.eventrequest;

public enum EventRequestStatus {
	WAITING((byte) 0),
	APPROVED((byte) 1),
	REJECTED((byte) 2),
	EXPIRED((byte) 3),
	REJECTED_EXPIRED((byte) 4);

	private final byte status;

	EventRequestStatus(byte status) {
		this.status = status;
	}

	public int getStatus() {
		return status;
	}

	public static EventRequestStatus valueOf(final byte status) {
		for (EventRequestStatus enumState : EventRequestStatus.values()) {
			if (enumState.getStatus() == status) {
				return enumState;
			}
		}
		return null;
	}
}