package com.kobil.ssms.kernel.logic.logic.licencing;

/**
 * Class has to be public for usage in backing beans
 * 
 * @author Christian Valentin
 * 
 */
public class RestrictionInfoObject {

	private String restrictionName;

	private String restrictionValue;

	RestrictionInfoObject(String restrictionName, String restrictionValue) {

		assert (restrictionName != null);
		assert (restrictionName.length() > 0);

		assert (restrictionValue != null);
		assert (restrictionValue.length() > 0);

		this.restrictionName = restrictionName;
		this.restrictionValue = restrictionValue;
	}

	public String getRestrictionName() {
		return restrictionName;
	}

	public String getRestrictionValue() {
		return restrictionValue;
	}

}
