package com.kobil.ssms.kernel.logic.jgroups.data;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class IAMKeysInfo implements Serializable {

	private static final long serialVersionUID = 158286966190641460L;

	public class SourceData implements Serializable{
		private static final long serialVersionUID = 5685692856270541691L;
		private long validity;
		private Set<String> keysIds;
		private String source;

		public SourceData(String source, long validity, Set<String> keysIds) {
			this.source = source;
			this.validity = validity;
			this.keysIds = keysIds;
		}

		public long getValidity() {
			return validity;
		}

		public void setValidity(long validity) {
			this.validity = validity;
		}

		public Set<String> getKeysIds() {
			return keysIds;
		}

		public void setKeysIds(Set<String> keysIds) {
			this.keysIds = keysIds;
		}

		public String getSource() {
			return source;
		}

		public void setSource(String source) {
			this.source = source;
		}
	}

	private List<SourceData> sourceData = new ArrayList<>();

	public List<SourceData> getSourceData() {
		return sourceData;
	}

	public void setSourceData(List<SourceData> sourceData) {
		this.sourceData = sourceData;
	}

	public void addSource(String source, long validity, Set<String> keysIds) {
		this.sourceData.add(new SourceData(source, validity, keysIds));
	}

	public boolean isEmpty() {
		return sourceData == null || sourceData.isEmpty();
	}
}
