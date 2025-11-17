<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad" prefix="tr"%>
<%@ taglib uri="http://myfaces.apache.org/trinidad/html" prefix="trh"%>
<%@ taglib uri="http://www.flexsecure.de/" prefix="fs"%>

<f:view locale="#{localeBean.locale}">

    <f:loadBundle basename="com.kobil.ssms.kernel.presentation.jsf.SSMSMessagesMgt" var="msgMgt" />

    <tr:document styleClass="modal_dialog">
        <center>
            <p class="conf_text">
                <tr:outputText
                        value="#{ssms_msg['view.certManagement.dialog.addOperator.header']}"
                        rendered="#{kernelTenantBean.editMode == false && kernelTenantBean.reNew == false}" />

                <tr:outputText
                        value="#{ssms_msg['view.certManagement.dialog.editOperator.header']}"
                        rendered="#{editOperatorBean.editMode == true && editOperatorBean.reNew == false}" />

                <tr:outputText
                        value="#{ssms_msg['view.certManagement.dialog.reNew.header']}"
                        rendered="#{editOperatorBean.reNew == true}" />
            </p>
            <tr:panelGroupLayout id="messages"
                                 binding="#{editOperatorBean.messageDisplay}"
                                 partialTriggers="doOk">
                <fs:severityMessageBox color="#cc0000" severity="error" />
                <div class="clear_both"></div>

                <fs:severityMessageBox color="#FF8000" severity="warn" />
                <div class="clear_both"></div>

                <fs:severityMessageBox color="#275296" severity="info" />
                <div class="clear_both"></div>
            </tr:panelGroupLayout>

            <tr:form id="editOperatorForm" partialTriggers="doOk">
                <table>
                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_name.text']}" />
                        </td>
                        <td colspan="2">
                            <tr:inputText maximumLength="64" id="userName"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.inputtext.field_name.description']}"
                                          value="#{kernelTenantBean.commonName}"
                                          disabled="#{editOperatorBean.editMode || editOperatorBean.reNew}"
                                          rendered="#{not editOperatorBean.editMode}" />
                            <tr:outputText id="userNameOutput"
                                           shortDesc="#{ssms_msg['view.certManagement.inputtext.field_name.description']}"
                                           value="#{kernelTenantBean.commonName}"
                                           rendered="#{editOperatorBean.editMode}" />
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_eMail.text']}" />
                        </td>
                        <td colspan="2">
                            <tr:inputText maximumLength="128" id="eMail"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.inputtext.field_eMail.description']}"
                                          value="#{kernelTenantBean.email}"
                                          disabled="#{kernelTenantBean.reNew}" />
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_role.text']}" />
                        </td>
                        <td colspan="2">
                            <tr:selectOneChoice simple="true" id="selectedRole"
                                                shortDesc="#{ssms_msg['view.certManagement.inputtext.field_role.description']}"
                                                value="#{editOperatorBean.selectedRoleId}"
                                                disabled="#{editOperatorBean.reNew}"
                                                styleClass="certSelect" >
                                <tr:forEach items="#{editOperatorBean.activeRoles}" var="role" >
                                    <f:selectItem itemLabel="#{msgMgt[role.role]}" itemValue="#{role.id}"  />
                                </tr:forEach>
                            </tr:selectOneChoice>
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_oldPassPhrase.text']}"
                                rendered="#{editOperatorBean.editMode}" />
                        </td>
                        <td colspan="2">
                            <tr:inputText maximumLength="256" id="passPhraseOld"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.inputtext.field_oldPassPhrase.description']}"
                                          value="#{editOperatorBean.oldPassPhrase}"
                                          secret="true"
                                          autoComplete="off"
                                          immediate="true"
                                          rendered="#{editOperatorBean.editMode}" />
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.dialog.lockOldCert.description']}"
                                rendered="#{editOperatorBean.reNew == true}"/>
                        </td>
                        <td colspan="2">
                            <tr:selectBooleanCheckbox
                                    id="lockOldCert"
                                    value="#{editOperatorBean.lockOldCert}"
                                    partialTriggers="doCreatePassPhrase"
                                    simple="true"
                                    autoSubmit="true"
                                    immediate="true"
                                    rendered="#{editOperatorBean.reNew == true}" />
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_passPhrase.text']}" />
                        </td>
                        <td>
                            <tr:inputText maximumLength="256" id="passPhrase"
                                          partialTriggers="doCreatePassPhrase showPassword"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.inputtext.field_passPhrase.description']}"
                                          value="#{editOperatorBean.passPhrase}"
                                          secret="#{not editOperatorBean.showClientPassword}"
                                          autoComplete="off"
                                          immediate="true" />
                        </td>
                        <td>
                            <tr:commandButton id="doCreatePassPhrase" styleClass="ks_button_large"
                                              text="#{ssms_msg['view.certManagement.button.createPassPhrase.text']}"
                                              shortDesc="#{ssms_msg['view.certManagement.button.createPassPhrase.description']}"
                                              action="#{editOperatorBean.action_createPassPhrase}"
                                              partialSubmit="true" >
                            </tr:commandButton>
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.inputtext.field_passPhraseConfirm.text']}" />
                        </td>
                        <td>
                            <tr:inputText maximumLength="256" id="passPhraseConfirmation"
                                          partialTriggers="doCreatePassPhrase passPhrase showPassword"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.inputtext.field_passPhraseConfirm.description']}"
                                          value="#{editOperatorBean.passPhraseConfirmation}"
                                          disabled="#{editOperatorBean.showClientPassword}"
                                          secret="#{not editOperatorBean.showClientPassword}"
                                          autoComplete="off"
                                          immediate="true" />
                        </td>
                        <td>
                            <tr:selectBooleanCheckbox
                                    id="showPassword"
                                    text="#{ssms_msg['view.certManagement.dialog.button.showPassword.text']}"
                                    value="#{editOperatorBean.showClientPassword}"
                                    partialTriggers="doCreatePassPhrase"
                                    simple="true"
                                    autoSubmit="true"
                                    immediate="true"/>
                        </td>
                    </tr>

                    <tr align="left">
                        <td><tr:outputLabel
                                value="#{ssms_msg['view.certManagement.dialog.caPassPhrase.text']}"
                                rendered="#{not editOperatorBean.editMode}" />
                        </td>
                        <td colspan="2">
                            <tr:inputText maximumLength="64" id="caPassPhrase"
                                          simple="true"
                                          shortDesc="#{ssms_msg['view.certManagement.dialog.caPassPhrase.description']}"
                                          value="#{editOperatorBean.caPassPhrase}"
                                          secret="true"
                                          autoComplete="off"
                                          immediate="true"
                                          rendered="#{not editOperatorBean.editMode}" />
                        </td>
                    </tr>

                    <tr align="center">
                        <td colspan="3" align="center"><tr:spacer height="10"></tr:spacer>
                            <tr:panelButtonBar>
                                <tr:commandButton id="doOk"
                                                  styleClass="ks_button_medium"
                                                  text="#{ssms_msg['dialog.confirmation.button.OK']}"
                                                  action="#{kernelTenantBean.action_createTenantSSLCertDialog}"
                                                  immediate="false">
                                </tr:commandButton>
                                <tr:commandButton id="doNo" styleClass="ks_button_medium"
                                                  text="#{ssms_msg['application.text.close']}"
                                                  action="#{editOperatorBean.action_cancel}"
                                                  immediate="true">
                                </tr:commandButton>
                            </tr:panelButtonBar>
                        </td>
                    </tr>

                </table>
            </tr:form>
        </center>
    </tr:document>
</f:view>
