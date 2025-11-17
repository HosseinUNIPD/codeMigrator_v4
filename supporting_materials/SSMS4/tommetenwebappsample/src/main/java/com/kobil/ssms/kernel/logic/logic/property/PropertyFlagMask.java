package com.kobil.ssms.kernel.logic.logic.property;


/**
 * Enumerate masks for resolving properties.
 * 
 * @author Joachim Frank
 */
public enum PropertyFlagMask {
	CONFIDENTIAL(PropertyFlags.CONFIDENTIAL.key),
	APP_PORTAL_ACCESS(0xC0),
	CACHE_POLICY_CACHE(0x300);

	int key;

	private PropertyFlagMask(int key) {
		this.key = key;
	}

	public int getKey() {
		return key;
	}

	public static PropertyFlagMask findPropertyMask(int key) {
		for (PropertyFlagMask propertyMask : PropertyFlagMask.values()) {
			if (propertyMask.getKey() == key) {
				return propertyMask;
			}
		}
		return null;
	}
}
