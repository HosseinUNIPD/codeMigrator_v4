# Release Notes SSMS 3.7.230831

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.230831 |
| Release date | 31.08.2023 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.230510. Please refer to Release notes section for what has been changed to the ssms-charts.

# Database Migration

SSMS 3.7.230831 requires a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.7.230510 to SSMS 3.7.230831 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.230510](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=134156419)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.14** | sha256:04c83657f5d5df5cbae7dc06ffd79ca14eb4405366a6d1eadf3ba6c9a90b2497 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.14** | sha256:6a940c79cab72230c7e77248dc27e4b68fcb74757fd189603f3b5c3133eeb6c3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.14** | sha256:957c1c04b5bbda485bb94c80b0d748c128f94d8f3842d50c52b6a3c19dca58cc | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.32** | sha256:d5ba5b51006f052b73d4d32db9360075691cf7b2a1fc42a03619187debb94ca8 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.10** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.11** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.7.7** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.11** | 3.7.11 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.5** | 3.7.5 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.9** | 3.7.9 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.7.2** | 3.7.2 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.7.3** | 3.7.3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.7.2** | 3.7.2 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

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
| JRE | *   Oracle JRE8u381 (Installer)<br>*   Open JRE8u382-b05 (Images) |
| Tomcat | *   Tomcat 9.0.80 |

## Relational Database Management System

|     |     |
| --- | --- |
| Oracle | *   Oracle 12c Release 2 - compatibility mode 12.2.0<br>*   Oracle 19c - compatibility mode 19.0.0 |
| MySQL | *   MySQL 5.7<br>*   MySQL 8.0 |
| MS SQL Server | *   Microsoft SQL-Server 2019<br>*   Microsoft SQL-Server 2022 |
| PostgreSQL | *   postgreSQL 13 |

