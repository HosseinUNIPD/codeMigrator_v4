package com.kobil.ssms.kernel.logic.jgroups.communicator;

import java.util.Collection;

import org.jgroups.Address;

public class ClusterMembershipManagerFake extends ClusterMembershipManager {
	
	Collection<Address> servicesAddressesWithoutMe;

	public void setServicesAddressesWithoutMe(Collection<Address> servicesAddressesWithoutMe) {
		this.servicesAddressesWithoutMe = servicesAddressesWithoutMe;
	}

	public Collection<Address> getServicesAddressesWithoutMe() {
		return this.servicesAddressesWithoutMe;
	}
}
