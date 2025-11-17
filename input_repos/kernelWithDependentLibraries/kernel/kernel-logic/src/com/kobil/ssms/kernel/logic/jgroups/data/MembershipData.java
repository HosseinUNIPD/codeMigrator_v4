package com.kobil.ssms.kernel.logic.jgroups.data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jgroups.Address;

import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;

/**
 * 
 * @author Simon Kulessa
 *
 */
public class MembershipData {

	private LinkedHashMap<String, SsmsNode> registeredNodes;

	private Map<String, Address> localMemberMap;

	private Map<String, Address> localMemberMapWithoutMe;
	
	private List<Address> managementAddresses;
	
	private List<Address> managementAddressesWithoutMe;
	
	private List<Address> servicesAddresses;
	
	private List<Address> servicesAddressesWithoutMe;

	public Map<String, Address> getLocalMemberMap() {
		return localMemberMap;
	}

	public Map<String, Address> getLocalMemberMapWithoutMe() {
		return localMemberMapWithoutMe;
	}

	public List<Address> getManagementAddresses() {
		return managementAddresses;
	}

	public List<Address> getManagementAddressesWithoutMe() {
		return managementAddressesWithoutMe;
	}

	public LinkedHashMap<String, SsmsNode> getRegisteredNodes() {
		return registeredNodes;
	}

	public List<Address> getServicesAddresses() {
		return servicesAddresses;
	}

	public List<Address> getServicesAddressesWithoutMe() {
		return servicesAddressesWithoutMe;
	}

	public boolean isActiveMember(String memberName) {
		return this.localMemberMap.containsKey(memberName);
	}

	public void setLocalMemberMap(Map<String, Address> localMemberMap) {
		this.localMemberMap = localMemberMap;
	}

	public void setLocalMemberMapWithoutMe(Map<String, Address> localMemberMapWithoutMe) {
		this.localMemberMapWithoutMe = localMemberMapWithoutMe;
	}

	public void setManagementAddresses(List<Address> managementAddresses) {
		this.managementAddresses = managementAddresses;
	}

	public void setManagementAddressesWithoutMe(List<Address> managementAddressesWithoutMe) {
		this.managementAddressesWithoutMe = managementAddressesWithoutMe;
	}

	public void setRegisteredNodes(LinkedHashMap<String, SsmsNode> registeredNodes) {
		this.registeredNodes = registeredNodes;
	}

	public void setServicesAddresses(List<Address> servicesAddresses) {
		this.servicesAddresses = servicesAddresses;
	}

	public void setServicesAddressesWithoutMe(List<Address> servicesAddressesWithoutMe) {
		this.servicesAddressesWithoutMe = servicesAddressesWithoutMe;
	}
}
