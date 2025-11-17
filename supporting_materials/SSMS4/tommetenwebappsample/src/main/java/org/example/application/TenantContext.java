package org.example.application;


import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.entities.KernelTenant;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

/**
 * This class represents the current tenant in current request context.
 *
 * @author Tarana Desai
 */
@RequestScoped
@Named
public class TenantContext implements Serializable {

    @Serial
    private static final long serialVersionUID = -3276874689801751190L;

    @Inject
    Logger logger;

    @Inject
    KernelTenantLogic kernelTenantLogic;

    public static final String MSG_TENANT_NOT_INITIALIZED = "Tenant has not been initialized in current context.";
    KernelTenant currentTenant;

    @PostConstruct
    public void startWithDefault() {
        currentTenant = kernelTenantLogic.getDefaultKernelTenant();
    }

    public void setCurrent(@Nonnull KernelTenant current) {
        this.currentTenant = current;
    }

    public UUID getKsTId() {
        return getCurrentTenant().getId();
    }

    /**
     * Returns current Tenant-ID, if it is set, otherwise throws
     * {@link KernelTenantRuntimeException}.
     *
     * @return Tenant-ID.
     * @throws KernelTenantRuntimeException if current tenant has not been
     *                                      initialized in tenant context.
     */
    public String getTenantId() {
        return getCurrentTenant().getTenantId();
    }

    /**
     *
     */
    public boolean isSuspended() {
        return getCurrentTenant().isSuspended();
    }

    private KernelTenant getCurrentTenant() {
        return currentTenant;
    }
}
