package com.kobil.ssms.kernel.presentation.jsf.veto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.kobil.ssms.kernel.logic.veto.VetoActionElement;
import com.kobil.ssms.kernel.logic.veto.VetoState;

/**
 * 
 * @author Simon Kulessa
 *
 * History 
 * 06.05.2013 dmichel - renamed from DeletionRequirements to VetoDeletionRequirements and moved from
 *            svm svm-mgt presentation jsf into kernel because it is referenced several times by different modules
 *            
 */
public class VetoDeletionRequirements<Identity> implements Serializable {

	private static final long serialVersionUID = 1784863771895509126L;

	private VetoState state;
	private List<VetoActionElement<Identity, VetoState>> list;
	
	public VetoDeletionRequirements(VetoState state) {
		setState(state);
		list = new ArrayList<VetoActionElement<Identity, VetoState>>();
	}

	public void add(VetoActionElement<Identity, VetoState> vetoActionElement) {
		this.list.add(vetoActionElement);
	}
	
	public VetoState getState() {
		return state;
	}

	public int getSize() {
		return list.size();
	}

	public void setState(VetoState state) {
		this.state = state;
	}

	public List<VetoActionElement<Identity, VetoState>> getList() {
		return list;
	}

	public boolean isEmpty() {
		return list.isEmpty();
	}

	public boolean isReasonDisplayable() {
		 return !state.equals(VetoState.PERMITTED);
	}

	public String getRowSelectionMode() {
		if (state.equals(VetoState.PROHIBITED)) {
			return "none";
		} else {
			return "multiple";
		}
	}
}
