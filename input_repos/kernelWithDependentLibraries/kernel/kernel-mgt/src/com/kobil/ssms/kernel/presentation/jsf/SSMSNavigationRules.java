package com.kobil.ssms.kernel.presentation.jsf;

import com.kobil.ssms.kernel.logic.navigation.AbstractNavigationBean;

/**
 * Navigation rules matching to the faces-config.xml
 *
 * @author Simon Kulessa
 */
public enum SSMSNavigationRules {

	MENULINK(AbstractNavigationBean.LINK_RELOAD),
	UNCHECKED_EXCEPTION_NAVIGATION("uncheckedExceptionNavigation"),

	DIALOG_VIEW_CERTIFICATES("dialog:viewCertificates"),
	DIALOG_CONFIRMATION("dialog:confirmation"),
	DIALOG_DATECHOOSER("dialog:dateChooser"),
	DIALOG_WARNING("dialog:warning"),
	DIALOG_ADVANCED_SEARCH("dialog:advancedSearch"),
	DIALOG_CERTDETAIL("dialog:certDetail"),
	DIALOG_CAPWD("dialog:caPwd"),	
	DIALOG_LICENCE_CONFIRMATION("dialog:licenceConfirmationBean"),
	DIALOG_DB_TEXT_ADD_LANGUAGE("dialog:dbTextAddLanguageDialog"),
	DIALOG_DB_TEXT_DELETE_LANGUAGE("dialog:dbTextDeleteLanguageDialog"),
	DIALOG_DB_TEXT_ADD_KEY("dialog:dbTextAddKeyDialog"),
	DIALOG_DB_TEXT_DELETE_KEY("dialog:dbTextDeleteKeyDialog"),
	DIALOG_EDIT_OPERATOR("dialog:editOperatorDialog"),
	DIALOG_EDIT_ROLES("dialog:editRolesDialog"),
	DIALOG_CHANGE_SSMS_CA_PASSWORD("dialog:changeSsmsCaPasswordDialog"),
	DIALOG_ROLE_ACCESS_AUTHORIZATION("dialog:roleAccessAuthorization"),
	DIALOG_USER("dialog:userDialog"),
	DIALOG_TENANT("dialog:tenantDialog"),
	DIALOG_PROCESS_REQUEST("dialog:processRequestDialog"),
	DIALOG_REJECT_REQUEST("dialog:rejectRequestDialog"),
	DIALOG_INFO_REQUEST("dialog:infoRequestDialog"),
	DIALOG_CONFIRMATION_USER_DELETION("dialog:userDeletionConfirmation"),
	DIALOG_CONFIRMATION_TENANT_DELETION("dialog:tenantDeletionConfirmation"),
	DIALOG_ASSIGN_GROUP("dialog:assignGroup"),
	DIALOG_CONFIRMATION_GROUP_DELETION("dialog:groupDeletionConfirmation"),
	DIALOG_CONFIRMATION_WITHOUT_HTML_ESCAPE("dialog:confirmationWithoutHtmlEscape"),
	DIALOG_GROUP_IMPORT_CONFIRMATION("dialog:groupImportConfirmation"),
	DIALOG_CONFIRMATION_TENANT_SUSPENDING("dialog.tenantSuspendingConfirmation.text"),
	DIALOG_USER_MODULES("dialog:userModules")
	;

	private String key;
	
	private SSMSNavigationRules(final String key) {
		this.key = key;
	}
	
	public String getKey() {
		return this.key;
	}
}
