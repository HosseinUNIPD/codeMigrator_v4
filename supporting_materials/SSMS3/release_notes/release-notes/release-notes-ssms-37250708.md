# Release Notes SSMS 3.7.250708

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.250708 |
| Release date | 08.07.2025 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.250430. Please refer to Release notes section for what has been changed.

# Database Migration

SSMS 3.7.250708 doesn't require a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.7.250430 to SSMS 3.7.250708 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.250430](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=209366152)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.24** | sha256:ab68e132956771d9048330d83fa5bc54347f1fe5ca34641d664e220a722db15d | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.24** | sha256:9d3c9d5d3f34735aed91c0154f57fbd699e1a61ac3cad7723df5440944198b13 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.23** | sha256:5f3484436d49a34699b3fc31010edd41e8a97cf89c520796afd103b836704fc6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.44** | sha256:c62d36beb3831ba67427dd48f78ddd0893b047107a99323493825195fd9f3d35 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.19** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.21** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.7.15** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.21** | 3.7.21 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.10** | 3.7.10 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.19** | 3.7.19 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.7.6** | 3.7.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.7.8** | 3.7.8 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.7.6** | 3.7.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 8.10 - 64 Bit<br>*   Redhat Enterprise Linux 9.6 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2022 - 64 Bit |

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u451 (Installer)<br>*   Open JRE8u452-b09 (Images) |
| Tomcat | *   Tomcat 9.0.106 |

## Relational Database Management System

|     |     |
| --- | --- |
| Oracle | *   Oracle 12c Release 2 - compatibility mode 12.2.0<br>*   Oracle 19c - compatibility mode 19.0.0 |
| MySQL | *   MySQL 5.7<br>*   MySQL 8.0 |
| MS SQL Server | *   Microsoft SQL-Server 2019<br>*   Microsoft SQL-Server 2022 |
| PostgreSQL | *   PostgreSQL 13<br>    <br>*   PostgreSQL 16 |

