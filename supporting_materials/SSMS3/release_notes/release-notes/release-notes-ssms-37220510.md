# Release Notes SSMS 3.7.220510

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.220510 |
| Release date | 10.05.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   Installer<br>*   Module kernel |

# Summary

This is a patch update to SSMS 3.7.220425. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [SSMS 3.7.220425](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=101417694)**

## Docker-based installation

| Component | Version | Changed |
| --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.2** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.2** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.2** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.21** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.2** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.2** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | 3.7.0  |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.1** | **3.7.1** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | 3.7.0 | 3.7.0 |     |
| asm | 3.7.2 | 3.7.2 |     |
| pam | 3.7.0 | 3.7.0 |     |
| secovid | 3.7.0 | 3.7.0 |     |
| som | 3.7.0 | 3.7.0 |     |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.220510%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.220510%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++&src=confmacro)

# Known Issues

| key | summary | customfield\_10503 |
| --- | --- | --- |
| Jira project doesn't exist or you don't have permission to view it.<br><br>[View these issues in Jira](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+&src=confmacro) |     |     |

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1921](https://documentation.kobil.com/jira/browse/MUL-1921?src=confmacro) | [Deployment of customer specific SSL keystores leads to unexpected results](https://documentation.kobil.com/jira/browse/MUL-1921?src=confmacro) | SSMS replaced all certificates from the trust chain with KOBIL root and intermediate CA, when deploying a custom keystore for TLS endpoints in sssms-app-configuration utility. This bug has been fixed in SSMS-3.7.220510. |
| [MUL-2094](https://documentation.kobil.com/jira/browse/MUL-2094?src=confmacro) | [UI issue in Kernel -> Role permission view for tenant suspend and resume](https://documentation.kobil.com/jira/browse/MUL-2094?src=confmacro) | A bug has been fixed that allowed administrative users to access functions "suspend tenant" and "resume tenant" although respective permission was not explicitly granted to their role. This bug has been fixed. <br><br>Please note that this functionality is *disabled* by default for a newly installed master tenant, while it is *enabled* by default for each subsequently created sub-tenant. |
| [MUL-2098](https://documentation.kobil.com/jira/browse/MUL-2098?src=confmacro) | [Update postgresql because of CRITICAL vulnerability](https://documentation.kobil.com/jira/browse/MUL-2098?src=confmacro) | Updated postgresql driver to version 42.3.5 due to known vulnerabilities |
| [MUL-2099](https://documentation.kobil.com/jira/browse/MUL-2099?src=confmacro) | [jsf-impl shows HIGH vulnerability](https://documentation.kobil.com/jira/browse/MUL-2099?src=confmacro) | Updated jsf-impl due to known vulnerabilities |
| [MUL-2100](https://documentation.kobil.com/jira/browse/MUL-2100?src=confmacro) | [Relax tenantId validation to allow for using "-" in the name](https://documentation.kobil.com/jira/browse/MUL-2100?src=confmacro) | SSMS disallowed to use character "-"  in tenant-IDs in older versions. Newer versions support "-" in tenant-IDs. |
| [MUL-2101](https://documentation.kobil.com/jira/browse/MUL-2101?src=confmacro) | [update base image due to CVE-2018-25032](https://documentation.kobil.com/jira/browse/MUL-2101?src=confmacro) | updated base images due to known vulnerabilities |
| [MUL-2104](https://documentation.kobil.com/jira/browse/MUL-2104?src=confmacro) | [Update Java and Tomcat](https://documentation.kobil.com/jira/browse/MUL-2104?src=confmacro) | The installer delivers a new JAVA (version 1.8 Update 333).  <br>The installer delivers a new Tomcat (version 9.0.62) for CU and SSMS. |

[7 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.220510%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++++++++&src=confmacro)