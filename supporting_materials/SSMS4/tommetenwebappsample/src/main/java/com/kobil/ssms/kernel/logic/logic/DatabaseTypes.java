package com.kobil.ssms.kernel.logic.logic;

import com.kobil.ssms.kernel.logic.logic.settings.config.DatabaseConfig;


public enum DatabaseTypes {
	
	MYSQL(
			"mysql",
			3306,
			"MySQL Server",
			"jdbc:mysql",
			"com.mysql.jdbc.Driver",
			"org.hibernate.dialect.MySQLInnoDBDialect",
			false,
			"jdbc:mysql://" + DatabaseConfig.DEFAULT_HOST_NAME + ":3306/" + DatabaseConfig.DEFAULT_DATABASE_NAME,
			"?useUnicode=true&characterEncoding=utf-8&clobCharacterEncoding=utf-8"),
	MSSQL(
			"mssql",
			1433,
			"MS SQL Server",
			"jdbc:sqlserver",
			"com.microsoft.sqlserver.jdbc.SQLServerDriver",
			"com.kobil.ssms.kernel.logic.jpa.SsmsSQLServerDialect",
			false,
			"jdbc:sqlserver://" + DatabaseConfig.DEFAULT_HOST_NAME + ":1433;databaseName=" + DatabaseConfig.DEFAULT_DATABASE_NAME,
			";encrypt=false"),
	HSQL("hsql", 0, "HSSQL_Mem", "jdbc:hsqldb:mem", null, "org.hibernate.dialect.HSQLDialect", true, null, null),
	ORACLE(
			"oracle",
			1521,
			"Oracle DB Server",
			"jdbc:oracle:thin",
			"oracle.jdbc.driver.OracleDriver",
			"org.hibernate.dialect.Oracle10gDialect",
			false,
			"jdbc:oracle:thin:@(DESCRIPTION=(LOAD_BALANCE=on)(ADDRESS=(PROTOCOL=TCP)(HOST=" + DatabaseConfig.DEFAULT_HOST_NAME
			+ ")(PORT=1521))(CONNECT_DATA=(SERVICE_NAME=" + DatabaseConfig.DEFAULT_DATABASE_NAME + ")))",
			null),
	POSTGRESQL(
			"postgresql",
			5432,
			"PostgreSQL Server",
			"jdbc:postgresql",
			"org.postgresql.Driver",
			"com.kobil.ssms.kernel.logic.jpa.SsmsPostgreSqlDialect",
			false,
			"jdbc:postgresql://" + DatabaseConfig.DEFAULT_HOST_NAME + ":5432/" + DatabaseConfig.DEFAULT_DATABASE_NAME,
			null);

	private String type;
	private int defaultPort;
	private String displayName;
	private String protocol;
	private String driver;
	private String hibernateDialect;
	private boolean forTestOnly;
	private String defaultJdbcURL;
	private String additionalParameters;
	
	
	private DatabaseTypes(String type, int defaultPort, String displayName, String protocol, String driver,
			String hibernateDialect, boolean forTestOnly, String defaultJdbcURL, String additionalParameters) {
		
		this.type = type;
		this.defaultPort = defaultPort;
		this.displayName = displayName;
		this.protocol = protocol;
		this.driver = driver;
		this.hibernateDialect = hibernateDialect;
		this.forTestOnly = forTestOnly;
		this.defaultJdbcURL = defaultJdbcURL;
		this.additionalParameters = additionalParameters;
	}

	public String getType() {
		return type;
	}

	public int getDefaultPort() {
		return defaultPort;
	}
	
	public String getProtocol() {
		return protocol;
	}
	
	public String getDriver() {
		return driver;
	}
	
	public String getDisplayName() {
		return displayName;
	}

	public boolean isForTestOnly() {
		return forTestOnly;
	}

	public String getHibernateDialect() {
		return hibernateDialect;
	}
	
	public String getDefaultJdbcURL() {
		return defaultJdbcURL;
	}

	public String getAdditionalParameters() {
		return additionalParameters;
	}
}