# Pre-update steps

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.230831%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.230831%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2499](https://documentation.kobil.com/jira/browse/MUL-2499?src=confmacro) | [Changing "Additional System Properties" does not prompt for Redeployment](https://documentation.kobil.com/jira/browse/MUL-2499?src=confmacro) | After changes to "Additional System Properties" (in Connections view of CU) the user must be informed, that a redeployment is required. This was not the case before SSMS versions 3.7.231201 and 3.8.231124. |
| [MUL-2498](https://documentation.kobil.com/jira/browse/MUL-2498?src=confmacro) | [Misformatted error message while trying to unassign certificate](https://documentation.kobil.com/jira/browse/MUL-2498?src=confmacro) | Misformatted error message while trying to unassign a certificate (Signature Verification->User Certificates->Unassign Certificate) which cannot be unassigned, because a related ASM device was found. |
| [MUL-2494](https://documentation.kobil.com/jira/browse/MUL-2494?src=confmacro) | [SOM Portaldemo cannot connect to SSMS due to missing authentication functionality](https://documentation.kobil.com/jira/browse/MUL-2494?src=confmacro) | Since SSMS-3 an authentication for the SVC SOAP interface is mandatory. SOM Portaldemo was not able to connect to SSMS SVC SOAP interface until inclusive version ssms-3.7.230831 because there was no functionality to provide the authentication credentials.<br><br>Be aware that SOM Portaldemo is just a demo application, has no productive usage and is not maintained by KOBIL. |
| [MUL-2486](https://documentation.kobil.com/jira/browse/MUL-2486?src=confmacro) | ["Deactivate Tenant" button information messages do not shown](https://documentation.kobil.com/jira/browse/MUL-2486?src=confmacro) | Before versions SSMS-3.7.231201 and SSMS-3.8.231124 error messages at view Administration–>Tenants->Deactivate Tenant Button were not displayed:<br><br>*   error message when deactivating tenants without selecting any tenant.<br>*   error message when deactivating an already deactivated tenant.<br>*   error message when deactivating the master tenant. |
| [MUL-2483](https://documentation.kobil.com/jira/browse/MUL-2483?src=confmacro) | [Removal of APP REGISTRATION USER fails on MS-SQL](https://documentation.kobil.com/jira/browse/MUL-2483?src=confmacro) | MSSQL only!  <br>After certain database migrations it may happen that the removal of an APP REGISTRATION USER fails.<br><br>WORKAROUND:  <br>Remove incorrect constraint<br><br>```<br>ALTER TABLE [asm_version] DROP CONSTRAINT FK_ASM_VERSION_RAUID;<br><br>```<br><br>Create correct constraint<br><br>```<br>ALTER TABLE [asm_version] ADD CONSTRAINT FK_ASM_VERSION_RAUID FOREIGN KEY ( registerappuid ) REFERENCES kernel_user ( ks_uid ) ON DELETE SET NULL;<br>```<br><br>NOTE: It is not required to shutdown SSMS for these adjustments. |
| [MUL-2316](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | [MYSQL database driver upload limitations](https://documentation.kobil.com/jira/browse/MUL-2316?src=confmacro) | The MYSQL database driver upload via CU (Database -> Import database driver) doesn't work for file types tar, zip and tar.gz.<br><br>WORKAROUND: Upload the database driver with file type jar. |
| [MUL-2298](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | [Database driver cannot be imported](https://documentation.kobil.com/jira/browse/MUL-2298?src=confmacro) | The issue occurs only in combination of WINDOWS and MYSQL.  <br>Updating the MYSQL database driver via CU (Database -> Import database driver) doesn't work if a driver was already uploaded before.<br><br>WORKAROUND:<br><br>*   Stop CU<br>*   Remove the existing driver 'mysql.jar' manually from <SSMS\_INSTALL>\\home\\dbdrivers<br>*   Start CU<br>*   Upload the new driver as usual |
| [MUL-2231](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | [IAM-Login feature of SSMS-GUI does not support Internationalized Domain Names that require Punycode-encoding](https://documentation.kobil.com/jira/browse/MUL-2231?src=confmacro) | internationalized domain names, for which a Punycode-encoding is required (e.g. when German Umlauts like 'Ü' are contained), are not supported. |
| [MUL-2177](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | [Tomcat configuration is not overwritten during SSMS update](https://documentation.kobil.com/jira/browse/MUL-2177?src=confmacro) | The Tomcat configuration files for CU and SSMS are not overwritten during SSMS update. Since SSMS 3.7.8 the SSMS installer delivers the latest version of these files as templates. The template files for CU can be found at '<SSMS\_INSTALL>/templates/tomcat/configutil', the template files for SSMS can be found at '<SSMS\_INSTALL>/templates/tomcat/ssms'. These files will always be overwritten with newest template file versions during an update of SSMS. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1972](https://documentation.kobil.com/jira/browse/MUL-1972?src=confmacro) | [ASM Portaldemo Exception](https://documentation.kobil.com/jira/browse/MUL-1972?src=confmacro) | The following actions of ASM Portaldemo failed with an exception until inclusive version ssms-3.7.230831:<br><br>*   New Registration<br>*   Forgot PIN<br>*   Forgot Registration Number<br><br>Be aware that ASM Portaldemo is just a demo application, has no productive usage and is not maintained by KOBIL. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[14 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+%22Release+Note%22+%21%7E+%22DEV-internal%22+order+by+key+desc+++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2278](https://documentation.kobil.com/jira/browse/MUL-2278?src=confmacro) | [Support of Windows Server 2022](https://documentation.kobil.com/jira/browse/MUL-2278?src=confmacro) | Now SSMS supports Windows Server 2022. |
| [MUL-2279](https://documentation.kobil.com/jira/browse/MUL-2279?src=confmacro) | [Support of Microsoft SQL-Server 2022](https://documentation.kobil.com/jira/browse/MUL-2279?src=confmacro) | Now SSMS supports Microsoft SQL-Server 2022. |
| [MUL-2383](https://documentation.kobil.com/jira/browse/MUL-2383?src=confmacro) | [AsmManagementWS#createAppBundle function fails when concurrently invoked](https://documentation.kobil.com/jira/browse/MUL-2383?src=confmacro) | Internal errors could occur, when concurrent calls to create app bundles were processed. |
| [MUL-2386](https://documentation.kobil.com/jira/browse/MUL-2386?src=confmacro) | [Button label wrong](https://documentation.kobil.com/jira/browse/MUL-2386?src=confmacro) | The button to deactivate a tenant (view Administration -> Tenants) has a wrong German label.  <br>The wrong German label is 'Mandant entfernen'. Now the fixed German label is 'Mandant deaktivieren'. |
| [MUL-2387](https://documentation.kobil.com/jira/browse/MUL-2387?src=confmacro) | [App Bundle creation doesn't create an audit entry](https://documentation.kobil.com/jira/browse/MUL-2387?src=confmacro) | Now an audit entry is created if an App Bundle was successfully generated via GUI or SOAP-interface. |
| [MUL-2405](https://documentation.kobil.com/jira/browse/MUL-2405?src=confmacro) | [Support migration from SSMS 2.11.0](https://documentation.kobil.com/jira/browse/MUL-2405?src=confmacro) | Now SSMS supports a direct migration from SSMS 2.11.0 to latest SSMS 3.7. |
| [MUL-2406](https://documentation.kobil.com/jira/browse/MUL-2406?src=confmacro) | [Missing index at table ASM\_TOKENSIGNER](https://documentation.kobil.com/jira/browse/MUL-2406?src=confmacro) | Oracle only.  <br>An index for column KS\_CERTID was added in table ASM\_TOKENSIGNER to improve performance. |
| [MUL-2410](https://documentation.kobil.com/jira/browse/MUL-2410?src=confmacro) | [What about index IX\_WAITING\_LIST\_TDI\_TID and IX\_WAITING\_LIST\_USID\_TID?](https://documentation.kobil.com/jira/browse/MUL-2410?src=confmacro) | Make sure that the indexes IX\_WAITING\_LIST\_TDI\_TID and IX\_WAITING\_LIST\_USID\_TID are removed from database table 'asm\_waiting\_list' for MSSQL, MYSQL and ORACLE when database version is 156 or higher. |
| [MUL-2412](https://documentation.kobil.com/jira/browse/MUL-2412?src=confmacro) | [Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2412?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |
| [MUL-2413](https://documentation.kobil.com/jira/browse/MUL-2413?src=confmacro) | [NullPointerException in IosPushNotificationSender](https://documentation.kobil.com/jira/browse/MUL-2413?src=confmacro) | A NullPointerException could occur, when push notifications should be sent to Apple push server using a token-based authentication. This issue is fixed now. |
| [MUL-2414](https://documentation.kobil.com/jira/browse/MUL-2414?src=confmacro) | [Missing confirmation dialog for Auto-Grouping](https://documentation.kobil.com/jira/browse/MUL-2414?src=confmacro) | There is a button "Auto-Grouping" in ASM and SECOVID. When this button is pressed now a confirmation dialog opens to avoid accidental triggering of the underlying procedure. |
| [MUL-2415](https://documentation.kobil.com/jira/browse/MUL-2415?src=confmacro) | [Avoid brute forcible authentication](https://documentation.kobil.com/jira/browse/MUL-2415?src=confmacro) | A protection against automated logins was missing on the GUI-login-page and for SOAP-MGT-calls with credentials. A large number of authentication attempts could be performed at a fast rate. SSMS was extended to store users which did a wrong authentication with username and password. When such a user tries to authenticate again this authentication will be delayed by SSMS. The delay period starts with 2 seconds and will be doubled with each wrong credentials following. |
| [MUL-2418](https://documentation.kobil.com/jira/browse/MUL-2418?src=confmacro) | [Improve methods for pushNotificationConfiguration in AsmManagementWs](https://documentation.kobil.com/jira/browse/MUL-2418?src=confmacro) | The javadoc for methods dealing with push notifications configurations were improved. |
| [MUL-2420](https://documentation.kobil.com/jira/browse/MUL-2420?src=confmacro) | [Improve messages in popup to insert a push notification configuration](https://documentation.kobil.com/jira/browse/MUL-2420?src=confmacro) | Error messages in popup window for inserting a push notification configuration were extended with more details. |
| [MUL-2421](https://documentation.kobil.com/jira/browse/MUL-2421?src=confmacro) | [Missing javadoc for PushNotificationConfigParam and PushNotificationParam](https://documentation.kobil.com/jira/browse/MUL-2421?src=confmacro) | Javadoc was added for parameters of SOAP-MGT-interfaces addPushNotificationConfigurationEx and editPushNotificationConfigurationEx. |
| [MUL-2428](https://documentation.kobil.com/jira/browse/MUL-2428?src=confmacro) | [Report is missing when OTP-verification fails with database rollback](https://documentation.kobil.com/jira/browse/MUL-2428?src=confmacro) | When an OTP-verification failed with a database exception, no reporting was written. This is fixed now. |
| [MUL-2429](https://documentation.kobil.com/jira/browse/MUL-2429?src=confmacro) | [OTP must not be logged in clear text during OTP-verification](https://documentation.kobil.com/jira/browse/MUL-2429?src=confmacro) | The OTP used during an OTP-verification was written in clear text into log file, when log level DEBUG was active. Now the OTP is written in a hashed format. |
| [MUL-2430](https://documentation.kobil.com/jira/browse/MUL-2430?src=confmacro) | [NullPointer when adding a push notification configuration](https://documentation.kobil.com/jira/browse/MUL-2430?src=confmacro) | A potential NullPointer could occur in SOAP-MGT-interfaces addPushNotificationConfigurationEx and editPushNotificationConfigurationEx. |
| [MUL-2436](https://documentation.kobil.com/jira/browse/MUL-2436?src=confmacro) | [AsmManagementWs.removeIAMCachedKeys(List<String>) does not validate for parameter 'null'](https://documentation.kobil.com/jira/browse/MUL-2436?src=confmacro) | When SOAP-MGT-method removeIAMCachedKeys was called with parameter 'null' a NullPointerException occurred. This is fixed now: The method now returns a correct ASMManagementWSFault in this scenario. |
| [MUL-2443](https://documentation.kobil.com/jira/browse/MUL-2443?src=confmacro) | [MySql install script sets index to wrong column](https://documentation.kobil.com/jira/browse/MUL-2443?src=confmacro) | Ensure that index IX\_ASM\_ACTIVATIONCODE\_TID is set on the correct column 'ks\_tid' for database table 'asm\_activationcode'. |
| [MUL-2444](https://documentation.kobil.com/jira/browse/MUL-2444?src=confmacro) | [MsSql migration script sets index to wrong column](https://documentation.kobil.com/jira/browse/MUL-2444?src=confmacro) | Ensure that index IX\_ASM\_ACTIVATIONCODE\_TID is set on the correct column 'ks\_tid' for database table 'asm\_activationcode'. |
| [MUL-2449](https://documentation.kobil.com/jira/browse/MUL-2449?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2449?src=confmacro) | MSSQL database driver was updated to version 12.4.0.jre8 (major version change; required for compatibility with MSSQL-server 2022).  <br>MYSQL database driver remains on version 8.0.33 (no newer minor / hotfix version available).  <br>ORACLE database driver was updated to version 19.20.0.0 (minor version change).  <br>PostgreSQL database driver remains on version 42.6.0 (no newer minor / hotfix version available). |
| [MUL-2453](https://documentation.kobil.com/jira/browse/MUL-2453?src=confmacro) | [Missing index at table ASM\_TOKENPOLICY](https://documentation.kobil.com/jira/browse/MUL-2453?src=confmacro) | Oracle only.  <br>An index for column 'asmTokenSignerId' was added in table ASM\_TOKENSIGNER to improve performance. |
| [MUL-2455](https://documentation.kobil.com/jira/browse/MUL-2455?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2455?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 381).  <br>The installer delivers a new Tomcat (version 9.0.80) for CU and SSMS. |
| [MUL-2459](https://documentation.kobil.com/jira/browse/MUL-2459?src=confmacro) | [DB Migration from 3.7.9 fails](https://documentation.kobil.com/jira/browse/MUL-2459?src=confmacro) | A NullPointer could occur when a migration from SSMS-3.x to SSMS-3.y was run in user interaction mode. This is fixed now. |

[25 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.230831%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++++++++++++++++++++++++&src=confmacro)