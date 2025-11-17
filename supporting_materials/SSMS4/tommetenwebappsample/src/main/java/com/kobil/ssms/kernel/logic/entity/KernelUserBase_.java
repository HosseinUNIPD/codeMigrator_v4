package com.kobil.ssms.kernel.logic.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.293+0100")
@StaticMetamodel(KernelUserBase.class)
public class KernelUserBase_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelUserBase, String> uid;
	public static volatile SingularAttribute<KernelUserBase, String> userLoginId;
	public static volatile SingularAttribute<KernelUserBase, Long> jpaVersion;
}
