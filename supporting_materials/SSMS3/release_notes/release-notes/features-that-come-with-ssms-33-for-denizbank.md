# Features that come with SSMS 3.3 For DENIZBANK

  

**MAJOR FEATURES**

*   **Kubernetes (Cloud Tech)**

                  SSMS started to support  Kubernetes (K8s)  which  is open-source system for automating deployment, scaling, and management of containerized applications .

*   **Headless CU Installation**

                  In older versions, SSMS had a configuration step in which information was entered during installation (network features, certificate password, etc.). With the new feature, SSMS works without any input of information during installation.

                  - All configurations that are taken from Configuration Utility are written to a json file.

                  - This Json file is stored at ETCD ( a database already exist on k8s environment )

                  - Flag mechanism is used to guarantee master installation. Other pods will continue as a slave. Also Flag status is stored at ETCD.

                  - There is only one Headless Image and two different yaml file. ( management and service are two different pods now. )

*   **Performance ** **Improvements**

             Improved Performance of Token Import Process In the previous version token import takes too long time like for 20000 token it takes approximately 7 hours and progress bar in Secovid import token dialog is not showing any Progress. By performance improvement, now it takes approximately 8 Minutes for 125.000 tokens.

             Also Improved jGroup communication to  other nodes.  It was provided reduce message size between jGroup nodes by the way reduced performance issue.

