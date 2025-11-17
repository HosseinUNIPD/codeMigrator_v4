# Release Notes SSMS 3.8.241108

|     |     |
| --- | --- |
| SSMS Configuration | 3.8.241108 |
| Release date | 08.11.2024 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.8.240830. Please refer to Release notes section for what has been changed.

# Database Migration

SSMS 3.8.241108 doesn't require a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.8.240830 to SSMS 3.8.241108 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configuration: [Release Notes SSMS 3.8.240830](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=180727839)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.8.7** | sha256:1d7e9583d900213c741ef581a8f4f96f8fc20c20aef65cb816cf311e44724cce | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.8.7** | sha256:ff2423e13752cc5a1cd0605581d4f6ba70c7b8631637106d52b7cab75d2f72ee | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.8.8** | sha256:2ad9a5b659dce6d9c7eea6579357974ea61795c4c7672d0554231342cd7f9269 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.41** | sha256:01babc7bbcd31a0d09e0eed4c16dc9004449083844545fa4dc99730e31f3c7c1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.8.6** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.8.7** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.8.7** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.8.6** | 3.8.6 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.8.4** | 3.8.4 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.8.7** | 3.8.7 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.8.2** | 3.8.2 |     |
| secovid | **3.8.2** | 3.8.2 |     |
| som | **3.8.2** | 3.8.2 |     |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 8.10 - 64 Bit<br>*   Redhat Enterprise Linux 9.4 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2022 - 64 Bit |

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u431 (Installer)<br>*   Open JRE8u432-b06 (Images) |
| Tomcat | *   Tomcat 9.0.96 |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.8.241108%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2788](https://documentation.kobil.com/jira/browse/MUL-2788?src=confmacro) | [Improve KERNEL-SOAP-MGT methods for managing operators](https://documentation.kobil.com/jira/browse/MUL-2788?src=confmacro) | The KERNEL-SOAP-MGT methods editOperator, lockOperator and unLockOperator were reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the methods now only throw a KernelManagementWSFault.  <br>Information to customers: If they update to the newest stubs (in these the methods throw only a KernelManagementWSFault), they possibly have to adjust their implementation. When they stay with the old stubs, nothing has to be changed on customer's side. |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.8.241108%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++&src=confmacro)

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

[12 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2710](https://documentation.kobil.com/jira/browse/MUL-2710?src=confmacro) | [Convert SysV service script to native systemd unit file](https://documentation.kobil.com/jira/browse/MUL-2710?src=confmacro) | SysV service scripts are deprecated (see [https://github.com/systemd/systemd/releases/tag/v254](https://github.com/systemd/systemd/releases/tag/v254) for more information), so the installer had to be adjusted.  <br>In case of a new SSMS installation the installer now installs the SSMS service as native systemd unit file instead of a legacy SysV service script.  <br>In case of an SSMS update the legacy SysV service script is converted to a native systemd unit file. For conversion it is required to choose a directory for the new script (new dialog 'Update Startup Script').<br><br>ATTENTION: In case of updating a legacy SysV service script to a native systemd unit file it is mandatory to choose a valid directory for the new script such as /etc/systemd/system or /usr/lib/systemd/system. Note that the corresponding 'Update Startup Script' dialog may display the current location of your old script which may be an invalid directory! |
| [MUL-2777](https://documentation.kobil.com/jira/browse/MUL-2777?src=confmacro) | [Improve error message in 'Add push notification configuration' dialog](https://documentation.kobil.com/jira/browse/MUL-2777?src=confmacro) | An error message in the 'Add push notification configuration' dialog was improved. |
| [MUL-2782](https://documentation.kobil.com/jira/browse/MUL-2782?src=confmacro) | [Events without additional info when calling AsmServicesWs.pollDeviceEvents](https://documentation.kobil.com/jira/browse/MUL-2782?src=confmacro) | When device events were fetched via SOAP-SVC-call AsmServicesWs.pollDeviceEvents(PollDeviceEventsParam), the fields SdkVersion, ClientRisks, ClientOsVersion and ClientTypeName of the returned DeviceEvents were not filled. |
| [MUL-2786](https://documentation.kobil.com/jira/browse/MUL-2786?src=confmacro) | [AppBundleId must not contain blanks](https://documentation.kobil.com/jira/browse/MUL-2786?src=confmacro) | For push notifications to APNS a so-called "AppBundleId" (which represents the topic) has to be configured (see ASM -> Versions -> Push Notification -> Add push notification configuration). Only alphanumeric characters (a-z and A-Z and 0-9), hyphen ( - ) and period ( . ) are allowed for this "AppBundleId". The validation for correct characters was improved. In case of provided invalid characters the SOAP-SVC-methods 'addPushNotificationConfigurationEx' and 'editPushNotificationConfigurationEx' give the error code PARAMETER\_INVALID. |
| [MUL-2791](https://documentation.kobil.com/jira/browse/MUL-2791?src=confmacro) | [Logfile is spamed with messages "Could not determine tenantId..."](https://documentation.kobil.com/jira/browse/MUL-2791?src=confmacro) | SSMS log files in INFO-level were filled up with entries "Could not determine tenantId...". This message is now written in DEBUG-level. |
| [MUL-2796](https://documentation.kobil.com/jira/browse/MUL-2796?src=confmacro) | [PollAllDeviceEvents failed](https://documentation.kobil.com/jira/browse/MUL-2796?src=confmacro) | In rare cases the ASM SVC SOAP method 'pollAllDeviceEvents' could fail due to competing database actions. This was solved. |
| [MUL-2816](https://documentation.kobil.com/jira/browse/MUL-2816?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2816?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 431).  <br>The installer delivers a new Tomcat (version 9.0.96) for CU and SSMS. |
| [MUL-2817](https://documentation.kobil.com/jira/browse/MUL-2817?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2817?src=confmacro) | MSSQL database driver was updated to version 12.8.1.jre8.  <br>MYSQL database driver remains on version 8.4.0 (no newer minor / hotfix version available).  <br>ORACLE database driver remains on version 19.24.0.0 (no newer minor / hotfix version available).  <br>PostgreSQL database driver was updated to version 42.7.4. |
| [MUL-2819](https://documentation.kobil.com/jira/browse/MUL-2819?src=confmacro) | [SSMS 3.8: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2819?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |

[9 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.8.241108%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro)