package com.kobil.ssms.kernel.logic.logic.eventrequest;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;
import com.kobil.ssms.kernel.logic.entity.KernelEventRequest_;
import com.kobil.ssms.kernel.logic.entity.KernelX509Certificate;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingAction;
import com.kobil.ssms.kernel.logic.logic.auditing.KernelAuditingSubject;
import com.kobil.ssms.kernel.logic.logic.auditing.SsmsAudit;
import com.kobil.ssms.kernel.logic.logic.exception.WrongArgumentException;
import com.kobil.ssms.kernel.logic.logic.filter.CombinedFilter;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory;
import com.kobil.ssms.kernel.logic.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.logic.jpa.transaction.Transactional;
import com.kobil.ssms.kernel.logic.logic.modules.KernelModuleControl;
import com.kobil.ssms.kernel.logic.logic.pagination.RangeParams;
import com.kobil.ssms.kernel.logic.logic.permission.UserSession;
import com.kobil.ssms.kernel.logic.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.logic.tenant.MasterTenant;
import com.kobil.ssms.kernel.logic.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;
import com.kobil.ssms.kernel.logic.presentation.b2b.OrderResult;
import com.kobil.ssms.kernel.logic.presentation.b2b.RangeResponse;
import com.kobil.utils.ValidationUtils;

@ApplicationScoped
public class EventRequestLogic {

	@Inject
	private EntityManager em;

	@Inject
	@Named("kernelSettings")
	private KernelSettings kernelSettings;

	@Inject
	private SsmsAudit ssmsAudit;

	@Inject
	private TenantContext tenantContext;

	@Inject
	private MasterTenant masterTenant;

	@Inject
	private UserSession userSession;

	@Inject
	EntityManagerProducer entityManagerProducer;

	private static final Logger logger = LogManager.getLogger(EventRequestLogic.class);
	
	public RangeResponse<KernelEventRequest> getRequestsWithAssociations(CombinedFilter cFilters, RangeParams rangeParams, JPASortingColumnInfo jpaSortingColumnInfo)
			throws EventRequestException {
		
		RangeResponse<KernelEventRequest> rangeResult = new RangeResponse<>();		
		List<KernelEventRequest> eventRequestList = new ArrayList<>();
		
		RangeResponse<UUID> ssmsListQueryResult = getRequestsIds(cFilters, false, rangeParams, jpaSortingColumnInfo);
		List<UUID> eventRequestsUuids = ssmsListQueryResult.getValues();
		rangeResult.setOrder(ssmsListQueryResult.getOrder());
		
		rangeResult.setValues(eventRequestList);
		if(CollectionUtils.isEmpty(eventRequestsUuids)) {
			return rangeResult;
		}
		
		rangeResult.setMoreExist(ssmsListQueryResult.isMoreExist()!=null ? ssmsListQueryResult.isMoreExist() : false);
		
		final AtomicInteger counter = new AtomicInteger();

		final Collection<List<UUID>> idsPartitioned = eventRequestsUuids.stream()
		    .collect(Collectors.groupingBy(it -> counter.getAndIncrement() / Constants.MAX_NUM_OF_EXPRESSIONS_IN_CLAUSE))
		    .values();
		
		for (List<UUID> uuidsBatch: idsPartitioned) {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<KernelEventRequest> cQuery = cb.createQuery(KernelEventRequest.class);
			Root<KernelEventRequest> kernelEventRequestRoot = cQuery.from(KernelEventRequest.class);
			
			kernelEventRequestRoot.fetch(KernelEventRequest_.owner);
			kernelEventRequestRoot.fetch(KernelEventRequest_.ownerTenant);
			kernelEventRequestRoot.fetch(KernelEventRequest_.recipient);
			
			cQuery.where(kernelEventRequestRoot.get(KernelEventRequest_.id).in(uuidsBatch));
			
			Expression<?> expression;
			boolean ascesing = false;
			
			if(jpaSortingColumnInfo != null) {
				expression = JPAFilterFactory.getExpression(kernelEventRequestRoot, jpaSortingColumnInfo);
				ascesing = jpaSortingColumnInfo.isAscending();
			} else {				
				expression = kernelEventRequestRoot.get(KernelEventRequest_.createDate);
			}
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
			TypedQuery<KernelEventRequest> typedQuery = em.createQuery(cQuery);
			
			eventRequestList.addAll(typedQuery.getResultList());
		}
		
		return rangeResult;
	}

