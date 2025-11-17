package com.kobil.ssms.kernel.presentation.jsf.roles;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.*;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.entity.*;
import com.kobil.ssms.kernel.logic.filter.FilterType;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.DataControlBean;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.model.RowKeySet;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.exception.ControllerException;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateStates;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.RequestStatuses;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.processor.CertificateBlockedChangeProcessor;
import com.kobil.ssms.kernel.presentation.jsf.processor.CertificateRemoveProcessor;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * This bean controls the creation of role certificates.
 * 
 * @author Simon Kulessa
 * @author Christian Valentin
 */
@Named("roleCertificateManagementBean")
@SessionScoped
public class RoleCertificateManagementBean extends DataControlBean implements Serializable {

	private static final Logger logger = Logger.getLogger(RoleCertificateManagementBean.class);

	private static final long serialVersionUID = 1L;
	
	private static final String MESSAGE_SELECT_AT_LEAST_ONE_CERTIFICATE = "view.certManagement.warning.selectOne.text";
	public static final String MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST = "view.certManagement.warn.not.exists.withid";

    // for DSM?
	public static final String SELECTED_CERTIFICATE = "certManagement.selectedCertificate";

    // for DSM?
    public static final String SELECTED_ISSUER_DN = "certManagement.selectedIssuerDN";

    // for DSM?
    public static final String SELECTED_CERT_DN = "certManagement.selectedCertDN";

    // for DSM?
    public static final String TABLE_ROLECERTIFICATE = "rolecertificates.table";
    
    @Inject
    transient RolePermissionAssignment rolePermissionAssignment;
    
    @Inject
    transient RoleCertificateManager rcm;
    
    @Inject
    transient UserSession userSession;
    
    @Inject
	protected transient JSFKernelBean jsfKernelBean;
    
	private ComponentReference<UIXComponent> messageDisplay;
	
	private List<CertificateInfoObject> certificateInfoObject = new ArrayList<>();
	private List<CertificateInfoObject> groups = new ArrayList<>();
    private Map<String, JPAFilterColumnInfo> allowedSortColumns = new HashMap<>();

    @PostConstruct
    public void init() {
        setSortBy("name");
        initAllowedSortColumns();
    }

    private void initAllowedSortColumns() {
        allowedSortColumns.put("name", new JPAFilterColumnInfo(KernelX509Certificate_.name, FilterType.STRING));
        allowedSortColumns.put("notBefore", new JPAFilterColumnInfo(KernelX509Certificate_.notBefore, FilterType.DATE));
        allowedSortColumns.put("notAfter", new JPAFilterColumnInfo(KernelX509Certificate_.notAfter, FilterType.DATE));
        allowedSortColumns.put("normalizedSubjectDN", new JPAFilterColumnInfo(KernelX509Certificate_.subjectDN, FilterType.STRING));
        allowedSortColumns.put("role.role", new JPAFilterColumnInfo(KernelX509Certificate_.role, FilterType.STRING));
        allowedSortColumns.put("normalizedCertSN", new JPAFilterColumnInfo(KernelX509Certificate_.id, KernelX509CertificatePK_.certSN, FilterType.STRING));
        allowedSortColumns.put("lastUsed", new JPAFilterColumnInfo(KernelX509CertificateExtension_.lastUsed, FilterType.DATE));
        allowedSortColumns.put("failedLogins", new JPAFilterColumnInfo(KernelX509CertificateExtension_.failedLogins, FilterType.NUMERIC));
    }

    
/****************************************************************************************************/

    public void setSelectedIssuerDN(final X500Principal selectedIssuerDN) {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(SELECTED_ISSUER_DN, selectedIssuerDN);
    }

    public X500Principal getSelectedIssuerDN() {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (X500Principal) pageFlow.get(SELECTED_ISSUER_DN);
    }

    public void setSelectedCertSN(final BigInteger selectedCertSN) {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(SELECTED_CERT_DN, selectedCertSN);
    }

    public BigInteger getSelectedCertSN() {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        return (BigInteger) pageFlow.get(SELECTED_CERT_DN);
    }
    
    public UIXTable getRoleCertificateTable() {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();

        return (UIXTable) pageFlow.get(TABLE_ROLECERTIFICATE);
    }

    public void cleanSelected(ActionEvent e) {
        UIXTable table = getRoleCertificateTable();
        if (table != null && table.getSelectedRowKeys() != null) {
            table.getSelectedRowKeys().clear();
        }
    }

