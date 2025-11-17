package com.kobil.ssms.kernel.logic.settings.config;

import java.util.HashMap;
import java.util.UUID;

public class PortalServicesConfigHelper {

	public static PortalServicesConfigBuilder builder() {
		return new PortalServicesConfigBuilder();
	}

	public static class PortalServicesConfigBuilder {
		
		HashMap<String, PortalService> portals = new HashMap<>();
		private String portalId;
		private String secret;
		private String comment;
		private String tenantId;

		private PortalServicesConfigBuilder() {
			// prevent illegal access.
		}

		public PortalServicesConfigBuilder withPortalId(String portalId) {
			this.portalId = portalId;
			return this;
		}

		public PortalServicesConfigBuilder withSecret(String secret) {
			this.secret = secret;
			return this;
		}

		public PortalServicesConfigBuilder withComment(String comment) {
			this.comment = comment;
			return this;
		}

		/**
		 * put the UUID of the tenant
		 */
		public PortalServicesConfigBuilder forTenant(String tenantId) {
			this.tenantId = tenantId;
			return this;
		}

		/**
		 * creates a portal from current state, stores and prepares for 
		 * defining next one.
		 * @return {@code this}
		 */
		public PortalServicesConfigBuilder buildAndNext() {
			create();
			reset();
			
			return this;
		}

		
		/**
		 * Compiles {@link PortalServicesConfig} from the created portals 
		 * and clears builder state.
		 * @return resulting PortalServicesConfig
		 */
		public PortalServicesConfig buildAndDone() {
			create();
			reset();

			PortalServicesConfig result = new PortalServicesConfig();
			result.setPortals(new HashMap<>(portals));
			portals.clear();
			
			return result;
		}

		private final void create() {
			PortalService result = new PortalService(portalId, secret, comment);
			result.setTenantId(tenantId);
			portals.put(result.portalId, result);
		}

		private final void reset() {
			portalId = null;
			secret = null;
			comment = null;
			tenantId = null;
		}
		
		
	}
}
