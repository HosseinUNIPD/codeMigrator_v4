# Release Notes SSMS 3.7.220912

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.220912 |
| Release date | 12.09.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.220712. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.220831](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=109221819)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.7** | ```<br>sha256:83a4060b2815f83b0a45931217f39ea940d360d3eb139ca9b4ba10c266a090da<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.7** | ```<br>sha256:1e55116cd4b4ddcbf8a50b31a4b7147cbc91f20b511095b16707e932774d15ce<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.7** | ```<br>sha256:d9bc58fa59e1bd32beea131a9256b7020b05c4a90f0e98aeaef6f6c35321dda7<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.26** | ```<br>sha256:39382a33d8c2d1e40390fb7cd95d013511dc6c05b89928771cc36fd9fb8fafde<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | 3.7.4 |     |     |
| Tools |     |     |     |
| ssms-app-configuration | 3.7.5 |     |     |
| ssms-app-dbmigration | 3.7.1  |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | 3.7.4 | 3.7.4 |     |
| svm | 3.7.1 | 3.7.1 |     |
| asm | 3.7.4 | 3.7.4 |     |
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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.220912%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++++++++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.220912%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2215](https://documentation.kobil.com/jira/browse/MUL-2215?src=confmacro) | [Login state of AST-Devices is not always correctly updated on session timeout](https://documentation.kobil.com/jira/browse/MUL-2215?src=confmacro) | When session timeout of an AST-Device occurred, while the AST-protocol was not in ServerIdleControl state, the following was logged in level WARN:<br><br>```<br>Could not determine tenantId while trying to cleanup an invalidated session.<br><br>```<br><br>This led to that AST-Devices of such sessions were not correctly cleaned up in the database. E.g., "active" state was not set to false. Consequently, those devices were considered "online" until next restart of respective SSMS-SVC node. |
| [MUL-2212](https://documentation.kobil.com/jira/browse/MUL-2212?src=confmacro) | [AST-Device "online" status is not correctly shown](https://documentation.kobil.com/jira/browse/MUL-2212?src=confmacro) | Fixed issue with incorrect devices "online" status shown on Asm Devices screen. This was due to SSMS was retrieving device data from cache instead of retrieving from database. |
| [MUL-2204](https://documentation.kobil.com/jira/browse/MUL-2204?src=confmacro) | [Allow browser to communicate with IAM-server](https://documentation.kobil.com/jira/browse/MUL-2204?src=confmacro) | When IAM-login is enabled, re-login in SSMS-GUI can fail in certain browsers (e.g. Microsoft Edge) due to Content Security Policy headers.  |
| [MUL-2200](https://documentation.kobil.com/jira/browse/MUL-2200?src=confmacro) | [Update test licence](https://documentation.kobil.com/jira/browse/MUL-2200?src=confmacro) | The new test license will be valid until 2025-02-03. |
| [MUL-2199](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | [SSMS does not correctly set memory limits under kubernetes or openshift, if cgroups v2 of the underlying linux OS is used.](https://documentation.kobil.com/jira/browse/MUL-2199?src=confmacro) | **OpenJRE runtime older than jdk8u372-b07 ignores Kubernetes resource limits for memory, when run on a container environment that uses cgroups v2. This can lead to much more heap memory being acquired than is actually available to the container. KOBIL recommends to not use cgroups v2 with SSMS versions prior to SSMS-3.7.230510 in dockerized deployments.**<br><br>Cgroups allows to control resource limits of processes under linux. This is used by kubernetes or openshift to enforce container resource limits (like CPU and memory). Cgroups v2 is the next version of cgroups, and is already default for many Linux distributions. <br><br>Depending on the concrete kubernetes or openshift version and the properties of the underlying OS, cgroups v2 can be used. Please refer to the product documentation of your container system for further details, like<br><br>*   [openshift](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)  <br>    ([https://access.redhat.com/documentation/en-us/red\_hat\_enterprise\_linux/8/html/managing\_monitoring\_and\_updating\_the\_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications\_managing-monitoring-and-updating-the-kernel)](https://access.redhat.com/documentation/en-us/red_hat_enterprise_linux/8/html/managing_monitoring_and_updating_the_kernel/using-cgroups-v2-to-control-distribution-of-cpu-time-for-applications_managing-monitoring-and-updating-the-kernel)) <br>*   [kubernetes](https://kubernetes.io/docs/concepts/architecture/cgroups/)  <br>    ([https://kubernetes.io/docs/concepts/architecture/cgroups/](https://kubernetes.io/docs/concepts/architecture/cgroups/))<br><br>Because Java Runtime Environment (JRE) has own memory management, it needs to know about resource limits for memory, especially when following the best practice to define JRE heap sizes as a percentage of available memory. See [https://bugs.openjdk.org/browse/JDK-8230305](https://bugs.openjdk.org/browse/JDK-8230305) for a detailed issue description. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[9 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C+%22SSMS-3.7.220912%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%2C+%22SSMS-3.7.220817%22%2C+%22SSMS-3.7.220831%22%2C%22SSMS-3.7.220912%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+++++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2194](https://documentation.kobil.com/jira/browse/MUL-2194?src=confmacro) | [Use new ubi-micro based images for dockerized SSMS](https://documentation.kobil.com/jira/browse/MUL-2194?src=confmacro) | Images are now built on ubi-micro images to avoid potentially risky linux commands like awk, head, tail, or curl. |

[1 issue](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.220912%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++++++++++++++++++++&src=confmacro)