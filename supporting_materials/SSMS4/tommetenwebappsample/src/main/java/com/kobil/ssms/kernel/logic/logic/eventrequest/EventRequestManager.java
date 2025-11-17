package com.kobil.ssms.kernel.logic.logic.eventrequest;

import java.io.StringReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.security.auth.x500.X500Principal;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;

import com.kobil.ssms.kernel.logic.entity.KernelRole;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestException.ErrorCode;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestModel.KeyValue;
import com.kobil.ssms.kernel.logic.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.logic.interfaces.asm.AsmInterface;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.CertificateDataObject;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.logic.rolecertificatemanagement.RoleCertificateManager;
import com.kobil.ssms.kernel.logic.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.logic.rolepermission.RolePermissionLogicException;
import com.kobil.ssms.kernel.logic.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.logic.util.PassphraseInputProcessor;
import com.kobil.ssms.kernel.logic.resources.SSMSMessages;

@ApplicationScoped
public class EventRequestManager {

	private static final Logger logger = LogManager.getLogger(EventRequestManager.class);

	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	private TenantContext tenantCtx;

	@Inject
	private LocaleBean localeBean;
	
	@Inject
	private RoleCertificateManager roleCertificateManager;
	
	@Inject
	private EventRequestLogic eventRequestLogic;
	
	@Inject
	private KernelTenantLogic kernelTenantLogic;
	
	@Inject
	private UserSession userSession;

	private static final String PREFIX_REQUEST = "view.requests.dialog.processRequest.details.";
	
	
	public EventRequestModel convertToModel(KernelEventRequest kernelEventRequest) throws EventRequestException{
		if (kernelEventRequest == null) {
			throw new IllegalArgumentException("KernelEventRequest is null");
		}

		EventRequest request = createEventRequest(kernelEventRequest);
		EventRequestResult result = createEventResult(kernelEventRequest);

		List<KeyValue> details = new ArrayList<>();
		EventRequestType eventRequestType = kernelEventRequest.getType();
		String prefixRequest = PREFIX_REQUEST + eventRequestType.name();
		
		switch (eventRequestType) {
		case BUNDLE_REQUEST:
			BundleRequest bundleRequest = (BundleRequest) request;
			addIfNotNull(details, prefixRequest + ".webPortalSecureUrl", bundleRequest.getWebPortalSecureUrl());
			addIfNotNull(details, prefixRequest + ".secureAsmUrl", bundleRequest.getSecureAsmUrl());
			addIfNotNull(details, prefixRequest + ".trustStoreUsed", bundleRequest.isTrustStoreUsed());
			break;
		case OPERATOR_REQUEST:
			OperatorRequest operatorRequest = (OperatorRequest) request;
			addIfNotNull(details, prefixRequest + ".name", operatorRequest.getName());
			addIfNotNull(details, prefixRequest + ".email", operatorRequest.getEmail());
			details.add(new KeyValue(prefixRequest + ".role", getRoleName(kernelEventRequest.getOwnerTenantId(), operatorRequest.getRoleId())));
			break;
		case RENEW_CERTIFICATE_REQUEST:
			RenewCertificateRequest certificateRequest = (RenewCertificateRequest) request;
			addIfNotNull(details, prefixRequest + ".name", certificateRequest.getName());
			addIfNotNull(details, prefixRequest + ".email", certificateRequest.getEmail());
			addIfNotNull(details, prefixRequest + ".lockOldCert", certificateRequest.isLockOldCert());			
			details.add(new KeyValue(prefixRequest + ".role", getRoleName(kernelEventRequest.getOwnerTenantId(), certificateRequest.getRoleId())));
			break;
		case TENANT_DEACTIVATE_REQUEST: 
			TenantDeactivateRequest tenantDeactivateRequest = (TenantDeactivateRequest) request;
			addIfNotNull(details, prefixRequest + ".uuid", tenantDeactivateRequest.getTenantUuid());
			addIfNotNull(details, prefixRequest + ".tenantLoginId", (kernelEventRequest.getRecipient() == null ? null : kernelEventRequest.getRecipient().getTenantId()));
			break;
		default:
			logger.error("Wrong request type: " + eventRequestType);
		}

		return new EventRequestModel(kernelEventRequest, request, result, details);
	}
	
	private EventRequest createEventRequest(KernelEventRequest kernelEventRequest) throws EventRequestException {
		EventRequest request;
		try {
			JAXBContext jc = JAXBContext.newInstance(kernelEventRequest.getType().getRequestClass());
			Unmarshaller unmarshaller = jc.createUnmarshaller();
			request = (EventRequest) unmarshaller.unmarshal(new StringReader(kernelEventRequest.getData()));
		} catch (Exception ex) {
			String message = "KernelEventRequest data is incorrect";
			logger.error(message, ex);
			throw new EventRequestException(ErrorCode.GENERAL_ERROR, message, ex);
		}
		return request;
	}

	private EventRequestResult createEventResult(KernelEventRequest kernelEventRequest) throws EventRequestException {
		String stringResult = kernelEventRequest.getResult();
		EventRequestResult result = null;

		if (!StringUtils.isBlank(stringResult)) {
			EventRequestStatus eventRequestStatus = kernelEventRequest.getStatus();
			try {
				JAXBContext jc = JAXBContext.newInstance(eventRequestStatus == EventRequestStatus.REJECTED ? MessageRequestResult.class: kernelEventRequest.getType().getResultClass());
				Unmarshaller unmarshaller = jc.createUnmarshaller();
				result = (EventRequestResult) unmarshaller.unmarshal(new StringReader(stringResult));
			} catch (Exception ex) {
				String message = "KernelEventRequest result is incorrect";
				logger.error(message, ex);
				throw new EventRequestException(ErrorCode.GENERAL_ERROR, message, ex);
			}
		}
		return result;
	}	

