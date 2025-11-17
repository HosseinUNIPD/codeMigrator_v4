# Release Notes SSMS 3.7.220712

|     |     |
| --- | --- |
| SSMS Configuration | 3.7.220712 |
| Release date | 12.07.2022 |
| Release overview | *   ssms-svc image<br>*   ssms-mgt  image<br>*   ssms-cu image<br>*   gossiprouter image |

# Summary

This is a patch update to SSMS 3.7.220607. Please refer to Release notes section for what has been changed to the ssms-charts.

# Configuration

**Previous configuration: [Release Notes SSMS 3.7.220607](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=101424147)**

## Docker-based installation

| Component | Tag | Image Hash | Changed |
| --- | --- | --- | --- |
| ssms-mgt image | **kobilsystems.azurecr.io/ssms/mgt:3.7.4** | ```<br>  <br><br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-svc image | **kobilsystems.azurecr.io/ssms/svc:3.7.4** | ```<br>  <br><br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-cu image | **kobilsystems.azurecr.io/ssms/cu:3.7.4** | ```<br>  <br><br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | **kobilsystems.azurecr.io/ssms/gossip:4.2.22** | ```<br>  <br><br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | 3.7.3 |     |     |
| Tools |     |     |     |
| ssms-app-configuration | 3.7.3 |     |     |
| ssms-app-dbmigration | 3.7.0  |     |     |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | 3.7.2 | 3.7.2 |     |
| svm | 3.7.0 | 3.7.0 |     |
| asm | 3.7.3 | 3.7.3 |     |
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

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.7.220712%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++++++++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion%3D%22SSMS-3.7.220712%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc++++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2170](https://documentation.kobil.com/jira/browse/MUL-2170?src=confmacro) | [Set SameSite Flag for Cookie JSESSIONID](https://documentation.kobil.com/jira/browse/MUL-2170?src=confmacro) | The Cookie JSESSIONID is set without SameSite Flag. I.e. WebBrowsers are allowed to send the cookie to other servers than Origin. <br><br>This may allow for Cross-Site request forgery attacks (CSRF).<br><br>SameSite-Flag shall be set to "strict". <br><br>More information can be found here: \[[https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Set-Cookie](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Set-Cookie)\]<br><br>**Be aware that :** The Tomcat configuration will not be overwritten during an SSMS update. The new configuration take only place in case of a new SSMS installation. In case a customer is updating SSMS he must adjust the configuration manually.<br><br>**For Update :** edit SSMS\_INSTALLATION\_PATH/tomcat/conf/context.xml and add below line under <Context> tag as below :  <br>*<Context>*  <br>*<CookieProcessor sameSiteCookies="strict" />* |
| [MUL-2160](https://documentation.kobil.com/jira/browse/MUL-2160?src=confmacro) | [Improve error logs when TMS fail](https://documentation.kobil.com/jira/browse/MUL-2160?src=confmacro) | Improved if showing error codes from tomcat source. |
| [MUL-2155](https://documentation.kobil.com/jira/browse/MUL-2155?src=confmacro) | [Security fix to avoid technical details from beeing leaked in error message](https://documentation.kobil.com/jira/browse/MUL-2155?src=confmacro) | Certain error situations will lead to that SSMS shows stack traces (not including SSMS code places) and tomcat version identifier together with the error message. This has been fixed by adding a valve provided by Tomcat developers. <br><br>**Please note** that respective change will not be applied to server.xml.template automatically in an update, so that custom changes are not silently overwritten. The following Valve definition needs to be put in the Host-Section of the file  server.xml.template.<br><br>```<br><Host ...><br>    <Valve className="org.apache.catalina.valves.ErrorReportValve" showReport="false" showServerInfo="false" /><br></Host><br> <br>```<br><br>*   If you are updating an Installer-based deployment, respective change needs to be done on all nodes. You can find default server.xml.template file at the following location: ${SSMS\_INSTALL\_DIR}/templates/configutil/server.xml.template  <br>    The change will be applied with next deployment being done in SSMS-App-Configuration.<br>*   If you are updating a dockerized environment, please edit / create a configmap for server.xml.template, as described README.md of the ssms-charts. |
| [MUL-2125](https://documentation.kobil.com/jira/browse/MUL-2125?src=confmacro) | [Set default RamPercentage settings in SSMS Charts](https://documentation.kobil.com/jira/browse/MUL-2125?src=confmacro) | ssms-mgt, ssms-svc, and gossip-router are now run with parameters {{-XX:MaxRAMPercentage=80.0 -XX:InitialRAMPercentage=50.0 -XX:MinRAMPercentage=80.0 }}to make better use of the memory resources provided to the pods. Please note that percentage is taken from limits and not from requests.<br><br>Please note that the pods may acquire more memory than before after the update, even more memory than configured as memory request, if this is less than 50% of configured memory limit. |
| [MUL-2106](https://documentation.kobil.com/jira/browse/MUL-2106?src=confmacro) | [Dockerized ssms fails to create ASM-CA in fresh installations](https://documentation.kobil.com/jira/browse/MUL-2106?src=confmacro) | Conducting a fresh installation of SSMS will fail, when database.mgtUser is configured differently to database.adminUser *and* the user has not yet been created or already has sufficient privileges on the database tables in the adminUser's scope. <br><br>The master-cu job tries to access svm\_issuercertificates table *before* the grant scripts have been run that would allow such access and therefore fails. You will see error logs similar to the following:<br><br>```<br>com.kobil.ssms.configuration.exception.ConfigurationUtilityException: Could not generate ASM-CA.<br>        at com.kobil.ssms.configuration.headless.helpers.DeploymentStepHelper.generateAsmCa(DeploymentStepHelper.java:235) ~[ssms-app-configuration.jar:3.7.2-SNAPSHOT]<br>        at com.kobil.ssms.configuration.headless.ConfigurationStep$5.perform(ConfigurationStep.java:250) ~[ssms-app-configuration.jar:3.7.2-SNAPSHOT]<br>        at com.kobil.ssms.configuration.headless.HeadlessStarter.performConfiguration(HeadlessStarter.java:156) ~[ssms-app-configuration.jar:3.7.2-SNAPSHOT]<br>        ...<br>```<br><br>### Workaround<br><br>When you encounter this issue in an SSMS version that has not been fixed yet, you can easily work around the issue with the following procedure:<br><br>1.  Make sure that previously run helm install has terminated.<br>2.  For the first installation, make sure that database.mgtUser is configured in deployment values with the *same* name and password that is used for database.adminUser.   <br>    This will make sure that installing ASM-CA does not fail because of missing privileges. <br>3.  Configure deployment values with the real values for database.mgtUser (and database.svcUser, respectively). <br>4.  Redeploy ( helm-upgrade ) the SSMS.<br>5.  If ssms pods are not restarted automatically by kubernetes, please delete them to trigger pod restart. |
| [MUL-2081](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | [Simple search doesn't work in audit view](https://documentation.kobil.com/jira/browse/MUL-2081?src=confmacro) | While KERNEL Auditing view is showing display names of modules, which the simple search will not accept as search criteria. Please use module ID for searches instead. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |

[9 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%29+AND+%28fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%2C+%22SSMS-3.5.211117%22%2C+%22SSMS-3.5.211126%22%2C+%22SSMS-3.6.211130%22%2C+%22SSMS-3.6.211222%22%2C+%22SSMS-3.6.220413%22%2C+%22SSMS-3.6.220419%22%2C%22SSMS-3.7.220425%22%2C%22SSMS-3.7.220510%22%2C%22SSMS-3.7.220607%22%2C%22SSMS-3.7.220712%22%29+OR+Resolution+%3D+%22Known+Error%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+desc+&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-2119](https://documentation.kobil.com/jira/browse/MUL-2119?src=confmacro) | [Solve cve-2022-1271](https://documentation.kobil.com/jira/browse/MUL-2119?src=confmacro) | Updated base image because of known vulnerabilities. |
| [MUL-2130](https://documentation.kobil.com/jira/browse/MUL-2130?src=confmacro) | [Solve cve-2022-29824](https://documentation.kobil.com/jira/browse/MUL-2130?src=confmacro) | Updated base image because of known vulnerabilities. |
| [MUL-2131](https://documentation.kobil.com/jira/browse/MUL-2131?src=confmacro) | [Updated jgroups gossip router to 4.2.21](https://documentation.kobil.com/jira/browse/MUL-2131?src=confmacro) | Udpated jgroups gossip router to 4.2.21 due to known vulnerabilities |

[3 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.7.220712%22%29++AND+resolution%3D%22Done%22+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++++++++++++++++&src=confmacro)