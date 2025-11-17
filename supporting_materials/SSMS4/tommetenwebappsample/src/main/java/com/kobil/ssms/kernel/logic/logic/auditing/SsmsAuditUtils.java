package com.kobil.ssms.kernel.logic.logic.auditing;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.util.ObjectUtils;

/**
 * This class contains all utility methods for implementing Auditing.
 * 
 * @author Tarana Desai
 *
 */
public class SsmsAuditUtils {

	private static final Logger logger = LogManager.getLogger(SsmsAuditUtils.class);
	
	private static final String MSG_ERROR_EXTRACT_DETAIL = "Error, providing details for modification.";


	private SsmsAuditUtils() {
		// hide initialization
	}

	/**
	 * This method generate audit details by comparing old and new (changed)
	 * object.
	 * 
	 * @param oldObject reference to compare against
	 * @param newObject new object to compare
	 * @return diff of old and new object or {@link #MSG_ERROR_EXTRACT_DETAIL}
	 */
	public static String getAuditDetailsByComparingObj(final Object oldObject, final Object newObject) {

		try {
			return ObjectUtils.compareObjects(oldObject, newObject);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException | SecurityException e) {
			logger.warn("Cannot generate audit details by comparing objects ", e);
		}

		return MSG_ERROR_EXTRACT_DETAIL;
	}

	/**
	 * This method generate audit details by comparing old and new (changed)
	 * object that contains list.
	 *
	 * @param oldObject reference to compare against
	 * @param newObject new object to compare
	 * @return diff of old and new object or {@link #MSG_ERROR_EXTRACT_DETAIL}
	 */
	public static String getAuditByComparingObjContainsList(final Object oldObject, final Object newObject) {

		try {
			return ObjectUtils.compareObjectsContainsList(oldObject, newObject);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException | SecurityException e) {
			logger.warn("Cannot generate audit details by comparing objects ", e);
		}

		return MSG_ERROR_EXTRACT_DETAIL;
	}
}
