package com.kobil.ssms.kernel.logic.logic.auditing;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.logic.modules.ModuleControl;

/**
 * bean for caching the union of all propagated auditing subjects and auditing actions
 * It provides getter methods to get sorted lists of that cached unions
 * 
 * @author  dmichel - KOBIL Systems GmbH
 *
 */
@Named("kernelAuditingAssignment")
@ApplicationScoped
public class KernelAuditingAssignment {
	
	protected static final Logger logger = LogManager.getLogger(KernelAuditingAssignment.class);

	@Inject
	ModuleManager moduleManager;
	
	/**
	 * caches the union of all auditing subjects of started modules
	 */
	private Set<AuditingSubject> auditingSubjectsSet = new HashSet<>();

	/**
	 * caches the union of all auditing actions of started modules
	 */
	private Set<AuditingAction> auditingActionsSet = new HashSet<>();

	/**
	 * caches installed and started modules on ssms startup
	 */
	private List<String> modulesList = new ArrayList<>();
	
	/**
	 * collecting all auditing subjects and actions of all started modules by looping of the module control map
	 */
	@PostConstruct
	public void init(){
		for (ModuleControl control : moduleManager.getModulesControlMap().values()) {
			// we do not check anymore if the module is started. It takes to much time at startup
			try {
				auditingActionsSet.addAll(control.getAuditingActions());
				auditingSubjectsSet.addAll(control.getAuditingSubjects());
				modulesList.add(control.getModuleId());
				if(logger.isTraceEnabled()){
					logger.trace("Append auditing action and subjects for module "+control.getModuleId()+". Actions: "+control.getAuditingActions().size()+", Subjects: "+control.getAuditingSubjects().size());
				}
			} catch (NullPointerException npe) {
				logger.error("Missing auditing properties of module '"+control.getModuleId()+"'. No auditing possible without any auditing subjects nor actions.");
			}
		}		
	}
	
	/**
	 * @param sortByName whether result shall be sorted by name or by key
	 * @return a sorted by name list of available auditing actions
	 */
	public List<AuditingAction> getAvailableAuditingActions(boolean sortByName) {
		ArrayList<AuditingAction> result = new ArrayList<>(auditingActionsSet);
		if (sortByName) {
			result.sort(new KernelAuditingActionComparator());
		} else {
			result.sort(new KernelAuditingActionKeyComparator());
		}

		return Collections.unmodifiableList(result);
	}
	
	private static class KernelAuditingActionComparator implements Comparator<AuditingAction>, Serializable {

		private static final long serialVersionUID = -8819131448030923996L;

		@Override
		public int compare(AuditingAction o1, AuditingAction o2) {
			if(o1 != null && o2 != null){
		        return o1.name().compareTo(o2.name());  // by name				
			} else {
				return 0;
			}
		}
	}
	private static class KernelAuditingActionKeyComparator implements Comparator<AuditingAction>, Serializable {
		private static final long serialVersionUID = -8819131448030923994L;

		@Override
		public int compare(AuditingAction o1, AuditingAction o2) {
			if(o1 != null && o2 != null){
				return (o1.getKey() - o2.getKey()); // by id
			} else {
				return 0;
			}
		}
	}
		
	/**
	 * @param sortByName whether result shall be sorted by name or by key
	 * @return a sorted by name list of available auditing subjects (by name might be doubled)
	 */
	public List<AuditingSubject> getAvailableAuditingSubjects(boolean sortByName) {
		ArrayList<AuditingSubject> result = new ArrayList<>(auditingSubjectsSet);
		if (sortByName) {
			result.sort(new KernelAuditingSubjectComparator());
		} else {
			result.sort(new KernelAuditingSubjectKeyComparator());
		}
		return Collections.unmodifiableList(result);
	}
	
	private static class KernelAuditingSubjectComparator implements Comparator<AuditingSubject>, Serializable {

		private static final long serialVersionUID = -8819131448030923976L;

		@Override
		public int compare(AuditingSubject o1, AuditingSubject o2) {
			if(o1 != null && o2 != null){
		        return o1.name().compareTo(o2.name());  // by name				
			} else {
				return 0;
			}
		}
	}	
	private static class KernelAuditingSubjectKeyComparator implements Comparator<AuditingSubject>, Serializable {

		private static final long serialVersionUID = -8819131448030923976L;

		@Override
		public int compare(AuditingSubject o1, AuditingSubject o2) {
			if(o1 != null && o2 != null){
				return (o1.getKey() - o2.getKey()); // by id
			} else {
				return 0;
			}
		}
	}
	
	/**
	 * return the auditing action name according to the given auditing action key
	 * @param actionKey - action key must be the enumeration key of AuditingAction. 
	 * @return AuditingAction.name() or null if not found in cached set
	 */
	public String getAuditingActionsSetActionName(int actionKey){
		for(AuditingAction action : auditingActionsSet) {
			if(action.getKey() == actionKey){
				return action.name();
			}
		}
		logger.warn("Missing action with key "+String.valueOf(actionKey));
		return null;
	}
	
	/**
	 * return the auditing subject name according to the given auditing subject key
	 * @param subjectKey - subject key must be the enumeration key of AuditingSubject. 
	 * @return name of according auditing subject or null, if not found in cached set
	 */
	public String getAuditingSubjectsSetSubjectName(int subjectKey){
		for(AuditingSubject subject : auditingSubjectsSet) {
			if(subject.getKey() == subjectKey){
				return subject.name();
			}
		}
		logger.warn("Missing subject with key "+String.valueOf(subjectKey));
		return null;
	}

	/**
	 * get list of installed and started modules
	 * 
	 * @return the modulesList - empty if no module (should not happen, at least kernel..)
	 */
	public List<String> getModulesList() {
		return modulesList;
	}	
}
