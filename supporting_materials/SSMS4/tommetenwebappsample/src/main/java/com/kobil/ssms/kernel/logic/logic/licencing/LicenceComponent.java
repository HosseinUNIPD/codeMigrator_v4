package com.kobil.ssms.kernel.logic.logic.licencing;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * 
 * @author Christian Valentin
 *
 */
public class LicenceComponent {

	private String id;
	
	private List<RestrictionInfoObject> restrictions;
	
	private String expirationDate;
	
	LicenceComponent(Node componentNode)  {
		
		this.id = componentNode.getAttributes().getNamedItem("id").getNodeValue();
		
		this.expirationDate = componentNode.getAttributes().getNamedItem("expiresOn").getNodeValue();
		
		this.restrictions = new ArrayList<RestrictionInfoObject>();
		
		this.extractRestricions(componentNode);
	} 
	
	
	LicenceComponent(String id, String expirationDate, List<RestrictionInfoObject> restrictions)  {
		
		this.id = id;;
		
		this.expirationDate = expirationDate;
		
		this.restrictions = restrictions;
	} 
	
	public String getComponentID() {
		return this.id;
	}
	
	public RestrictionInfoObject[] getRestrictions() {
		
		if (this.restrictions==null || this.restrictions.size() <= 0) {
			return new RestrictionInfoObject[0];
		} else {
			return this.restrictions.toArray(new RestrictionInfoObject[this.restrictions.size()]);
		}
	}
	
	public String getExpirationDate() {
		return this.expirationDate;
	}
	
	private void extractRestricions(Node componentNode) {
		
		NodeList l = componentNode.getChildNodes();
		for(int i = 0; i < l.getLength(); i++) {
			if(l.item(i).getNodeName() != null && l.item(i).getNodeName().equalsIgnoreCase("restriction")) {
				this.restrictions.add(new RestrictionInfoObject(l.item(i).getAttributes().getNamedItem("id").getNodeValue(), l.item(i).getTextContent()));
			}
		}
	}
	
	public String toString() {
		StringBuilder buf = new StringBuilder("LicenceComponentInfoObject: \n");
		buf.append(this.id);
		buf.append('\n');
		buf.append(this.expirationDate);
		buf.append('\n');
		for (RestrictionInfoObject restrictionInfoObject : restrictions) {
			buf.append(restrictionInfoObject.getRestrictionName());
			buf.append(':');
			buf.append(restrictionInfoObject.getRestrictionValue());
			buf.append('\n');
		}
		return buf.toString();
	}
}
