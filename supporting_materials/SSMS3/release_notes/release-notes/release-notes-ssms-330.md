# Release Notes SSMS 3.3.0

*   [Summary](#summary)
*   [Pre-update steps](#pre-update-steps)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is the first release of SSMS Multi-Tenant. 

# Pre-update steps

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-1370](https://documentation.kobil.com/jira/browse/MUL-1370?src=confmacro) | [Metaconfig changes break migrations from 3.2.1](https://documentation.kobil.com/jira/browse/MUL-1370?src=confmacro) |     |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.3.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++++&src=confmacro)

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-808](https://documentation.kobil.com/jira/browse/MUL-808?src=confmacro) | [Streamline Docker Build](https://documentation.kobil.com/jira/browse/MUL-808?src=confmacro) |     |
| [MUL-977](https://documentation.kobil.com/jira/browse/MUL-977?src=confmacro) | [Decouple SSMS Node-IDs from Kubernetes Hostnames](https://documentation.kobil.com/jira/browse/MUL-977?src=confmacro) |     |
| [MUL-1000](https://documentation.kobil.com/jira/browse/MUL-1000?src=confmacro) | [Extend AST flow to issue Tokens in the course of AST login](https://documentation.kobil.com/jira/browse/MUL-1000?src=confmacro) |     |
| [MUL-1035](https://documentation.kobil.com/jira/browse/MUL-1035?src=confmacro) | [Prometheus-exporter for SSMS metrics](https://documentation.kobil.com/jira/browse/MUL-1035?src=confmacro) |     |
| [MUL-1162](https://documentation.kobil.com/jira/browse/MUL-1162?src=confmacro) | [It shall be possible to filter the list of tenants for state, shared and suspended attributes](https://documentation.kobil.com/jira/browse/MUL-1162?src=confmacro) |     |
| [MUL-1183](https://documentation.kobil.com/jira/browse/MUL-1183?src=confmacro) | [Improve control over background tasks](https://documentation.kobil.com/jira/browse/MUL-1183?src=confmacro) |     |
| [MUL-1196](https://documentation.kobil.com/jira/browse/MUL-1196?src=confmacro) | [Export Token features shall be accessible from SecovidManagementWS SOAP API](https://documentation.kobil.com/jira/browse/MUL-1196?src=confmacro) |     |
| [MUL-1260](https://documentation.kobil.com/jira/browse/MUL-1260?src=confmacro) | [Ref.: Make counts of AST-logins and SOAP-logins available via JMX](https://documentation.kobil.com/jira/browse/MUL-1260?src=confmacro) |     |
| [MUL-1282](https://documentation.kobil.com/jira/browse/MUL-1282?src=confmacro) | [Ref.: Bulk push notification are not received by latest iOS App](https://documentation.kobil.com/jira/browse/MUL-1282?src=confmacro) |     |
| [MUL-1307](https://documentation.kobil.com/jira/browse/MUL-1307?src=confmacro) | [Support Huawei Push Kit](https://documentation.kobil.com/jira/browse/MUL-1307?src=confmacro) |     |
| [MUL-1344](https://documentation.kobil.com/jira/browse/MUL-1344?src=confmacro) | [Provide functionality of SSMS GUI also via SOAP API](https://documentation.kobil.com/jira/browse/MUL-1344?src=confmacro) |     |

[11 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.3.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc++++++&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s | Fix Version/s |
| --- | --- | --- | --- | --- |
| [MUL-1386](https://documentation.kobil.com/jira/browse/MUL-1386?src=confmacro) | [Remove hardcoded dbmigration executable path in SSMS Charts](https://documentation.kobil.com/jira/browse/MUL-1386?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.0 |
| [MUL-1399](https://documentation.kobil.com/jira/browse/MUL-1399?src=confmacro) | [CU crashes when trying to overwrite license](https://documentation.kobil.com/jira/browse/MUL-1399?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.0 |
| [MUL-1403](https://documentation.kobil.com/jira/browse/MUL-1403?src=confmacro) | [Certificate-based Push Notification Not working for iOS APP](https://documentation.kobil.com/jira/browse/MUL-1403?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.0 |
| [MUL-1408](https://documentation.kobil.com/jira/browse/MUL-1408?src=confmacro) | [CU container uses the \`root\` user](https://documentation.kobil.com/jira/browse/MUL-1408?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.0 |
| [MUL-1410](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) | [Pod might fail to rejoin JGroups cluster when restarting](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) |     | SSMS-3.2.1, SSMS-3.3.0 | SSMS-3.4.0 |
| [MUL-1450](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) | [SSMS Kernel-User view seems to not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1451](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) | [KernelManagementWs.getUsers does not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1463](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) | [Cannot remove all permissions of a role](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1466](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) | [Wrong permission scope for SSMS\_CA\_MANAGE and inaccurate UI arrangement](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1470](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) | [AsmManagementWs#getActivationCodes is slow on MySQL databases](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.0 |
| [MUL-1476](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) | [DbConnectionPool Settings cannot be changed](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.4.0, SSMS-3.4.1 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1487](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) | [Log level setting on GUI is not propagated via JGroups](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.4.1 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.5.0 |
| [MUL-1560](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) | [addRolePermissions() Soap method couldnt update permissions on Gui](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1793](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) | [Cache of TemplateResolver should be tenant-aware](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1813](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) | [No validation for database name](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1889](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) | [Ref.: Updating a property must not fail if the flags supplied do not match](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.2, ssms-3.5.210920 | ssms-3.6.211130 |
| [MUL-1995](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | [Hotfix for CVE-2021-44228, CVE-2021-45046 and CVE-2021-45105 (log4j2)](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, ssms-3.5.210920, SSMS-3.5.211117, SSMS-3.5.211126 | SSMS-3.5.211221, ssms-3.7.220425, ssms-3.6.211222 |

[23 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22order+by+key+asc+++++++++++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-762](https://documentation.kobil.com/jira/browse/MUL-762?src=confmacro) | [Headless SSMS is OOM-killed when memoryPoolSize is set incorrectly](https://documentation.kobil.com/jira/browse/MUL-762?src=confmacro) |     |     |
| [MUL-1001](https://documentation.kobil.com/jira/browse/MUL-1001?src=confmacro) | [Prevent “Couldn’t Create Db Cyphers” error message on failed deployments](https://documentation.kobil.com/jira/browse/MUL-1001?src=confmacro) |     |     |
| [MUL-1081](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) | [Modules Advanced Settings adjustment for Tenant](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.0 |
| [MUL-1153](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) | [CU: Incorrect error message when misconfigured Database credentials](https://documentation.kobil.com/jira/browse/MUL-1153?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1160](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) | [Missing localization in tenants view](https://documentation.kobil.com/jira/browse/MUL-1160?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1161](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) | [Jgroups communication becomes unstable after addTenant](https://documentation.kobil.com/jira/browse/MUL-1161?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1168](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) | [SVM Issuer Certificate in KernelAuditing and Log](https://documentation.kobil.com/jira/browse/MUL-1168?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1170](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) | [Localization files for DE and Eng have different count of entries.](https://documentation.kobil.com/jira/browse/MUL-1170?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1171](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) | [There weren't set localization values for the field MESSAGE\_DATA\_RETRIEVAL\_FAILED = "view.tenants.error.dataRetrievalFailed";](https://documentation.kobil.com/jira/browse/MUL-1171?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1180](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) | [SSMS CU catches unexpected exception while performing configuration tasks](https://documentation.kobil.com/jira/browse/MUL-1180?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1187](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) | [SSMS CU Exception in thread "main" - backup of communication.xml failed](https://documentation.kobil.com/jira/browse/MUL-1187?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1189](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) | [KernelManagementWs.addOperator(...) traces passwords](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1190](https://documentation.kobil.com/jira/browse/MUL-1190?src=confmacro) | [AsmManagementWs.addPushNotificationConfigurationEx(...) traces passwords](https://documentation.kobil.com/jira/browse/MUL-1190?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1198](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) | [The module lib-devicesimulator-1.3.2-mt has wrong name convention not like for other modules.](https://documentation.kobil.com/jira/browse/MUL-1198?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1209](https://documentation.kobil.com/jira/browse/MUL-1209?src=confmacro) | [AsmVersion - Integrity check - wrong German translation](https://documentation.kobil.com/jira/browse/MUL-1209?src=confmacro) |     | SSMS-3.2.1 |
| [MUL-1218](https://documentation.kobil.com/jira/browse/MUL-1218?src=confmacro) | [Scaling down ssms-svc nodes](https://documentation.kobil.com/jira/browse/MUL-1218?src=confmacro) |     |     |
| [MUL-1232](https://documentation.kobil.com/jira/browse/MUL-1232?src=confmacro) | [Broken Licensing Workflow](https://documentation.kobil.com/jira/browse/MUL-1232?src=confmacro) |     |     |
| [MUL-1254](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) | [Improvements for IAM-based SSMS UI login](https://documentation.kobil.com/jira/browse/MUL-1254?src=confmacro) |     | SSMS-3.2.0 |
| [MUL-1261](https://documentation.kobil.com/jira/browse/MUL-1261?src=confmacro) | [Ref.: KERNEL Parsing SSMS.lax failed during deployment](https://documentation.kobil.com/jira/browse/MUL-1261?src=confmacro) |     |     |
| [MUL-1262](https://documentation.kobil.com/jira/browse/MUL-1262?src=confmacro) | [Ref.: CU / INSTALLER: Parsing SSMS.lax failed during deployment](https://documentation.kobil.com/jira/browse/MUL-1262?src=confmacro) |     |     |
| [MUL-1265](https://documentation.kobil.com/jira/browse/MUL-1265?src=confmacro) | [Ref.: Improve writing of audits for certain administrator actions](https://documentation.kobil.com/jira/browse/MUL-1265?src=confmacro) |     |     |
| [MUL-1266](https://documentation.kobil.com/jira/browse/MUL-1266?src=confmacro) | [Ref.: There is no advanced setting for enabling/disabling the tracing of Kernel Audit entries](https://documentation.kobil.com/jira/browse/MUL-1266?src=confmacro) |     |     |
| [MUL-1268](https://documentation.kobil.com/jira/browse/MUL-1268?src=confmacro) | [Ref.: Improved performance of jgroups-RPC calls that include responses](https://documentation.kobil.com/jira/browse/MUL-1268?src=confmacro) |     |     |
| [MUL-1270](https://documentation.kobil.com/jira/browse/MUL-1270?src=confmacro) | [Fix Security Issues on Gossip Router](https://documentation.kobil.com/jira/browse/MUL-1270?src=confmacro) |     | IBB.Prio4 |
| [MUL-1276](https://documentation.kobil.com/jira/browse/MUL-1276?src=confmacro) | [REF.: Bad performance in dialog](https://documentation.kobil.com/jira/browse/MUL-1276?src=confmacro) |     |     |
| [MUL-1278](https://documentation.kobil.com/jira/browse/MUL-1278?src=confmacro) | [REF.: Improve tooltips for search buttons](https://documentation.kobil.com/jira/browse/MUL-1278?src=confmacro) |     |     |
| [MUL-1281](https://documentation.kobil.com/jira/browse/MUL-1281?src=confmacro) | [Make counts of AST-logins and SOAP-logins available via JMX](https://documentation.kobil.com/jira/browse/MUL-1281?src=confmacro) |     |     |
| [MUL-1312](https://documentation.kobil.com/jira/browse/MUL-1312?src=confmacro) | [user-provided data shall be quoted in MySQL scripts](https://documentation.kobil.com/jira/browse/MUL-1312?src=confmacro) |     |     |
| [MUL-1370](https://documentation.kobil.com/jira/browse/MUL-1370?src=confmacro) | [Metaconfig changes break migrations from 3.2.1](https://documentation.kobil.com/jira/browse/MUL-1370?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1371](https://documentation.kobil.com/jira/browse/MUL-1371?src=confmacro) | [Gossiprouter DNS failures on EKS (TSENext-MT)](https://documentation.kobil.com/jira/browse/MUL-1371?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1383](https://documentation.kobil.com/jira/browse/MUL-1383?src=confmacro) | [Error to open Push Notification Dialog, when SSMS runs with MSSQL Database.](https://documentation.kobil.com/jira/browse/MUL-1383?src=confmacro) |     |     |

[31 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.3.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc+++++++++++++&src=confmacro)