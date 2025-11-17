/**
 * 
 */
package com.kobil.ssms.kernel.logic;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

import com.kobil.ssms.kernel.entity.KernelAuditing_;
import com.kobil.ssms.kernel.entity.KernelRole_;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingDTO;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingLogic;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.filter.FilterCollection;
import com.kobil.ssms.kernel.logic.filter.FilterConditionType;
import com.kobil.ssms.kernel.logic.filter.InternalSearchFilter;
import com.kobil.ssms.kernel.logic.filter.LogicalOperators;
import com.kobil.ssms.kernel.logic.filter.jpa.JPAFilterHelper;
import com.kobil.ssms.kernel.logic.filter.jpa.JPASortingColumnInfo;
import com.kobil.ssms.kernel.logic.query.SsmsQueryResultList;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.presentation.b2b.KernelAuditingFilter;
import com.kobil.ssms.kernel.presentation.b2b.KernelAuditingInfo;
import com.kobil.ssms.kernel.presentation.b2b.KernelAuditingInfoItem;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;

/**
 * @author DM KOBIL Systems GmbH
 *
 */
public class KernelAuditingWSLogicWrapper {
	
	private static final Logger logger = Logger.getLogger(KernelAuditingWSLogicWrapper.class);

	@Inject
	KernelAuditingLogic kernelAuditingLogic;

	@Inject
	@Named("kernelSettings")
	KernelSettings kernelSettings;

