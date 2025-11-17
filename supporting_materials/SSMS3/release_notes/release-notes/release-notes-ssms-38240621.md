# Release Notes SSMS 3.8.240621

|     |     |
| --- | --- |
| SSMS Configuration | 3.8.240621 |
| Release date | 21.06.2024 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.8.240508. Please refer to Release notes section for what has been changed.

# Database Migration

SSMS 3.8.240621 doesn't require a database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.8.240508 to SSMS 3.8.240621 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configuration: [Release Notes SSMS 3.8.240508](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=164877313)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.8.5** | sha256:0b38fc00fce72f234ba713de4239475eb066225a9b7fe24c8fb1bfd87bd95ce3 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.8.5** | sha256:01f6fbafcc56addfafa87c67acb0d69298b48f060f2d24288ed9eb4b38d74d7c | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.8.6** | sha256:b9ce2f5c8179b9074a9b5e98ca676ca16912fa24f60bf9aa6a18ee34565f5945 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.39** | sha256:df0ed1417dc51902f78ffe4a91724835a4621bddc0948c99c377de1bc45ca037 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.8.4** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.8.5** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.8.5** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.8.4** | 3.8.4 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.8.2** | 3.8.2 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.8.5** | 3.8.5 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.8.1** | 3.8.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.8.1** | 3.8.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.8.1** | 3.8.1 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 7.9 - 64 Bit<br>*   Redhat Enterprise Linux 8.10 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2022 - 64 Bit |

## Runtime Environments

