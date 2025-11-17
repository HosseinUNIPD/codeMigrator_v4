<%@ page import="java.util.List" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core" %>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html" %>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs" %>
<%@ taglib prefix="t" uri="http://java.sun.com/jsp/jstl/core" %>

<f:subview id="rowsPerPage">
    <table>
        <tr>
            <td><tr:commandLink id="rpp25" text="25" onclick="showLoadingScreen(this)" action="#{pagerBean.changeRowsPerPage(25)}" styleClass="#{(userSession.rowsPerPage == 25 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
            <td><tr:commandLink id="rpp50" text="50" onclick="showLoadingScreen(this)" action="#{pagerBean.changeRowsPerPage(50)}" styleClass="#{(userSession.rowsPerPage == 50 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
            <td><tr:commandLink id="rpp100" text="100" onclick="showLoadingScreen(this)" action="#{pagerBean.changeRowsPerPage(100)}" styleClass="#{(userSession.rowsPerPage == 100 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
            <td><tr:commandLink id="rpp250" text="250" onclick="showLoadingScreen(this)" action="#{pagerBean.changeRowsPerPage(250)}" styleClass="#{(userSession.rowsPerPage == 250 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
            <td><tr:commandLink id="rpp500" text="500" onclick="showLoadingScreen(this)" action="#{pagerBean.changeRowsPerPage(500)}" styleClass="#{(userSession.rowsPerPage == 500 ? 'selected-rows-per-page-limit' : '')}" />&nbsp;</td>
        </tr>
    </table>
</f:subview>

<f:subview id="subviewPager">
    <style type="text/css">
        <%@ include file="../../style/pager.css" %>
    </style>

    <div class="pager_wrapper">
        <nav>
            <ul class="pager">
                <tr:panelGroupLayout rendered="#{pagerBean.currentPageNumber > 1}">
                    <li class="pager_item pager_item--prev">
                        <tr:commandLink styleClass="pager_link"
                                        action="#{pagerBean.showPreviousPage()}"
                                        immediate="true"
                                        onclick="showLoadingScreen(this)">
                            <svg xmlns="http://www.w3.org/2000/svg">
                                <g fill="none">
                                    <path fill="#33313C" d="M7.41 1.41L6 0 0 6l6 6 1.41-1.41L2.83 6z"></path>
                                </g>
                            </svg>
                        </tr:commandLink>
                    </li>
                </tr:panelGroupLayout>

                <tr:panelGroupLayout rendered="#{pagerBean.currentPageNumber == 1}">
                    <li class="pager_item pager_item--prev" >
                        <span class="pager_link"></span>
                    </li>
                </tr:panelGroupLayout>

                <tr:panelGroupLayout rendered="#{pagerBean.currentPageNumber > pagerBean.pagerSize}">
                    <li class="pager_item">
                        <tr:commandLink styleClass="pager_link"
                                        text="..."
                                        action="#{pagerBean.showPreviousGroup()}"
                                        immediate="true"
                                        onclick="showLoadingScreen(this)">
                        </tr:commandLink>
                    </li>
                </tr:panelGroupLayout>

                <tr:iterator value="#{pagerBean.data}" var="pageItem" rendered="#{not empty pagerBean.data}">
                    <li class="pager_item">
                        <tr:commandLink styleClass="#{(pageItem.selected ? 'pager_link_selected' : 'pager_link') }"
                                        text="#{pageItem.pageNumber}"
                                        action="#{pagerBean.setActivePage(pageItem.pageNumber)}"
                                        immediate="true"
                                        disabled="#{pageItem.pageNumber == pagerBean.currentPageNumber}"
                                        onclick="showLoadingScreen(this)">
                        </tr:commandLink>
                    </li>
                    <tr:outputText value="#{filter.pageNumber}" styleClass="filter_output_value"/>
                </tr:iterator>

                <tr:panelGroupLayout rendered="#{pagerBean.actionNextGroupEnabled}">
                    <li class="pager_item">
                        <tr:commandLink styleClass="pager_link"
                                        text="..."
                                        action="#{pagerBean.showNextGroup()}"
                                        immediate="true"
                                        onclick="showLoadingScreen(this)">
                        </tr:commandLink>
                    </li>
                </tr:panelGroupLayout>

                <tr:panelGroupLayout rendered="#{pagerBean.actionNextEnabled}">
                    <li class="pager_item pager_item--next">
                        <tr:commandLink styleClass="pager_link"
                                        action="#{pagerBean.showNextPage()}"
                                        immediate="true"
                                        onclick="showLoadingScreen(this)">
                            <svg xmlns="http://www.w3.org/2000/svg">
                                <g fill="none">
                                    <path fill="#33313C" d="M7.41 1.41L6 0 0 6l6 6 1.41-1.41L2.83 6z"></path>
                                </g>
                            </svg>
                        </tr:commandLink>
                    </li>
                </tr:panelGroupLayout>
            </ul>
        </nav>
    </div>

    <jsp:include page="../loader.jsp" />

</f:subview>
