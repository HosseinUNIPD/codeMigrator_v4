<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:subview id="rowsPerPage">

	<table>
		<tr>
			<td><tr:commandLink id="rpp25" text="25" action="#{userSession.setRowsPerPage25}" styleClass="#{(userSession.rowsPerPage == 25 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
			<td><tr:commandLink id="rpp50" text="50" action="#{userSession.setRowsPerPage50}" styleClass="#{(userSession.rowsPerPage == 50 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
			<td><tr:commandLink id="rpp100" text="100" action="#{userSession.setRowsPerPage100}" styleClass="#{(userSession.rowsPerPage == 100 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
			<td><tr:commandLink id="rpp250" text="250" action="#{userSession.setRowsPerPage250}" styleClass="#{(userSession.rowsPerPage == 250 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
			<td><tr:commandLink id="rpp500" text="500" action="#{userSession.setRowsPerPage500}" styleClass="#{(userSession.rowsPerPage == 500 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
		</tr>
	</table>


</f:subview>