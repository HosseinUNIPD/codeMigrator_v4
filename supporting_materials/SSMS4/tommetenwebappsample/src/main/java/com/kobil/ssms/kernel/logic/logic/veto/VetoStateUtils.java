package com.kobil.ssms.kernel.logic.logic.veto;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kobil.utils.ValidationUtils;

/**
 * utils to examine vetoactionelement by their veto state.
 * It is an extraction of code of SvmUserCertificateVetoManager to
 * - prioritize an action element
 * - state if it is allowed to do an action with this element
 *  
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
public class VetoStateUtils {

	public final static String VETO_REASON_ITEM = " - ";
	public final static String VETO_REASON_ITEM_BR = "<br>   - "; // using alt+0160 for blank spaces between br and -, to be used by html messages
	public final static String VETO_REASON_ITEM_CRLF = "\n" + VETO_REASON_ITEM; // to be used for tooltips
	
	private static Map<VetoState, Integer> priorityStateMap;
	private static Map<Integer, VetoState> priorityIdMap;

	static {
		priorityStateMap = new HashMap<VetoState, Integer>();
		priorityStateMap.put(VetoState.PERMITTED, Integer.valueOf(1));
		priorityStateMap.put(VetoState.PERMITTED_WITH_COMMENT, Integer.valueOf(2));
		priorityStateMap.put(VetoState.PROHIBITED, Integer.valueOf(3));
		
		priorityStateMap = Collections.unmodifiableMap(priorityStateMap);

		priorityIdMap = new HashMap<Integer, VetoState>();
		priorityIdMap.put(Integer.valueOf(1), VetoState.PERMITTED);
		priorityIdMap.put(Integer.valueOf(2), VetoState.PERMITTED_WITH_COMMENT);
		priorityIdMap.put(Integer.valueOf(3), VetoState.PROHIBITED);

		priorityIdMap = Collections.unmodifiableMap(priorityIdMap);
	}

	public static VetoState getHighestPriorityState(VetoActionElement<?, VetoState> vetoActionElement) {
		
		ValidationUtils.validateNotNull(vetoActionElement, "vetoActionElement must not be null");

		int maxPrio = 1;
		for (VetoRequirement<VetoState> delReq : vetoActionElement.getRequirements()) {
			maxPrio = Math.max(maxPrio, priorityStateMap.get(delReq.getType()).intValue());
		}

		return priorityIdMap.get(Integer.valueOf(maxPrio));
	}

	public static boolean isActionProhibited(VetoActionElement<?, VetoState> vetoActionElement) {

		ValidationUtils.validateNotNull(vetoActionElement, "vetoActionElement must not be null");
		
		VetoState highestPrio = getHighestPriorityState(vetoActionElement);
		assert (highestPrio != null);

		switch (highestPrio) {

			default:
			case PROHIBITED:
				return true;

			case PERMITTED:
			case PERMITTED_WITH_COMMENT:
				return false;
		}
	}
	
	public static boolean isActionProhibited(List<VetoRequirement<VetoState>> vetos) {

		ValidationUtils.validateNotNull(vetos, "vetos must not be null");

		for (VetoRequirement<VetoState> veto : vetos) {
			if (veto.getType().equals(VetoState.PROHIBITED)) {
				return true;
			}
		}

		return false;
	}
	
}
