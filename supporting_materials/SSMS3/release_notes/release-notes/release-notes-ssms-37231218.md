# Release Notes SSMS 3.7.231218

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.231218 |
| Release date | 18.12.2023 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.230831. Please refer to Release notes section for what has been changed.

# Database Migration

SSMS 3.7.231218 doesn't require a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.7.230831 to SSMS 3.7.231218 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.230831](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=150018725)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.16** | sha256:e02a37ee503ed3e2ec39775b040bd82611a87c0f093211f00d821e8e3dd61f09 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.16** | sha256:2e6701961d67c38dff7b0965f60072326904d54f04b336e9933eee24ef82eb94 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.15** | sha256:cb2ba5a3b596853c43a7f0d6a658c167236c0ad33e778a35974374c242dbaf1c | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.34** | sha256:becdcd233f06340b182278ad7c68eb6cd73e6763fb842693091122659e352217 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.11** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.12** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.7.8** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.13** | 3.7.13 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.6** | 3.7.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.10** | 3.7.10 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.7.3** | 3.7.3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.7.4** | 3.7.4 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.7.3** | 3.7.3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 7.9 - 64 Bit<br>*   Redhat Enterprise Linux 8.8 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2022 - 64 Bit |

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u391 (Installer)<br>*   Open JRE8u392-b08 (Images) |
| Tomcat | *   Tomcat 9.0.83 |

## Relational Database Management System

|     |     |
| --- | --- |
| Oracle | *   Oracle 12c Release 2 - compatibility mode 12.2.0<br>*   Oracle 19c - compatibility mode 19.0.0 |
| MySQL | *   MySQL 5.7<br>*   MySQL 8.0 |
| MS SQL Server | *   Microsoft SQL-Server 2019<br>*   Microsoft SQL-Server 2022 |
| PostgreSQL | *   PostgreSQL 13 |