*   **JWT Token Auth. & IAM Integration**

                - Allow users to perform AST-login by having their 1st factor (PIN, Password, ...) authenticated by KOBIL-IDP (or the customer's Identity Access Management system (IAM)). This shall replace the PIN maintained in KOBIL AST.                              

                                -  Allow users to activate an AST-enabled app by having their 1st factor (PIN, Password, ...) authenticated by KOBIL-IDP (or the customer's Identity Access Management system (IAM)). This shall replace PIN and activation code maintained in KOBIL AST.   

                - This shall allow for easy-to-use integration of customer's IAM and KOBIL AST

  

*   **Support SHA-256  **  
    
    Currently, SSMS uses KOBIL Root CA and SSMS-CA certificates that are signed with SHA1withRSA signature algorithm.
    
    With this update, these certificates can be replaced with certificates that are signed with RSA/SHA256 signature algorithm.
    

  

*   **HUWEII Push Kit; HPK Integration**

                    Huaweii introduced their own push notification service (HUWEII Push Kit; HPK) to be independent of Google FCM. SSMS shall support HPK (**PENDING..**)

  

  

*   **Multitenancy**

                        Onboard several independent customers to one operated SSMS cluster in the sense of a multi-tenant scenario.  

![](https://documentation.kobil.com/confluence/download/attachments/11371202/image2018-9-14_8-58-26.png?version=1&modificationDate=1536908441000&api=v2)

  

  

**OTHER FEATURES**

  

**AST Protocol security improved (#SSMSMAINT-27)**

The security of the AST protocol has been improved, by coupling certain commands of the AST login flow stronger. This significantly increases efforts of attackers that isolatedly target single commands of the login flow.

  

**Feature: Possibility to deactivate verification of certificate-validity for hardware devices (#SSMSMAINT-54)**

Note: This feature is only available, if the special variable "skipCertificateExpireCheck=true" is set in Administration-- AdvancedSettings.specialVariables. If the setting is enabled the certificate expiration check will be skipped for hardware devices (e.g. Device login).

  

 **Feature: FCM Push Notification Configuration (#68789)**

Google will shut down its PushNotification server [android.googleapis.com/gcm/send](http://android.googleapis.com/gcm/send) (known as Google Cloud Messaging GCM) end of May 2019. The server will be replaced by [fcm.googleapis.com/fcm/send](http://fcm.googleapis.com/fcm/send) (Firebase Cloud Messaging FCM). The default value of "Google Push Notification Server DNS" in ASM-AdvancedSettings was changed to the new server, so new installations will contain the correct value. Note: in existing installations the according value must be manually adjusted!

  

**Feature: Push notifications shall be sent with priority (#69014)**

Note: Only Android Now it is possible to specify a priority for a push notification message. High priority push notifications will be immediately delivered and will be shown on the status screen even if the device is in power saving (idle) mode.

  

**Feature: Define Global Pin during activation (#68828)**

Note: This feature is only available, if

*    Global Pin mode is configured in Asm Advanced Settings 
*   The special variable "allowDefineGlobalPin=true" is set in Administration-AdvancedSettings.specialVariables If enabled, a user with no user PIN already defined in SSMS, would not be rejected during activation, but the provided PIN is defined in SSMS. Please note that this feature will be extended in one of the subsequent ASM releases, so that also different result codes are returned to the app, depending on whether the user PIN was defined or verified.

  

**Improve Performance of Token Import Process (#50362)**

In the previous version token import takes too long time like for 20000 token it takes approximately 7 hours and progress bar in Secovid import token dialog is not showing any Progress. By performance improvement, now it takes approximately 8 Minutes for 125.000 tokens.

  

**Feature: SSMS support JSON Web Token (SSMSMAINT-3)**

There are several scenarios in which JWT tokens suite better than the currently provided OTP. SSMS now provides the environment to create such tokens.

See the new views Tokens->Policies and Token->Signers for the Policies and Signers creation.

Please note that this feature requires separate license.

  

**The action "View device for this user" can show devices of other users (#69084)**

View ASM--Users -> Action "View device for this user". For users with wildcards it could happen that devices of other users were additionally shown. 

  

**Feature: Export GUI data (#50406)**

Add "Export XML" button to the table header and footer in the SecOVID module for the "Reporting", "Users" and "SecOVID Tokens" views.To use the exporting functionality, the operator must have the VIEW permission of the respective data type (e.g. SECOVID\_TOKENS\_VIEW).

Add respective dialogs for exporting the filtered (not only the selected or shown data) tokens, users and exports.

  

**Feature: New SOAP methods for managing JWT token (#SSMSMAINT-312)**

There are new MGT SOAP methods to manage JWT token: addSigner, editSigner, removeSigner, addPolicy, editPolicy, removePolicy, getSignerCertificate, getSigner, getPolicy. See the SOAP API for detailed information.

  

**Feature: Extend JWT header by KID (#SSMSMAINT-315)**

The JWT header was extended by adding a kid claim. The "kid" (key ID) Header Parameter is a hint indicating which key was used to secure the JWT.

  

**Feature: Change technical user of windows service (#66692)**

Windows Only! At a new installation of SSMS it is now possible to specify the user which is used to start the SSMS service. ATTENTION: This user requires the permission "Log on as a service".

  

**Feature: Define default garbage collector (#SSMSMAINT-56)**

SSMS now runs with G1 garbage collector by default. This configuration scales better for larger RAM configurations (which is the case for larger installations). Moreover, the overhead of G1 in smaller installations (where less RAM is needed) can be neglected.

  

**Feature: Default connector for AST-Protocol is set to NIO (#SSMSMAINT-57)**

New SSMS installer will bring a server.xml.template that already uses NIO connector also for "extSecure" connector as default. ATTENTION: The installer does not overwrite the server.xml.template during an upgrade. In case of an upgrade it is required to adjust the <SSMS\_HOME>/configutil/server.xml.template manually. Change the protocol of connector extSecure from "HTTP/1.1" to "org.apache.coyote.http11.Http11NioProtocol".

  

**Increase possible size of file uploads (#SSMSMAINT-328)**

The possible size of file uploads was increased to 120 MB.

  

 Reduce message size for RPC Calls Performance  **Improvements (#SSMSCLUS-15 )**

 it was provided reduce message size between jgorups nodes by the way increase performance issue.

  

**Jgroups calls log size stats in INFO (#SSMSMAINT-371)**

SSMS had been logging message sizes of jgroups communication in INFO level. This has been changed to DEBUG level to reduce noisiness.

  

**Add new RiskBit "MemoryProtection" to the RiskBits known to SSMS (#SSMSMAINT-335)**

There is a new RiskBit MemoryProtection (Risk-ID \[8\]): On Android, the SDK checks whether something in memory was modified unexpectedly. This can be an indicator for reverse-engineering or code-injection attack.

  

**New ClientType for signPod (#SSMSMAINT-396)**

SSMS now supports a new ClientType called "signPod". For existing installations: This ClientType will be added to database table asm\_clienttype during migration. For new installations: This ClientType will be added to database table asm\_clienttype during installation.

  
**Feature: New functionality for Token management (#50871)**

This new feature provides MGT-SOAP function 'setPasswordRequired' to control "password required" per token, to set the password of given token to be required or not.

  
**Feature: Users View shows the state of user-password in PAM (#63067)**

A new column "PAM Locked" is added to the view. It shows icons regarding the password states as following scenarios:

\- open-lock: password is assigned & not locked in PAM.

\- open-lock-user: password is assigned & must be changed & not locked in PAM (icon open-lock-user because it needs user intervention to change the password).

\- closed-lock: password is assigned & locked in PAM.

\- closed-lock-user: password is assigned & must be changed & locked in PAM (icon closed-lock-user because it needs user intervention to change the password).

\- empty cell: no icon in case the password is not assigned in PAM. Note: if the module PAM is not installed, this new column "PAM Locked" will not be rendered.

  

**Reset Global Pin during reactivation (#70449)**

Preconditions: - Global Pin mode is enabled in ASM-AdvancedSettings - The special variable "allowDefineGlobalPin=true" is set in Administration?AdvancedSettings.specialVariables. If enabled, a user can reset his pin during reactivation, if he provides a valid userid and activation code combination.

  

**New tables for TokenPolicy and TokenSigner (#SSMSMAINT-109)**

New tables for TokenPolicy and TokenSigner are created. Additionally the regarding view permissions for the new views Tokens->Policies and Tokens->Signers are created. you can use this feature instead of OTP also there is no time restriction for this.

  

**Installer contains new JRE and Tomcat (#69176)**

The installer delivers a new JAVA (version 1.8 Update 241).

The installer delivers a new Tomcat (version 7.0.103) for CU and SSMS.

  

**SSMS should always send a push notification even if the device is online (#50095)**

Currently, SSMS may send push notifications in context of transactions and display messages, when requested at the SOAP call and the App is considered to be offline.

This new feature allows to configure SSMS so that it always sends a push notification, if requested at the SOAP call, independently of whether the App is considered to be offline or not.

With the new feature, a Push Notification message would still be sent, so that the user can resume or restart the App as required.

You can enable this feature in ASM Advanced Settings -> "Push Messages To Online Devices Enabled".

  

**Feature: Xms can be configured in CU (#65559)**

It is now possible to configure the Xms \[Initial memory for the Java virtual machine\] in the Configuration Utility \[Connections->Node settings\]. During deployment the Xms will be set inside of the SSMS.lax file

  

**Feature: Support of Multi-UDID (#67603)**

Experimental new device binding parameter collection mechanism: As we encountered some “false-positive” alerts about device binding parameters among underlying OS platforms, we are evaluating some candidates for additional device binding parameters.

Therefore, SSMS 2.8.7 is equipped with a feature to collect additional device binding sensor data which is in experimental stage and not yet used as decision parameter. As a customer, you can help KOBIL to improve the device binding feature by enabling this functionality and provide the anonymized additional sensor data.  
  
  
**Feature: New SOAP-MGT method 'copyPin' (#66725)**

There is a new SOAP-MGT method 'copyPin'. After a password reset, this function can be used to copy the newly defined password to all other devices of the user. 

  

 ** Feature: New SOAP-SVC method 'pollDeviceEvents' (#66726)**

There is a new SOAP-SVC method 'pollDeviceEvents', which allows retrieval of device events with usage of filters. 

  

**Feature: Limit the number of tokens, which can be assigned to a user (#64135)**

There is a new advanced setting "Maximum Tokens Assigned To User" (Default: 10) to configure the maximum number of tokens which can be assigned to a user.

  
**Feature: Soft-token does not require password by default (#62429)**

We have changed the default behavior when creating a soft-token in SSMS SecOVID UI. The option "token requires password" is now disabled by default. Please make sure to turn it on, when you require an additional password from security perspective. However, in many usage scenarios a password is already required to start the app and considered secure enough.

  

**Feature: New advanced setting to enable/disable the verification of SSL session IDs (#64673)**

SSMS verifies the SSL session IDs of browser connections. This can lead to situations where users are logged out despite the session timeout not being elapsed. This is the case when SSL session IDs change between subsequent HTTP requests for some reason.

This may happen if the browser resets the SSL session (doesn't use the existing session ID; this was only observed in Chrome based browsers).

It can also happen when a reverse proxy using connection pooling communicates to SSMS (in that case, subsequent requests from the same HTTP session can arrive at SSMS in different SSL sessions).

With the new advanced setting **"Enable SSL Session Verification"** (default is on) set to off, SSMS will not check the SSL session ID to validate a user session, but will only rely on the current HTTP session and check, if the user is logged in in the current session.

  

**Feature: REST API for defining affiliates to a list in one go (#64713)**

SSMS absSync REST API now provides a function for defining affiliates to a list in one go. 

  

 ** Feature: mPower: New behavior when synchronizing to Riak and Address Book Server (#64583)**

This feature affects the way, data is synchronized into the mPower platform. SSMS is asynchronously synchronizing changes to ABS in parallel to RIAK now.

Consequently, SSMS is providing a combined result to the client of the ABS Sync interface: A synchronization is considered successful, if both destinations were synchronizes successfully, and failed, if at least one destination did not succeed. 

  

**Feature: mPower: Turn off synchronization to the Riak database (#64582)**

When synchronizing data to the mPower platform, SSMS allows for keeping a copy of all data in a local Riak database. This is especially meant for situations, where parts of the mPower platform are hosted in the cloud. SSMS now allows for turning off synchronization to RIAK, when this is not required.

  

**Assign/unassign user(s) to a group in Secovid User view (#55508)**

In previous version, assign/unassign user(s) to a group is done from Administration module User view, now this can be done from Secovid User view.

  

**Secovid Group view with add/delete/edit groups and auto grouping actions(#56417)**

In previous version, all these actions has be be done from Administration module, now this can be done from Secovid Group view.

  

**Token Import process required SSMS CA Password. (#55507)**

Token Import process now required SSMS CA Password in both Secovid Token Import Token Dialog and Soap method “importTokenFile”.

  

**Support of RADIUS CHAP (#50444)**

SecOVID, together with a respective RADIUS connector, now supports CHAP style authentication schemes. It supports standard CHAP (based on MD5 hashes) as well as MS-CHAPv1 (NT compatible variant) and MS-CHAPv2.

Please note that, if user passwords shall be used in addition to OTPs, those passwords are stored in CHAP compatible mode in SSMS module PAM. The RADIUS connector LDAPs integrates by means of the two new SOAP functions authenticateChap(...) and challengeAnswerChap(...). Please refer to the SecOVID Administration Manual for further details.

  

**Operator Login with Username and Password (#55475#)**

SSMS 2.8 now allows operators to authenticate with username and password as an alternative for SSL client authentication using certificates.

This feature can be enabled in Administration -> Advanced Settings -> “Enable Operator Credential Authentication”.

  

**Support of SHA256 (#57063)**

Currently, SSMS uses KOBIL Root CA and SSMS-CA certificates that are signed with SHA1withRSA signature algorithm.

With this update, these certificates can be replaced with certificates that are signed with RSA/SHA256 signature algorithm.

  

**SSMS now Supports Two New Android Client Types (#54770)**

The following Client Types have now been introduced:

o ANDROID\_ARMv7a

o ANDROID-ARM64v8

  

**Add GUI permissions for the new view "Mass Reactivation" (#65504)**

Add the new GUI permissions ASM\_MASS\_REACTIVATION\_MANAGE and ASM\_MASS\_REACTIVATION\_VIEW, which are necessary to access the new view "Mass Reactivation". 

With This development, if devices cant login due to any reason then you can solve that problem silently by using this feature on ui side.

  

**Feature: When performing mass reactivation, the devicekey shall be cloned to the new device (#SSMSMAINT-51)**

During mass reactivation process a new device is created and all relevant properties are copied from the old to the new device. In addition to this now the device key (stored in the database) is copied to the new device, so that the SDK can use the existing one.

  

**JWT-Token for AST-Activation/Login (IAM-Login) (#689, #690, #693, #694, #705)**

With this development, users can login or activation with the token instead of using username/password. Also, thanks to this development, SSMS supports the IAM.

  

**Integrate ABS-Sync with Multi-tenancy (#386)**

Remove EcoId from Kernel Advanced-Settings and use tenantId received via ABSSync REST API in Request URL.

  

**MGT- / SVC-SOAP calls shall respond with http 200 and a SoapWSFault, when authentication fails (#495)**

 In older versions, SSMS redirected to an HTML page and SOAP clients failed parsing this page. So proper SOAP response here mean to answer with http-status OK(200) and without an encoded SoapWS-Fault because if answer includes the individual items about the wrong authentication (like "tenantId wrong", "portal name is wrong"), it could cause a security problem like a attacker.

  

**Make Anonymous Actiavation Tenant-Aware (#522)**

For the older versions, there was access with the basic Authentication credentials("username:pass") internally. Now, client accepts and validates the following format "username@tenantId:pass".

  

**SOAP Endpoint to set Push Credentials (iOS and Android)(#523 #794)**

There was no SOAP call which would allow for this to be done.  Now, there are two methods separately for ANDROID and iOS on SOAP side.

  

**Tenant Administrator shall be able to control, whether auditing or reporting is traced or not. (#603)**

*   TenantId is always put as an attribute to traces executed in a tenant scope (i.e. respective switch in kernel advanced settings is removed). 
*   Tenant Administrator can toggle in respective advanced settings, whether report entries (for the different modules) are traced and whether auditing information is traced.   
    E.g. if turned of for SecOVID Reporting, no secovid report entries are traced for this tenant. If it is turned on, they are traced (and contain a tenantId).

  

**Tenant Operator Obtains Token Verification Keys From a Configured IAM (#691)**

SSMS will be initially integrated with the IAM, so that it can fetch verification keys as and when required. This includes the case when the IAM changes its token signing key. This is in contrast to explicitly configure verification keys in SSMS and to delegating verification to the IAM.  

  

**Tenant operator should cache token verification keys. (#692)   ** 

As a best practice, SSMS should cache verification keys for better performance and offer means to invalidate a key or the entire cache in certain situations: 

*   When SSMS starts up, cache is empty. I.e. keys will be fetched lazily upon first request. 
*   Cached keys should be cached with time-to-live constraints. This makes sure that unused keys are fetched anew from IAM on a regular basis and invalidated keys are eventually removed from the cache. 

  

**Providing Descriptive Information for Master Tenant is Added(#861)**

On tenant management screen, Master can see the information of tenants.

  

**Some User Methods are Added into KernelManagementWs via SOAP(#868)**

AddRole/ModifyRole/RemoveRole

  

**Feature "Support Asm Offline Clients" shall be always turned on.(#1109)**

SSMS supports offline capabilities for AST-Apps. This is currently controlled with the ASM setting "Support Asm Offline Clients".  
The mPower apps recently introduced a performance improvement for mPower login (i.e. doing AST-Login and mPower startup in parallel). This requires the feature "Support Asm Offline Clients" to be turned on.

  

  

  

  

  

```
  

```