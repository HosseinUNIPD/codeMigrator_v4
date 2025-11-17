package com.kobil.ssms.kernel.logic.logic.util;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import jakarta.enterprise.context.spi.CreationalContext;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.enterprise.inject.spi.CDI;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * this class contains some functions used for containers, that do not support
 * CDI completely. F.e. Tomcat6 does not support injection into ServletListeners
 * or JAX-WS webservices, because Tomcat does give CDI (Weld) a chance to
 * delegate object creation to CDI.
 * 
 * @author Emanuel Galea
 * 
 */
public class CDIUtils {

	private static BeanManager cuCompatBeanManager;

	public static void setBeanManager(BeanManager beanManager) {
		CDIUtils.cuCompatBeanManager = beanManager;
	}

	private CDIUtils() {
	}

	public static BeanManager getBeanManager() {		
		if (cuCompatBeanManager != null) {
			return cuCompatBeanManager;
		}
		
		BeanManager beanManager;
		try {
			beanManager = CDI.current().getBeanManager();
			if (beanManager != null) {
				return beanManager;
			}
		} catch (Throwable t) {
			// gave it a try, continue with old strategy
		}

		// get the BeanManager from JNDI (tomcat: java:comp/env/BeanManager)
		try {
			beanManager = InitialContext.doLookup("java:comp/env/BeanManager");
		} catch (NamingException e) {
			try {
				beanManager = InitialContext.doLookup("java:comp/BeanManager");
			} catch (NamingException e1) {
				throw new RuntimeException("Unable to access BeanManager instance", e);
			}
		}

		return beanManager;
	}

	/**
	 * Injects using CDIUtils, if and only if reference is <code>null</code>. reference will be returned otherwise.
	 * 
	 * @param theClass to be injected
	 * @param reference holding the reference (required for null-checking)
	 * @return reference (created, if <code>null</code> beforehand)
	 */
	public static <T> T selfInject(Class<T> theClass, T reference) {
		if (reference == null) {
			return CDIUtils.getReference(theClass);
		} else {
			return reference;
		}
	}

	
	/**
	 * get CDI managed Bean reference with given qualifier annotations
	 * @param clazz Class of the bean to get a reference of
	 * @param annotations qualifiers (if omitted, @Default will be used)
	 */
	public static <T> T getReference(Class<T> clazz, Annotation... annotations) {
		BeanManager beanManager = getBeanManager();

		Set<Bean<?>> beans = beanManager.getBeans(clazz, annotations);
		if (beans.size() == 0) {
			throw new RuntimeException("could not find implementation for "
					+ clazz.getName() + " annotated with " + Arrays.asList(annotations));
		}
		@SuppressWarnings("unchecked")
		Bean<T> bean = (Bean<T>) beans.iterator().next();
		CreationalContext<T> context = beanManager
				.createCreationalContext(bean);
		@SuppressWarnings("unchecked")
		T beanReference = (T) beanManager.getReference(bean, clazz, context);
		return beanReference;
	}
	
	@SuppressWarnings("unchecked")
	public static <T> List<T> getReferences(final Class<T> type, Annotation... annotations) {
		BeanManager beanManager = getBeanManager();
        List<T> result = new ArrayList<T>();
        for (Bean<?> bean : beanManager.getBeans(type,annotations)) {
			CreationalContext<T> context = (CreationalContext<T>) beanManager.createCreationalContext(bean);
            if (context != null) {
                result.add((T) beanManager.getReference(bean, type, context));
            }
        }
        return result;
    }
}
