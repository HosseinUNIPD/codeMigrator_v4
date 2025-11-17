# Release Notes SSMS 3.7.230116

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.230116 |
| Release date | 16.01.2023 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.221104. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.221104](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=116758342)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.11** | sha256:f991688c02d0af3264f08a9e5f9d9c94201c02e147ea5cd6756b8041b44bcc71 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.11** | sha256:47c8aef6e14df2a80e11129ad9609b29cfe8628112451a9107fa449a7900ea3d | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.11** | sha256:98525d20e349f185a91408f09dccaf79543ef5c0ecabe388cc4a848339f82840 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.29** | sha256:458f7dac973c0357da16dfb7d9e37b3aaa222f1cb64d6b676f7dd7c814745e89 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.7** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.8** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | 3.7.3 |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.8** | 3.7.8 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.3** | 3.7.3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.6** | 3.7.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | 3.7.1 | 3.7.1 |     |
| secovid | 3.7.2 | 3.7.2 |     |
| som | 3.7.1 | 3.7.1 |     |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 7.9 - 64 Bit<br>*   Redhat Enterprise Linux 8.7 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2016 - 64 Bit |

## Relational Database Management System

|     |     |
| --- | --- |
| Oracle | *   Oracle 19c - compatibility mode 19.0.0  <br>*   Oracle 12c Release 2 - compatibility mode 12.2.0 |
| MySQL | *   MySQL 5.7<br>*   MySQL 8.0 |
| MS SQL Server | *   Microsoft SQL-Server 2016<br>*   Microsoft SQL-Server 2019 |
| PostgreSQL | *   postgreSQL 13 |

