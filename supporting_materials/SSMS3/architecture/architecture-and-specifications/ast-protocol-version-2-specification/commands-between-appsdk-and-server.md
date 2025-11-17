# Commands between AppSDK and Server

When a virtual App starts the first time, it will ask the user for userid, pin, and activation code. It will then create a key pair and sends this command to the server together with a pkcs10 certification request over the generated public key. The key pair will be kept in memory until the response arrives.

## APP\_BINDING

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | AppSDK → SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} using https | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} using https |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| userId | [USER\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING |     |
| Activation Code | [ACTIVATION\_CODE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | IA5STRING | If this tag is added to the request the client must not add the REQUEST\_TOKEN tag |
| Device Binding | [HASH\_UDID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| Pin Hash | [HASH\_PIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | If the client added the ACTIVATION\_CODE tag this tag is mandatory. If the client added the TOKENS tag it is optional.<br><br>Note: for the time being SSMS will not read HASH\_PIN, when TOKENS is set. |
| Client Type | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | [TEST Definitions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)<br><br>INTEGER |     |
| App Version | [CLIENT\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| App Digest | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| Certificate Request | [CERTIFICATE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | PKCS#10 formatted |
| Client OS Version | [CLIENT\_OS\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | Version of the client's operating system |
| Client Device | [CLIENT\_DEVICE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | Hardware description of the device, the client is running on (e.g. iPhone 10) |
| Client Risk | [CLIENT\_RISKS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | RISK bits identified at the client |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | The App Name distinguishes different apps (virtual device / client) like "Banking App" or "Payment App". Versioning scheme is kept separately per App Name (and Client Type) |
| Sdk Version | [SDK\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | Optional; introduced with MS8:  <br>Version of the mAST-SDK embedded in the client / virtual device. |
| Old Device Id | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | Optional; introduced with SSMS 2.8.x |
| Old Certificate Issuer | [CERT\_ISSUER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | Optional; introduced with SSMS 2.8.x |
| Old Certificate Serial Number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | Optional; introduced with SSMS 2.8.x |
| Old Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | Optional; introduced with SSMS 3.0.x |
| Token | TOKENS | OCTETSTRING | If an activation should be done based on a JWT Token, the client must add the token to the request by adding this tag. In that case only one token is allowed to be added for the tag. Also, if this tag is used the client must not set the Pin Hash for the request (note: see SSMS behaviour under description of HASH\_PIN).  <br>As the Activation Code tag is to be set in case of an APP\_BINDING request during Mass Reactivation, the Activation Code tag remains optional if the Token tag had been set.<br><br>Note: Type of TOKENS is OCTETSTRING, if it is in deed a UTF8STRING. It must be discussed with client-dev, whether this should be done in a clearer way. |

  

> [!WARNING]
> The AppStartup command is being used in the course of the mass reactivation process since SSMS 2.8.x. In mass reactivation, the newly activated mAST device replaces the previously activated, but with a new Device Id as well as Certificate Issuer and Serial. The additional parameters Old Device Id, Old Certificate Issuer and Old Certificate Serialnumber are then used, to identify the previous mAST device that shall now be replaced (i.e. deleted in favor of the new one). These parameters are omitted for new activations.
> The parameter Old Device UUID has been introduced with SSMS 3.0.x. It substitutes the Device Id parameter, as the format of the Device Id has changed to UUID. Device Id parameters are ignored.

### Response:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS → AppSDK | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} using https | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} using https |

Server sends the signed certificate back to the mAST-SDK. mAST-SDK can now disconnect SSL connection and fall back to http-only communication with the SSMS following the regular mAST protocol. In other words: The virtual device is properly set up and can now act, as if it was a hardware device. 

The mAST-SDK will encrypt it's private key with the provided device key and persist it. 

The retry counter for activation codes is specified in Project Charter "ASM Security Management Milestone 3". When the retry counter is exceeded, the SSMS sends an ALERT message with 500-33 and the client will display an appropriate message to the user.

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| OK  | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| UPDATE\_AVAILABLE | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | This is informational and does not prevent the user for continuing with activation or login. However, the update information shall be shown. |
| APP\_REGISTERED | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | The app has been successfully registered. The app is not yet activated. |
| GLOBAL\_PIN\_SET | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | A user defined a global PIN during activation. (Since capability 8) |
| GLOBAL\_PIN\_SET\_AND\_UPDATE\_AVAILABLE | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | A user defined a global PIN during activation and an update is available. (Since capability 8) |
| UPDATE\_NECESSARY | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Mandatory update. AppStartup will fail and the user is required to update first. |
| WRONG\_CREDENTIALS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | In case the client added the ACTIVATION\_CODE tag to the request it denotes that activation code is not valid for the given user Id (either one of both does not exist or they do not belong together).<br><br>If the client added the REQUEST\_TOKEN tag it denotes that the verification of the token failed. |
| INVALID\_ACTIVATION\_CODE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | This denotes the same situation as WRONG\_CREDENTIALS and can only be sent (as a substitute) during app registration. |
| ACTIVATION\_CODE\_EXPIRED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Activation code is correct and matches the user Id, but is expired. |
| UNKNOWN\_VERSION | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNKNOWN\_CLIENT\_TYPE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Device Key | [DEVICE\_KEY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | Device key used to protect the private key on the client. |
| Certificate | [Commands between AppSDK and Server#CERTIFICATE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694386) | OCTETSTRING | Device certificate issued for the device's public key. |
| Update Type | [UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5<br><br>Update type tells, which kind of update has to be done (i.e. firmware or app). It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update.<br><br>Requires AST capabilities version of 4 or higher<br><br>See [Enum UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) for details. |
| Download URL | [DOWNLOAD\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | MS5<br><br>It tells, from where the client can download the installation/update file. It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update (required capabilities version for AST is 4 (and higher)). This URL should not be filtered with the App whitelist.   <br>The administrator may not define a Download\_URL. In this case the TLV will have a length of zero.  <br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} The Download URL for iOS and Android is not a URL but a String containing the App Identifier. |
| Info URL | [INFO\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | MS5<br><br>This is an optional URL that the client can show when running available or necessary updates. The user navigate to the URL to get additional information about the update.<br><br>This URL should not be displayed in the Trusted WebView (avoiding that the whitelist mechanism rejects the URL)<br><br>SSMS will send tag with zero-length value, if no URL is provided. |
| Expired in Seconds | [EXPIRED\_IN\_SECONDS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5<br><br>This is only available when the STATUS is "UPDATE\_AVAILABLE" and indicates the amount of seconds from now till the version will expire. After this time, server will change the STATUS to "UPDATE\_NECESSARY" and close the connection. |
| Device Id | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7<br><br>SSMS will send the DEVICE\_ID. The app is required to provide the Device Id during subsequent logins (APP\_STARTUP and DEVICE\_HELLO) as well as in teh ASM-Offline OTP calculations. This allows the SSMS to reference mAST-device more efficiently. If the Device Id is not present, the SSMS falls back to using Issuer and Serial.  |
| Login Maximum Retries | [LOGIN\_MAXIMUM\_RETRIES](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7<br><br>Maximum number of retries for entering the PIN (Offline Scenario).<br><br>The values for the offline retry counters will be persistently stored by the Client. They are already needed in this command, if the App developer wants to register the OfflineFunctions-module. |
| Login Maximum Retries Without Delay | [LOGIN\_MAXIMUM\_RETRIES\_WITHOUT\_DELAY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7<br><br>Number of retries for entering the PIN that do not result in a forced delay (Offline Scenario). |
| Login Retry First Delay | [LOGIN\_RETRY\_FIRST\_DELAY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7<br><br>Initial delay for PIN entry (see above). Please note that the delay gets doubled with each subsequent wrong PIN entry (Offline Scenario). |
| Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | SSMS 3.0.x<br><br>replaced Device Id |

> [!WARNING]
> Android has two unique numbers: Device Number and Android Operating System Number. The UDID hash will be done on both numbers.
> iPhone will use a UDID that is stored in the key chain.

> [!WARNING]
> The private key will be encrypted with AES. The key is SHA2(DeviceKey (from SSMS, device UDIDs)

> [!INFO]
> For more details on UpdateType, DownloadUrl, ExpiredInSeconds, DigestDownloadFile see ServerHello.

## APP\_STARTUP

This command is sent by the App at startup to get the deviceKey The SSMS will send "DeviceKey" in response if userid, hash(pin) and hash(udid) are OK. The SSMS will decrease the pin retry counter if userid and hash(udid) match, but hash(pin) does not.

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | AppSDK→ SSMS | Encrypted: | using https | Signed: | using https |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Certificate Issuer | [CERT\_ISSUER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING |     |
| Certificate Serial Number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| Device Binding | [HASH\_UDID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| Pin Hash | [HASH\_PIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | If the login should be done based on a PIN it must add this tag to the request. In that case it must not add the REQUEST\_TOKEN tag to the request. |
| Client Type | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER |     |
| App Version | [CLIENT\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| App Digest | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING |     |
| Client OS Version | [CLIENT\_OS\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | Version of the client's operating system |
| Client Device | [CLIENT\_DEVICE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | Hardware description of the device, the client is running on (e.g. iPhone 10) |
| Device Id | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7 (SSMS 2.6)<br><br>SSMS will send the DEVICE\_ID. The app is required to provide the Device Id during subsequent logins (APP\_STARTUP and DEVICE\_HELLO) as well as in teh ASM-Offline OTP calculations. The DEVICE\_ID is optional and if clients sends DEVICE\_ID and DEVICE\_ID length is not zero, then SSMS will use this DEVICE\_ID to retrieve the device characteristic from the DB and will ignore the CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. So if client sends DEVICE\_ID, then client don't need to send CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. |
| Client Risk | [CLIENT\_RISKS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | RISK bits identified at the client |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | The App Name distinguishes different apps (virtual device / client) like "Banking App" or "Payment App". Versioning scheme is kept separately per App Name (and Client Type) |
| Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | SSMS 3.0.x<br><br>This replaces the former Device Id. |
| Capabilities | ```<br>CAPABILITIES<br>``` | ```<br>BYTE[]<br>``` | SSMS 2.9.x<br><br>To avoid a dedicated Capability command it is possible to send the capabilities within this request. If the Response does not contain the tag indicating the servers capabilities clients must send the EXCHANGE\_CAPABILITY command before it proceeds. |
| Token | TOKENS | OCTETSTRING | If the login should be done based on a JWT token the client must add this tag to the request. In that case the client must not add HASH\_PIN tag to the request. Also, the client must only add one token as payload for the tag. |

###   
Response:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→AppSDK | Encrypted: | using https | MAC: | using https |

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| OK  | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| UPDATE\_AVAILABLE | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | This is informational and does not prevent the user for continuing with activation or login. However, the update information shall be shown. |
| UPDATE\_NECESSARY | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Mandatory update. AppStartup will fail and the user is required to update first. |
| WRONG\_CREDENTIALS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | In case that the HASH\_PIN tag has been used within the request it denotes that the PIN for the given user was wrong.<br><br>If the REQUEST\_TOKEN has been used it denotes that the verification of the token failed. |
| UNKNOWN\_VERSION | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNKNOWN\_CLIENT\_TYPE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNMAPPED\_CERTIFICATE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| CERTIFICATE\_EXPIRED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| TEMPORARY\_LOCKED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | User is temporarily locked as defined by the parameter Retry Again Delay. Not used in the case the request was sent with the REQUEST\_TOKEN tag. |
| WRONG\_UDID | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MS9 / SSMS 2.8.x<br><br>All checks but UDID were successful **and** the device is allowed to enter mass re-activation process. |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Device Key | [DEVICE\_KEY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | Device key used to protect the private key on the client. |
| retry counter | [RETRY\_COUNTER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | Device key used to protect the private key on the client.<br><br>If response status is positive, this variable denotes the maximum retry counter, otherwise the remaining retries.<br><br>In the case the REQUEST\_TOKEN was sent with the request this parameter is not included. |
| Update Type | [UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5<br><br>Update type tells, which kind of update has to be done (i.e. firmware or app). It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update.<br><br>Requires AST capabilities version of 4 or higher<br><br>See [Enum UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) for details. |
| Download URL | [DOWNLOAD\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | MS5<br><br>It tells, from where the client can download the installation/update file. It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update (required capabilities version for AST is 4 (and higher)). This URL should not be filtered with the App whitelist.   <br>The administrator may not define a Download\_URL. In this case the TLV will have a length of zero.  <br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} The Download URL for iOS and Android is not a URL but a String containing the App Identifier. |
| Info URL | [INFO\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | MS5<br><br>This is an optional URL that the client can show when running available or necessary updates. The user navigate to the URL to get additional information about the update.<br><br>This URL should not be displayed in the Trusted WebView (avoiding that the whitelist mechanism rejects the URL)<br><br>SSMS will send tag with zero-length value, if no URL is provided. |
| Expired in Seconds | [EXPIRED\_IN\_SECONDS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5<br><br>This is only available when the STATUS is "UPDATE\_AVAILABLE" and indicates the amount of seconds from now till the version will expire. After this time, server will change the STATUS to "UPDATE\_NECESSARY" and close the connection. |
| Digest Download File | [DIGEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | UTF8STRING | MS5<br><br>This is the digest that is calculated of the update installer file. It is optional and will only be set, when SSMS wants to inform the client about a necessary/available update (required capabilities version for AST is 4 (and higher)) for PC Updates. It will never be set on Android and iOS platforms.<br><br>The digest is built using SHA256. |
| Retry Again Delay | [RETRY\_AGAIN\_DELAY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5<br><br>This time is the Delta-Time the user has to wait from current time till he can try again to enter the PIN. If client tries sends APP\_STARTUP within this time the server will reponse with status TEMPORARY\_LOCKED. This TLV is only available and must be available if the status is TEMPORARY\_LOCKED. The value is in seconds. If value is greater than zero, then the client will display this time to the user additionally to the wrong credential message. If set to zero, user may try to enter the pin immediately.<br><br>In the case the REQUEST\_TOKEN was sent with the request this parameter is not included. |
| Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | OCTETSTRING | SSMS 3.0.x<br><br>This replaces the former Device Id. |
| Capabilities | CAPABILITIES | BYTE\[\] | SSMS 2.9.x<br><br>If the client sent its capabilities within the request the server will add the answer to the response. If the server does not add the capabilities the client must send a dedicated EXCHANGE\_CAPABILITIES command. |

> [!WARNING]
> When the App gets the device key after an AppStartup, it can disconnect the https session and start the "client Hello" procedure.

> [!WARNING]
> If PIN was invalid and it was the last try, SSMS will send an ALERT Command. See \[Locked User and Locked Certificate|#\_Locked\_User\_and\].

> [!INFO]
> For more details on UpdateType, DownloadUrl, InfoURL, ExpiredInSeconds, DigestDownloadFile see ServerHello.

## APP\_REACTIVATION

This command is sent by the App at startup to make a re-Activation. This is used in the case when a user forgets his PIN. The administrator issues the user a new activation code and the user will re-activate the App.

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | AppSDK→SSMS | Encrypted: | using https | MAC: | using https |

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| certificate Issuer | [CERT\_ISSUER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| certificate Serial Number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| activation code | [ACTIVATION\_CODE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| sha2(udid) | [HASH\_UDID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| sha2(pin) | [HASH\_PIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| Client Type | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | Android=0, iPhone=1 |
| App Version | [CLIENT\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Digest SHA256 | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING | version 2 |
| Device ID | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7, see APP\_STARTUP Request |

Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| OK  | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| UPDATE\_AVAILABLE | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | is only an info |
| UPDATE\_NECESSARY | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Must Update |
| WRONG\_CREDENTIALS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Wrong Activation Code |
| ACTIVATION\_CODE\_EXPIRED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNKNOWN\_VERSION | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNKNOWN\_CLIENT\_TYPE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNMAPPED\_CERTIFICATE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| UpdateType | [UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS5 |
| DownloadUrl | [INFO\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING | MS5 |
| InfoUrl | [ACTIVATION\_CODE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING | MS5 |
| ExpiredInSeconds | [EXPIRED\_IN\_SECONDS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INT | MS5 |
| DigestDownloadFile | DIGEST | BYTE \[\] | MS5 |

  
When the App gets the device key after an AppStartup, it will disconnect the https session and start the "client Hello" procedure. 

For more details on UpdateType, DownloadUrl, InfoURL, ExpiredInSeconds, DigestDownloadFile see ServerHello.

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ AppSDK | Encrypted: | using https | MAC: | using https |

## EXCHANGE\_CAPABILITY

See [EXCHANGE\_CAPABILITIES](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)

## CREATE\_ACTIVATIONCODE

This command is sent by the App to receive an activation code (e.g. Use case mass reactivation).  The SSMS will send an “activation code” in response, if userid and (hash(pin) or JWT) are OK.  The SSMS will decrease the pin retry counter if userid match, but hash(pin) does not.  If a wrong JWT was delivered, the pin retry counter will not be decreased.  

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | AppSDK→ SSMS | Encrypted: | using https | MAC: | using https |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| certificate Issuer | [CERT\_ISSUER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| certificate Serial Number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| sha2(pin)  | [HASH\_PIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] | If the Tag Token has been added to the request the client must not add the Hash PIN tag. |
| Client Type    | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER |  Android=0, iPhone=1 |
|  App Version | [CLIENT\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Digest SHA256 | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
|  Client\_OS Version | [CLIENT\_OS\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| Client Device | [CLIENT\_DEVICE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| Device ID | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | The device\_Id is only available since MS7(SSMS 2.6.x). The DEVICE\_ID is optional and if clients send DEVICE\_ID and DEVICE\_ID length is not zero, then SSMS will use this DEVICE\_ID to retrieve the device characteristic from the DB and will ignore the CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. So if client sends DEVICE\_ID, then client don’t need to send CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. |
| Client Risk | [CLIENT\_RISKS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING | version 2 |
| Token | TOKENS | OCTETSTRING | If the Activation Code should be obtained based on a JWT token the client must add this tag to the request. In that case the client must not add HASH\_PIN tag to the request. Also, the client must only add one token as payload for the tag. |

**Response:**

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| OK  | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| WRONG\_CREDENTIALS | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | Wrong-Credentials |
| UNKNOWN\_VERSION | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Unknown-App-Version |
| WRONG\_CREDENTIALS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Unknown-Device |
| UNKNOWN\_DEVICETYPE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNMAPPED\_CERTIFICATE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| CERTIFICATE\_EXPIRED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| TEMPORARY\_LOCKED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | User is temporary locked for time in parameter RetryAgainDelay |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| retryCounter | RETRY\_COUNTER | INTEGER |     |
| RetryAgainDelay | RETRY\_AGAIN\_DELAY | INTEGER | MS5 |
| Activation code | ACTIVATION\_CODE | STRING |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→AppSDK | Encrypted: | using https | MAC: | using https |

  
If PIN was invalid and it was the last try, SSMS will send an ALERT Command. See Locked User and Locked Certificate.  
  
**retryCounter:**  
If Status is positive, this variable is the retryCounterMax, otherwise the remaining retryCounts.

**RetryAgainDelay:**  
This time is the Delta-Time the user has to wait from current time till he can try again to enter the PIN. If client tries sends CREATE\_ACTIVATIONCODE within this time the server will reponse with status TEMPORARY\_LOCKED. This TLV is only available and must be available if the status is TEMPORARY\_LOCKED. The value is in seconds. If value is greater than zero, then the client will display this time to the user additionally to the wrong credential message. If set to zero, user may try to enter the pin immediately.

  

## DELETE\_DEVICE

This command is sent by the App to delete a device for a user from the ssms.  

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | AppSDK→ SSMS | Encrypted: | using https | MAC: | using https |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| certificate Issuer | [CERT\_ISSUER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| certificate Serial Number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| Client Type    | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER |  Android=0, iPhone=1 |
|  App Version | [CLIENT\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Digest SHA256 | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
|  Client\_OS Version | [CLIENT\_OS\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| Client Device | [CLIENT\_DEVICE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING |     |
| Device ID | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | The device\_Id is only available since MS7(SSMS 2.6.x). The DEVICE\_ID is optional and if clients send DEVICE\_ID and DEVICE\_ID length is not zero, then SSMS will use this DEVICE\_ID to retrieve the device characteristic from the DB and will ignore the CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. So if client sends DEVICE\_ID, then client don’t need to send CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. |
| Client Risk | [CLIENT\_RISKS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | BYTE \[\] |     |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | STRING | version 2 |

**Response:**

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| OK  | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| UNKNOWN\_VERSION | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Unknown-App-Version |
| WRONG\_CREDENTIALS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | Unknown-Device |
| UNKNOWN\_DEVICETYPE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| UNMAPPED\_CERTIFICATE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| CERTIFICATE\_EXPIRED | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→AppSDK | Encrypted: | using https | MAC: | using https |