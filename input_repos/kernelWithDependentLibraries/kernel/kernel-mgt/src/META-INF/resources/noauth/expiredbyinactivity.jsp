<%@ page import="java.security.cert.X509Certificate" %>
<%@ page import="com.kobil.ssms.kernel.logic.util.ConnectionUtils" %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
</head>
<body>
<%
	X509Certificate userCertificate = ConnectionUtils.extractUserCert(request);
	String cipherSuite = (String) request.getAttribute("javax.servlet.request.cipher_suite");
	if (cipherSuite != null) {
		X509Certificate[] certChain = (X509Certificate[]) request
				.getAttribute("javax.servlet.request.X509Certificate");
		if (certChain != null && certChain.length > 0) {
			userCertificate = certChain[0];
		}
	}

	String redirectURL = (String)request.getAttribute("redirectURL");

	if (redirectURL != null) {
		int index = request.getRequestURL().indexOf("/noauth");
		String requestUrl = request.getRequestURL().substring(0, index).replaceAll("/", "%2F").replaceAll(":", "%3A");
		String logoutRedirectParameterName = (String)request.getAttribute("logoutRedirectParameterName");
		redirectURL = redirectURL + "?" + logoutRedirectParameterName + "=" + requestUrl + "%2Fnoauth%2Fexpired.html";

		String ks_tenantId = (String)request.getAttribute("ks_tenantId");
		if (ks_tenantId != null) {
			redirectURL = redirectURL + "%3Fks_tenantId%3D" + ks_tenantId;
		}
	}else {
		redirectURL = application.getContextPath() + "/noauth/expired.html";
	}
	response.sendRedirect(redirectURL);
%>
</body>
</html>