# Release Notes SSMS-MT 3.1.2

*   [Summary](#summary)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is the first release of SSMS Multi-Tenant. 

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.1.2%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++&src=confmacro)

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

[14 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.1%22%2C+%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1113](https://documentation.kobil.com/jira/browse/MUL-1113?src=confmacro) | [Issue when fetching AppBundle via SOAP call](https://documentation.kobil.com/jira/browse/MUL-1113?src=confmacro) |     |     |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.1.2%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++&src=confmacro)