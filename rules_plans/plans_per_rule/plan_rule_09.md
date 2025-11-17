# Rule 9: Database Management System Support

## Detection Patterns
```bash
# Find database-specific configurations
grep -r "hibernate\.dialect|jakarta\.persistence\.jdbc|DatabaseTypes|@GeneratedValue|@SequenceGenerator" \
  --include="*.{java,xml,properties}"

# Find EntityManager producers
grep -r "EntityManager|EntityManagerFactory|@Produces" \
  --include="*.java"

# Find persistence configuration
find . -name "persistence.xml"
```

## Transformations

### 1. Multi-Database EntityManager Producers
**Pattern**: Create separate producer classes for each DBMS (Oracle, MySQL, PostgreSQL, MSSQL, HSQL)
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerOracleProducer.java`

**AFTER**:
```java
@ApplicationScoped
public class EntityManagerOracleProducer extends EntityManagerProducerTest {

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() throws Exception {
        return super.produceEntityManager();
    }

    protected Map<String, String> getSetting() {
        Map<String, String> settings = new HashMap<>();
        Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.ORACLE);

        String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
                + "/"
                + databaseProperties.getProperty(DATABASE_NAME);

        settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
        settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
        settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
        settings.put("jakarta.persistence.jdbc.driver", DatabaseTypes.ORACLE.getDriver());
        settings.put("hibernate.dialect", DatabaseTypes.ORACLE.getHibernateDialect());

        return settings;
    }

    @Override
    protected DatabaseTypes getDbType() {
        return DatabaseTypes.ORACLE;
    }
}
```

### 2. DatabaseTypes Enum with All DBMS
**Pattern**: Centralized enum containing connection details and dialects for all supported databases
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/logic/DatabaseTypes.java`

**AFTER**:
```java
public enum DatabaseTypes {
    MYSQL("mysql", 3306, "MySQL Server", "jdbc:mysql",
          "com.mysql.jdbc.Driver",
          "org.hibernate.dialect.MySQLInnoDBDialect", false,
          "jdbc:mysql://" + DEFAULT_HOST + ":3306/" + DEFAULT_DB,
          "?useUnicode=true&characterEncoding=utf-8"),

    MSSQL("mssql", 1433, "MS SQL Server", "jdbc:sqlserver",
          "com.microsoft.sqlserver.jdbc.SQLServerDriver",
          "com.kobil.ssms.kernel.logic.jpa.SsmsSQLServerDialect", false,
          "jdbc:sqlserver://" + DEFAULT_HOST + ":1433;databaseName=" + DEFAULT_DB,
          ";encrypt=false"),

    ORACLE("oracle", 1521, "Oracle DB Server", "jdbc:oracle:thin",
           "oracle.jdbc.driver.OracleDriver",
           "org.hibernate.dialect.Oracle10gDialect", false,
           "jdbc:oracle:thin:@(DESCRIPTION=(LOAD_BALANCE=on)(ADDRESS=(PROTOCOL=TCP)(HOST="
           + DEFAULT_HOST + ")(PORT=1521))(CONNECT_DATA=(SERVICE_NAME=" + DEFAULT_DB + ")))",
           null),

    POSTGRESQL("postgresql", 5432, "PostgreSQL Server", "jdbc:postgresql",
               "org.postgresql.Driver",
               "com.kobil.ssms.kernel.logic.jpa.SsmsPostgreSqlDialect", false,
               "jdbc:postgresql://" + DEFAULT_HOST + ":5432/" + DEFAULT_DB,
               null),

    HSQL("hsql", 0, "HSSQL_Mem", "jdbc:hsqldb:mem", null,
         "org.hibernate.dialect.HSQLDialect", true, null, null);

    private String driver;
    private String hibernateDialect;
    private boolean forTestOnly;

    public String getDriver() { return driver; }
    public String getHibernateDialect() { return hibernateDialect; }
    public boolean isForTestOnly() { return forTestOnly; }
}
```

### 3. MySQL EntityManager Configuration with C3P0 Pool
**Pattern**: MySQL requires specific connection pool settings
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerMySqlProducer.java:58-69`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MYSQL);

    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + "/" + databaseProperties.getProperty(DATABASE_NAME);

    // C3P0 connection pool settings
    settings.put(HibernateC3P0ConnectionPoolSettings.CHECKOUT_TIMEOUT, Integer.toString(30000));
    settings.put(HibernateC3P0ConnectionPoolSettings.TIMEOUT, Integer.toString(600));
    settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_ATTEMPTS, Integer.toString(30));
    settings.put(HibernateC3P0ConnectionPoolSettings.ACQUIRE_RETRY_DELAY, Integer.toString(1000));
    settings.put(HibernateC3P0ConnectionPoolSettings.MIN_SIZE, Integer.toString(1));
    settings.put(HibernateC3P0ConnectionPoolSettings.MAX_SIZE, Integer.toString(15));

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("hibernate.dialect", "org.hibernate.dialect.MySQLInnoDBDialect");

    return settings;
}
```

