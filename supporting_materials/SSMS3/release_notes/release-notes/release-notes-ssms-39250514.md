# Release Notes SSMS 3.9.250514

  

|     |     |
| --- | --- |
| SSMS Configuration | 3.9.250514 |
| Release date | 14.05.2025 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image |

# Summary

This is a minor version update SSMS 3.9.250514. Please refer to Release notes section for what has been changed.

Please note that SSMS 3.9 is *not* an LTS version.

# Database Migration

SSMS 3.9.250514 doesn't require a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.9.250221 to SSMS 3.9.250514 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configurations: [Release Notes SSMS 3.9.250221](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=209355029)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.9.1** | sha256:58fb158cfbbcf3e823b688165b55d1aeebcc18cb8375a9d64c4117abba327c6e | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.9.1** | sha256:7e50c62e0b74834b082edab162fef756875a8d20ff703015d0e249c7709f4bb0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.9.1** | sha256:a9afc68c0d8357a00342ff52e01ad9fb17043199401d59933a772b709a65dc1d | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.9.1** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.9.1** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.9.1** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.9.1** | 3.9.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.9.0** | 3.9.0 |     |
| asm | **3.9.1** | 3.9.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.9.0** | 3.9.0 |     |
| secovid | **3.9.1** | 3.9.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.9.0** | 3.9.0 |     |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 8.10 - 64 Bit<br>*   Redhat Enterprise Linux 9.5 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2022 - 64 Bit |

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u451 (Installer)<br>*   Open JRE8u452-b09 (Images) |
| Tomcat | *   Tomcat 9.0.104 |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.9.250514%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2897](https://documentation.kobil.com/jira/browse/MUL-2897?src=confmacro) | [Improve SOAP-MGT method addRolePermissions](https://documentation.kobil.com/jira/browse/MUL-2897?src=confmacro) | The KERNEL-SOAP-MGT method addRolePermissions was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only a KernelManagementWSFault.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only KernelManagementWSFault), they possibly have to adjust their implementation (if the now removed exception was handled). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2913](https://documentation.kobil.com/jira/browse/MUL-2913?src=confmacro) | [Improve SecovidManagementWs method userExportAsXml](https://documentation.kobil.com/jira/browse/MUL-2913?src=confmacro) | The SECOVID-SOAP-MGT method userExportAsXml was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only a SecovidManagementWs.ManagementWSFault.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only SecovidManagementWs.ManagementWSFault), they possibly have to adjust their implementation (if the now removed exception was handled). When they stay with the old stubs, nothing has to be changed on customer's side. |

[2 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.9.250514%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-3012](https://documentation.kobil.com/jira/browse/MUL-3012?src=confmacro) | [Fix: CVE-2025-4802, GHSA-h3gc-qfqq-6h8f (CVE-2025-48988), GHSA-hq9p-pm7w-8p54 (CVE-2025-49146)](https://documentation.kobil.com/jira/browse/MUL-3012?src=confmacro) | Fix vulnerabilities:<br><br>*   CVE-2025-4802<br>*   GHSA-h3gc-qfqq-6h8f (CVE-2025-48988)<br>*   GHSA-hq9p-pm7w-8p54 (CVE-2025-49146) |
| [MUL-2670](https://documentation.kobil.com/jira/browse/MUL-2670?src=confmacro) | [IAM logout failed](https://documentation.kobil.com/jira/browse/MUL-2670?src=confmacro) | The IAM logout may fail because SSMS uses the legacy parameter 'redirect\_uri' for IAM logout.<br><br>WORKAROUND: Enable the legacy parameter spi-login-protocol-openid-connect-legacy-logout-redirect-uri at IAM startup. |
| [MUL-2612](https://documentation.kobil.com/jira/browse/MUL-2612?src=confmacro) | [Long response times for database queries after SSMS update](https://documentation.kobil.com/jira/browse/MUL-2612?src=confmacro) | ORACLE only!<br><br>After an SSMS update, that includes a database migration, it may happen that the response times of database queries are much higher then before the update.<br><br>WORKAROUND: Run DB-optimizer to update statistics and execution plans after the database migration and before starting SSMS. |
| [MUL-2593](https://documentation.kobil.com/jira/browse/MUL-2593?src=confmacro) | [Java prevents the creation of SHA1 based PKCS12](https://documentation.kobil.com/jira/browse/MUL-2593?src=confmacro) | Since Java 351 the creation of SHA1 based PKCS12 is prevented by default. The Java shipped with SSMS reverses this change. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2177](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | [Tomcat configuration is not overwritten during SSMS update](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | The Tomcat configuration files for CU and SSMS are not overwritten during SSMS update. Since SSMS 3.7.8 the SSMS installer delivers the latest version of these files as templates. The template files for CU can be found at '<SSMS\_INSTALL>/templates/tomcat/configutil', the template files for SSMS can be found at '<SSMS\_INSTALL>/templates/tomcat/ssms'. These files will always be overwritten with newest template file versions during an update of SSMS. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[12 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%2C+%22SSMS-3.8.250207%22%2C+%22SSMS-3.9.250221%22%2C+%22SSMS-3.9.250514%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%2C+%22SSMS-3.8.250207%22%2C+%22SSMS-3.9.250221%22%2C+%22SSMS-3.9.250514%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2880](https://documentation.kobil.com/jira/browse/MUL-2880?src=confmacro) | [Overrule keystores via secrets](https://documentation.kobil.com/jira/browse/MUL-2880?src=confmacro) | In Kubernetes environments a new mount path (/secrets) holding an optional secret was introduced for ssms-mgt and ssms-svc statefulsets.<br><br>This mount path can be used to overlay default Tomcat keystores (management.jks, services.jks and external\_services.jks) with customer specific keystores. Customer has to:<br><br>*   Manually create a secret that contains customer specific Tomcat keystores.<br>*   Manually create config maps for ssms-mgt and ssms-svc, which overlay the server.xml.template to address the specific keystores.<br><br>Finally the server.xml will point to the customer specific keystores. |
| [MUL-2904](https://documentation.kobil.com/jira/browse/MUL-2904?src=confmacro) | [Improve SecovidManagementWs.assignStpForUser(SecovidSTPParam)](https://documentation.kobil.com/jira/browse/MUL-2904?src=confmacro) | Javadoc and internal code for SECOVID-SOAP-MGT method assignStpForUser was improved. |
| [MUL-2905](https://documentation.kobil.com/jira/browse/MUL-2905?src=confmacro) | [Update logging libraries](https://documentation.kobil.com/jira/browse/MUL-2905?src=confmacro) | Update log4j to latest version.  <br>Update slf4j-api to latest hotfix version. |
| [MUL-2921](https://documentation.kobil.com/jira/browse/MUL-2921?src=confmacro) | [Pagination of Secovid-SOAP-MGT method exportTokens may fail](https://documentation.kobil.com/jira/browse/MUL-2921?src=confmacro) | The pagination functionality of Secovid-SOAP-MGT method exportTokens could fail in certain cases, because the ordering of the results was not correct. |
| [MUL-2922](https://documentation.kobil.com/jira/browse/MUL-2922?src=confmacro) | [Adjust permission for ASM-MGT-SOAP method getPushNotificationConfigurations](https://documentation.kobil.com/jira/browse/MUL-2922?src=confmacro) | The required operator permission for access to ASM-MGT-SOAP method getPushNotificationConfigurations was changed from ASM\_PUSH\_NOTIFICATION\_MANAGE to ASM\_PUSH\_NOTIFICATION\_VIEW. |
| [MUL-2932](https://documentation.kobil.com/jira/browse/MUL-2932?src=confmacro) | [Importing an unknown permission must not be possible](https://documentation.kobil.com/jira/browse/MUL-2932?src=confmacro) | Permissions in SSMS can be assigned / unassign to / from an operator via GUI, see Administration -> Access Management -> Role-Permissions. Additionally permissions can be customized as follows:<br><br>*   KERNEL-MGT-SOAP method importRolePermissions<br>*   Import of role permissions via XML file in GUI (button 'Import' at Administration -> Access Management -> Role-Permissions)<br><br>In case of customizing permissions via SOAP or XML file it was possible to add unknown permissions to SSMS. This issue is fixed.<br><br>NOTE: Unknown permissions have no negative effects. |
| [MUL-2936](https://documentation.kobil.com/jira/browse/MUL-2936?src=confmacro) | [Adjust permission for exporting role permissions](https://documentation.kobil.com/jira/browse/MUL-2936?src=confmacro) | The required operator permission to export role permissions was changed from SSMS\_ROLEPERMISSION\_MANAGE to SSMS\_ROLEPERMISSION\_VIEW. |
| [MUL-2954](https://documentation.kobil.com/jira/browse/MUL-2954?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2954?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 451).  <br>The installer delivers a new Tomcat (version 9.0.104) for CU and SSMS. |
| [MUL-2955](https://documentation.kobil.com/jira/browse/MUL-2955?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2955?src=confmacro) | MSSQL database driver was updated to version 12.10.0.jre8.  <br>MYSQL database driver remains on version 8.4.0 (no newer minor / hotfix version available).  <br>ORACLE database driver was updated to version 19.26.0.0.  <br>PostgreSQL database driver remains on version 42.7.5 (no newer minor / hotfix version available). |
| [MUL-2957](https://documentation.kobil.com/jira/browse/MUL-2957?src=confmacro) | [SSMS 3.9: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2957?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |

[10 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.9.250514%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)