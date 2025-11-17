package com.kobil.ssms.kernel.logic.logic.parser;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ImportStatistic<Identifier, OperationResult> implements Serializable {

	private static final long serialVersionUID = 1L;

	protected String header;
	protected List<IResult<Identifier, OperationResult>> succesfullImported = new ArrayList<IResult<Identifier,OperationResult>>();
	protected List<IResult<Identifier, OperationResult>> failedImported = new ArrayList<IResult<Identifier,OperationResult>>();

	public int getNumberOfSuccesfullImports() {
		return succesfullImported.size();
	}

	public int getNumberOfFailedImports() {
		return failedImported.size();
	}

	public List<IResult<Identifier, OperationResult>> getSuccesfullImported() {
		return succesfullImported;
	}

	public List<IResult<Identifier, OperationResult>> getFailedImported() {
		return failedImported;
	}

	public void addResult(IResult<Identifier, OperationResult> result) {
		
		if (result.isSuccess()) {
			this.succesfullImported.add(result);
		} else {
			this.failedImported.add(result);
		}
	}

	public boolean containsErrors() {
		return !this.failedImported.isEmpty();
	}

	public int getNumberOfTotalRecords() {
		return getNumberOfSuccesfullImports() + getNumberOfFailedImports();
	}

	public String getHeader() {
		return header;
	}

	public void setHeader(String header) {
		this.header = header;
	}
}
