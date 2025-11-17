package com.kobil.ssms.kernel.logic.jpa;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;

/**
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
@ApplicationScoped
public class TransactionLogic {

	@Inject
	private transient EntityManager em;

	public void enforceTransactionNotActive() throws LogicLayerException {

		EntityTransaction t = em.getTransaction();
		if (t == null) {
			return;
		}

		if (t.isActive()) {
			throw new LogicLayerException(KernelErrorCodes.INTERNAL_SERVER_ERROR, "transaction is already active");
		}

		return;
	}
}
