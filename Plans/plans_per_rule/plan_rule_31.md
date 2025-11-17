# Rule 31: TLS Connectivity

## Detection Patterns
```bash
# Find datasource configurations
grep -r "quarkus\.datasource\|jdbc\.url\|datasource\.jdbc" --include="*.{properties,yml,yaml}" .

# Find JDBC URL configurations
grep -r "jdbc:postgresql\|jdbc:mysql\|jdbc:oracle\|jdbc:sqlserver" --include="*.{java,properties,yml,yaml}" .

# Find existing SSL/TLS configurations
grep -r "ssl=\|sslMode\|encrypt=\|sslProtocol\|enabledTLSProtocols" --include="*.{java,properties,yml,yaml,xml}" .

# Find JVM TLS configurations
grep -r "jdk\.tls\.client\.protocols\|https\.protocols\|sslEnabledProtocols" --include="*.{xml,properties,yml,yaml,sh}" .

# Find trust/keystore configurations
grep -r "trustStore\|keyStore\|trust-certificate\|key-certificate" --include="*.{java,properties,yml,yaml,xml}" .
```

## Transformations

### 1. Quarkus PostgreSQL TLS Configuration
**Pattern**: Enable TLS 1.1, 1.2, 1.3 for PostgreSQL connections
**Source**: `https://quarkus.io/guides/datasource`, `https://jdbc.postgresql.org/documentation/ssl/`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: postgresql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:postgresql://host:5432/database?ssl=true&sslmode=verify-full
      additional-jdbc-properties:
        sslrootcert: /path/to/ca.crt
        sslcert: /path/to/client.crt
        sslkey: /path/to/client.pk8
```

### 2. Quarkus MySQL TLS Configuration
**Pattern**: Enable TLS 1.2, 1.3 protocols for MySQL connections
**Source**: `https://dev.mysql.com/doc/connector-j/en/connector-j-reference-using-ssl.html`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: mysql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:mysql://host:3306/database?enabledTLSProtocols=TLSv1.2,TLSv1.3&sslMode=VERIFY_CA
      additional-jdbc-properties:
        trustCertificateKeyStoreUrl: file:/path/to/truststore.jks
        trustCertificateKeyStorePassword: ${TRUSTSTORE_PASSWORD}
        clientCertificateKeyStoreUrl: file:/path/to/keystore.jks
        clientCertificateKeyStorePassword: ${KEYSTORE_PASSWORD}
```

### 3. Quarkus Oracle TLS Configuration
**Pattern**: Configure TCPS protocol and TLS 1.2 for Oracle connections
**Source**: `https://docs.oracle.com/cd/B19306_01/java.102/b14355/sslthin.htm`
**AFTER**:
```yaml
quarkus:
  datasource:
    db-kind: oracle
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCPS)(HOST=host)(PORT=2484))(CONNECT_DATA=(SERVICE_NAME=service_name)))
      additional-jdbc-properties:
        oracle.net.ssl_version: "1.2"
        oracle.net.authentication_services: "TCPS"
        oracle.net.ssl_server_dn_match: "false"
        javax.net.ssl.trustStore: /path/to/truststore.jks
        javax.net.ssl.trustStorePassword: ${TRUSTSTORE_PASSWORD}
        javax.net.ssl.keyStore: /path/to/keystore.jks
        javax.net.ssl.keyStorePassword: ${KEYSTORE_PASSWORD}
```

### 4. Quarkus MSSQL TLS Configuration
**Pattern**: Enable TLS 1.2 (or 1.3 with MSSQL 2022+) for SQL Server connections
**Source**: `https://learn.microsoft.com/en-us/sql/connect/jdbc/understanding-ssl-support`, `https://github.com/Microsoft/mssql-jdbc/wiki/SSLProtocol`
**AFTER**:
```yaml
# TLS 1.2 (MSSQL Server 2012+)
quarkus:
  datasource:
    db-kind: mssql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:sqlserver://host:1433;databaseName=database;encrypt=true;sslProtocol=TLSv1.2;trustServerCertificate=false
      additional-jdbc-properties:
        trustStore: /path/to/truststore.jks
        trustStorePassword: ${TRUSTSTORE_PASSWORD}

# TLS 1.3 (MSSQL Server 2022+ with driver 10.1+)
quarkus:
  datasource:
    db-kind: mssql
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    jdbc:
      url: jdbc:sqlserver://host:1433;databaseName=database;encrypt=strict
```

### 5. JVM Client TLS Protocol Configuration
**Pattern**: Enable TLS 1.1, 1.2, 1.3 at JVM level for outgoing connections
**Source**: `supporting_materials/SSMS3/howto/how-to-articles/ssms-with-tls13.md:18`
**AFTER**:
```properties
# application.properties or JVM arguments
quarkus.native.additional-build-args=-Djdk.tls.client.protocols=TLSv1.3,TLSv1.2,TLSv1.1
```

