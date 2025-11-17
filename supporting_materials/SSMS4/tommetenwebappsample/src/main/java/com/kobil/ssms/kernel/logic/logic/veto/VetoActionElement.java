package com.kobil.ssms.kernel.logic.logic.veto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * 
 * @author Christian Valentin
 * @author Simon Kulessa
 */
public class VetoActionElement<ID, TYPE> implements Serializable {

	private static final long serialVersionUID = -7206528048188275818L;

	private ID id;
	
	private List<VetoRequirement<TYPE>> vetoRequirement;

	private boolean confirmed;

	public VetoActionElement(ID id) {
		this.id=id;
		this.vetoRequirement = new ArrayList<VetoRequirement<TYPE>>();
	}
	
	public ID getID() {
		return id;
	}
	
	public void addRequirement(VetoRequirement<TYPE> vetoRequirement) {
		this.vetoRequirement.add(vetoRequirement);
	}
	
	public List<VetoRequirement<TYPE>> getRequirements() {
		return this.vetoRequirement;
	}

	public boolean isConfirmed() {
		return confirmed;
	}

	public void setConfirmed(boolean confirmed) {
		this.confirmed = confirmed;
	}
}
