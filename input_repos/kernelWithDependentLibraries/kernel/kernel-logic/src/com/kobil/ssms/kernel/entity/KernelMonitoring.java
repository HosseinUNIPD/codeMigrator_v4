package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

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