### 6. Reactive Datasource TLS Configuration
**Pattern**: Configure TLS with PEM certificates for reactive drivers
**Source**: `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
quarkus:
  datasource:
    reactive:
      # PostgreSQL SSL mode
      postgresql:
        ssl-mode: verify-full
      # MySQL SSL mode
      mysql:
        ssl-mode: required
      # MSSQL SSL enable
      mssql:
        ssl: true
      # Trust certificate (PEM format)
      trust-certificate-pem:
        certs: /path/to/ca-cert.pem
      # Client certificate (PEM format)
      key-certificate-pem:
        keys: /path/to/client-key.pem
        certs: /path/to/client-cert.pem
      # Or use JKS/PKCS12
      trust-certificate-jks:
        path: /path/to/truststore.jks
        password: ${TRUSTSTORE_PASSWORD}
      key-certificate-jks:
        path: /path/to/keystore.jks
        password: ${KEYSTORE_PASSWORD}
      # Hostname verification
      hostname-verification-algorithm: HTTPS
```

### 7. Multi-Datasource TLS Configuration
**Pattern**: Configure multiple named datasources with different TLS requirements
**Source**: `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
quarkus:
  datasource:
    # PostgreSQL datasource
    pg:
      db-kind: postgresql
      username: ${PG_USERNAME}
      password: ${PG_PASSWORD}
      jdbc:
        url: jdbc:postgresql://pghost:5432/db?ssl=true&sslmode=verify-full

    # MySQL datasource
    mysql:
      db-kind: mysql
      username: ${MYSQL_USERNAME}
      password: ${MYSQL_PASSWORD}
      jdbc:
        url: jdbc:mysql://mysqlhost:3306/db?enabledTLSProtocols=TLSv1.2,TLSv1.3&sslMode=VERIFY_CA

    # Oracle datasource
    oracle:
      db-kind: oracle
      username: ${ORACLE_USERNAME}
      password: ${ORACLE_PASSWORD}
      jdbc:
        url: jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCPS)(HOST=oraclehost)(PORT=2484))(CONNECT_DATA=(SERVICE_NAME=service)))
        additional-jdbc-properties:
          oracle.net.ssl_version: "1.2"

    # MSSQL datasource
    mssql:
      db-kind: mssql
      username: ${MSSQL_USERNAME}
      password: ${MSSQL_PASSWORD}
      jdbc:
        url: jdbc:sqlserver://mssqlhost:1433;databaseName=db;encrypt=true;sslProtocol=TLSv1.2
```

### 8. Certificate-Based Authentication Configuration
**Pattern**: Configure client certificates for database authentication
**Source**: `https://jdbc.postgresql.org/documentation/ssl/`, `https://quarkus.io/guides/datasource`
**AFTER**:
```yaml
# PostgreSQL with client certificate
quarkus:
  datasource:
    jdbc:
      url: jdbc:postgresql://host:5432/db?ssl=true&sslmode=verify-full&sslcert=/path/to/client.crt&sslkey=/path/to/client.pk8&sslrootcert=/path/to/ca.crt

# MySQL with client certificate
quarkus:
  datasource:
    jdbc:
      url: jdbc:mysql://host:3306/db?useSSL=true&requireSSL=true
      additional-jdbc-properties:
        clientCertificateKeyStoreUrl: file:/path/to/client-keystore.jks
        clientCertificateKeyStorePassword: ${CLIENT_KEYSTORE_PASSWORD}
        trustCertificateKeyStoreUrl: file:/path/to/truststore.jks
        trustCertificateKeyStorePassword: ${TRUSTSTORE_PASSWORD}
```

### 9. Non-TLS to TLS Migration Pattern
**Pattern**: Maintain backward compatibility during TLS rollout
**Source**: `supporting_materials/SSMS4/tommetenwebappsample/src/main/resources/application.yml:1`
**AFTER**:
```yaml
# Use profile-based configuration for gradual migration
%dev:
  quarkus:
    datasource:
      jdbc:
        url: jdbc:postgresql://localhost:5432/testdb  # Non-TLS for local dev

%prod:
  quarkus:
    datasource:
      jdbc:
        url: jdbc:postgresql://prodhost:5432/proddb?ssl=true&sslmode=verify-full  # TLS for production

# Or use environment variable toggle
quarkus:
  datasource:
    jdbc:
      url: ${DB_JDBC_URL:jdbc:postgresql://localhost:5432/db}  # Default non-TLS, override with TLS URL
```

## Documentation
- Quarkus Datasource Guide: https://quarkus.io/guides/datasource
- PostgreSQL JDBC SSL: https://jdbc.postgresql.org/documentation/ssl/
- MySQL Connector/J SSL: https://dev.mysql.com/doc/connector-j/en/connector-j-reference-using-ssl.html
- Oracle JDBC SSL: https://docs.oracle.com/cd/B19306_01/java.102/b14355/sslthin.htm
- MSSQL JDBC SSL: https://learn.microsoft.com/en-us/sql/connect/jdbc/understanding-ssl-support
- Java TLS Configuration: https://www.ibm.com/docs/en/sdk-java-technology/8?topic=customization-enabling-tls-13

## Actions
1. Update application.yml/properties files to add TLS-enabled JDBC URLs for all databases
2. Add additional-jdbc-properties for database-specific TLS parameters
3. Configure JVM arguments with -Djdk.tls.client.protocols=TLSv1.3,TLSv1.2,TLSv1.1
4. Create/configure trust stores and key stores with CA and client certificates
5. Test connections with each TLS version (1.1, 1.2, 1.3) to verify compatibility
6. Update test configurations to support both TLS and non-TLS modes
7. Document certificate paths and renewal procedures
