package com.kobil.ssms.kernel.logic.logic.property;

/**
 * 
 * @author Felix Madlener / KOBIL Systems GmbH
 *
 */
public enum PropertyType {

	OCTETSTRING(0),
	INTEGER(1),
	BOOLEAN(2),
	UTF8STRING(3),
	DATE(4);

	int key;

	private PropertyType(int key) {
		this.key = key;
	}

	public int getKey() {
		return key;
	}

	public static PropertyType findPropertyType(int key) {

		for (PropertyType type : PropertyType.values()) {
			if (type.getKey() == key) {
				return type;
			}
		}

		return null;
	}

}
