package com.kobil.ssms.kernel.logic.syncservice;

import org.apache.log4j.Logger;

/**
 * Log task information to separate log file. </br></br>
 * 
 * log4j.properties File 
 * <pre>
 * <code>  
	log4j.logger.ABSv3Logger = INFO, ABSv3
	log4j.additivity.ABSv3Logger = false
	log4j.appender.ABSv3=org.apache.log4j.RollingFileAppender
	log4j.appender.ABSv3.layout=org.apache.log4j.PatternLayout
	log4j.appender.ABSv3.layout.ConversionPattern=%m%n
	log4j.appender.ABSv3.File=${SSMS_HOME}/addressBookServer/ABSv3-MGT.csv
	log4j.appender.ABSv3.append = true
	log4j.appender.ABSv3.MaxFileSize = 1GB
	log4j.appender.ABSv3.MaxBackupIndex = 1000
	log4j.appender.ABSv3.encoding=UTF-8
 * </code>
 * </pre>
 * 
 * log4j2.xml file
 * <pre>
 * {@code 
  <Configuration>
 		<RollingFile name="ABSv3"
 			fileName="${log-path}/addressBookServer/ABSv3-MGT.csv"
 			filePattern="${log-path}/addressBookServer/ABSv3-MGT-%d{yyyy-MM-dd}.csv"
 			append="true">
  			<PatternLayout>
 				<pattern>%m%n</pattern>
 			</PatternLayout>
 			<Policies>
 				<SizeBasedTriggeringPolicy size="1GB" />
 			</Policies>
 			<DefaultRolloverStrategy max="1000" />
 		</RollingFile>	

		<RollingFile name="ABSv3HttpConnectionPooling" fileName="${log-path}/addressBookServer/ABSv3-MGT-ConnPool.log"
			filePattern="${log-path}/addressBookServer/ABSv3-MGT-ConnPool%d{yyyy-MM-dd}.log">
			<PatternLayout
				pattern="%d{yyyy-MM-dd'T'HH:mm:ss.SSSZ} %-5p %X{MDC_MGT}[%t]%X{MDC_SESSIONID}[%C{2}.%M:%L]: %m%n" />
			<Policies>
				<TimeBasedTriggeringPolicy interval="1" />
			</Policies>
		</RollingFile>
		
 		<Loggers>
 		   	 <Logger name="ABSv3Logger" level="info" additivity="false">
 	           <AppenderRef ref="ABSv3"/>
 			</Logger>
 	 	    
 	 	    <Logger name="org.apache.http" level="debug" additivity="false">
 	           <AppenderRef ref="ABSv3HttpConnectionPooling"/>
 			</Logger>
 		</Loggers>

 	</Configuration>
 * }
 * </pre>
 *
 * @author Tarana Desai
 *
 */
public class SyncServiceLogger {
	
	private static final Logger ABSv3Logger = Logger.getLogger("ABSv3Logger");

	/**
	 * Log task information to separate log file. <br>
	 * This method is called in case a task can currently not be processed, i.e. cannot send to the address book server.
	 * 
	 * @param task
	 */
	public static void writeToLog(SsmsDataSyncTask task) {
		ABSv3Logger.info(task.toCSV());
	}
}
