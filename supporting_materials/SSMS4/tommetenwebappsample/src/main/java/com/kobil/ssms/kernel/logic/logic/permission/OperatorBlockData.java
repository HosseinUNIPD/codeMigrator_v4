package com.kobil.ssms.kernel.logic.logic.permission;

public class OperatorBlockData {
	private long blockedSince; // in milliseconds since 1970
	private int blockDuration; // in seconds

	public OperatorBlockData(long blockedSince, int blockDuration) {
		super();
		this.blockedSince = blockedSince;
		this.blockDuration = blockDuration;
	}

	/**When (in milliseconds since 1970) the blocking of the operator started.
	 * @return
	 */
	public long getBlockedSince() {
		return blockedSince;
	}

	/**Value describes, how long (in seconds) the operator will be blocked, starting with the provisioning of wrong credentials.
	 * <br>This value will be doubled with each provisioning of wrong credentials.
	 * @return
	 */
	public int getBlockDuration() {
		return blockDuration;
	}
}
