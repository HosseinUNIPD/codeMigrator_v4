# Release Notes SSMS 3.7.220425

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.220425 |
| Release date | 25.04.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   Installer<br>*   Module som |

# Summary

This is a minor update to SSMS 3.6.220419. Please refer to Release notes section for what has been changed to the ssms-charts.

> [!WARNING]
> SSMS 3 supports docker-based as well as installer-based installations. Respective components, like charts, images or installer, may develop independently with respect to their hotfix version. KOBIL decided to introduce versioned SSMS configurations to provide clearer overview. The version of an SSMS configuration is provided in the form '<major>.<minor>.<yymmdd>. It describes the latest versions of all relevant components at the day, the configuration is released. Whenever at least one of the contained components is released, a new configuration is released as well. This also means that not all components need to have an update.
> The section Configuration will list out all relevant components for docker-based installation as well as for installer-based. Updated components are marked respectively. As docker based installations do not support module updates, provided images will always contain the latest modules available.

# Configuration

**Previous configuration: [SSMS 3.6.220419](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=101418630)**

## Docker-based installation

| Component | Version | Changed |
| --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.1** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.1** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.1** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | kobilsystems.azurecr.io/ssms/gossip:4.2.20 |     |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.1** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.1** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | **3.7.0** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.0** | **3.7.0** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | **3.7.0** | **3.7.0** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| asm | **3.7.2** | **3.7.2** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | **3.7.0** | **3.7.0** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| secovid | **3.7.0** | **3.7.0** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| som | **3.7.0** | **3.7.0** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

# Required Environment 

## Operating System

|     |     |
| --- | --- |
| Kubernetes |     |
| Open Shift |     |
| Linux | *   Redhat Enterprise Linux 7.9 - 64 Bit<br>*   Redhat Enterprise Linux 8.4 - 64 Bit |
| Windows | *   Microsoft Server 2019 - 64 Bit<br>*   Microsoft Server 2016 - 64 Bit |

## Relational Database Management System

|     |     |
| --- | --- |
| Oracle | *   Oracle 19c - compatibility mode 19.0.0  <br>*   Oracle 12c Release 2 - compatibility mode 12.2.0 |
| MySQL | *   MySQL 5.7<br>*   MySQL 8.0 |
| MS SQL Server | *   Microsoft SQL-Server 2016<br>*   Microsoft SQL-Server 2019 |
| PostgreSQL | *   postgreSQL 13.4 |

