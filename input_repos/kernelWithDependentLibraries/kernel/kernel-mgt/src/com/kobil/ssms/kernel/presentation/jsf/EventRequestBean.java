package com.kobil.ssms.kernel.presentation.jsf;

import java.io.OutputStream;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.security.auth.x500.X500Principal;

import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.filter.*;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.constants.KernelOperatorMessageConstants;
import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelEventRequest_;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption;
import com.kobil.ssms.kernel.logic.dbenc.DatabaseEncryption.DatabaseDecryptionException;
import com.kobil.ssms.kernel.logic.eventrequest.BundleRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestModel;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.eventrequest.MessageRequestResult;
import com.kobil.ssms.kernel.logic.eventrequest.RenewCertificateRequest;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestManager;
import com.kobil.ssms.kernel.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.CertificateInfoObject;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException;
import com.kobil.ssms.kernel.logic.rolecertificatemanagement.RoleCertificateLogicException.RoleCertificateErrorCode;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.util.ObjectUtils;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.resources.SSMSMessages;

@Named("eventRequestBean")
@SessionScoped
public class EventRequestBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = -4850713635932977784L;

	private static final Logger logger = Logger.getLogger(EventRequestBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.requests.error.dataRetrievalFailed";

	private static final String DEFAULT_SELECTED = "*";
	private static final String FILTERS = "eventRequests.filters";
	private static final String FILTER_GROUP = "eventRequests.filterGroup";

	private static final String REQUEST_LOCALISATION_STATUS_PREFIX = "view.requests.table.status.";
	private static final String REQUEST_LOCALISATION_TYPE_PREFIX = "view.requests.table.type.";
	private static final String REQUEST_LOCALISATION_HEADER_PREFIX = "view.requests.dialog.processRequest.header.";
	private static final String REQUEST_LOCALISATION_INFO_HEADER_PREFIX = "view.requests.dialog.infoRequest.header.";
	
	private static final String MESSAGE_CA_NOT_FOUND = "view.requests.dialog.error.caNotFound";
	
	private static final String MESSAGE_REJECT_REASON_BLANK = "view.requests.dialog.rejectRequest.required";
	private static final String MESSAGE_REJECT_SUCCESS = "view.requests.dialog.rejectRequest.success";

	private static final String MESSAGE_APPROVE_SUCCESS_PREFIX = "view.requests.dialog.processRequest.success.";

	private static final String MESSAGE_CA_PASSWORD_EMPTY = "view.requests.dialog.processRequest.error.caPasswordEmpty";
	private static final String MESSAGE_APP_CONFIGURATION_ERROR = "view.requests.dialog.infoRequest.error.appConfigurationBundle";
	private static final String MESSAGE_REQUEST_PROCESS_ERROR = "view.requests.dialog.processRequest.error";
	private static final String MESSAGE_REQUEST_PROCESS_EXPIRED_ERROR = "view.requests.dialog.processRequest.expired.error";
	private static final String MESSAGE_REQUEST_PROCESS_TENANT_SUSPENDED_ERROR = "view.requests.dialog.processRequest.tenant.suspended.error";
	private static final String MESSAGE_REQUEST_PROCESS_TENANT_DEACTIVATED_ERROR = "view.requests.dialog.processRequest.tenant.deactivated.error";

	private long pendingRequestsRetrievedLastTime;
	private static final int DELAY_BEFORE_NOTIFICATION_UPDATE = 1000*60;
	private long numberOfWaitingRequests = 0;
	private boolean isDataUpdated = false;
	private boolean isRequestApproved = false;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private transient TenantContext tenantCtx;
	
	@Inject
	private transient EventRequestManager requestManager;

	@Inject
	private transient EventRequestLogic eventRequestLogic;

	@Inject
	private transient KernelNavigationBean kernelNavigationBean;

	@Inject
	private transient UserSession userSession;

	private ComponentReference<UIXTable> table;
	private ComponentReference<UIXComponent> messageDisplay;
	private ComponentReference<UIXComponent> notificationIcon;
	private String selectedRequest;
	private List<KernelEventRequest> eventRequests = new ArrayList<>();
	private List<KernelEventRequest> groups = new ArrayList<>();
	private EventRequestModel currentEventRequest;
	private String caPassPhrase;
	private Map<String, JPAFilterColumnInfo> allowedEventRequestSort = new HashMap<>();

	@Override
	public void removeFilters() {
		super.removeFilters();
		setSelectedRequest(DEFAULT_SELECTED);
	}

	@Override
	public void reload() {
		reloadData();
	}

	@PostConstruct
	public void init() {
		setSortBy("createDate");
		setAscending(false);
		allowedEventRequestSort.put("id", KernelJSFModule.REQUEST_ID);
		allowedEventRequestSort.put("type", KernelJSFModule.REQUEST_TYPE);
		allowedEventRequestSort.put("status", KernelJSFModule.REQUEST_STATUS);
		allowedEventRequestSort.put("createDate",  KernelJSFModule.REQUEST_CREATE_DATE);
		allowedEventRequestSort.put("lastUpdate", KernelJSFModule.REQUEST_LAST_UPDATE);
		allowedEventRequestSort.put("owner.name", KernelJSFModule.REQUEST_OWNER);
		allowedEventRequestSort.put("ownerTenant.tenantId", KernelJSFModule.REQUEST_OWNER_TENANT_ID);
		allowedEventRequestSort.put("recipient.tenantId", KernelJSFModule.REQUEST_RECIPIENT_TENANT_ID);
	}


	@Override
	public String getSelectedDefault() {
		return getSelectedRequest();
	}

	@Override
	protected String getPageFlowFilterCollectionKey() {
		return FILTERS;
	}

	@Override
	protected String getPageFlowFilterGroupKey() {
		return FILTER_GROUP;
	}

	@Override
	protected void setSelectedElements(Object o) {
	}

	@Override
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_EVENT_REQUESTS;
	}

	@Override
	protected Class<?> getMessageClass() {
		return SSMSMessages.class;
	}

	@Override
	public void cleanSelected(ActionEvent e) {
		UIXTable table = getDataTable();
		if (table != null && table.getSelectedRowKeys() != null) {
			table.getSelectedRowKeys().clear();
		}
	}

	@Override
	protected void createDefaultFilter(String selectedElement) {
		UUID requestUuid = ObjectUtils.convertToUUID(selectedElement);

		if (requestUuid != null) {
			UsableSearchFilter ksRequestIdFilter = JPAFilterHelper.createUUIDUsableSearchFilter(1,
					KernelViewConstants.VIEW_EVENT_REQUESTS, KernelEventRequest_.id, FilterConditionType.EQUALS,
					requestUuid);
			addFilter(ksRequestIdFilter , true);
		} else {
			UsableSearchFilter ksOwnerTenantIdFilter = JPAFilterHelper
					.createStringUsableSearchFilter(1, KernelViewConstants.VIEW_EVENT_REQUESTS, KernelTenant_.tenantId,
							KernelEventRequest_.ownerTenant,
							FilterConditionType.EQUALS, selectedElement);
			addFilter(ksOwnerTenantIdFilter, true);
		}

		setLogicalConnector(LogicalOperators.OR);
	}

	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}


	public void setDataTable(UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	public String getRequestHeader() {
		return SSMSMessages.getMessage(REQUEST_LOCALISATION_HEADER_PREFIX + currentEventRequest.getKernelEventRequest().getType().name(), localeBean.getLocale());
	}

	public String getInfoRequestHeader() {
		return SSMSMessages.getMessage(REQUEST_LOCALISATION_INFO_HEADER_PREFIX + currentEventRequest.getKernelEventRequest().getType().name(), localeBean.getLocale());
	}

	public String enumStatusLocalization(EventRequestStatus status) {
		return SSMSMessages.getMessage(REQUEST_LOCALISATION_STATUS_PREFIX + status.name(), localeBean.getLocale());
	}

	public String enumTypeLocalization(EventRequestType type) {
		return SSMSMessages.getMessage(REQUEST_LOCALISATION_TYPE_PREFIX + type.name(), localeBean.getLocale());
	}

	@Override
	public boolean isDataExists() {
		return eventRequests.size() > 0;
	}

	public void reloadData() {
		logger.info("reload eventRequests");

		try {
			isDataUpdated = false;
			resetPendingRequestsRetrievedLastTime();
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			eventRequests.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				groups.clear();
				CombinedFilter requestsFilter = createCombinedFilter();
				JPAFilterColumnInfo jpaFilterColumnInfo = allowedEventRequestSort.get(getSortBy());
				JPASortingColumnInfo jpaSortingColumnInfo = new JPASortingColumnInfo(jpaFilterColumnInfo, isAscending());
				RangeResponse<KernelEventRequest> rangeResult = eventRequestLogic.getRequestsWithAssociations(requestsFilter, rangeParams, jpaSortingColumnInfo);
				groups = rangeResult.getValues();
				if (groups == null) {
					groups = new ArrayList<>();
				}
				logger.info("Number of paged eventRequests: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}

			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			eventRequests = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			logger.info("Number of found eventRequests: " + this.eventRequests.size());
		} catch (EventRequestException e) {
			logger.warn("Reloading of groups has failed", e);

			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		addPartialTarget(getDataTable());
		addPartialTarget(getFilterGroup());
		addPartialTarget(getMessageDisplay());
		addPartialTarget(pagerBean.getPagerData());
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_VIEW)
	public String goEventRequests() {
		fillStoredTenantId();
		UsableSearchFilter waitingStatusFilter = new UsableSearchFilter(KernelViewConstants.VIEW_EVENT_REQUESTS, 0,
		FilterConditionType.EQUALS, KernelJSFModule.REQUEST_STATUS, EventRequestStatus.WAITING.name(),
		EventRequestStatus.WAITING.name());

		UsableSearchFilter recipientTenantIdFilter = new UsableSearchFilter(KernelViewConstants.VIEW_EVENT_REQUESTS, 1,
		FilterConditionType.EQUALS, KernelJSFModule.REQUEST_RECIPIENT_TENANT_ID, tenantCtx.getKsTenantId().toString(),
		tenantCtx.getKsTenantId());

		setSelectedRequest(DEFAULT_SELECTED);
		addFilter(waitingStatusFilter, true);
		addFilter(recipientTenantIdFilter, false);

		setSortBy("createDate");
		setAscending(false);

		setLogicalConnector(LogicalOperators.AND);

		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("selectedModule", KernelModuleControl.ID);

		if (KernelNavigationBean.Pages.eventRequests.equals(kernelNavigationBean.getSelectedPageObject())) {
			reloadData();
		}

		return kernelNavigationBean.goEventRequests();
	}

	public long getNumberWaitingRequests() {
		return numberOfWaitingRequests;
	}

	public void updateWaitingRequestsNumber() {
		if (userSession.isUserinRole(KernelPermissions.SSMS_EVENT_REQUEST_MANAGE)) {
			long currentTime = System.currentTimeMillis();
			if (currentTime - pendingRequestsRetrievedLastTime > DELAY_BEFORE_NOTIFICATION_UPDATE) {
				pendingRequestsRetrievedLastTime = currentTime;
				numberOfWaitingRequests = eventRequestLogic.getRequestsNumberByStatus(EventRequestStatus.WAITING);
				addPartialTarget(getNotificationIcon());
			}
		}
	}
	
	public void resetPendingRequestsRetrievedLastTime() {
		pendingRequestsRetrievedLastTime = 0;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_approveRequest() {
		logger.info("approveRequest");

		if (currentEventRequest == null) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_REQUEST_PROCESS_ERROR);
			return null;
		}

		EventRequestType eventRequestType = currentEventRequest.getKernelEventRequest().getType();
		if (StringUtils.isBlank(caPassPhrase) && eventRequestType.isCaPassPhraseRequired()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_CA_PASSWORD_EMPTY);
			return null;
		}

		if (isRequestExpired()) {
			logger.info("request already expired");
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
					MESSAGE_REQUEST_PROCESS_EXPIRED_ERROR);
			return null;
		}
		String renewCertSN = null;
		try {
			boolean result = false;
			switch (eventRequestType) {
			case OPERATOR_REQUEST:
				requestManager.createOperator(currentEventRequest, this.caPassPhrase);
				result = true;
				break;
			case RENEW_CERTIFICATE_REQUEST:
				requestManager.createOperator(currentEventRequest, this.caPassPhrase);
				RenewCertificateRequest renewCertificateRequest = (RenewCertificateRequest) currentEventRequest.getRequest();
				if (renewCertificateRequest.isLockOldCert()) {
					CertificateInfoObject lockCertificate = new CertificateInfoObject();
					lockCertificate.setIssuerDN(new X500Principal(renewCertificateRequest.getIssuerDN()));
					renewCertSN = String.valueOf(renewCertificateRequest.getCertSN());
					lockCertificate.setCertSN(renewCertificateRequest.getCertSN());
					requestManager.lockCertificate(lockCertificate);
				}
				result = true;
				break;
			case BUNDLE_REQUEST:
				result = requestManager.createBundle(currentEventRequest, this.caPassPhrase);
				break;
			case TENANT_DEACTIVATE_REQUEST:
				requestManager.acceptTenantDeactivationRequest(currentEventRequest);
				result = true;
				break;
			default:
				break;
			}
			if (result) {
				isDataUpdated = true;
				isRequestApproved = true;
				logger.info("Operator request approved: type=" + eventRequestType.name() + "; uuid=" + currentEventRequest.getKernelEventRequest().getId());
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, SSMSMessages.class,
						MESSAGE_APPROVE_SUCCESS_PREFIX + eventRequestType.name());
			}
		} catch (RuntimeException dbe) {
			logger.warn(dbe.getMessage(), dbe);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					KernelOperatorMessageConstants.CREATION_ERROR);
		} catch (RoleCertificateLogicException dbe) {
			logger.warn(dbe.getMessage(), dbe);

			if (RoleCertificateErrorCode.CERTIFICATE_NOT_FOUND.equals(dbe.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_CA_NOT_FOUND);
            } if (RoleCertificateErrorCode.IS_USER_CERTIFICATE.equals(dbe.getErrorCode())) {
            	jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class,
            			KernelOperatorMessageConstants.LOCK_CERT_FAILED_USER_ASSIGNED, renewCertSN);
            } else 
				
			// not really nice this check but we have no other possibility to check for
			// decrypting error
			if (dbe.getMessage().contains("decrypt")) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						KernelOperatorMessageConstants.INVALID_CA_PASSWORD);
			} else {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
						KernelOperatorMessageConstants.CREATION_ERROR);
			}
		} catch (DatabaseDecryptionException  | WrongArgumentException e) {
			logger.warn("approveRequest failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_REQUEST_PROCESS_ERROR);
		} catch (EventRequestException | KernelTenantException e) {
			logger.warn("approveRequest failed", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, e.getLocalizedMessage());
		}
		return null;
	}

	public void action_downloadBundle() {
		logger.info("downloadBundle");

		OutputStream os = null;
		try {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			ExternalContext externalContext = facesContext.getExternalContext();

			externalContext.responseReset();
			externalContext.setResponseContentType("application/octet-stream");
			externalContext.setResponseHeader("Content-Disposition",
					"attachment; filename=\"App_configuration_bundle.zip" + "\"");

			os = externalContext.getResponseOutputStream();
			byte[] bundle = DatabaseEncryption.decryptDbData(((BundleRequestResult)currentEventRequest.getResult()).getBundle());
			os.write(bundle);
			os.flush();
			facesContext.responseComplete();
			logger.info("downloadBundle done. length=" + bundle.length);
		} catch (Exception e) {
			logger.error("Error downloading App configuration bundle.", e);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_APP_CONFIGURATION_ERROR);
		} finally {
			StreamUtils.close(os);
		}
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_processRequestDialog(KernelEventRequest eventRequest) {
		isRequestApproved = false;
		return fillRequestToProcess(eventRequest) ? SSMSNavigationRules.DIALOG_PROCESS_REQUEST.getKey() : null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_VIEW, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_infoRequestDialog(KernelEventRequest eventRequest) {
		return fillRequestToProcess(eventRequest) ? SSMSNavigationRules.DIALOG_INFO_REQUEST.getKey() : null;
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_rejectRequestDialog() {
		EventRequestResult eventRequestResult = currentEventRequest.getResult();
		if (eventRequestResult == null) {
			currentEventRequest.setResult(new MessageRequestResult());
		}
		return SSMSNavigationRules.DIALOG_REJECT_REQUEST.getKey();
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_EVENT_REQUEST_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_rejectRequest() {
		KernelEventRequest kernelEventRequest = currentEventRequest.getKernelEventRequest();
		MessageRequestResult messageRequestResult = (MessageRequestResult) currentEventRequest.getResult();

		if (StringUtils.isBlank(messageRequestResult.getMessage())) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, getMessageClass(), MESSAGE_REJECT_REASON_BLANK);
		} else {
			try {
				eventRequestLogic.updateRequest(kernelEventRequest.getId(), EventRequestStatus.REJECTED, messageRequestResult);
				isDataUpdated = true;
				RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.OK, null);
			} catch (Exception e) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, MESSAGE_REQUEST_PROCESS_ERROR);
			}
		}
	}

	public String getExpiredMessage() {
		return SSMSMessages.getMessage(MESSAGE_REQUEST_PROCESS_EXPIRED_ERROR, localeBean.getLocale());
	}

	public String action_cancelDialog(boolean resetToDefault) {
		if (resetToDefault) {
			setDefaultToAllInputParameter();
		}
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
		return ConfirmationBean.CANCEL;
	}

	public void returnListener_rejectRequest(ReturnEvent event) {
		if (ConfirmationBean.OK.equals(event.getReturnValue())) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO, getMessageClass(), MESSAGE_REJECT_SUCCESS);
		}
	}

	public void returnListener_reloadData(ReturnEvent event) {
		if (isDataUpdated) {
			isDataUpdated = false;
			reloadData();
		}
	}

	private boolean fillRequestToProcess(KernelEventRequest request) {
		boolean result = true;
		try {
			currentEventRequest = requestManager.convertToModel(request);
		} catch (EventRequestException ex) {
			logger.error("Could not convert event request model", ex);
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_REQUEST_PROCESS_ERROR);
			result = false;
		}
		return result;
	}

	public List<KernelEventRequest> getEventRequests() {
		return eventRequests;
	}
	
	public boolean isRecipient(KernelEventRequest request) {
		return tenantCtx.getKsTenantId().equals(request.getRecipientId());
	}

	public void showExpiredMessage(){
		if (isRequestExpired()) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
						MESSAGE_REQUEST_PROCESS_EXPIRED_ERROR);
		}
	}

	public void showTenantDeactivatedWarning() {
		if (currentEventRequest != null) {
			KernelTenant tenant = currentEventRequest.getKernelEventRequest().getOwnerTenant();

			if (!tenant.isTenantActive()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
						MESSAGE_REQUEST_PROCESS_TENANT_DEACTIVATED_ERROR, tenant.getTenantId());
			} else if (tenant.isSuspended()) {
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, getMessageClass(),
						MESSAGE_REQUEST_PROCESS_TENANT_SUSPENDED_ERROR, tenant.getTenantId());
			}
		}
	}

	public boolean isRequestExpired() {
		return currentEventRequest == null || currentEventRequest.getKernelEventRequest().isExpired();
	}

	public EventRequestModel getCurrentRequest() {
		return currentEventRequest;
	}

	public void setCurrentEventRequest(EventRequestModel currentEventRequest) {
		this.currentEventRequest = currentEventRequest;
	}

	public String getSelectedRequest() {
		return StringUtils.isBlank(selectedRequest) ? DEFAULT_SELECTED : selectedRequest;
	}

	public void setSelectedRequest(String selectedRequest) {
		this.selectedRequest = selectedRequest;
	}

	private void setDefaultToAllInputParameter() {
		currentEventRequest = null;
		caPassPhrase = "";
	}

	public EventRequestModel getCurrentEventRequest() {
		return currentEventRequest;
	}

	public String getCaPassPhrase() {
		return caPassPhrase;
	}

	public void setCaPassPhrase(String caPassPhrase) {
		this.caPassPhrase = caPassPhrase;
	}

	private CombinedFilter createCombinedFilter() {
		FilterCollection<UsableSearchFilter> requestFilter = this.getFilterCollection();
		if (requestFilter == null || requestFilter.isEmpty()) {
			addDefaultFilter();
			requestFilter = this.getFilterCollection();
			if (requestFilter == null) {
				requestFilter = new FilterCollection<>(LogicalOperators.AND);
			}
		}
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(LogicalOperators.AND);
		return new CombinedFilter(LogicalOperators.AND, internalFilters, requestFilter);
	}
	
	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}

	public UIXComponent getNotificationIcon() {
		return notificationIcon == null ? null : notificationIcon.getComponent();
	}

	public void setNotificationIcon(UIXComponent notificationIcon) {
		this.notificationIcon = ComponentReference.newUIComponentReference(notificationIcon);
	}

	protected Map<FilterColumnInfo, List<FilterItem>> getDropDownFilterMapping() {
		Map<FilterColumnInfo, List<FilterItem>> map = new LinkedHashMap<>();

		map.put(KernelJSFModule.REQUEST_STATUS,
				Arrays.stream(EventRequestStatus.values()).map(s -> new FilterItem(s.name(), enumStatusLocalization(s)))
						.collect(Collectors.toList()));
		map.put(KernelJSFModule.REQUEST_TYPE,
				Arrays.stream(EventRequestType.values()).map(t -> new FilterItem(t.name(), enumTypeLocalization(t)))
						.collect(Collectors.toList()));

		return map;
	}

	public boolean isRequestApproved() {
		return isRequestApproved;
	}

	public void setRequestApproved(boolean isRequestApproved) {
		this.isRequestApproved = isRequestApproved;
	}
	
}