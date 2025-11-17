package com.kobil.ssms.kernel.logic.diagnostics;

public class DiagnosticsEvent {

	public static enum DiagnosticsEventType {
		UNKNOWN,
		PROGRESS_CHANGED,
		NODE_CHANGED,
		DIAGNOSTICS_CREATION_STARTED,
		ZIPPING_RESULT,
		DIAGNOSTICS_CREATION_FINISHED
	}
	
	private DiagnosticsEventType diagnosticsEventType;
	private int progressMin;
	private int progressMax;
	private int progressValue;
	private String currentNode = "";
	
	/**
	 * @param progressValues
	 */
	public DiagnosticsEvent(DiagnosticsEventType diagnosticsEventType) {
		super();
		this.setDiagnosticsEventType(diagnosticsEventType);
	}
	
	/**
	 * @param progressValues
	 */
	public DiagnosticsEvent(DiagnosticsEventType diagnosticsEventType, String currentNode) {
		super();
		this.setDiagnosticsEventType(diagnosticsEventType);
		this.currentNode = currentNode;
	}

	/**
	 * @param progressValues
	 */
	public DiagnosticsEvent(DiagnosticsEventType diagnosticsEventType, int progressValue) {
		super();
		this.setDiagnosticsEventType(diagnosticsEventType);
		this.progressValue = progressValue;
	}

	/**
	 * @param diagnosticsEventType
	 * @param progressMin
	 * @param progressMax
	 */
	public DiagnosticsEvent(DiagnosticsEventType diagnosticsEventType, int progressMin, int progressMax) {
		super();
		this.setDiagnosticsEventType(diagnosticsEventType);
		this.progressMin = progressMin;
		this.progressMax = progressMax;
	}
	
	/**
	 * @return the progressMin
	 */
	public int getProgressMin() {
		return progressMin;
	}
	
	/**
	 * @param progressMin the progressMin to set
	 */
	public void setProgressMin(int progressMin) {
		this.progressMin = progressMin;
	}
	
	/**
	 * @return the progressMax
	 */
	public int getProgressMax() {
		return progressMax;
	}
	
	/**
	 * @param progressMax the progressMax to set
	 */
	public void setProgressMax(int progressMax) {
		this.progressMax = progressMax;
	}
	
	/**
	 * @return the progressValue
	 */
	public int getProgressValue() {
		return progressValue;
	}
	
	/**
	 * @param progressValue the progressValue to set
	 */
	public void setProgressValue(int progressValue) {
		this.progressValue = progressValue;
	}

	/**
	 * @return the diagnosticsEventType
	 */
	public DiagnosticsEventType getDiagnosticsEventType() {
		return diagnosticsEventType;
	}

	/**
	 * @param diagnosticsEventType the diagnosticsEventType to set
	 */
	public void setDiagnosticsEventType(DiagnosticsEventType diagnosticsEventType) {
		this.diagnosticsEventType = diagnosticsEventType;
	}

	/**
	 * @return the currentNode
	 */
	public String getCurrentNode() {
		return currentNode;
	}

	/**
	 * @param currentNode the currentNode to set
	 */
	public void setCurrentNode(String currentNode) {
		this.currentNode = currentNode;
	}
}
