package com.kobil.ssms.kernel.presentation.rest;

import com.kobil.ssms.kernel.presentation.rest.user.UserBaseModel;
import com.kobil.ssms.kernel.presentation.rest.user.UserData;

//Model for testing get user response
public class UserResponse extends UserData {

	private UserBaseModel user;

	public UserBaseModel getUser() {
		return user;
	}

	public void setUser(UserBaseModel user) {
		this.user = user;
	}
}
