package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.272+0100")
@StaticMetamodel(KernelTextResource.class)
public class KernelTextResource_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelTextResource, String> uniqueKey;
	public static volatile SingularAttribute<KernelTextResource, Integer> id;
	public static volatile SingularAttribute<KernelTextResource, byte[]> content;
	public static volatile SingularAttribute<KernelTextResource, Long> jpaVersion;
	public static volatile SingularAttribute<KernelTextResource, Date> lastChange;
	public static volatile SingularAttribute<KernelTextResource, String> country;
	public static volatile SingularAttribute<KernelTextResource, String> language;
	public static volatile SingularAttribute<KernelTextResource, String> moduleId;
	public static volatile SingularAttribute<KernelTextResource, String> variant;
}
