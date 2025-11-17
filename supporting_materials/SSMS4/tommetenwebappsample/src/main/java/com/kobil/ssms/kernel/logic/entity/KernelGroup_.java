package com.kobil.ssms.kernel.logic.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.188+0100")
@StaticMetamodel(KernelGroup.class)
public class KernelGroup_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelGroup, Integer> groupId;
	public static volatile ListAttribute<KernelGroup, KernelUserGroup> kernelUserGroups;
	public static volatile SingularAttribute<KernelGroup, Boolean> autoGroup;
	public static volatile SingularAttribute<KernelGroup, String> groupName;
	public static volatile SingularAttribute<KernelGroup, Long> jpaVersion;
}
