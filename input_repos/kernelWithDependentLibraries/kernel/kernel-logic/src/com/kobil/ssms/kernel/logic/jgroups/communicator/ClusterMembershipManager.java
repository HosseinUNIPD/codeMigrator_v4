package com.kobil.ssms.kernel.logic.jgroups.communicator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.enterprise.inject.Vetoed;

import org.apache.log4j.Logger;
import org.jgroups.Address;
import org.jgroups.MembershipListener;
import org.jgroups.View;

import com.kobil.ssms.UsedOutsideOfCDIContext;
import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.jgroups.CommunicationErrorCodes;
import com.kobil.ssms.kernel.logic.jgroups.data.MembershipData;
import com.kobil.ssms.kernel.logic.jgroups.server.MembershipLogic;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNode;
import com.kobil.utils.ValidationUtils;

/**
 * @author Simon Kulessa
 *
 * Note:
 * This class is not really outside of the cdi context,
 * but classes that are injected over here will be constructed
 * (means the post construct method is called)
 *
 * This class is outside of request scope -
 * so no default or unmanaged entitymanager can be used
 */
@UsedOutsideOfRequestScope
@UsedOutsideOfCDIContext
@Vetoed
public class ClusterMembershipManager implements MembershipListener {

	static final String MEMBER_NAME_IS_MISSING_THE_REQUIRED_PREFIX = "memberName is missing the required prefix";

	static final String MEMBER_NAME_MUST_NOT_BE_NULL_OR_EMPTY = "memberName must not be null or empty";

	static final String THE_INITIAL_VIEW_MUST_NOT_BE_NULL = "The initial view must not be null";

	static final String THE_COMMUNICATOR_MUST_NOT_BE_NULL = "The communicator must not be null";

	private static final Logger logger = Logger.getLogger(ClusterMembershipManager.class);

	private MembershipLogic membershipLogic;

	private final Object lock = new Object();

	private Communicator communicator;

	private volatile MembershipData membershipData;

	// The communicator has to create this listener
	protected ClusterMembershipManager() {
	}

	protected void init(Communicator communicator, View newView) throws LogicLayerException {

		ValidationUtils.validateNotNull(communicator, THE_COMMUNICATOR_MUST_NOT_BE_NULL);
		ValidationUtils.validateNotNull(newView, THE_INITIAL_VIEW_MUST_NOT_BE_NULL);

		if (this.communicator != null) {
			throw new LogicLayerException(
					CommunicationErrorCodes.CLUSTER_MEMBERSHIP_MANAGER_IS_ALREADY_INITIALIZED, 
					"The ClusterMembershipManager has already initialized");
		}

		// This check is only here, so the unitTests can work without using CDIUtils
		if (membershipLogic == null) {
			this.membershipLogic = CDIUtils.getReference(MembershipLogic.class);
		}

		logger.info("initial view received: " + newView);

		this.communicator = communicator;
		updateView(newView);
	}

	@Override
	public void viewAccepted(View newView) {

		if (this.communicator == null) {
			logger.error("Failed to update membership list - manager has not been initialized");
			return;
		}


		try {
			updateView(newView);
			// TODO this leads to problems, when the call to updateView hangs!!!
			// see JGroups documentation: JGroups invokes this callback 'viewAccepted' as part of the view installation, and if
			// this code blocks, the view installation would block, too.
		} catch (Exception e) {
			logger.error("Failed to update membership list", e);
		}
	}

