package com.kobil.ssms.kernel.presentation.b2b;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

public class MockFilterChain implements FilterChain {
	
	boolean redirected = false;

	@Override
	public void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException {
		redirected = true;

		HttpServletResponse res = (HttpServletResponse) response;
		res.setStatus(HttpServletResponse.SC_OK);
	}

	public boolean isRedirected() {
		return redirected;
	}
	
}
