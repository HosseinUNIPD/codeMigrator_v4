package com.kobil.ssms.kernel.presentation.jsf;

import java.io.IOException;
import java.lang.annotation.Annotation;

import javax.inject.Named;
import javax.servlet.ServletContext;

import com.kobil.ssms.UsedOutsideOfRequestScope;
import com.kobil.ssms.kernel.logic.MonitorLogic;
import com.kobil.ssms.kernel.logic.auditing.KernelAuditingAssignment;
import com.kobil.ssms.kernel.logic.permission.RolePermissionAssignment;
import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.KernelSettingsProducer;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.logic.util.CDIUtils;
import com.kobil.ssms.kernel.logic.util.LoggerUtils;
import com.kobil.ssms.kernel.logic.weld.WeldContextUtils;
import com.kobil.ssms.kernel.logic.weld.WeldRequestContext;
import com.kobil.ssms.kernel.startup.CommonContextListener;

/**
 * @author Emanuel Galea
 */
//WebListener This Web listener is configured in web.xml after WELD but before JAXWS
@UsedOutsideOfRequestScope
public class ManagementContextListener extends CommonContextListener {

	protected void initializeLogger(ServletContext context) throws IOException {
		SettingsProducer.setMgtRunning(true);
		KernelSettings kernelSettings = CDIUtils.getReference(KernelSettings.class, new Named() {

			@Override
			public Class<? extends Annotation> annotationType() {
				return Named.class;
			}

			@Override
			public String value() {
				return "kernelSettings";
			}});
		logger = LoggerUtils.initLog4j(LoggerUtils.SSMS_LOGGER_BASE_NAME, kernelSettings);
		LoggerUtils.setMGT();
	}

	@Override
	protected void initializeWebAppSpecifics(ServletContext context) {

		try {
			logger.info("running as management node with nodeID ["+nodeId+"]");

			startupNode();

			/**
			 * setup 
			 * a) permission system 
			 * b) auditing (#33144 - 07.2014)
			 */
			WeldRequestContext requestContext = null;			
			try {
				requestContext = WeldContextUtils.activateRequestContext();				
				RolePermissionAssignment rpe = CDIUtils.getReference(RolePermissionAssignment.class);
				rpe.updateRolePermissionCache();

			} finally {
				WeldContextUtils.deactivateRequestContext(requestContext);				
			}

			KernelAuditingAssignment kaa = CDIUtils.getReference(KernelAuditingAssignment.class);
			kaa.init();
			
			MonitorLogic monitor = CDIUtils.getReference(MonitorLogic.class);
			monitor.init();

		} catch (Exception e) {
			logger.error("unexpected exception occurred", e);
		}
	}

	@Override
	protected void initializeNodeType() {
		SettingsProducer.setMgtRunning(true);
	}
}
