package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:08.886+0100")
@StaticMetamodel(KernelActivationdata.class)
public class KernelActivationdata_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelActivationdata, Integer> id;
	public static volatile SingularAttribute<KernelActivationdata, Date> activationPWDNotAfter;
	public static volatile SingularAttribute<KernelActivationdata, KernelUser> kernelUser;
	public static volatile SingularAttribute<KernelActivationdata, String> activationPWD;
}
