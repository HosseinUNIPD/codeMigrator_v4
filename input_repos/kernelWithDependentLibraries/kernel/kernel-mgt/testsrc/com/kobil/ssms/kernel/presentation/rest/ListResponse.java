package com.kobil.ssms.kernel.presentation.rest;

import com.kobil.ssms.kernel.presentation.rest.list.ListData;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;

//Model for testing get list response
public class ListResponse extends ListData {

	private ListID list;

	public ListID getList() {
		return list;
	}

	public void setList(ListID list) {
		this.list = list;
	}
}
