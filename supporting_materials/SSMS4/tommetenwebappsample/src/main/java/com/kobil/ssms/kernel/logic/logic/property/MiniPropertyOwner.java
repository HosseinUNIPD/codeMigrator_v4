package com.kobil.ssms.kernel.logic.logic.property;


public enum MiniPropertyOwner {
	
	/**
	 * The property owner is a SSMS user <br>
	 * Note, that the {@link MiniPropertyOwner#setId(Object)} is a {@link String} holding the user name.
	 */
	OWNER_USER(1),
	/**
	 * The property owner is a SSMS group <br>
	 * Note, that the {@link MiniPropertyOwner#setId(Object)} is a {@link String} holding the group name.
	 */
	OWNER_GROUP(2);

	private int key;

	private MiniPropertyOwner(int key) {
		this.key = key;
	}

	/**
	 * @return The integer representation of this enumeration key
	 */
	public int getKey() {
		return key;
	}

	/**
	 * @param key
	 * @return null if the passed key represents an unknown MiniPropertyOwner
	 */
	public static MiniPropertyOwner findPropertyOwner(int key) {

		for (MiniPropertyOwner propertyOwner : MiniPropertyOwner.values()) {
			if (propertyOwner.getKey() == key) {
				return propertyOwner;
			}
		}

		return null;
	}
}
