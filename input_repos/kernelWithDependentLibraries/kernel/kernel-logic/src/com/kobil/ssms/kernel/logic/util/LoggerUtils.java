package com.kobil.ssms.kernel.logic.util;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Arrays;
import java.util.Objects;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.log4j.MDC;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;

import com.kobil.ssms.kernel.logic.settings.KernelSettings;
import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

/**
 * 
 * @author Manuel Hartl
 * @author Marcus Lippert, KOBIL Systems GmbH
 */
public class LoggerUtils {

	/**
	 * Defines the base logger name of SSMS.
	 */
	public static final String SSMS_LOGGER_BASE_NAME = "com.kobil.ssms";

	/**
	 * MDC name for node type (MGT or SVC)
	 */
	static final String MDC_NODE_TYPE = "MDC_MGT";

	/**
	 * MDC name for tenant info
	 */
	static final String MDC_TENANT_INFO = "MDC_TENANT";

	/**
	 * MDC name for session id.
	 */
	static final String MDC_SESSIONID = "MDC_SESSIONID";

	/**
	 * Pattern for formatting node type in MDC
	 */
	private static final String MDC_NODE_TYPE_PATTERN = "[NT:%1$s]";

	/**
	 * Pattern for formatting tenant info in MDC
	 */
	private static final String MDC_TENANT_INFO_PATTERN = "[T:%s]";

	/**
	 * Pattern for parsing node type from MDC. Needs to be consistent with
	 * {@link #MDC_NODE_TYPE_PATTERN}.
	 */
	private static final Pattern MDC_NODE_TYPE_PARSING = Pattern.compile("\\[NT:([a-zA-Z0-9]*)\\]");

	/**
	 * template for formatting sessionId in logfile
	 */
	private static final String MDC_SESSIONID_TEMPLATE = "[SID:%s]";

	/**
	 * Template specifying the log file name to search for. Will be completed
	 * with "svc" for services or "mgt" for management.
	 */
	private static final String NODE_TYPE_LOGFILE_NAME_TEMPLATE = "log4j_%s.xml";

	/**
	 * Default log file name to look for, if no node type is available or the
	 * log is read as resource from the classloader.
	 */
	private static final String DEFAULT_LOGFILENAME = "log4j2.xml";

	private static final String[] AVAILABLE_LOG_LEVELS = new String[]{
			Level.TRACE.toString(),
			Level.DEBUG.toString(),
			Level.INFO.toString(),
			Level.WARN.toString(),
			Level.ERROR.toString()
	};

	/**
	 * When the items of a list shall be written to log, SSMS will write this number of items at most and then truncate the list.
	 */
	private static final int MAX_LOGGED_LIST_SIZE = 20;

	/**
	 * prevents creating objects externally.
	 */
	private LoggerUtils() {
	}

	/**
	 * (re-) initializes log4j2 logging system. The method is called during
	 * startup and when {@link KernelSettings} changed.
	 * 
	 * Firstly, it is checked whether a node-type specific file is places in
	 * $SSMS_HOME (cf. {@link #NODE_TYPE_LOGFILE_NAME_TEMPLATE}). This file has
	 * precedence.
	 * 
	 * If no log configuration is placed in $SSMS_HOME,
	 * {@link #DEFAULT_LOGFILENAME} is load from the class loader. Additionally,
	 * the log level as configured in KernelSettings is set for the default SSMS
	 * logger, the root logger and, if specified, additional loggers being named
	 * in KernelSettings.
	 *
	 */
	public static Logger initLog4j(final String defaultLogger, final KernelSettings kernelSettings) {

		SsmsNodeType ssmsNodeType = SettingsProducer.getNodeType();
		File configFile;
		if (ssmsNodeType == null) {
			configFile = new File(SettingsProducer.getSsmsHome(), DEFAULT_LOGFILENAME);
		} else {
			configFile = new File(SettingsProducer.getSsmsHome(),
					String.format(NODE_TYPE_LOGFILE_NAME_TEMPLATE, ssmsNodeType.name().toLowerCase()));
		}

		LoggerContext ctx = (LoggerContext) LogManager.getContext(false);

		if (configFile.exists()) {
			ctx.setConfigLocation(configFile.toURI());
			adjustLogLevels(ctx, defaultLogger, kernelSettings);
		} else {
			ClassLoader loader = Thread.currentThread().getContextClassLoader();
			URL url = loader.getResource(DEFAULT_LOGFILENAME);
			try {
				ctx.setConfigLocation(Objects.requireNonNull(url).toURI());
				adjustLogLevels(ctx, defaultLogger, kernelSettings);
			} catch (URISyntaxException e) {
				LogManager.getRootLogger().error("Cannot reload logger configuration from URL.", e);
			}
		}

		ctx.updateLoggers();
		return LogManager.getLogger(defaultLogger);
	}