	private void addIfNotNull(List<KeyValue> details, String localizeProperty, Object element) {
		if (element != null) {
			details.add(new KeyValue(localizeProperty, element));
		}
	}

	public String getRoleName(UUID ksTid, Integer roleId) throws EventRequestException {
		try {
			tenantCtx.switchTenantWithoutRestriction(ksTid);
			KernelRole kernelRole = kernelRoleLogic.getKernelRoleById(roleId);
			return kernelRole == null ? "" : SSMSMessages.getMessage(kernelRole.getRole(), localeBean.getLocale());
		} catch (RolePermissionLogicException ex) {
			throw new EventRequestException(ErrorCode.GENERAL_ERROR, String.format("Could not get role with id=%d for tenant=%s", roleId, ksTid), ex);
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}
	}
	
	@Transactional
	public void createOperator(EventRequestModel eventRequest, String caPassPhrase)
			throws RoleCertificateLogicException, EventRequestException, WrongArgumentException {

		CertificateDataObject creationData = new CertificateDataObject();

		KernelEventRequest kernelEventRequest = eventRequest.getKernelEventRequest();

		OperatorRequest operatorRequest = (OperatorRequest) eventRequest.getRequest();

		String operatorName = operatorRequest.getName();

		creationData.setCn(operatorName);
		creationData.setEmail(operatorRequest.getEmail());
		creationData.setKeyPass(operatorRequest.getPassword());
		creationData.setRoleId(operatorRequest.getRoleId());
		creationData.setName(operatorName);
		creationData.setSignerKeyPass(caPassPhrase);

		try {
			tenantCtx.switchTenantWithoutRestriction(kernelEventRequest.getOwnerTenantId());
			roleCertificateManager.addCertificate(creationData);
		} finally {
			tenantCtx.switchBackToCurrentTenant();
		}

		eventRequestLogic.updateRequest(kernelEventRequest.getId(), EventRequestStatus.APPROVED, null);
		logger.info(String.format(
				"Event request[%s:%s] was processed by %s. New certificate for %s and role id %d created by %s",
				kernelEventRequest.getType(), kernelEventRequest.getId(), userSession.getPrincipal(), operatorName,
				operatorRequest.getRoleId(), kernelEventRequest.getOwner().getName()));
	}

	@Transactional
	public boolean createBundle(EventRequestModel eventRequest, String signerKeyPass)
			throws EventRequestException, DatabaseDecryptionException, WrongArgumentException {
		KernelEventRequest kernelEventRequest = eventRequest.getKernelEventRequest();

		BundleRequest bundleRequest = (BundleRequest) eventRequest.getRequest();

		char[] pwdChars = PassphraseInputProcessor.binaryToUTF8EncodedPassPhrase(signerKeyPass.getBytes());
		AsmInterface asm = kernelTenantLogic.getInterface();
		boolean success = false;

		if (asm != null) {
			byte[] bundle;
			try {
				tenantCtx.switchTenantWithoutRestriction(kernelEventRequest.getOwnerTenantId());
				bundle = asm.generateAppConfigurationBundle(bundleRequest.getWebPortalSecureUrl(),
						bundleRequest.getSecureAsmUrl(), bundleRequest.getTrustStore(), pwdChars);
			} finally {
				tenantCtx.switchBackToCurrentTenant();
			}

			BundleRequestResult bundleRequestResult = new BundleRequestResult();
			bundleRequestResult.setBundle(DatabaseEncryption.encryptDbData(bundle));
			eventRequestLogic.updateRequest(kernelEventRequest.getId(), EventRequestStatus.APPROVED, bundleRequestResult);
			success = true;
		}
		return success;
	}

	
	public void lockCertificate(CertificateInfoObject certToLock) throws RoleCertificateLogicException {

		assert certToLock != null : "certToRenew must not be null";
		X500Principal issuerDn = certToLock.getIssuerDN();
		BigInteger serialNumber = certToLock.getCertSN();

		try {
			roleCertificateManager.changeCertificateBlocked(issuerDn, serialNumber, true);
			logger.info("Certificate with issuerDN=" + issuerDn + " and serial number=" + serialNumber + " locked successful.");
		} catch (RoleCertificateLogicException re) {
			logger.warn(re.getMessage());			
			throw re;
		}
	}

	@Transactional
	public void acceptTenantDeactivationRequest(EventRequestModel eventRequestModel)
			throws KernelTenantException, EventRequestException, WrongArgumentException {

		TenantDeactivateRequest tenantDeactivateRequest = (TenantDeactivateRequest) eventRequestModel.getRequest();
		kernelTenantLogic.acceptDeactivation(tenantDeactivateRequest.getTenantUuid());
		eventRequestLogic.updateRequest(eventRequestModel.getKernelEventRequest().getId(), EventRequestStatus.APPROVED, null);
	}

	public KernelEventRequest getPendingDeactivationEventRequest() throws KernelTenantException {
		if (tenantCtx.isCurrentTenantMaster()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ACCESS,
					"MASTER tenant can not accept/reject deactivation process.");
		}

		List<KernelEventRequest> kernelEventRequests = eventRequestLogic.getRequestsForTenantByTypeAndStatus(
				tenantCtx.getKsTenantId(), EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING);
		if (CollectionUtils.isEmpty(kernelEventRequests)) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID,
					"There is no deactivation request to accept/reject.");
		}
		if (kernelEventRequests.size() != 1) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.GENERAL_ERROR,
					"Tenant has more than 1 deactivation request. Please try this action on GUI or contact administrator.");
		}
		
		return kernelEventRequests.get(0);
	}
}
