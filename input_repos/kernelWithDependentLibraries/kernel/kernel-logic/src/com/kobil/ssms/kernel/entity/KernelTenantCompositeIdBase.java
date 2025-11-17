package com.kobil.ssms.kernel.entity;

import com.kobil.ssms.kernel.logic.tenant.TenantEntityListener;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.UUID;

@MappedSuperclass
@Access(AccessType.PROPERTY)
@FilterDef(name = "tenantFilter", parameters = { @ParamDef(name = "ks_tid", type = "uuid-binary") })
@FilterDef(name = "tenantFilterPostgreSQL", parameters = { @ParamDef(name = "ks_tid", type = "pg-uuid") })
@EntityListeners(value = TenantEntityListener.class)
public abstract class KernelTenantCompositeIdBase implements Serializable, KernelTenantBaseInterface {

	private static final long serialVersionUID = -7799249129975151784L;

	private UUID ksTid;

	@Id
	@Column(name = "ks_tid")
	public UUID getKsTid() {
		return ksTid;
	}

	public void setKsTid(UUID ksTid) {
		this.ksTid = ksTid;
	}
}