	/**
	 * Adjusts the log level of the default logger as well as additional
	 * loggers that are configured in {@link KernelSettings}.
	 * 
	 * Please note that loggers need to be updated using the LoggerContext
	 * interface for changes to take effect.
	 * 
	 * @param ctx
	 *            LoggerContext to work on.
	 * @param defaultLogger
	 *            Name of default SSMS logger, usually
	 *            {@link #SSMS_LOGGER_BASE_NAME}.
	 * @param kernelSettings
	 *            Reference to the kernel settings.
	 */
	private static void adjustLogLevels(final LoggerContext ctx, final String defaultLogger,
			final KernelSettings kernelSettings) {
		final String additionalLoggers = kernelSettings.getAdditionalLoggers();
		final Level level = Level.toLevel(kernelSettings.getLogLevel());

		if (additionalLoggers.equalsIgnoreCase("all")) {
			setLevel(ctx, LogManager.getRootLogger(), level);
		} else {
			String[] loggers = additionalLoggers.split(";");
			for (String logger : loggers) {
				if (logger.trim().length() > 0) {
					setLevel(ctx, LogManager.getLogger(logger.trim()), level);
				}
			}
		}
		Logger logger = LogManager.getLogger(defaultLogger);
		if (logger != null) {
			setLevel(ctx, logger, level);
		}
	}

	/***
	 * adjusts the log level for all loggers
	 *
	 * @param kernelSettings
	 * 							 reference to the kernel settings.
	 * @throws IllegalArgumentException if log level is invalid
	 */
	public static void adjustLogLevels(final KernelSettings kernelSettings) throws IllegalArgumentException  {
		String level = kernelSettings.getLogLevel();
		if (level == null || level.trim().isEmpty() || Arrays.stream(AVAILABLE_LOG_LEVELS).noneMatch(level::equals)) {
			throw new IllegalArgumentException(String.format("Log level %s  is not valid.", level));
		}
		Level logLevelFromSettings = Level.toLevel(level);
		LoggerContext ctx = (LoggerContext) LogManager.getContext(false);
		Configuration config = ctx.getConfiguration();
		LoggerConfig loggerConfig = config.getLoggerConfig(LogManager.ROOT_LOGGER_NAME);
		loggerConfig.setLevel(logLevelFromSettings);
		ctx.updateLoggers();
	}

	/**
	 * adjusts log level of given logger in given context.
	 * 
	 * @param ctx LoggerContext to alter
	 * @param logger logger to change setting for
	 * @param level level to adjust to
	 */
	private static void setLevel(final LoggerContext ctx, final Logger logger, final Level level) {
		Configuration conf = ctx.getConfiguration();
		LoggerConfig lconf = conf.getLoggerConfig(logger.getName());
		lconf.setLevel(level);
	}

	/**
	 * Sets MDC context to mark logfiles as MGT.
	 */
	public static void setMGT() {
		setMdcNodeType(SsmsNodeType.MGT);
	}

	/**
	 * Sets MDC context to mark logfiles as SVC.
	 */
	public static void setSVC() {
		setMdcNodeType(SsmsNodeType.SVC);
	}

	/**
	 * Sets node type (MGT or SVC) to logger's MDC context. 
	 * If provided nodeType is <code>null</code>, respective entry in MDC context is removed. 
	 *  
	 * @param nodeType The node type to set to MDC.
	 */
	public static void setMdcNodeType(SsmsNodeType nodeType) {
		if (nodeType != null) {
			MDC.put(MDC_NODE_TYPE, String.format(MDC_NODE_TYPE_PATTERN, nodeType.name()));
		} else {
			removeMdcNodeType();
		}
	}

	/**
	 * removes the node type from logger's MDC.
	 */
	private static void removeMdcNodeType() {
		MDC.remove(MDC_NODE_TYPE);
	}

	/**
	 * Sets tenant info to logger's MDC context.
	 *
	 * @param tenantInfo The tenant info to set to MDC.
	 */
	public static void setMdcTenantInfo(String tenantInfo) {
		if (tenantInfo != null) {
			MDC.put(MDC_TENANT_INFO, String.format(MDC_TENANT_INFO_PATTERN, tenantInfo));
		}
	}


