
=====================================

See our current state, POC-SSMS-4-kernel:
SSMS4/tommetenwebappsample contains the current migration state of the kernel module (complete source of sub package logic; only a few tests; complete source and tests of lib-kobil-utils). At confluence we described all our changes and the current state of open TODOs:

 
# Change Log for POC

1.  The no more existing "import com.sun.xml.ws.client.BindingProviderProperties" was removed from class com.kobil.config.PortalLibConfig. The String constants BindingProviderProperties.CONNECT\_TIMEOUT and BindingProviderProperties.REQUEST\_TIMEOUT were replaced by their textual forms "[com.sun.xml.ws](http://com.sun.xml.ws).connect.timeout" and "[com.sun.xml.ws](http://com.sun.xml.ws).request.timeout".  
    Also JAXWSProperties.SSL\_SOCKET\_FACTORY was replaced with "[com.sun.xml.ws](http://com.sun.xml.ws).transport.https.client.SSLSocketFactory".  
    Same was done for class com.kobil.utils.soap.SoapWSUtils.
2.  Class com.kobil.utils.logs.HttpLogger was switched from log4j-1 to log4j-2.
    1.  Entries for log4j-2 were added to pom.xml.
3.  The test com.kobil.utils.FileUtilsTest.fileCopy\_ToRoot() was adjusted, because Java Platform Module System (JPMS) blocks some file operations since Java 16+.
4.  kernel-logic:
    1.  All packages in src.com.kobil.ssms.kernel of were moved to src.com.kobil.ssms.kernel.logic
    2.  All packages in src.com.kobil.ssms.pkitool of were moved to src.com.kobil.ssms.pkitool.logic
    3.  Files and folders in folder src\\META-INF were moved into new folder src\\META-INF\\kernel.
5.  lib-codec\_iaik was implemented to SSMS-4 as it was in SSMS-3
6.  Error in com.kobil.ssms.kernel.logic.logic.filter.jpa.JPAFilterFactory: java: Package org.hibernate.query.criteria.internal.path ist nicht vorhanden. Seems to be removed in hibernate-6:
    1.  In Hibernate 5.x existierte das Package **`org.hibernate.query.criteria.internal.path`** mit Klassen wie `AbstractPathImpl`, `PluralAttributePath`, `SingularAttributePath` usw.
    2.  In der Hibernate 6–Migration heißt es explizit, dass die proprietäre (interne) Criteria‑API entfernt oder stark überarbeitet wurde.)
    3.  Solution: The method JPAFilterFactory.isNeedCaseInsensitiveCompare(Expression) was rewritten (using AI). Note: The method is only used for PostgreSql.
7.  Mark all code that is commented out to omit time loss with "TODO out POC" (can be extended e.g. -JGROUPS). Maybe we must activate it later on.  
    Here is list of such code places:
    1.  "TODO out POC-C3P0"
    2.  "TODO out POC-JGROUPS"
    3.  "TODO out POC-KERNEL\_LOGIC\_TEST"
8.  quarkus-hibernate-validator was add in pom.xml
9.  Added dependencies for lib-codec-iaik and iaik\_jce to pom.xml.
    1.  Added repository nexus to pom.xml.
10.  com.kobil.ssms.kernel.logic.logic.jpa.DbTraceInterceptor: This class originally extended org.hibernate.EmptyInterceptor, but org.hibernate.EmptyInterceptor can no more be reached in hibernate-6
    1.  Solution: com.kobil.ssms.kernel.logic.logic.jpa.DbTraceInterceptor now implements org.hibernate.Interceptor
11.  The classes SsmsPostgreSqlDialect and SsmsSQLServerDialect handle special conversions for database types. They extend classes, which were removed in hibernate-6 (PostgreSQL10Dialect and SQLServer2012Dialect).
    1.  In a first step we remove SsmsPostgreSqlDialect and SsmsSQLServerDialect and hope, that their stuff is already implemented in hibernate-6.
