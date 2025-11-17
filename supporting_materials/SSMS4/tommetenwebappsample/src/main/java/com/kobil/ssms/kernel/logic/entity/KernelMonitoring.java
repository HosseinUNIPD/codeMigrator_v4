package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * The persistent class for the KERNEL_Monitoring database table.
 * 
 */
@Entity
@Table(name="kernel_monitoring")
public class KernelMonitoring extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;

	private long id;
	private Date timestamp;
	private String data;


	public KernelMonitoring() {
	}
	
	
	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy=GenerationType.AUTO, generator = "KERNELMONITORINGG1")
	@SequenceGenerator(name = "KERNELMONITORINGG1", sequenceName = "inc_kernel_monitor_id")
	public long getId() {
		return this.id;
	}
	
	public void setId(long ksId) {
		this.id = ksId;
	}

	public KernelMonitoring(Date timestamp, String data) {
		super();
		this.timestamp = timestamp;
		this.data = data;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="ks_timestamp", nullable=false )
	public Date getTimestamp() {
		return this.timestamp;
	}
	
	
	@Lob()
	@Column(name="ks_data", nullable=false )	
	public String getData() {
		return data;
	}

	public void setTimestamp(Date timestamp) {
		this.timestamp = timestamp;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelMonitoring [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("timestamp=").append(timestamp != null ? timestamp.toString():"<null>").append(", ")
		.append("data=").append(data != null ? data:"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}