package com.kobil.ssms.kernel.logic.syncservice.client;

import com.kobil.ssms.kernel.logic.syncservice.ServerData;

import javax.ws.rs.core.*;
import java.util.*;

/**
 * This class represents response from Address Book Server(ABSv3).
 * 
 * @author Tarana Desai
 *
 */
public class AddressBookResponse {
	
	private final Optional<ServerData> target;
	private final Optional<Response> response;
	private int status;
	private Optional<String> message;

	public AddressBookResponse(Response response, ServerData target) {
		this.response = Optional.of(response);
		this.target = target == null ? Optional.empty() : Optional.of(target);
		if(this.response.isPresent()) {
			this.message = Optional.of(this.response.get().readEntity(String.class));
		}
	}

	public AddressBookResponse(int responseStatus) {
		this.status = responseStatus;
		this.response = Optional.empty();
		this.target = Optional.empty();
		this.message = Optional.empty();
	}

	public int getResponseStatus() {
		if(this.response.isPresent()) {
			return this.response.get().getStatus();
		}

		return this.status;
	}
	
	public String getMessage() {
		if(this.message.isPresent()) {
			return message.get();
		} else {
			return "";
		}
	}

	public Optional<Response> getResponse() {
		return response;
	}

	public Optional<ServerData> getTarget() {
		return target;
	}
}