|     |     |
| --- | --- |
| JRE | *   Oracle JRE8u411 (Installer)<br>*   Open JRE8u412-b08 (Images) |
| Tomcat | *   Tomcat 9.0.89 |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.8.240621%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2567](https://documentation.kobil.com/jira/browse/MUL-2567?src=confmacro) | [Improve API and javadoc for managing mass reactivation configurations in AsmManagementWs](https://documentation.kobil.com/jira/browse/MUL-2567?src=confmacro) | The SOAP-MGT-APIs to add/edit/get/remove configurations for mass reactivations were improved:<br><br>*   They no more throw an AsmLogicException or an AsmMassReactivationLogicException.<br>*   Method 'getMassReactivationConfigurations' now requires the correct permission ASM\_MASS\_REACTIVATION\_VIEW (instead of ASM\_PUSH\_NOTIFICATION\_MANAGE).<br>*   Some messages, which are returned in case of an error, were improved.<br>*   The javadoc was corrected.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only ASMManagementWSFault), they possibly have to adjust their implementation (if the now removed exceptions were handled). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2633](https://documentation.kobil.com/jira/browse/MUL-2633?src=confmacro) | [Improve SOAP-MGT method createUsageReport](https://documentation.kobil.com/jira/browse/MUL-2633?src=confmacro) | The ASM-SOAP-MGT method createUsageReport was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only an ASMManagementWSFault.  <br>Information to customer: If they update to the newest stubs (in these the method throws only ASMManagementWSFault), they possibly have to adjust their implementation (if the now removed exceptions were handled). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2636](https://documentation.kobil.com/jira/browse/MUL-2636?src=confmacro) | [Improve SOAP-MGT method createCaCertificate](https://documentation.kobil.com/jira/browse/MUL-2636?src=confmacro) | The ASM-SOAP-MGT method createCaCertificate was reworked to fit the common appearance of SOAP methods inside SSMS and is marked as 'deprecated', because it should not be used.  <br>Method's behaviour was changed:<br><br>*   In case of an error the method no more throws AsmLogicException. It only throws ASMManagementWSFault.<br>*   The method now returns the ASM-CA instead of the SSMS-CA.<br>*   If both ASM-CAs already exist no exception is thrown, but the ASM-CA is returned.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only ASMManagementWSFault), they possibly have to adjust their implementation (if the now removed exceptions were handled). When they stay with the old stubs, nothing has to be changed on customer's side |
| [MUL-2644](https://documentation.kobil.com/jira/browse/MUL-2644?src=confmacro) | [Improve SOAP-SVC method getCountDevice](https://documentation.kobil.com/jira/browse/MUL-2644?src=confmacro) | The ASM-SOAP-SVC method getCountDevice was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method now throws an ASMServicesWSFault.  <br>Information to customer: If they update to the newest stubs (in these the method throws a ASMServicesWSFault), they possibly have to adjust their implementation. When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2655](https://documentation.kobil.com/jira/browse/MUL-2655?src=confmacro) | [Improve SOAP-SVC method getDeviceWithPage](https://documentation.kobil.com/jira/browse/MUL-2655?src=confmacro) | The ASM-SOAP-SVC method getDeviceWithPage was reworked to fit the common appearance of SOAP methods inside SSMS. In case of an error the method throws only an ASMServicesWSFault. The content of the field DeviceInfoList.deviceVersion contained wrong values: string representation of asm\_version.versionId instead of asm\_version.ks\_version. The field DeviceInfoList.userLocked was removed, because it was wrong. It is the same as DeviceInfoList.locked, which gives the locked-state of the device.<br><br>Information to customer: If they update to the newest stubs (in these the method throws only ASMServicesWSFault), they possibly have to adjust their implementation (if the now removed exceptions were handled or changed/removed fields of DeviceInfoList were used). When they stay with the old stubs, nothing has to be changed on customer's side. |
| [MUL-2681](https://documentation.kobil.com/jira/browse/MUL-2681?src=confmacro) | [Support SBOM generation](https://documentation.kobil.com/jira/browse/MUL-2681?src=confmacro) | SSMS images now contain a Software Bill Of Materials (SBOM) to document all artifacts that are required to build the software package. |

[6 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.8.240621%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2741](https://documentation.kobil.com/jira/browse/MUL-2741?src=confmacro) | [Changes of IamSettings are not distributed in SSMS-cluster](https://documentation.kobil.com/jira/browse/MUL-2741?src=confmacro) | When in a SSMS-cluster the IamSettings were changed on MGT-node-1 these changes did not get active on MGT-node-2 inside a cluster. This issue is fixed now. |
| [MUL-2704](https://documentation.kobil.com/jira/browse/MUL-2704?src=confmacro) | [SOAP method 'updatePortalService' works without mandatory parameter](https://documentation.kobil.com/jira/browse/MUL-2704?src=confmacro) | KERNEL-MGT-SOAP method 'updatePortalService' does not validate input parameter correctly, allowing for creating portal services with parameters portalId and sharedSecret being empty.  |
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

[14 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2629](https://documentation.kobil.com/jira/browse/MUL-2629?src=confmacro) | [Test license doesn't cover SecOVID](https://documentation.kobil.com/jira/browse/MUL-2629?src=confmacro) | Now the test license covers SecOVID. |
| [MUL-2671](https://documentation.kobil.com/jira/browse/MUL-2671?src=confmacro) | [IAM UI Login must be more compliant to OIDC / OAuth2](https://documentation.kobil.com/jira/browse/MUL-2671?src=confmacro) | The behaviour of SSMS regarding IAM was improved to be more compliant to OIDC/OAuth2. Therefore a new 3rd party library nimbusds was introduced. Prior the IamSettings.iamUrl was used as prefix to the relative URL paths given in IamSettings.authorizationCodeEndpoint and IamSettings.tokenEndpoint. Besides this IamSettings.iamUrl was used as ISS claim value in JsonWebToken. Because this ISS claim value does not need to be in URL shape, iamUrl had to be decoupled from authorizationCodeEndpoint and tokenEndpoint. SSMS now checks, whether authorizationCodeEndpoint or tokenEndpoint start with a slash. If so, SSMS concatenates the iamUrl with the endpoint to get the required URL (this is the same behaviour as before the fix). If authorizationCodeEndpoint or tokenEndpoint do not start with a slash, they have to start with "http://" or "https://". SSMS will take these as the required URL, independently from iamUrl. In this scenario iamUrl need not be in URL shape.  <br>Note: The name of IamSettings.iamUrl remained even it is a bit miss-leading, because it might not be an URL.<br><br>According to the new 3rd party library the following new settings were introduced:<br><br>*   DiscoveryUrl  <br>    If the discovery url is configured the configuration parameters iamUrl, authorizationCodeEndpoint, tokenEndpoint and jwkSetUrl will be loaded from this url. If successfully loaded the respective IAM settings parameters are ignored.  <br>    This parameter is optional.<br>*   LogoutEndpoint  <br>    This parameter is used for logging out from IAM server. It can be a complete URL or when starting with '/' this relative path (e.g. "/auth/oauth2/logoutEndpoint") will be prefixed by content of iamUrl.  <br>    This parameter is mandatory.<br>*   JwkSetUrl  <br>    The URL for retrieving JSON Web Keys, which are used to validate the JWT's signature.  <br>    This parameter is mandatory. |
| [MUL-2678](https://documentation.kobil.com/jira/browse/MUL-2678?src=confmacro) | [SOAP-interface getPortalService must not show the secret](https://documentation.kobil.com/jira/browse/MUL-2678?src=confmacro) | The SOAP-SVC-interface getPortalService now returns the portal's secret only when the operator has the permission SSMS\_PORTAL\_SERVICES\_MANAGE. If operator does not have this permission, the secret is given as empty string. |
| [MUL-2688](https://documentation.kobil.com/jira/browse/MUL-2688?src=confmacro) | [FKs of table asm\_version not deleted during migration](https://documentation.kobil.com/jira/browse/MUL-2688?src=confmacro) | The migration script MSSQL\_ASM\_34\_157.sql was extended to explicitly delete (if exists) the foreign key constraints of table asm\_version with names 'FK\_asm\_version\_softwareTypeId', 'FK\_asm\_version\_clientTypeId', 'FK\_asm\_version\_deviceTypeId' and 'FK\_asm\_version\_regappuid'. |
| [MUL-2692](https://documentation.kobil.com/jira/browse/MUL-2692?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2692?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 411).  <br>The installer delivers a new Tomcat (version 9.0.89) for CU and SSMS. |
| [MUL-2693](https://documentation.kobil.com/jira/browse/MUL-2693?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2693?src=confmacro) | MSSQL database driver was updated to version 12.6.2.jre8.  <br>MYSQL database driver was updated to version 8.4.0.  <br>ORACLE database driver was updated to version 19.23.0.0.  <br>PostgreSQL database driver was updated to version 42.7.3. |
| [MUL-2694](https://documentation.kobil.com/jira/browse/MUL-2694?src=confmacro) | [SSMS 3.8: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2694?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |

[7 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.8.240621%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)