	private void updateView(View newView) throws LogicLayerException {

		ValidationUtils.validateNotNull(newView, "new_view must not be null");
		logger.info("Cluster View Received: " + newView);
		
		Map<String, Address> localMemberMap = new HashMap<>();

		List<Address> memberList = newView.getMembers();
		for (Address addr : memberList) {

			String memberName = communicator.resolveName(addr);

			if (memberName != null) {
				if (localMemberMap.containsKey(memberName)) {
					throw new LogicLayerException(CommunicationErrorCodes.MEMBER_WITH_IDENTICAL_NAME_ALREADY_REGISTERED, 
							                      "A member with the name of " + memberName + " does already exist");
				}
	
				localMemberMap.put(memberName, addr);

			} else {
				logger.warn("Could not resolve name for: " + addr.toString());
			}
		}

		MembershipData data = membershipLogic.updateClusterInformations(communicator.getMemberName(), localMemberMap);
		assert (data != null);

		synchronized (lock) {
			if (membershipData != null && membershipData.getLocalMemberMap() != null && !membershipData.getLocalMemberMap().isEmpty()) {
				Map<String, Address> newLocalMemberMap = data.getLocalMemberMap();

				for (Entry<String, Address> entry : membershipData.getLocalMemberMap().entrySet()) {
					if (newLocalMemberMap.containsKey(entry.getKey()) == false) {
						logger.error("Cluster node (" + entry.getKey() + ") has changed to offline!!!");
					}
				}
			}

			this.membershipData = data;
		}	
	}

	public Address retrieveMemberAddress(String memberName) throws LogicLayerException {

		ValidationUtils.validateNonEmptyString(memberName, MEMBER_NAME_MUST_NOT_BE_NULL_OR_EMPTY);
		assert (memberName.startsWith(CommunicationManager.PREFIX_MGT_NODE)
				|| memberName.startsWith(CommunicationManager.PREFIX_SVC_NODE))
				: MEMBER_NAME_IS_MISSING_THE_REQUIRED_PREFIX;

		Address	addr = this.membershipData.getLocalMemberMap().get(memberName);

		if (addr == null) {
			throw new LogicLayerException(KernelErrorCodes.NODE_DOES_NOT_EXIST, "A member with the name " + memberName + " is currently not registered in this cluster");
		}

		return addr;
	}

	public Set<String> getMemberNames() {
		
		assert (this.membershipData != null);
		return new HashSet<>(this.membershipData.getLocalMemberMap().keySet());
	}

	public Collection<Address> getMemberAddresses() {

		assert (this.membershipData != null);
		return new HashSet<>(this.membershipData.getLocalMemberMap().values());
	}

	public Collection<Address> getMemberAddressesWithoutMe() {

		assert (this.membershipData != null);
		return new HashSet<>(this.membershipData.getLocalMemberMapWithoutMe().values());
	}

	public SsmsNode getSsmsNodeFromSender(String sender) {
		assert (this.membershipData != null);
		return this.membershipData.getRegisteredNodes().get(sender);
	}

	public Set<SsmsNode> getSsmsNodes() {

		assert (this.membershipData != null);
		return new HashSet<>(this.membershipData.getRegisteredNodes().values());
	}

	public Collection<Address> getServicesAddresses() {

		assert (this.membershipData != null);
		return new ArrayList<>(this.membershipData.getServicesAddresses());
	}

	public Collection<Address> getServicesAddressesWithoutMe() {

		assert (this.membershipData != null);
		return new ArrayList<>(this.membershipData.getServicesAddressesWithoutMe());
	}

	public Collection<Address> getManagementAddresses() {

		assert (this.membershipData != null);
		return new ArrayList<>(this.membershipData.getManagementAddresses());
	}

	public Collection<Address> getManagementAddressesWithoutMe() {

		assert (this.membershipData != null);
		return new ArrayList<>(this.membershipData.getManagementAddressesWithoutMe());
	}

	public Map<String, SsmsNode> getRegisteredNodes() {

		assert (this.membershipData != null);
		return new LinkedHashMap<>(this.membershipData.getRegisteredNodes());
	}

	public boolean isActiveMember(String memberName) {

		return this.membershipData.isActiveMember(memberName);
	}

	@Override
	public void suspect(Address suspectedMbr) {
		logger.error("member suspected: " + suspectedMbr);
	}

	@Override
	public void block() {
		logger.debug("block was requested");
	}

	@Override
	public void unblock() {
		logger.debug("unblock was requested");
	}
}
