package com.kobil.ssms.kernel.presentation.b2b;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import com.kobil.ssms.kernel.logic.eventrequest.EventRequestStatus;
import com.kobil.ssms.kernel.logic.eventrequest.EventRequestType;

public class EventRequestDTO implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -7373486890154128898L;
	
	
	private UUID id;
	private EventRequestType type;
	private EventRequestStatus status;
	private Date createDate;
	private Date lastUpdate;
	private EventRequestDetails details;
	private String ownerName;
	private UUID recipientId;
	
	public EventRequestDTO(UUID id, EventRequestType type, EventRequestStatus status, Date createDate) {
		super();
		this.id = id;
		this.type = type;
		this.status = status;
		this.createDate = createDate;
	}

	public EventRequestDTO(UUID id, EventRequestType type, EventRequestStatus status, Date createDate, EventRequestDetails detail,
			String result, String ownerName, UUID recipientId, Date lastUpdate) {
		super();
		this.id = id;
		this.type = type;
		this.status = status;
		this.createDate = createDate;
		this.details = detail;

		this.ownerName = ownerName;
		this.recipientId = recipientId;
		this.lastUpdate = lastUpdate;
	}
	
	public UUID getId() {
		return id;
	}
	public void setId(UUID id) {
		this.id = id;
	}
	public EventRequestType getType() {
		return type;
	}
	public void setType(EventRequestType type) {
		this.type = type;
	}
	public EventRequestStatus getStatus() {
		return status;
	}
	public void setStatus(EventRequestStatus status) {
		this.status = status;
	}
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
	public String getOwnerName() {
		return ownerName;
	}
	public void setOwnerName(String ownerName) {
		this.ownerName = ownerName;
	}
	public UUID getRecipientId() {
		return recipientId;
	}
	public void setRecipientId(UUID recipientID) {
		this.recipientId = recipientID;
	}

	public Date getLastUpdate() {
		return lastUpdate;
	}

	public void setLastUpdate(Date lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	public EventRequestDetails getDetails() {
		return details;
	}

	public void setDetails(EventRequestDetails details) {
		this.details = details;
	}	
}