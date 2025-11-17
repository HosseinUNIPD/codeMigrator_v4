package com.kobil.ssms.kernel.presentation.jsf;

import javax.faces.event.PhaseEvent;

/**
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
public interface PhasesListener {

	void beforePhase(PhaseEvent e);
}
