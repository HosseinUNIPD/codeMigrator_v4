package com.kobil.ssms.kernel.logic.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.logic.util.SQLHelper;


/**
 * The persistent class for the kernel_config database table.
 * 
 */
@Entity
@Table(name="kernel_config")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelConfig extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private static Logger LOGGER = LogManager.getLogger(KernelConfig.class);
	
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