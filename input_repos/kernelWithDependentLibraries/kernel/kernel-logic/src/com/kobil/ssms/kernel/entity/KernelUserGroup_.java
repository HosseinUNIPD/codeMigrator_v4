package com.kobil.ssms.kernel.entity;

import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.311+0100")
@StaticMetamodel(KernelUserGroup.class)
public class KernelUserGroup_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelUserGroup, KernelUserGroupPK> id;
	public static volatile SingularAttribute<KernelUserGroup, KernelGroup> kernelGroup;
	public static volatile SingularAttribute<KernelUserGroup, KernelUser> kernelUser;
	public static volatile SingularAttribute<KernelUserGroup, Long> jpaVersion;
}
