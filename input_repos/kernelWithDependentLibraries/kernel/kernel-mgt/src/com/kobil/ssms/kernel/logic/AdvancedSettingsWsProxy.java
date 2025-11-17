package com.kobil.ssms.kernel.logic;

import java.lang.reflect.Field;
import java.util.*;
import java.util.Map.Entry;

import javax.inject.Inject;
import javax.xml.bind.JAXBException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.errors.KernelErrorCodes;
import com.kobil.ssms.kernel.logic.exception.LogicLayerException;
import com.kobil.ssms.kernel.logic.exception.SettingsException;
import com.kobil.ssms.kernel.logic.iam.settings.IamSettingsProducer;
import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.logic.settings.ModuleSettings;
import com.kobil.ssms.kernel.logic.settings.ParentSettingsProducer;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.ErrorCodes;
import com.kobil.ssms.kernel.presentation.b2b.KernelManagementWs.KernelManagementWSFault;
import com.kobil.ssms.kernel.presentation.b2b.SetAdvancedSettingParam;
import com.kobil.ssms.kernel.presentation.b2b.SetIamSettingParam;
import com.kobil.ssms.kernel.presentation.b2b.SettingParam;
import com.kobil.ssms.kernel.presentation.jsf.settings.SettingsUtil;

/**
 * 
 * @author Emil Seytveliev
 *
 */
public class AdvancedSettingsWsProxy {
	
	private static final Logger logger = LogManager.getLogger(AdvancedSettingsWsProxy.class);
	
	@Inject
	private ModuleManager moduleManager;

	@Inject
	private IamSettingsProducer iamSettingsProducer;

	private boolean triggerSettingsUpdate = true;
	
