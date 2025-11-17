package com.kobil.ssms.kernel.logic.logic.eventrequest;

import com.kobil.ssms.kernel.logic.entity.KernelEventRequest;

import java.util.List;

public class EventRequestModel {
	public static class KeyValue {
		private String key;
		private Object value;

		public KeyValue(String key, Object value) {
			this.key = key;
			this.value = value;
		}

		public String getKey() {
			return key;
		}

		public void setKey(String key) {
			this.key = key;
		}

		public Object getValue() {
			return value;
		}

		public void setValue(Object value) {
			this.value = value;
		}
	}
	private KernelEventRequest kernelEventRequest;
	private EventRequest request;
	private EventRequestResult result;
	private List<KeyValue> details;

	public EventRequestModel(KernelEventRequest kernelEventRequest, EventRequest request, EventRequestResult result, List<KeyValue> details) {
		this.kernelEventRequest = kernelEventRequest;
		this.request = request;
		this.result = result;
		this.details = details;
	}

	public KernelEventRequest getKernelEventRequest() {
		return kernelEventRequest;
	}

	public void setKernelEventRequest(KernelEventRequest kernelEventRequest) {
		this.kernelEventRequest = kernelEventRequest;
	}

	public EventRequest getRequest() {
		return request;
	}

	public void setRequest(EventRequest request) {
		this.request = request;
	}

	public EventRequestResult getResult() {
		return result;
	}

	public void setResult(EventRequestResult result) {
		this.result = result;
	}

	public List<KeyValue> getDetails() {
		return details;
	}

	public void setDetails(List<KeyValue> details) {
		this.details = details;
	}
}