12.  All classes regarding SCP (also known as ABS-sync) were removed from package com.kobil.ssms.kernel.logic.logic.syncservice.
13.  SSMS as RestClient: Use Quarkus REST (Reactive)
14.  Class LoggerUtils no more supports log4j-1:
    1.  The former used org.apache.log4j.MDC was replaced by org.apache.logging.log4j.ThreadContext
    2.  The deprecated method logException(org.apache.log4j.Logger logger, org.apache.log4j.Level level, String logMessage, Throwable t) was removed.
15.  BasicRestClient was simplified, but must be reviewed later:
    1.  Stuff like PoolingHttpClientConnectionManager, ApacheConnectorProvider and ConnectionSocketFactory was removed.
16.  All files in the converted package com.kobil.ssms.kernel.logic.presentation.rest (e.g. RestServicesResourceConfig) was removed, because SSMS's REST-interface will be setup with quarkus.
17.  SSMS 4 must not depend on jgroups, therefore jgroups was removed.
    1.  The jgroups dependency was removed from pom file.
    2.  The update of the 2nd layer cache was removed from all kernel entities.
18.  WeldUtils, WeldContextUtils: casts inserted (javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpSession)
19.  Missing getter and setter methods added to classes in package org.example: Kerneluser, TmsEvent, UsersBean.
20.  TraceWsHandler: Soap nodes adjusted to jakarta: Optional<SOAPElement> was replaced by Optional<Node>. A cast was added: (SOAPElement) operationElement.get()
21.  EntityManagerProducer: The interface jakarta.persistence.spi.PersistenceUnitInfo requires additional methods getScopeAnnotationName() and getQualifierAnnotationNames().
22.  log4j set to newest version 2.25.2.
23.  Fixed FilterDef in KernelTenantBase and KernelTenantCompositeIdBase
24.  EvictLinkedListTest: Compiler warnings solved for test class
25.  Existing tests converted to quarkus-junit5. Several compiler warnings solved in tests.
26.  kernel-logic-tests moved from wrong package com.kobil.ssms.codec to the correct package com.kobil.ssms.kernel.logic.logic.codec. Note logic.logic is due to the new structure
27.  ```
    First bunch of tests of kernel-logic converted to Junit5. Compiler warnings removed. When no solution was found or classes may be removed some time, the ending ".txt" was added at the end of files names. Folders: com.kobil.ssms.pkitool.logic, com.kobil.ssms.test, com.kobil.ssms.test, com.kobil.ssms.utilities
    ```
    
28.  ```
      
      
    
    ```
    

## TODO

1.  The no more existing "import [com.sun.xml.ws](http://com.sun.xml.ws).client.BindingProviderProperties" was removed.  
    Note-1: It was decided that projects lib-kobil-ast and secovid-portaldemo (which use the class PortalLibConfig) are no more supported. Nevertheless we could not remove PortalLibConfig because it is called by CU from several positions !!  
    Note-2: We should implement CONSTANTS for these replacements.
2.  All occurrences of log4 version 1 shall be replaced with calls to log4j version 2.
3.  kernel-logic:
    1.  Files and folders in folder src\\META-INF were moved into new folder src\\META-INF\\kernel. Note: their content has to be adjusted, too
4.  Problems
    1.  java: Ausdruck ist als Annotationswert nicht zulässig  –  \\com\\kobil\\ssms\\kernel\\logic\\entity\\KernelTenantBase.java:13  
        The tenantFilter is implemented in a special way. For the time being we comment it out, if we cannot solve it in short time.
        
5.  iaik-jce.jar shall be implemented in highest available version
6.  The classes SsmsPostgreSqlDialect and SsmsSQLServerDialect handle special conversions for database types. They extend classes, which were removed in hibernate-6 (PostgreSQL10Dialect and SQLServer2012Dialect).  
    1.  If not implemented in hibernate-6 we must reimplement (e.g. using new classes like PostgreSQLDialect )
7.  BasicRestClient was simplified, but must be reviewed later:  
    1.  We must check that SSL/plain sockets still work.
