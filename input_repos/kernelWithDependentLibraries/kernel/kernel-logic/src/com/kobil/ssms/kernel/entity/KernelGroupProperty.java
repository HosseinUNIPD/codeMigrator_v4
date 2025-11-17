package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.persistence.Version;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.property.GroupPropertyLogic;
import com.kobil.ssms.kernel.logic.property.PropertyFlags;
import com.kobil.ssms.kernel.logic.util.CDIUtils;

/**
 * The persistent class for the kernel_group_property database table.
 * 
 */
@Entity
@Table(name = "kernel_group_property")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelGroupProperty extends KernelTenantBase implements KernelProperty, Serializable {
	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = Logger.getLogger(KernelGroupProperty.class);

	/**
	 * used for querying properties in the course of {@link GroupPropertyLogic#getProperties(Integer)}
	 */
	public static final String QUERY_REGION_GET_GROUP_PROPERTIES = "query.kernelGroupProperty";

	private int id;

	private byte[] binaryValue;

	private int groupId;

	private long jpaVersion;

	private Date expiresOn;

	private int flags;

	private boolean syncFlag;

	private String key;

	private short type;

	private String strValue;

	private byte[] decryptedBinaryValue = null;
	
	private KernelGroup kernelGroup;

	@PostUpdate
	@PostRemove
	@PostPersist
	public void update2ndLayerCache() {
		try {
			KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
			if (kernelCom != null) {
				kernelCom.triggerEvict2ndCache(KernelGroupProperty.class, id, QUERY_REGION_GET_GROUP_PROPERTIES);
			} else {
				LOGGER.warn("Evicting caches on other nodes failed - no communication possible");				
			}
		} catch (LogicLayerException | RuntimeException e) {
			LOGGER.warn("Evicting caches on other nodes failed.", e);
		}
	}

	@Id
	@Column(name = "ks_id")
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "kernelGroupPropertyG1")
	@SequenceGenerator(name = "kernelGroupPropertyG1", sequenceName = "inc_kernel_group_property_id")
	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Lob
	public byte[] getBinaryValue() {
		return this.binaryValue;
	}

	public void setBinaryValue(byte[] binaryValue) {
		this.binaryValue = binaryValue;
	}

	public int getGroupId() {
		return this.groupId;
	}

	public void setGroupId(int groupId) {
		this.groupId = groupId;
	}
	
	@ManyToOne
	@JoinColumns({
		@JoinColumn(name = "ks_tid", referencedColumnName = "ks_tid", updatable = false, insertable = false),
		@JoinColumn(name = "groupId", referencedColumnName = "groupId", nullable = true, insertable = false, updatable = false)
	})	
	public KernelGroup getKernelGroup() {
		return kernelGroup;
	}

	public void setKernelGroup(KernelGroup kernelGroup) {
		this.kernelGroup = kernelGroup;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ks_expiresOn")
	public Date getExpiresOn() {
		return this.expiresOn;
	}

	public void setExpiresOn(Date expiresOn) {
		this.expiresOn = expiresOn;
	}

	@Column(name = "ks_flags")
	public int getFlags() {
		return this.flags;
	}

	public void setFlags(int flags) {
		this.flags = flags;
	}

	@Column(name = "ks_key")
	public String getKey() {
		return this.key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	@Column(name = "ks_type")
	public short getType() {
		return this.type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Lob
	public String getStrValue() {
		return this.strValue;
	}

	public void setStrValue(String strValue) {
		this.strValue = strValue;
	}

	@Override
	@Transient
	public boolean setDecryptedValuesAndAnswer(byte[] decryptedBinaryValue) {
		if (this.decryptedBinaryValue == null) {
			this.decryptedBinaryValue = decryptedBinaryValue;
			return true;
		}
		return false;
	}

	@Override
	@Transient
	public byte[] getDecryptedBinaryValue() {
		if ((flags & PropertyFlags.VALUE_ENCRYPTED.getKey()) == PropertyFlags.VALUE_ENCRYPTED.getKey()) {
			return decryptedBinaryValue;
		} else {
			return binaryValue;
		}
	}

	@Override
	@Transient
	public boolean isDecrypted() {
		return !(this.decryptedBinaryValue == null);
	}

	@Override
	public boolean isSyncFlag() {
		return syncFlag;
	}

	@Override
	public void setSyncFlag(boolean syncFlag) {
		this.syncFlag = syncFlag;
	}

	@Override
	@Transient
	public String getGuiValue() {
		if ((flags & PropertyFlags.CONFIDENTIAL.getKey()) == PropertyFlags.CONFIDENTIAL.getKey()) {  // this is confidential
			return "***";
		}
		return strValue;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelGroupProperty [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("binaryValue=").append(binaryValue != null ? "binaryValue exists":"<null>").append(", ")
		.append("groupId=").append(String.valueOf(groupId)).append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("expiresOn=").append(expiresOn != null ? expiresOn.toString():"<null>").append(", ")
		.append("flags=").append(String.valueOf(flags)).append(", ")
		.append("syncFlag=").append(syncFlag == true ? "true" : "false").append(", ")
		.append("key=").append(key != null ? key:"<null>").append(", ")
		.append("type=").append(Short.toString(type)).append(", ")
		.append("strValue=").append(strValue != null ? strValue:"<null>").append(", ")
		.append("decryptedBinaryValue=").append(decryptedBinaryValue != null ? "decryptedBinaryValue exists":"<null>").append(", ")
		.append("kernelGroup=").append(kernelGroup != null ? "kernelGroup exists":"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}