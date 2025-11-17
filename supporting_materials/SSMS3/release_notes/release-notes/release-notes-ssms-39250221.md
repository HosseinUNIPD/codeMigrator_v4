# Release Notes SSMS 3.9.250221

  

|     |     |
| --- | --- |
| SSMS Configuration | 3.9.250221 |
| Release date | 21.02.2025 |
| Release overview | *   Installer<br>*   ssms-svc image<br>*   ssms-mgt image<br>*   ssms-cu image |

# Summary

This is a minor version update SSMS 3.9.250221. Please refer to Release notes section for what has been changed.

Please note that SSMS 3.9 is *not* an LTS version.

# Database Migration

SSMS 3.9.250221 requires database migration.

# Cluster Update

In case of updating an existing cluster environment from previous version SSMS 3.7.250131 or SSMS 3.8.250207 to SSMS 3.9.250221 it is not required to shut down all nodes. It is sufficient to update one node after the other while the other nodes keep running.

# Configuration

**Previous configurations: [Release Notes SSMS 3.7.250131](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=198227233) [Release Notes SSMS 3.8.250207](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=198227705)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.9.0** | sha256:18cabe1af2f098cca1a619be0a3604ced410b465371ed78da6235535d5514ba9 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.9.0** | sha256:6b08ffa3a7b0b5c9a554742dd7ea923904f05c2e0c84c5501ef49fc6a2162634 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.9.0** | sha256:7d7c08ea8084bb6818e6e7a9a91e097df544199af3dd024c799d6c47d4b68fc5 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.9.0** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.9.0** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.9.0** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.9.0** | 3.9.0 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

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
| JRE | *   Oracle JRE8u441 (Installer)<br>*   Open JRE8u442-b06 (Images) |
| Tomcat | *   Tomcat 9.0.100 |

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
| [MUL-2809](https://documentation.kobil.com/jira/browse/MUL-2809?src=confmacro) | [Removal of AST-Hardware support](https://documentation.kobil.com/jira/browse/MUL-2809?src=confmacro) | Since SSMS-3.9 AST-Hardware devices are no longer supported. This includes the following changes:<br><br>*   The AST command ActivationV2 is no longer supported.<br>*   The ASM-URL (default on port 80) is no longer supported.<br>    *   The AST communication can only be done via ASM-SECURE-URL (default on port 443).<br>    *   The sdk\_config.xml still contains two entries for ASM-URL and ASM-SECURE-URL, but both entries point to the ASM-SECURE-URL. This configuration is required for client backward compatibility.<br>*   The  possibility to add new firmware versions and firmware version-updates via GUI and SOAP was removed. Existing firmware versions can still be edited and removed.<br>*   ASM-Hardware-CA certificates are no longer created by SSMS (e.g. new installation, tenant creation).<br><br>**ATTENTION:**<br><br>*   **Only for update of SSMS Installer:** The following configuration adjustment must be done manually before the installation is started and while Configuration Utility is stopped. Remove the external connector from file <SSMS\_INSTALL>\\home\\configutil\\server.xml.template by removing the lines '${connector.ext.start}' and '${connector.ext.end}' and all lines in between.<br>*   **Only for update of SSMS Kubernetes:** Manual adjustments for configuration are only required, if default configuration of server.xml.template has been overwritten with a custom one. In this case the external connector must be removed from custom server.xml.template content of ConfigMap by removing the lines '${connector.ext.start}' and '${connector.ext.end}' and all lines in between. |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.9.250221%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2809](https://documentation.kobil.com/jira/browse/MUL-2809?src=confmacro) | [Removal of AST-Hardware support](https://documentation.kobil.com/jira/browse/MUL-2809?src=confmacro) | Since SSMS-3.9 AST-Hardware devices are no longer supported. This includes the following changes:<br><br>*   The AST command ActivationV2 is no longer supported.<br>*   The ASM-URL (default on port 80) is no longer supported.<br>    *   The AST communication can only be done via ASM-SECURE-URL (default on port 443).<br>    *   The sdk\_config.xml still contains two entries for ASM-URL and ASM-SECURE-URL, but both entries point to the ASM-SECURE-URL. This configuration is required for client backward compatibility.<br>*   The  possibility to add new firmware versions and firmware version-updates via GUI and SOAP was removed. Existing firmware versions can still be edited and removed.<br>*   ASM-Hardware-CA certificates are no longer created by SSMS (e.g. new installation, tenant creation).<br><br>**ATTENTION:**<br><br>*   **Only for update of SSMS Installer:** The following configuration adjustment must be done manually before the installation is started and while Configuration Utility is stopped. Remove the external connector from file <SSMS\_INSTALL>\\home\\configutil\\server.xml.template by removing the lines '${connector.ext.start}' and '${connector.ext.end}' and all lines in between.<br>*   **Only for update of SSMS Kubernetes:** Manual adjustments for configuration are only required, if default configuration of server.xml.template has been overwritten with a custom one. In this case the external connector must be removed from custom server.xml.template content of ConfigMap by removing the lines '${connector.ext.start}' and '${connector.ext.end}' and all lines in between. |
| [MUL-2810](https://documentation.kobil.com/jira/browse/MUL-2810?src=confmacro) | [Removal of MS8b-SDK support](https://documentation.kobil.com/jira/browse/MUL-2810?src=confmacro) | SSMS-3.9 no longer supports KOBIL MS8b SDKs for Apps, which required to change http session in the course of login or activation. Previous versions of SSMS tracked those sessions in a replicated hash map because of this. SSMS-3.9 has been optimized with respect to KOBIL Master Controller SDK and the replicated hash map has been removed.  |
| [MUL-2811](https://documentation.kobil.com/jira/browse/MUL-2811?src=confmacro) | [Support of DNS\_PING for dockerized deployments](https://documentation.kobil.com/jira/browse/MUL-2811?src=confmacro) | *   SSMS uses \`dns.DNS\_PING\` functionality of jgroups to form a cluster and no longer \`ssms-gossip-router\` , when deployed to Kubernetes. This avoids Jgroups gossip router issues that could cause the cluster to split if restarted in the wrong order.<br>*   Changes to configmap \`communication.xml\` will now lead to restarts of \`ssms-mgt\`and \`ssms-svc\` pods. |
| [MUL-2812](https://documentation.kobil.com/jira/browse/MUL-2812?src=confmacro) | [Track IP addresses for special events](https://documentation.kobil.com/jira/browse/MUL-2812?src=confmacro) | Now SSMS stores the IP-address of an AST device during activation.  <br>This IP-address is displayed in the SSMS GUI at the following places:<br><br>*   'ASM Devices View', see new column 'Activation IP'.<br>*   'ASM Reporting View', see link to 'Device Information'.<br><br>This IP-address can also be requested via the ASM SVC SOAP method 'getDeviceInfo', see new attribute 'activationIp' in AsmDeviceInfo object.<br><br>Additionally SSMS now adds the IP-address to certain DeviceEvents which can be requested via ASM SVC SOAP methods 'pollDeviceEvents' and 'pollAllDeviceEvents'.  <br>The following DeviceEvents are extended:<br><br>*   DEVICE\_ACTIVATION<br>*   DEVICE\_REACTIVATION<br>*   DEVICE\_ON<br>*   TRANSACTION\_SENT<br>*   TRANSACTION\_RESULT\_READY<br>*   SET\_PROPERTY<br>*   DEVICE\_OFF<br><br>In addition SSMS now adds the IP-address (if available) to the TransactionResult of method 'getTransactionResultEx'.<br><br>Finally the IP-address was added to the relevant ASM reporting entries as part of the details column. |

[4 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.9.250221%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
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

[11 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%2C+%22SSMS-3.8.250207%22%2C+%22SSMS-3.9.250221%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%2C+%22SSMS-3.7.221011%22%2C%22SSMS-3.7.221031%22%2C+%22SSMS-3.7.221104%22%2C+%22SSMS-3.7.230116%22%2C+%22SSMS-3.7.230510%22%2C+%22SSMS-3.7.230831%22%2C+%22SSMS-3.7.231218%22%2C+%22SSMS-3.8.231124%22%2C+%22SSMS-3.7.240315%22%2C+%22SSMS-3.8.240328%22%2C+%22SSMS-3.7.240503%22%2C+%22SSMS-3.8.240508%22%2C+%22SSMS-3.8.240621%22%2C+%22SSMS-3.8.240830%22%2C+%22SSMS-3.8.241108%22%2C+%22SSMS-3.8.250207%22%2C+%22SSMS-3.9.250221%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc++++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2830](https://documentation.kobil.com/jira/browse/MUL-2830?src=confmacro) | [Improve searching for versions during verification of Offline-OTP](https://documentation.kobil.com/jira/browse/MUL-2830?src=confmacro) | The performance of OTP-verification was improved. If the client uses a higher app version than is stored at the device in database, the OTP-verification for this version will fail. SSMS then tries to verify the OTP against higher versions of this app (if available).  <br>SSMS started with the next higher version. Often the verification finally succeeded, when the highest version was processed. So all versions inbetween were verified, but failed. As an improvement the order of versions to check was reversed. SSMS now starts with the highest version number. |
| [MUL-2861](https://documentation.kobil.com/jira/browse/MUL-2861?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2861?src=confmacro) | The installer delivers JAVA (version 1.8 Update 441).  <br>The installer delivers a new Tomcat (version 9.0.100) for CU and SSMS. |
| [MUL-2862](https://documentation.kobil.com/jira/browse/MUL-2862?src=confmacro) | [SSMS 3.9: Update 3rd party libraries](https://documentation.kobil.com/jira/browse/MUL-2862?src=confmacro) | Update 3rd party libraries to fix vulnerabilities. |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.9.250221%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++&src=confmacro)