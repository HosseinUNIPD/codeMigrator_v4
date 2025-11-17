package com.kobil.ssms.kernel.entity;

import java.util.Date;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.166+0100")
@StaticMetamodel(KernelCvcertificate.class)
public class KernelCvcertificate_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelCvcertificate, String> chr;
	public static volatile SingularAttribute<KernelCvcertificate, Date> ced;
	public static volatile SingularAttribute<KernelCvcertificate, Short> profile;
	public static volatile SingularAttribute<KernelCvcertificate, Byte> blocked;
	public static volatile SingularAttribute<KernelCvcertificate, String> car;
	public static volatile SingularAttribute<KernelCvcertificate, byte[]> cert;
	public static volatile SingularAttribute<KernelCvcertificate, byte[]> privateKey;
	public static volatile SingularAttribute<KernelCvcertificate, String> privateKeyType;
}
