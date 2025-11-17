<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
</head>
<body>
<%@ page import="java.util.*" import="java.io.*"%>
<%
	String queryString = request.getQueryString();
	String redirectURL = null;
	if (queryString == null || queryString.isEmpty()) {
		redirectURL = application.getContextPath() + "/faces/helpdesk/index.jsp";
	} else {
		redirectURL = application.getContextPath() + "/faces/helpdesk/index.jsp?"+queryString;
	}
	response.sendRedirect(redirectURL);
%>
</body>
</html>