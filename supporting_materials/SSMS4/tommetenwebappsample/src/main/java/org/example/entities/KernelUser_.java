package org.example.entities;

import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import jakarta.annotation.Generated;

@Generated(value="Dali", date="2017-05-24T14:41:19.198+0200")
@StaticMetamodel(KernelUser.class)
public class KernelUser_ {
	public static volatile SingularAttribute<KernelUser, String> uid;
	public static volatile SingularAttribute<KernelUser, String> userLoginId;
	public static volatile SingularAttribute<KernelUser, Long> jpaVersion;

}
