package org.example.entities;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.io.Serializable;
import java.util.UUID;

@MappedSuperclass
@Access(AccessType.PROPERTY)
public abstract class KernelTenantBase implements Serializable {

    private static final long serialVersionUID = -7799249129975151784L;
    private UUID ksTid;

    @Column(name = "ks_tid")
    public UUID getKsTid() {
        return ksTid;
    }

    public void setKsTid(UUID ksTid) {
        this.ksTid = ksTid;
    }
}
