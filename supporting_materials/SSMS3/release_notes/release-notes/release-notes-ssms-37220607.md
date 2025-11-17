# Release Notes SSMS 3.7.220607

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.220607 |
| Release date | 07.06.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   ssms-app-configuration<br>*   Installer<br>*   Module kernel<br>*   Module asm |

# Summary

This is a patch update to SSMS 3.7.220510. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.220510](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=101420536)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.3** | ```<br>sha256:6bfdc648c5a7d73f82cfb346823af6a08f232920f9d6f88fc8df4a29588ff6db<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.3** | ```<br>sha256:23a756ec7caa8802edd2120712415412a18746aa6448c48fa7fa74e609b99955<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.3** | ```<br>sha256:4a6124269767c5e4d50782eea1163e99b20193142bf3fcbeeba6d48c9db4db83<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | kobilsystems.azurecr.io/ssms/gossip:4.2.21 | ```<br>sha256:86fc1eb408c017643b8da515ad65309cd644d6676c61488d1e36025366c8625b<br>``` |     |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.7.3** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | **3.7.3** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-app-dbmigration | 3.7.0  |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | **3.7.2** | **3.7.2** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| svm | 3.7.0 | 3.7.0 |     |
| asm | **3.7.3** | **3.7.3** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.220607%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.220607%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++&src=confmacro)

# Known Issues

| key | summary | customfield\_10503 |
| --- | --- | --- |
| Jira project doesn't exist or you don't have permission to view it.<br><br>[View these issues in Jira](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.20220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc++++&src=confmacro) |     |     |

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2107](https://documentation.kobil.com/jira/browse/MUL-2107?src=confmacro) | [CA Certificate Upload not working proper](https://documentation.kobil.com/jira/browse/MUL-2107?src=confmacro) | The dialog for the CA certificate upload is not working proper. The CA password input has no effect. This causes the following issues:<br><br>*   If the CA certificate request and the CA certificate upload is done within the same CU session the CA password, entered during CA certificate upload, has no effect. In this case the CA certificate upload will always work no matter if the entered CA password is correct or not.<br>*   If the CA certificate request and the CA certificate upload is not done within the same CU session the CA password validation will always fail. |
| [MUL-2108](https://documentation.kobil.com/jira/browse/MUL-2108?src=confmacro) | [Fix ABSsyncV1 and make it multi-tenant capable](https://documentation.kobil.com/jira/browse/MUL-2108?src=confmacro) | Fixed bugs to make ABSsyncV1 work in multi-tenant setups.  |
| [MUL-2109](https://documentation.kobil.com/jira/browse/MUL-2109?src=confmacro) | [cannot enable logging for UDID hash values](https://documentation.kobil.com/jira/browse/MUL-2109?src=confmacro) | Docker-based SSMS did not allow for logging device integrity hashes. This has been added. |
| [MUL-2110](https://documentation.kobil.com/jira/browse/MUL-2110?src=confmacro) | [Vulnerability GHSA-57j2-w4cx-62h2 of gson library](https://documentation.kobil.com/jira/browse/MUL-2110?src=confmacro) | Updated gson library because of known vulnerabilities. |

[4 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.220607%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++++++&src=confmacro)