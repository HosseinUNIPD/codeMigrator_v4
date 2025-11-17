package com.kobil.ssms.kernel.presentation.jsf.tenant;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;

import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import com.kobil.ssms.kernel.entity.KernelEventRequest;
import com.kobil.ssms.kernel.entity.KernelRole;
import com.kobil.ssms.kernel.entity.KernelTenant;
import com.kobil.ssms.kernel.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.ca.CACreationLogicException;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterColumnInfo;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.FilterItem;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.UsableSearchFilter;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.jgroups.ClusterEvent;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.permission.CheckPermission;
import com.kobil.ssms.kernel.logic.permission.CheckPermission.MessagingStrategy;
import com.kobil.ssms.kernel.logic.permission.KernelPermissions;
import com.kobil.ssms.kernel.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.rolepermission.KernelRoleLogic;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantDto;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantLogic;
import com.kobil.ssms.kernel.logic.tenant.KernelTenantOperator;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.tenant.TenantHelper;
import com.kobil.ssms.kernel.logic.tenant.TenantManager;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.util.ObjectUtils;
import com.kobil.ssms.kernel.logic.util.StreamUtils;
import com.kobil.ssms.kernel.logic.x509.X509CertificateLogic;
import com.kobil.ssms.kernel.presentation.b2b.RangeResponse;
import com.kobil.ssms.kernel.presentation.jsf.EventRequestBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelJSFModule;
import com.kobil.ssms.kernel.presentation.jsf.KernelNavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.KernelViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.NavigationBean;
import com.kobil.ssms.kernel.presentation.jsf.RequestResults;
import com.kobil.ssms.kernel.presentation.jsf.ResultEntry;
import com.kobil.ssms.kernel.presentation.jsf.SSMSNavigationRules;
import com.kobil.ssms.kernel.presentation.jsf.ViewConstants;
import com.kobil.ssms.kernel.presentation.jsf.common.AbstractSearchFilterBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.common.EntityMode;
import com.kobil.ssms.kernel.presentation.jsf.pagination.SubListParams;
import com.kobil.ssms.kernel.resources.SSMSMessages;