### 4. PostgreSQL Connection Test Configuration
**Pattern**: PostgreSQL requires connection testing configuration
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerPostgreSqlProducer.java:55-63`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.POSTGRESQL);

    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + "/" + databaseProperties.getProperty(DATABASE_NAME);

    // PostgreSQL connection testing
    settings.put("hibernate.c3p0.preferredTestQuery", "SELECT 1");
    settings.put("hibernate.c3p0.testConnectionOnCheckout", "true");

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("jakarta.persistence.jdbc.driver", DatabaseTypes.POSTGRESQL.getDriver());
    settings.put("hibernate.dialect", DatabaseTypes.POSTGRESQL.getHibernateDialect());

    return settings;
}
```

### 5. HSQL In-Memory Database for Testing
**Pattern**: HSQL configured for automated test suites with in-memory database
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerHSQLProducer.java:27-64`

**AFTER**:
```java
@ApplicationScoped
public class EntityManagerHSQLProducer extends EntityManagerProducerTest {
    private static final String SQLDB_URL = "jdbc:hsqldb:mem:ssms_db_test";
    private static final String SQLDB_PASS = "root";
    private static final String SQLDB_USER = "root";

    protected Map<String, String> getSetting() {
        Properties databaseProperties = UnitTestUtils.getDatabaseProperties(this.getDbType());

        String dburl = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_URL);
        String dbUsername = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_USER);
        String dbPass = UnitTestUtils.loadValue(databaseProperties, DatabaseUtils.DATABASE_PASS);

        Map<String, String> settings = new HashMap<>();
        settings.put("jakarta.persistence.jdbc.user", StringUtils.isEmpty(dbUsername) ? SQLDB_USER : dbUsername);
        settings.put("jakarta.persistence.jdbc.password", StringUtils.isEmpty(dbPass) ? SQLDB_PASS : dbPass);
        settings.put("jakarta.persistence.jdbc.url", StringUtils.isEmpty(dburl) ? SQLDB_URL : dburl);
        settings.put("hibernate.dialect", "org.hibernate.dialect.HSQLDialect");

        return settings;
    }

    @Override
    protected DatabaseTypes getDbType() {
        return DatabaseTypes.HSQL;
    }
}
```

### 6. Unified ID Generation with @SequenceGenerator
**Pattern**: Use GenerationType.AUTO with @SequenceGenerator for cross-database compatibility
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/java/com/kobil/ssms/kernel/logic/entity/KernelGroup.java:40-41`

**AFTER**:
```java
@Entity
@Table(name = "KERNEL_GROUP")
public class KernelGroup implements Serializable {

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy=GenerationType.AUTO, generator = "KERNELGROUPG1")
    @SequenceGenerator(name = "KERNELGROUPG1", sequenceName = "inc_kernel_group_id")
    private Long id;

    // Other fields
}
```

### 7. MS SQL Server URL Format
**Pattern**: MSSQL uses semicolon-delimited parameters in JDBC URL
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/test/java/com/kobil/ssms/test/EntityManagerMsSqlProducer.java:52-60`

**AFTER**:
```java
protected Map<String, String> getSetting() {
    Map<String, String> settings = new HashMap<>();
    Properties databaseProperties = UnitTestUtils.getDatabaseProperties(DatabaseTypes.MSSQL);

    // MSSQL uses semicolon separator
    String fullDbUrl = databaseProperties.getProperty(DatabaseUtils.DATABASE_URL)
            + ";databaseName="
            + databaseProperties.getProperty(DATABASE_NAME);

    settings.put("jakarta.persistence.jdbc.user", databaseProperties.getProperty(DatabaseUtils.DATABASE_USER));
    settings.put("jakarta.persistence.jdbc.password", databaseProperties.getProperty(DatabaseUtils.DATABASE_PASS));
    settings.put("jakarta.persistence.jdbc.url", fullDbUrl);
    settings.put("hibernate.dialect", DatabaseTypes.MSSQL.getHibernateDialect());

    return settings;
}
```

## Documentation
- Hibernate Dialect Best Practices: https://vladmihalcea.com/hibernate-dialect/
- Jakarta EE JPA Configuration: https://quarkus.io/guides/hibernate-orm
- Multi-Database JDBC Configuration: https://thorben-janssen.com/jdbc-connection-and-dialect-in-hibernate/

## Actions
1. Create DatabaseTypes enum with all 5 DBMS configurations (Oracle, MySQL, PostgreSQL, MSSQL, HSQL)
2. Implement separate EntityManager producer classes for each database
3. Configure database-specific connection pool settings (C3P0 for MySQL, connection testing for PostgreSQL)
4. Update entity ID generation to use @GeneratedValue with @SequenceGenerator for cross-database compatibility
5. Update JDBC URL formats per database requirements (semicolon for MSSQL, forward slash for others)
6. Ensure HSQL is configured with in-memory database for automated tests only (forTestOnly = true)
7. Set hibernate.dialect explicitly for each database in EntityManager settings
