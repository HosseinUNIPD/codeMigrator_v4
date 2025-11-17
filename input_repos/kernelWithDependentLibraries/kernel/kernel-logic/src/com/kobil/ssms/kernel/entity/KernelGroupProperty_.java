package com.kobil.ssms.kernel.entity;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.213+0100")
@StaticMetamodel(KernelGroupProperty.class)
public class KernelGroupProperty_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelGroupProperty, Integer> id;
	public static volatile SingularAttribute<KernelGroupProperty, byte[]> binaryValue;
	public static volatile SingularAttribute<KernelGroupProperty, KernelGroup> kernelGroup;
	public static volatile SingularAttribute<KernelGroupProperty, Long> jpaVersion;
	public static volatile SingularAttribute<KernelGroupProperty, Date> expiresOn;
	public static volatile SingularAttribute<KernelGroupProperty, Integer> flags;
	public static volatile SingularAttribute<KernelGroupProperty, String> key;
	public static volatile SingularAttribute<KernelGroupProperty, Short> type;
	public static volatile SingularAttribute<KernelGroupProperty, String> strValue;
	public static volatile SingularAttribute<KernelGroupProperty, Integer> groupId;
	public static volatile SingularAttribute<KernelGroupProperty, Boolean> syncFlag;
}
