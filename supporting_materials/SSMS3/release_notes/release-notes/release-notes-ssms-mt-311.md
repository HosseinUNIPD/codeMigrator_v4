# Release Notes SSMS-MT 3.1.1

*   [Summary](#summary)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is the first release of SSMS Multi-Tenant. 

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-576](https://documentation.kobil.com/jira/browse/MUL-576?src=confmacro) | [IT test for SOAP based access in Multi-Tenancy scope](https://documentation.kobil.com/jira/browse/MUL-576?src=confmacro) |     |
| [MUL-577](https://documentation.kobil.com/jira/browse/MUL-577?src=confmacro) | [IT test for AST based access in Multi-Tenancy scope](https://documentation.kobil.com/jira/browse/MUL-577?src=confmacro) |     |
| [MUL-656](https://documentation.kobil.com/jira/browse/MUL-656?src=confmacro) | [Need to implement the logic for switching a tenant via try-catch.](https://documentation.kobil.com/jira/browse/MUL-656?src=confmacro) |     |
| [MUL-761](https://documentation.kobil.com/jira/browse/MUL-761?src=confmacro) | [Provinding external truststore to headless CU](https://documentation.kobil.com/jira/browse/MUL-761?src=confmacro) |     |
| [MUL-796](https://documentation.kobil.com/jira/browse/MUL-796?src=confmacro) | [Merge changes from TRUNK and MT-release branch](https://documentation.kobil.com/jira/browse/MUL-796?src=confmacro) |     |
| [MUL-842](https://documentation.kobil.com/jira/browse/MUL-842?src=confmacro) | [IT test for OneAppForAll feature](https://documentation.kobil.com/jira/browse/MUL-842?src=confmacro) |     |
| [MUL-883](https://documentation.kobil.com/jira/browse/MUL-883?src=confmacro) | [Performance Tests with MTT](https://documentation.kobil.com/jira/browse/MUL-883?src=confmacro) |     |
| [MUL-922](https://documentation.kobil.com/jira/browse/MUL-922?src=confmacro) | [IT tests that check AsmSettings in MASTER and sub-tenant scope](https://documentation.kobil.com/jira/browse/MUL-922?src=confmacro) |     |
| [MUL-931](https://documentation.kobil.com/jira/browse/MUL-931?src=confmacro) | [Rewrite Quartz-scheduled tasks to use SsmsTask approach (Executor) like SomDeviceCleanerJob & AsmDeviceCleanerJob](https://documentation.kobil.com/jira/browse/MUL-931?src=confmacro) |     |
| [MUL-960](https://documentation.kobil.com/jira/browse/MUL-960?src=confmacro) | [sync MT branches with TRUNK features](https://documentation.kobil.com/jira/browse/MUL-960?src=confmacro) |     |
| [MUL-985](https://documentation.kobil.com/jira/browse/MUL-985?src=confmacro) | [SSMS-MT-3.0.1 , Installer & Image Release](https://documentation.kobil.com/jira/browse/MUL-985?src=confmacro) |     |
| [MUL-999](https://documentation.kobil.com/jira/browse/MUL-999?src=confmacro) | [Describe differences of the token content (TIS, SSMS JWT identity token)](https://documentation.kobil.com/jira/browse/MUL-999?src=confmacro) |     |
| [MUL-1017](https://documentation.kobil.com/jira/browse/MUL-1017?src=confmacro) | [CU should verify that the existing DbEncKey matches the one in the Database](https://documentation.kobil.com/jira/browse/MUL-1017?src=confmacro) |     |
| [MUL-1021](https://documentation.kobil.com/jira/browse/MUL-1021?src=confmacro) | [make ssms-2.10/Trunk features Multitenant-aware](https://documentation.kobil.com/jira/browse/MUL-1021?src=confmacro) |     |
| [MUL-1025](https://documentation.kobil.com/jira/browse/MUL-1025?src=confmacro) | [Provide instructions for local Kubernetes environments for testing](https://documentation.kobil.com/jira/browse/MUL-1025?src=confmacro) |     |
| [MUL-1038](https://documentation.kobil.com/jira/browse/MUL-1038?src=confmacro) | [SSMS-MT-3.0.2 Release](https://documentation.kobil.com/jira/browse/MUL-1038?src=confmacro) |     |
| [MUL-1042](https://documentation.kobil.com/jira/browse/MUL-1042?src=confmacro) | [New MTT: Token-Based Auth](https://documentation.kobil.com/jira/browse/MUL-1042?src=confmacro) |     |
| [MUL-1043](https://documentation.kobil.com/jira/browse/MUL-1043?src=confmacro) | [New MTT: Support OneAppForAll](https://documentation.kobil.com/jira/browse/MUL-1043?src=confmacro) |     |
| [MUL-1053](https://documentation.kobil.com/jira/browse/MUL-1053?src=confmacro) | [New MTT: New AST Flow](https://documentation.kobil.com/jira/browse/MUL-1053?src=confmacro) |     |
| [MUL-1065](https://documentation.kobil.com/jira/browse/MUL-1065?src=confmacro) | [merge Multitenant-aware trunk features to MT](https://documentation.kobil.com/jira/browse/MUL-1065?src=confmacro) |     |
| [MUL-1071](https://documentation.kobil.com/jira/browse/MUL-1071?src=confmacro) | [lib-ssms-pushNotification: Merge from Trunk to MT-branch](https://documentation.kobil.com/jira/browse/MUL-1071?src=confmacro) |     |
| [MUL-1074](https://documentation.kobil.com/jira/browse/MUL-1074?src=confmacro) | [Manifest Files for each module must be updated](https://documentation.kobil.com/jira/browse/MUL-1074?src=confmacro) |     |

[22 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.1.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1067](https://documentation.kobil.com/jira/browse/MUL-1067?src=confmacro) | [Thousands of "Preparing PN failed" INFO message](https://documentation.kobil.com/jira/browse/MUL-1067?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.1 |
| [MUL-1081](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) | [Modules Advanced Settings adjustment for Tenant](https://documentation.kobil.com/jira/browse/MUL-1081?src=confmacro) |     | SSMS-3.0.0, SSMS-3.1.0 |
| [MUL-1089](https://documentation.kobil.com/jira/browse/MUL-1089?src=confmacro) | [Kernel IAM Settings view is not showing on UI](https://documentation.kobil.com/jira/browse/MUL-1089?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1107](https://documentation.kobil.com/jira/browse/MUL-1107?src=confmacro) | [Trunk SSMS DB Migration script ASM\_31\_32 not executed during SSMS-3.1.1](https://documentation.kobil.com/jira/browse/MUL-1107?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1111](https://documentation.kobil.com/jira/browse/MUL-1111?src=confmacro) | [Regression: Headless CU does not write some required VM flags](https://documentation.kobil.com/jira/browse/MUL-1111?src=confmacro) |     | SSMS-3.1.1 |
| [MUL-1156](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) | [There must only be one eviction call inside KernelTenant.update2ndLayerCache](https://documentation.kobil.com/jira/browse/MUL-1156?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1157](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) | [Currently used log4j2 has known issues, so we should update to newest version](https://documentation.kobil.com/jira/browse/MUL-1157?src=confmacro) |     | SSMS-3.0.1, SSMS-3.1.1, SSMS-3.2.0 |
| [MUL-1189](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) | [KernelManagementWs.addOperator(...) traces passwords](https://documentation.kobil.com/jira/browse/MUL-1189?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 |

[14 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.1%22%2C+%22SSMS-3.1.1%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-779](https://documentation.kobil.com/jira/browse/MUL-779?src=confmacro) | [Provide better error in case of RETRIEVAL\_CERT\_CHAIN\_FAILED.](https://documentation.kobil.com/jira/browse/MUL-779?src=confmacro) |     | IBB.Prio2 |
| [MUL-804](https://documentation.kobil.com/jira/browse/MUL-804?src=confmacro) | [Every CU headless run produces new superadmin certificates](https://documentation.kobil.com/jira/browse/MUL-804?src=confmacro) |     |     |
| [MUL-847](https://documentation.kobil.com/jira/browse/MUL-847?src=confmacro) | [SSMS - GUI - Tenant view - Search](https://documentation.kobil.com/jira/browse/MUL-847?src=confmacro) |     | IBB.Prio2 |
| [MUL-915](https://documentation.kobil.com/jira/browse/MUL-915?src=confmacro) | [Insufficient checks for existing versions when a OneAppForAll version is created](https://documentation.kobil.com/jira/browse/MUL-915?src=confmacro) |     |     |
| [MUL-926](https://documentation.kobil.com/jira/browse/MUL-926?src=confmacro) | [SomDeviceCleanerJob & AsmDeviceCleanerJob: tracing should be added like we have for SSMS tasks](https://documentation.kobil.com/jira/browse/MUL-926?src=confmacro) |     | IBB.Prio2 |
| [MUL-932](https://documentation.kobil.com/jira/browse/MUL-932?src=confmacro) | [Management node shows all nodes OFFLINE in Kubernetes](https://documentation.kobil.com/jira/browse/MUL-932?src=confmacro) |     | IBB.Prio2 |
| [MUL-953](https://documentation.kobil.com/jira/browse/MUL-953?src=confmacro) | [IT test for ASMUserLogic should be back to normal](https://documentation.kobil.com/jira/browse/MUL-953?src=confmacro) |     |     |
| [MUL-956](https://documentation.kobil.com/jira/browse/MUL-956?src=confmacro) | [at SSMS GUI login, tenantId check is using uppercase conversion.](https://documentation.kobil.com/jira/browse/MUL-956?src=confmacro) |     |     |
| [MUL-961](https://documentation.kobil.com/jira/browse/MUL-961?src=confmacro) | [Tenant Deactivation Request view does not update after first button click.](https://documentation.kobil.com/jira/browse/MUL-961?src=confmacro) |     |     |
| [MUL-962](https://documentation.kobil.com/jira/browse/MUL-962?src=confmacro) | [Tenant Status column combination and localisation](https://documentation.kobil.com/jira/browse/MUL-962?src=confmacro) |     |     |
| [MUL-967](https://documentation.kobil.com/jira/browse/MUL-967?src=confmacro) | [SSMS\_DB\_MIGRATION\_EXEC\_FILE\_PATH\_ENV\_VAR should not be an ENV var](https://documentation.kobil.com/jira/browse/MUL-967?src=confmacro) |     |     |
| [MUL-968](https://documentation.kobil.com/jira/browse/MUL-968?src=confmacro) | [Need to apply the same code convention for check constraints at all supported databases](https://documentation.kobil.com/jira/browse/MUL-968?src=confmacro) |     |     |
| [MUL-973](https://documentation.kobil.com/jira/browse/MUL-973?src=confmacro) | [Need to apply the same code convention for all PRIMARY KEYs at all supported databases](https://documentation.kobil.com/jira/browse/MUL-973?src=confmacro) |     |     |
| [MUL-979](https://documentation.kobil.com/jira/browse/MUL-979?src=confmacro) | [There is possibility to set default in true for several tenants.](https://documentation.kobil.com/jira/browse/MUL-979?src=confmacro) |     | IBB.Prio3 |
| [MUL-980](https://documentation.kobil.com/jira/browse/MUL-980?src=confmacro) | [Probability field on CU-Advanced setting is not rendering in well format.](https://documentation.kobil.com/jira/browse/MUL-980?src=confmacro) |     |     |
| [MUL-984](https://documentation.kobil.com/jira/browse/MUL-984?src=confmacro) | [see MUL-983 \| KernelManagementWs#addOperator() fails on sub-tenant](https://documentation.kobil.com/jira/browse/MUL-984?src=confmacro) |     | IBB.Prio2 |
| [MUL-988](https://documentation.kobil.com/jira/browse/MUL-988?src=confmacro) | [SSMS allows to make not-ACTIVE tenants "default" - it can break backward compatibility](https://documentation.kobil.com/jira/browse/MUL-988?src=confmacro) |     | IBB.Prio3 |
| [MUL-997](https://documentation.kobil.com/jira/browse/MUL-997?src=confmacro) | [Firstly, shouldn't encounter warning message on the search filter.](https://documentation.kobil.com/jira/browse/MUL-997?src=confmacro) |     | IBB.Prio3 |
| [MUL-1005](https://documentation.kobil.com/jira/browse/MUL-1005?src=confmacro) | [SSMS DB-Migration - ORACLE: There was found the issue where SQL code is not related to the database owner.](https://documentation.kobil.com/jira/browse/MUL-1005?src=confmacro) |     |     |
| [MUL-1007](https://documentation.kobil.com/jira/browse/MUL-1007?src=confmacro) | [Review All Advanced Settings](https://documentation.kobil.com/jira/browse/MUL-1007?src=confmacro) |     | IBB.Prio3 |
| [MUL-1027](https://documentation.kobil.com/jira/browse/MUL-1027?src=confmacro) | [Trace context is not logged on tsenext-mt.](https://documentation.kobil.com/jira/browse/MUL-1027?src=confmacro) |     | SSMS-3.0.1 |
| [MUL-1040](https://documentation.kobil.com/jira/browse/MUL-1040?src=confmacro) | [Error Message is not working on the CU -> Deploy tab -> Advanced Settings](https://documentation.kobil.com/jira/browse/MUL-1040?src=confmacro) |     | IBB.Prio3 |
| [MUL-1054](https://documentation.kobil.com/jira/browse/MUL-1054?src=confmacro) | [ABS Sycn REST API: two TenantIds in input](https://documentation.kobil.com/jira/browse/MUL-1054?src=confmacro) |     | IBB.Prio3 |
| [MUL-1057](https://documentation.kobil.com/jira/browse/MUL-1057?src=confmacro) | [CU failure during SSL certificate creation](https://documentation.kobil.com/jira/browse/MUL-1057?src=confmacro) |     | IBB.Prio3 |
| [MUL-1059](https://documentation.kobil.com/jira/browse/MUL-1059?src=confmacro) | [Single Tenant Performance Test: Weld-000019 Error: MGT UI/Soap UserSession Logout](https://documentation.kobil.com/jira/browse/MUL-1059?src=confmacro) |     | IBB.Prio3 |
| [MUL-1064](https://documentation.kobil.com/jira/browse/MUL-1064?src=confmacro) | [SSMS MGT spammed operations (rest calls URIs) in Jaeger](https://documentation.kobil.com/jira/browse/MUL-1064?src=confmacro) |     | IBB.Prio3 |
| [MUL-1068](https://documentation.kobil.com/jira/browse/MUL-1068?src=confmacro) | [CU: run DB migration error in headless mode](https://documentation.kobil.com/jira/browse/MUL-1068?src=confmacro) |     |     |
| [MUL-1070](https://documentation.kobil.com/jira/browse/MUL-1070?src=confmacro) | [Warning message is not appeared under advanced search link at the Devices screen](https://documentation.kobil.com/jira/browse/MUL-1070?src=confmacro) |     |     |
| [MUL-1072](https://documentation.kobil.com/jira/browse/MUL-1072?src=confmacro) | [Error: 500 when trying to save pam advanced settings on sub-tenant](https://documentation.kobil.com/jira/browse/MUL-1072?src=confmacro) |     |     |
| [MUL-1075](https://documentation.kobil.com/jira/browse/MUL-1075?src=confmacro) | [Code clean up: Need to remove not needed folder by the path ssms-mt\\ssms\_install\\multitenant\_migration"](https://documentation.kobil.com/jira/browse/MUL-1075?src=confmacro) |     |     |
| [MUL-1076](https://documentation.kobil.com/jira/browse/MUL-1076?src=confmacro) | [SSMS-MT-3.1 Release](https://documentation.kobil.com/jira/browse/MUL-1076?src=confmacro) |     | IBB.Prio3, SSMS-3.1.0 |

[31 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.1.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++&src=confmacro)