	/**
	 * create filter collection accordingly to KernelAuditingFilter parameter and calls the logic to fetch the list
	 * of KernelAuditings.
	 * 
	 * @param auditingFilter
	 * @return - list of found KernelAuditingInfoItem
	 * @throws KernelManagementWSFault 
	 */
	public KernelAuditingInfo getKernelAuditingItems(KernelAuditingFilter auditingFilter, JPASortingColumnInfo sortInfo) throws KernelManagementWSFault {
		FilterCollection<? extends InternalSearchFilter> cFilters = null;

		validateFilter(auditingFilter);

		setLimit(auditingFilter);

		KernelAuditingInfo auditingInfo = new KernelAuditingInfo();
		try {

			cFilters = createAuditingFilterCollection(auditingFilter);

			// We request +1 entry to check whether there are more results available.
			SsmsQueryResultList<KernelAuditingDTO> kernelAuditingList = kernelAuditingLogic.getKernelAuditingList(cFilters,
					auditingFilter.getLimit() + 1, auditingFilter.getOffset(), sortInfo);

			updateReportingFilter(auditingInfo, auditingFilter, kernelAuditingList.getResultList().size());

			List<KernelAuditingInfoItem> transformedResult = transformResultList(kernelAuditingList,
					auditingFilter.getLimit());

			// prepare result
			auditingInfo.setAuditingFilterUsed(auditingFilter);
			auditingInfo.setAuditingInfoItems(transformedResult);
		} catch (LogicLayerException e) {
			logger.warn("Failed to retrieve auditing items: ", e);
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR,
					"An error occurred, while getting the auditing entries. Detail: " + e.getMessage());
		}
		return auditingInfo;
	}

	/**
	 * creates a {@link FilterCollection} for the logic class wrapping the {@link KernelAuditingFilter} properties
	 * for search over KernelAuditing table
	 * @param auditingFilter - KernelAuditingFilter
	 * @return a FilterCollection filter according to user input
	 */
	protected FilterCollection<? extends InternalSearchFilter> createAuditingFilterCollection(KernelAuditingFilter auditingFilter) {
		FilterCollection<InternalSearchFilter> cFilters = new FilterCollection<InternalSearchFilter>(
				LogicalOperators.AND);

		// timestamp filters (from and To)
		if (auditingFilter.getFrom() != null) {
			cFilters.addFilter(JPAFilterHelper.createDateInternalSearchFilter(0, KernelAuditing_.auditTimestamp,
					FilterConditionType.GREATER_EQUALS, auditingFilter.getFrom()));
		}

		if (auditingFilter.getTo() != null) {
			cFilters.addFilter(JPAFilterHelper.createDateInternalSearchFilter(1, KernelAuditing_.auditTimestamp,
					FilterConditionType.LESSER, auditingFilter.getTo()));
		}

		// operator name filter
		if (auditingFilter.getOperatorName() != null && !auditingFilter.getOperatorName().isEmpty()) {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(2, KernelAuditing_.auditOperatorName,
						FilterConditionType.EQUALS, auditingFilter.getOperatorName()));
		}

		// action filter
		if (auditingFilter.getAuditAction() != null) {
			cFilters.addFilter(JPAFilterHelper.createNumericInternalSearchFilter(3, KernelAuditing_.auditAction,
					FilterConditionType.EQUALS, auditingFilter.getAuditAction()));
		}

		// subject filter
		if (auditingFilter.getAuditSubject() != null) {
			cFilters.addFilter(JPAFilterHelper.createNumericInternalSearchFilter(4, KernelAuditing_.auditSubject,
					FilterConditionType.EQUALS, auditingFilter.getAuditSubject()));
		}		

		// subjectId filter
		if (auditingFilter.getSubjectId() != null && !auditingFilter.getSubjectId().isEmpty()) {
			if (auditingFilter.getSubjectId().contains("*")) {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(5, KernelAuditing_.auditSubjectId,
						FilterConditionType.EQUALS, auditingFilter.getSubjectId()));
			} else {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(5, KernelAuditing_.auditSubjectId,
						FilterConditionType.IS, auditingFilter.getSubjectId()));
			}
		}
		
		// details filter
		if (auditingFilter.getDetails() != null && !auditingFilter.getDetails().isEmpty()) {
			if (auditingFilter.getDetails().contains("*")) {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(6, KernelAuditing_.auditDetails,
						FilterConditionType.EQUALS, auditingFilter.getDetails()));
			} else {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(6, KernelAuditing_.auditDetails,
						FilterConditionType.IS, auditingFilter.getDetails()));
			}
		}

		// moduleId filter
		if (auditingFilter.getModuleId() != null && !auditingFilter.getModuleId().isEmpty()) {
			if (auditingFilter.getModuleId().contains("*")) {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(7, KernelAuditing_.auditModuleId,
						FilterConditionType.EQUALS, auditingFilter.getModuleId()));
			} else {
				cFilters.addFilter(JPAFilterHelper.createStringInternalSearchFilter(7, KernelAuditing_.auditModuleId,
						FilterConditionType.IS, auditingFilter.getModuleId()));
			}
		}
		
		// operator role filter
		if (auditingFilter.getOperatorRoleId() != null) {
			cFilters.addFilter(JPAFilterHelper.createNumericInternalSearchFilter(8, KernelRole_.id, KernelAuditing_.kernelRole,
					FilterConditionType.EQUALS, auditingFilter.getOperatorRoleId()));
		}

		return cFilters;
	}

	/**
	 * Only copies n-1 entries, because we request +1 entry from the db.
	 * Transforms the internal KernelAuditingDTO into webservice object of type {@link KernelAuditingInfoItem}
	 * @param kernelAuditingList
	 * @return a list of found KernelAuditings of type {@link KernelAuditingInfoItem}
	 */
	protected List<KernelAuditingInfoItem> transformResultList(SsmsQueryResultList<KernelAuditingDTO> kernelAuditingList,
			final Integer limitUsed) {
		List<KernelAuditingInfoItem> transformedResult = new ArrayList<KernelAuditingInfoItem>();

		int counter = 1;
		for (KernelAuditingDTO dto : kernelAuditingList.getResultList()) {
			if (counter <= limitUsed) {
				// Do a deep copy
				transformedResult.add(new KernelAuditingInfoItem(dto));
				counter++;
			}
		}

		return transformedResult;
	}

	/**
	 * Update the filter upon the result.
	 * When there are more than the results as the limits value, we will set the appropriate flag and values.
	 * Set the reportingFilterUsed.
	 * 
	 * @param auditingInfo
	 * @param auditingFilter
	 * @param resultSize
	 */
	protected void updateReportingFilter(KernelAuditingInfo auditingInfo, KernelAuditingFilter auditingFilter, int resultSize) {
		if (resultSize > auditingFilter.getLimit()) {
			auditingInfo.setMoreResultsAvailable(true);

			// also calculate the offset for when coming back
			if (Integer.valueOf(0).equals(auditingFilter.getOffset())) {
				auditingFilter.setOffset(resultSize);
			} else {
				auditingFilter.setOffset(auditingFilter.getOffset() + (resultSize - 1));
			}
		} else {
			auditingInfo.setMoreResultsAvailable(false);
			auditingFilter.setOffset(0);
		}

		auditingInfo.setAuditingFilterUsed(auditingFilter);
	}

	/**
	 * If the limit sent by the customer is higher than the one defined in the KernelSettings, the limit will be reduced to KernelSettings.TableMaximumLength.
	 * 
	 * @param auditingFilter
	 */
	protected void setLimit(KernelAuditingFilter auditingFilter) {
		if (auditingFilter.getLimit() != null) {
			if (auditingFilter.getLimit() > kernelSettings.getTableMaximumLength()) {
				auditingFilter.setLimit(kernelSettings.getTableMaximumLength());
			}
		} else {
			auditingFilter.setLimit(kernelSettings.getTableMaximumLength());
		}
	}

	/**
	 * Validates whether the dates from and to are set and whether the from date is chronologically before the to date.
	 * 
	 * @param auditingFilter
	 * @throws ASMServicesWSFault
	 */
	protected void validateFilter(KernelAuditingFilter auditingFilter) throws KernelManagementWSFault {
		Date from = auditingFilter.getFrom();
		Date to = auditingFilter.getTo();

		if (from != null && to != null) {
			// We only go for at least the seconds.
			Calendar fromCal = Calendar.getInstance();
			fromCal.setTime(from);
			fromCal.set(Calendar.MILLISECOND, 0);

			Calendar toCal = Calendar.getInstance();
			toCal.setTime(to);
			toCal.set(Calendar.MILLISECOND, 0);

			if (fromCal.after(toCal)) {
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, "The filtering date from[" + from
						+ "] must be chronologically before the to[" + to + "] date.");
			}
		}

		if (auditingFilter.getOffset() == null) {
			auditingFilter.setOffset(0);
		}
	}
}
