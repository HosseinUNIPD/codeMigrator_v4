package com.kobil.ssms.kernel.entity;

import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeState;
import javax.annotation.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-22T18:18:56.464+0200")
@StaticMetamodel(KernelNode.class)
public class KernelNode_ {
	public static volatile SingularAttribute<KernelNode, KernelNodePK> id;
	public static volatile SingularAttribute<KernelNode, String> externalHostName;
	public static volatile SingularAttribute<KernelNode, String> internalHostName;
	public static volatile SingularAttribute<KernelNode, Boolean> hasGossipRouter;
	public static volatile SingularAttribute<KernelNode, Byte> priority;
	public static volatile SingularAttribute<KernelNode, Long> jpaVersion;
	public static volatile SingularAttribute<KernelNode, SsmsNodeState> nodeState;
}
