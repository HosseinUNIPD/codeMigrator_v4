package com.kobil.ssms.kernel.logic.logic.tenant;

import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.codec.asn1.cv.CVCertificateProfiles;
import com.kobil.ssms.kernel.logic.Constants;
import com.kobil.ssms.kernel.logic.entity.KernelTenant;
import com.kobil.ssms.kernel.logic.logic.codec.x509.constants.CertificateProfiles;
import com.kobil.ssms.kernel.logic.logic.util.CollectionUtils;

public class TenantHelper {

	private static final String ACTIVE = "application.tenantStatus.active";
	private static final String SUSPENDED = "application.tenantStatus.suspended";
	private static final String DELETION_REQUESTED = "application.tenantStatus.deletion.requested";
	private static final String DELETION_REQUESTED_SUSPENDED = "application.tenantStatus.deletion.requested.suspended";
	private static final String CLOSED_DOWN = "application.tenantStatus.closed.down";
	private static final String UNKNOWN = "application.tenantStatus.unknown";

	private TenantHelper() {
	}

	public static boolean isROOTorCA(CertificateProfiles profile) {
		return CertificateProfiles.X509_ROOT.equals(profile) || CertificateProfiles.X509_CA.equals(profile);
	}

	public static boolean isROOTorCA(CVCertificateProfiles profile) {
		return CVCertificateProfiles.CV_ROOT.equals(profile) || CVCertificateProfiles.CV_CA.equals(profile);
	}
	
	public static String getDetailedStatus(KernelTenantDto kernelTenantDto) {
		String status;

		switch (kernelTenantDto.getKernelTenant().getStatus())
	    {
	      case ACTIVE:
	    	  if(CollectionUtils.isEmpty(kernelTenantDto.getKernelEventRequests())) {
	    		  status = kernelTenantDto.getKernelTenant().isSuspended() ? SUSPENDED : ACTIVE;
	    	  } else {
	    		  status = kernelTenantDto.getKernelTenant().isSuspended() ? DELETION_REQUESTED_SUSPENDED : DELETION_REQUESTED;
	    	  }
	    	  break;
	      case INACTIVE:
	    	  status = CLOSED_DOWN;
	    	  break;
	      default:
	    	  status = UNKNOWN;
	    	  break;
	    }
		return status;
	}
	
	public static String getTenantLoginIdUI(KernelTenant tenant) {
		return tenant.getTenantId()
				+ (tenant.isMaster() ? (Constants.SPACE + Constants.MASTER_SIGN) : StringUtils.EMPTY);
	}

	public static String getTenantLoginIdUI(String currentTenantId, boolean currentTenantMaster) {
		return currentTenantId + (currentTenantMaster ? (Constants.SPACE + Constants.MASTER_SIGN) : StringUtils.EMPTY);
	}

}