8.  The DeletionVeto-Pattern must be reworked. It can be simplified, because modularity was removed.
9.  Jgroups was removed and must be replaced by a new cluster implementation.   
    1.  In SSMS 3 the jgroups package in kernel can be found at com.kobil.ssms.kernel.logic.jgroups.  
        In SSMS 4 the jgroups package in kernel can be found at com.kobil.ssms.kernel.logic.logic.jgroups.
        1.  The following classes still exist in SSMS 4 and must be handled:
            1.  com.kobil.ssms.kernel.logic.logic.jgroups.server.core.KernelNodeLogic -> This logic is used from other places then jgroups (e.g. KERNEL, ASM, CU). Must be handled / refactored separatly.
            2.  com.kobil.ssms.kernel.logic.logic.jgroups.server.core.ModuleManager -> This logic is used from other places then jgroups (e.g. KERNEL, ASM). Must be handled / refactored separatly (SSMS 4 does not have modules).
        2.  The following methods were part of the removed class KernelCommunicationLogic but are used from other places then jgroups (must be handled / refactored separatly):
            1.  getDiagnostics
            2.  getNodeSystemInformations
            3.  getNodes
        3.  The following classes depend on jgroups and modularization (must be handled / refactored separatly):
            1.  com.kobil.ssms.kernel.logic.modules.ModuleControl
            2.  com.kobil.ssms.kernel.logic.modules.KernelModuleControl
        4.  The following jgroups events are triggered in kernel-logic and must be reimplemented:
            1.  DbTextResources.triggerTextResourcesUpdate(DbTextResourceKey dbTextResourceKey) -> Notifies all nodes about an Event.
            2.  ParentSettingsProducer.triggerSettingsUpdate() -> Notifies all nodes except me about an Event.
            3.  RolePermissionLogic.triggerRolePermissionUpdate(Collection<Integer> rolesIds) -> Notifies all management nodes about an Event including myself.
        5.  Are there additional events triggered by kernel-mgt, kernel-svc or other modules?
    2.  Note: All places which are marked with "TODO out POC-JGROUPS" must be refactored.
10.  In SSMS-4 there will be only one beans.xml. We must merge the content from SSMS-3 modules logic, mgt and svc.
11.  Weld must be removed from SSMS-4.
12.  WeldUtils, WeldContextUtils: the casts inserted (javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpSession). Note: when Weld is removed this problem should be solved, too.
13.  We must decide, how we log. Quarkus nutzt intern **JBoss Logging** und leitet automatisch an dein konfiguriertes Backend weiter.
14.  Fix FilterDef in kernel-mgt, kernel-svc and other modules.
15.  Remove classes in package org.example (and related dependencies; e.g. resources).
16.  When SSMS-4 runs properly, enable TLSv1.3
17.  Methods marked with annotation @Transactional must not be private.


=====================================

QuarkusTestsWithMultipleDatabases.md contains a description how existing IT tests (Arquillian tests) can be migrated to Quarkus.
Note: Each IT test must run against all supported databases (MSSQL, MYSQL, ORACLE and POSTGRESQL).


QuarkusTestsWithMultipleDatabases:

### Kurzfassung
- Ja, es gibt eine elegante, wiederverwendbare Lösung in Quarkus: Verwende pro Datenbank einen `@TestProfile` (Klasse implementiert `QuarkusTestProfile`) plus optional einen `@QuarkusTestResource` mit Testcontainers, der die jeweilige DB startet und Verbindungsparameter/Schemamanagement als Konfigurations-Overrides zurückgibt.
- Die eigentlichen Testfälle liegen in einer abstrakten Basisklasse (wie früher). Für jede DB gibt es eine kleine konkrete Klasse, die nur das Profil (und ggf. die Testresource) auswählt. So wird derselbe Testcode gegen MySQL, PostgreSQL, Oracle, HSQL/H2, MS SQL ausgeführt.
- Schema-Checks und DB-spezifische Anpassungen platzierst du wahlweise in der Testresource (Lifecycle Hooks), im Profil (Konfigurations-Overrides) oder in einem kleinen Helper, der in `@BeforeEach`/`@BeforeAll` per SQL/JDBC-Metadata verifiziert, dass das Schema korrekt steht.

