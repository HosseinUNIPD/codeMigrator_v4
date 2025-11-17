package com.kobil.ssms.kernel.logic.entity;

import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestType;
import com.kobil.ssms.kernel.logic.logic.eventrequest.EventRequestStatus;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.util.Date;
import java.util.UUID;

@Generated(value="shchenyatskiy", date="2020-09-14T17:30:38.420+0300")
@StaticMetamodel(KernelEventRequest.class)
public class KernelEventRequest_ {
	public static volatile SingularAttribute<KernelEventRequest, UUID> id;
	public static volatile SingularAttribute<KernelEventRequest, EventRequestType> type;
	public static volatile SingularAttribute<KernelEventRequest, EventRequestStatus> status;
	public static volatile SingularAttribute<KernelEventRequest, Date> createDate;
	public static volatile SingularAttribute<KernelEventRequest, Date> lastUpdate;
	public static volatile SingularAttribute<KernelEventRequest, String> data;
	public static volatile SingularAttribute<KernelEventRequest, String> result;
	public static volatile SingularAttribute<KernelEventRequest, KernelX509Certificate> owner;
	public static volatile SingularAttribute<KernelEventRequest, KernelTenant> ownerTenant;
	public static volatile SingularAttribute<KernelEventRequest, KernelTenant> recipient;
	public static volatile SingularAttribute<KernelEventRequest, UUID> ownerTenantId;
	public static volatile SingularAttribute<KernelEventRequest, UUID> recipientId;
}