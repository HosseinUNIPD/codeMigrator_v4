package com.kobil.ssms.kernel.presentation.jsf;

import java.io.Serializable;
import java.util.Iterator;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.faces.event.PhaseEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.log4j.Logger;

/**
 * main phases control bean that calls {@link PhasesListener)} functions that
 * are module specific.
 * 
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
@Named("ssmsPhaseControlBean")
@ApplicationScoped
public class SsmsPhaseControlBean implements Serializable {

	private static final Logger logger = Logger.getLogger(SsmsPhaseControlBean.class);
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Inject
	@Any
	transient Instance<PhasesListener> phaseListeners;

	public void beforePhase(PhaseEvent phaseEvent) {

		Iterator<PhasesListener> phaseListenersIT = phaseListeners.iterator();
		while (phaseListenersIT.hasNext()) {
			PhasesListener listener = phaseListenersIT.next();
			try {
				listener.beforePhase(phaseEvent);
			} catch (RuntimeException re) {
				if (logger.isDebugEnabled()) {
					logger.error(re.getMessage(),re);
				} else {
					logger.error(re.getMessage());					
				}
				throw re;
			} catch (Error e) {
				if (logger.isDebugEnabled()) {
					logger.error(e.getMessage(), e);
				} else {
					logger.error(e.getMessage());					
				}
				throw e;
			}
		}
	}

}