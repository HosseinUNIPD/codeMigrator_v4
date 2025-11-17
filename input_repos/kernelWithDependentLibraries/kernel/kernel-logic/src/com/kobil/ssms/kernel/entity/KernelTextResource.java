package com.kobil.ssms.kernel.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.PostPersist;
import javax.persistence.PostRemove;
import javax.persistence.PostUpdate;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationLogicAbstract;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.SQLHelper;


/**
 * The persistent class for the kernel_text_resources database table.
 * 
 */
@Entity
@Table(name="kernel_text_resources")
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class KernelTextResource extends KernelTenantBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private static final Logger LOGGER = Logger.getLogger(KernelTextResource.class);
	
	public static final String QUERY_REGION = "query.kernelTextResources";
	
	private int id;

	private byte[] content;

	private String country;

	private long jpaVersion;

	private String language;

	private Date lastChange;

	private String moduleId;

	private String variant;
	
    /**
     * this field is not used
     * @deprecated this field is only hear because the definition of an entity requires the existence of this field
     */
	@SuppressWarnings("unused")
	private String uniqueKey;

    @PostUpdate
    @PostRemove
    @PostPersist
    public void update2ndLayerCache() {
    	try {
    		KernelCommunicationInterface kernelCom = CDIUtils.getReference(KernelCommunicationInterface.class);
    		if (kernelCom != null) {
    			kernelCom.triggerEvict2ndCache(KernelTextResource.class, id, QUERY_REGION);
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

		return SQLHelper.calculateUniqueKey(language, country, variant);
    }

	@Id
	@Column(name="ks_id")
	@GeneratedValue(strategy=GenerationType.AUTO, generator = "KERNELTEXTRESOURCEID")
	@SequenceGenerator(name = "KERNELTEXTRESOURCEID", sequenceName = "inc_kernel_text_resources_id")
	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Lob
	public byte[] getContent() {
		return this.content;
	}

	public void setContent(byte[] content) {
		this.content = content;
	}

	public String getCountry() {
		return this.country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	@Version
	public long getJpaVersion() {
		return this.jpaVersion;
	}

	public void setJpaVersion(long jpaVersion) {
		this.jpaVersion = jpaVersion;
	}

	public String getLanguage() {
		return this.language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getLastChange() {
		return this.lastChange;
	}

	public void setLastChange(Date lastChange) {
		this.lastChange = lastChange;
	}

	public String getModuleId() {
		return this.moduleId;
	}

	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	public String getVariant() {
		return this.variant;
	}

	public void setVariant(String variant) {
		this.variant = variant;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("KernelTextResource [")
		.append("id=").append(String.valueOf(id)).append(", ")
		.append("content=").append(content != null ? "content exists":"<null>").append(", ")
		.append("country=").append(country != null ? country:"<null>").append(", ")
		.append("jpaVersion=").append(String.valueOf(jpaVersion)).append(", ")
		.append("language=").append(language != null ? language:"<null>").append(", ")
		.append("lastChange=").append(lastChange != null ? lastChange.toString():"<null>").append(", ")
		.append("moduleId=").append(moduleId != null ? moduleId:"<null>").append(", ")
		.append("variant=").append(variant != null ? variant:"<null>").append(", ")
		.append("tenantId=").append(getKsTid() != null ? getKsTid() : "<null>").append("]");

		return sb.toString();
	}
}