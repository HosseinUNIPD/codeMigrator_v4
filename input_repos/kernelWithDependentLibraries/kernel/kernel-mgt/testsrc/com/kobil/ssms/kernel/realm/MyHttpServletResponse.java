package com.kobil.ssms.kernel.realm;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Locale;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

public class MyHttpServletResponse implements HttpServletResponse {
	
	private String redirectUrl;

	private PrintWriter printWriter;

	private String contentType;

	private int statusCode;

	private String message;

	private ByteArrayOutputStream baos;

	public ByteArrayOutputStream getBaos() {
		return baos;
	}

	public void setBaos(ByteArrayOutputStream baos) {
		this.baos = baos;
	}

	public void setPrintWriter(PrintWriter printWriter) {
		this.printWriter = printWriter;
	}

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public String getMessage() {
		return message;
	}

	@Override
	public void flushBuffer() throws IOException {
	}

	@Override
	public int getBufferSize() {
		return 0;
	}

	@Override
	public String getCharacterEncoding() {
		return null;
	}

	@Override
	public String getContentType() {
		return contentType;
	}

	@Override
	public Locale getLocale() {
		return null;
	}

	@Override
	public ServletOutputStream getOutputStream() throws IOException {
		return null;
	}

	@Override
	public PrintWriter getWriter() throws IOException {
		return printWriter;
	}

	@Override
	public boolean isCommitted() {
		return false;
	}

	@Override
	public void reset() {
	}

	@Override
	public void resetBuffer() {
	}

	@Override
	public void setBufferSize(int paramInt) {
	}

	@Override
	public void setCharacterEncoding(String paramString) {
	}

	@Override
	public void setContentLength(int paramInt) {
	}

	@Override
	public void setContentType(String contentType) {
		this.contentType = contentType;		
	}

	@Override
	public void setLocale(Locale paramLocale) {
	}

	@Override
	public void addCookie(Cookie paramCookie) {
	}

	@Override
	public void addDateHeader(String paramString, long paramLong) {
	}

	@Override
	public void addHeader(String paramString1, String paramString2) {
	}

	@Override
	public void addIntHeader(String paramString, int paramInt) {
	}

	@Override
	public boolean containsHeader(String paramString) {
		return false;
	}

	@Override
	public String encodeRedirectURL(String paramString) {
		return null;
	}

	@Override
	public String encodeRedirectUrl(String paramString) {
		return null;
	}

	@Override
	public String encodeURL(String paramString) {
		return null;
	}

	@Override
	public String encodeUrl(String paramString) {
		return null;
	}

	@Override
	public String getHeader(String paramString) {
		return null;
	}

	@Override
	public Collection<String> getHeaderNames() {
		return null;
	}

	@Override
	public Collection<String> getHeaders(String paramString) {
		return null;
	}

	@Override
	public int getStatus() {
		return statusCode;
	}

	@Override
	public void sendError(int statusCode) throws IOException {
		this.statusCode = statusCode;
	}

	@Override
	public void sendError(int statusCode, String message) throws IOException {
		this.statusCode = statusCode;
		this.message = message;
	}

	@Override
	public void sendRedirect(String redirectUrl) throws IOException {
		this.redirectUrl = redirectUrl;
		this.statusCode = 302;
	}

	@Override
	public void setDateHeader(String paramString, long paramLong) {
	}

	@Override
	public void setHeader(String paramString1, String paramString2) {
	}

	@Override
	public void setIntHeader(String paramString, int paramInt) {
	}

	@Override
	public void setStatus(int statusCode) {
		this.statusCode = statusCode;
	}

	@Override
	public void setStatus(int paramInt, String paramString) {
	}

	@Override
	public void setContentLengthLong(long len) {
	}

}
