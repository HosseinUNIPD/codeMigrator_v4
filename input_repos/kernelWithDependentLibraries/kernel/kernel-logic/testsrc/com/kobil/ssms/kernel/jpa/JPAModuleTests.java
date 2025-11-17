package com.kobil.ssms.kernel.jpa;

import java.util.HashMap;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import com.kobil.ssms.kernel.entity.KernelUser;
import com.kobil.ssms.kernel.entity.KernelUser_;

public class JPAModuleTests {

	private static EntityManagerFactory emf;

	private static String lastContext = "";

	public static EntityManager createEntityManager(String context) {
		if ((emf == null) || (!lastContext.equals(context))) {
			HashMap<String, String> settings = new HashMap<String, String>();
			settings.put("javax.persistence.jdbc.driver",
					"com.mysql.jdbc.Driver");
			settings.put("javax.persistence.jdbc.url",
					"jdbc:mysql://localhost/ssms_db");
			settings.put("javax.persistence.jdbc.user", "root");
			settings.put("javax.persistence.jdbc.password", "root");

			// settings.put("hibernate.dialect","org.hibernate.dialect.MySQLInnoDBDialect");
			emf = Persistence.createEntityManagerFactory(context, settings);
			lastContext = context;
		}
		return emf.createEntityManager();
	}

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		createEntityManager("ssms");
		printPage("ssms");
	}

	private static void printPage(String context) {
		EntityManager em = createEntityManager(context);
		CriteriaBuilder cb = em.getCriteriaBuilder();

		CriteriaQuery<KernelUser> cq = cb.createQuery(KernelUser.class);
		Root<KernelUser> kernelUser = cq.from(KernelUser.class);
		cq.select(kernelUser);
		cq.orderBy(cb.asc(kernelUser.get(KernelUser_.uid)));

		long start = System.currentTimeMillis();
		TypedQuery<KernelUser> query = em.createQuery(cq);
		List<KernelUser> result = query.getResultList();
		System.out.println("results found: " + result.size());
		for (KernelUser user : result) {
			System.out.println(user.getUid());
		}
		long stop = System.currentTimeMillis();
		System.err.println(context + ":" + (stop - start) + "ms");
		em.close();
	}
}