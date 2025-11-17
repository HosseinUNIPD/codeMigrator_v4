package com.kobil.ssms.kernel.logic.logic.jpa.transaction;

import java.lang.reflect.Method;
import java.util.Deque;

import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Interceptor for database transaction
 * 
 * @author tdesai
 * @author mhartl
 * 
 */
@Interceptor
@Transactional
public class EntityTransactionInterceptor {

	private static final Logger logger = LogManager.getLogger(EntityTransactionInterceptor.class);

	@Inject
	EntityManager em;

	@Inject
	Deque<Method> methodStack;

	@Inject
	Event<Method> methodEvent;

	@AroundInvoke
	public Object aroundInvoke(InvocationContext ic) throws Exception {

		boolean firstInterceptorInChain = methodStack.isEmpty();
		Method method = ic.getMethod();
		EntityTransaction transaction = em.getTransaction();

		logger.trace(() -> String.format(
				"aroundInvokeBegin in %s.%s, transactionInstance: %d, transactionActive: %b, firstInterceptorInChain: %b, "
						+ "methodStack: %s",
				method.getDeclaringClass().getName(), method.getName(), transaction.hashCode(), transaction.isActive(),
				firstInterceptorInChain, methodStack));
		try {
			methodStack.push(method);
			if (firstInterceptorInChain) {
				// is transaction already active?
				if (transaction.isActive()) {
					throw new RuntimeException(
							"first interceptor in chain - but transaction already active before method invocation");
				}

				transaction.begin();

			}
			logger.trace(() -> String.format(
					"before proceed in %s.%s, transactionInstance: %d, transactionActive: %b, rollbackOnly: %b, "
							+ "firstInterceptorInChain: %b, methodStack: %s",
					method.getDeclaringClass().getName(), method.getName(), em.getTransaction().hashCode(),
					transaction.isActive(), transaction.getRollbackOnly(), firstInterceptorInChain, methodStack));

			final Object result = ic.proceed();

			logger.trace(() -> String.format(
					"after proceed in %s.%s, transactionInstance: %d, transactionActive: %b, rollbackOnly: %b, "
							+ "firstInterceptorInChain: %b, methodStack: %s",
					method.getDeclaringClass().getName(), method.getName(), em.getTransaction().hashCode(),
					transaction.isActive(), transaction.getRollbackOnly(), firstInterceptorInChain, methodStack));

			if (firstInterceptorInChain) {
				if (transaction.isActive()) {
					transaction.commit();

					logger.trace(() -> String.format(
							"after commit in %s.%s, transactionInstance: %d, transactionActive: %b, "
									+ "firstInterceptorInChain: %b, methodStack: %s",
							method.getDeclaringClass().getName(), method.getName(), transaction.hashCode(),
							transaction.isActive(), firstInterceptorInChain, methodStack));

					methodEvent.fire(ic.getMethod());
				} else {
					logger.debug(
							"first interceptor in chain - but transaction not active any more after method invocation");
				}
			}

			return result;

		} catch (Exception e) {

			logger.debug(() -> String.format(
					"exception in %s.%s, transactionInstance: %d, transactionActive: %b, rollbackOnly: %b, "
							+ "firstInterceptorInChain: %b, methodStack: %s",
					method.getDeclaringClass().getName(), method.getName(), transaction.hashCode(),
					transaction.isActive(), (transaction.isActive() ? transaction.getRollbackOnly() : ""),
					firstInterceptorInChain, methodStack));

			if (transaction.isActive()) {
				try {
					transaction.rollback();

					logger.debug(() -> String.format(
							"transaction rollback in %s.%s, transactionInstance: %d, transactionActive: %b, "
									+ "firstInterceptorInChain: %b, methodStack: %s",
							method.getDeclaringClass().getName(), method.getName(), transaction.hashCode(),
							transaction.isActive(), firstInterceptorInChain, methodStack));
				} catch (PersistenceException pe) {
					logger.error("failed rollback in " + method.getDeclaringClass().getName() + "." + method.getName()
							+ ", transactionInstance: " + transaction.hashCode() + ", transactionActive: "
							+ transaction.isActive() + ", firstInterceptorInChain: " + firstInterceptorInChain
							+ ", methodStack :" + methodStack);
				}
			}
			throw e;
		} finally {
			logger.trace(() -> String.format(
					"finally in %s.%s, transactionInstance: %d, transactionActive: %b, rollbackOnly: %b"
							+ "firstInterceptorInChain: %b, methodStack: %s",
					method.getDeclaringClass().getName(), method.getName(), transaction.hashCode(),
					transaction.isActive(), (transaction.isActive() ? transaction.getRollbackOnly() : ""), firstInterceptorInChain, methodStack));
			if (!methodStack.isEmpty()) {
				Method m = methodStack.pop();
				if (m != method) {
					logger.warn("Async event occured - removed " + m + " instead of " + method);
				}
			}
		}
	}
}