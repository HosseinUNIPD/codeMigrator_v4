package com.kobil.ssms.kernel.realm;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

public class MyFilterChain implements FilterChain {

	private boolean doFilterWasCalled;

	private boolean doThrowException;

	@Override
	public void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException {
		if (doThrowException == true) {
			throw new IOException("TEST");
		}

		doFilterWasCalled = true;
		((HttpServletResponse)response).setStatus(200);
	}

	public boolean doFilterWasCalled() {
		return doFilterWasCalled;
	}

	public void setDoThrowException(boolean doThrowException) {
		this.doThrowException = doThrowException;
	}

	public void resetFilterWasCalled() {
		doFilterWasCalled = false;
	}
}
