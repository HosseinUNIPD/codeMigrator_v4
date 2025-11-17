package com.kobil.ssms.kernel.entity;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2021-02-12T13:41:07.718+0100")
@StaticMetamodel(KernelMonitoring.class)
public class KernelMonitoring_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelMonitoring, Long> id;
	public static volatile SingularAttribute<KernelMonitoring, Date> timestamp;
	public static volatile SingularAttribute<KernelMonitoring, String> data;
}
