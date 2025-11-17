package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.logic.jpa.ReadonlyEntityManager;
import com.kobil.utils.ReflectionUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;

/**
 * This class added to solve issue for HSQL database:
 *
 * if one entity manager has not closed transaction while writing to some table,
 * other entity manager(in our case readOnlyEntityManager) could not read from the same table(lock occurs).
 *
 * This class set already existed entity manager to ReadonlyEntityManager
 *
 * @author Konstantin Shchenyatskiy
 */
@RequestScoped
public class ReadonlyEntityManagerMock extends ReadonlyEntityManager {

    @Inject
    EntityManager em;

    @PostConstruct
    void init() {
        ReflectionUtils.setPrivateField(this, "entityManager", em, true);
    }
}
