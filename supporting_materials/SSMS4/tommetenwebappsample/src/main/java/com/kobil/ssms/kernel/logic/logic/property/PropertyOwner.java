package com.kobil.ssms.kernel.logic.logic.property;

/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
public enum PropertyOwner {

	OWNER_DEVICE(0),
	OWNER_USER(1),
	OWNER_GROUP(2);

	int key;

	private PropertyOwner(int key) {
		this.key = key;
	}

	public int getKey() {
		return key;
	}

	public static PropertyOwner findPropertyOwner(int key) {

		for (PropertyOwner propertyOwner : PropertyOwner.values()) {
			if (propertyOwner.getKey() == key) {
				return propertyOwner;
			}
		}

		return null;
	}

}
