# Release Notes SSMS-MT 3.2.1

*   [Summary](#summary)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is the first release of SSMS Multi-Tenant. 

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-777](https://documentation.kobil.com/jira/browse/MUL-777?src=confmacro) | [Provide custom trust store with SOAP createAppBundle(...)](https://documentation.kobil.com/jira/browse/MUL-777?src=confmacro) |     |
| [MUL-1018](https://documentation.kobil.com/jira/browse/MUL-1018?src=confmacro) | [Headless CU should overwrite unencrypted values in MetaConfig when using ConfigMap](https://documentation.kobil.com/jira/browse/MUL-1018?src=confmacro) |     |
| [MUL-1019](https://documentation.kobil.com/jira/browse/MUL-1019?src=confmacro) | [Externalize SSMS Gossip Router](https://documentation.kobil.com/jira/browse/MUL-1019?src=confmacro) |     |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.2.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1081](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) | [Modules Advanced Settings adjustment for Tenant](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.0 |
| [MUL-1116](https://documentation.kobil.com/jira/browse/MUL-1116?src=confmacro) | [Hsql tests are failing on create table process](https://documentation.kobil.com/jira/browse/MUL-1116?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1153](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) | [CU: Incorrect error message when misconfigured Database credentials](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1159](https://documentation.kobil.com/jira/browse/MUL-1159?src=confmacro) | [Auditing Object names shall be consistent](https://documentation.kobil.com/jira/browse/MUL-1159?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1160](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) | [Missing localization in tenants view](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1161](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) | [Jgroups communication becomes unstable after addTenant](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1165](https://documentation.kobil.com/jira/browse/MUL-1165?src=confmacro) | [There is different user's credentials between database setup screen and "Database Administrator Credential" popup dialog.](https://documentation.kobil.com/jira/browse/MUL-1165?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1168](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) | [SVM Issuer Certificate in KernelAuditing and Log](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1170](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) | [Localization files for DE and Eng have different count of entries.](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1171](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) | [There weren't set localization values for the field MESSAGE\_DATA\_RETRIEVAL\_FAILED = "view.tenants.error.dataRetrievalFailed";](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1180](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) | [SSMS CU catches unexpected exception while performing configuration tasks](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1187](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) | [SSMS CU Exception in thread "main" - backup of communication.xml failed](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1189](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) | [KernelManagementWs.addOperator(...) traces passwords](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1198](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) | [The module lib-devicesimulator-1.3.2-mt has wrong name convention not like for other modules.](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1205](https://documentation.kobil.com/jira/browse/MUL-1205?src=confmacro) | [Need to prepare an UnitTest for the method createDeviceHello()](https://documentation.kobil.com/jira/browse/MUL-1205?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1209](https://documentation.kobil.com/jira/browse/MUL-1209?src=confmacro) | [AsmVersion - Integrity check - wrong German translation](https://documentation.kobil.com/jira/browse/MUL-1209?src=confmacro) |     | SSMS-3.2.1 |
| [MUL-1254](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) | [Improvements for IAM-based SSMS UI login](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1410](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) | [Pod might fail to rejoin JGroups cluster when restarting](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) |     | SSMS-3.2.1, SSMS-3.3.0 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 |

[24 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.1%22%2C+%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1079](https://documentation.kobil.com/jira/browse/MUL-1079?src=confmacro) | [Headless startup: several error stacktraces regarding to evicting caches](https://documentation.kobil.com/jira/browse/MUL-1079?src=confmacro) |     |     |
| [MUL-1087](https://documentation.kobil.com/jira/browse/MUL-1087?src=confmacro) | [No intuitive Warning/Error Message on GUI -> Push Notification](https://documentation.kobil.com/jira/browse/MUL-1087?src=confmacro) |     |     |
| [MUL-1156](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) | [There must only be one eviction call inside KernelTenant.update2ndLayerCache](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1157](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) | [Currently used log4j2 has known issues, so we should update to newest version](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1164](https://documentation.kobil.com/jira/browse/MUL-1164?src=confmacro) | [Headless CU cannot migrate with certain passwords](https://documentation.kobil.com/jira/browse/MUL-1164?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1175](https://documentation.kobil.com/jira/browse/MUL-1175?src=confmacro) | [CU fails with Nullpointer when driver: field is empty or missing.](https://documentation.kobil.com/jira/browse/MUL-1175?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1178](https://documentation.kobil.com/jira/browse/MUL-1178?src=confmacro) | [Asm Push Notification: Key stores contains too many certificates](https://documentation.kobil.com/jira/browse/MUL-1178?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1179](https://documentation.kobil.com/jira/browse/MUL-1179?src=confmacro) | [too long to open Push Notification Configuration dialog](https://documentation.kobil.com/jira/browse/MUL-1179?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1181](https://documentation.kobil.com/jira/browse/MUL-1181?src=confmacro) | [kernel soap traces passwords during tenant creation](https://documentation.kobil.com/jira/browse/MUL-1181?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1184](https://documentation.kobil.com/jira/browse/MUL-1184?src=confmacro) | [OneApp4All Apple Push Notification not working](https://documentation.kobil.com/jira/browse/MUL-1184?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1201](https://documentation.kobil.com/jira/browse/MUL-1201?src=confmacro) | [Push notification via APNS fails with NullPointerException](https://documentation.kobil.com/jira/browse/MUL-1201?src=confmacro) |     | SSMS-3.2.0 |

[11 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.2.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++&src=confmacro)