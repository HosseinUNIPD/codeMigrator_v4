package com.kobil.ssms.kernel.logic.entity;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.137+0100")
@StaticMetamodel(KernelConfig.class)
public class KernelConfig_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelConfig, String> uniqueKey;
	public static volatile SingularAttribute<KernelConfig, Integer> id;
	public static volatile SingularAttribute<KernelConfig, Long> jpaVersion;
	public static volatile SingularAttribute<KernelConfig, String> key;
	public static volatile SingularAttribute<KernelConfig, String> value;
	public static volatile SingularAttribute<KernelConfig, String> moduleID;
	public static volatile SingularAttribute<KernelConfig, String> nodeID;
}
