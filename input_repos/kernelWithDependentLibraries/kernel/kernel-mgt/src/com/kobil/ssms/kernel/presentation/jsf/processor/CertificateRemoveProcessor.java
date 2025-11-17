package com.kobil.ssms.kernel.presentation.jsf.processor;

import java.math.BigInteger;

import javax.faces.application.FacesMessage;
import javax.security.auth.x500.X500Principal;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.presentation.jsf.roles.RoleCertificateManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Lucas Satabin
 * @author Simon Kulessa
 * @author Christian Valentin
 *
 */
public class CertificateRemoveProcessor implements
        TableSelectionProcessingInterface<CertificateInfoObject> {

	private static final Logger logger = Logger.getLogger(CertificateRemoveProcessor.class);
	private static final String MESSAGE_USER_CERTIFICATE_REMOVED_OK_ID = "view.certManagement.info.remove.usercertificate.ok.withid";
	private static final String MESSAGE_USER_CERTIFICATE_REMOVED_FAILED_ID = "view.certManagement.error.remove.usercertificate.failed.withid";
	private static final String MESSAGE_USER_CERTIFICATE_ASSIGNED_TO_USER_ID = "view.certManagement.warn.remove.usercertificate.assigned.current.user.withid";
	
	protected UserSession userSession;
    protected RoleCertificateManager rcm;
    private JSFKernelBean jsfKernelBean;

    public CertificateRemoveProcessor(UserSession userSession,
            final RoleCertificateManager rcm, JSFKernelBean jsfKernelBean) {
    	this.userSession = userSession;
        this.rcm = rcm;
        this.jsfKernelBean = jsfKernelBean;
    }

    @Override
    public void process(CertificateInfoObject row) {
        
        X500Principal issuerDN = row.getIssuerDN();
        BigInteger certSN = row.getCertSN();

        try {
            rcm.removeCertificate(issuerDN, certSN);
            logger.info("Certificate (" + row.getNormalizedIssuerDN() + ", "
                    + row.getNormalizedCertSN() + ") by "
                    + userSession.getPrincipal());
            jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,
					MESSAGE_USER_CERTIFICATE_REMOVED_OK_ID,
					row.getName());            
        } catch (RoleCertificateLogicException re) {
        	logger.warn(re.getMessage());
        	switch (re.getErrorCode()) {
				case CERTIFICATE_NOT_FOUND:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
							RoleCertificateManagementBean.MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST, row.getName());
					break;
				case IS_USER_CERTIFICATE:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
							MESSAGE_USER_CERTIFICATE_ASSIGNED_TO_USER_ID, row.getName());
					break;
				default:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
							MESSAGE_USER_CERTIFICATE_REMOVED_FAILED_ID, row.getName());
					break;
			}
        } catch (Exception dbe) {
            logger.error(dbe.getMessage(), dbe);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					MESSAGE_USER_CERTIFICATE_REMOVED_FAILED_ID, row.getName());
            // we cannot add addStatus here because we currently do not know if this row still exists or not
        }
    }
}
