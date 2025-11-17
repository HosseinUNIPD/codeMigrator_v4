<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr" uri="http://myfaces.apache.org/trinidad"%>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<f:view locale="#{localeBean.locale}">
	<div style="height:240px; width:690px; margin-top:0px; margin-left:0px; overflow:auto;">
	<tr:document styleClass="modal_dialog" onload="document.getElementById('doSearchAdvanced').focus();">
		<tr:form defaultCommand="doSearchAdvanced">
			<center>
				<tr:panelGroupLayout layout="vertical">
					<div align="left" class="float_left">
						<tr:selectOneRadio  layout="vertical"
							value="#{advancedSearchBean.logicalOperation}" showRequired="false">
							<f:selectItem itemValue="AND"
								itemLabel="#{ssms_msg['dialog.advancedSearch.radio.and']}" />
							<f:selectItem itemValue="OR"
								itemLabel="#{ssms_msg['dialog.advancedSearch.radio.or']}" />
						</tr:selectOneRadio>
					</div>
					<div align="right" style="padding-top:4px !important;">
						<tr:panelButtonBar>
							<tr:commandButton id="doSearchAdvanced" styleClass="ks_button_medium"
								text="#{ssms_msg['dialog.advancedSearch.search.text']}"
								action="#{advancedSearchBean.search}"
								shortDesc="#{ssms_msg['dialog.advancedSearch.search.description']}">
							</tr:commandButton>
							<tr:commandButton id="doCancel" styleClass="ks_button_medium" immediate="true"
								text="#{ssms_msg['dialog.advancedSearch.cancel.text']}"
								action="#{advancedSearchBean.cancel}"
								shortDesc="#{ssms_msg['dialog.advancedSearch.cancel.description']}">
							</tr:commandButton>
						</tr:panelButtonBar>
					</div>
					<div class="clear_both"></div>
					<tr:spacer height="5"></tr:spacer>

	                <tr:messages id="messages"/>

					<tr:table var="filter" horizontalGridVisible="false"
						binding="#{advancedSearchBean.filterTable}" verticalGridVisible="false"
						value="#{advancedSearchBean.filterRows}" width="100%">
						<tr:column styleClass="search_popup"
							headerText="#{ssms_msg['dialog.advancedSearch.table.columnName']}">

							<!-- This column contains the id of the filter related to this row -->
							<tr:inputHidden id="filterId"  value="#{filter.row}" />

							<!-- This column contains the list of all the available columns -->
							<tr:selectOneChoice id="selectColumn" value="#{filter.filter.columnInfoID}"
								valuePassThru="true" autoSubmit="true"
								valueChangeListener="#{filter.columnChanged}">						
                                <f:selectItems value="#{advancedSearchBean.columnNames}" />
							</tr:selectOneChoice>

						</tr:column>
						<tr:column  styleClass="search_popup"
							headerText="#{ssms_msg['dialog.advancedSearch.table.filterType']}">

							<!-- This column contains the filter types -->
							<tr:selectOneChoice
									value="#{filter.filter.condition}" valuePassThru="true"
									rendered="#{not (filter.renderedAs == 'PRESENT' or filter.renderedAs == 'BOOLEAN' or filter.renderedAs == 'INPUT_STRING_CHOICE' or filter.renderedAs == 'INPUT_HEXSTRING_TEXTFIELD')}">
								<f:selectItems value="#{advancedSearchBean.filterTypes}" />
							</tr:selectOneChoice>

							<!-- This column contains the filter types -->
							<tr:selectOneChoice
									value="#{filter.filter.condition}" valuePassThru="true"
									rendered="#{filter.renderedAs == 'PRESENT' or filter.renderedAs == 'BOOLEAN'}">
                                <f:selectItems value="#{advancedSearchBean.equalsFilter}" />
                            </tr:selectOneChoice>

							<!-- This column contains the filter types -->
							<tr:selectOneChoice
									value="#{filter.filter.condition}" valuePassThru="true"
									rendered="#{filter.renderedAs == 'INPUT_STRING_CHOICE' or filter.renderedAs == 'INPUT_HEXSTRING_TEXTFIELD'}">
                                <f:selectItems value="#{advancedSearchBean.equalsAndNotEqualsFilter}" />
                            </tr:selectOneChoice>

						</tr:column>
						<tr:column  styleClass="search_popup"
							headerText="#{ssms_msg['dialog.advancedSearch.table.value']}">

							<tr:inputText value="#{filter.filter.value}" 
										  shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.string']}" 
										  maximumLength="64" 
										  rendered="#{filter.renderedAs == 'INPUT_STRING_TEXTFIELD' or filter.renderedAs == 'INPUT_HEXSTRING_TEXTFIELD'}" />

							<tr:selectOneChoice value="#{filter.filter.item}" 
												shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.string']}"
												rendered="#{filter.renderedAs == 'INPUT_STRING_CHOICE'}">
								<f:selectItems value="#{filter.choices}"/>
							</tr:selectOneChoice>
							
							<tr:inputText value="#{filter.filter.value}" 
										  shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.numeric']}" 
										  maximumLength="64" 
										  rendered="#{filter.renderedAs == 'INPUT_INT_TEXTFIELD'}" />
										  
							<tr:selectOneChoice value="#{filter.filter.item}" 
												shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.numeric']}" 
												rendered="#{filter.renderedAs == 'INPUT_INT_CHOICE'}">
								<f:selectItems value="#{filter.choices}" />
							</tr:selectOneChoice>
							
							<tr:inputText value="#{filter.filter.value}" 
										  shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.date']}" 
										  maximumLength="64" 
										  rendered="#{filter.renderedAs == 'DATE'}" />
										  
							<tr:inputText value="#{filter.filter.value}" 
										  shortDesc="#{ssms_msg['dialog.advancedsearch.input.type.dateTime']}" 
										  maximumLength="64" 
										  rendered="#{filter.renderedAs == 'DATE_TIME'}" />

							<tr:selectBooleanCheckbox value="#{filter.filter.value}"
													  rendered="#{filter.renderedAs == 'BOOLEAN'}" 
													  text="#{ssms_msg['application.text.set']}"/>

                            <tr:selectBooleanCheckbox value="#{filter.filter.value}"
                                					  rendered="#{filter.renderedAs == 'PRESENT'}" 
                                					  text="#{ssms_msg['application.text.available']}"/>

						</tr:column>

						<tr:column styleClass="search_popup" >
							<tr:panelHorizontalLayout>
								<tr:commandLink id="doAddFilter" partialSubmit="true"
									actionListener="#{advancedSearchBean.addFilter}"
									shortDesc="#{ssms_msg['dialog.advancedSearch.table.addFilter.description']}">
									<tr:setActionListener from="#{filter}"
														  to="#{advancedSearchBean.currentFilter}" />
									<tr:image source="#{ssms_msg['search.icon.plus']}" styleClass="img_border"/>
								</tr:commandLink>
								<tr:commandLink id="doRemoveFilter"
									partialSubmit="true" actionListener="#{advancedSearchBean.removeFilter}"
									disabled="#{advancedSearchBean.removeDisabled}"
									shortDesc="#{ssms_msg['dialog.advancedSearch.table.removeFilter.description']}">
									<tr:setActionListener from="#{filter}"
														  to="#{advancedSearchBean.currentFilter}" />
									<tr:image source="#{ssms_msg['search.icon.minus']}" styleClass="img_border"/>
								</tr:commandLink>
							</tr:panelHorizontalLayout>
						</tr:column>
					</tr:table>
				</tr:panelGroupLayout>
			</center>
		</tr:form>
	</tr:document>
	</div>
	
	<script type="text/javascript">
		var nAgt = navigator.userAgent;
		
		if ((verOffset=nAgt.indexOf("MSIE"))!=-1) {
			document.body.scroll = "no"; // ie only
		} else {
			document.documentElement.style.overflow = 'hidden'; // firefox, chrome
		}
	</script>
</f:view>
