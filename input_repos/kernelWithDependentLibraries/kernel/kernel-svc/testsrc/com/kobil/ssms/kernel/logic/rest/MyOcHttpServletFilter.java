package com.kobil.ssms.kernel.logic.rest;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

import io.opencensus.contrib.http.servlet.OcHttpServletFilter;

public class MyOcHttpServletFilter extends OcHttpServletFilter {
	private boolean doFilterWasCalled = false;

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		doFilterWasCalled = true;
		HttpServletResponse httpServletResponse = (HttpServletResponse) response;
		httpServletResponse.setStatus(HttpServletResponse.SC_OK);
	}

	public boolean isDoFilterWasCalled() {
		return doFilterWasCalled;
	}

	public void reset() {
		doFilterWasCalled = false;
	}
}
