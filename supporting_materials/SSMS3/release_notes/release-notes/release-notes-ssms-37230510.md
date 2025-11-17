# Release Notes SSMS 3.7.230510

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.230510 |
| Release date | 10.05.2023 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.230116](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=116766544)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.13** | sha256:39b8aabdc0de80ae10be67b1233e554c2b3a0f3c1393a1368ac1071d5c765670 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.13** | sha256:562834aa3b3183429483a2cf993ebc87d729ebbce21d721e7b3a9ff99627ae6a | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.13** | sha256:d2e400030e03d397b876e678c70234a19394b663fe9411e1634f7594eaba5241 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.31** | sha256:4b7528c57b03f91a82370020a78f947f680500abceec2bb2ad852cb4b9d598d9 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.9** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.10** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.7.5** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.10** | 3.7.8 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.4** | 3.7.3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.8** | 3.7.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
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

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u371 (Installer)<br>*   Open JRE8u372-b07 (Images) |
| Tomcat | *   Tomcat 9.0.74 |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.230510%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.230510%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2455](https://documentation.kobil.com/jira/browse/MUL-2455?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2455?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 381).  <br>The installer delivers a new Tomcat (version 9.0.80) for CU and SSMS. |
| [MUL-2449](https://documentation.kobil.com/jira/browse/MUL-2449?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2449?src=confmacro) | MSSQL database driver was updated to version 12.4.0.jre8 (major version change; required for compatibility with MSSQL-server 2022).  <br>MYSQL database driver remains on version 8.0.33 (no newer minor / hotfix version available).  <br>ORACLE database driver was updated to version 19.20.0.0 (minor version change).  <br>PostgreSQL database driver remains on version 42.6.0 (no newer minor / hotfix version available). |
| [MUL-2444](https://documentation.kobil.com/jira/browse/MUL-2444?src=confmacro) | [MsSql migration script sets index to wrong column](https://documentation.kobil.com/jira/browse/MUL-2444?src=confmacro) | Ensure that index IX\_ASM\_ACTIVATIONCODE\_TID is set on the correct column 'ks\_tid' for database table 'asm\_activationcode'. |
| [MUL-2443](https://documentation.kobil.com/jira/browse/MUL-2443?src=confmacro) | [MySql install script sets index to wrong column](https://documentation.kobil.com/jira/browse/MUL-2443?src=confmacro) | Ensure that index IX\_ASM\_ACTIVATIONCODE\_TID is set on the correct column 'ks\_tid' for database table 'asm\_activationcode'. |
| [MUL-2406](https://documentation.kobil.com/jira/browse/MUL-2406?src=confmacro) | [Missing index at table ASM\_TOKENSIGNER](https://documentation.kobil.com/jira/browse/MUL-2406?src=confmacro) | Oracle only.  <br>An index for column KS\_CERTID was added in table ASM\_TOKENSIGNER to improve performance. |
| [MUL-2405](https://documentation.kobil.com/jira/browse/MUL-2405?src=confmacro) | [Support migration from SSMS 2.11.0](https://documentation.kobil.com/jira/browse/MUL-2405?src=confmacro) | Now SSMS supports a direct migration from SSMS 2.11.0 to latest SSMS 3.7. |
| [MUL-2387](https://documentation.kobil.com/jira/browse/MUL-2387?src=confmacro) | [App Bundle creation doesn't create an audit entry](https://documentation.kobil.com/jira/browse/MUL-2387?src=confmacro) | Now an audit entry is created if an App Bundle was successfully generated via GUI or SOAP-interface. |
| [MUL-2386](https://documentation.kobil.com/jira/browse/MUL-2386?src=confmacro) | [Button label wrong](https://documentation.kobil.com/jira/browse/MUL-2386?src=confmacro) | The button to deactivate a tenant (view Administration -> Tenants) has a wrong German label.  <br>The wrong German label is 'Mandant entfernen'. Now the fixed German label is 'Mandant deaktivieren'. |
| [MUL-2383](https://documentation.kobil.com/jira/browse/MUL-2383?src=confmacro) | [AsmManagementWS#createAppBundle function fails when concurrently invoked](https://documentation.kobil.com/jira/browse/MUL-2383?src=confmacro) | Internal errors could occur, when concurrent calls to create app bundles were processed. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2177](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | [Tomcat configuration is not overwritten during SSMS update](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | The Tomcat configuration files for CU and SSMS are not overwritten during SSMS update. Since SSMS 3.7.8 the SSMS installer delivers the latest version of these files as templates. The template files for CU can be found at '<SSMS\_INSTALL>/templates/tomcat/configutil', the template files for SSMS can be found at '<SSMS\_INSTALL>/templates/tomcat/ssms'. These files will always be overwritten with newest template file versions during an update of SSMS. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[17 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2199](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | [SSMS does not correctly set memory limits under kubernetes or openshift, if cgroups v2 of the underlying linux OS is used.](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | **OpenJRE runtime older than jdk8u372-b07 ignores Kubernetes resource limits for memory, when run on a container environment that uses cgroups v2. This can lead to much more heap memory being acquired than is actually available to the container. KOBIL recommends to not use cgroups v2 with SSMS versions prior to SSMS-3.7.230510 in dockerized deployments.**<br><br>Cgroups allows to control resource limits of processes under linux. This is used by kubernetes or openshift to enforce container resource limits (like CPU and memory). Cgroups v2 is the next version of cgroups, and is already default for many Linux distributions. <br><br>Depending on the concrete kubernetes or openshift version and the properties of the underlying OS, cgroups v2 can be used. Please refer to the product documentation of your container system for further details, like<br><br>*   [openshift](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)  <br>    ([https://access.redhat.com/documentation/en-us/red\_hat\_enterprise\_linux/8/html/managing\_monitoring\_and\_updating\_the\_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications\_managing-monitoring-and-updating-the-kernel)](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)) <br>*   [kubernetes](https://kubernetes.io/docs/concepts/architecture/cgroups/)  <br>    ([https://kubernetes.io/docs/concepts/architecture/cgroups/](https://kubernetes.io/docs/concepts/architecture/cgroups/))<br><br>Because Java Runtime Environment (JRE) has own memory management, it needs to know about resource limits for memory, especially when following the best practice to define JRE heap sizes as a percentage of available memory. See [https://bugs.openjdk.org/browse/JDK-8230305](https://bugs.openjdk.org/browse/JDK-8230305) for a detailed issue description. |
| [MUL-2251](https://documentation.kobil.com/jira/browse/MUL-2251?src=confmacro) | [Licence time zone issues](https://documentation.kobil.com/jira/browse/MUL-2251?src=confmacro) | Licence files for SSMS contain expiration timestamps in UTC timezone. When SSMS shows these timestamps, not the time zone configured in 'Server Time Zone' in Administration-Advanced Settings  is used, but the operating system's time zone. Additionally, the operating system's time zone is used, when verifying expiration. I.e., depending on difference between operating system's time zone and UTC, licences may expire few hours later or earlier than they should. These issues are fixed.  <br>KOBIL recommends to update licences early enough to avoid this. |
| [MUL-2281](https://documentation.kobil.com/jira/browse/MUL-2281?src=confmacro) | [Wrong input field descriptor "Name des Hauptmieters" in CU](https://documentation.kobil.com/jira/browse/MUL-2281?src=confmacro) | In the CU-popup "Superadmin-Zertifikat erstellen" the input field name "Name des Hauptmieters" was changed to "Name des Hauptmandanten".  <br>Only for German localization. |
| [MUL-2286](https://documentation.kobil.com/jira/browse/MUL-2286?src=confmacro) | [Wrong javadoc and inconsistencies between javadoc and API-annotations in KernelUserRestServices and KernelListRestServices](https://documentation.kobil.com/jira/browse/MUL-2286?src=confmacro) | The javadoc and API-annotations for the classes KernelUserRestServices and KernelListRestServices were improved. |
| [MUL-2306](https://documentation.kobil.com/jira/browse/MUL-2306?src=confmacro) | [Creation of Usage Report failed](https://documentation.kobil.com/jira/browse/MUL-2306?src=confmacro) | In certain cases the creation of the Usage Report doesn't work, because the according database queries take more time then the session timeout of the 'Usage Report Dialog'. This issue is fixed by removing the following numbers from the Usage Report:<br><br>*   Amount of active desktop users<br>*   Amount of active mobile users<br>*   Amount of active desktop and mobile users<br>*   Amount of active hardware users<br><br>If these numbers are required for billing the according database queries must be manually executed by customer. Ask KOBIL support for detailed information.  |
| [MUL-2307](https://documentation.kobil.com/jira/browse/MUL-2307?src=confmacro) | [When migrating from SSMS 2 to SSMS 3, the data must be migrated to the MASTER](https://documentation.kobil.com/jira/browse/MUL-2307?src=confmacro) | The texts, which are displayed to user during a db migration, were improved. The value for the tenant name is more strictly validated, the conditions for this value are displayed to the user. |
| [MUL-2328](https://documentation.kobil.com/jira/browse/MUL-2328?src=confmacro) | [Improve logging of the most important SOAP methods](https://documentation.kobil.com/jira/browse/MUL-2328?src=confmacro) | The logging of the most important SOAP methods for KERNEL and ASM was improved. Unnecessary stack traces were removed. |
| [MUL-2330](https://documentation.kobil.com/jira/browse/MUL-2330?src=confmacro) | [DbMigration does not grant permissions to table 'kernel\_tenants'](https://documentation.kobil.com/jira/browse/MUL-2330?src=confmacro) | When a migration was done from SSMS-2 to installer-based SSMS-3 no permissions were granted to table 'kernel\_tenants' for the MGT-user and SVC-user (if these both were not used, the missing permissions were not required).  <br>This results into an unusable CU. In this case CU showed only the menue bar but no content. |
| [MUL-2332](https://documentation.kobil.com/jira/browse/MUL-2332?src=confmacro) | [Possibility to disable AsmAnonymousUserCleanerTask](https://documentation.kobil.com/jira/browse/MUL-2332?src=confmacro) | ASM-AdvancedSettings–startHourForAnonymousUserCleanerJob can now be set to "-1" to prevent execution of AsmAnonymousUserCleanerTask.<br><br>1.  When SSMS starts and "-1" is configured, the task AsmAnonymousUserCleanerTask will not be started.<br>2.  When SSMS is running (then the task is scheduled) and ASM-AdvancedSettings–startHourForAnonymousUserCleanerJob gets changed to "-1", the task will be destroyed.<br>3.  When startHourForAnonymousUserCleanerJob is set to an integer between 0 and 23, the job will be started at this hour of day. |
| [MUL-2335](https://documentation.kobil.com/jira/browse/MUL-2335?src=confmacro) | [DbMigration must not ask for tenant name, when migration starts with a SSMS-3](https://documentation.kobil.com/jira/browse/MUL-2335?src=confmacro) | The DbMigration tool asks the user for a tenant name only for migrations from SSMS-2 to SSMS-3. |
| [MUL-2340](https://documentation.kobil.com/jira/browse/MUL-2340?src=confmacro) | [Field SsmsDbMigration.isJDBCUrlDirect is set too late](https://documentation.kobil.com/jira/browse/MUL-2340?src=confmacro) | In certain cases the wrong IP-address of the database could be displayed to the user. This is fixed now. |
| [MUL-2355](https://documentation.kobil.com/jira/browse/MUL-2355?src=confmacro) | [Migration from 2.12.10 fails on MySQL](https://documentation.kobil.com/jira/browse/MUL-2355?src=confmacro) | **MySQL only!**  <br>Database migration from SSMS 2 to SSMS 3.7 will fail if the following indices don't exist with exactly the expected index name:  <br>Table **secovid\_reporting**<br><br>*   Index with name **timeStamp** for column timeStamp<br>*   Index with name **ks\_uid** for column ks\_uid<br><br>**WORKAROUND:**  <br>Ensure that both indices have the expected name before starting the database migration. If required rename the indices with the following SQL statement:<br><br>```<br>ALTER TABLE `secovid_reporting` RENAME INDEX `<UNEXPECTED_NAME>` TO `timeStamp`;<br>ALTER TABLE `secovid_reporting` RENAME INDEX `<UNEXPECTED_NAME>` TO `ks_uid`;<br><br>``` |
| [MUL-2356](https://documentation.kobil.com/jira/browse/MUL-2356?src=confmacro) | [Users cannot be removed because of an unusable DB-Index](https://documentation.kobil.com/jira/browse/MUL-2356?src=confmacro) | ORACLE only.<br><br>During database migration from SSMS-2 to SSMS-3 the index PK\_ASM\_VERSION\_VID for column 'VERSIONID' of table 'ASM\_VERSION' gets unusable. As a result users cannot be removed via SOAP and GUI.<br><br>WORKAROUND:<br><br>Rebuild the index with the following statement:<br><br>```<br>ALTER INDEX PK_ASM_VERSION_VID rebuild online;<br><br>```<br><br>Be aware that KOBIL expects that the ORACLE feature 'Online index rebuild' is available at customer.  <br>Be aware that KOBIL expects that all database tables in the SSMS database schema are not compressed. |
| [MUL-2357](https://documentation.kobil.com/jira/browse/MUL-2357?src=confmacro) | [German Audit Filter Description Inadequate](https://documentation.kobil.com/jira/browse/MUL-2357?src=confmacro) | The german audit-filter description for "Objekt->Administration - Mieterin", at Administration->Audit->Advanced search, was improved. The new description is "Objekt->Administration - Mandant". |
| [MUL-2359](https://documentation.kobil.com/jira/browse/MUL-2359?src=confmacro) | [German Tenant Filter Description Inadequate](https://documentation.kobil.com/jira/browse/MUL-2359?src=confmacro) | The german tenant-filter description for the simple search was improved at view Administration -> Tenants. |
| [MUL-2362](https://documentation.kobil.com/jira/browse/MUL-2362?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2362?src=confmacro) | Upgrade ORACLE database driver to version 19.18.0.0.  <br>SSMS still supports MSSQL database driver version 10.2.3.jre8 (no newer minor / hotfix version available).  <br>Upgrade MYSQL database driver to version 8.0.33.  <br>Upgrade PostgreSQL database driver to version 42.6.0. |
| [MUL-2363](https://documentation.kobil.com/jira/browse/MUL-2363?src=confmacro) | [SSMS 3.7: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2363?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |
| [MUL-2364](https://documentation.kobil.com/jira/browse/MUL-2364?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2364?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 371).  <br>The installer delivers a new Tomcat (version 9.0.74) for CU and SSMS. |
| [MUL-2369](https://documentation.kobil.com/jira/browse/MUL-2369?src=confmacro) | [Specialvariable \`saveAsmAuditToReporting=true\` has no effect](https://documentation.kobil.com/jira/browse/MUL-2369?src=confmacro) | The specialvariable 'saveAsmAuditToReporting' has no effect after SSMS restart even the value is set to 'true'. |

[19 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.230510%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++++++++++++++++++&src=confmacro)