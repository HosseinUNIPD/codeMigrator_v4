package com.kobil.ssms.kernel.entity;

import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.237+0100")
@StaticMetamodel(KernelRole.class)
public class KernelRole_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelRole, Integer> id;
	public static volatile SingularAttribute<KernelRole, String> role;
	public static volatile SingularAttribute<KernelRole, Boolean> active;
	public static volatile SingularAttribute<KernelRole, Long> jpaVersion;
	public static volatile SingularAttribute<KernelRole, Boolean> systemRole;
	public static volatile SingularAttribute<KernelRole, Boolean> accessToAllUsers;
}
