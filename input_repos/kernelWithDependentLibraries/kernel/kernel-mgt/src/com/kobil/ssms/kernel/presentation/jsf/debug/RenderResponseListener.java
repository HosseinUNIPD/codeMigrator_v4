package com.kobil.ssms.kernel.presentation.jsf.debug;

import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

import org.apache.log4j.Logger;

/**
 * this class is for debug usage only
 * 
 * This class implements a listener that logs the finishing point of a jsf life
 * cycle.
 * 
 * @author Christian Valentin
 * 
 */
public class RenderResponseListener implements PhaseListener {

	private static final Logger logger = Logger.getLogger(RenderResponseListener.class);

	private static final long serialVersionUID = 1L;

	@Override
	public void afterPhase(PhaseEvent arg0) {
		logger.info("### End");
	}

	@Override
	public void beforePhase(PhaseEvent arg0) {
		// do nothing, we are only interested in the finishing point
		// of this life cycle.

	}

	@Override
	public PhaseId getPhaseId() {
		return PhaseId.RENDER_RESPONSE;
	}

}