# Pre-update steps

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.230116%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.230116%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2364](https://documentation.kobil.com/jira/browse/MUL-2364?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2364?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 371).  <br>The installer delivers a new Tomcat (version 9.0.74) for CU and SSMS. |
| [MUL-2363](https://documentation.kobil.com/jira/browse/MUL-2363?src=confmacro) | [SSMS 3.7: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2363?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |
| [MUL-2362](https://documentation.kobil.com/jira/browse/MUL-2362?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2362?src=confmacro) | Upgrade ORACLE database driver to version 19.18.0.0.  <br>SSMS still supports MSSQL database driver version 10.2.3.jre8 (no newer minor / hotfix version available).  <br>Upgrade MYSQL database driver to version 8.0.33.  <br>Upgrade PostgreSQL database driver to version 42.6.0. |
| [MUL-2359](https://documentation.kobil.com/jira/browse/MUL-2359?src=confmacro) | [German Tenant Filter Description Inadequate](https://documentation.kobil.com/jira/browse/MUL-2359?src=confmacro) | The german tenant-filter description for the simple search was improved at view Administration -> Tenants. |
| [MUL-2357](https://documentation.kobil.com/jira/browse/MUL-2357?src=confmacro) | [German Audit Filter Description Inadequate](https://documentation.kobil.com/jira/browse/MUL-2357?src=confmacro) | The german audit-filter description for "Objekt->Administration - Mieterin", at Administration->Audit->Advanced search, was improved. The new description is "Objekt->Administration - Mandant". |
| [MUL-2356](https://documentation.kobil.com/jira/browse/MUL-2356?src=confmacro) | [Users cannot be removed because of an unusable DB-Index](https://documentation.kobil.com/jira/browse/MUL-2356?src=confmacro) | ORACLE only.<br><br>During database migration from SSMS-2 to SSMS-3 the index PK\_ASM\_VERSION\_VID for column 'VERSIONID' of table 'ASM\_VERSION' gets unusable. As a result users cannot be removed via SOAP and GUI.<br><br>WORKAROUND:<br><br>Rebuild the index with the following statement:<br><br>```<br>ALTER INDEX PK_ASM_VERSION_VID rebuild online;<br><br>```<br><br>Be aware that KOBIL expects that the ORACLE feature 'Online index rebuild' is available at customer.  <br>Be aware that KOBIL expects that all database tables in the SSMS database schema are not compressed. |
| [MUL-2355](https://documentation.kobil.com/jira/browse/MUL-2355?src=confmacro) | [Migration from 2.12.10 fails on MySQL](https://documentation.kobil.com/jira/browse/MUL-2355?src=confmacro) | **MySQL only!**  <br>Database migration from SSMS 2 to SSMS 3.7 will fail if the following indices don't exist with exactly the expected index name:  <br>Table **secovid\_reporting**<br><br>*   Index with name **timeStamp** for column timeStamp<br>*   Index with name **ks\_uid** for column ks\_uid<br><br>**WORKAROUND:**  <br>Ensure that both indices have the expected name before starting the database migration. If required rename the indices with the following SQL statement:<br><br>```<br>ALTER TABLE `secovid_reporting` RENAME INDEX `<UNEXPECTED_NAME>` TO `timeStamp`;<br>ALTER TABLE `secovid_reporting` RENAME INDEX `<UNEXPECTED_NAME>` TO `ks_uid`;<br><br>``` |
| [MUL-2340](https://documentation.kobil.com/jira/browse/MUL-2340?src=confmacro) | [Field SsmsDbMigration.isJDBCUrlDirect is set too late](https://documentation.kobil.com/jira/browse/MUL-2340?src=confmacro) | In certain cases the wrong IP-address of the database could be displayed to the user. This is fixed now. |
| [MUL-2335](https://documentation.kobil.com/jira/browse/MUL-2335?src=confmacro) | [DbMigration must not ask for tenant name, when migration starts with a SSMS-3](https://documentation.kobil.com/jira/browse/MUL-2335?src=confmacro) | The DbMigration tool asks the user for a tenant name only for migrations from SSMS-2 to SSMS-3. |
| [MUL-2332](https://documentation.kobil.com/jira/browse/MUL-2332?src=confmacro) | [Possibility to disable AsmAnonymousUserCleanerTask](https://documentation.kobil.com/jira/browse/MUL-2332?src=confmacro) | ASM-AdvancedSettings–startHourForAnonymousUserCleanerJob can now be set to "-1" to prevent execution of AsmAnonymousUserCleanerTask.<br><br>1.  When SSMS starts and "-1" is configured, the task AsmAnonymousUserCleanerTask will not be started.<br>2.  When SSMS is running (then the task is scheduled) and ASM-AdvancedSettings–startHourForAnonymousUserCleanerJob gets changed to "-1", the task will be destroyed.<br>3.  When startHourForAnonymousUserCleanerJob is set to an integer between 0 and 23, the job will be started at this hour of day. |
| [MUL-2330](https://documentation.kobil.com/jira/browse/MUL-2330?src=confmacro) | [DbMigration does not grant permissions to table 'kernel\_tenants'](https://documentation.kobil.com/jira/browse/MUL-2330?src=confmacro) | When a migration was done from SSMS-2 to installer-based SSMS-3 no permissions were granted to table 'kernel\_tenants' for the MGT-user and SVC-user (if these both were not used, the missing permissions were not required).  <br>This results into an unusable CU. In this case CU showed only the menue bar but no content. |
| [MUL-2328](https://documentation.kobil.com/jira/browse/MUL-2328?src=confmacro) | [Improve logging of the most important SOAP methods](https://documentation.kobil.com/jira/browse/MUL-2328?src=confmacro) | The logging of the most important SOAP methods for KERNEL and ASM was improved. Unnecessary stack traces were removed. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2307](https://documentation.kobil.com/jira/browse/MUL-2307?src=confmacro) | [When migrating from SSMS 2 to SSMS 3, the data must be migrated to the MASTER](https://documentation.kobil.com/jira/browse/MUL-2307?src=confmacro) | The texts, which are displayed to user during a db migration, were improved. The value for the tenant name is more strictly validated, the conditions for this value are displayed to the user. |
| [MUL-2306](https://documentation.kobil.com/jira/browse/MUL-2306?src=confmacro) | [Creation of Usage Report failed](https://documentation.kobil.com/jira/browse/MUL-2306?src=confmacro) | In certain cases the creation of the Usage Report doesn't work, because the according database queries take more time then the session timeout of the 'Usage Report Dialog'. This issue is fixed by removing the following numbers from the Usage Report:<br><br>*   Amount of active desktop users<br>*   Amount of active mobile users<br>*   Amount of active desktop and mobile users<br>*   Amount of active hardware users<br><br>If these numbers are required for billing the according database queries must be manually executed by customer. Ask KOBIL support for detailed information.  |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2286](https://documentation.kobil.com/jira/browse/MUL-2286?src=confmacro) | [Wrong javadoc and inconsistencies between javadoc and API-annotations in KernelUserRestServices and KernelListRestServices](https://documentation.kobil.com/jira/browse/MUL-2286?src=confmacro) | The javadoc and API-annotations for the classes KernelUserRestServices and KernelListRestServices were improved. |
| [MUL-2281](https://documentation.kobil.com/jira/browse/MUL-2281?src=confmacro) | [Wrong input field descriptor "Name des Hauptmieters" in CU](https://documentation.kobil.com/jira/browse/MUL-2281?src=confmacro) | In the CU-popup "Superadmin-Zertifikat erstellen" the input field name "Name des Hauptmieters" was changed to "Name des Hauptmandanten".  <br>Only for German localization. |
| [MUL-2251](https://documentation.kobil.com/jira/browse/MUL-2251?src=confmacro) | [Licence time zone issues](https://documentation.kobil.com/jira/browse/MUL-2251?src=confmacro) | Licence files for SSMS contain expiration timestamps in UTC timezone. When SSMS shows these timestamps, not the time zone configured in 'Server Time Zone' in Administration-Advanced Settings  is used, but the operating system's time zone. Additionally, the operating system's time zone is used, when verifying expiration. I.e., depending on difference between operating system's time zone and UTC, licences may expire few hours later or earlier than they should. These issues are fixed.  <br>KOBIL recommends to update licences early enough to avoid this. |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2199](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | [SSMS does not correctly set memory limits under kubernetes or openshift, if cgroups v2 of the underlying linux OS is used.](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | **OpenJRE runtime older than jdk8u372-b07 ignores Kubernetes resource limits for memory, when run on a container environment that uses cgroups v2. This can lead to much more heap memory being acquired than is actually available to the container. KOBIL recommends to not use cgroups v2 with SSMS versions prior to SSMS-3.7.230510 in dockerized deployments.**<br><br>Cgroups allows to control resource limits of processes under linux. This is used by kubernetes or openshift to enforce container resource limits (like CPU and memory). Cgroups v2 is the next version of cgroups, and is already default for many Linux distributions. <br><br>Depending on the concrete kubernetes or openshift version and the properties of the underlying OS, cgroups v2 can be used. Please refer to the product documentation of your container system for further details, like<br><br>*   [openshift](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)  <br>    ([https://access.redhat.com/documentation/en-us/red\_hat\_enterprise\_linux/8/html/managing\_monitoring\_and\_updating\_the\_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications\_managing-monitoring-and-updating-the-kernel)](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)) <br>*   [kubernetes](https://kubernetes.io/docs/concepts/architecture/cgroups/)  <br>    ([https://kubernetes.io/docs/concepts/architecture/cgroups/](https://kubernetes.io/docs/concepts/architecture/cgroups/))<br><br>Because Java Runtime Environment (JRE) has own memory management, it needs to know about resource limits for memory, especially when following the best practice to define JRE heap sizes as a percentage of available memory. See [https://bugs.openjdk.org/browse/JDK-8230305](https://bugs.openjdk.org/browse/JDK-8230305) for a detailed issue description. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[25 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+++++++++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2206](https://documentation.kobil.com/jira/browse/MUL-2206?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2206?src=confmacro) | Upgrade ORACLE database driver to version 19.16.0.0.  <br>Upgrade MSSQL database driver to version 10.2.1.jre8.  <br>Upgrade MYSQL database driver to version 8.0.30. |
| [MUL-2245](https://documentation.kobil.com/jira/browse/MUL-2245?src=confmacro) | [IAM-login results in 2 audit entries](https://documentation.kobil.com/jira/browse/MUL-2245?src=confmacro) | In case of a successful IAM-based login SSMS has falsely written an audit entry that login failed in addition to the success audit entry. The wrong audit entry is not written anymore. |
| [MUL-2249](https://documentation.kobil.com/jira/browse/MUL-2249?src=confmacro) | [Audit events of failed SSMS-GUI logins are sometimes logged not on actual tenant but on master tenant](https://documentation.kobil.com/jira/browse/MUL-2249?src=confmacro) | SSMS logs audit events of failed logins to master tenant, when the actual tenant cannot be determined (e.g., when provided tenantId cannot be processed). In some edge cases, this was done although the actual tenant has been correctly detected. |
| [MUL-2252](https://documentation.kobil.com/jira/browse/MUL-2252?src=confmacro) | [Audit events of SSMS-GUI logins sometimes lack details](https://documentation.kobil.com/jira/browse/MUL-2252?src=confmacro) | When tenant cannot be determined, audit entries are logged on master tenant. In this case, sometimes the actual details are missing. |
| [MUL-2254](https://documentation.kobil.com/jira/browse/MUL-2254?src=confmacro) | [Duplicate audits on failed logins with operator name and password](https://documentation.kobil.com/jira/browse/MUL-2254?src=confmacro) | The audit event for failed operator login with username and password failed was sometimes logged twice. |
| [MUL-2257](https://documentation.kobil.com/jira/browse/MUL-2257?src=confmacro) | [Calls to \_readiness and \_liveness endpoints must bypass authentication](https://documentation.kobil.com/jira/browse/MUL-2257?src=confmacro) | SSMS wrongly required an authentication, when the endpoints '\_readiness' and '\_liveness' were called. This authentication is no more required by SSMS. |
| [MUL-2259](https://documentation.kobil.com/jira/browse/MUL-2259?src=confmacro) | [Wrong text in audit for GUI-login](https://documentation.kobil.com/jira/browse/MUL-2259?src=confmacro) | When an administrator authenticated with username and password, the audit message would contain the wrong text "with http-basic-auth". This text has been replaced with "with username/password". |
| [MUL-2263](https://documentation.kobil.com/jira/browse/MUL-2263?src=confmacro) | [Often "<not set>" is written into (IAM)audits](https://documentation.kobil.com/jira/browse/MUL-2263?src=confmacro) | In certain cases audit entries were logged without subjectId and operatorName although concrete values were available. |
| [MUL-2264](https://documentation.kobil.com/jira/browse/MUL-2264?src=confmacro) | [Source IP-address is not written to audit in case of unknown tenantId](https://documentation.kobil.com/jira/browse/MUL-2264?src=confmacro) | SSMS protocols source IP address to audit for each login. This did not happen when provided tenantId was unknown. |
| [MUL-2269](https://documentation.kobil.com/jira/browse/MUL-2269?src=confmacro) | [NodeId is unexpectedly NULL in database](https://documentation.kobil.com/jira/browse/MUL-2269?src=confmacro) | When an SSMS node was removed from cluster, status information of AST-devices that were active on the removed node was not correctly cleaned up. This could lead to NullPointerExceptions in functions that depend on active state like sending a TMS message to such an AST-Client. |
| [MUL-2275](https://documentation.kobil.com/jira/browse/MUL-2275?src=confmacro) | [Update Tomcat to 9.0.70](https://documentation.kobil.com/jira/browse/MUL-2275?src=confmacro) | Update Tomcat to 9.0.70 |

[11 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.230116%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++++++++++++++++&src=confmacro)