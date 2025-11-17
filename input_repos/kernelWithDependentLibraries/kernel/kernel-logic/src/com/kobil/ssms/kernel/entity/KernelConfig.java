package com.kobil.ssms.kernel.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.Version;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.SQLHelper;


/**
 * The persistent class for the kernel_config database table.
 * 
 */
@Entity
@Table(name="kernel_config")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelConfig extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private static Logger LOGGER = Logger.getLogger(KernelConfig.class);
	
	public static final String QUERY_REGION = "query.kernelConfig.";

	private int id;

	private long jpaVersion;

	private String key;

	private String value;

	private String moduleID;

	private String nodeID;

	// is is not a database column
	private transient String decryptedValue;

    /**
     * this field is not used
     * @deprecated this field is only hear because the definition of an entity requires the existence of this field
     */
	@SuppressWarnings("unused")
	@Deprecated
	private String uniqueKey;
	
	@PostUpdate
	@PostRemove
	@PostPersist
	public void update2ndLayerCache() {
		try {
			KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
			if (kernelCom != null) {
				kernelCom.triggerEvict2ndCache(KernelConfig.class, id, QUERY_REGION);
			} else {
				LOGGER.warn("Evicting caches on other nodes failed - no communication possible");
			}
		} catch (LogicLayerException | RuntimeException e) {
			LOGGER.warn("Evicting caches on other nodes failed.", e);
		}
	}
    
    /**
     * calling this parameter has no effect
     * @deprecated this method is only hear because the definition of an entity requires the existence of this method
     */
    @Deprecated
    public void setUniqueKey(String uniqueKey) {
    }

	@Column(name="ks_uniqueKey", nullable=false, insertable=true, updatable=true)
    public String getUniqueKey() {
//TODO: recheck
    	return SQLHelper.calculateUniqueKey(this.getNodeID(), this.getKsTid().toString());
    }

	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy=GenerationType.AUTO, generator = "kernelConfigG1")
	@SequenceGenerator(name = "kernelConfigG1", sequenceName = "inc_kernel_config_id")
	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}

	@Column(name="ks_key")
	public String getKey() {
		return this.key;
	}

	public void setKey(String key) {
		this.key = key;
	}

   
	@Column(name="ks_value")
	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getModuleID() {
		return this.moduleID;
	}

	public void setModuleID(String moduleID) {
		this.moduleID = moduleID;
	}

	public String getNodeID() {
		return this.nodeID;
	}

	public void setNodeID(String nodeID) {
		this.nodeID = nodeID;
	}

	@Transient
	public String getDecryptedValue() {
		return decryptedValue;
	}

	@Transient
	public void setDecryptedValue(String decryptedValue) {
		this.decryptedValue = decryptedValue;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelConfig [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("key=").append(key != null ? key:"<null>").append(", ")
		.append("value=").append(value != null ? value:"<null>").append(", ")
		.append("moduleID=").append(moduleID != null ? moduleID:"<null>").append(", ")
		.append("nodeID=").append(nodeID != null ? nodeID:"<null>").append(", ")
		.append("decryptedValue=").append(decryptedValue != null ? decryptedValue:"<null>").append(",")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}