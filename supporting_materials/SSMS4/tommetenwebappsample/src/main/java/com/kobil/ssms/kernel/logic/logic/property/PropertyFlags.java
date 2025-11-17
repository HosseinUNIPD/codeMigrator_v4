package com.kobil.ssms.kernel.logic.logic.property;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Enumerate all flags for SSM properties.
 * 
 * @author Felix Madlener / KOBIL Systems GmbH
 */
public enum PropertyFlags {
	NONE(0x00),
	/** If set, a value to be saved in the database will be saved encrypted. */
	VALUE_ENCRYPTED(0x02),
	/** Do never display this entry in the SSMS GUI. */
	CONFIDENTIAL(0x04),
	/** The value of this property must be unique to all devices belonging to same user. */
	UNIQUE_TO_USER(0x08),
	/** If this bit is set it is not allowed to remove or update this property from client or SOAP. Only SSMS is allowed to remove or update this property. */
	READ_ONLY(0x20),

	/** SOAP, SSMS, SDK and App are allowed to access this property */
	ACCESS_ALL(0x00),
	/** only SSMS, SDK and App are allowed to access this property */
	ACCESS_NO_PORTAL(0x40),
	/** only SOAP, SSMS and SDK are allowed to access this property */
	ACCESS_NO_APP(0x80),
	/** only SSMS and SDK are allowed to access this property */
	ACCESS_SSMS_SDK(0xC0),

	/** The CACHE_POLICY determines whether a property is propagated to the app by SSMS. SDK cannot take an active role on this flag.
	 * <br>SDK stores this property locally and never sends it to SSMS.
	 */
	SDK_CACHE_ONLY(0x100),
	/** The CACHE_POLICY determines whether a property is propagated to the app by SSMS. SDK cannot take an active role on this flag.
	 * <br>SDK keeps a local copy AND propagates the property to SSMS.
	 */
	SYNCHRONIZE_FROM_SDK(0x0200),
	/** The CACHE_POLICY determines whether a property is propagated to the app by SSMS. SDK cannot take an active role on this flag.
	 * <br>SSMS will propagate this property to the SDK.
	 */
	SYNCHRONIZE_FROM_SSMS(0x300),

	// this is the mask -> should reside elsewhere
	CACHE_POLICY_CACHE(0x300),

	IN_KEYSTORAGE(0x0400)
	;
	
	int key;

	private PropertyFlags(int key) {
		this.key = key;
	}

	public int getKey() {
		return key;
	}

	public static PropertyFlags findPropertyFlags(int key) {

		for (PropertyFlags propertyFlags : PropertyFlags.values()) {
			if (propertyFlags.getKey() == key) {
				return propertyFlags;
			}
		}

		return null;
	}

	public enum PropertyFlagValues {
		/** NO_CACHING. The Property will not be stored in the APP. */
		NONE(0x000, PropertyFlags.CACHE_POLICY_CACHE),
		/** 0x0100 -> SDK_CACHE_ONLY. SDK stores this property locally and never sends it to SSMS. Portal is not allowed to set this. */
		SDK_CACHE_ONLY(0x0100, PropertyFlags.CACHE_POLICY_CACHE),
		/** SYNCHRONIZE_FROM_SDK. SDK keeps a local copy AND propagates the property to SSMS. Portal is not allowed to set this.*/
		SYNCHRONIZE_FROM_SDK(0x0200, PropertyFlags.CACHE_POLICY_CACHE),
		/** 0x0300 -> SYNCHRONIZE_FROM_SSMS. SSMS will propagate this property to the SDK. Portal is not allowed to set this.*/
		SYNCHRONIZE_FROM_SSMS(0x0300, PropertyFlags.CACHE_POLICY_CACHE);

		private static Map<PropertyFlags, List<PropertyFlagValues>> flagAndValues = new HashMap<PropertyFlags, List<PropertyFlagValues>>();
		static {
			for (PropertyFlagValues value : PropertyFlagValues.values()) {
				if (flagAndValues.get(value.relatedPropertyFlag) == null) {
					flagAndValues.put(value.relatedPropertyFlag, new ArrayList<PropertyFlags.PropertyFlagValues>());
				}
				flagAndValues.get(value.relatedPropertyFlag).add(value);
			}
		}
		private int key;
		private PropertyFlags relatedPropertyFlag;

		/**
		 * 
		 * @param key
		 * @param flag one or more {@link PropertyFlags} to which this {@link PropertyFlagValues} is related to.
		 */
		private PropertyFlagValues(int key, PropertyFlags flag) {
			this.key = key;
			this.relatedPropertyFlag = flag;
		}

		public int getKey() {
			return key;
		}

		public static boolean isValueRelatedToFlag(PropertyFlags flag, PropertyFlagValues value) {
			return value.relatedPropertyFlag == flag;
		}

		public static List<PropertyFlagValues> getValuesForPropertyFlag(PropertyFlags flag) {
			return flagAndValues.get(flag);
		}

		public static PropertyFlagValues findPropertyFlags(int key) {

			for (PropertyFlagValues propertyFlagValue : PropertyFlagValues.values()) {
				if (propertyFlagValue.getKey() == key) {
					return propertyFlagValue;
				}
			}
			return null;
		}
	}
}
