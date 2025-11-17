package com.kobil.ssms.kernel.logic.rest;

import java.io.OutputStream;
import java.io.PrintWriter;

public class MyPrintWriter extends PrintWriter {
	private String format;
	private Object o1;

	public MyPrintWriter(OutputStream out) {
		super(out);
	}

    public PrintWriter printf(String format, Object ... args) {
    	this.format = format;
    	o1 = args[0];
        return null;
    }

	public String getFormat() {
		return format;
	}

	public Object getO1() {
		return o1;
	}
}