	private RangeResponse<UUID> getRequestsIds(CombinedFilter cFilters, boolean getAll, RangeParams rangeParams, JPASortingColumnInfo sortingInfo)
			throws EventRequestException {

		ValidationUtils.validateNotNull(cFilters, "Error, filter null.");
		
		Integer limit = null;
		if(rangeParams != null) { 
			rangeParams.validate();
			limit = rangeParams.getLimit();
		}	
		RangeResponse<UUID> rangeResult = new  RangeResponse<>();
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<UUID> cQuery = cb.createQuery(UUID.class);
			Root<KernelEventRequest> kernelEventRequestRoot = cQuery.from(KernelEventRequest.class);

			kernelEventRequestRoot.join(KernelEventRequest_.ownerTenant);
			kernelEventRequestRoot.join(KernelEventRequest_.recipient);
			kernelEventRequestRoot.join(KernelEventRequest_.owner);

			Predicate whereCond = JPAFilterFactory.getFilterPredicates(cb, kernelEventRequestRoot, cFilters, entityManagerProducer.getDBMSType());

			Predicate filter = cb.or(cb.equal(kernelEventRequestRoot.get(KernelEventRequest_.recipientId), tenantContext.getKsTenantId()),
					cb.equal(kernelEventRequestRoot.get(KernelEventRequest_.ownerTenantId), tenantContext.getKsTenantId()));

			if (whereCond != null) {
				filter = cb.and(filter, whereCond);
			}

			cQuery.select(kernelEventRequestRoot.get(KernelEventRequest_.id));
			cQuery.where(filter);
			
			Expression<?> expression;
			boolean ascesing = false;
			
			if(sortingInfo != null) {
				expression = JPAFilterFactory.getExpression(kernelEventRequestRoot, sortingInfo);
				ascesing = sortingInfo.isAscending();
			} else {				
				expression = kernelEventRequestRoot.get(KernelEventRequest_.lastUpdate);
				OrderResult order = new OrderResult("createDate", ascesing);
				rangeResult.setOrder(order);
			}
	
			if(ascesing) {
				cQuery.orderBy(cb.asc(expression));
			} else { 
				cQuery.orderBy(cb.desc(expression));
			}
			
			TypedQuery<UUID> typedQuery = em.createQuery(cQuery);
			
			if (!getAll) {
				typedQuery.setMaxResults(kernelSettings.getTableMaximumLength());
			}
			
			if( rangeParams !=null) {
				typedQuery.setFirstResult(rangeParams.getFrom());
				typedQuery.setMaxResults(limit + 1);
			}
			
			List<UUID> result = typedQuery.getResultList();

			if( rangeParams !=null && result != null && result.size() > limit) {
				rangeResult.setMoreExist(true);
				result.remove(limit.intValue());
			}
			rangeResult.setValues(result);

			return rangeResult;
		} catch (PersistenceException e) {
			throw new EventRequestException(EventRequestException.ErrorCode.GENERAL_ERROR, "Failed to select requests.",
					e);
		}
	}

	/**
	 *	Return number of event requests for tenant recipient in {@code tenantContext}
	 *	for selected {@code eventRequestStatus}.
	 *
	 * @param eventRequestStatus - status of requests
	 * @return number of event requests
	 */
	public long getRequestsNumberByStatus(EventRequestStatus eventRequestStatus) {
		CriteriaBuilder cb = em.getCriteriaBuilder();

		CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);

		Root<KernelEventRequest> kernelEventRequestRoot = cQuery.from(KernelEventRequest.class);

		cQuery.select(cb.count(kernelEventRequestRoot.get(KernelEventRequest_.id)));

		Predicate filter = cb.and(cb.equal(kernelEventRequestRoot.get(KernelEventRequest_.recipientId),
				tenantContext.getKsTenantId()),
				cb.equal(kernelEventRequestRoot.get(KernelEventRequest_.status), eventRequestStatus));

		cQuery.where(filter);

		return em.createQuery(cQuery).getSingleResult();
	}
	
	public List<KernelEventRequest> getRequestsForTenantByTypeAndStatus(UUID tenantUuid, EventRequestType type, EventRequestStatus status) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelEventRequest> criteriaQuery = cb.createQuery(KernelEventRequest.class);

		Root<KernelEventRequest> root = criteriaQuery.from(KernelEventRequest.class);
		CriteriaQuery<KernelEventRequest> select = criteriaQuery.select(root);
		Predicate typePredicate = cb.equal(root.get(KernelEventRequest_.type), type);
		Predicate statusPredicate = cb.equal(root.get(KernelEventRequest_.status), status);
		Predicate forMePredicate = cb.equal(root.get(KernelEventRequest_.recipientId), tenantUuid);
		select.where(cb.and(forMePredicate, statusPredicate, typePredicate));
		criteriaQuery.orderBy(cb.asc(root.get(KernelEventRequest_.createDate)));
		return em.createQuery(criteriaQuery).getResultList();
	}

	public KernelEventRequest getRequest(UUID requestId) throws WrongArgumentException {
		if (requestId == null) {
			throw new WrongArgumentException("Event request id is null");
		}

		return em.find(KernelEventRequest.class, requestId);
	}
	
	/**
	 * Creates an event request for specific tenant to review.
	 * 
	 * @param eventRequestData - DTO with details of the request
	 * @param recipientUuid - {@link UUID} of tenant-recipient
	 * @return - id of {@link KernelEventRequest} created in DB.
	 * @throws EventRequestException
	 */
	@Transactional
	public UUID addRequestFor(EventRequest eventRequestData, UUID recipientUuid) throws EventRequestException {

		if(eventRequestData == null){
			throw new IllegalArgumentException("EventRequest must not be null");
		}

		KernelX509Certificate owner = userSession.getOperator();

		KernelEventRequest kernelEventRequest = new KernelEventRequest();
		kernelEventRequest.setStatus(EventRequestStatus.WAITING);
		kernelEventRequest.setType(EventRequestType.valueOf(eventRequestData));
		kernelEventRequest.setOwner(owner);
		kernelEventRequest.setOwnerTenantId(tenantContext.getKsTenantId());
		kernelEventRequest.setRecipientId(recipientUuid);

		try {
			kernelEventRequest.setData(marshall(eventRequestData));
		} catch (JAXBException e) {
			logger.error("Could not marshall request data:", e);
			throw new EventRequestException(
					"Incorrect event request data for type " + EventRequestType.valueOf(eventRequestData));
		}

		em.persist(kernelEventRequest);

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSEVENTREQUEST.getKey(), KernelAuditingAction.SSMSADD.getKey(),
				KernelModuleControl.ID, kernelEventRequest.getType().name(),
				String.format("Event request[ID=%s,TYPE=%s] was added.", kernelEventRequest.getId(),
						kernelEventRequest.getType()));

		return kernelEventRequest.getId();
	}

	/**
	 * Creates an event request for MASTER tenant.
	 * 
	 * @param eventRequestData - DTO with details of the request
	 * @return - id of {@link KernelEventRequest} created in DB.
	 * @throws EventRequestException
	 */
	@Transactional
	public UUID addRequest(EventRequest eventRequestData) throws EventRequestException {
		return addRequestFor(eventRequestData, masterTenant.getKsTenantId());
	}

	@Transactional
	public void updateRequest(UUID id, EventRequestStatus status, EventRequestResult result)
			throws EventRequestException, WrongArgumentException {

		KernelEventRequest kernelEventRequest = getRequest(id);
		if (kernelEventRequest == null) {
			throw new EventRequestException(EventRequestException.ErrorCode.NOT_FOUND, "Event request not found for id:" + id);
		}

		EventRequestStatus prevStatus = kernelEventRequest.getStatus();
		if(status != null) {
			kernelEventRequest.setStatus(status);
		}

		try {
			kernelEventRequest.setResult(marshall(result));
		} catch (JAXBException e) {
			logger.error("Could not marshall result data:", e);
			throw new EventRequestException("Incorrect event result data for type " + kernelEventRequest.getType());
		}

		em.merge(kernelEventRequest);

		ssmsAudit.doAudit(KernelAuditingSubject.SSMSEVENTREQUEST.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, kernelEventRequest.getType().name(),
				String.format("Event request[ID=%s,TYPE=%s] was updated. ", kernelEventRequest.getId(), kernelEventRequest.getType())
						+ (status == null ?	String.format("Status: %s.", prevStatus) : String.format("Status was changed from %s to %s.", prevStatus, status))
						+ (result == null ? "" : " Result was changed."));
	}

	private static String marshall(final Object marshallObject) throws JAXBException {
		if (marshallObject == null) {
			return null;
		}
		StringWriter writer = new StringWriter(1024);
		JAXBContext jc = JAXBContext.newInstance(marshallObject.getClass());
		Marshaller marshaller = jc.createMarshaller();
		marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
		marshaller.marshal(marshallObject, writer);
		return writer.getBuffer().toString();
	}

	@Transactional
	public void remove(KernelEventRequest kernelEventRequest) {
		em.remove(kernelEventRequest);
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSEVENTREQUEST.getKey(), KernelAuditingAction.SSMSREMOVE.getKey(),
				KernelModuleControl.ID, kernelEventRequest.getType().name(),
				String.format("Event request[ID=%s,TYPE=%s] was removed.", kernelEventRequest.getId(),
						kernelEventRequest.getType()));
	}
	
	@Transactional
	public void setExpired(KernelEventRequest kernelEventRequest) {
		kernelEventRequest.setStatus(kernelEventRequest.getStatus() == EventRequestStatus.REJECTED
				? EventRequestStatus.REJECTED_EXPIRED
				: EventRequestStatus.EXPIRED);
		em.merge(kernelEventRequest);
		ssmsAudit.doAudit(KernelAuditingSubject.SSMSEVENTREQUEST.getKey(), KernelAuditingAction.SSMSMODIFY.getKey(),
				KernelModuleControl.ID, kernelEventRequest.getType().name(),
				String.format("Event request[ID=%s,TYPE=%s] was marked as %s.", kernelEventRequest.getId(),
						kernelEventRequest.getType(), kernelEventRequest.getStatus()));
	}

	public List<KernelEventRequest> getEventsOlderThanDays(int eventRequestsExpirationPeriodDays,
			EventRequestStatus... statuses) {
		Calendar calendar = (Calendar) GregorianCalendar.getInstance().clone();
		calendar.add(Calendar.DATE, -eventRequestsExpirationPeriodDays);
		Date dateInPast = calendar.getTime();
		logger.info("dateInPast is: {}", dateInPast);
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<KernelEventRequest> criteriaQuery = cb.createQuery(KernelEventRequest.class);

		Root<KernelEventRequest> root = criteriaQuery.from(KernelEventRequest.class);
		CriteriaQuery<KernelEventRequest> select = criteriaQuery.select(root);
		
		Predicate statusPredicate = statuses.length > 0
				? root.get(KernelEventRequest_.status).in(Arrays.asList(statuses))
				: null;
		Predicate datePredicate = cb.lessThan(root.get(KernelEventRequest_.lastUpdate), dateInPast);
		
		Predicate predicate = statusPredicate != null ? cb.and(statusPredicate, datePredicate) : datePredicate;
		
		select.where(predicate);
		return em.createQuery(criteriaQuery).getResultList();
	}

}