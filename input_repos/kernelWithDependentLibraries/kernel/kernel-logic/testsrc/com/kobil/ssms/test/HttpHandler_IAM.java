package com.kobil.ssms.test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

@SuppressWarnings("restriction")
public class HttpHandler_IAM implements HttpHandler {
	private boolean responseIsOnHold = false;

	private int statusCode = 200;
	private String response = null;
	private HttpExchange heReceived;

	public HttpHandler_IAM() {
		super();
	}

	@Override
	public void handle(HttpExchange he) throws IOException {
		this.heReceived = he;
		
		while (responseIsOnHold) {
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

		he.getResponseHeaders().set("Content-Type", "application/json"); // nimbusds requires, that this header is set.
		he.sendResponseHeaders(statusCode, response.length());
		OutputStream os = he.getResponseBody();
		os.write(response.getBytes(StandardCharsets.UTF_8));
		os.close();
	}

	public HttpExchange getHeReceived() {
		return heReceived;
	}

	public void setResponse(String response) {
		this.response = response;
	}

	public void setResponseIsOnHold(boolean responseIsOnHold) {
		this.responseIsOnHold = responseIsOnHold;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}
}