    public void setRoleCertificateTable(final UIXTable roleCertificateTable) {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();

        pageFlow.put(TABLE_ROLECERTIFICATE, roleCertificateTable);
    }

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}    
    
    /****************************************************************************************************/

    /**
     * 
     * @param issuerDN
     * @param certSN
     * @return
     * @throws ControllerException 
     */
    private byte[] getPKCS12(final X500Principal issuerDN, final BigInteger certSN) throws ControllerException {
    	
    	KernelX509Certificate cert;
		try {
			cert = rcm.retrieveX509Certificate(issuerDN, certSN);
		} catch (RuntimeException e) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					RoleCertificateManagementBean.MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST, getSelectedCertificate().getName());
			throw e;
		}
    	 
    	 if(cert.getPrivateKey() == null) {
    		 throw new ControllerException("No private key found for certificate " + certSN);
    	 }
    	 rcm.changeCertificateStatus(issuerDN, certSN, CertificateStates.DELIVERED);
    	 
    	 return cert.getPrivateKey();
    }
    
    
/****************************************************************************************************/

    public List<CertificateInfoObject> getCertificateEntries() {
    	return certificateInfoObject;
    }

    @Override
    public void reload() {
        reloadData();
    }

    @Override
    public boolean isDataExists() {
        return certificateInfoObject.size() > 0;
    }

	/**
	 * Reloads the data.
	 */
	public void reloadData() {
		logger.info("reload CertificateInfoObjects");

        cleanSelected(null);
        pagerBean.setBeanClass(this);
        certificateInfoObject.clear();
        RangeParams rangeParams = pagerBean.getRangeParams();
        if (rangeParams != null) {
            groups.clear();
            JPAFilterColumnInfo filterColumnInfo = allowedSortColumns.get(getSortBy());
            JPASortingColumnInfo sortingColumnInfo = new JPASortingColumnInfo(filterColumnInfo, isAscending());
            RangeResponse<KernelX509Certificate> rangeResult = rcm.getCertificateEntriesByProfileAndLastUsedBefore(CertificateProfiles.X509_SSL_CLIENT, null, rangeParams, sortingColumnInfo);
            groups = new ArrayList<>(Arrays.asList(rcm.readCertificateInfoObjects(rangeResult.getValues())));
            pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
        }

        SubListParams subListParams = pagerBean.getSubListParams(groups.size());
        certificateInfoObject = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
		logger.info("Number of found CertificateInfoObjects: " + this.certificateInfoObject.size());

		jsfKernelBean.addPartialTarget(getRoleCertificateTable());
		jsfKernelBean.addPartialTarget(getMessageDisplay());		
		jsfKernelBean.addPartialTarget(pagerBean.getPagerData());
	}
	
    /**
     * @return the certResults
     */
    public Map<Object, ResultEntry> getCertResults() {
    	return RequestResults.getStatusMap();
    }
    
    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public String removeCheck() {
        RowKeySet keys = getRoleCertificateTable().getSelectedRowKeys();
        if (checkSelected(keys)) {
        	RequestStatuses.preventDataReload();
            return "dialog:confirmation";
        } else {
            return null;
        }
    }
    
    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public String action_editOperatorDialog() {
    	if (!certExistsInDB()) {
    		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					RoleCertificateManagementBean.MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST, getSelectedCertificate().getName());
    		return null;
    	}
        return "dialog:editOperatorDialog"; 
    }
    
    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_VIEW, messageFaces = MessagingStrategy.EXCEPTION)
    public String action_certDetail() {
    	if (!certExistsInDB()) {
    		jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					RoleCertificateManagementBean.MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST, getSelectedCertificate().getName());
    		return null;
    	}
        return "dialog:certDetail"; 
    }

	/**
     * Checks if at least one element is selected in the table. If none is
     * selected write a warning message and render the response.
     * 
     * @param set
     *            the selected rows
     * @return <code>true</code> if at least one is selected, <code>false</code>
     *         otherwise.
     */
    private boolean checkSelected(RowKeySet set) {

        if (set.isEmpty()) {
            // set a warning
            FacesContext context = FacesContext.getCurrentInstance();
            Locale locale = context.getViewRoot().getLocale();
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, SSMSMessages.getMessage(
                    		MESSAGE_SELECT_AT_LEAST_ONE_CERTIFICATE,
                            locale), null));
            // end of the cycle. directly render the page
            context.renderResponse();
            return false;
        }

        return true;
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public void removeCertificate(ReturnEvent event) {
        if (ConfirmationBean.OK.equals(event.getReturnValue())) {
        	jsfKernelBean.processSelection(
                    getRoleCertificateTable(),
                    new CertificateRemoveProcessor(userSession, rcm, jsfKernelBean),
                    MESSAGE_SELECT_AT_LEAST_ONE_CERTIFICATE,
                    SSMSMessages.class);
            getRoleCertificateTable().getSelectedRowKeys().clear();

            // SideEffect - 
            // trigger the update of the data table
            jsfKernelBean.addPartialTarget(getRoleCertificateTable());
            reloadData();
        }
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public void blockCertificate() {
    	jsfKernelBean.processSelection(
                (UIXTable) getRoleCertificateTable(),
                new CertificateBlockedChangeProcessor(userSession, rcm, true, jsfKernelBean),
                MESSAGE_SELECT_AT_LEAST_ONE_CERTIFICATE,
                SSMSMessages.class);
    	        reloadData();
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
    public void unblockCertificate() {
    	jsfKernelBean.processSelection(
                (UIXTable) getRoleCertificateTable(),
                new CertificateBlockedChangeProcessor(userSession, rcm, false, jsfKernelBean),
                MESSAGE_SELECT_AT_LEAST_ONE_CERTIFICATE,
                SSMSMessages.class);
    	        reloadData();
    }

    public boolean isDownloadAllowed() {
        if (userSession.isUserinRole(KernelPermissions.SSMS_OPERATOR_CERT_DOWNLOAD) == false) {
            // has no permission
            logger.warn(userSession.getPrincipal()
                    + " has no sufficient role to download a certificate");
            return false;
        }

        X500Principal issuerDN = getSelectedIssuerDN();
        BigInteger certSN = getSelectedCertSN();

        // -------------------------------------------------------------------------------------------
        // Parameter check
        // -------------------------------------------------------------------------------------------
        if (issuerDN == null) {
            logger.warn("issuer dn is null");
            return false;
        }
        if (certSN == null) {
            logger.warn("certificate serialnumber is null");
            return false;
        }

        // -------------------------------------------------------------------------------------------
        // Retrieve current status
        // -------------------------------------------------------------------------------------------
        CertificateDataObject currentState;

        try {
			currentState = rcm.retrieveCertifcateStatusFields(issuerDN, certSN);
        } catch (Exception e) {
            logger.warn("cant retrieve certificate state", e);
            return false;
        }

        // -------------------------------------------------------------------------------------------
        // is the download of the certificate allowed?
        // -------------------------------------------------------------------------------------------
        if (currentState.isBlocked()
                || currentState.getNotAfter().compareTo(new Date()) < 0
                || currentState.getNotBefore().compareTo(new Date()) > 0) {

            logger
                    .info("Download access denied on basis of the certificate state: "
                            + currentState.toString());
            return false;
        }

        return true;
    }

    @CheckPermission(value = KernelPermissions.S_SSMS_OPERATOR_CERT_DOWNLOAD, messageFaces = MessagingStrategy.EXCEPTION)
    public void download(final FacesContext context, OutputStream out) {
    	logger.info("downloadFile");

        try {
        	X500Principal issuerDN = getSelectedIssuerDN();
        	BigInteger certSN = getSelectedCertSN();

        	byte[] downloadFile = getPKCS12(issuerDN, certSN);
       		if(downloadFile != null) {
       			out.write(downloadFile);

                // We should not close the stream, since the trinidad component handles the stream by itself.
                // The flush operation is optional as well, since the component should take care of it.
                out.flush();
       		}
       		
            // refresh the table
            RequestContext.getCurrentInstance().addPartialTarget(
                    getRoleCertificateTable());

            context.responseComplete();
            logger.info("downloadFile done. length=" + downloadFile.length);
        } catch (ControllerException e) {
    		logger.warn("Cannot retrieve pkcs#12.", e);
        }catch (IOException e) {
            logger.warn("Cannot create the certificate file", e);
        } 
    }

    /**
     * Cleans the values stored in the page flow that are no more needed when
     * leaving the page. This method should be called by the methods in the
     * {@link UMNavigationBean} when a navigation action other than
     * {@link UMNavigationBean#goCertificates()} is executed.
     */
    public static void cleanPageFlow() {

        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.remove(SELECTED_CERT_DN);
        pageFlow.remove(SELECTED_ISSUER_DN);

    }

    /**
     * @param selectedUser
     *            the selectedUser to set
     */
    public void setSelectedCertificate(CertificateInfoObject cert) {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();
        pageFlow.put(SELECTED_CERTIFICATE, cert);
    }

    public CertificateInfoObject getSelectedCertificate() {
        Map<String, Object> pageFlow = RequestContext.getCurrentInstance()
                .getPageFlowScope();

        return (CertificateInfoObject) pageFlow.get(SELECTED_CERTIFICATE);
    }

    /**
     * This method is called when returning from the detail window
     * 
     * @param e
     */
    public void returnDetail(ReturnEvent e) {

        // refresh table
        RequestContext.getCurrentInstance().addPartialTarget(
                getRoleCertificateTable());
    }
    
    public void closeDetail() {
		RequestContext.getCurrentInstance().returnFromDialog(null, null);
	}
    
    private boolean certExistsInDB() {
		try {
			return rcm.retrieveX509Certificate(getSelectedCertificate().getIssuerDN(),
					getSelectedCertificate().getCertSN()) != null;
		} catch (RuntimeException e) {
			return false;
		}
	}
}