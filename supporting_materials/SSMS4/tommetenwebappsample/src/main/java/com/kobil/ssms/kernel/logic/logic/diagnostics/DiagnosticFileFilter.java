package com.kobil.ssms.kernel.logic.logic.diagnostics;

import java.io.File;
import java.io.FilenameFilter;

/**
 * File filter, used for getting filtered files from a directory. 
 * 
 * @author Roman Trenda
 *
 */
public class DiagnosticFileFilter implements FilenameFilter {
	private String filter;
	
	/**
	 * @param filter	The string that has to be a part of the file(s) that shall be filtered by this filter. 
	 */
	public DiagnosticFileFilter(String filter) {
		this.filter = filter;
	}

	public boolean accept(File dir, String name) {
		return (name.contains(filter));
	}
}