# Pre-update steps

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.231218%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.231218%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2553](https://documentation.kobil.com/jira/browse/MUL-2553?src=confmacro) | ["Node Deploy" button appears after deployment](https://documentation.kobil.com/jira/browse/MUL-2553?src=confmacro) | When AJP is enabled CU will always prompt for a redeployment whenever the 'Connections View' was accessed.  <br>This issue is fixed. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2177](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | [Tomcat configuration is not overwritten during SSMS update](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | The Tomcat configuration files for CU and SSMS are not overwritten during SSMS update. Since SSMS 3.7.8 the SSMS installer delivers the latest version of these files as templates. The template files for CU can be found at '<SSMS\_INSTALL>/templates/tomcat/configutil', the template files for SSMS can be found at '<SSMS\_INSTALL>/templates/tomcat/ssms'. These files will always be overwritten with newest template file versions during an update of SSMS. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[9 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.8.231124%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.8.231124%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1972](https://documentation.kobil.com/jira/browse/MUL-1972?src=confmacro) | [ASM Portaldemo Exception](https://documentation.kobil.com/jira/browse/MUL-1972?src=confmacro) | The following actions of ASM Portaldemo failed with an exception until inclusive version ssms-3.7.230831:<br><br>*   New Registration<br>*   Forgot PIN<br>*   Forgot Registration Number<br><br>Be aware that ASM Portaldemo is just a demo application, has no productive usage and is not maintained by KOBIL. |
| [MUL-2475](https://documentation.kobil.com/jira/browse/MUL-2475?src=confmacro) | [SsmsDbMigration must support PostgreSql](https://documentation.kobil.com/jira/browse/MUL-2475?src=confmacro) | The database migration tool was extended to support migrations of database type PostgreSql. |
| [MUL-2483](https://documentation.kobil.com/jira/browse/MUL-2483?src=confmacro) | [Removal of APP REGISTRATION USER fails on MS-SQL](https://documentation.kobil.com/jira/browse/MUL-2483?src=confmacro) | MSSQL only!  <br>After certain database migrations it may happen that the removal of an APP REGISTRATION USER fails.<br><br>WORKAROUND:  <br>Remove incorrect constraint<br><br>```<br>ALTER TABLE [asm_version] DROP CONSTRAINT FK_ASM_VERSION_RAUID;<br><br>```<br><br>Create correct constraint<br><br>```<br>ALTER TABLE [asm_version] ADD CONSTRAINT FK_ASM_VERSION_RAUID FOREIGN KEY ( registerappuid ) REFERENCES kernel_user ( ks_uid ) ON DELETE SET NULL;<br>```<br><br>NOTE: It is not required to shutdown SSMS for these adjustments. |
| [MUL-2486](https://documentation.kobil.com/jira/browse/MUL-2486?src=confmacro) | ["Deactivate Tenant" button information messages do not shown](https://documentation.kobil.com/jira/browse/MUL-2486?src=confmacro) | Before versions SSMS-3.7.231201 and SSMS-3.8.231124 error messages at view Administration–>Tenants->Deactivate Tenant Button were not displayed:<br><br>*   error message when deactivating tenants without selecting any tenant.<br>*   error message when deactivating an already deactivated tenant.<br>*   error message when deactivating the master tenant. |
| [MUL-2493](https://documentation.kobil.com/jira/browse/MUL-2493?src=confmacro) | [Missing permission descriptions](https://documentation.kobil.com/jira/browse/MUL-2493?src=confmacro) | The descriptions for the KERNEL permissions SSMS\_TENANT\_DELETE\_VIEW and SSMS\_TENANT\_DELETE\_MANAGE were added.<br><br>Please note that these permissions only apply to sub tenants and not to the MASTER tenant. |
| [MUL-2494](https://documentation.kobil.com/jira/browse/MUL-2494?src=confmacro) | [SOM Portaldemo cannot connect to SSMS due to missing authentication functionality](https://documentation.kobil.com/jira/browse/MUL-2494?src=confmacro) | Since SSMS-3 an authentication for the SVC SOAP interface is mandatory. SOM Portaldemo was not able to connect to SSMS SVC SOAP interface until inclusive version ssms-3.7.230831 because there was no functionality to provide the authentication credentials.<br><br>Be aware that SOM Portaldemo is just a demo application, has no productive usage and is not maintained by KOBIL. |
| [MUL-2498](https://documentation.kobil.com/jira/browse/MUL-2498?src=confmacro) | [Misformatted error message while trying to unassign certificate](https://documentation.kobil.com/jira/browse/MUL-2498?src=confmacro) | Misformatted error message while trying to unassign a certificate (Signature Verification->User Certificates->Unassign Certificate) which cannot be unassigned, because a related ASM device was found. |
| [MUL-2499](https://documentation.kobil.com/jira/browse/MUL-2499?src=confmacro) | [Changing "Additional System Properties" does not prompt for Redeployment](https://documentation.kobil.com/jira/browse/MUL-2499?src=confmacro) | After changes to "Additional System Properties" (in Connections view of CU) the user must be informed, that a redeployment is required. This was not the case before SSMS versions 3.7.231201 and 3.8.231124. |
| [MUL-2502](https://documentation.kobil.com/jira/browse/MUL-2502?src=confmacro) | [Update of retry counters failed with error message "Failed to activate context"](https://documentation.kobil.com/jira/browse/MUL-2502?src=confmacro) | Only ORACLE !<br><br>During SSMS startup retry counters for users/devices are updated in database. In case of Oracle and when the used adminUserName differs from the optional svcUserName the processed query was wrong and therefore failed. |
| [MUL-2506](https://documentation.kobil.com/jira/browse/MUL-2506?src=confmacro) | [Offline retry counter not correctly set to max value](https://documentation.kobil.com/jira/browse/MUL-2506?src=confmacro) | During SSMS startup retry counters for offline functionality are updated in database. The regarding queries for MsSql, Oracle and PostgreSql were wrong and didn't update the offline retry counter correctly. |
| [MUL-2520](https://documentation.kobil.com/jira/browse/MUL-2520?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2520?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 391).  <br>The installer delivers a new Tomcat (version 9.0.83) for CU and SSMS. |
| [MUL-2521](https://documentation.kobil.com/jira/browse/MUL-2521?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2521?src=confmacro) | MSSQL database driver was updated to version 12.4.2.jre8.  <br>MYSQL database driver remains on version 8.0.33 (no newer minor / hotfix version available).  <br>ORACLE database driver was updated to version 19.21.0.0.  <br>PostgreSQL database driver remains on version 42.6.0 (no newer minor / hotfix version available). |
| [MUL-2522](https://documentation.kobil.com/jira/browse/MUL-2522?src=confmacro) | [SSMS 3.7: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2522?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |
| [MUL-2538](https://documentation.kobil.com/jira/browse/MUL-2538?src=confmacro) | [Memory Leak in SSMS](https://documentation.kobil.com/jira/browse/MUL-2538?src=confmacro) | An error in the SSMS database caching could lead to a significantly increased memory consumption. It could happen that the SSMS permanently cached DB elements incorrectly. Depending on the number of users/devices and the available memory, memory overload could occur.<br><br>Be aware that the names of the ehcache configuration files were changed from ehcache-MGT.xml / ehcache-SVC.xml to ehcache3-MGT.xml / ehcache3-SVC.xml.<br><br>Installer based installation:  <br>The new configuration files will be automatically used for new installation as well as for an update.<br><br>Kubernates based installation:  <br>In case the ehcache was configured via ConfigMap the ConfigMap must be adjusted. Ask KOBIL support for detailed information.<br><br>NOTE: Customer specific configurations must be manually merged to the ehcache configuration. Ask KOBIL support for detailed information. |
| [MUL-2539](https://documentation.kobil.com/jira/browse/MUL-2539?src=confmacro) | [Log message blows up SSMS-logs](https://documentation.kobil.com/jira/browse/MUL-2539?src=confmacro) | SSMS-logs were flooded with a certain log entry telling that the default tenantId is actual in use. The log level of this entry was changed from INFO to DEBUG to avoid the flooding. |

[15 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.231218%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)