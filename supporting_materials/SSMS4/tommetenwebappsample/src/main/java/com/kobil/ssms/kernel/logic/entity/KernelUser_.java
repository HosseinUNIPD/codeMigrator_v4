package com.kobil.ssms.kernel.logic.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-24T14:41:19.198+0200")
@StaticMetamodel(KernelUser.class)
public class KernelUser_ extends KernelUserBase_ {
	public static volatile ListAttribute<KernelUser, KernelUserRoleMgt> userRoles;
	public static volatile ListAttribute<KernelUser, KernelUserGroup> kernelUserGroups;
}