@Named("kernelTenantBean")
@SessionScoped
public class KernelTenantBean extends AbstractSearchFilterBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(KernelTenantBean.class);

	private static final String MESSAGE_DATA_RETRIEVAL_FAILED = "view.tenants.error.dataRetrievalFailed";
	private static final String STATE_OK = "application.icon.ok";
	private static final String MESSAGE_TENANT_NOT_ADDED = "dialog.tenant.error.tenant.notadded";
	private static final String MESSAGE_TENANT_ALREADY_EXISTS = "dialog.tenant.error.tenant.already.exists";
	private static final String MESSAGE_TENANT_NOT_FOUND = "dialog.tenant.error.tenant.notFound";
	private static final String MESSAGE_TENANT_SAVED = "dialog.tenant.info.tenant.saved";
	private static final String MESSAGE_TENANT_NOT_SAVED = "dialog.tenant.error.tenantNotSaved";
	private static final String MESSAGE_TENANT_SWITCHED_TO = "dialog.tenant.switchedTo";
	private static final String MESSAGE_TENANT_CREATED = "dialog.tenant.created";


	private static final String MESSAGE_TENANT_ID_INVALID = "dialog.tenant.error.invalid.tenantId";
	private static final String MESSAGE_INVALID_EMAIL = "dialog.tenant.error.invalidEmail";
	private static final String MESSAGE_INVALID_CONTACT_PHONE = "dialog.tenant.error.invalidPhone";
	private static final String MESSAGE_INVALID_PASS_PHRASE = "dialog.tenant.error.invalidPassPhrase";
	private static final String MESSAGE_PASS_PHRASES_NOT_SAME = "dialog.tenant.error.passPhraseNotSame";
	private static final String MESSAGE_INVALID_CA_KEY_STORE = "dialog.tenant.error.invalidCAKeyStore";
	private static final String MESSAGE_INVALID_COMMON_NAME = "dialog.tenant.error.invalidCommonName";
	private static final String MESSAGE_INVALID_ORGANIZATION = "dialog.tenant.error.invalidOrg";
	private static final String MESSAGE_INVALID_COUNTRY_CODE = "dialog.tenant.error.invalidCountryCode";
	private static final String MESSAGE_TENANT_ALREADY_IN_USE = "dialog.tenant.error.tenantAlreadyInUse";
	private static final String MESSAGE_TENANT_NOT_SELECTED = "dialog.tenant.error.notSelected";
	private static final String MESSAGE_TENANT_NO_AUTHORITY = "dialog.tenant.error.noAuthority";

	private static final String DEFAULT_SELECTED = "*";
	private static final String FILTERS = "kernelTenant.filters";
	private static final String FILTER_GROUP = "kernelTenant.filterGroup";
	private static final String MESSAGE_ASMCA_CREATION_SUCCESS = "view.addCACreation.error.asmCA.creation.success";
	private static final String MESSAGE_ASMCA_CREATION_FAILED = "view.addCACreation.error.asmCA.creation.failed";
	private static final String MESSAGE_ALL_SYSTEM = "All System";
	
	@Inject
	private KernelRoleLogic kernelRoleLogic;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private KernelTenantLogic kernelTenantLogic;
	
	@Inject
	private EventRequestLogic eventRequestLogic;

	@Inject
	private TenantContext tenantCtx;
	
	@Inject
	private UserSession userSession;

	@Inject
	private KernelTenantStatisticHelper kernelTenantStatisticHelper;
	
	@Inject
	private KernelTenantRoleHelper kernelTenantRoleHelper;

	@Inject
	private KernelNavigationBean kernelNavigationBean;
	
	@Inject
	private EventRequestBean eventRequestBean;

	@Inject
	private TenantManager tenantManager;

	@Inject
	private X509CertificateLogic x509Logic;
	
	@Inject
	private KernelCommunicationInterface kernelCommunication;

	@Inject
	private NavigationBean navigationBean;

	private KernelTenantOperator kernelTenantOperator = new KernelTenantOperator();
	private ComponentReference<UIXTable> table;
	private ComponentReference<UIXComponent> messageDisplay;
	private String selectedTenant;
	private String oldTenantId;
	private boolean isAuthority;
	private String mode = EntityMode.ADD.name();
	private String edit = EntityMode.EDIT.name();
	private List<KernelTenantDto> tenants = new ArrayList<>();
	private List<KernelTenantDto> groups = new ArrayList<>();
	private boolean tenantChanged = false;
	private UUID cselectedTenantId;
	private String cselectedTenantLoginId;
	private List<KernelTenant> kernelTenantsSwitch = new ArrayList<>();
	private KernelTenant selectedTenantForExport;
	private String selectedStatisticTenantId;
	private boolean loggedAs = false;
	private List<KernelTenantUtilization> tenantStatistics;
	private List<FilterItem> tenantStatusSelectedItems = new ArrayList<>();

	@PostConstruct
	public void init() {
		refreshCombo();
		setSortBy("tenantId");
	}

	@Override
	public void reload() {
		reloadTenants();
	}

	public void refreshCombo() {
		kernelTenantsSwitch.clear();

		List<KernelTenant> kernelTenantEntities = new ArrayList<>();
		try {
			kernelTenantEntities = kernelTenantLogic.getKernelTenants();
		} catch (PersistenceException e) {
			logger.warn(e.getMessage(), e);
		}

		kernelTenantsSwitch.addAll(kernelTenantEntities);
		kernelTenantsSwitch.sort((o1, o2) -> o1.getTenantId().compareToIgnoreCase(o2.getTenantId()));

		for(TenantStatus tenantStatus : TenantStatus.values()){
			tenantStatusSelectedItems.add(new FilterItem(tenantStatus.name(), tenantStatus.name()));
		}
	}

	public void valueChangeListener_selectedTenantId(ValueChangeEvent event) {
		if (event.getNewValue() != null) {
			this.setCselectedTenantId((UUID) event.getNewValue());
			oldTenantId = tenantCtx.getTenantId();

			try {
				tenantCtx.initTenantInSessionContext(cselectedTenantId);
				
				List<KernelRole> temp = kernelRoleLogic.getKernelRoles(userSession.getRole().getRole(),
						userSession.getRole().isActive(), userSession.getRole().isSystemRole());

				if (CollectionUtils.isEmpty(temp)) {
					tenantCtx.initTenantInSessionContext(oldTenantId);
					isAuthority = true;
				} else {
					eventRequestBean.resetPendingRequestsRetrievedLastTime();
				}
			} catch (KernelTenantException e) {
				throw new KernelTenantRuntimeException(KernelTenantRuntimeException.ErrorCode.GENERAL_ERROR,
						e.getMessage());
			}
		} else {
			this.oldTenantId = null;
		}
	}

	public void completeSwitch() {
		cselectedTenantLoginId = tenantCtx.getTenantId();

		if (cselectedTenantId == null) {
			if( this.oldTenantId != null){
				this.jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_WARN, SSMSMessages.class, MESSAGE_TENANT_ALREADY_IN_USE);
			}
			else{
				jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class, MESSAGE_TENANT_NOT_SELECTED);
			}
		} else if (isAuthority) {
			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_ERROR, SSMSMessages.class,
					MESSAGE_TENANT_NO_AUTHORITY);
		} else {
			userSession.applySwitch();
			
			RequestResults.addStatus(cselectedTenantLoginId, STATE_OK);
			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_TENANT_SWITCHED_TO, cselectedTenantLoginId);
			cselectedTenantId = null;
			loggedAs = true;
		}
	}

	public void exportTenantSuperAdminCertificate(final FacesContext context, OutputStream out) {
		logger.info("exportTenantSuperAdminCertificate");

		Optional<byte[]> privateKeyOptional = x509Logic.getSuperAdminCertificatePrivateKey(selectedTenantForExport.getId());
		if (! privateKeyOptional.isPresent()) {
			context.responseComplete();
			return;
		}

		byte[] cert = privateKeyOptional.get();

		ExternalContext externalContext = context.getExternalContext();
		externalContext.responseReset();
		externalContext.setResponseContentType("application/octet-stream");
		externalContext.setResponseHeader("Content-Disposition", generateCertificateOutputHeader());

		OutputStream os = null;
		try {
			os = externalContext.getResponseOutputStream();
			os.write(cert);
			os.flush();
		} catch (Exception e) {
			logger.warn("Error exporting SSL client P12", e);
		} finally {
			StreamUtils.close(os);
		}

		context.responseComplete();
		logger.info("exportTenantSuperAdminCertificate done. length=" + cert.length);
	}

	@Override
	public boolean isDataExists() {
		return tenants.size() > 0;
	}

	public void reloadTenants() {
		logger.info("reload tenants");

		try {
			cleanSelected(null);
			pagerBean.setBeanClass(this);
			tenants.clear();
			RangeParams rangeParams = pagerBean.getRangeParams();
			if (rangeParams != null) {
				groups.clear();
				CombinedFilter tenantFilter = createCombinedFilter();
				JPASortingColumnInfo jpaSortingColumnInfo = getSortingColumnInfoFromTable(getSortBy(), isAscending());
				RangeResponse<KernelTenantDto> rangeResult  = tenantManager.getTenantList(tenantFilter, rangeParams, jpaSortingColumnInfo);
				groups = rangeResult.getValues();
				logger.info("Number of paged tenants: " + groups.size());
				pagerBean.updatePageItems(rangeParams.getFrom(), groups.size(), rangeResult.isMoreExist());
			}

			SubListParams subListParams = pagerBean.getSubListParams(groups.size());
			tenants = new ArrayList<>(groups.subList(subListParams.getFrom(), subListParams.getTo()));
			tenants.forEach(tenantDto -> tenantDto.setStatusGUI(
					SSMSMessages.getMessage(TenantHelper.getDetailedStatus(tenantDto), localeBean.getLocale())));
			logger.info("Number of found tenants: " + this.tenants.size());
		} catch (KernelTenantException e) {
			logger.warn("Reloading of tenants has failed", e);

			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_DATA_RETRIEVAL_FAILED);
		}

		addPartialTarget(getDataTable());
		addPartialTarget(getFilterGroup());
		addPartialTarget(getMessageDisplay());
		addPartialTarget(pagerBean.getPagerData());
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_prepareTenantDialog() {
		setDefaultToAllInputParameter();
		return SSMSNavigationRules.DIALOG_TENANT.getKey();
	}

	public String addInTenantDialog() {
		this.mode = "ADD";
		setDefaultToAllInputParameter();
		return SSMSNavigationRules.DIALOG_TENANT.getKey();
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void action_addTenant() {
		logger.info("addTenant");

		try {
			UUID savedTenantId = kernelTenantRoleHelper.addTenant(kernelTenantOperator);

			logger.info(String.format("Tenant[%s] with id[%s] added",
					kernelTenantOperator.getKernelTenant().getTenantId(), savedTenantId));
			RequestResults.addStatus(kernelTenantOperator.getKernelTenant().getTenantId(), STATE_OK);

			jsfKernelBean.addFacesMessage(FacesMessage.SEVERITY_INFO,
					getMessageClass(), MESSAGE_ASMCA_CREATION_SUCCESS);

			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_TENANT_CREATED,
					kernelTenantOperator.getOperator().getConfirmPassPhrase());
		} catch (KernelTenantException e) {
			logger.warn("Could not add tenant. errorCode=" + e.getErrorCode().name(), e);
			switch (e.getErrorCode()) {
			case INVALID_TENANT_ID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_ID_INVALID);
				break;
			case TENANT_ALREADY_EXIST:
				addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_TENANT_ALREADY_EXISTS);
				break;
			case INVALID_EMAIL:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_EMAIL);
				break;
			case INVALID_CONTACT_PHONE:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_CONTACT_PHONE);
				break;
			case INVALID_PASS_PHRASE:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_PASS_PHRASE);
				break;
			case PASS_PHRASES_NOT_SAME:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_PASS_PHRASES_NOT_SAME);
				break;
			case INVALID_CA_KEY_STORE:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_CA_KEY_STORE);
				break;
			case INVALID_COMMON_NAME:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_COMMON_NAME);
				break;
			case INVALID_ORGANIZATION:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_ORGANIZATION);
				break;
			case INVALID_COUNTRY_CODE:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_COUNTRY_CODE);
				break;
			default:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_NOT_ADDED,
						kernelTenantOperator.getKernelTenant().getTenantId());
				break;
			}
		} catch (CACreationLogicException e){
			logger.warn("Could not add tenant.", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_ASMCA_CREATION_FAILED);
		} catch (Exception e) {
			logger.warn("Could not add tenant", e);
			addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_NOT_ADDED);
		}
		refreshCombo();
		tenantChanged = true;
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public String action_saveTenant() {
		KernelTenant currentKernelTenant = kernelTenantOperator.getKernelTenant();
		if(currentKernelTenant!=null && currentKernelTenant.getTenantId().equals(cselectedTenantLoginId)) {
			saveTenant();
		} else {
			return SSMSNavigationRules.DIALOG_CONFIRMATION.getKey();
		}
		return null;
	}
	
	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_saveTenant(ReturnEvent event) {
		if (ConfirmationBean.OK.equals(event.getReturnValue())) {
			cselectedTenantLoginId = kernelTenantOperator.getKernelTenant().getTenantId();
			saveTenant();
		}
	}

	public void saveTenant() {

		try {
			KernelTenant currentKernelTenant = kernelTenantOperator.getKernelTenant();
			if(currentKernelTenant == null) {
				logger.warn("Could not save tenant. Tenant not found");
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_NOT_SAVED);
				return;
			}

			UUID ksTenantId = kernelTenantLogic.updateTenant(kernelTenantOperator);
			
			notifyAboutChangedTenant(ksTenantId);

			//MASTER modified itself
			if(tenantCtx.isCurrentTenantMaster() && tenantCtx.getKsTenantId().equals(kernelTenantOperator.getKernelTenant().getId())) {
				tenantCtx.initTenantInSessionContext(tenantCtx.getKsTenantId());
			}
			
			addFacesMessage(FacesMessage.SEVERITY_INFO, MESSAGE_TENANT_SAVED,
					kernelTenantOperator.getKernelTenant().getTenantId());

			refreshCombo();
			tenantChanged = true;
		} catch (KernelTenantException e) {
			logger.warn("Could not save tenant. errorCode=" + e.getErrorCode().name(), e);
			switch (e.getErrorCode()) {
			case INVALID_TENANT_ID:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_ID_INVALID);
				break;
			case TENANT_ALREADY_EXIST:
				addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_TENANT_ALREADY_EXISTS);
				break;
			case TENANT_NOT_FOUND:
				addFacesMessage(FacesMessage.SEVERITY_WARN, MESSAGE_TENANT_NOT_FOUND,
						kernelTenantOperator.getKernelTenant().getTenantId());
				break;
			case INVALID_EMAIL:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_EMAIL);
				break;
			case INVALID_CONTACT_PHONE:
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_INVALID_CONTACT_PHONE);
				break;				
			default:	
				addFacesMessage(FacesMessage.SEVERITY_ERROR, MESSAGE_TENANT_NOT_SAVED);
				break;
			}	
		}
	}

	private void notifyAboutChangedTenant(UUID ksTenantId) {
		try {
			kernelCommunication.triggerClusterEvent(KernelModuleControl.ID, ClusterEvent.TENANT_UPDATE, ksTenantId);
		} catch (LogicLayerException e) {
			logger.warn("Failed to inform cluster nodes about updated tenant", e);
		}
	}

	@CheckPermission(value = KernelPermissions.S_SSMS_TENANT_MANAGE, messageFaces = MessagingStrategy.EXCEPTION)
	public void returnListener_addTenant(ReturnEvent event) {
		if (tenantChanged) {
			tenantChanged = false;
			reloadTenants();
		}
	}

	public String action_cancelDialog() {
		setDefaultToAllInputParameter();
		RequestContext.getCurrentInstance().returnFromDialog(ConfirmationBean.CANCEL, null);
		return null;
	}

	public void redirectToSelf(ReturnEvent ev) throws IOException {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		sessionMap.remove("selectedModule");
		navigationBean.setPreviousPage(null);
		kernelNavigationBean.goInfo();

		FacesContext context = FacesContext.getCurrentInstance();
		ExternalContext eContext = context.getExternalContext();

		String contextPath = eContext.getRequestContextPath();
		String servletPath = eContext.getRequestServletPath();
		String viewId = context.getViewRoot().getViewId();
		eContext.redirect(eContext.encodeActionURL(contextPath + servletPath + viewId));
	}
	
	public void fillTenantStatistics(String tenantLoginId) {
		setSelectedStatisticTenantId(tenantLoginId);
		tenantStatistics = kernelTenantStatisticHelper.getTenantUtilization(tenantLoginId);
	}

	public Map<Object, ResultEntry> getResults() {
		return RequestResults.getStatusMap();
	}

	public List<KernelTenantDto> getTenants() {
		return tenants;
	}
	
	public List<KernelTenant> getkernelTenantsSwitch() {
		return kernelTenantsSwitch;
	}
	
	public boolean isMasterTenant() {
		return tenantCtx.isCurrentTenantMaster();
	}
	
	public String action_createTenantSSLCertDialog() {
		return null;
	}
	
	public void fillTenantToEdit(KernelTenant tenant) {
		cselectedTenantLoginId = tenant.getTenantId();
		kernelTenantOperator.setKernelTenant(tenant);
	}
	
	public String getFullTenantStatus() throws KernelTenantException {
		UUID ksTenantId = tenantCtx.getKsTenantId();
		KernelTenant tenant = kernelTenantLogic.getKernelTenantByKsTenantId(ksTenantId);
		List<KernelEventRequest> waitingDeactivationEventRequests = eventRequestLogic
				.getRequestsForTenantByTypeAndStatus(ksTenantId, EventRequestType.TENANT_DEACTIVATE_REQUEST,
						EventRequestStatus.WAITING);
		return SSMSMessages.getMessage(
				TenantHelper.getDetailedStatus(new KernelTenantDto(tenant, waitingDeactivationEventRequests)),
				localeBean.getLocale());
	}

	public String getTenantIdFromStatistics(){

		if(selectedStatisticTenantId.equals(DEFAULT_SELECTED)){
			return MESSAGE_ALL_SYSTEM;
		}
		return selectedStatisticTenantId;
	}
	
	public boolean isDefaultFlagModificationAllowed() {
		KernelTenant currentTenant = kernelTenantOperator.getKernelTenant();
		return (kernelTenantLogic.getDefaultKernelTenant() == null && currentTenant.isTenantActive()
				&& !tenantManager.isDeactivationRequested(currentTenant.getId())) || currentTenant.isDefaultTenant();
	}
	
	@Override
	protected void createDefaultFilter(String selectedElement) {
		UUID tenantUuid = ObjectUtils.convertToUUID(selectedElement);

		if (tenantUuid != null) {
			UsableSearchFilter ksTenantIdFilter = JPAFilterHelper.createUUIDUsableSearchFilter(1,
					KernelViewConstants.VIEW_TENANTS, KernelTenant_.id, FilterConditionType.EQUALS,
					tenantUuid);
			addFilter(ksTenantIdFilter , true);
		}
		else{
			UsableSearchFilter loginIdFilter = JPAFilterHelper.createStringUsableSearchFilter(1,
					KernelViewConstants.VIEW_TENANTS, KernelTenant_.tenantId, FilterConditionType.EQUALS,
					selectedElement);
			addFilter(loginIdFilter, true);
		}

		setLogicalConnector(LogicalOperators.OR);
	}
	
	@Override
	public void removeFilters() {
		super.removeFilters();
		setSelectedTenant(DEFAULT_SELECTED);
	}

	@Override
	public String getSelectedDefault() {
		return this.getSelectedTenant();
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
		//not used
	}

	public void setDataTable(UIXTable table) {
		this.table = ComponentReference.newUIComponentReference(table);
	}

	@Override
	public UIXTable getDataTable() {
		return this.table == null ? null : this.table.getComponent();
	}

	@Override
	protected ViewConstants getViewConstant() {
		return KernelViewConstants.VIEW_TENANTS;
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
	
	private void setDefaultToAllInputParameter() {
		this.oldTenantId = null;
		kernelTenantOperator = new KernelTenantOperator();
		this.mode = EntityMode.ADD.name();
	}

	private CombinedFilter createCombinedFilter() {
		FilterCollection<UsableSearchFilter> tenantFilter = this.getFilterCollection();
		if (tenantFilter == null || tenantFilter.isEmpty()) {
			addDefaultFilter();
			tenantFilter = this.getFilterCollection();
			if (tenantFilter == null) {
				tenantFilter = new FilterCollection<>(LogicalOperators.AND);
			}
		}
		FilterCollection<InternalSearchFilter> internalFilters = new FilterCollection<>(LogicalOperators.AND);
		return new CombinedFilter(LogicalOperators.AND, internalFilters, tenantFilter);
	}
	
	private String generateCertificateOutputHeader() {
		String outputInfo = "attachment; filename=\"SSMS_%s_superadmin_certificate.p12" + "\"";
		return String.format(outputInfo, this.selectedTenantForExport.getTenantId());
	}

	public String getSelectedTenant() {
		return (this.selectedTenant == null || this.selectedTenant.isEmpty()) ? DEFAULT_SELECTED : this.selectedTenant;
	}
	
	public void setSelectedTenant(String selectedTenant) {
		this.selectedTenant = selectedTenant;
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference.newUIComponentReference(messageDisplay);
	}
	
	public boolean isLoggedAs() {
		return loggedAs;
	}

	public void setLoggedAs(boolean loggedAs) {
		this.loggedAs = loggedAs;
	}
	
	public String getMode() {
		return mode;
	}
	
	public void setMode(String mode) {
		this.mode = mode;
	}

	private void setCselectedTenantId(UUID cselectedTenantId) {
		this.cselectedTenantId = cselectedTenantId;
	}

	public void setSelectedStatisticTenantId(String selectedStatisticTenantId) {
		this.selectedStatisticTenantId = selectedStatisticTenantId;
	}

	public String getEdit() {
		return this.edit;
	}

	public void setEdit(String edit) {
		this.edit = edit;
		this.mode = this.edit;
	}
	
	public KernelTenantOperator getKernelTenantOperator() {
		return kernelTenantOperator;
	}

	public void setKernelTenantOperator(KernelTenantOperator kernelTenantOperator) {
		this.kernelTenantOperator = kernelTenantOperator;
	}

	public KernelTenant getSelectedTenantForExport() {
		return selectedTenantForExport;
	}

	public void setSelectedTenantForExport(KernelTenant selectedTenantForExport) {
		this.selectedTenantForExport = selectedTenantForExport;
	}
	
	public List<KernelTenantUtilization> getTenantStatistics() {
		return tenantStatistics;
	}

	public void setTenantStatistics(List<KernelTenantUtilization> tenantStatistics) {
		this.tenantStatistics = tenantStatistics;
	}

	protected Map<FilterColumnInfo, List<FilterItem>> getDropDownFilterMapping() {
		Map<FilterColumnInfo, List<FilterItem>> map = new LinkedHashMap<>();
		map.put(KernelJSFModule.TENANT_STATUS, tenantStatusSelectedItems);
		return map;
	}
}