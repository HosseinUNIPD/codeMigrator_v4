package com.kobil.ssms.kernel.logic.logic.info;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import com.kobil.ssms.kernel.logic.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.logic.jpa.EntityManagerProducer;

/**
 * This class provides functions to generate data displayed in the SSMS
 * Administration -> Information view
 * 
 * @author Christian Valentin
 * 
 */
@ApplicationScoped
public class InformationManager {

	@Inject
	EntityManager em;

	@Inject
	EntityManagerProducer emp;

	/**
	 * Returns the currently used data base type {mysql, mssql}
	 * 
	 * @return data base type
	 */
	public String getDataBaseType() {
		return emp.getDBMSType().name();
	}

	/**
	 * Returns a list of KernelVersion entities, that contain all kernel schema
	 * versions stored in the data base.
	 * 
	 * @return
	 */
	public List<KernelVersion> getKernelSchemaVersions() {

		CriteriaBuilder builder = em.getCriteriaBuilder();
		CriteriaQuery<KernelVersion> criteria = builder.createQuery(KernelVersion.class);

		Root<KernelVersion> kernelVersionRoot = criteria.from(KernelVersion.class);
		criteria.select(kernelVersionRoot);

		return em.createQuery(criteria).getResultList();
	}
}
