package com.kobil.ssms.kernel.logic.logic.licencing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 
 * @author Christian Valentin
 *
 */

public class LicenceDifference {

	/**
	 * 
	 * @author Christian Valentin
	 *
	 */
	static enum Grade {
		UPGRADE, DOWNGRADE, MIXED
	}

	private String name;
	
	private Grade changeGrade;
	
	private List<LicenceDifference> children = new ArrayList<LicenceDifference>();
	
	private String oldValue;

	private String newValue;
	
	LicenceDifference(String name) {
		this.name = name;
	}
	
	public String getName() {
		return this.name;
	}
	
	public List<LicenceDifference> getChildren() {
		return this.children;
	}
	
	public void setChangeGrade(Grade changeGrade) {
		this.changeGrade = changeGrade;
	}
	
	public Grade getChangeGrade() {
		return this.changeGrade;
	}

	public String getChangeGradeResKey() {
		switch (changeGrade) {
		case DOWNGRADE:
			return "view.licenceConfirmationManagement.table.grade.down";
		case UPGRADE:
			return "view.licenceConfirmationManagement.table.grade.up";
		case MIXED:
		default:
			return "view.licenceConfirmationManagement.table.grade.mixed";
		}
	}
	
	public boolean getParent() {
		return this.children.size() > 0;
	}
	
	public String getOldValue() {
		return oldValue;
	}

	public void setOldValue(String oldValue) {
		this.oldValue = oldValue;
	}

	public String getNewValue() {
		return newValue;
	}

	public void setNewValue(String newValue) {
		this.newValue = newValue;
	}
	
	void addDifferenceObject(LicenceDifference difference) {
		this.children.add(difference);
	}

	void addDifferenceObjects(
			Collection<LicenceDifference> differenceCollection) {
		this.children.addAll(differenceCollection);
	}

}
