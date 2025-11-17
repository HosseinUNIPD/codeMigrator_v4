package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2021-02-12T13:41:07.718+0100")
@StaticMetamodel(KernelMonitoring.class)
public class KernelMonitoring_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelMonitoring, Long> id;
	public static volatile SingularAttribute<KernelMonitoring, Date> timestamp;
	public static volatile SingularAttribute<KernelMonitoring, String> data;
}
