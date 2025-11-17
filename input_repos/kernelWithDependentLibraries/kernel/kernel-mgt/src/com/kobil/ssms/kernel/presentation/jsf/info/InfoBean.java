package com.kobil.ssms.kernel.presentation.jsf.info;

import com.kobil.ssms.kernel.entity.KernelVersion;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.info.InformationManager;
import com.kobil.ssms.kernel.logic.jgroups.KernelCommunicationInterface;
import com.kobil.ssms.kernel.logic.jgroups.data.NodeResponse;
import com.kobil.ssms.kernel.logic.jgroups.data.SsmsNodeSystemInfo;
import com.kobil.ssms.kernel.logic.tenant.TenantContext;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import org.apache.log4j.Logger;
import org.apache.myfaces.trinidad.component.UIXComponent;
import org.apache.myfaces.trinidad.event.LaunchEvent;
import org.apache.myfaces.trinidad.event.ReturnEvent;
import org.apache.myfaces.trinidad.util.ComponentReference;

import javax.annotation.PostConstruct;
import javax.enterprise.context.Conversation;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * This class allows to read the product information.
 * 
 * @author Lucas Satabin, Christian Valentin
 * 
 */
@Named("infoBean")
@RequestScoped
public class InfoBean {
	
	private static final Logger logger = Logger.getLogger(InfoBean.class);
	
	private PersistenceInformation persistenceInformation;

	@Inject
	private KernelCommunicationInterface kernelCommunicationInterface; 
    
    @Inject
    InformationManager im;

	@Inject
	TenantContext tenantCtx;

	@Inject
	protected JSFKernelBean jsfKernelBean;
	
	@Inject
	protected Conversation conversation;

	private List<NodeResponse<SsmsNodeSystemInfo>> nodes;

	private ComponentReference<UIXComponent> messageDisplay;

    /**
     * persistence information data structure for the backing bean
     * 
     * @author Manuel Hartl / FlexSecure GmbH
     *
     */
	public static class PersistenceInformation{
    	
    	private String databaseType;
    	
    	private String schemaVersions;

		public void setDatabaseType(String databaseType) {
			this.databaseType = databaseType;
		}

		public String getDatabaseType() {
			return databaseType;
		}

		public void setSchemaVersions(String schemaVersions) {
			this.schemaVersions = schemaVersions;
		}

		public String getSchemaVersions() {
			return schemaVersions;
		}

    }

	@PostConstruct
	void init() {

		// TODO: since this was created for each (requst)/bean anyway, there was no need for it to be a static field.
		//
		//       If you want to reduce the 'load' you might want to add a timestamp into the object, so it will
		//		 only be updated if the timestamp is too old. Then it would make sense to store it in a static field.
		//
		persistenceInformation = new PersistenceInformation();
		persistenceInformation.setSchemaVersions(getDataBaseSchemaVersion(im.getKernelSchemaVersions()));
		persistenceInformation.setDatabaseType(im.getDataBaseType());

		try {
			nodes = kernelCommunicationInterface.getNodeSystemInformations();
		} catch (LogicLayerException e) {
			logger.error("cannot retrieve node system informatons", e);
			nodes = new ArrayList<NodeResponse<SsmsNodeSystemInfo>>();
		}

		Collections.sort(nodes, new Comparator<NodeResponse<SsmsNodeSystemInfo>>() {
			@Override
			public int compare(final NodeResponse<SsmsNodeSystemInfo> node1, final NodeResponse<SsmsNodeSystemInfo> node2) {

				int value = node1.getNodeType().compareTo(node2.getNodeType());
				if (value == 0) {
					return node1.getNodeID().compareTo(node2.getNodeID());
				}

				return value;
			}
		});

		logger.info("InfoBean: " + nodes);
	}

	public UIXComponent getMessageDisplay() {
		return messageDisplay == null ? null : messageDisplay.getComponent();
	}

	public void setMessageDisplay(UIXComponent messageDisplay) {
		this.messageDisplay = ComponentReference
				.newUIComponentReference(messageDisplay);
	}

    /**
     * Returns the database schema versions stored in the ssms database. In case there is more
     * than one database in use or more than version is stored, the versions will be concatenated, separated by a ",".
     * @return String
     */
	private static String getDataBaseSchemaVersion(
			List<KernelVersion> schemaVersions) {

		StringBuilder result = new StringBuilder();
		int i = 0;

		for (KernelVersion kv : schemaVersions) {
			result.append(kv.getKey());
			result.append(": ");
			result.append(kv.getVersion());
			if (i < (schemaVersions.size() - 1)) {
				result.append(", ");
			}
			i++;
		}

		String schemaVersionsString = result.toString();
		logger.info("schemaVersions=" + schemaVersionsString);
		return schemaVersionsString;
	}

	public PersistenceInformation getPersistentInformation() {
		return persistenceInformation;
	}    

	// trinidad wants List or Array..
	public List<NodeResponse<SsmsNodeSystemInfo>> getNodes() {
		return this.nodes;
	}
	
	public void launchListener_diagnostics(LaunchEvent event) {
		if (conversation.isTransient()) {
			conversation.begin();
		}
	}
	
	public void returnListener_diagnostics(ReturnEvent event) {
		conversation.end();
	}
}

