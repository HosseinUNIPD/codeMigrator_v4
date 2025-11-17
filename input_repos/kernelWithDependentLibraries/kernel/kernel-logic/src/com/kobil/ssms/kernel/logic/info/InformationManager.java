package com.kobil.ssms.kernel.logic.info;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.kobil.ssms.kernel.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.jpa.EntityManagerProducer;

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
