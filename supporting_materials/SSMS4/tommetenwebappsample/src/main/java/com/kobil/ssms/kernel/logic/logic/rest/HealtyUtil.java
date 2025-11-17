package com.kobil.ssms.kernel.logic.logic.rest;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerHelper;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;

@ApplicationScoped
public class HealtyUtil implements Serializable{
	
	private static final Logger logger = LogManager.getLogger(HealtyUtil.class);

	private static final long serialVersionUID = -1178840608475525539L;
	
	@Inject
	private EntityManagerProducer emp;
	
	/**
	 * 2nd step: Implement readiness checks
	 * readiness does not care about liveness checks! (pods will be restarted anyways, if they are not alive)
	 * readiness means that external components are available (alive!) that are required to operate. In SSMS,
	 * these are:
	 *  -- Database (--> find out how to check database state; kernel)
	 *     --> Simply do a select to the database (I guess it can even be "select 1")
	 *  -- later on check REDIS being available
	 *  -- others?
	 * 
	 */
	public boolean isReady() {
		
		if (emp == null) {
			return false;
		}

		EntityManager emlocal = null;

		try {
			emlocal = emp.getUnmanagedEntitymanagerWithoutFilter();
			Query booleanQuery = emlocal.createNativeQuery(emp.getDatabaseTestQuery());
			
			Object result = booleanQuery.getSingleResult();
			if (result instanceof BigInteger) {
				if ((((BigInteger) result).intValue()) == 1) {
					return true;
				}
			}else if (result instanceof Integer) {
				if ((((Integer) result).intValue()) == 1) {
					return true;
				}
			}else if (result instanceof BigDecimal) {
				if ((((BigDecimal) result).intValue()) == 1) {
					return true;
				}
			}
			
		} catch (PersistenceException e) {
			logger.warn("can't retrieve query from db", e);
			return false;
		} catch (Exception e) {
			logger.warn("can't retrieve query from db", e);
			return false;
		} finally {
			EntityManagerHelper.close(emlocal);
		}

		return false;
	}

}