# Pre-update steps

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.220425%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1989](https://documentation.kobil.com/jira/browse/MUL-1989?src=confmacro) | [Support Push-Notification for iOS flutter Apps using Google FCM](https://documentation.kobil.com/jira/browse/MUL-1989?src=confmacro) | iOS Apps build on Flutter SDK require that push notifications are sent via Google FCM and contain a notification part in addition to the data part. This ensures that iOS can render the message, if required. <br><br>Apps generally control destination push provider by adding prefixes to the push token ("APN:" for Apple APNS, "FCM:" for Google FCM, "HPK:" for Huawei Push Service). A new prefix "FCMF:" has been introduced to signal that SSMS shall send to Google FCM *and* add additional notification part to the message.  |
| [MUL-2056](https://documentation.kobil.com/jira/browse/MUL-2056?src=confmacro) | [Ref-3.7: Implement JMX-counters for PushNotifications](https://documentation.kobil.com/jira/browse/MUL-2056?src=confmacro) | New JMX-counters in SoapSvcMonitoring:<br><br>1.  SendPushNotification: Number of push notifications, which were triggered with a call to SOAP-method sendPushNotification.<br>2.  SendPushForTransactionOrDisplayMessage: Number of push notifications, which were triggered after a transaction / displayMessage was started.<br>3.  SendPushToApns: Number of push notifications, which SSMS tried to send to APNS.<br>4.  SendPushToGoogle: Number of push notifications, which SSMS tried to send to Google.<br>5.  SendPushToHuawei: Number of push notifications, which SSMS tried to send to Huawei.<br>6.  RemovePushToken: Number of push tokens, which were removed from database, because push server did not accept them. |
| [MUL-2060](https://documentation.kobil.com/jira/browse/MUL-2060?src=confmacro) | [Ref-3.7: JMX-values for QrCodeLogin](https://documentation.kobil.com/jira/browse/MUL-2060?src=confmacro) | SSMS provides new JMX values covering the feature QrCodeLogin. The values can be found under SoapSvcMonitoring (requestLoginNonce) and under AstProtocolMonitoring (qrCodeLogin\_Success, qrCodeLogin\_Timeout, qrCodeLogin\_NonceUnknown). |
| [MUL-2062](https://documentation.kobil.com/jira/browse/MUL-2062?src=confmacro) | [Updated Java and Tomcat Runtimes](https://documentation.kobil.com/jira/browse/MUL-2062?src=confmacro) | The installer provides<br><br>*   JRE 1.8 Update 321<br>*   Tomcat 9.0.60 |

[4 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.220425%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++&src=confmacro)

# Known Issues

| key | summary | customfield\_10503 |
| --- | --- | --- |
| Jira project doesn't exist or you don't have permission to view it.<br><br>[View these issues in Jira](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro) |     |     |

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1802](https://documentation.kobil.com/jira/browse/MUL-1802?src=confmacro) | [Error message is not displayed while a signer with policy try to be removed](https://documentation.kobil.com/jira/browse/MUL-1802?src=confmacro) | update ticket |
| [MUL-1988](https://documentation.kobil.com/jira/browse/MUL-1988?src=confmacro) | [Automatic creation of range partitions for table asm\_reporting](https://documentation.kobil.com/jira/browse/MUL-1988?src=confmacro) | According to a missing partition for the DB table asm\_reporting it is not possible to write reports to database. In some scenarios ASM sessions can fail, especially in the course of TMS message processing.<br><br>### Workaround:<br><br>The missing partitions can be created with the following SQL statement:<br><br>```<br>ALTER TABLE asm_reporting ADD PARTITION P13 VALUES LESS THAN (TO_DATE('01-01-2022','DD-MM-YYYY'));<br>ALTER TABLE asm_reporting ADD PARTITION P14 VALUES LESS THAN (TO_DATE('01-02-2022','DD-MM-YYYY'));<br>ALTER TABLE asm_reporting ADD PARTITION P15 VALUES LESS THAN (TO_DATE('01-03-2022','DD-MM-YYYY'));<br>```<br><br>These statements can be executed while SSMS is running.<br><br>The work-around will manually allocate three additional partitions to cover until 1st March, 2022. Please make sure to update to a newer and fixed SSMS version until then. |
| [MUL-1993](https://documentation.kobil.com/jira/browse/MUL-1993?src=confmacro) | [SSMS(k8s) 3.4.1 and 3.6 fails accessing existing ssms database created using installer based SSMS](https://documentation.kobil.com/jira/browse/MUL-1993?src=confmacro) | Migrating installer based SSMS to K8s based SSMS, SSMS try to find CSR file but it is already deleted on Database.  Therefore we implement code to skip that control in K8s based installation and continue with existing CA cert + CACV cert that comes from old database.   |
| [MUL-1995](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | [Hotfix for CVE-2021-44228, CVE-2021-45046 and CVE-2021-45105 (log4j2)](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | Critical vulnerabilities were found in SSMS's 3rd-party-library log4j (see [https://logging.apache.org/log4j/2.x/security.html](https://logging.apache.org/log4j/2.x/security.html)).<br><br>### Workaround: <br><br>For older versions these are the possible workaround solutions:<br><br>*   CVE-2021-44228 can be worked around by either removing class JndiLookup.class from all instances of log4j2.<version>.jar or by setting parameter "-Dlog4j2.formatMsgNoLookups=false".<br>*   CVE-2021-45046 is a modification of CVE-2021-44228 that does not require that the attacker can control the log message. Instead, an attacker who can control thread context maps (MDC), would be able to inject JNDI-Lookups, which are already defined in the pattern layout of the messages. This basically weakens the approach to set "-Dlog4j2.formatMsgNoLookups=false", as this only covers the message itself. KOBIL confirms that all values that are expanded from thread context maps, are either not controllable by the attacker at all (e.g. nodeType) or are sufficiently verified, so that they cannot contain any active expressions (e.g. traceContext, sessionId). I.e. this variation of the attack cannot be mounted. <br>*   CVE-2021-45105 constitutes a DoS attack. An attacker that can control (thread) context maps can mount this attack by introducing an endless recursion. KOBIL confirms that value checking sufficiently counters this attack. An attacker is not able to inject active expressions into the log stream. |
| [MUL-2001](https://documentation.kobil.com/jira/browse/MUL-2001?src=confmacro) | [Request to create sdk config using subtenant](https://documentation.kobil.com/jira/browse/MUL-2001?src=confmacro) | It was not possible to create the sdk config request by sutenant. This is because the truststore PEM file uploaded from ssms-gui in create app bundle view, is not used during "Do Request" action button. Also we noticed that "Do Request" action validates the server certificate chain and for some customers setup the server certificate chain is not complete and due to this it gives error. This has been fixed, now ssms use the uploaded truststore PEM, if it is present.<br><br>### Workaround:<br><br>For earlier SSMS version, these are the possible workaround solutions, use any one of these to resolve this error:<br><br>*   Store ssms-ca password in License Management view using master tenant, so that subtenant does not need to request for sdk config and can simply download it.<br>*   SSMS server should respond with complete certificate chain during handshake.<br>*   Upload intermediate and root certificate into SVM issuer certificate OR JRE ssmsca.cert, so that when ssms validates server certificate chain, it could do it successfully. |
| [MUL-2002](https://documentation.kobil.com/jira/browse/MUL-2002?src=confmacro) | [DB migration - rebuild of index throws exception](https://documentation.kobil.com/jira/browse/MUL-2002?src=confmacro) | Certain situations led to failures when rebuilding an index. These failures are now properly handled by the migration scripts. Fix is applied to the following migration scripts: <br><br>*   ORACLE\_SVM\_153\_154<br>*   ORACLE\_ASM\_156\_157 |
| [MUL-2006](https://documentation.kobil.com/jira/browse/MUL-2006?src=confmacro) | [Minor UI issue in Secovid -> User view](https://documentation.kobil.com/jira/browse/MUL-2006?src=confmacro) | SSMS did not show an error message, when trying to create a soft token, while no user is selected. After fix, user is informed if no user is selected. |
| [MUL-2007](https://documentation.kobil.com/jira/browse/MUL-2007?src=confmacro) | [SVM View->UserCertificate->Unassign Certificate: No error message for empty selection](https://documentation.kobil.com/jira/browse/MUL-2007?src=confmacro) | SSMS did not show an error message, when clicking on unassign certificate while no certificate is selected. Now the issue is solved. |
| [MUL-2010](https://documentation.kobil.com/jira/browse/MUL-2010?src=confmacro) | [ASM ->Tokens -> Added signers are not shown immediately because view is not reloaded properly](https://documentation.kobil.com/jira/browse/MUL-2010?src=confmacro) | Adding a signer did not update the view. Previously we need to reload the view manually in the browser. Now the issue is fixed. |
| [MUL-2012](https://documentation.kobil.com/jira/browse/MUL-2012?src=confmacro) | [ASM -> Versions -> Removing checksum from a version does not properly reload the view](https://documentation.kobil.com/jira/browse/MUL-2012?src=confmacro) | When removing checksum from a version, the view was not properly reloaded and user have to reload the page manually. After fix, it automatically reloaded. |
| [MUL-2013](https://documentation.kobil.com/jira/browse/MUL-2013?src=confmacro) | [ASM-> Versions -> Version Update Assignment for a Firmware version that has no ref-version leads to unexpected error](https://documentation.kobil.com/jira/browse/MUL-2013?src=confmacro) | Creating an update assignment for an AST version of type Firmware, where there is no ref version defined, leads to java script error. This error is prevented with fix so empty selectbox is shown now. |
| [MUL-2014](https://documentation.kobil.com/jira/browse/MUL-2014?src=confmacro) | [ASM -> Versions -> Push Notification view is not always properly updated after changes](https://documentation.kobil.com/jira/browse/MUL-2014?src=confmacro) | Push Notification Configuration view is not always properly updated, when removing or editing a Push Notification Configuration. Please manually reload the view. |
| [MUL-2016](https://documentation.kobil.com/jira/browse/MUL-2016?src=confmacro) | [Upgrade database drivers](https://documentation.kobil.com/jira/browse/MUL-2016?src=confmacro) | Upgrade database drivers to the following versions:<br><br>*   ORACLE database driver to version 19.13.0.0.1.<br>*   MSSQL database driver to version 9.4.1.jre8.<br>*   MYSQL database driver to version 8.0.28. |
| [MUL-2018](https://documentation.kobil.com/jira/browse/MUL-2018?src=confmacro) | [Error on get master tenant data during migration](https://documentation.kobil.com/jira/browse/MUL-2018?src=confmacro) | Review is done  |
| [MUL-2023](https://documentation.kobil.com/jira/browse/MUL-2023?src=confmacro) | [Update base images](https://documentation.kobil.com/jira/browse/MUL-2023?src=confmacro) | Linux base image has been updated for the following images due to known vulnerabilities<br><br>*   ssms-mgt<br>*   ssms-svc<br>*   ssms-cu<br>*   jgroups-gossip-router<br><br>Additionally, JRE and Tomcat versions have been update to:<br><br>*   JRE 8u322<br>*   Tomcat 9.0.60 |
| [MUL-2032](https://documentation.kobil.com/jira/browse/MUL-2032?src=confmacro) | [Ref-3.7: Enhance security configuration of SSMS / Tomcat 9](https://documentation.kobil.com/jira/browse/MUL-2032?src=confmacro) | SSMS now sets the following security headers according to OWASP recommendations.<br><br>*   Content-Security-Policy<br>*   Refferer-Policy<br>*   Permissions-Policy |
| [MUL-2041](https://documentation.kobil.com/jira/browse/MUL-2041?src=confmacro) | [Updated library dependencies to avoid vulnerabilities in certain grpc implementations](https://documentation.kobil.com/jira/browse/MUL-2041?src=confmacro) | Updated library dependencies because of known vulnerabilities |
| [MUL-2045](https://documentation.kobil.com/jira/browse/MUL-2045?src=confmacro) | [JGroups binds to wrong LAN adapter](https://documentation.kobil.com/jira/browse/MUL-2045?src=confmacro) | An update to the 3rd-party tool JGroups made the selection of the LAN-adapter more strict and can lead to SSMS nodes, which cannot communicate to each other. As a consequence nodes are marked as 'offline' in SSMS-GUI.  <br>It is strongly recommended to not use the setting "Any" for LAN-adapter in view 'Connections' of ConfigurationUtility (even if there is only one LAN-adapter on the regarding machine!). Select the LAN-adapter, which shall be used for communication between the SSMS nodes.  <br>If the communication between SSMS nodes still fails, set following JVM command line argument: -Djgroups.bind\_addr=<IP of the LAN adapter>.  <br>Please configure this in ConfigurationUtility. Direct configuration of 'lax.nl.java.option.additional' in file {{<installdir>\\SSMS.lax }}needs to be restored after each deployment. |
| [MUL-2048](https://documentation.kobil.com/jira/browse/MUL-2048?src=confmacro) | [Fix vulnerabilities in third-party dependencies](https://documentation.kobil.com/jira/browse/MUL-2048?src=confmacro) | Resolved known vulnerabilities that were found in 3rd-party dependencies. |
| [MUL-2050](https://documentation.kobil.com/jira/browse/MUL-2050?src=confmacro) | [Ref-3.7: Query with full table access is fired on view Device Properties](https://documentation.kobil.com/jira/browse/MUL-2050?src=confmacro) | The logic to load data for the GUI view "ASM–Properties–Device Properties" was adjusted to be similar to other views. This improves performance and avoids unnecessary communication to database. |
| [MUL-2052](https://documentation.kobil.com/jira/browse/MUL-2052?src=confmacro) | [Ref-3.7: Improve IosPushNotificationSender](https://documentation.kobil.com/jira/browse/MUL-2052?src=confmacro) | The SSMS logic to send iOS push notifications was improved. When SSMS sent a push notification but did not receive an answer the according thread was never released. This issue is fixed by a timeout which limits the time how long SSMS waits for response. Be aware that for all push notifications with response timeout failure a WARN message is written in the log file. Nevertheless push notification can be successfully sent to the device after some time. If there is a response by APNS after the timeout SSMS will log a message in DEBUG level. |
| [MUL-2053](https://documentation.kobil.com/jira/browse/MUL-2053?src=confmacro) | [Ref-3.7: Make SocketTimeout configurable for all push notification senders](https://documentation.kobil.com/jira/browse/MUL-2053?src=confmacro) | A new configuration parameter (ASM -> AdvancedSettings -> Push Notification Socket Timeout) was introduced to set up the time SSMS waits for an answer from the push servers. |
| [MUL-2057](https://documentation.kobil.com/jira/browse/MUL-2057?src=confmacro) | [SSMS fails on pollAllDeviceEvents when a TMS was processed to a user who has an active device that never logged in](https://documentation.kobil.com/jira/browse/MUL-2057?src=confmacro) | AsmServiceWs.pollAllDeviceEvents can fail with a NullPointerException, when a TMS message times out or fails that was sent to a user (leaving out astDeviceId). In this case no valid astDeviceId exists and therefore the following fields cannot be set in the event: <br><br>*   clientOsVersion<br>*   clientRisks<br>*   clientTypeName<br>*   sdkVersion |
| [MUL-2058](https://documentation.kobil.com/jira/browse/MUL-2058?src=confmacro) | [Ref-3.7: Improve SetPropertyV2](https://documentation.kobil.com/jira/browse/MUL-2058?src=confmacro) | When properties of type INTEGER and DATE shall be set, the SSMS validates the provided values more strictly. SSMS accepts only the date formats "YYYY-MM-DD hh:mm:ss" and "YYYY-MM-DD" and a delivered INTEGER must have a length of 4 bytes. |
| [MUL-2059](https://documentation.kobil.com/jira/browse/MUL-2059?src=confmacro) | [Ref-3.7: SetProperty does not support date format YYYY-MM-DD](https://documentation.kobil.com/jira/browse/MUL-2059?src=confmacro) | SSMS now supports the formats <YYYY-MM-DD> and <YYYY-MM-DD HH:MM:SS> |
| [MUL-2063](https://documentation.kobil.com/jira/browse/MUL-2063?src=confmacro) | [ASM -> Versions-Update -> Assign Version-Update for Firmware are not shown](https://documentation.kobil.com/jira/browse/MUL-2063?src=confmacro) | The newly added record was not displayed on GUI for Firmware versions. After fix, it is also possible for Firmware versions too. |
| [MUL-2064](https://documentation.kobil.com/jira/browse/MUL-2064?src=confmacro) | [Ref-3.7: Menu not automatically rendered after database creation](https://documentation.kobil.com/jira/browse/MUL-2064?src=confmacro) | The menu has not automatically been rendered again after the database was created. As a result several tabs require a browser refresh to be available.  |
| [MUL-2065](https://documentation.kobil.com/jira/browse/MUL-2065?src=confmacro) | [Ref-3.7: Connection view shows a blank page](https://documentation.kobil.com/jira/browse/MUL-2065?src=confmacro) | This issue has only occurred in cluster environments, where one of the reference nodes was configured to provide AJP protocol endpoint. Adding a new node to such a cluster configuration led to a blank page in connection view. |
| [MUL-2069](https://documentation.kobil.com/jira/browse/MUL-2069?src=confmacro) | [Disable 'Remove Checksum Icon' for non registered App Version](https://documentation.kobil.com/jira/browse/MUL-2069?src=confmacro) | Version view, non Registered App version cannot have any checksum. But from the action User can try to delete it. With fix, remove checksum button is disabled and user can only remove checksum if it exists. |
| [MUL-2078](https://documentation.kobil.com/jira/browse/MUL-2078?src=confmacro) | [SetPIN fails in GlobalPinMode if the mode was configured per AppVersion (and not in ASM Advanced Settings)](https://documentation.kobil.com/jira/browse/MUL-2078?src=confmacro) | When using AsmManagementWs#setPin to set a user global pin, SSMS falsely checked that you enabled Global PIN mode in AsmAdvancedSettings. This is not correct, if Global PIN mode was enabled on ASM version level instead of advanced settings. This check has been removed. |
| [MUL-2082](https://documentation.kobil.com/jira/browse/MUL-2082?src=confmacro) | [Advanced Settings of MASTER tenant are reset on redeploy](https://documentation.kobil.com/jira/browse/MUL-2082?src=confmacro) | While re-deploying SSMS application, Advanced settings were read from meta config, wrapped into an XML and stored into the database. I.e Advanced settings were not merged with the settings which it was already found in the database. This problem has been solved by combining settings from meta config and database. |

[31 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.220425%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++&src=confmacro)