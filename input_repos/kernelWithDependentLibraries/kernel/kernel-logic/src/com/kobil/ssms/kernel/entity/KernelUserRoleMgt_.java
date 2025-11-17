package com.kobil.ssms.kernel.entity;

import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.350+0100")
@StaticMetamodel(KernelUserRoleMgt.class)
public class KernelUserRoleMgt_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelUserRoleMgt, Integer> id;
	public static volatile SingularAttribute<KernelUserRoleMgt, Long> jpaVersion;
	public static volatile SingularAttribute<KernelUserRoleMgt, Integer> roleId;
	public static volatile SingularAttribute<KernelUserRoleMgt, String> uid;
	public static volatile SingularAttribute<KernelUserRoleMgt, KernelRole> kernelRole;
}