---

### Optionen im Überblick
- Parameterisierte JUnit-5-Tests direkt mit `@QuarkusTest` sind nicht geeignet, weil Quarkus pro Testklasse einen eigenen App-Kontext erzeugt. Besser: eine Testklasse pro Ziel-DB mit je einem Quarkus-Testprofil.
- Quarkus Dev Services kann DB-Container „automatisch“ starten, wenn keine DataSource konfiguriert ist. Für eine präzise, DB-spezifische Steuerung (URL, Schema-Strategie, Tuning) ist eine explizite Testresource über `QuarkusTestResourceLifecycleManager` robuster.

---

### Empfohlene Architektur
1. Abstrakte Basisklasse mit dem eigentlichen Testcode (z. B. `AbstractUserManagerDbTest`).
2. Je Ziel-DB:
   - Ein `QuarkusTestProfile` mit Konfig-Overrides (z. B. `db-kind`, Benutzer, Passwort, Schema-Strategie).
   - Eine `QuarkusTestResourceLifecycleManager`-Implementierung, die den Testcontainers-DB-Container startet und die JDBC-URL sowie weitere Properties an Quarkus durchreicht.
   - Eine kleine konkrete Testklasse, die nur `@QuarkusTest`, `@TestProfile` und `@QuarkusTestResource` angibt und sonst nichts enthält.
3. Schema-Verifikation: Entweder in der Testresource (direkt nach Container-Start) oder im Test `@BeforeEach` per SQL (z. B. `select 1 from INFORMATION_SCHEMA.TABLES …` bzw. DB-spezifische Metadata-Queries). Alternativ sauber mit Migrations-Tool (Flyway/Liquibase), dann testest du „nur“, dass Migrationen durchlaufen sind.

---

### Beispiel: Code-Skizze

#### 1) Abstrakte Basisklasse (Testlogik einmalig)
```java
package org.example.application;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public abstract class AbstractUserManagerDbTest {

    @Inject
    UserManager userManager;

    @Inject
    EntityManager em;

    @AfterEach
    @Transactional
    void cleanUsers() {
        em.createQuery("delete from KernelUser").executeUpdate();
    }

    // Beispieltest, wird gegen alle DBs ausgeführt
    @Test
    void addUser_roundtrip() throws Exception {
        String uid = userManager.addUser("alice");
        assertNotNull(uid);
        assertTrue(userManager.userExists(uid));
    }
}
```

Hinweis: Dass die Klasse `abstract` ist, verhindert deren direkten Testlauf; nur die konkreten Subklassen laufen.

#### 2) Testprofile pro Datenbank
Ein Profil setzt Quarkus-Konfigurationswerte, z. B. Schema-Strategie und DB-Kind. Die eigentlichen Verbindungswerte kommen von der Testresource (siehe unten).

```java
package org.example.testprofiles;

import io.quarkus.test.junit.QuarkusTestProfile;
import java.util.Map;

public class PostgresProfile implements QuarkusTestProfile {
    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of(
            "quarkus.datasource.db-kind", "postgresql",
            "quarkus.hibernate-orm.schema-management.strategy", "drop-and-create",
            "quarkus.hibernate-orm.packages", "org.example.entities"
        );
    }

    @Override
    public String getConfigProfile() {
        // Optional, falls du ein benanntes Profil wie %postgres in application.yml nutzen willst
        return null;
    }
}
```

Analog erstellst du `MySqlProfile`, `OracleProfile`, `MssqlProfile`, `H2Profile`/`HsqlProfile` und passt nur `db-kind` an (und evtl. weitere Hibernate-Settings, falls nötig):
- `mysql`, `postgresql`, `mssql`, `oracle`, `h2`/`hsqldb`.

#### 3) Testresource mit Testcontainers (je DB)
Die Resource startet den Container und liefert die verbindliche JDBC-URL sowie Credentials als Quarkus-Konfiguration zurück.

