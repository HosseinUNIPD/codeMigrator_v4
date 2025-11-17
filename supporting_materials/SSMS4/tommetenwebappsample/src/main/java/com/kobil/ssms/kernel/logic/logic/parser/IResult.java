package com.kobil.ssms.kernel.logic.logic.parser;

public interface IResult<Identifier, OperationResult> {

	public abstract boolean isSuccess();

	public abstract OperationResult getOpResult();

	public abstract Identifier getIdentifier();

	public abstract int getLineNumber();

	public abstract void setLineNumber(int lineNumber);

	public abstract String getCsvContent();
	
	public abstract String getFormattedCsvContent();

	public abstract void setCsvContent(String csvContent);

}