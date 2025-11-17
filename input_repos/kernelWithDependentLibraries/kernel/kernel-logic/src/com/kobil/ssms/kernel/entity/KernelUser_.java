package com.kobil.ssms.kernel.entity;

import javax.annotation.Generated;
import javax.persistence.metamodel.ListAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-24T14:41:19.198+0200")
@StaticMetamodel(KernelUser.class)
public class KernelUser_ extends KernelUserBase_ {
	public static volatile ListAttribute<KernelUser, KernelUserRoleMgt> userRoles;
	public static volatile ListAttribute<KernelUser, KernelUserGroup> kernelUserGroups;
}
