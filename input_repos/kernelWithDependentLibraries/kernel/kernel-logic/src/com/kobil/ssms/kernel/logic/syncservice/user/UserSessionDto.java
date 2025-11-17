package com.kobil.ssms.kernel.logic.syncservice.user;

import com.kobil.ssms.kernel.entity.KernelRole;

/**
 * 
 * @author Roman.Trenda
 *
 */
public class UserSessionDto {

		private KernelRole role;
		private String commonName;

		public UserSessionDto() {
			super();
		}
		
		public UserSessionDto(KernelRole role, String commonName) {
			super();
			this.role = role;
			this.commonName = commonName;
		}
		
		public KernelRole getRole() {
			return role;
		}
		
		public void setRole(KernelRole role) {
			this.role = role;
		}
		
		public String getCommonName() {
			return commonName;
		}
		
		public void setCommonName(String commonName) {
			this.commonName = commonName;
		}
}
