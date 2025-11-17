package com.kobil.ssms.kernel.logic.logic.settings.config;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * 
 * @author ashish.malode
 * 
 *
 */
@XmlType
@XmlRootElement (name ="mgtConPoolConfig")
public class MgtDbConnectionPoolConfig extends DbConnectionPoolConfig {

	private static final long serialVersionUID = 1L;
	
	/**
	 * default constructor setting default values
	 */
	public MgtDbConnectionPoolConfig() {
		 acquireIncrement = 2;
		 acquireRetryAttempts = 10;
		 acquireRetryDelay = 1000; // 1 second	
		 checkoutTimeout = 10000; // 10 seconds
		 databasePoolCheckConnectionInterval = 600;   // 10 minutes
		 databasePoolMaximum = 20;
		 databasePoolMinimum = 10;
		 databasePoolTimeout = 21600;  // 6 Hours
		 maxIdleTimeExcessConnections = 1200;  // 20 minutes;  // see for explanation: http://stackoverflow.com/questions/22695281/how-is-maxidletimeexcessconnections-different-from-maxidletime-in-c3p0
		 maxStatements = 50;
		 numHelperThreads = 5;
	}
	
	/**
	 * default constructor for creating a parameterized object
	 * 
	 * @param databasePoolCheckConnectionInterval
	 * @param databasePoolMinimum
	 * @param databasePoolTimeout
	 * @param checkoutTimeout
	 * @param maxStatements
	 * @param numHelperThreads
	 * @param acquireIncrement
	 * @param acquireRetryAttempts
	 * @param acquireRetryDelay
	 * @param maxIdleTimeExcessConnections
	 * @param databasePoolMaximum
	 */
	public MgtDbConnectionPoolConfig(int databasePoolCheckConnectionInterval, int databasePoolMinimum, int databasePoolTimeout, int checkoutTimeout,
		 int maxStatements, int numHelperThreads, int acquireIncrement, int	acquireRetryAttempts, int acquireRetryDelay, int maxIdleTimeExcessConnections,
		 int databasePoolMaximum){
		 this.databasePoolCheckConnectionInterval = databasePoolCheckConnectionInterval;
		 this.databasePoolMinimum = databasePoolMinimum;
		 this.databasePoolTimeout = databasePoolTimeout;
		 this.checkoutTimeout = checkoutTimeout; 
		 this.maxStatements = maxStatements;
		 this.numHelperThreads = numHelperThreads;
		 this.acquireIncrement = acquireIncrement;
		 this.acquireRetryAttempts = acquireRetryAttempts;
		 this.acquireRetryDelay = acquireRetryDelay; // 1 second	
		 this.maxIdleTimeExcessConnections = maxIdleTimeExcessConnections;  // 20 minutes;
		 this.databasePoolMaximum = databasePoolMaximum;		
	}

}
