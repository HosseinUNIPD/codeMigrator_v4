package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import com.kobil.ssms.kernel.logic.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;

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
