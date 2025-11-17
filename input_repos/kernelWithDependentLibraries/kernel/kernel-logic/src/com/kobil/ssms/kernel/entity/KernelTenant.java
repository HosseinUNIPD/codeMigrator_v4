package com.kobil.ssms.kernel.entity;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.tenant.DefaultTenant;
import com.kobil.ssms.kernel.logic.tenant.TenantStatus;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantRuntimeException;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.Cache;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.persistence.*;

@Entity
@Table(name="kernel_tenants")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTenant implements Serializable {

	private static final long serialVersionUID = -5209553915020818983L;

	public static final String QUERY_REGION_LOGIN_ID = "query.KernelTenant.GetTenantByLoginId";
	public static final String QUERY_REGION_MASTER_TENANT = "query.KernelTenant.masterTenant";
	public static final String QUERY_REGION_DEFAULT_TENANT = "query.KernelTenant.defaultTenant";

	private static Logger logger = LogManager.getLogger(KernelTenant.class);
	
	@PostUpdate
	@PostRemove
	@PostPersist
	public void update2ndLayerCache() {

		try {
			boolean isDefaultTenantUpdated = false;
			KernelTenant currentDefaultTenant = null;
			
			try {
				currentDefaultTenant = CDIUtils.getReference(DefaultTenant.class).get();
			} catch (KernelTenantRuntimeException e) { 
				if(e.getErrorCode() == KernelTenantRuntimeException.ErrorCode.DEFAULT_TENANT_NOT_FOUND) {
					logger.warn("There is no Default-Tenant available in the system.");
				} else {
					throw e; //unexpected situation					
				}
			}
			
			if (this.isDefaultTenant()
					|| (currentDefaultTenant != null && currentDefaultTenant.getId().equals(this.getId()))) {
				isDefaultTenantUpdated = true;
				CDIUtils.getReference(DefaultTenant.class).clearLocalCache();
			}
			

			KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
			if (kernelCom != null) {
				kernelCom.triggerEvict2ndCache(KernelTenant.class, getId(), QUERY_REGION_LOGIN_ID,
						QUERY_REGION_MASTER_TENANT, QUERY_REGION_DEFAULT_TENANT);
				if (isDefaultTenantUpdated) {
					kernelCom.triggerDefaultTenantRefresh();
				}
			} else {
				logger.warn("Cache eviction and/or Def Tenant refresh failed on other nodes - no communication possible.");
			}
		} catch (LogicLayerException | RuntimeException e) {
			logger.warn("Cache eviction and/or Def Tenant refresh failed on other nodes.", e);
		}
	}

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
	
	private List<KernelEventRequest> kernelEventRequests;

	@Id
	@Column(name = "ks_id")
	@GeneratedValue(generator = "UUID")
	@GenericGenerator(
			name = "UUID",
			strategy = "org.hibernate.id.UUIDGenerator"
		)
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
	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "recipientId", referencedColumnName = "ks_id", insertable = false, updatable = false)
	public List<KernelEventRequest> getKernelEventRequests() {
		return kernelEventRequests;
	}

	public void setKernelEventRequests(List<KernelEventRequest> kernelEventRequests) {
		this.kernelEventRequests = kernelEventRequests;
	}

	private static final String LOG_FORMAT = "%s.%s";

	@Transient
	public String getMDCLogInfo() {
		return String.format(LOG_FORMAT, this.id.toString(), this.tenantId);
	}

	@Transient
	public boolean isTenantActive() {
		return status == TenantStatus.ACTIVE;
	}

}
