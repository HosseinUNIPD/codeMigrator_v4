# Release Notes SSMS 3.4.1

*   [Summary](#summary)
*   [Pre-update steps](#pre-update-steps)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is a hotfix release for SSMS 3.4.0. Please refer to Section Bug Fixes for further details.

# Pre-update steps

| Key | Summary | release note |
| --- | --- | --- |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     |
| [MUL-1552](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) | [Helm upgrade from 3.3.0 to 3.4.x causes Metaconfig to disappear.](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) |     |

[2 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.4.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++&src=confmacro)

# Known Issues

| Key | Summary | release note | Affected Version/s | Fix Version/s |
| --- | --- | --- | --- | --- |
| [MUL-1497](https://documentation.kobil.com/jira/browse/MUL-1497?src=confmacro) | [Ref.: Changing Huawei Token DNS has no effect](https://documentation.kobil.com/jira/browse/MUL-1497?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1542](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) | [Can not create user with cyrilic characters in TSE03](https://documentation.kobil.com/jira/browse/MUL-1542?src=confmacro) |     | SSMS-3.0.0, SSMS-3.2.0, SSMS-3.3.0, SSMS-3.4.0 | SSMS-3.5.0 |
| [MUL-1551](https://documentation.kobil.com/jira/browse/MUL-1551?src=confmacro) | [Helm upgrade causes ServiceAccount to be re-created](https://documentation.kobil.com/jira/browse/MUL-1551?src=confmacro) |     | SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1560](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) | [addRolePermissions() Soap method couldnt update permissions on Gui](https://documentation.kobil.com/jira/browse/MUL-1560?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1608](https://documentation.kobil.com/jira/browse/MUL-1608?src=confmacro) | [License restriction regarding portals wrongly considers portals of closed down tenants](https://documentation.kobil.com/jira/browse/MUL-1608?src=confmacro) |     | SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1614](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) | [Unnecessary warning in SetPropertyV2.processSpecialKey](https://documentation.kobil.com/jira/browse/MUL-1614?src=confmacro) |     | SSMS-3.0.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1758](https://documentation.kobil.com/jira/browse/MUL-1758?src=confmacro) | [Scheduled Mandatory Version Update not working for Group](https://documentation.kobil.com/jira/browse/MUL-1758?src=confmacro) |     | SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1782](https://documentation.kobil.com/jira/browse/MUL-1782?src=confmacro) | [C3PO debug level messages in server logs](https://documentation.kobil.com/jira/browse/MUL-1782?src=confmacro) |     | SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1793](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) | [Cache of TemplateResolver should be tenant-aware](https://documentation.kobil.com/jira/browse/MUL-1793?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1 | SSMS-3.5.0 |
| [MUL-1813](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) | [No validation for database name](https://documentation.kobil.com/jira/browse/MUL-1813?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1817](https://documentation.kobil.com/jira/browse/MUL-1817?src=confmacro) | [Ref.: SSMS 3.x: Migration results into unusable indexes](https://documentation.kobil.com/jira/browse/MUL-1817?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1820](https://documentation.kobil.com/jira/browse/MUL-1820?src=confmacro) | [Applying RTC-Max logic on SSMS startup is too time consuming](https://documentation.kobil.com/jira/browse/MUL-1820?src=confmacro) |     | SSMS-3.4.0, SSMS-3.4.1, SSMS-3.5.0 | SSMS-3.5.1 |
| [MUL-1850](https://documentation.kobil.com/jira/browse/MUL-1850?src=confmacro) | [Edit Activation Code: Wrong error message](https://documentation.kobil.com/jira/browse/MUL-1850?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.1, SSMS-3.5.2, ssms-3.5.210920 | ssms-3.6.211130 |
| [MUL-1851](https://documentation.kobil.com/jira/browse/MUL-1851?src=confmacro) | [ASM- GroupView Import - Validation check doesn't work](https://documentation.kobil.com/jira/browse/MUL-1851?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.1, SSMS-3.5.2, ssms-3.5.210920 | ssms-3.6.211130 |
| [MUL-1855](https://documentation.kobil.com/jira/browse/MUL-1855?src=confmacro) | [Vulnerability issues found at ssms base images](https://documentation.kobil.com/jira/browse/MUL-1855?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.1 | SSMS-3.5.2 |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.0, ssms-3.6.211130, SSMS-3.5.2 | BACKLOG |
| [MUL-1869](https://documentation.kobil.com/jira/browse/MUL-1869?src=confmacro) | [report entries for users managed by role do not appear](https://documentation.kobil.com/jira/browse/MUL-1869?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.2 | ssms-3.6.211130 |
| [MUL-1870](https://documentation.kobil.com/jira/browse/MUL-1870?src=confmacro) | [Advanced Settings: page reload does not revert incorrect values](https://documentation.kobil.com/jira/browse/MUL-1870?src=confmacro) |     | SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.2 | ssms-3.6.211130 |
| [MUL-1887](https://documentation.kobil.com/jira/browse/MUL-1887?src=confmacro) | [Bad error message in ASM Reporting, when IAM URL is not configured and activation fails](https://documentation.kobil.com/jira/browse/MUL-1887?src=confmacro) |     | SSMS-3.4.1 | ssms-3.6.211130 |
| [MUL-1889](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) | [Ref.: Updating a property must not fail if the flags supplied do not match](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.1, SSMS-3.5.0, SSMS-3.5.2, ssms-3.5.210920 | ssms-3.6.211130 |
| [MUL-1995](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | [Hotfix for CVE-2021-44228, CVE-2021-45046 and CVE-2021-45105 (log4j2)](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0, SSMS-3.4.1, ssms-3.5.210920, SSMS-3.5.211117, SSMS-3.5.211126 | SSMS-3.5.211221, ssms-3.7.220425, ssms-3.6.211222 |

[21 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%29+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22order+by+key+asc+++&src=confmacro)

# Bug Fixes

| Key | Summary | release note | Affected Version/s |
| --- | --- | --- | --- |
| [MUL-713](https://documentation.kobil.com/jira/browse/MUL-713?src=confmacro) | [multiple queries to fetch asm user data](https://documentation.kobil.com/jira/browse/MUL-713?src=confmacro) |     | IBB.Prio1 |
| [MUL-1447](https://documentation.kobil.com/jira/browse/MUL-1447?src=confmacro) | [Delete or modify correct object in concurrently accessed SSMS-UI table views](https://documentation.kobil.com/jira/browse/MUL-1447?src=confmacro) |     |     |
| [MUL-1450](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) | [SSMS Kernel-User view seems to not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1450?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1451](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) | [KernelManagementWs.getUsers does not apply fetch limit](https://documentation.kobil.com/jira/browse/MUL-1451?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1455](https://documentation.kobil.com/jira/browse/MUL-1455?src=confmacro) | [CU logs SSL exception "closing inbound before receiving peer's close\_notify"](https://documentation.kobil.com/jira/browse/MUL-1455?src=confmacro) |     | SSMS-3.4.0 |
| [MUL-1457](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) | [Expensive database query in Administration Auditing View](https://documentation.kobil.com/jira/browse/MUL-1457?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1463](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) | [Cannot remove all permissions of a role](https://documentation.kobil.com/jira/browse/MUL-1463?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1465](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) | [Text resources and Group Management view are missing (also for Super\_Admin)](https://documentation.kobil.com/jira/browse/MUL-1465?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1466](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) | [Wrong permission scope for SSMS\_CA\_MANAGE and inaccurate UI arrangement](https://documentation.kobil.com/jira/browse/MUL-1466?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1470](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) | [AsmManagementWs#getActivationCodes is slow on MySQL databases](https://documentation.kobil.com/jira/browse/MUL-1470?src=confmacro) |     | SSMS-3.3.0 |
| [MUL-1473](https://documentation.kobil.com/jira/browse/MUL-1473?src=confmacro) | [No Distributed Tracing, when Push Notification fails](https://documentation.kobil.com/jira/browse/MUL-1473?src=confmacro) |     | SSMS-3.4.0 |
| [MUL-1475](https://documentation.kobil.com/jira/browse/MUL-1475?src=confmacro) | [KernelManagementWs#addOperator() : Set subTenant's role from Master Tenant roleId](https://documentation.kobil.com/jira/browse/MUL-1475?src=confmacro) |     | SSMS-3.4.0 |
| [MUL-1476](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) | [DbConnectionPool Settings cannot be changed](https://documentation.kobil.com/jira/browse/MUL-1476?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1485](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) | [License check maxPortal](https://documentation.kobil.com/jira/browse/MUL-1485?src=confmacro) |     | SSMS-3.0.0 |
| [MUL-1487](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) | [Log level setting on GUI is not propagated via JGroups](https://documentation.kobil.com/jira/browse/MUL-1487?src=confmacro) |     | SSMS-3.3.0, SSMS-3.4.0 |
| [MUL-1552](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) | [Helm upgrade from 3.3.0 to 3.4.x causes Metaconfig to disappear.](https://documentation.kobil.com/jira/browse/MUL-1552?src=confmacro) |     | SSMS-3.4.1 |

[16 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion%3D%22SSMS-3.4.1%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc++++++++++++++++&src=confmacro)