```java
package org.example.testresources;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.PostgreSQLContainer;
import java.util.HashMap;
import java.util.Map;

public class PostgresResource implements QuarkusTestResourceLifecycleManager {
    private PostgreSQLContainer<?> db;

    @Override
    public Map<String, String> start() {
        db = new PostgreSQLContainer<>("postgres:16-alpine")
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test");
        db.start();
        Map<String, String> props = new HashMap<>();
        props.put("quarkus.datasource.jdbc.url", db.getJdbcUrl());
        props.put("quarkus.datasource.username", db.getUsername());
        props.put("quarkus.datasource.password", db.getPassword());
        // Optional: Tuning oder Dialekt-Override, falls nötig
        return props;
    }

    @Override
    public void stop() {
        if (db != null) db.stop();
    }
}
```

MySQL/MariaDB, MSSQL und Oracle sind ähnlich:
- MySQL: `MySQLContainer<>("mysql:8.4")`
- MSSQL: `MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")`
- Oracle: `OracleContainer` (Testcontainers Modul) oder Community-Image `gvenzl/oracle-xe` via `GenericContainer` (Lizenz beachten).
- H2/HSQL können ohne Container laufen; setze einfach eine passende `jdbc.url` (z. B. `jdbc:h2:mem:...`) in der Resource oder nutze direkt `application.yml`.

Jede Resource kann zudem DB-spezifische Schema-Checks/Init-SQL ausführen: Du kannst innerhalb von `start()` per JDBC an die DB gehen und CREATE/GRANT oder Prüfungen machen und danach die Properties zurückgeben.

#### 4) Konkrete Testklassen (eine pro DB)
```java
package org.example.application;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.TestProfile;
import org.example.testprofiles.PostgresProfile;
import org.example.testresources.PostgresResource;

@TestProfile(PostgresProfile.class)
@QuarkusTestResource(PostgresResource.class)
public class UserManagerPostgresTest extends AbstractUserManagerDbTest {
    // keine weiteren Methoden nötig
}
```

Für MySQL, MSSQL, Oracle, H2/HSQ L erstellst du analoge Klassen:

```java
@TestProfile(MySqlProfile.class)
@QuarkusTestResource(MySqlResource.class)
public class UserManagerMySqlTest extends AbstractUserManagerDbTest {}

@TestProfile(MssqlProfile.class)
@QuarkusTestResource(MssqlResource.class)
public class UserManagerMssqlTest extends AbstractUserManagerDbTest {}

@TestProfile(OracleProfile.class)
@QuarkusTestResource(OracleResource.class)
public class UserManagerOracleTest extends AbstractUserManagerDbTest {}

@TestProfile(H2Profile.class)
// H2 kann auch ohne Resource laufen, wenn in application.yml konfiguriert
public class UserManagerH2Test extends AbstractUserManagerDbTest {}
```

#### 5) Optional: Schema-Verifikation pro DB (im Test)
```java
package org.example.test;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.assertTrue;

public interface SchemaVerifier {
    void verify(EntityManager em) throws Exception;
}

// Beispiel für eine einfache Tabellenprüfung
public class GenericSchemaVerifier implements SchemaVerifier {
    @Override
    public void verify(EntityManager em) {
        // Portabel: versuche eine einfache Select-Query auf die Entity-Tabelle
        Long count = em.createQuery("select count(k) from KernelUser k", Long.class).getSingleResult();
        assertTrue(count >= 0);
    }
}

// Nutzung in der Basisklasse
// @BeforeEach in AbstractUserManagerDbTest
// new GenericSchemaVerifier().verify(em);
```

Wenn du Flyway/Liquibase nutzt, kannst du stattdessen auf „Migration wurde ausgeführt“ prüfen (z. B. `flyway_schema_history` existiert) – das ist in Multi-DB-Setups oft die robusteste Variante.

---