	public void updateAdvancedSettings(final List<SetAdvancedSettingParam> setAdvancedSettingParams)
			throws KernelManagementWSFault {

		Map<String, ModuleSettings> moduleSettingsMap = new HashMap<>();

		for (SetAdvancedSettingParam setAdvancedSettingParam : setAdvancedSettingParams) {
			List<SettingParam> settingParams = Arrays.asList(setAdvancedSettingParam.getSettingParam());
			validateSettingParam(settingParams);
			
			String variableName = setAdvancedSettingParam.getSettingParam().getSettingName();
			
			String value = setAdvancedSettingParam.getValue();
			if (value == null) {
				String exceptionMsg = "Error, value is null for " + variableName;
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}

			String moduleId = setAdvancedSettingParam.getSettingParam().getModuleId();
			if (moduleSettingsMap.get(moduleId) == null) {
				moduleSettingsMap.put(moduleId, retrieveModuleSettingsClone(setAdvancedSettingParam.getSettingParam()));
			}
			
			ModuleSettings moduleSettings = moduleSettingsMap.get(moduleId);
			fillValueForModuleSettings(moduleSettings, variableName, value);
		}

		Set<String> warnings = new HashSet<>();

		for (Entry<String, ModuleSettings> moduleSettings : moduleSettingsMap.entrySet()) {
			ParentSettingsProducer parentSettingsProducer = moduleManager.getModuleControl(moduleSettings.getKey())
					.getSettingsProducer();
			try {
				parentSettingsProducer.writeConfig(moduleSettings.getValue(), triggerSettingsUpdate);
			} catch (LogicLayerException exp) {
				if (exp.getErrorCode() == KernelErrorCodes.SETTINGS_UPDATE_FAILED_ON_CLUSTER) {
					warnings.add(exp.getMessage() + " (" + moduleSettings.getKey() + " settings)");
				} else {
					logger.warn("Error, failed to update advanced setting: ", exp);
					throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, "Error, while " + moduleSettings.getKey() + " module settings update");
				}
			} catch (JAXBException | RuntimeException e) {
				logger.warn("Error, failed to update advanced setting: ", e);
				throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, "Error, while " + moduleSettings.getKey() + " module settings update");
			} catch (SettingsException e) {
				logger.warn("Error, failed to update advanced setting: ", e);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, e.getMessage());
			}
		}
		
		if (warnings.isEmpty() == false) {
			logger.warn(String.join("; ", warnings));
		}
	}
	
	public void updateIamSettings(final List<SetIamSettingParam> setIamSettingParams)
			throws KernelManagementWSFault {

		ModuleSettings iamSettingsClone = retrieveIamSettingsClone();

		for (SetIamSettingParam setIamSettingParam : setIamSettingParams) {
			String variableName = setIamSettingParam.getSettingName();
			if (org.apache.commons.lang.StringUtils.isBlank(variableName)) {
				String exceptionMsg = "Error, settingsParam.SettingName is null or blank.";
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}
			
			String value = setIamSettingParam.getValue();
			if (value == null) {
				String exceptionMsg = "Error, value is null for " + variableName;
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}

			fillValueForModuleSettings(iamSettingsClone, variableName, value);
		}

		try {
			iamSettingsProducer.writeConfig(iamSettingsClone, triggerSettingsUpdate);
		} catch (LogicLayerException exp) {
			if (exp.getErrorCode() == KernelErrorCodes.SETTINGS_UPDATE_FAILED_ON_CLUSTER) {
				logger.warn("{} (IAM settings)", exp.getMessage());
			} else {
				logger.warn("Error, failed to update IAM setting: ", exp);
				throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, "Error, while IAM settings update");
			}
		} catch (JAXBException | RuntimeException e) {
			logger.warn("Error, failed to update IAM setting: ", e);
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, "Error, while IAM settings update");
		} catch (SettingsException e) {
			logger.warn("Error, failed to update IAM setting: ", e);
			throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, e.getMessage());
		}
	}
	
	private ModuleSettings retrieveModuleSettingsClone(final SettingParam settingsParam)
			throws KernelManagementWSFault {

		String moduleId = settingsParam.getModuleId();

		ModuleControl modulecontrol = moduleManager.getModuleControl(moduleId);
		if (modulecontrol == null) {
			String exceptionMsg = "Error, invalid Module " + moduleId;
			logger.warn(exceptionMsg);
			throw new KernelManagementWSFault(ErrorCodes.INVALID_MODULE_ID, exceptionMsg);
		}

		ParentSettingsProducer parentSettingsProducer = modulecontrol.getSettingsProducer();
		try {
			return (ModuleSettings) parentSettingsProducer.getModuleSettings().clone();
		} catch (CloneNotSupportedException e) {
			String exceptionMsg = "Error, cannot clone ModuleSettings for: " + moduleId;
			logger.warn(exceptionMsg, e);
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, exceptionMsg);
		}
	}

	private ModuleSettings retrieveIamSettingsClone() throws KernelManagementWSFault {
		try {
			return (ModuleSettings) iamSettingsProducer.getModuleSettings().clone();
		} catch (CloneNotSupportedException e) {
			String exceptionMsg = "Error, cannot clone ModuleSettings for: IAM settings";
			logger.warn(exceptionMsg, e);
			throw new KernelManagementWSFault(ErrorCodes.GENERAL_ERROR, exceptionMsg);
		}
	}

	public static void validateSettingParam(final List<SettingParam> settingParams) throws KernelManagementWSFault {

		if (settingParams == null) {
			String exceptionMsg = "Error, settingParams must not be null..";
			logger.warn(exceptionMsg);
			throw new KernelManagementWSFault(ErrorCodes.MISSING_PARAMETER, exceptionMsg);
		}
		for (SettingParam settingParam : settingParams) {
			if (settingParam == null) {
				String exceptionMsg = "Error, settingParam is null.";
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}

			if (org.apache.commons.lang.StringUtils.isEmpty(settingParam.getModuleId())) {
				String exceptionMsg = "Error, settingsParam.moduleId is null or empty.";
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}

			String variableName = settingParam.getSettingName();
			if (org.apache.commons.lang.StringUtils.isEmpty(variableName)) {
				String exceptionMsg = "Error, settingsParam.SettingName is null or empty.";
				logger.warn(exceptionMsg);
				throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
			}
		}
	}
	
	public String getAdvancedSettingValueAsString(final SettingParam settingParam)
			throws KernelManagementWSFault, IllegalArgumentException, IllegalAccessException {
		return getModuleSettingValueAsString(retrieveModuleSettingsClone(settingParam), settingParam.getSettingName());
	}
	
	public String getIamSettingValueAsString(final String settingName)
			throws KernelManagementWSFault, IllegalArgumentException, IllegalAccessException {
		return getModuleSettingValueAsString(retrieveIamSettingsClone(), settingName);
	}

	public String getModuleSettingValueAsString(ModuleSettings moduleSettings, final String settingName)
			throws KernelManagementWSFault, IllegalArgumentException, IllegalAccessException {
		Field field = SettingsUtil.getFieldFromObject(moduleSettings, settingName);

		if (field == null) {
			String exceptionMsg = "Error, setting name does not exist: " + settingName;
			logger.warn(exceptionMsg);
			throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
		}

		return String.valueOf(field.get(moduleSettings));
	}

	private void fillValueForModuleSettings(ModuleSettings moduleSettings, String variableName, String value) throws KernelManagementWSFault {
		Field field = SettingsUtil.getFieldFromObject(moduleSettings, variableName);
		if (field == null) {
			String exceptionMsg = "Error, setting name does not exist: " + variableName;
			logger.warn(exceptionMsg);
			throw new KernelManagementWSFault(ErrorCodes.PARAMETER_INVALID, exceptionMsg);
		}

		Class<?> cls = field.getType();
		try {
			if (cls.equals(String.class)) {
				field.set(moduleSettings, value);
			} else if ((cls.equals(Integer.class)) || (cls.equals(int.class))) {
				int integer = Integer.parseInt(value);
				field.setInt(moduleSettings, integer);
			} else if ((cls.equals(Long.class)) || (cls.equals(long.class))) {
				long longValue = Long.parseLong(value);
				field.setLong(moduleSettings, longValue);
			} else if ((cls.equals(Double.class)) || (cls.equals(double.class))) {
				double doubleValue = Double.parseDouble(value);
				field.setDouble(moduleSettings, doubleValue);
			} else if (cls.equals(boolean.class)) {
				boolean boolValue = Boolean.parseBoolean(value);
				field.setBoolean(moduleSettings, boolValue);
			} else {
				throw new RuntimeException("unknown type");
			}

		} catch (IllegalAccessException | RuntimeException e) {
			String exceptionMsg = "Error, wrong parameter value for " + variableName;
			logger.warn(exceptionMsg, e);
			throw new KernelManagementWSFault(ErrorCodes.INVALID_FORMAT, exceptionMsg);
		}
	}
}
