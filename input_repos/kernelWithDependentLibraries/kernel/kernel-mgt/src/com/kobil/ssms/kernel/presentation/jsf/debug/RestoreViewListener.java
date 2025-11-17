package com.kobil.ssms.kernel.presentation.jsf.debug;

import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

import org.apache.log4j.Logger;

/**
 * 
 * this class is for debug usage only
 * 
 * This class implements a listener that logs the starting point of a jsf life
 * cycle.
 * 
 * @author Christian Valentin
 * 
 */
public class RestoreViewListener implements PhaseListener {

	private static final Logger logger = Logger.getLogger(RestoreViewListener.class);

	private static final long serialVersionUID = 235751816868239385L;

	@Override
	public void afterPhase(PhaseEvent arg0) {
		// do nothing, we are only interested in the starting point
		// of this life cycle.
	}

	@Override
	public void beforePhase(PhaseEvent arg0) {
		logger.trace("### Start");
	}

	@Override
	public PhaseId getPhaseId() {
		return PhaseId.RESTORE_VIEW;
	}

}
