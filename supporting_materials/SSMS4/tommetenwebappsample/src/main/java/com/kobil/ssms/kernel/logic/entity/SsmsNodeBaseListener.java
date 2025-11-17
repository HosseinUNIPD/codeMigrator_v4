package com.kobil.ssms.kernel.logic.entity;

import com.kobil.ssms.kernel.logic.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.logic.settings.config.LocalConfigProvider;
import com.kobil.ssms.kernel.logic.logic.util.CDIUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.persistence.PrePersist;

public class SsmsNodeBaseListener {

    private static final Logger logger = LogManager.getLogger(SsmsNodeBaseListener.class);

    @PrePersist
    public void addNodeId(SsmsNodeSupportable entity) {
        try {
            if (StringUtils.isNotBlank(entity.getNodeID())) {
                logger.trace("nodeId is not empty, kept it as it is. NodeId=" + entity.getNodeID());
                return;
            }

            LocalConfigProvider localConfigProvider = CDIUtils.getReference(LocalConfigProvider.class);
            String nodeID = localConfigProvider.getLocalNodeID();

            entity.setNodeID(SettingsProducer.getNodeType() +"@"+ nodeID);
        } catch (Exception e) {
            logger.error("NodeId could not be set. Entity: " + entity.toString(), e);
        }
    }

}
