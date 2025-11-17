package com.kobil.ssms.kernel.logic.entity;

import com.kobil.ssms.kernel.logic.presentation.b2b.SsmsNodeType;
import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@Generated(value="Dali", date="2017-05-22T18:18:56.469+0200")
@StaticMetamodel(KernelNodePK.class)
public class KernelNodePK_ {
	public static volatile SingularAttribute<KernelNodePK, String> nodeID;
	public static volatile SingularAttribute<KernelNodePK, SsmsNodeType> nodeType;
}
