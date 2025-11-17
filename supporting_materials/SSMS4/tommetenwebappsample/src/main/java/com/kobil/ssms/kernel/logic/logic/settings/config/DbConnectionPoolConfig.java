package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlType;


/**
 * 
 * @author ashish.malode
 * 
 *
 */
@XmlType
public abstract class DbConnectionPoolConfig implements Cloneable, Serializable {

	public DbConnectionPoolConfig() {
	}

	private static final long serialVersionUID = 1L;
	
	int databasePoolCheckConnectionInterval = 600;   // 10 minutes
	int databasePoolMinimum = 20;
	int databasePoolTimeout = 21600;  // 6 Hours
	int checkoutTimeout = 30000; // 30 seconds
	int maxStatements = 50;
	int numHelperThreads = 50;
	int acquireIncrement = 4;
	int acquireRetryAttempts = 30;
	int acquireRetryDelay = 1000; // 1 second	
	int maxIdleTimeExcessConnections = 1200;  // 20 minutes;
	int databasePoolMaximum = 200;

	public int getDatabasePoolMaximum() {
		return databasePoolMaximum;
	}

	public void setDatabasePoolMaximum(int databasePoolMaximum) {
		this.databasePoolMaximum = databasePoolMaximum;
	}

	public int getDatabasePoolCheckConnectionInterval() {
		return databasePoolCheckConnectionInterval;
	}

	public void setDatabasePoolCheckConnectionInterval(
			int databasePoolCheckConnectionInterval) {
		this.databasePoolCheckConnectionInterval = databasePoolCheckConnectionInterval;
	}

	public int getDatabasePoolMinimum() {
		return databasePoolMinimum;
	}

	public void setDatabasePoolMinimum(int databasePoolMinimum) {
		this.databasePoolMinimum = databasePoolMinimum;
	}

	public int getDatabasePoolTimeout() {
		return databasePoolTimeout;
	}

	public void setDatabasePoolTimeout(int databasePoolTimeout) {
		this.databasePoolTimeout = databasePoolTimeout;
	}

	public int getCheckoutTimeout() {
		return checkoutTimeout;
	}

	public void setCheckoutTimeout(int checkoutTimeout) {
		this.checkoutTimeout = checkoutTimeout;
	}

	public int getMaxStatements() {
		return maxStatements;
	}

	public void setMaxStatements(int maxStatements) {
		this.maxStatements = maxStatements;
	}

	public int getNumHelperThreads() {
		return numHelperThreads;
	}

	public void setNumHelperThreads(int numHelperThreads) {
		this.numHelperThreads = numHelperThreads;
	}

	public int getAcquireIncrement() {
		return acquireIncrement;
	}

	public void setAcquireIncrement(int acquireIncrement) {
		this.acquireIncrement = acquireIncrement;
	}

	public int getAcquireRetryAttempts() {
		return acquireRetryAttempts;
	}

	public void setAcquireRetryAttempts(int acquireRetryAttempts) {
		this.acquireRetryAttempts = acquireRetryAttempts;
	}

	public int getAcquireRetryDelay() {
		return acquireRetryDelay;
	}

	public void setAcquireRetryDelay(int acquireRetryDelay) {
		this.acquireRetryDelay = acquireRetryDelay;
	}

	public int getMaxIdleTimeExcessConnections() {
		return maxIdleTimeExcessConnections;
	}

	public void setMaxIdleTimeExcessConnections(int maxIdleTimeExcessConnections) {
		this.maxIdleTimeExcessConnections = maxIdleTimeExcessConnections;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

}
