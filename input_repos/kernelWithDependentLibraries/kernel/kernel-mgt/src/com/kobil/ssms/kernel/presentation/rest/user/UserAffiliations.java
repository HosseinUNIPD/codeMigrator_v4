package com.kobil.ssms.kernel.presentation.rest.user;

import java.util.List;

import javax.xml.bind.annotation.XmlRootElement;

import com.kobil.ssms.kernel.presentation.rest.list.ListID;

/**
 * This class is used via User Rest services to provide user affiliations information.
 * 
 * @author Tarana Desai
 *
 */
@XmlRootElement
public class UserAffiliations {
	
	private List<ListID> contactListsMember;
	
	private List<ListID> contactListsAccessor;
	
	private List<ListID> chatGroupsMember;
	
	private List<ListID> broadcastListsMember;
	
	private List<ListID> broadcastListsSender;

	/**
	 * Gets list of contact members 
	 * 
	 * @return list of contact members
	 */
	public List<ListID> getContactListsMember() {
		return contactListsMember;
	}

	/**
	 * Sets list of contact members
	 * @param contactListsMember - list of contact members
	 */
	public void setContactListsMember(List<ListID> contactListsMember) {
		this.contactListsMember = contactListsMember;
	}

	/**
	 * Gets accessor of contact list
	 * @return accessor of contact list
	 */
	public List<ListID> getContactListsAccessor() {
		return contactListsAccessor;
	}

	/**
	 * Sets accessor of contact list
	 * @param contactListsAccessor - accessor of contact list
	 */
	public void setContactListsAccessor(List<ListID> contactListsAccessor) {
		this.contactListsAccessor = contactListsAccessor;
	}

	/**
	 * Gets list of chat group members
	 * @return list of chat group members
	 */
	public List<ListID> getChatGroupsMember() {
		return chatGroupsMember;
	}

	/**
	 * Sets list of chat group members
	 * @param chatGroupsMember - list of chat group members
	 */
	public void setChatGroupsMember(List<ListID> chatGroupsMember) {
		this.chatGroupsMember = chatGroupsMember;
	}

	/**
	 * Gets list of broadcast members
	 * @return list of broadcast members
	 */
	public List<ListID> getBroadcastListsMember() {
		return broadcastListsMember;
	}

	/**
	 * Sets list of broadcast members
	 * @param broadcastListsMember - list of broadcast members
	 */
	public void setBroadcastListsMember(List<ListID> broadcastListsMember) {
		this.broadcastListsMember = broadcastListsMember;
	}

	/**
	 * Gets list of broadcast senders
	 * @return list of broadcast senders
	 */
	public List<ListID> getBroadcastListsSender() {
		return broadcastListsSender;
	}

	/**
	 * Sets list of broadcast senders
	 * @param broadcastListsSender
	 */
	public void setBroadcastListsSender(List<ListID> broadcastListsSender) {
		this.broadcastListsSender = broadcastListsSender;
	}
}