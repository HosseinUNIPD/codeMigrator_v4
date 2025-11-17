package com.kobil.ssms.kernel.logic.logic.jpa;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * This class wrap entity manager to allow only SELECT operation on DB
 * 
 * @author Emil Seytveliev
 *
 */
@RequestScoped
public class ReadonlyEntityManager implements Serializable {
	
	@Inject
	EntityManagerProducer emp;
	
	private EntityManager entityManager;
	
	@PostConstruct
	void init() {
		this.entityManager = emp.getUnmanagedEntitymanagerWithoutFilter();
	}
	
	@PreDestroy
	private void shutdown() {
		if (entityManager != null && entityManager.isOpen()) {
			this.entityManager.close();
		}
	}
	
	/**
     * Return an instance of <code>CriteriaBuilder</code> for the creation of
     * <code>CriteriaQuery</code> objects.
     * @return CriteriaBuilder instance
     * @throws IllegalStateException if the entity manager has
     *         been closed
     * @since Java Persistence 2.0
     */
	public CriteriaBuilder getCriteriaBuilder() {
		return this.entityManager.getCriteriaBuilder();
	}
	
	 /**
	 * Execute a SELECT query that returns a single result.
     * @param criteriaQuery  a criteria query object
     * @return the new query instance
     * @throws IllegalArgumentException if the criteria query is
     *         found to be invalid
     * @since Java Persistence 2.0
     */
	public <T> T getSingleResult(CriteriaQuery<T> criteriaQuery) {
		return createQuery(criteriaQuery).getSingleResult();
	}
	
	/**
	 * Execute a SELECT query that returns a single result using hints. 
	 * The hints elements may be used to specify query properties and hints. 
	 * Properties defined by this specification must be observed by the provider. 
	 * Vendor-specific hints that are not recognized by a provider must be silently ignored. 
	 * Portable applications should not rely on the standard timeout hint. 
	 * Depending on the database in use and the locking mechanisms used by the provider, this hint may or may not be observed.
     * @param criteriaQuery  a criteria query object
     * @param hints - map of hints/properties
     * @return the new query instance
     * @throws IllegalArgumentException if the criteria query is
     *         found to be invalid
     * @since Java Persistence 2.0
     */
	public <T> T getSingleResultUsingHints(CriteriaQuery<T> criteriaQuery, Map<String, Object> hints) {
		TypedQuery<T> query = createQuery(criteriaQuery);
		if (hints != null && !hints.isEmpty()) {
			for (Map.Entry<String, Object> hint : hints.entrySet()) {
				query.setHint(hint.getKey(), hint.getValue());
			}
		}
		return query.getSingleResult();
	}

	 /**
     * Execute a SELECT query and return the query results
     * as an untyped List.
     * @return a list of the results
     * @throws IllegalStateException if called for a Java
     *         Persistence query language UPDATE or DELETE statement
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws TransactionRequiredException if a lock mode other than
     *         <code>NONE</code> has been set and there is no transaction
     *         or the persistence context has not been joined to the transaction
     * @throws PessimisticLockException if pessimistic locking
     *         fails and the transaction is rolled back
     * @throws LockTimeoutException if pessimistic locking
     *         fails and only the statement is rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction 
     *         is rolled back 
     */
    public <T> List<T> getResultList(CriteriaQuery<T> criteriaQuery) {
    	return createQuery(criteriaQuery).getResultList();
    }
	
	/**
     * Find by primary key.
     * Search for an entity of the specified class and primary key.
     * If the entity instance is contained in the persistence context,
     * it is returned from there.
     * @param entityClass  entity class
     * @param primaryKey  primary key
     * @return the found entity instance or null if the entity does
     *         not exist
     * @throws IllegalArgumentException if the first argument does
     *         not denote an entity type or the second argument is 
     *         is not a valid type for that entity's primary key or
     *         is null
     */
	public <T> T find(Class<T> entityClass, Object primaryKey) {
		return this.entityManager.find(entityClass, primaryKey);
	}
	
	private <T> TypedQuery<T> createQuery(CriteriaQuery<T> criteriaQuery) {
		return this.entityManager.createQuery(criteriaQuery);
	}

	private static final AssertionError UNEXPECTED_USAGE = new AssertionError("'ReadonlyEntityManager' is intended to create query and use it to fetch data."
			+ " SSMS based Persist operations need manuel Transaction management,"
			+ " which is currently handling by EntityTransactionInterceptor but it is just intercepting Request-Scope EntityManager."
			+ " so your persist/merge operation would not do DB commit, that's why I am trying to inform you about this 'persist/merge'. ");

	public void persist(Object entity) {
		throw UNEXPECTED_USAGE;
	}

	public <T> T merge(T entity) {
		throw UNEXPECTED_USAGE;
	}

}
