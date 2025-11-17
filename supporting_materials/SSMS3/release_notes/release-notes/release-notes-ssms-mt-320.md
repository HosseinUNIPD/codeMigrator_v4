# Release Notes SSMS-MT 3.2.0

*   [Summary](#summary)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is the first release of SSMS Multi-Tenant. 

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-965](https://documentation.kobil.com/jira/browse/MUL-965?src=confmacro) | [Remove MySQL driver jar from Docker build](https://documentation.kobil.com/jira/browse/MUL-965?src=confmacro) |     |
| [MUL-1020](https://documentation.kobil.com/jira/browse/MUL-1020?src=confmacro) | [Shorten NodeID when PodName is long](https://documentation.kobil.com/jira/browse/MUL-1020?src=confmacro) |     |
| [MUL-1029](https://documentation.kobil.com/jira/browse/MUL-1029?src=confmacro) | [SQL Code Style](https://documentation.kobil.com/jira/browse/MUL-1029?src=confmacro) |     |
| [MUL-1080](https://documentation.kobil.com/jira/browse/MUL-1080?src=confmacro) | [Add support for case insensitive for getting and setting fields for advanced and IAM settings through SOAP](https://documentation.kobil.com/jira/browse/MUL-1080?src=confmacro) |     |
| [MUL-1095](https://documentation.kobil.com/jira/browse/MUL-1095?src=confmacro) | [Oracle collation support for case insensitive tenantId](https://documentation.kobil.com/jira/browse/MUL-1095?src=confmacro) |     |
| [MUL-1096](https://documentation.kobil.com/jira/browse/MUL-1096?src=confmacro) | [SOM must be part of SSMS Installer Release](https://documentation.kobil.com/jira/browse/MUL-1096?src=confmacro) |     |
| [MUL-1098](https://documentation.kobil.com/jira/browse/MUL-1098?src=confmacro) | [SSMS-MT-3.2.0 Release](https://documentation.kobil.com/jira/browse/MUL-1098?src=confmacro) |     |
| [MUL-1108](https://documentation.kobil.com/jira/browse/MUL-1108?src=confmacro) | [Documentation Oracle Collation Setup](https://documentation.kobil.com/jira/browse/MUL-1108?src=confmacro) |     |
| [MUL-1109](https://documentation.kobil.com/jira/browse/MUL-1109?src=confmacro) | [Feature "Support Asm Offline Clients" shall be always turned on.](https://documentation.kobil.com/jira/browse/MUL-1109?src=confmacro) |     |
| [MUL-1115](https://documentation.kobil.com/jira/browse/MUL-1115?src=confmacro) | [Inner dev testing for initial installation of SSMS at all supported DB and check DB-Migration tool.](https://documentation.kobil.com/jira/browse/MUL-1115?src=confmacro) |     |

[10 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.2.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1081](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) | [Modules Advanced Settings adjustment for Tenant](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.0 |
| [MUL-1116](https://documentation.kobil.com/jira/browse/MUL-1116?src=confmacro) | [Hsql tests are failing on create table process](https://documentation.kobil.com/jira/browse/MUL-1116?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1153](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) | [CU: Incorrect error message when misconfigured Database credentials](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1156](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) | [There must only be one eviction call inside KernelTenant.update2ndLayerCache](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1157](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) | [Currently used log4j2 has known issues, so we should update to newest version](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1159](https://documentation.kobil.com/jira/browse/MUL-1159?src=confmacro) | [Auditing Object names shall be consistent](https://documentation.kobil.com/jira/browse/MUL-1159?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1160](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) | [Missing localization in tenants view](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1161](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) | [Jgroups communication becomes unstable after addTenant](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1164](https://documentation.kobil.com/jira/browse/MUL-1164?src=confmacro) | [Headless CU cannot migrate with certain passwords](https://documentation.kobil.com/jira/browse/MUL-1164?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1165](https://documentation.kobil.com/jira/browse/MUL-1165?src=confmacro) | [There is different user's credentials between database setup screen and "Database Administrator Credential" popup dialog.](https://documentation.kobil.com/jira/browse/MUL-1165?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1168](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) | [SVM Issuer Certificate in KernelAuditing and Log](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1170](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) | [Localization files for DE and Eng have different count of entries.](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1171](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) | [There weren't set localization values for the field MESSAGE\_DATA\_RETRIEVAL\_FAILED = "view.tenants.error.dataRetrievalFailed";](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1175](https://documentation.kobil.com/jira/browse/MUL-1175?src=confmacro) | [CU fails with Nullpointer when driver: field is empty or missing.](https://documentation.kobil.com/jira/browse/MUL-1175?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1178](https://documentation.kobil.com/jira/browse/MUL-1178?src=confmacro) | [Asm Push Notification: Key stores contains too many certificates](https://documentation.kobil.com/jira/browse/MUL-1178?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1179](https://documentation.kobil.com/jira/browse/MUL-1179?src=confmacro) | [too long to open Push Notification Configuration dialog](https://documentation.kobil.com/jira/browse/MUL-1179?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1180](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) | [SSMS CU catches unexpected exception while performing configuration tasks](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1181](https://documentation.kobil.com/jira/browse/MUL-1181?src=confmacro) | [kernel soap traces passwords during tenant creation](https://documentation.kobil.com/jira/browse/MUL-1181?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1184](https://documentation.kobil.com/jira/browse/MUL-1184?src=confmacro) | [OneApp4All Apple Push Notification not working](https://documentation.kobil.com/jira/browse/MUL-1184?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1187](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) | [SSMS CU Exception in thread "main" - backup of communication.xml failed](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1189](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) | [KernelManagementWs.addOperator(...) traces passwords](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1198](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) | [The module lib-devicesimulator-1.3.2-mt has wrong name convention not like for other modules.](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1201](https://documentation.kobil.com/jira/browse/MUL-1201?src=confmacro) | [Push notification via APNS fails with NullPointerException](https://documentation.kobil.com/jira/browse/MUL-1201?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1205](https://documentation.kobil.com/jira/browse/MUL-1205?src=confmacro) | [Need to prepare an UnitTest for the method createDeviceHello()](https://documentation.kobil.com/jira/browse/MUL-1205?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1254](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) | [Improvements for IAM-based SSMS UI login](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 |

[31 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.1%22%2C+%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-817](https://documentation.kobil.com/jira/browse/MUL-817?src=confmacro) | [There are a lot of not named constraints into the database. Need to set correct names for each type of database constraint.](https://documentation.kobil.com/jira/browse/MUL-817?src=confmacro) |     |     |
| [MUL-1037](https://documentation.kobil.com/jira/browse/MUL-1037?src=confmacro) | [ABSSync: No validation for suspended/Passive tenant](https://documentation.kobil.com/jira/browse/MUL-1037?src=confmacro) |     | IBB.Prio3 |
| [MUL-1050](https://documentation.kobil.com/jira/browse/MUL-1050?src=confmacro) | [SSMS ABS Sync creates Span for each request.](https://documentation.kobil.com/jira/browse/MUL-1050?src=confmacro) |     |     |
| [MUL-1067](https://documentation.kobil.com/jira/browse/MUL-1067?src=confmacro) | [Thousands of "Preparing PN failed" INFO message](https://documentation.kobil.com/jira/browse/MUL-1067?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.1 |
| [MUL-1069](https://documentation.kobil.com/jira/browse/MUL-1069?src=confmacro) | [A database timeout occurs in CU](https://documentation.kobil.com/jira/browse/MUL-1069?src=confmacro) |     |     |
| [MUL-1088](https://documentation.kobil.com/jira/browse/MUL-1088?src=confmacro) | [Test latest DBMigration Tool with TSENext-MT DB Dump](https://documentation.kobil.com/jira/browse/MUL-1088?src=confmacro) |     |     |
| [MUL-1089](https://documentation.kobil.com/jira/browse/MUL-1089?src=confmacro) | [Kernel IAM Settings view is not showing on UI](https://documentation.kobil.com/jira/browse/MUL-1089?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1090](https://documentation.kobil.com/jira/browse/MUL-1090?src=confmacro) | [SOM db migration issue](https://documentation.kobil.com/jira/browse/MUL-1090?src=confmacro) |     |     |
| [MUL-1105](https://documentation.kobil.com/jira/browse/MUL-1105?src=confmacro) | [HTTP 401: if there is no default-tenant in the system.](https://documentation.kobil.com/jira/browse/MUL-1105?src=confmacro) |     |     |
| [MUL-1107](https://documentation.kobil.com/jira/browse/MUL-1107?src=confmacro) | [Trunk SSMS DB Migration script ASM\_31\_32 not executed during SSMS-3.1.1](https://documentation.kobil.com/jira/browse/MUL-1107?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1111](https://documentation.kobil.com/jira/browse/MUL-1111?src=confmacro) | [Regression: Headless CU does not write some required VM flags](https://documentation.kobil.com/jira/browse/MUL-1111?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1113](https://documentation.kobil.com/jira/browse/MUL-1113?src=confmacro) | [Issue when fetching AppBundle via SOAP call](https://documentation.kobil.com/jira/browse/MUL-1113?src=confmacro) |     |     |
| [MUL-1114](https://documentation.kobil.com/jira/browse/MUL-1114?src=confmacro) | [ssms-app-configuration has broken tests](https://documentation.kobil.com/jira/browse/MUL-1114?src=confmacro) |     |     |
| [MUL-1117](https://documentation.kobil.com/jira/browse/MUL-1117?src=confmacro) | [There is missing the SQL comment in some files, like these once: 150->152, 151->152 and initial installation files too.](https://documentation.kobil.com/jira/browse/MUL-1117?src=confmacro) |     |     |
| [MUL-1118](https://documentation.kobil.com/jira/browse/MUL-1118?src=confmacro) | [ORACLE SSMS 150-151 has the exeption when the index name IX\_KERNEL\_TENANTS\_TID was being removed](https://documentation.kobil.com/jira/browse/MUL-1118?src=confmacro) |     |     |
| [MUL-1120](https://documentation.kobil.com/jira/browse/MUL-1120?src=confmacro) | [SSMS 2.8.6 -> 3.2 migration issue](https://documentation.kobil.com/jira/browse/MUL-1120?src=confmacro) |     |     |
| [MUL-1124](https://documentation.kobil.com/jira/browse/MUL-1124?src=confmacro) | [There are some broken IT tests for the module ASM and the module KERNEL too.](https://documentation.kobil.com/jira/browse/MUL-1124?src=confmacro) |     |     |
| [MUL-1126](https://documentation.kobil.com/jira/browse/MUL-1126?src=confmacro) | [DB-Migration: There are index mistakes at CONFIG\_NODE, CONFIG\_TEMPLATES and SOM\_REPORTING tables.](https://documentation.kobil.com/jira/browse/MUL-1126?src=confmacro) |     |     |
| [MUL-1127](https://documentation.kobil.com/jira/browse/MUL-1127?src=confmacro) | [DB-Migration: The table KERNEL\_X509CERTIFICATES\_EXT has different structure between initial installation and using DB-Migration 2.8->3.2](https://documentation.kobil.com/jira/browse/MUL-1127?src=confmacro) |     |     |
| [MUL-1128](https://documentation.kobil.com/jira/browse/MUL-1128?src=confmacro) | [DB-Migration: There are some tables which have different structure for constraints between initial installation and using DB-Migration 2.8->3.2](https://documentation.kobil.com/jira/browse/MUL-1128?src=confmacro) |     |     |
| [MUL-1129](https://documentation.kobil.com/jira/browse/MUL-1129?src=confmacro) | [Oracle 2.8.6 -> 3.2 migration full comparison](https://documentation.kobil.com/jira/browse/MUL-1129?src=confmacro) |     |     |
| [MUL-1132](https://documentation.kobil.com/jira/browse/MUL-1132?src=confmacro) | [AddPushConfigurationEx not get password](https://documentation.kobil.com/jira/browse/MUL-1132?src=confmacro) |     |     |

[22 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.2.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++&src=confmacro)