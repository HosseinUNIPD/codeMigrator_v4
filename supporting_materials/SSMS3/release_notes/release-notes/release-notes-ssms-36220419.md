# Release Notes SSMS 3.6.220419

|     |     |
| --- | --- |
| SSMS Configuration | 3.6.220419 |
| Release date | 19.04.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-gossip image<br>*   ssms installer<br>*   ssms helm charts |

# Summary

This is a minor update SSMS 3.6.220413. Please refer to Release notes section for what has been changed to the ssms-charts.

> [!WARNING]
> SSMS 3 supports docker-based as well as installer-based installations. Respective components, like charts, images or installer, may develop independently with respect to their hotfix version. KOBIL decided to introduce versioned SSMS configurations to provide clearer overview. The version of an SSMS configuration is provided in the form '<major>.<minor>.<yymmdd>. It describes the latest versions of all relevant components at the day, the configuration is released. Whenever at least one of the contained components is released, a new configuration is released as well. This also means that not all components need to have an update.
> The section Configuration will list out all relevant components for docker-based installation as well as for installer-based. Updated components are marked respectively. As docker based installations do not support module updates, provided images will always contain the latest modules available.

# Configuration

**Previous configuration: [SSMS 3.6.220413](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=101417347)**

## Docker-based installation

| Component | Version | Changed |
| --- | --- | --- |
| ssms helm chart | **5.6.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.6.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.6.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.6.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | kobilsystems.azurecr.io/ssms/gossip:4.2.20 |     |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.6.3** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.6.3** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | 3.6.1 |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | 3.6.2 | 3.6.2 | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | 3.6.1 | 3.6.1 |     |
| asm | **3.6.3** | **3.6.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| pam | 3.6.0 | 3.6.0 |     |
| secovid | 3.6.1 | 3.6.1 |     |
| som | 3.6.1 | 3.6.1 |     |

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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.6.220419%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.6.220419%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++&src=confmacro)

# Known Issues

| key | summary | customfield\_10503 |
| --- | --- | --- |
| Jira project doesn't exist or you don't have permission to view it.<br><br>[View these issues in Jira](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C%22SSMS-3.6.220419%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+Resolution+not+in+%28%22Rejected%22%2C+%22Cannot+Reproduce%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++&src=confmacro) |     |     |

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2057](https://documentation.kobil.com/jira/browse/MUL-2057?src=confmacro) | [SSMS fails on pollAllDeviceEvents when a TMS was processed to a user who has an active device that never logged in](https://documentation.kobil.com/jira/browse/MUL-2057?src=confmacro) | AsmServiceWs.pollAllDeviceEvents can fail with a NullPointerException, when a TMS message times out or fails that was sent to a user (leaving out astDeviceId). In this case no valid astDeviceId exists and therefore the following fields cannot be set in the event: <br><br>*   clientOsVersion<br>*   clientRisks<br>*   clientTypeName<br>*   sdkVersion |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.6.220419%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++&src=confmacro)