### Maven-Dependencies (Testcontainers & JDBC Treiber)
Füge in `pom.xml` (Test-Scope) für die gewünschten DBs hinzu:
```xml
<!-- Testcontainers BOM (optional, wenn nicht schon via Quarkus BOM abgedeckt) -->
<dependency>
  <groupId>org.testcontainers</groupId>
  <artifactId>testcontainers</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>org.testcontainers</groupId>
  <artifactId>junit-jupiter</artifactId>
  <scope>test</scope>
</dependency>

<!-- Pro DB der passende Container (und ggf. JDBC Treiber) -->
<dependency>
  <groupId>org.testcontainers</groupId>
  <artifactId>postgresql</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <scope>test</scope>
</dependency>

<dependency>
  <groupId>org.testcontainers</groupId>
  <artifactId>mysql</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>test</scope>
</dependency>

<dependency>
  <groupId>org.testcontainers</groupId>
  <artifactId>mssqlserver</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>com.microsoft.sqlserver</groupId>
  <artifactId>mssql-jdbc</artifactId>
  <scope>test</scope>
</dependency>

<!-- Oracle: beachte Lizenzthemen, oft GenericContainer mit gvenzl/oracle-xe -->
<dependency>
  <groupId>com.oracle.database.jdbc</groupId>
  <artifactId>ojdbc11</artifactId>
  <scope>test</scope>
</dependency>
```
Hinweis: Für H2/HSQL brauchst du i. d. R. keine Container; `quarkus-jdbc-h2` ist bereits vorhanden. Für HSQL füge `org.hsqldb:hsqldb` im Test-Scope hinzu und setze `db-kind=hsqldb`.

---

### Ausführung
- Alle DB-Varianten: `mvn -DskipITs=false test` (Achtung: diese Strategie erzeugt mehrere Testklassen, die Container starten. Du kannst parallelen Testlauf in Surefire besser deaktivieren oder Container-Reuse aktivieren.)
- Selektiv (nur Postgres): `mvn -Dtest=UserManagerPostgresTest test`

Für Testcontainers Reuse: setze `testcontainers.reuse.enable=true` in `~/.testcontainers.properties` und `.withReuse(true)` an den Containern für schnellere Wiederholungen.

---

### Warum diese Lösung gut skaliert
- Der Testcode bleibt einmalig in der Basisklasse – wie in deinem früheren Arquillian-Setup.
- Pro DB steuerst du Isolationsgrad, Start/Stop und Konfiguration sauber über Profile + Testresource.
- Schema-spezifische Unterschiede (Identifier-Quoting, Charset/Collation, Sequence/Identity) lassen sich entweder per Hibernate-Konfig (z. B. `hibernate.id.new_generator_mappings`, Dialekt) oder – nachhaltiger – via Flyway/Liquibase migrations-spezifisch handhaben.

---

### Alternativen / Varianten
- Nur Profile ohne Testcontainers: wenn deine CI/Dev-Umgebung bereits laufende DBs bietet, gib in `getConfigOverrides()` die feste `jdbc.url`/Credentials an.
- Dev Services: Lasse Quarkus die Container starten, indem du absichtlich keine Datasource-URL setzt. Für mehrere DB-Varianten brauchst du dennoch getrennte Klassen/Profiles.
- Multi-Module-Ansatz: Wenn die Laufzeiten zu hoch werden, können DB-Varianten in separate Maven-Module mit eigenen Profilen ausgelagert werden.

---

### Bonus: Schema per Flyway/Liquibase
Für echte Cross-DB-Kompatibilität rate ich zu Flyway/Liquibase:
- Vorteil: deterministische Migrationen pro DB (Vendor-spezifische Skripte via Location/Placeholders).
- In Tests prüfst du nur noch, dass die Migration erfolgreich war und führst deine Business-Tests aus.

---

### Fazit
- Mit `QuarkusTestProfile` + `QuarkusTestResourceLifecycleManager` erreichst du denselben Komfort wie früher mit Arquillian – nur moderner und näher am Quarkus-Ökosystem.
- Der identische Testcode läuft unverändert gegen mehrere Datenbanken; DB-spezifische Konfigurationen, Start/Stop und Schema-Checks sind klar gekapselt.

Wenn du möchtest, erstelle ich dir im Projekt einen `docs/Mehrdatenbank-Tests-mit-Quarkus.md` Leitfaden und die Beispielklassen als Vorlage (Profile, Resources, abstrakter Test, konkrete Testklassen).
