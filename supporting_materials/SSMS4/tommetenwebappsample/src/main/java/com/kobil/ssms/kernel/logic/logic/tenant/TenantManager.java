package com.kobil.ssms.kernel.logic.logic.tenant;

import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.entity.KernelEventRequest_;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.entity.KernelTenant_;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.config.KernelConfigLogic;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestException;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestLogic;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.logic.eventrequest.TenantDeactivateRequest;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.licencing.LicenceService;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.permission.KnownEscape;
import com.kobil.ssms.kernel.logic.logic.permission.PermissionEscape;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.settings.config.PortalServicesConfig;
import com.kobil.ssms.kernel.logic.logic.tenant.exception.KernelTenantException;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.utils.ValidationUtils;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class TenantManager {

	private static final Logger logger = LogManager.getLogger(TenantManager.class);

	public static final String ERROR_MESSAGE_INVALID_TENANT = "Master tenant can not deactivate itself.";
	public static final String ERROR_MESSAGE_SUBTENANT = "Only Master tenant can activate other tenant.";

	@Inject
	private EntityManager em;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private SsmsAudit ssmsAudit;

	@Inject
	KernelTenantLogic kernelTenantLogic;
	
	@Inject
	EventRequestLogic eventRequestLogic;

	@Inject
	private TenantContext tenantContext;
	
	@Inject
	LicenceService licenceService;
	
	@Inject
	KernelConfigLogic kernelConfigLogic;

	@Inject
	EntityManagerProducer entityManagerProducer;

	/**
	 * Retieves list of {@link KernelTenantDto}s
	 * with their {@link EventRequestStatus#WAITING} {@link EventRequestType#TENANT_DEACTIVATE_REQUEST} {@link KernelEventRequest}s  
	 * 
	 * @param cFilters - combined filters to apply
	 * @param rangeParams - {@link RangeParams} object, containing parameters of pagination
	 * @param sortingInfo = {@link JPASortingColumnInfo} object, containing sorting column info
	 * @return {@link RangeResponse} containing <code>resultList</code> (list of {@link KernelTenantDto}s)
	 * @throws KernelTenantException
	 */
	public RangeResponse<KernelTenantDto> getTenantList(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo sortingInfo)
			throws KernelTenantException {
		ValidationUtils.validateNotNull(cFilters, "Error, filter null.");

		Integer limit = null;
		if(rangeParams != null) {
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}
		try {
			RangeResponse<KernelTenantDto> rangeResult = new RangeResponse<>();

			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Tuple> cQuery = cb.createTupleQuery();
			Root<KernelTenant> root = cQuery.from(KernelTenant.class);

			Join<KernelTenant, KernelEventRequest> eventRequestsJoin = root.join(KernelTenant_.kernelEventRequests, JoinType.LEFT);
			eventRequestsJoin.on(cb.equal(eventRequestsJoin.get(KernelEventRequest_.type), EventRequestType.TENANT_DEACTIVATE_REQUEST),
					cb.equal(eventRequestsJoin.get(KernelEventRequest_.status), EventRequestStatus.WAITING));
			cQuery.distinct(true);
			cQuery.multiselect(root, eventRequestsJoin);

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, root, cFilters, entityManagerProducer.getDBMSType());
			
			if (whereCond != null) {
				cQuery.where(whereCond);
			}

			Expression<?> expression;
			boolean ascending = true;
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(root, sortingInfo);
				ascending = sortingInfo.isAscending();
			} else {
				expression = root.get(KernelTenant_.createDate);
			}

			if(ascending) {
				cQuery.orderBy(cb.asc(expression));
			} else {
				cQuery.orderBy(cb.desc(expression));
			}

			TypedQuery<Tuple> typedQuery = em.createQuery(cQuery);

			if( rangeParams !=null) {
				typedQuery.setFirstResult(rangeParams.getFrom());
				typedQuery.setMaxResults(limit + 1);
			}

			List<Tuple> result = typedQuery.getResultList();
			
			List<KernelTenantDto> kernelTenantDtos = new ArrayList<>();
			for (Tuple tuple : result) {
				kernelTenantDtos.add(new KernelTenantDto((KernelTenant)tuple.get(0), (KernelEventRequest) tuple.get(1)));
			}

			rangeResult.setValues(kernelTenantDtos);

			return rangeResult;
		} catch (PersistenceException e) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.GENERAL_ERROR, "Failed to select tenants.", e);
		}
	}

	@Transactional
	public void suspendTenant(UUID tenantId) throws KernelTenantException {

		kernelTenantLogic.validateKsTenantId(tenantId);

		KernelTenant tenantToSuspend = em.find(KernelTenant.class, tenantId);
		if (tenantToSuspend == null) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Tenant does not found.");
		}

		if (tenantToSuspend.isSuspended()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.TENANT_SUSPENDED, "Tenant is in 'suspended' state.");
		}

		tenantToSuspend.setSuspended(true);
		em.merge(tenantToSuspend);
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSTENANT.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, tenantToSuspend.getTenantId(), "Tenant has been suspended.");
	}

	@Transactional
	public void resumeTenant(UUID tenantId) throws KernelTenantException {
		kernelTenantLogic.validateKsTenantId(tenantId);

		KernelTenant tenantToActivate = em.find(KernelTenant.class, tenantId);
		if (tenantToActivate == null) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Tenant does not found.");
		}
		if(!tenantToActivate.isSuspended()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.TENANT_ALREADY_ACTIVED, "Tenant is not in 'suspended' state.");
		}

		tenantToActivate.setSuspended(false);
		tenantToActivate = em.merge(tenantToActivate);
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSTENANT.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, tenantToActivate.getTenantId(), "Tenant has been resumed.");
	}

	@Transactional
	public UUID createTenantDeactivationRequest(UUID ksTid) throws KernelTenantException, EventRequestException {
		if (tenantContext.isSubTenant()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ACCESS,
					"Only Master tenant can use this functionality.");
		}

		if (ksTid.equals(tenantContext.getKsTenantId())) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID,
					ERROR_MESSAGE_INVALID_TENANT);
		}
		
		if (isDeactivationRequested(ksTid)) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID,
					"Tenant already has deactivation event request with status: " + EventRequestStatus.WAITING);
		}

		KernelTenant tenantToDelete = em.find(KernelTenant.class, ksTid);
		if (tenantToDelete == null) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.TENANT_NOT_FOUND, "Tenant not found");
		}

		if (tenantToDelete.getStatus().equals(TenantStatus.ACTIVE) == false) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID, "Tenant is not active.");
		}

		TenantDeactivateRequest eventRequest = new TenantDeactivateRequest();
		eventRequest.setTenantUuid(tenantToDelete.getId());
		UUID uuid = eventRequestLogic.addRequestFor(eventRequest, tenantToDelete.getId());
		return uuid;
	}

	@Transactional
	public void activateTenant(UUID subTenantId) throws KernelTenantException {

		if (tenantContext.isSubTenant()) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ACCESS,
					ERROR_MESSAGE_SUBTENANT);
		}

		KernelTenant tenantToActivate = em.find(KernelTenant.class, subTenantId);
		if (tenantToActivate == null) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.TENANT_NOT_FOUND, "Tenant not found.");
		}

		if (tenantToActivate.getId().equals(tenantContext.getKsTenantId())) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.INVALID_TENANT_ID,
					"Master tenant can not activate itself.");
		}
		
		if (cannotBeReactivatedDueToLicenceRestrictions(tenantToActivate)) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.FAILED_DUE_TO_MAX_PORTALS_RESTRICTIONS,
					"Cannot be re-activated due to max portals number restrictions.");
		}

		List<KernelEventRequest> waitingDeactivationEventRequests = eventRequestLogic.getRequestsForTenantByTypeAndStatus(
				subTenantId, EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING);
		
		if (tenantToActivate.getStatus().equals(TenantStatus.ACTIVE) && CollectionUtils.isEmpty(waitingDeactivationEventRequests)) {
			throw new KernelTenantException(KernelTenantException.ErrorCode.TENANT_ALREADY_ACTIVED, "Tenant is already active.");
		}
		
		//if we're here it means that tenant is INACTIVE or (ACTIVE but with requests to deactivate)
		//so we should make sure that
		//tenant will become/remain ACTIVE and no pending deactivation requests should remain in DB.
		
		waitingDeactivationEventRequests.forEach(eventRequestLogic::remove);
		
		tenantToActivate.setStatus(TenantStatus.ACTIVE);
		em.merge(tenantToActivate);

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSTENANT.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, tenantToActivate.getTenantId(), "Tenant status has been changed to 'ACTIVE'.");
	}

	private boolean cannotBeReactivatedDueToLicenceRestrictions(KernelTenant tenantToActivate) {
		if (PermissionEscape.isEscape(KnownEscape.ESCAPE_LICENCES) || tenantToActivate.getStatus().equals(TenantStatus.ACTIVE)) {
			logger.info("tenant is active: " + tenantToActivate.getStatus().equals(TenantStatus.ACTIVE));
			return false;
		}
		
		int maxPortalsAllowed = licenceService.getRestrictionValue(KernelModuleControl.ID,
				KernelModuleControl.RESTRICTION_MAX_PORTAL);
		if (maxPortalsAllowed == 0) {
			maxPortalsAllowed = 1;
		}
		
		List<PortalServicesConfig> portalConfigsForAllTenants = kernelConfigLogic.getPortalServicesConfigsForActiveTenants();

		int portalsTotalNumberInSSMS = portalConfigsForAllTenants.stream()
				.map(aPortalServicesConfig -> aPortalServicesConfig.getPortals().size())
				.mapToInt(Integer::intValue)
				.sum();
		
		PortalServicesConfig portalServicesConfigForInactiveTenant = kernelConfigLogic.getPortalServicesConfig(tenantToActivate.getId());
		
		logger.info("maxPortalsAllowed=" + maxPortalsAllowed + "; portalsTotalNumberInSSMS=" + portalsTotalNumberInSSMS + 
				"; portalServicesConfigForInactiveTenants=" + portalServicesConfigForInactiveTenant.getPortals().size());
		return (portalsTotalNumberInSSMS + portalServicesConfigForInactiveTenant.getPortals().size()) > maxPortalsAllowed;
	}

	public KernelTenant getCurrentTenant() {
		return em.find(KernelTenant.class, tenantContext.getKsTenantId());
	}
	
	public boolean isDeactivationRequested(UUID tenantUuid) {
		return CollectionUtils.isNotEmpty(eventRequestLogic.getRequestsForTenantByTypeAndStatus(tenantUuid,
				EventRequestType.TENANT_DEACTIVATE_REQUEST, EventRequestStatus.WAITING));
	}
	
}
