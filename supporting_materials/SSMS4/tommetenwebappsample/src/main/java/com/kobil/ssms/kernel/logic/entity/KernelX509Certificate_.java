package com.kobil.ssms.kernel.logic.entity;

import java.util.Date;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2019-11-14T10:59:09.386+0100")
@StaticMetamodel(KernelX509Certificate.class)
public class KernelX509Certificate_ extends KernelTenantBase_ {
	public static volatile SingularAttribute<KernelX509Certificate, KernelX509CertificatePK> id;
	public static volatile SingularAttribute<KernelX509Certificate, String> profile;
	public static volatile SingularAttribute<KernelX509Certificate, String> name;
	public static volatile SingularAttribute<KernelX509Certificate, Integer> roleId;
	public static volatile SingularAttribute<KernelX509Certificate, byte[]> password;
	public static volatile SingularAttribute<KernelX509Certificate, KernelRole> role;
	public static volatile SingularAttribute<KernelX509Certificate, KernelX509CertificateExtension> certificateExtension;
	public static volatile SingularAttribute<KernelX509Certificate, String> subjectDN;
	public static volatile SingularAttribute<KernelX509Certificate, Date> notBefore;
	public static volatile SingularAttribute<KernelX509Certificate, Date> notAfter;
	public static volatile SingularAttribute<KernelX509Certificate, String> state;
	public static volatile SingularAttribute<KernelX509Certificate, Boolean> blocked;
	public static volatile SingularAttribute<KernelX509Certificate, byte[]> cert;
	public static volatile SingularAttribute<KernelX509Certificate, byte[]> privateKey;
	public static volatile SingularAttribute<KernelX509Certificate, String> privateKeyType;
	public static volatile SingularAttribute<KernelX509Certificate, String> email;
}
