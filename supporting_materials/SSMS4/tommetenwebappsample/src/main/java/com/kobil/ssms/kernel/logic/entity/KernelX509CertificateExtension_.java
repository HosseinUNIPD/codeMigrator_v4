package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-22T18:18:56.521+0200")
@StaticMetamodel(KernelX509CertificateExtension.class)
public class KernelX509CertificateExtension_ {
	public static volatile SingularAttribute<KernelX509CertificateExtension, KernelX509CertificatePK> id;
	public static volatile SingularAttribute<KernelX509CertificateExtension, Date> lastUsed;
	public static volatile SingularAttribute<KernelX509CertificateExtension, Short> failedLogins;
}
