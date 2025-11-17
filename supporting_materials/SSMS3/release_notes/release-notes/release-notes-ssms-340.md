# Release Notes SSMS 3.4.0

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
| [MUL-1358](https://documentation.kobil.com/jira/browse/MUL-1358?src=confmacro) | [Remove dependency to etcd](https://documentation.kobil.com/jira/browse/MUL-1358?src=confmacro) |     |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     |
| [MUL-1552](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) | [Helm upgrade from 3.3.0 to 3.4.x causes Metaconfig to disappear.](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) |     |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.4.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc+&src=confmacro)

# Features / Changes

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-1358](https://documentation.kobil.com/jira/browse/MUL-1358?src=confmacro) | [Remove dependency to etcd](https://documentation.kobil.com/jira/browse/MUL-1358?src=confmacro) |     |
| [MUL-1391](https://documentation.kobil.com/jira/browse/MUL-1391?src=confmacro) | [GUI - Tenant view - Advanced Search to find Default Tenant](https://documentation.kobil.com/jira/browse/MUL-1391?src=confmacro) |     |
| [MUL-1407](https://documentation.kobil.com/jira/browse/MUL-1407?src=confmacro) | [Automated tests for DB migration from 3.2.0 to 3.2.1 and from 3.2.1 to 3.3.0](https://documentation.kobil.com/jira/browse/MUL-1407?src=confmacro) |     |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.4.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc+&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s | Fix Version/s |
| --- | --- | --- | --- | --- |
| [MUL-1450](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) | [SSMS Kernel-User view seems to not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1451](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) | [KernelManagementWs.getUsers does not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1455](https://documentation.kobil.com/jira/browse/MUL-1455?src=confmacro) | [CU logs SSL exception "closing inbound before receiving peer's close\_notify"](https://documentation.kobil.com/jira/browse/MUL-1455?src=confmacro) |     | SSMS-3.4.0 | SSMS-3.4.1 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1463](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) | [Cannot remove all permissions of a role](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1466](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) | [Wrong permission scope for SSMS\_CA\_MANAGE and inaccurate UI arrangement](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1470](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) | [AsmManagementWs#getActivationCodes is slow on MySQL databases](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) |     | SSMS-3.3.0 | SSMS-3.4.1 |
| [MUL-1473](https://documentation.kobil.com/jira/browse/MUL-1473?src=confmacro) | [No Distributed Tracing, when Push Notification fails](https://documentation.kobil.com/jira/browse/MUL-1473?src=confmacro) |     | SSMS-3.4.0 | SSMS-3.4.1 |
| [MUL-1475](https://documentation.kobil.com/jira/browse/MUL-1475?src=confmacro) | [KernelManagementWs#addOperator() : Set subTenant's role from Master Tenant roleId](https://documentation.kobil.com/jira/browse/MUL-1475?src=confmacro) |     | SSMS-3.4.0 | SSMS-3.4.1 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 | SSMS-3.4.1 |
| [MUL-1487](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) | [Log level setting on GUI is not propagated via JGroups](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.4.1 |
| [MUL-1497](https://documentation.kobil.com/jira/browse/MUL-1497?src=confmacro) | [Ref.: Changing Huawei Token DNS has no effect](https://documentation.kobil.com/jira/browse/MUL-1497?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.5.0 |
| [MUL-1560](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) | [addRolePermissions() Soap method couldnt update permissions on Gui](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1793](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) | [Cache of TemplateResolver should be tenant-aware](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1813](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) | [No validation for database name](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1817](https://documentation.kobil.com/jira/browse/MUL-1817?src=confmacro) | [Ref.: SSMS 3.x: Migration results into unusable indexes](https://documentation.kobil.com/jira/browse/MUL-1817?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1820](https://documentation.kobil.com/jira/browse/MUL-1820?src=confmacro) | [Applying RTC-Max logic on SSMS startup is too time consuming](https://documentation.kobil.com/jira/browse/MUL-1820?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1889](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) | [Ref.: Updating a property must not fail if the flags supplied do not match](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.2, ssms-3.5.210920 | ssms-3.6.211130 |
| [MUL-1995](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | [Hotfix for CVE-2021-44228, CVE-2021-45046 and CVE-2021-45105 (log4j2)](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, ssms-3.5.210920, SSMS-3.5.211117, SSMS-3.5.211126 | SSMS-3.5.211221, ssms-3.7.220425, ssms-3.6.211222 |

[22 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22order+by+key+asc++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-1386](https://documentation.kobil.com/jira/browse/MUL-1386?src=confmacro) | [Remove hardcoded dbmigration executable path in SSMS Charts](https://documentation.kobil.com/jira/browse/MUL-1386?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1396](https://documentation.kobil.com/jira/browse/MUL-1396?src=confmacro) | [Using second user(svc user) on database section fails](https://documentation.kobil.com/jira/browse/MUL-1396?src=confmacro) |     |     |
| [MUL-1399](https://documentation.kobil.com/jira/browse/MUL-1399?src=confmacro) | [CU crashes when trying to overwrite license](https://documentation.kobil.com/jira/browse/MUL-1399?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1403](https://documentation.kobil.com/jira/browse/MUL-1403?src=confmacro) | [Certificate-based Push Notification Not working for iOS APP](https://documentation.kobil.com/jira/browse/MUL-1403?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1408](https://documentation.kobil.com/jira/browse/MUL-1408?src=confmacro) | [CU container uses the \`root\` user](https://documentation.kobil.com/jira/browse/MUL-1408?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1410](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) | [Pod might fail to rejoin JGroups cluster when restarting](https://documentation.kobil.com/jira/browse/MUL-1410?src=confmacro) |     | SSMS-3.2.1, SSMS-3.3.0 |
| [MUL-1472](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) | [KernelManagementWs#addOperator() - Input field "roleId" is not validated](https://documentation.kobil.com/jira/browse/MUL-1472?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1476](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) | [DbConnectionPool Settings cannot be changed](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1552](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) | [Helm upgrade from 3.3.0 to 3.4.x causes Metaconfig to disappear.](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) |     | SSMS-3.4.1 |

[9 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.4.0%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc++++++++++++++&src=confmacro)