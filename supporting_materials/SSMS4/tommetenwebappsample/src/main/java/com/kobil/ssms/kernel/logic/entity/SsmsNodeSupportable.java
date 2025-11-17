package com.kobil.ssms.kernel.logic.entity;

// https://download.oracle.com/otn-pub/jcp/persistence-2_2-mrel-spec/JavaPersistence.pdf
// --> (3.5 Entity Listeners and Callback Methods)
// @EntityListeners(value = SsmsNodeBaseListener.class)
public interface SsmsNodeSupportable {

    String getNodeID();

    void setNodeID(String nodeID);

}
