# Special Variables

*   [Technical Specification](#technical-specification)
*   [Available Variables](#available-variables)
    *   [saveAsmAuditToReporting](#saveasmaudittoreporting)
    *   [verifyActiveDevicesPeriod](#verifyactivedevicesperiod)
    *   [verifyActiveDevicesAge](#verifyactivedevicesage)
    *   [verifySessionCleanupPeriod](#verifysessioncleanupperiod)
    *   [verifySessionCleanupDelay](#verifysessioncleanupdelay)
    *   [ignoreTimeGapBetweenLoginParts](#ignoretimegapbetweenloginparts)
    *   [correctSoapResponse](#correctsoapresponse)
    *   [allowDefineGlobalPin](#allowdefineglobalpin)
    *   [writeReportWithMultiInsert](#writereportwithmultiinsert)
    *   [pushNotificationSimulation](#pushnotificationsimulation)
    *   [pushNotificationSimulationSleep](#pushnotificationsimulationsleep)
    *   [skipCertificateExpireCheck](#skipcertificateexpirecheck)
    *   [iosPnFormat](#iospnformat)
    *   [applyPortalAccessFlags](#applyportalaccessflags)
*   [Related tickets¶](#related-tickets)
*   [Attachments](#attachments)

 **![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note:** several links in this confluence page requires access to the old Redmine (wiki) of SSMS. Not everything is currently (04-2020) moved to this location.

  

![_info_](./attachments/_info_.svg){:height="16px" width="16px"} Section about SSMS Special Variables able to be used and set within Kernel Advance-Settings. Listing and description.

 ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Please note always the description, it may give very important information about who shall use this variable and how.

## Technical Specification

Actual version:

*   [SSMS\_Special\_Variables\_03.docx](https://documentation.kobil.com/attachments/download/39967/SSMS_Special_Variables_03.docx)

Old versions

*   [SSMS\_Special\_Variables\_02.docx](https://kred01.kobil.com/attachments/download/29315/SSMS_Special_Variables_02.docx)  
    Attached to ticket [#35860](https://documentation.kobil.com/issues/35860).

## Available Variables

### saveAsmAuditToReporting

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`saveAsmAuditToReporting`**  <br>• boolean  <br>• default `false` (not set)  <br>• definition scope: KernelSettings  <br>• using scope: ASM  <br>• related Ticket [#35860](https://documentation.kobil.com/issues/35860) | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• Its using scope is for modul **ASM** only  <br>• If this is set all Audit Records in **ASM**\-Module will be also written in the ASM Reporting table. Its value is true or false. Default is false. By default this variable must only be set in case it must be set to true due to customer reasons.  <br>This is an exception for Migros-Bank for next release. In future release this will be.  <br>   <br>It is implemented in `AsmModuleControlMgt.listenSettings`. The `ASMModulControl` property `auditToReporting` (Boolean) keeps the flag and is available using `ASMModuleControl.isAuditToReporting` | • SSMS 2.6  <br>• [New\_to\_261](https://documentation.kobil.com/projects/ssms/wiki/New_to_261),  <br>• [#35860](https://documentation.kobil.com/issues/35860), asm 1.7.0 |

  

### verifyActiveDevicesPeriod

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`verifyActiveDevicesPeriod`**  <br>• int  <br>• default 0 (not active)  <br>• using scope: ASM | If this is set the AsmActiveDeviceCleanerTask will be executed on every SVC Node with an **ASM**\-Module. The `verifyActiveDevicesPeriod` defines the interval (in minutes) in which the tasks is executed. A value of `0` means that the task is not started at all.  <br>Note: If the configuration for the task is adjusted the task will be executed immediately. | • SSMS 2.6.9,  <br>• asm 1.7.12 |

  

### verifyActiveDevicesAge

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`verifyActiveDevicesAge`**  <br>• int  <br>• default 120  <br>• using scope: ASM | This value defines the needed amount of time since the lastLoginTime (in minutes) of a device, before it will be forcefully deactivated inside the database. This only applies to devices which do not have a session anymore. | • SSMS 2.6.9,  <br>• asm 1.7.12 |

  

### verifySessionCleanupPeriod

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`verifySessionCleanupPeriod`**  <br>• int  <br>• default 0 (not active)  <br>• using scope: ASM | If this is set the AsmSessionCleanerTask will be executed on every SVC Node with an **ASM**\-Module. The `verifySessionCleanupPeriod` defines the interval (in minutes) in which the tasks is executed. A value of `0` means that the task is not started at all.  <br>Note: If the configuration for the task is adjusted the task will be executed immediately. | • SSMS 2.6.9,  <br>• asm 1.7.12 |
| **`verifySessionCleanupPeriod`**  <br>• int  <br>• default 5  <br>• using scope: ASM | With the release of ASM 1.7.18 the AsmSessionCleanerTask is mandatory.  <br>**The not listed parameters are identical to the parameters mentioned above.**  <br>The AsmSessionCleanerTask will be executed on every SVC Node with an **ASM**\-Module. The `verifySessionCleanupPeriod` defines the interval (in minutes) in which the tasks is executed. A deactivation of this task is no longer possible.  <br>Note: If the configuration for the task is adjusted the task will be executed immediately. | • 2.6.9,  <br>• asm 1.7.18 |

  

### verifySessionCleanupDelay

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`verifySessionCleanupDelay`**  <br>• int  <br>• default 30000  <br>• using scope: ASM | When a sessions is checked, the current time is compared against the sessions lastActive and maxInactive timestamps.  <br>Additional to the current time we will add this value (in milliseconds), to allow an additional delay. If the session is older than this time, it will be disposed from the SSMS Server. | • SSMS 2.6.9,  <br>• asm 1.7.12 |

  

### ignoreTimeGapBetweenLoginParts

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`ignoreTimeGapBetweenLoginParts`**  <br>• boolean  <br>• default false  <br>• related Ticket SSMSMAINT-209  <br>• using scope: asm | Long running AST-logins arised during mass tests and at several customers. This lead to failed logins due to long time gaps between AST-commands AppStartup and DeviceHello, because SSMS ensures, that there are no long gaps. When the special variable "ignoreTimeGapBetweenLoginParts=true" is set, the SSMS will not validate the gaps. This increases performance, but decreases security.  <br>Detail: When the special variable "ignoreTimeGapBetweenLoginParts=true" is set, AppStartup will not write to JGroups's replication map and DeviceHello will not read from there. | • asm 2.1.16<br><br>• removed since SSMS-3.9.0 |

  

### correctSoapResponse

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`correctSoapResponse`**  <br>• boolean  <br>• default true  <br>• related Ticket [#68378](https://documentation.kobil.com/issues/68378)  <br>• using scope: kernel | In certain cases (e.g. when authentication did not succeed) SSMS answered SOAP-requests with a http-redirection to a HTML page. SSMS must provide a correct SOAP-response containing a SOAP Fault in these cases.  <br>To be backward-compatible, this new behaviour can be deactivated by setting the special variable "correctSoapResponse=false" | • SSMS 2.8.8,  <br>• kernel 2.1.14 |

  

### allowDefineGlobalPin

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`allowDefineGlobalPin`**  <br>• boolean  <br>• default false (not set)  <br>• related Ticket: [#68828](https://documentation.kobil.com/issues/68828) [#70449](https://documentation.kobil.com/issues/70449)  <br>• using scope: ASM | [#68828](https://documentation.kobil.com/issues/68828) - If this variable is set and AsmSettings.useSamePinForAllDevices is active, an user is able to define his Global Pin when activating his first device.  <br>[#70449](https://documentation.kobil.com/issues/70449) - If enabled, a user can reset his pin during reactivation, if he provides a valid userid and activationcode combination. | • asm 2.1.12  <br>• asm 2.1.18 |

  

### writeReportWithMultiInsert

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`writeReportWithMultiInsert`**  <br>• boolean  <br>• default `false` (not set)  <br>• definition scope: KernelSettings  <br>• using scope: ASM  <br>• related Ticket [#51390](https://documentation.kobil.com/issues/51390) | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• Its using scope is for modul **ASM** only  <br>• If this is set, buffered ASM reportings are written to Oracle database by using a multi insert statement which insert several reportings in one single statement instead of executing several separate insert statements. If it is not set, buffered reportings are stored within one transaction, but by persisting the entities one by one. This setting effects only the storage of buffered reportings to Oracle database, it has no effect on other databases. | • SSMS 2.6.12-secureMessenger  <br>• **asm 1.7.27-secureMessenger**  <br>• SSMS 2.6.11,  <br>• **asm 1.7.26** |

  

### pushNotificationSimulation

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`pushNotificationSimulation`**  <br>• boolean  <br>• default `true`  <br>• definition scope: KernelSettings  <br>• using scope: ASM | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• Its using scope is for modul **ASM Mass Push Notification Sending for FCM 1.3.30, Migros Bank** ([#55055](https://documentation.kobil.com/issues/55055)) only  <br>• If this is set, the sending of push notifications is simulated. This can be used for test systems. | • SSMS 2.6.13-secureMessenger  <br>• **asm 1.7.29-secureMessenger**  <br>Tickets: [#55055](https://documentation.kobil.com/issues/55055), [#55467](https://documentation.kobil.com/issues/55467) |

  

### pushNotificationSimulationSleep

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`pushNotificationSimulationSleep`**  <br>• integer  <br>• default `0` (not set)  <br>• definition scope: KernelSettings  <br>• using scope: ASM | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• Its using scope is for modul **ASM Mass Push Notification Sending for FCM 1.3.30, Migros Bank** ([#55055](https://documentation.kobil.com/issues/55055)) only  <br>• This value is evaluated in push notification simulation mode only. If this is set to a higher value than 0, the tasks which send push notifications to Google or Apple servers make a random sleep of maximum "pushNotificationSimulationSleep" seconds when they simulate sending. This can be used for test systems to simulate some duration when calling the Google or Apple servers. | • SSMS 2.6.13-secureMessenger  <br>• **asm 1.7.29-secureMessenger**  <br>Tickets: [#55055](https://documentation.kobil.com/issues/55055), [#55467](https://documentation.kobil.com/issues/55467) |

  

### skipCertificateExpireCheck

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`skipCertificateExpireCheck`**  <br>• boolean  <br>• default `false` (not set)  <br>• definition scope: KernelSettings  <br>• using scope: ASM  <br>• related ticked: SSMSMAINT-54 | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• By enabling/setting true this parameter, certificate expire check will be skipped for hardware device types. | • svm 2.1.6,  <br>• ASM 2.1.13 |

  

### iosPnFormat

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`iosPnFormat`**  <br>• int  <br>• default not set -> APPLE\_STANDARD FORMAT  <br>• definition scope: KernelSettings  <br>• using scope: ASM  <br>• related ticked: SSMSMAINT-433 | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• If the special variable is not set, use APPLE\_STANDARD FORMAT (since ASM 2.1.17) for push notification message.  <br>• By setting this parameter to 1, use OLD FORMAT (before ASM 2.1.17) for push notification message.  <br>• By setting this parameter to 2, use COMBINED FORMAT for push notification message. | • ASM 2.1.19 |

  

### applyPortalAccessFlags

| Variable Name | Description | From Version |
| --- | --- | --- |
| **`applyPortalAccessFlags`**  <br>• boolean  <br>• default true  <br>• definition scope: KernelSettings  <br>• using scope: KERNEL and ASM  <br>• related ticked: [SSMSMAINT-574](https://documentation.kobil.com/jira/browse/SSMSMAINT-574) | • This property must be defined in the **Kernel Advanced Settings - specialVariables** scope.  <br>• 'True' -> SOAP is only allowed to access a property if the according access flag is set.  <br>• 'False' -> SOAP is allowed to access a property, no matter which access flag is set.  <br>'True' is default for SSMS since version 2.9. Therefore it must not be used. **Use it only if it must be disabled by setting this variable and give it the value 'false'!**  <br>   <br>**PLEASE NOTE**  <br>This flag, set with value 'false', disables a per default activated security feature of verification of permission flags for SOAP method calls like *getProperty*.  <br>Therefore this special variable must only be told to customers, whose clients have problems with SSMS 2.9+ and the activated SOAP property flags. | • KERNEL 2.10.1 -> Must not be merged to other branches! |

  

  

## Related tickets[¶](#Related-tickets)

*   [#51390](https://documentation.kobil.com/issues/51390) - writeReportWithMultiInsert
*   [#35860](https://documentation.kobil.com/issues/35860) - saveAsmAuditToReporting
*   [#43643](https://documentation.kobil.com/issues/43643) - adjustment of the AsmSessionCleanerTask to cleanup sesions that could not be cleaned up earlier, because the lock could not be obtained.
*   [#35860](https://documentation.kobil.com/issues/35860) - Technical spec: "SSMS\_Special\_Variables\_03.docx"
*   [#68748](https://documentation.kobil.com/issues/68748) - SOAP-responses by SSMSLoginFilter

  

**[^ top](https://documentation.kobil.com/projects/ssms/wiki/SSMS_Special_Variables)**

  

  

## Attachments