package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Size;

import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;

/**
 *  The primary key class for the kernel_node database table.
 *  
 * @author Markus Alberstadt / FlexSecure GmbH
 *
 */
@Embeddable
public class KernelNodePK implements Serializable {

	private static final long serialVersionUID = 1L;

	@Size(min = 1, max = 16)
	private String nodeID;

	@Enumerated(EnumType.STRING)
	private SsmsNodeType nodeType;

	public KernelNodePK() {
	}

	public KernelNodePK(String nodeID, SsmsNodeType nodeType) {
		this.nodeID = nodeID;
		this.nodeType = nodeType;
	}

	public String getNodeID() {
		return this.nodeID;
	}

	public void setNodeID(String nodeID) {
		this.nodeID = nodeID;
	}

	public SsmsNodeType getNodeType() {
		return this.nodeType;
	}

	public void setNodeType(SsmsNodeType nodeType) {
		this.nodeType = nodeType;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nodeID == null) ? 0 : nodeID.hashCode());
		result = prime * result + ((nodeType == null) ? 0 : nodeType.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {

		if (this == obj) {
			return true;
		}

		if (obj == null) {
			return false;
		}

		if (getClass() != obj.getClass()) {
			return false;
		}

		KernelNodePK other = (KernelNodePK) obj;
		if (nodeID == null) {
			if (other.nodeID != null) {
				return false;
			}
		} else if (!nodeID.equals(other.nodeID)) {
			return false;
		}

		if (nodeType != other.nodeType) {
			return false;
		}

		return true;
	}
}
