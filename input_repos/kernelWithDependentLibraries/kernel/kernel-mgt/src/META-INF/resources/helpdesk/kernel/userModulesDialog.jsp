<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f"   uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h"   uri="http://java.sun.com/jsf/html"%>
<%@ taglib prefix="tr"  uri="http://myfaces.apache.org/trinidad" %>
<%@ taglib prefix="trh" uri="http://myfaces.apache.org/trinidad/html"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core"%>

<!-- This is the confirmation dialog. To use with the dialog framework from Trinidad -->
<f:view locale="#{localeBean.locale}">
	<tr:document styleClass="modal_dialog">
		<tr:form usesUpload="true">
			<div>	
				<div class="profile_detail_head">
					<h:outputFormat
						value="#{ssms_msg['view.userModules.detail.title']}">
					</h:outputFormat>
				</div>	
				<div class="cert_detail">
				<table cellpadding="0" cellspacing="0" border="0" class="cert_detail_table" width="98%" align="center">
					<tr>
						<td style="width:20% !important;">
							<tr:outputText value="#{ssms_msg['view.userModules.user.text']}"/>
						</td>
						<td>
							<tr:outputText value="#{kernelUserBean.selectedUserID}"/>
						</td>
					</tr>		
					<tr>
						<td style="width:20% !important;">
							<tr:outputText value="#{ssms_msg['view.userModules.module.text']}"/>
						</td>
						<td>
							<tr:outputText value="#{kernelUserBean.userModules}"/>
						</td>
					</tr>
		        </table>
		        <div class="clear_both_ext"></div>
		        </div>
				<div align="center">
					<br />
					<tr:commandButton styleClass="ks_button_medium"
						text="#{ssms_msg['application.text.close']}"
						action="#{kernelUserBean.closeDetail}" useWindow="true">
					</tr:commandButton>
				</div> 
			</div>
		</tr:form>
	</tr:document>
</f:view>