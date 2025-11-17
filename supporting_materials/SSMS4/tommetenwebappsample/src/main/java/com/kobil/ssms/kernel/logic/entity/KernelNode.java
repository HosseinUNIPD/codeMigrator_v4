package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeState;


/**
 * The persistent class for the kernel_node database table.
 * 
 */
@Entity
@Table(name="kernel_node")
@Cache (usage = CacheConcurrencyStrategy.READ_ONLY)
public class KernelNode implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private KernelNodePK id;

	private String externalHostName;

	private String internalHostName;
	
	private boolean hasGossipRouter;
	
	@Column(name="ks_priority")
	private byte priority;

	@Version
	private long jpaVersion;

	@Enumerated(EnumType.STRING)
	private SsmsNodeState nodeState;

    public KernelNode() {
    }

	public KernelNodePK getId() {
		return id;
	}

	public void setId(KernelNodePK id) {
		this.id = id;
	}

	public String getExternalHostName() {
		return this.externalHostName;
	}

	public void setExternalHostName(String externalHostName) {
		this.externalHostName = externalHostName;
	}

	public String getInternalHostName() {
		return this.internalHostName;
	}

	public void setInternalHostName(String internalHostName) {
		this.internalHostName = internalHostName;
	}

	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}

	public SsmsNodeState getNodeState() {
		return this.nodeState;
	}

	public void setNodeState(SsmsNodeState nodeState) {
		this.nodeState = nodeState;
	}

	public boolean isHasGossipRouter() {
		return hasGossipRouter;
	}

	public void setHasGossipRouter(boolean hasGossipRouter) {
		this.hasGossipRouter = hasGossipRouter;
	}

	public byte getPriority() {
		return priority;
	}

	public void setPriority(byte priority) {
		this.priority = priority;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelNode [")
		.append("nodeID=").append(id.getNodeID()).append(", ")
		.append("nodeType=").append(id.getNodeType()).append(", ")
		.append("externalHostName=").append(externalHostName != null ? externalHostName:"<null>").append(", ")
		.append("internalHostName=").append(internalHostName != null ? internalHostName:"<null>").append(", ")
		.append("hasGossipRouter=").append(hasGossipRouter == true ? "true" : "false").append(", ")
		.append("priority=").append(Byte.toString(priority)).append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("nodeState=").append(nodeState != null ? nodeState.name():"<null>").append("]");
		return sb.toString();
	}
}