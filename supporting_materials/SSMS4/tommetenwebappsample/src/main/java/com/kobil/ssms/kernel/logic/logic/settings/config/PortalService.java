package com.kobil.ssms.kernel.logic.logic.settings.config;


public class PortalService implements Comparable<PortalService> {
	
	String portalId;
	String sharedSecret;
	String comments;
	String tenantId;
	
	public String getTenantId() {
		return tenantId;
	}

	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	public PortalService() {
		
	}
	
	public PortalService(String portalId, String sharedSecret, String comments) {
		this.portalId = portalId;
		this.sharedSecret = sharedSecret;
		this.comments = comments;
	}
	
	public String getPortalId() {
		return portalId;
	}
	public void setPortalId(String portalId) {
		this.portalId = portalId;
	}
	public String getSharedSecret() {
		return sharedSecret;
	}
	public void setSharedSecret(String sharedSecret) {
		this.sharedSecret = sharedSecret;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	
	/**
	 * 
	 */
	public void trimAll () {
		if (portalId == null) {
			portalId = "";
		}
		portalId = portalId.trim();
		if (sharedSecret == null) {
			sharedSecret = "";
		}
		sharedSecret = sharedSecret.trim();
		if (comments == null) {
			comments = "";
		}
		comments = comments.trim();
	}

		
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((portalId == null) ? 0 : portalId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PortalService other = (PortalService) obj;
		if (portalId == null) {
			if (other.portalId != null)
				return false;
		} else if (!portalId.equals(other.portalId))
			return false;
		return true;
	}

	@Override
	public int compareTo(PortalService compareObject) {
		return getPortalId().compareTo(compareObject.getPortalId());
	}

	public static class Builder {
		private String portalId;
		private String sharedSecret;
		private String comments;
		private String tenantId;

		public Builder() {}

		public Builder portalId(String portalId) {
			this.portalId = portalId;
			return this;
		}

		public Builder sharedSecret(String sharedSecret) {
			this.sharedSecret = sharedSecret;
			return this;
		}

		public Builder comments(String comments) {
			this.comments = comments;
			return this;
		}

		public Builder tenantId(String tenantId) {
			this.tenantId = tenantId;
			return this;
		}

		public PortalService build() {
			PortalService portalService = new PortalService(portalId, sharedSecret, comments);
			portalService.setTenantId(tenantId);
			return portalService;
		}

	}
}
