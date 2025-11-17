package org.example.entities;


import jakarta.inject.Inject;
import jakarta.persistence.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.application.TenantStatus;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name="kernel_tenants")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTenant implements Serializable {

    private static final long serialVersionUID = -5209553915020818983L;

    public static final String QUERY_REGION_LOGIN_ID = "query.KernelTenant.GetTenantByLoginId";
    public static final String QUERY_REGION_MASTER_TENANT = "query.KernelTenant.masterTenant";
    public static final String QUERY_REGION_DEFAULT_TENANT = "query.KernelTenant.defaultTenant";

    @Inject
    private Logger logger;

    private UUID id;
    private String tenantId;

    private String fullName;
    private String contactEmail;
    private String contactPhone;
    private boolean isShared;
    private Date createDate;
    private Date deactivateDate;
    private TenantStatus status = TenantStatus.ACTIVE;
    private boolean defaultTenant;
    private boolean master;
    private boolean suspended;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ks_id")
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    @Column(name = "shared")
    public boolean isShared() {
        return isShared;
    }

    public void setShared(boolean shared) {
        isShared = shared;
    }

    @Temporal(TemporalType.TIMESTAMP)
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Temporal(TemporalType.TIMESTAMP)
    public Date getDeactivateDate() {
        return deactivateDate;
    }

    public void setDeactivateDate(Date deactivateDate) {
        this.deactivateDate = deactivateDate;
    }

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    public TenantStatus getStatus() {
        return status;
    }

    public void setStatus(TenantStatus status) {
        this.status = status;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isDefaultTenant() {
        return defaultTenant;
    }

    public void setDefaultTenant(boolean defaultTenant) {
        this.defaultTenant = defaultTenant;
    }

    public boolean isMaster() {
        return master;
    }

    public void setMaster(boolean master) {
        this.master = master;
    }

    public boolean isSuspended() {
        return suspended;
    }

    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }

    private static final String LOG_FORMAT = "%s.%s";

}