	/**
	 *  Sets tenant info to logger's MDC context.
	 * @param tenantUUID
	 * @param tenantId
	 */
	public static void setMdcTenantInfo(String tenantUUID, String tenantId) {
		String tenantInfo = String.format("%s.%s", tenantUUID, tenantId);
		setMdcTenantInfo(tenantInfo);
	}

	/**
	 * Reads current node type from MDC context.
	 * 
	 * @return SsmsNodeType or <code>null</code>
	 */
	public static SsmsNodeType getContextNodeType() {
		final Object obj = MDC.get(MDC_NODE_TYPE);
		if (obj == null) {
			return null;
		}

		if (obj instanceof String) {
			final Matcher m = MDC_NODE_TYPE_PARSING.matcher((String) obj);
			if (m.find()) {
				final String type = m.group(1);

				if (type != null) {
					return SsmsNodeType.valueOf(type);
				}
			}
		}
		return null;
	}

	/**
	 * This method will log the given exception t.
	 *
	 * If it is not a database related problem the stacktrace will always be
	 * logged, otherwise the stacktrace will only be logged if debug level is
	 * enabled.
	 *
	 * @param level
	 *            log level of the message (mandatory, not null)
	 *
	 * @param logMessage
	 *            logMessage (without the message of the exception) (mandatory,
	 *            not null)
	 *
	 * @param t
	 *            exception that caused writing this log (optional, can be null)
	 * 
	 * @deprecated Use log4j2 interface instead
	 */
	@Deprecated
	public static void logException(org.apache.log4j.Logger logger, org.apache.log4j.Level level, String logMessage,
			Throwable t) {

		assert (logger != null);
		assert (level != null);

		if (SQLHelper.isDatabaseConnectionRelatedException(t)) {
			if (t == null || logger.isDebugEnabled() || t instanceof NullPointerException) {
				logger.log(level, logMessage, t);
			} else {
				logger.log(level, logMessage + ": " + t);

			}
		} else {
			logger.log(level, logMessage, t);
		}
	}

	/**
	 * This method will log the given exception t. This version of the method
	 * handles log4j 2 loggers.
	 *
	 * If it is not a database related problem the stacktrace will always be
	 * logged, otherwise the stacktrace will only be logged if debug level is
	 * enabled.
	 *
	 * @param level
	 *            log level of the message (mandatory, not null)
	 *
	 * @param logMessage
	 *            logMessage (without the message of the exception) (mandatory,
	 *            not null)
	 *
	 * @param t
	 *            exception that caused writing this log (optional, can be null)
	 */
	public static void logException(final Logger logger, final Level level, final String logMessage,
			final Throwable t) {

		assert (logger != null);
		assert (level != null);

		if (SQLHelper.isDatabaseConnectionRelatedException(t)) {
			if (t == null || logger.isDebugEnabled() || t instanceof NullPointerException) {
				logger.log(level, logMessage, t);
			} else {
				logger.log(level, logMessage + ": " + t);

			}
		} else {
			logger.log(level, logMessage, t);
		}
	}

	/**
	 * Sets session Id as MDC context.
	 * 
	 * @param sessionId session id
	 */
	public static void putSessionContext(final String sessionId) {
		MDC.put(MDC_SESSIONID, String.format(MDC_SESSIONID_TEMPLATE, sessionId));
	}

	/**
	 * removes session Id MDC context.
	 */
	public static void removeSessionContext() {
		MDC.remove(MDC_SESSIONID);
	}

	/**
	 * When the items of a list shall be written to log, SSMS truncates the list if there are more items than maxSize. <br>
	 *
	 * NOTE: There is a global maximum (MAX_LOGGED_LIST_SIZE) that cannot be outbid.
	 *
	 * @param list Contains the items to be logged.
	 * @param message This message will be set as a prefix to the log output.
	 * @param maxSize SSMS will write this number of items at most. The other items will not be logged.
	 * @return the truncated list as string
	 */
	public static String createListForLog(List<?> list, String message, int maxSize) {
		if (maxSize > MAX_LOGGED_LIST_SIZE || maxSize < 1) {
			maxSize = MAX_LOGGED_LIST_SIZE;
		}

		List<?> itemsToLog = (List<?>) list.stream().limit(maxSize).collect(Collectors.toList());
		StringBuilder sb = new StringBuilder(500);
		sb.append(message);
		if (list.size() > maxSize) {
			sb.append(" (truncated; total size=").append(list.size()).append(")");
		}
		sb.append(": ").append(itemsToLog);
		return sb.toString();
	}
}
