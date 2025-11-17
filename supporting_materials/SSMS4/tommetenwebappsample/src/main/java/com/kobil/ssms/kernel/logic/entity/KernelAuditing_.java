package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.109+0100")
@StaticMetamodel(KernelAuditing.class)
public class KernelAuditing_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelAuditing, Long> id;
	public static volatile SingularAttribute<KernelAuditing, String> auditSubjectId;
	public static volatile SingularAttribute<KernelAuditing, String> auditDetails;
	public static volatile SingularAttribute<KernelAuditing, Date> auditTimestamp;
	public static volatile SingularAttribute<KernelAuditing, KernelRole> kernelRole;
	public static volatile SingularAttribute<KernelAuditing, Integer> auditAction;
	public static volatile SingularAttribute<KernelAuditing, String> auditModuleId;
	public static volatile SingularAttribute<KernelAuditing, String> auditOperatorName;
	public static volatile SingularAttribute<KernelAuditing, Integer> auditSubject;
	public static volatile SingularAttribute<KernelAuditing, Integer> auditOperatorRoleId;
	public static volatile SingularAttribute<KernelAuditing, String> ipAddress;
}
