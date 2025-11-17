package com.kobil.ssms.kernel.entity;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.332+0100")
@StaticMetamodel(KernelUserProperty.class)
public class KernelUserProperty_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelUserProperty, Integer> id;
	public static volatile SingularAttribute<KernelUserProperty, byte[]> binaryValue;
	public static volatile SingularAttribute<KernelUserProperty, Long> jpaVersion;
	public static volatile SingularAttribute<KernelUserProperty, Date> expiresOn;
	public static volatile SingularAttribute<KernelUserProperty, Integer> flags;
	public static volatile SingularAttribute<KernelUserProperty, String> key;
	public static volatile SingularAttribute<KernelUserProperty, Short> type;
	public static volatile SingularAttribute<KernelUserProperty, String> uid;
	public static volatile SingularAttribute<KernelUserProperty, KernelUser> kernelUser;
	public static volatile SingularAttribute<KernelUserProperty, String> strValue;
	public static volatile SingularAttribute<KernelUserProperty, Boolean> syncFlag;
}
