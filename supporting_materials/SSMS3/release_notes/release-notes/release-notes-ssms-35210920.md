# Release Notes SSMS 3.5.210920

|     |     |
| --- | --- |
| SSMS Configuration | 3.5.210920 |
| Release date | 20.09.2021 |
| Release overview | *   ssms-app-dbmigration<br>*   SSMS-CU image<br>*   SSMS Installer |

*   [Summary](#summary)
*   [Configuration](#configuration)
    *   [Docker-based installation](#docker-based-installation)
    *   [Installer-based installation](#installer-based-installation)
*   [Pre-update steps](#pre-update-steps)
*   [Features / Changes](#features-changes)
*   [Known Issues](#known-issues)
*   [Bug Fixes](#bug-fixes)

# Summary

This is a hotfix release for SSMS 3.5.2. Please refer to Section Bug Fixes for further details.

> [!WARNING]
> SSMS 3 supports docker-based as well as installer-based installations. Respective components, like charts, images or installer, may develop independently with respect to their hotfix version. KOBIL decided to introduce versioned SSMS configurations to provide clearer overview. The version of an SSMS configuration is provided in the form '<major>.<minor>.<yymmdd>. It describes the latest versions of all relevant components at the day, the configuration is released. Whenever at least one of the contained components is released, a new configuration is released as well. This also means that not all components need to have an update.
> The section Configuration will list out all relevant components for docker-based installation as well as for installer-based. Updated components are marked respectively. As docker based installations do not support module updates, provided images will always contain the latest modules available.

# Configuration

**Previous configuration: SSMS-3.5.2**

## Docker-based installation

| Component | Version | Changed |
| --- | --- | --- |
| ssms helm chart | **5.4.1** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| ssms-mgt image | [kobilsystems.azurecr.io/ssms/mgt:3.5.2](http://kobilsystems.azurecr.io/ssms/mgt:3.5.2) |     |
| ssms-svc image | [kobilsystems.azurecr.io/ssms/svc:3.5.2](http://kobilsystems.azurecr.io/ssms/svc:3.5.2) |     |
| ssms-cu image | **[kobilsystems.azurecr.io/ssms/cu:3.5.4](http://kobilsystems.azurecr.io/ssms/cu:3.5.4)** | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| gossiprouter image | [kobilsystems.azurecr.io/ssms/gossip:4.2.15.1.Final](http://kobilsystems.azurecr.io/ssms/gossip:4.2.15.1.Final) |     |

## Installer-based installation

| Component | Current version |     | Changed |
| --- | --- | --- | --- |
| ssms-installer | **3.5.4** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Tools |     |     |     |
| ssms-app-configuration | 3.5.3 |     |     |
| ssms-app-dbmigration | **3.5.3** |     | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |
| Modules |     |     |     |
|     | Version in installer | Latest version  | Changed |
| kernel | 3.5.1 | 3.5.1 |     |
| svm | 3.5.1 | 3.5.1 |     |
| asm | 3.5.1 | 3.5.1 |     |
| pam | 3.5.1 | 3.5.1 |     |
| secovid | 3.5.0 | 3.5.0 |     |
| som | 3.5.0 | 3.5.0 |     |

# Pre-update steps

| Key | Summary |
| --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType+in+%28story%2Cbug%29+and+fixVersion%3D%22SSMS-3.5.2%22+and+%22Release+Note%22+is+not+empty+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+labels+%3D%22preUpgrade%22+order+by+key+asc++++&src=confmacro)

# Features / Changes

| Key | Summary | Release Note |
| --- | --- | --- |

[No issues found](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dstory+and+fixVersion+in+%28SSMS-3.5.1%2C+%22SSMS-3.5.2%22%2C+%22SSMS-3.5.210920%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc++++++++&src=confmacro)

# Known Issues

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1801](https://documentation.kobil.com/jira/browse/MUL-1801?src=confmacro) | [Signer view -> Remove Signers button doesn't show error when expected](https://documentation.kobil.com/jira/browse/MUL-1801?src=confmacro) | ASM-> Tokens -> Signers view - added error messaged when click "Remove Singers" without selecting row from table |
| [MUL-1802](https://documentation.kobil.com/jira/browse/MUL-1802?src=confmacro) | [Error message is not displayed while a signer with policy try to be removed](https://documentation.kobil.com/jira/browse/MUL-1802?src=confmacro) | update ticket |
| [MUL-1824](https://documentation.kobil.com/jira/browse/MUL-1824?src=confmacro) | [SSMS-GUI device view responds slowly](https://documentation.kobil.com/jira/browse/MUL-1824?src=confmacro) | SSMS-GUI Device view is very slow, when there are thousands of device records are fetched from Database. |
| [MUL-1848](https://documentation.kobil.com/jira/browse/MUL-1848?src=confmacro) | [Fixed dialog heading and localization of switch tenant dialog](https://documentation.kobil.com/jira/browse/MUL-1848?src=confmacro) | Switch Tenant dialog had following issues :<br><br>  1. The heading was incorrect.<br><br>  2. Error messages were not displayed in German language. |
| [MUL-1850](https://documentation.kobil.com/jira/browse/MUL-1850?src=confmacro) | [Edit Activation Code: Wrong error message](https://documentation.kobil.com/jira/browse/MUL-1850?src=confmacro) | ASM->Users->Edit Activation Code: wrong error message:<br><br>1.  Unneeded error now does not appear in case of activation dialog opening or actions on its side.<br>2.  Warning code that was in a bug now has appropriate message in resources |
| [MUL-1851](https://documentation.kobil.com/jira/browse/MUL-1851?src=confmacro) | [ASM- GroupView Import - Validation check doesn't work](https://documentation.kobil.com/jira/browse/MUL-1851?src=confmacro) | ASM->Group view provides functionality to import group settings. Some error messages are broken, e.g. when you "execute" import but nothing has been selected. |
| [MUL-1852](https://documentation.kobil.com/jira/browse/MUL-1852?src=confmacro) | [Assign Version Update dialog doesn't display error message properly](https://documentation.kobil.com/jira/browse/MUL-1852?src=confmacro) | Fixed layout to display parse date error on dialogs:  <br>"ASM->Versions->Versions-Updates->Assign Version-Update."  <br>"App Security Management->Users->Add Activation No." |
| [MUL-1865](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | [Disable advanced setting "Enable Operator Credential Authentication" in docker-based installations](https://documentation.kobil.com/jira/browse/MUL-1865?src=confmacro) | SSMS allows operators to authenticate with username and password. This feature can be turned off in SSMS advanced settings. Please make sure to not turn it off in docker-based deployments, as client-certificate based authentication is not supported there. <br><br>### **Workaround for SSMS versions without fix**<br><br>Please make sure to provide proper settings already in deployment parameters. You can revert falsely changed configuration by doing a rolling re-deployment to your cluster.  |
| [MUL-1868](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | [Assign Version-Update - Error are not displayed in red color](https://documentation.kobil.com/jira/browse/MUL-1868?src=confmacro) | Error messages in Assign Version Update dialog are not displayed in red color.  |
| [MUL-1869](https://documentation.kobil.com/jira/browse/MUL-1869?src=confmacro) | [report entries for users managed by role do not appear](https://documentation.kobil.com/jira/browse/MUL-1869?src=confmacro) | If a role is restricted to a set of users ("managed by" functionality), operators of that role cannot find ASM-reporting entries of the users they are allowed to manage.<br><br>Now the issue is fixed, ASM-reporting entries are there. |
| [MUL-1870](https://documentation.kobil.com/jira/browse/MUL-1870?src=confmacro) | [Advanced Settings: page reload does not revert incorrect values](https://documentation.kobil.com/jira/browse/MUL-1870?src=confmacro) | When entering a wrong value in Advanced Setting dialog, an error message is shown and the changes cannot be saved. Due to a bug, incorrect values will not be reverted, when reloading the page.  |
| [MUL-1871](https://documentation.kobil.com/jira/browse/MUL-1871?src=confmacro) | [Relax limitations of test license](https://documentation.kobil.com/jira/browse/MUL-1871?src=confmacro) | SSMS deployments package a test license that allows for easy setup of test systems. Due to maxPortals limit of previous test licenses prevented certain test scenarios in multi-tenant environments. This setting has been increase.  |
| [MUL-1887](https://documentation.kobil.com/jira/browse/MUL-1887?src=confmacro) | [Bad error message in ASM Reporting, when IAM URL is not configured and activation fails](https://documentation.kobil.com/jira/browse/MUL-1887?src=confmacro) | In case of incorrect IAM configuration - failed actions in ASM Reporting table will show more informative reason in 'Details' section. |
| [MUL-1889](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) | [Ref.: Updating a property must not fail if the flags supplied do not match](https://documentation.kobil.com/jira/browse/MUL-1889?src=confmacro) | Properties can be created / updated via the following interfaces:<br><br>*   KERNEL SVC SOAP method setProperty<br>*   ASM SVC SOAP method setProperty<br>*   AST command setProperty<br><br>Updating a property must not fail if the flags supplied do not match the current flags in the database. Note that changes to the flags during the property update will be ignored. That means it is still not possible to update the flags of an existing property.<br><br>ATTENTION: The SOAP methods will not return the error code PROPERTY\_FLAG\_MUST\_NOT\_CHANGE any more! |
| [MUL-1903](https://documentation.kobil.com/jira/browse/MUL-1903?src=confmacro) | [Ref-3.6: Unusable database index after db-migration](https://documentation.kobil.com/jira/browse/MUL-1903?src=confmacro) | This issue only affects systems that are based on Oracle 12c only.  <br>The former migration to SSMS 2.12.0 could lead into unusable indexes at several database tables. The current migration resolves this issue by rebuilding the affected indexes.<br><br>**ATTENTION:** Migration scripts will rebuild indexes online. **This requires respective oracle database licenses!** |
| [MUL-1921](https://documentation.kobil.com/jira/browse/MUL-1921?src=confmacro) | [Deployment of customer specific SSL keystores leads to unexpected results](https://documentation.kobil.com/jira/browse/MUL-1921?src=confmacro) | SSMS replaced all certificates from the trust chain with KOBIL root and intermediate CA, when deploying a custom keystore for TLS endpoints in sssms-app-configuration utility. This bug has been fixed in SSMS-3.7.220510. |
| [MUL-1930](https://documentation.kobil.com/jira/browse/MUL-1930?src=confmacro) | [Error Invalid identifier, when accessing properties via SOAP API](https://documentation.kobil.com/jira/browse/MUL-1930?src=confmacro) | Fixed issue at getting Properties via SOAP when MGT and SVC database user are different for Oracle DB. |
| [MUL-1944](https://documentation.kobil.com/jira/browse/MUL-1944?src=confmacro) | [Edit Push Notification dialog does not allow to change comment field](https://documentation.kobil.com/jira/browse/MUL-1944?src=confmacro) | Added ability to change comment filed for token based and certificate based push configurations. |
| [MUL-1946](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) | [Requirements to LOB handling for ORACLE database migration](https://documentation.kobil.com/jira/browse/MUL-1946?src=confmacro) |  This issue only affects migrations on Oracle Database. <br><br>Database migration scripts for Oracle Database of SSMS 2.12 and higher will convert certain LOB types to SECUREFILE LOB type. This requires following:<br><br>*   Please make sure that db\_securefile system parameter is set to PREFERRED. This parameter can be different, when the database system has been migrated from an earlier Oracle DB version like 11g or 12cR1. You can ensure setting with the following command:<br>    <br>    ```<br>    alter system set db_securefile='PREFERRED' scope=both;<br>    ```<br>    <br><br>*   SECUREFILE LOB type requires that targeted tablespace uses Automatic Segment Storage Management (ASSM). Please check that tablespace that contains database objects for SSMS is configured accordingly. You can check with following statement:<br>    <br>    ```<br>    select TABLESPACE_NAME, SEGMENT_SPACE_MANAGEMENT from dba_tablespaces;<br>    ``` |
| [MUL-1966](https://documentation.kobil.com/jira/browse/MUL-1966?src=confmacro) | [ASM-> Groups-> Import-box dropdown does not filter group names correctly](https://documentation.kobil.com/jira/browse/MUL-1966?src=confmacro) | The filters applied to the table view were not applied to the dropdown box.  |
| [MUL-1988](https://documentation.kobil.com/jira/browse/MUL-1988?src=confmacro) | [Automatic creation of range partitions for table asm\_reporting](https://documentation.kobil.com/jira/browse/MUL-1988?src=confmacro) | According to a missing partition for the DB table asm\_reporting it is not possible to write reports to database. In some scenarios ASM sessions can fail, especially in the course of TMS message processing.<br><br>### Workaround:<br><br>The missing partitions can be created with the following SQL statement:<br><br>```<br>ALTER TABLE asm_reporting ADD PARTITION P13 VALUES LESS THAN (TO_DATE('01-01-2022','DD-MM-YYYY'));<br>ALTER TABLE asm_reporting ADD PARTITION P14 VALUES LESS THAN (TO_DATE('01-02-2022','DD-MM-YYYY'));<br>ALTER TABLE asm_reporting ADD PARTITION P15 VALUES LESS THAN (TO_DATE('01-03-2022','DD-MM-YYYY'));<br>```<br><br>These statements can be executed while SSMS is running.<br><br>The work-around will manually allocate three additional partitions to cover until 1st March, 2022. Please make sure to update to a newer and fixed SSMS version until then. |
| [MUL-1995](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | [Hotfix for CVE-2021-44228, CVE-2021-45046 and CVE-2021-45105 (log4j2)](https://documentation.kobil.com/jira/browse/MUL-1995?src=confmacro) | Critical vulnerabilities were found in SSMS's 3rd-party-library log4j (see [https://logging.apache.org/log4j/2.x/security.html](https://logging.apache.org/log4j/2.x/security.html)).<br><br>### Workaround: <br><br>For older versions these are the possible workaround solutions:<br><br>*   CVE-2021-44228 can be worked around by either removing class JndiLookup.class from all instances of log4j2.<version>.jar or by setting parameter "-Dlog4j2.formatMsgNoLookups=false".<br>*   CVE-2021-45046 is a modification of CVE-2021-44228 that does not require that the attacker can control the log message. Instead, an attacker who can control thread context maps (MDC), would be able to inject JNDI-Lookups, which are already defined in the pattern layout of the messages. This basically weakens the approach to set "-Dlog4j2.formatMsgNoLookups=false", as this only covers the message itself. KOBIL confirms that all values that are expanded from thread context maps, are either not controllable by the attacker at all (e.g. nodeType) or are sufficiently verified, so that they cannot contain any active expressions (e.g. traceContext, sessionId). I.e. this variation of the attack cannot be mounted. <br>*   CVE-2021-45105 constitutes a DoS attack. An attacker that can control (thread) context maps can mount this attack by introducing an endless recursion. KOBIL confirms that value checking sufficiently counters this attack. An attacker is not able to inject active expressions into the log stream. |
| [MUL-2078](https://documentation.kobil.com/jira/browse/MUL-2078?src=confmacro) | [SetPIN fails in GlobalPinMode if the mode was configured per AppVersion (and not in ASM Advanced Settings)](https://documentation.kobil.com/jira/browse/MUL-2078?src=confmacro) | When using AsmManagementWs#setPin to set a user global pin, SSMS falsely checked that you enabled Global PIN mode in AsmAdvancedSettings. This is not correct, if Global PIN mode was enabled on ASM version level instead of advanced settings. This check has been removed. |
| [MUL-2087](https://documentation.kobil.com/jira/browse/MUL-2087?src=confmacro) | [Ref. SetPIN fails in GlobalPinMode if the mode was configured per AppVersion (and not in ASM Advanced Settings)](https://documentation.kobil.com/jira/browse/MUL-2087?src=confmacro) | When using AsmManagementWs#setPin to set a user global pin, SSMS falsely checked that you enabled Global PIN mode in AsmAdvancedSettings. This is not correct, if Global PIN mode was enabled on ASM version level instead of advanced settings. This check has been removed. |

[24 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+affectedVersion+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%29+and+fixVersion+not+in+%28%22SSMS-3.0.0%22%2C+%22SSMS-3.0.1%22%2C%22SSMS-3.1.1%22%2C%22SSMS-3.1.2%22%2C%22SSMS-3.2.0%22%2C%22SSMS-3.2.1%22%2C%22SSMS-3.3.0%22%2C%22SSMS-3.4.0%22%2C%22SSMS-3.4.1%22%2C%22SSMS-3.5.0%22%2C%22SSMS-3.5.1%22%2C%22SSMS-3.5.2%22%2C%22SSMS-3.5.210920%22%29+AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+AND+NOT+%22Release+Note%22+%7E+%22%3Cinternal%3E%22+order+by+key+asc+++&src=confmacro)

# Bug Fixes

| Key | Summary | Release Note |
| --- | --- | --- |
| [MUL-1880](https://documentation.kobil.com/jira/browse/MUL-1880?src=confmacro) | [SSMS 3.5.2 installation has failed in Windows](https://documentation.kobil.com/jira/browse/MUL-1880?src=confmacro) | It was not possible to install SSMS-3.5.2 with Installer on Windows operating systems . This has been fixed now. |
| [MUL-1882](https://documentation.kobil.com/jira/browse/MUL-1882?src=confmacro) | [Tenant DEACTIVATION\_REQUESTED status is not migrated successfully](https://documentation.kobil.com/jira/browse/MUL-1882?src=confmacro) | Fixed several points in migration scripts for MySQL, MSSQL and Oracle from 153 to 154 version:<br><br>*   Script did not throw an exception when it could not end successfully.<br>*   Migration from Tenant status 2(DEACTIVATION\_REQUESTED) to record in kernel\_event\_request did not work as expected. |

[2 issues](https://documentation.kobil.com/jira/secure/IssueNavigator.jspa?reset=true&jqlQuery=project%3DMUL+and+issueType%3Dbug+and+fixVersion+in+%28%22SSMS-3.5.210920%22%29++AND+NOT+%22Release+Note%22+%7E+%22DEV-internal%22+order+by+key+asc+++++++++&src=confmacro)