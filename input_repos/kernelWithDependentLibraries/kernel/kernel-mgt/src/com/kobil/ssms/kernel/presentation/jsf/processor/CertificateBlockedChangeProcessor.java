package com.kobil.ssms.kernel.presentation.jsf.processor;

import java.math.BigInteger;

import javax.faces.application.FacesMessage;
import javax.security.auth.x500.X500Principal;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.logic.exception.ControllerException;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.roles.RoleCertificateManagementBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

/**
 * @author Lucas Satabin
 * @author Simon Kulessa
 * @author Christian Valentin
 *
 */

public class CertificateBlockedChangeProcessor implements
        TableSelectionProcessingInterface<CertificateInfoObject> {

	private static final Logger logger = Logger.getLogger(CertificateBlockedChangeProcessor.class);
	private static final String MESSAGE_USER_CERTIFICATE_CHANGEBLOCKED_OK_ID = "view.certManagement.info.changeblocked.usercertificate.ok.withid";

    private RoleCertificateManager rcm;
    private boolean blocked;
    private UserSession userSession;
    private JSFKernelBean jsfKernelBean;

    /**
     * Constructor Creates the CertificateBlockedChangeProcessor
     * 
     * @param connector
     *            Reference to the connector
     * @param state
     *            state to which the selected certificates should change to
     */
    public CertificateBlockedChangeProcessor(final UserSession userSession,
            final RoleCertificateManager rcm,
            final boolean blocked, JSFKernelBean jsfKernelBean) {
    	this.userSession = userSession;
        this.rcm = rcm;
        this.blocked = blocked;
        this.jsfKernelBean = jsfKernelBean;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * com.kobil.ssms.controller.processor.TableSelectionProcessingInterface
     * #process(java.lang.Object)
     */
    @Override
    public void process(final CertificateInfoObject infoObject) {

    	assert (infoObject != null);
    	
        // get the serial number
        X500Principal issuerDN = infoObject.getIssuerDN();
        BigInteger certSN = infoObject.getCertSN();

        try {
            logger.debug("request certificate blocked state change for certificate ("
                            + issuerDN + "," + certSN + ") to " + blocked);
            this.changeCertificateBlocked(issuerDN, certSN, blocked);
            jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,
					MESSAGE_USER_CERTIFICATE_CHANGEBLOCKED_OK_ID,
					infoObject.getName());            
            RequestResults.addStatus(infoObject.getNormalizedCertSN(),
                    RequestResults.STATE_OK);

        } catch(EqualStatesException e){
        	logger.warn(e.getMessage(), e);
            jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
            		"view.certManagement.warning.equalStates.withid",
            		infoObject.getName());        	
        	RequestResults.addStatus(infoObject.getNormalizedCertSN(),
                    RequestResults.STATE_WARN, "view.certManagement.warning.equalStates");
        } catch (RoleCertificateLogicException re) {
        	logger.warn(re.getMessage());
        	switch (re.getErrorCode()) {
				case CERTIFICATE_NOT_FOUND:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
							RoleCertificateManagementBean.MESSAGE_USER_CERTIFICATE_DOES_NOT_EXIST, infoObject.getName());
					break;
				case IS_USER_CERTIFICATE:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
		            		"view.certManagement.warning.lock.failed.is.userassigned.withid",
		            		infoObject.getName());        	
		        	RequestResults.addStatus(infoObject.getNormalizedCertSN(),
		                    RequestResults.STATE_WARN, "view.certManagement.warning.lock.failed.is.userassigned.withid",
		            		infoObject.getName());
					break;
				default:
					jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
		            		SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);             
		            RequestResults.addStatus(infoObject.getNormalizedCertSN(),
		                    RequestResults.STATE_NOK, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
					break;
			}
        } catch (Exception dbe) {
            logger.error(dbe.getMessage(), dbe);
            jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
            		SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);             
            RequestResults.addStatus(infoObject.getNormalizedCertSN(),
                    RequestResults.STATE_NOK, SSMSMessages.MESSAGE_APPLICATION_TEXT_ERROR);
        }
    }

    /**
     * Tries to changes the status of a role certificate.
     * 
     * An error will occur if - at least one of the parameter is null, - the
     * state transition is invalid or - writing the new state into the database
     * fails.
     * 
     * @param issuerDN
     *            issuer dn
     * @param certSN
     *            certificate serial number
     * @param blocked
     *            new blocked state
     * 
     * @throws ControllerException
     *             if an error occurred
     * @throws RoleCertificateLogicException 
     */
    private void changeCertificateBlocked(final X500Principal issuerDN,
            final BigInteger certSN, final boolean blocked)
            throws ControllerException, EqualStatesException, RoleCertificateLogicException {

        // -------------------------------------------------------------------------------------------
        // Parameter check
        // -------------------------------------------------------------------------------------------
        if (issuerDN == null) {
            throw new ControllerException("issuer dn is null");
        }
        if (certSN == null) {
            throw new ControllerException("certificate serialnumber is null");
        }

        // -------------------------------------------------------------------------------------------
        // Retrieve current status
        // -------------------------------------------------------------------------------------------
        CertificateDataObject currentState;
        try {
            currentState = this.rcm.retrieveCertifcateStatusFields(issuerDN,
                    certSN);
        } catch (RoleCertificateLogicException re) {
        	throw re;
        } catch (Exception e) {
            throw new ControllerException(e);
        }

        if (currentState.isBlocked() == blocked) {
        	throw new EqualStatesException("The certificate has already the requested state.");
        }

        // -------------------------------------------------------------------------------------------
        // Change certificate status
        // -------------------------------------------------------------------------------------------
        
        this.rcm.changeCertificateBlocked(issuerDN, certSN, blocked);

        logger.info("Blocked state changed from " + currentState.isBlocked()
        		+ " to " + blocked + " for certificate (" + issuerDN + ","
        		+ certSN + ") by " + userSession.getPrincipal());
    }
}
