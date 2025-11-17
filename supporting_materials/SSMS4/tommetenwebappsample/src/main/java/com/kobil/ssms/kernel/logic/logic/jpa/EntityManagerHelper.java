package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.UsedOutsideOfCDIContext;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.logic.weld.WeldRequestContext;
import com.kobil.utils.ValidationUtils;

public class EntityManagerHelper {

	private static final Logger LOGGER = LogManager.getLogger(EntityManagerHelper.class);

	private EntityManagerHelper() {
		// do not create instances
	}

	/**
	 * Rolls back pending transaction and closes the entity manager.
	 */
	public static void close(EntityManager em) {
		if (em != null) {
			EntityTransaction transaction = em.getTransaction();
			try {
				if (transaction != null && transaction.isActive()) {
					try{
						transaction.rollback();
					} catch (Throwable t) { // swallow each exception, so following statements of calling code will be processed
						LOGGER.error("rollback failed for " + em.toString(), t);
					}
				}
			} finally {
				LOGGER.debug(() -> String.format("Closing Unmanaged EntityManager: %s", em.toString()));
				em.close();
			}
		}
	}

	public static void rollbackActiveTransaction(EntityManager em) {

		ValidationUtils.validateNotNull(em, "EntityManager must not be null");

		EntityTransaction transaction = em.getTransaction();
		if (transaction != null && transaction.isActive()) {
			try {
				transaction.rollback();
			} catch (Throwable t) { // swallow each exception, so following statements of calling code will be processed
				LOGGER.error("rollback failed for " + em.toString(), t);
			}
		}
	}

	/**
	 * instantiating an EntityManager ensures that the metamodel () is build.
	 *
	 * Uses CDI to get an @link {@link EntityManagerProducer}
	 */
	@UsedOutsideOfCDIContext
	public static void ensureMetaModelIsBuild() {

		WeldRequestContext requestContext = WeldContextUtils.activateRequestContext();

		EntityManagerProducer entityManagerProducer = CDIUtils.getReference(EntityManagerProducer.class);
		EntityManager em = null;
		try {
			em = entityManagerProducer.getUnmanagedEntitymanager();
			LOGGER.debug(String.format("Created Unmanaged EntityManager: %s", em.toString()));
		} finally {
			EntityManagerHelper.close(em);
			WeldContextUtils.deactivateRequestContext(requestContext);
		}
	}
}
