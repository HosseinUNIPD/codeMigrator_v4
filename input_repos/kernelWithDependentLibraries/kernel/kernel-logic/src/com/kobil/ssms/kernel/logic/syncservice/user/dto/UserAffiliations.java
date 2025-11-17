package com.kobil.ssms.kernel.logic.syncservice.user.dto;

import java.util.List;

import com.kobil.ssms.kernel.logic.syncservice.list.dto.ListID;

/**
 * 
 * @author Tarana Desai
 *
 */
public class UserAffiliations {
	
	private List<ListID> contactListsMember;
	
	private List<ListID> contactListsAccessor;
	
	private List<ListID> chatGroupsMember;
	
	private List<ListID> broadcastListsMember;
	
	private List<ListID> broadcastListsSender;

	public List<ListID> getContactListsMember() {
		return contactListsMember;
	}

	public void setContactListsMember(List<ListID> contactListsMember) {
		this.contactListsMember = contactListsMember;
	}

	public List<ListID> getContactListsAccessor() {
		return contactListsAccessor;
	}

	public void setContactListsAccessor(List<ListID> contactListsAccessor) {
		this.contactListsAccessor = contactListsAccessor;
	}

	public List<ListID> getChatGroupsMember() {
		return chatGroupsMember;
	}

	public void setChatGroupsMember(List<ListID> chatGroupsMember) {
		this.chatGroupsMember = chatGroupsMember;
	}

	public List<ListID> getBroadcastListsMember() {
		return broadcastListsMember;
	}

	public void setBroadcastListsMember(List<ListID> broadcastListsMember) {
		this.broadcastListsMember = broadcastListsMember;
	}

	public List<ListID> getBroadcastListsSender() {
		return broadcastListsSender;
	}

	public void setBroadcastListsSender(List<ListID> broadcastListsSender) {
		this.broadcastListsSender = broadcastListsSender;
	}
}
