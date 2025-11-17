package com.kobil.ssms.kernel.logic.logic.group;

import java.io.Serializable;

public class GroupImportStatus implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6671993404965413788L;

	public enum Status {
		START, ANALYSING_ASSIGN, ANALYSING_REMOVE, ANALYSIS_DONE, ASSIGNING, ASSIGNING_DONE, FAILED
	}
	
	Status status;
	int currentValue;
	int maxValue;
	String targetGroup;
	
	String error;
	
	ImportGroupResult importGroupResult;
	
	public GroupImportStatus(Status status, int currentValue, int maxValue, String targetGroup) {
		super();
		this.status = status;
		this.currentValue = currentValue;
		this.maxValue = maxValue;
		this.targetGroup = targetGroup;
	}
	
	public GroupImportStatus(Status status, int currentValue, int maxValue, String targetGroup, ImportGroupResult importGroupResult) {
		super();
		this.status = status;
		this.currentValue = currentValue;
		this.maxValue = maxValue;
		this.targetGroup = targetGroup;
		this.importGroupResult = importGroupResult;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public int getCurrentValue() {
		return currentValue;
	}

	public void setCurrentValue(int currentValue) {
		this.currentValue = currentValue;
	}

	public int getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(int maxValue) {
		this.maxValue = maxValue;
	}

	public String getTargetGroup() {
		return targetGroup;
	}

	public void setTargetGroup(String targetGroup) {
		this.targetGroup = targetGroup;
	}

	public ImportGroupResult getImportGroupResult() {
		return importGroupResult;
	}

	public void setImportGroupResult(ImportGroupResult importGroupResult) {
		this.importGroupResult = importGroupResult;
	}
	
	public void updateStatus(Status status, int currentValue) {
		this.status = status;
		this.currentValue = currentValue;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}
}
