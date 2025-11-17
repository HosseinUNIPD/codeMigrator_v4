package com.kobil.ssms.kernel.logic.entity;

import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestType;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name="kernel_event_request")
public class KernelEventRequest implements Serializable {

	private static final long serialVersionUID = 3468549662926004942L;

	private UUID id;
	private EventRequestType type;
	private EventRequestStatus status;
	private Date createDate;
	private Date lastUpdate;
	private String data;
	private String result;
	private KernelX509Certificate owner;
	private KernelTenant ownerTenant;
	private KernelTenant recipient;
	private UUID ownerTenantId;
	private UUID recipientId;

	@PreUpdate
	public void computeLastUpdate() {
		lastUpdate = new Date();
	}

	@PrePersist
	public void computeCreateDate() {
		lastUpdate = createDate = new Date();
	}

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

	@Enumerated(EnumType.ORDINAL)
	@Column(name = "type", nullable = false, updatable = false)
	public EventRequestType getType() {
		return type;
	}

	public void setType(EventRequestType type) {
		this.type = type;
	}

	@Enumerated(EnumType.ORDINAL)
	@Column(name = "status", nullable = false)
	public EventRequestStatus getStatus() {
		return status;
	}

	public void setStatus(EventRequestStatus status) {
		this.status = status;
	}

	@Column(nullable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	@Column(nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	public Date getLastUpdate() {
		return lastUpdate;
	}

	void setLastUpdate(Date lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	@Lob
	@Column(name="ks_data", updatable = false)
	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Lob
	@Column(name="ks_result")
	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumns({
						 @JoinColumn(name = "ownerIssuerDN", referencedColumnName = "issuerDN", nullable=false, updatable = false),
						 @JoinColumn(name = "ownerCertSN", referencedColumnName = "certSN", nullable=false, updatable = false)
				 })
	public KernelX509Certificate getOwner() {
		return owner;
	}

	public void setOwner(KernelX509Certificate owner) {
		this.owner = owner;
	}

	@Column(name="ownerId", nullable = false, updatable = false)
	public UUID getOwnerTenantId() {
		return ownerTenantId;
	}

	public void setOwnerTenantId(UUID ownerTenantId) {
		this.ownerTenantId = ownerTenantId;
	}

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name = "ownerId", referencedColumnName = "ks_id", nullable=false, insertable = false, updatable = false)
	public KernelTenant getOwnerTenant() {
		return ownerTenant;
	}

	public void setOwnerTenant(KernelTenant ownerTenant) {
		this.ownerTenant = ownerTenant;
	}

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name = "recipientId", referencedColumnName = "ks_id", nullable=false, insertable = false, updatable = false)
	public KernelTenant getRecipient() {
		return recipient;
	}

	public void setRecipient(KernelTenant recipient) {
		this.recipient = recipient;
	}

	@Column(nullable = false, updatable = false)
	public UUID getRecipientId() {
		return recipientId;
	}

	public void setRecipientId(UUID recipientId) {
		this.recipientId = recipientId;
	}
	
	@Transient
	public boolean isExpired() {
		return status == EventRequestStatus.EXPIRED || status == EventRequestStatus.REJECTED_EXPIRED; 
	}
	
	@Transient
	public boolean isRejected() {
		return status == EventRequestStatus.REJECTED || status == EventRequestStatus.REJECTED_EXPIRED; 
	}

	@Override
	public String toString() {
		return "KernelEventRequest[" + "id=" + (id == null ? "<null>" : id) +
				", type=" + (type == null ? "<null>" :	type) +
				", status=" + (status == null ? "<null>" : status) +
				", createDate=" + (createDate == null ? "<null>" : createDate) +
				", data=" + (data == null ? "<null>" : data) +
				", result=" + (result == null ? "<null>" :	result) +
				", owner=" + (owner == null ? "<null>" : owner.getName() + "(" + owner.getKsTid() + ")") +
				", ownerTenant=" + (ownerTenantId == null ? "<null>" : ownerTenantId) +
				", recipient=" + (recipientId == null ? "<null>" : recipientId) + ']';
	}
}