# Pre-update steps

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.250708%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2985](https://documentation.kobil.com/jira/browse/MUL-2985?src=confmacro) | [Improve SOAP-MGT method modifyRole](https://documentation.kobil.com/jira/browse/MUL-2985?src=confmacro) | The KERNEL-SOAP-MGT method modifyRole was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only a KernelManagementWSFault.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only KernelManagementWSFault), they possibly have to adjust their implementation (if the now removed exception was handled). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2989](https://documentation.kobil.com/jira/browse/MUL-2989?src=confmacro) | [Improve SOAP-MGT method getDiagnostic](https://documentation.kobil.com/jira/browse/MUL-2989?src=confmacro) | The KERNEL-SOAP-MGT method getDiagnostic was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only a KernelManagementWSFault.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only KernelManagementWSFault), they possibly have to adjust their implementation (if the now removed exception was handled). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2997](https://documentation.kobil.com/jira/browse/MUL-2997?src=confmacro) | [Improve SOAP-MGT method addRenewCerticicateRequest](https://documentation.kobil.com/jira/browse/MUL-2997?src=confmacro) | The KERNEL-SOAP-MGT method addRenewCerticicateRequest was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only a KernelManagementWSFault.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only KernelManagementWSFault), they possibly have to adjust their implementation (if the now removed exception was handled). When they stay with the old stubs, nothing has to be changed on customer's side. |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.250708%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2670](https://documentation.kobil.com/jira/browse/MUL-2670?src=confmacro) | [IAM logout failed](https://documentation.kobil.com/jira/browse/MUL-2670?src=confmacro) | The IAM logout may fail because SSMS uses the legacy parameter 'redirect\_uri' for IAM logout.<br><br>WORKAROUND: Enable the legacy parameter spi-login-protocol-openid-connect-legacy-logout-redirect-uri at IAM startup. |
| [MUL-2612](https://documentation.kobil.com/jira/browse/MUL-2612?src=confmacro) | [Long response times for database queries after SSMS update](https://documentation.kobil.com/jira/browse/MUL-2612?src=confmacro) | ORACLE only!<br><br>After an SSMS update, that includes a database migration, it may happen that the response times of database queries are much higher then before the update.<br><br>WORKAROUND: Run DB-optimizer to update statistics and execution plans after the database migration and before starting SSMS. |
| [MUL-2593](https://documentation.kobil.com/jira/browse/MUL-2593?src=confmacro) | [Java prevents the creation of SHA1 based PKCS12](https://documentation.kobil.com/jira/browse/MUL-2593?src=confmacro) | Since Java 351 the creation of SHA1 based PKCS12 is prevented by default. The Java shipped with SSMS reverses this change. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2225](https://documentation.kobil.com/jira/browse/MUL-2225?src=confmacro) | [Newly started SSMS-nodes (MGT or SVC) do not properly join the cluster, if some gossiprouter were restarted](https://documentation.kobil.com/jira/browse/MUL-2225?src=confmacro) | Gossip router instances do not get updated, when they restart. They only know those services that join the cluster after they were started. This can lead to cluster partitioning. E.g.,<br><br>*   gossip-router-0 and gossip-router-1 are started<br>*   ssms-mgt-0, ssms-mgt-1, ssms-svc-0, ssms-svc-1 are started and known by both gossip routers<br>*   gossip-router-1 restarts and does not know any other cluster node<br>*   ssms-svc-1 restarts and (for some reason) contacts gossip-router-1. It would then start a fresh cluster not knowing the other nodes.  <br>    In practice, when running three gossip router nodes, problems were only always reproducible, when all three gossip routers were restarted, either all at the same time or one by one. But the same issue also rarely occurred, when only two out of three were restarted. |
| [MUL-2177](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | [Tomcat configuration is not overwritten during SSMS update](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | The Tomcat configuration files for CU and SSMS are not overwritten during SSMS update. Since SSMS 3.7.8 the SSMS installer delivers the latest version of these files as templates. The template files for CU can be found at '<SSMS\_INSTALL>/templates/tomcat/configutil', the template files for SSMS can be found at '<SSMS\_INSTALL>/templates/tomcat/ssms'. These files will always be overwritten with newest template file versions during an update of SSMS. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[12 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.7.240605%22%2C+%22SSMS-3.7.240815%22%2C+%22SSMS-3.7.241101%22%2C+%22SSMS-3.7.250131%22%2C+%22SSMS-3.7.250430%22%2C+%22SSMS-3.7.250708%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.7.240605%22%2C+%22SSMS-3.7.240815%22%2C+%22SSMS-3.7.241101%22%2C+%22SSMS-3.7.250131%22%2C+%22SSMS-3.7.250430%22%2C+%22SSMS-3.7.250708%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2969](https://documentation.kobil.com/jira/browse/MUL-2969?src=confmacro) | [CU must not log password of database user](https://documentation.kobil.com/jira/browse/MUL-2969?src=confmacro) | In Kubernetes environments the password of a database user was written into log file. This unwanted writing has been resolved. |
| [MUL-2982](https://documentation.kobil.com/jira/browse/MUL-2982?src=confmacro) | [Wrong error message when adding a tenant with too short pass phrase](https://documentation.kobil.com/jira/browse/MUL-2982?src=confmacro) | When a tenant shall be added via SOAP and the given pass phrase is 3 or less characters the returned exception had a wrong error message telling that length must be less than 4 characters. The message now says that length must be at least 4 characters. |
| [MUL-3000](https://documentation.kobil.com/jira/browse/MUL-3000?src=confmacro) | [Additional Loggers cannot log in DEBUG level](https://documentation.kobil.com/jira/browse/MUL-3000?src=confmacro) | The 'Additional Loggers' feature was fixed to provide the ability to perform third-party logging in DEBUG or TRACE level. |
| [MUL-3003](https://documentation.kobil.com/jira/browse/MUL-3003?src=confmacro) | [The SOAP-MGT method addRole cannot add permissions to a newly created role](https://documentation.kobil.com/jira/browse/MUL-3003?src=confmacro) | The KERNEL-SOAP-MGT method addRole was not able to add permissions to a newly created role. Now the method works as follows:<br><br>*   If AddRoleParam.permissionsOfRole is not set, the new role does not have any permission.<br>*   If AddRoleParam.permissionsOfRole is set to the name of an existing role, the new role will have the permissions of this role. |
| [MUL-3008](https://documentation.kobil.com/jira/browse/MUL-3008?src=confmacro) | [Update Tomcat](https://documentation.kobil.com/jira/browse/MUL-3008?src=confmacro) | The installer delivers a new Tomcat (version 9.0.106) for CU and SSMS. |
| [MUL-3010](https://documentation.kobil.com/jira/browse/MUL-3010?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-3010?src=confmacro) | MSSQL database driver was updated to version 12.10.1.jre8.  <br>MYSQL database driver remains on version 8.4.0 (no newer minor / hotfix version available).  <br>ORACLE database driver was updated to version 19.27.0.0.  <br>PostgreSQL database driver was updated to version 42.7.7. |
| [MUL-3012](https://documentation.kobil.com/jira/browse/MUL-3012?src=confmacro) | [Fix: CVE-2025-4802, GHSA-h3gc-qfqq-6h8f (CVE-2025-48988), GHSA-hq9p-pm7w-8p54 (CVE-2025-49146)](https://documentation.kobil.com/jira/browse/MUL-3012?src=confmacro) | Fix vulnerabilities:<br><br>*   CVE-2025-4802<br>*   GHSA-h3gc-qfqq-6h8f (CVE-2025-48988)<br>*   GHSA-hq9p-pm7w-8p54 (CVE-2025-49146) |

[7 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.250708%22%29+AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro)