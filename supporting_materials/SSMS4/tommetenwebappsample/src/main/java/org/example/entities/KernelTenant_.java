package org.example.entities;


import org.example.application.TenantStatus;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.util.Date;
import java.util.UUID;


@StaticMetamodel(KernelTenant.class)
public class KernelTenant_ {
    public static volatile SingularAttribute<KernelTenant, UUID> id;
    public static volatile SingularAttribute<KernelTenant, String> tenantId;
    public static volatile SingularAttribute<KernelTenant, Boolean> shared;

    public static volatile SingularAttribute<KernelTenant, Date> createDate;
    public static volatile SingularAttribute<KernelTenant, TenantStatus> status;

    public static volatile SingularAttribute<KernelTenant, Boolean> defaultTenant;

    public static volatile SingularAttribute<KernelTenant, Boolean> master;
    public static volatile SingularAttribute<KernelTenant, Boolean> suspended;

    public static volatile SingularAttribute<KernelTenant, String> fullName;
    public static volatile SingularAttribute<KernelTenant, String> contactEmail;
    public static volatile SingularAttribute<KernelTenant, String> contactPhone;

    public static volatile SingularAttribute<KernelTenant, Date> deactivateDate;

}
