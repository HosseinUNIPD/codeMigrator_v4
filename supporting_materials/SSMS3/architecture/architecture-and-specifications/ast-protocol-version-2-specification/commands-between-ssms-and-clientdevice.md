# Commands between SSMS and Client/Device

Parameters in Commands are interpreted as TLV. If not noted otherwise, the only possible status value is OK.

## DEVICE\_HELLO

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device → SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

This command is sent from device, when the client starts a session. This is the first message to SSMS and, therefore, must contain the session key AES1 in the header. On error the SSMS will send an Alert.

### Request

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Certificate serial number | [CERT\_SERIAL\_NUMBER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | This tag number is encoded as is defined in X.509 Der-Encoding. |
| Certificate issuer | [CERT\_ISSUER](/confluence/pages/createpage.action?spaceKey=SSMS&title=TLV_CERT_ISSUER&linkCreation=true&fromPageId=19694383) | ```<br>UTF8STRING<br>``` |     |
| Language part of client's locale | [LOCALE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>IA5STRING<br>``` | The Locale is an ISO 639-1 format. This is a two digit language code. For example: German "de", for English "en". SSMS accepts also a 5 digit format. In this case die the first two digits are the ISO 639-1 code then follows a minus sign as separator and then follows the country code. |
| ~shortOTP~ | ~SHORT\_OTP~ | ```<br>BOOLEAN<br>``` |     |
| Device type | [DEVICE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` |     |
| Client type | [CLIENT\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` |     |
| Firmware Version | [DEVICE\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | For virtual devices this flag is optional and will be ignored by SSMS. |
| Client OS Version | [CLIENT\_OS\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | This is a string which delivers information about the Client Operating System Version. The string must not include the operating system name because the client type indicates already the operating system type. ForExamples:<br><br>*   For Windows 7 the version could be "6.1 7600"For Android could be "2.3.3"<br><br>The length this String is limited to 32 Bytes. |
| Client Device | [CLIENT\_DEVICE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | This is the type of device(Smart-Phone/Workstation) the client is running on.  <br>The length this String is limited to 32 Bytes.  <br>For Examples: "HTC Desire S", "iPad" or "iPhone 5". For Workstation we can write the System manufacture and Modell if available. |
| Client Risks | [CLIENT\_RISKS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | This field informs the SSMS what risks are present on the Client.  <br>A risk is defined in four bytes. The first byte defines the risk-type and the rest 3 bytes contain addition risk-information.  <br>The risk-type is unique (enumeration). The risk-info bytes must be present if the risk-type is present.   <br>Only detected risks will be included in the byte array.  <br>For Example RISK  <br>Type: 01 = J-Break  <br>Info: 000001 = J-Break full detection or 000002 partly detected.  <br>Due to firmware restriction, the length of this byte array should not exceed 64 Bytes.<br><br>SSMS accepts a length of 128 Bytes (LTS: ASM-2.1.20; 2.9: planned for ASM-2.9.2; 2.10: ASM-2.10.2). |
| App Name | [APP\_NAME](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | MS4<br><br>The App Name is not optional. This will be set by all devices (hardware and Software) devices. |
| Hardware serial number | [HW\_SERIAL\_NO](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>IA5STRING<br>``` | MS5<br><br>This is the device production serial no. For virtual devices this flag is optional and will be ignored by SSMS. |
| Device ID | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` | The device\_Id is only available in MS7(SSMS 2.6.x). The DEVICE\_ID is optional (SSMS ignores, if tag is omitted or value is of zero length).<br><br>SSMS (MS7 - 2.8) prefers using the DEVICE\_ID over CERT\_SERIAL\_NUMBER and CERT\_ISSUER parameters. I.e. it will not consider CERT\_SERIAL\_NUMBER or CERT\_ISSUER in this case. |
| Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | SSMS 3.0<br><br>The device UUID replaces the old device ID. |

### Response

There is no dedicated response. SSMS will send SERVER\_HELLO after successfully processing DEVICE\_HELLO.

## SERVER\_HELLO

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

This command is the response to DeviceHello. The SSMS will generate a random login-otp and send it back to the device. The device has to sign the login-otp with the private key of the smart card and sends it back using the DeviceSignature command. The idleTimeout is relevant for the server's session timeout mechanism (see Section Keep Alive Mechanism). If client idleTimeout exceeds, then client send a CLIENT\_BID/GIVE\_DIRECTION. The Server will close the client's session if client does not send any package within the idleTimeout plus additional Server configurable tolerance time.

### Request

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>ACTIVATE_CERTIFICATE<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | → continue with ActivationCodeDialog<br><br>When receiving this status, the device shall start the activation process.<br><br>The parameters LOGIN\_OTP and USER\_ID will be set to length zero in this case. |
| ```<br>NEED_REGISTRATION<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | MS4<br><br>SSMS verifies that App\_Name, version and Client Type are registered in SSMS. SSMS sends this status, if verification failed. |
| ```<br>UPDATE_AVAILABLE<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | MS5<br><br>optional update available for the app or firmware. |
| ```<br>CERTIFICATE_EXPIRED<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>UNKNOWN_VERSION<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>NO_ISSUER_FOUND<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>UPDATE_NECESSARY<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MS5<br><br>Mandatory update for the app or firmware. Not allowed to log in until app or firmware has been updated. |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| *The following parameters are only available with positive status.* |     |     |     |
| Login-OTP | [LOGIN\_OTP](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | can be short or long depends on shortOTP Boolean in request. ShortOTP format has been deprecated.<br><br>The Login-OTP is built by the SSMS Server. The Login-OTP in long format consists of a 16 bytes random plus a 16 bytes MAC (generated over the 16 random bytes). The client will convert the Login-OTP into hexadecimal ASCII representation.<br><br>Starting with MS4, SSMS appends the SSMS node ID to the Login-OTP separated with a '.' The node ID is at maximum 16 ASCII characters long.<br><br>**For example:**   <br>Bytes 0x03, 0xA0 will be converted to "0x30, 0x33, 0x41, 0x30".  <br>The client starts the browser and includes the new String to the loginotp url parameter.  <br>Example of Bank Portal URL [https://www.bank.com?action=login&loginotp=XXXX](https://www.bank.com?action=login&loginotp=XXXX)....  <br>where XXX is the loginOt pin hexadecimal ASCII format. |
| Idle Timeout | [TIMEOUT\_VALUE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` | Timeout after which the server is allowed to close the session. (SSMS will wait for an additional grace period to elapse.) |
| ~User Id~ | ~[USER\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)~ | ```<br>UTF8STRING<br>``` | This field is deprecated and has been moved to [DEVICE\_SIGNATURE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383) with MS7. |
| Server Version | [SERVER\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | This version is the SSMS-ASM Module Version |
| AES2 | [AES2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | Part of session key exchange mechanism |
| Device ID | [DEVICE\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` | MS7<br><br>Device ID is sent here, so that clients can update, that had been activated before introduction. |
| Device UUID | [DEVICE\_UUID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | SSMS 3.0<br><br>Device UUID is sent here, so that clients can update, that had been activated before introduction. |
| *The following parameters are only available with status code UPDATE\_AVAILABLE* |     |     |     |
| Expired in Seconds | [EXPIRED\_IN\_SECONDS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` | MS5<br><br>This is only available when the STATUS is "UPDATE\_AVAILABLE" and indicates the amount of seconds from now till the version will expire. After this time, server will change the STATUS to "UPDATE\_NECESSARY" and close the connection. |
| *The following parameters are only available with status codes UPDATE\_AVAILABLE or UPDATE\_NECESSARY* |     |     |     |
| Update Type | [UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>INTEGER<br>``` | MS5<br><br>Update type tells, which kind of update has to be done (i.e. firmware or app). It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update.<br><br>Requires AST capabilities version of 4 or higher<br><br>See [Enum UPDATE\_TYPE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) for details. |
| Download URL | [DOWNLOAD\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | MS5<br><br>It tells, from where the client can download the installation/update file. It is optional and will always be set, when SSMS wants to inform the client about a necessary/available update (required capabilities version for AST is 4 (and higher)). This URL should not be filtered with the App whitelist.   <br>The administrator may not define a Download\_URL. In this case the TLV will have a length of zero.  <br>![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} The Download URL for iOS and Android is not a URL but a String containing the App Identifier. |
| Info URL | [INFO\_URL](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | MS5<br><br>This is an optional URL that the client can show when running available or necessary updates. The user navigate to the URL to get additional information about the update.<br><br>This URL should not be displayed in the Trusted WebView (avoiding that the whitelist mechanism rejects the URL)<br><br>SSMS will send tag with zero-length value, if no URL is provided. |
| Digest Download File | [DIGEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | MS5<br><br>This is the digest that is calculated of the update installer file. It is optional and will only be set, when SSMS wants to inform the client about a necessary/available update (required capabilities version for AST is 4 (and higher)) for PC Updates. It will never be set on Android and iOS platforms.<br><br>The digest is built using SHA256. |

### Response

There is no explicit response for this command. The actual response for the command is "DeviceSignature"

## DEVICE\_SIGNATURE

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device → SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

This command is sent from device to SSMS to authenticate the device.

The device may send OTP\_CONFIG and ATC, if it fulfills the Capability 6 (MS7). If the device shows capability MS7, but omits these fields, it means that the device has no offline key.

### Request

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Signature Login-OTP | [SIGNATURE\_PKCS\_1\_5](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | ```<br>SHA256-RSA2048-PKCS#1.5 Signature created over the Login-OTP.<br>```<br><br>The client starts the browser with the login-otp as a url parameter. The BankPortal will further forward this random key to SSMS for verifications. The login-otp is a onetime key i.e. once used, it will be deleted. The default lifetime of the key is 60 seconds. (Server- configurable). Only the payload of LoginOTP is signed, not the Tag and the length.<br><br>The client may get the loginOTP in unencrypted form from the device using the command LoginOtp. |
| Client Digest SHA256 | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS4<br><br>SSMS will verify the CLIENT\_CHECKSUM and triggers the global Alert. SSMS shall write an Alert with meaningful text in the reporting. This value is optional for Apps.<br><br>**Open Issue:** Should “Client Digest SHA256” optional?. i.e. If SSMS won’t get this TLV it will not check the checksum. This will have the advantage that SSMS will still be compatible with old App versions. |
| Offline OTP configuration | [OTP\_CONFIG](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS7 |
| ATC | [ATC](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS7<br><br>The ATC is 2 bytes. So we will only user the 2 least significant bytes. When the ATC reaches 64500 (higher than 64500) , SSMS will automatically generates a new AST\_OFFLINE\_KEY at online login and sends this new key on response to this request. |

### Response

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| User Id | [USER\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | This field is deprecated and has been moved to [AST Protocol Version 2 Specification#DEVICE\_SIGNATURE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) with MS7. |
| *The following parameters will only be sent, if exchanged AST capabilities is MS7 or higher and if ASM-Offline is enabled in SSMS configuration.*<br><br>*OTP\_CONFIG and AST\_OFFLINE\_KEY will only be provided in case of changes on the SSMS side. Clients must pick up the data, if present.* *Clients will also update the values needed for handling the offline retry counters.* *The following parameters are omitted for hardware devices.* |     |     |     |
| Offline OTP configuration | [OTP\_CONFIG](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS7 |
| AST offline key | [AST\_OFFLINE\_KEY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS7 |
| Login Maximum Retries | [LOGIN\_MAXIMUM\_RETRIES](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7 |
| Login Maximum Retries without delay | [LOGIN\_MAXIMUM\_RETRIES\_WITHOUT\_DELAY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7 |
| Login retry initial delay | [RETRY\_FIRST\_DELAY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | INTEGER | MS7 |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Personalized\_Certificate | PERSONALIZED\_CERTIFICATE | ```<br>BYTE[]<br>``` | (MS5) |

## ACTIVATION

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device → SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

When the device gets a "ServerHello" with status "ACTIVATE\_CERTIFICATE" it will start the activation procedure by sending "ActivationCodeDialog" to client. The user can enter the activation code and the user id. If the user clicks on cancel the Client will send "disconnect" to SSMS and closes the connection. If the user enters an activation code, the device will send this command to SSMS.

The server will verify the activation code and the PKCS#7. If successful, the server will save the certificate to the user and delete the activation code. On error it will send an Alert to client and add a report issue.

The userId and activation Code are enclosed in a PKCS#7 signature. The client public key certificate is not part of PKCS#7.

Activation codes has retry counter as specified in Project Charter "ASM Security Management Milestone 3". When the retry counter exceeds the server returns an Alert with 500-33 and the client will display an appropriate message.

**ATTENTION: Since SSMS 3.9.0 the command Activation is no longer supported by SSMS!**

### Request

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| User Id | [USER\_ID](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` | This field is deprecated and has been moved to [AST Protocol Version 2 Specification#DEVICE\_SIGNATURE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) with MS7. |
| Activation code | [ACTIVATION\_CODE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>UTF8STRING<br>``` |     |
| PKCS#7 signed data | [PKCS7\_DATA](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` |     |
| Certificate | [CERTIFICATE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | The device's certificate. In case of hardware this is usually a pre-produced certificate that was issued for the device's (the smart card's) serial number. |
| Client digest SHA256 | [CLIENT\_CHECKSUM](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS4 |
| SDK version | [SDK\_VERSION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS8<br><br>SSMS will process the SDK version when *registering* a version. The SDK version will then be annotated to the version. |

### Response

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS → Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | → Device sends START\_DEVICE\_HELLO message to client with the status ACTIVATION\_SUCCESSFUL. |
| ```<br>APP_REGISTERED <br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | MS4<br><br>The activation code was successfully consumed to register the device. The device is not activated.<br><br>→ Device sends START\_DEVICE\_HELLO message to client with the status APP\_REGISTERED. |
| ```<br>WRONG_CREDENTIALS<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | → Device sends ACTIVATIONCODE\_DIALOG message to the client with the reason "wrong credentials" to ask for credentials again. |
| ```<br>ACTIVATION_CODE_EXPIRED<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | → Device sends START\_DEVICE\_HELLO message to the client with the status ACTIVATION\_CODE\_EXPIRED |
| ```<br>INVALID_CERTIFICATE<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | → Device will send an ALERT 403-9. |
| ```<br>CERTIFICATE_EXPIRED<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>ACTIVATION_UNMATCH_USER<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | → This status is sent when the user public-certificate is already issued by the ASM-CA-HW and the userId does not match the certificate CN. On ACTIVATION\_UNMATCH\_USER the device will send an ACTIVATIONCODE\_DIALOG message with the reason "unmatch user". |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Personalized Certificate | [PERSONALIZED\_CERTIFICATE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) | ```<br>OCTETSTRING<br>``` | MS5<br><br>The personalized certificate is optionally sent, if the SSMS is configured to replace the pre-produced with a personalized one (i.e. a certificate being issued to the user ID instead of the card serial number). The ASM-CA-HW issues the personalized certificate. If SSMS provides a personalized certificate, the device must pick it up. |

## TRANSACTION

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

### Request

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| display data | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |
| confirmation required | REQUIRES\_USER\_CONFIRMATION | ```<br>BOOLEAN<br>``` |     |
| requires new pin entry | REQUIRES\_PIN\_ENTRY | ```<br>BOOLEAN<br>``` |     |
| timeout | TIMEOUT\_VALUE | ```<br>BOOLEAN<br>``` | User has to send response with this timeout |

  

  
The display data will only be shown if the "confirmation required" is true. If the device has no display, it will request the client to display the data and wait for user acknowledge. The pin entry flag can be used to enforce a new pin entry.  
Note about Verify PIN (version-1):  
The device will verify the Pin with the smartcard. The virtual-device will not verify the pin with SSMS. The virtual device will compare the newly entered PIN with the PIN entry from "StartDeviceHello" command. The Virtual-device has also a retry-counter for this. This retryCounter is set at the value of the retryCounterMaximum received from "serverHello".  
Whenever the user enters a wrong PIN during a transaction, this counter will be decremented. If it reaches zero, a transaction failed response will be send to SSMS. The retrycounter is set to maximum again either at startup or when the user enters a valid PIN. The retrycounter is only stored in program memory.  
Note about Verify PIN (version-2):  
The device will verify the Pin with the smartcard. The virtual-device will verify the pin with SSMS using the command "VERIFY\_PIN".

### Response

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>USER_CANCEL<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>TIMEOUT<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_PIN<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>TEXT_TOO_LONG<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| PKCS#7 signed data of display-data | PKCS7\_DATA | ```<br>BYTE[]<br>``` | data is attached |

This is the transaction user confirmation. The data payload contains a PKCS#7 signature of the data portal data. The client public certificate is not enclosed in the PKCS#7 format.

On USER\_CANCEL and TIMEOUT the device will not send an empty data part. The SSMS will forward this status to portal.  
When SSMS receives this response it will issue the command TRANSACTION\_ACKNOWLEDGEMENT to the client.

## DISPLAY\_MESSAGE

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| type | MESSAGE\_TYPE | ```<br>INTEGER<br>``` |     |
| message text | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |

  
The text will be displayed by the client. Possible values for message type are:

*   0 for information
*   1 for warning
*   2 for error

### Response

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>TEXT_TOO_LONG<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

**Parameters: none**

*   Device will send the response to server immediately and will not wait for any user interactivity.
*   If device has a display it will display the message itself and calls DISPLAY\_MESSAGE\_DIALOG with MESSAGE\_TYPE to -1 (DisplayedOnHardware) and sets the "Text to Display" to length zero.
*   If device has no display it DISPLAY\_MESSAGE\_DIALOG with MESSAGE\_TYPE and text as received.

## CLIENT\_IDLE

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Parameters: none**  
This command is sent by the client to the SSMS. The client must always issue this command to the server when it enters the idle state.

### Response:

No response. No HTTP Response.

## GIVE\_DIRECTION

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Parameters: none**  
This command is sent from SSMS server to client on as a response for a Client-Bid command.

### Response:

No response required. If the client has no pending message to the SSMS, it will immediately send ClientIdle.

## DISCONNECT

### Request:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS↔Client,<br><br>Client→Device<br><br>APP-SDK↔SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

### Response:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Client,<br><br>Device ↔ Client,<br><br>(Client will not response to Server)<br><br>APP-SDK ↔ SSMS | Encrypted: | Client<->Device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only HID-layer)<br><br>other: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | Client ↔ Device: yes ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>other: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

  
**Parameters: none**  
  
This command is sent by the Server to Client to inform the client that the Server wants to disconnect the connection. This is send when the bank portal sends logoff to SSMS. The client must sends this command to Server when user exits or logout.  
The Client should disconnect the TCP/IP connection to server, send a disconnect to the device and display a message "Connection closed" to the user or in case of App inform the App.  
If send to the device, it will clear the pin cache, session-key and switch off the Bluetooth.  
After Disconnect-Response the connection will be terminated. When using APP\_SDK session (over https) the DISCONNECT command must have APP\_SDK as participant.

## ALERT

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| SubSystem Code | ALERT\_SUB\_SYSTEM | ```<br>INTEGER<br>``` |     |
| Error Code | ALERT\_ERROR\_CODE | ```<br>INTEGER<br>``` |     |
| text message for debug and details purposes | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | Client ↔ Device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only HID-layer) / other: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Direction:all directions**

  

> [!CAUTION]
> **ATTENTION:**  
> The Alert is not secured. Do not send txt messages which can cause security issues.Error Codes from Server concerning security issues must have always the same number. The Server will log the correct alert code.    
> The parameter text message may have length of zero.  
> This command will be used to transfer fatal errors. On receiving an Alert command the recipient will disconnect the communication. This is always the last message of a session.

### Response:

**No response**

## REGISTER\_PIN (DEPRECATED in MS5)

  

> [!CAUTION]
> MS5: there is no need to  register  the hardware PIN anymore.

### Request  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| SHA256 (pin) | ```<br>HASH_PIN<br>``` | ```<br>BYTE[]<br>``` |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device > SSMS   | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  

The device sends the hashed (with SHA256) pin to the SSMS. SSMS register this pin for this device. This hashed pin can later be used to authenticate the user App.  
This actually means that a user can use his virtual-device PIN as well as all his hardware device PINs for appStartup. The retry counter for the app will be decreased when verification fails.

### Response

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
This is an acknowledgment of PIN Registration. When the device receives this and the non-volatile Flag "pinRegistrationPending" has not been set, it will issue a "CHANGE\_PIN response" to the client. When the device receives this and the non-volatile Flag "pinRegistrationPending" has been set, it will issue a "GET\_LOGIN\_OTP response" to the client and clear the flag.

## CLIENT\_BID

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | BID\_REQUESTER → SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Parameters: none**

The ClientBid is always sent by the client to SSMS on a new HTTP session. The HTTP-Post must have the same cookie as the previous Client-SSMS session.

The client sends this command to bid the server to send the pending HTTP-Post back. The server sends a "Give-Direction" message on the previous pending HTTP-Post message of the first session. The client will disconnect the TCP/IP connection on the second connection after it sends the ClientBid command.  
The client shall be prepared to receive other commands than GIVE\_DIRECTION after having sent a CLIENT\_BID.  
The client must wait for the response before closing this connection. If Server sends Alert, Reset or Disconnect then the client have to close this connection.

### Response: *(version-2)*

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>TAKE_CONTROL<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | ```<br>TIMESTAMP<br>``` | ```<br>BYTE[]<br>``` | optional |
|     | ```<br>TIMEDIFFERENCE<br>``` | ```<br>INTEGER<br>``` | ```<br>optional<br>``` |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→BID\_REQUESTER | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

If SSMS receives a ClientBid and does not have the communication control, ClientBid-response contains

*   the state CommandStatuses.TAKE\_CONTROL
    
*   a byte array (OCTETSTRING; Tags.TIMESTAMP), which holds the epoch time (milliseconds since 01.01.1970), when SSMS received the last command from client. This byte array is in big-endian and must be as short as possible (no leading zero-bytes)
    
*   an integer (in seconds; Tags.TIMEDIFFERENCE) that tells how long ago the connection was lost (if SSMS detected, that the connection was lost)
    

  
Note that both Tags TIMESTAMP and TIMEDIFFERENCE must be treated as optional. They might or might not be contained regardless of the response status.

## VERIFY\_PIN (version-2)

This command is used by the Virtual-Device to verify the Pin with SSMS. This is used for example when a transaction is received with "PIN required" or when the user requests to change the PIN.

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | ```<br>Device→ SSMS<br>``` | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>hash(pin)<br>``` | ```<br>HASH_PIN<br>``` | ```<br>BYTE[]<br>``` |     |

### Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_PIN Wrong Pin<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>retryCounter<br>``` | RETRY\_COUNTER | INTEGER | If Status is positive, this variable is the retryCounterMax, otherwise the remaining retryCounts. If RETRY\_COUNTER is zero, means that was the last try. If user or certificate are locked then SSMS will send an Alert and the clients will display a meaningful text for this alert. |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

##   
EXCHANGE\_CAPABILITIES (Optional) (version-2)

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | ```<br>CAPABILITIES<br>``` | ```<br>BYTE[]<br>``` |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client →SSMS,<br><br>AppSDK → SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

### Response:

  

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>UNSUPPORTED_COMMAND<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | ```<br>(version-1 only)<br>``` |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>capabilities<br>``` | ```<br>CAPABILITIES<br>``` | ```<br>BYTE[]<br>``` |     |

The client sends this command to inform the server which capabilities and versions the client supports. In response the server returns which capabilities and which version will be used during the session.  
Notes:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→Client,<br><br>SSMS→AppSDK | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

  

*   If server doesn't send back a client capability it means that the server doesn't support this capability.
*   By default Server will use the highest Capability version which both server and client support. But optionally the Server can be configured to use other versions.
*   Server must send only one version per capability ID.
*   If Server doesn't response the capabilities which are mandatory for the client, the client will terminate the connection and display an adequate message to the user.

For more information see [Capabilities Definitions](/confluence/pages/createpage.action?spaceKey=SSMS&title=_Capabilities_Defintions&linkCreation=true&fromPageId=19694383)

## TRANSACTION\_ACKNOWLEDGEMENT

### Request

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Client | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Parameters: none**  
  
With this request the SSMS informs the client that the Transaction response was received at SSMS. On this request the client will inform the user that the transaction accept/deny was successfully send to SSMS

### Response

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

**Status:OK**  
**Parameters: none**  
  
This response will give the SSMS the direction to send.

## RESET (version 2)

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| SubSystem Code | ALERT\_SUB\_SYSTEM | ```<br>INTEGER<br>``` |     |
| Error Code | ALERT\_ERROR\_CODE | ```<br>INTEGER<br>``` |     |
| text message for debug and details purposes | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Client | Encrypted: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

> [!INFO]
> **ATTENTION:**
> 
> This command is send to client when the Portal did terminate the session and the client sends a command or a repeated command to a non-exiting SSMS session.
> 
> The header counters for this command are always zero. The parameters are same as ALERT\_ COMMAND. SSMS will disconnect the connection after sending this command.

### Response:

**No response**

## SET\_PROPERTY (MS4)

The device, user or group may have a set of properties. These properties are saved in SSMS. Every property has a key, a value, a timeToLive and flags. Properties may be saved in the database or be saved only in RAM and are valid till session ends. Properties may be set by the App (Client), device or be the Portal using SOAP. When client sends this command it must use DEVICE\_PROXY in order to send this command encrypted.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PROPERTY\_OWNER | ENUM:  OWNER\_DEVICE, OWNER\_USER, OWNER\_GROUP   | see [ENUM PROPERTY\_OWNER](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_ENUM_PROPERTY_OWNER) |
|     | PROPERTY\_KEY    | IA5STRING | (max length 32 bytes) |
|     | PROPERTY\_VALUE  | OCTETSTRING  | (max length 1024) |
|     | PROPERTY\_TYPE | INTEGER | see [ENUM PROPERTY\_TYPES](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_ENUM_PROPERTY_TYPES) |
|     | PROPERTY\_TIME\_TO\_LIVE  | INTEGER | (to be implemented later) |
|     | PROPERTY\_FLAGS  | INTEGER  | see [PROPERTY\_FLAGS  BITS](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_PROPERTY_FLAGS__BITS) |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS, device→SSMS<br><br>SSMS→ Client, SSMS→ Device (to be implemented later) | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) |

#### Deleting a Property:

If PROPERTY\_VALUE is missing or the property length is zero then the property will be deleted and the other TLVs (expect the KEY) will be ignored.  
The PROPERTY\_TYPE specify the property value type. This value can be INTEGER, BOOLEAN, OCTETSTRING etc. see [\_PROPERTY\_TYPES](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383). This is used by SSMS to display the value in the correct format.  
A device can only setProperties for OWNER\_DEVICE or OWNER\_USER.  
**PROPERTY\_TIME\_TO\_LIVE:**  
The value is the delta time in seconds. If set to zero the property will never time out. The property will be evicted when the PROPERTY\_TIME\_TO\_LIVE expires.  
**Sending a Property:**  
The AST-Packets length may be less than the property length. In this case the client has to send the property in several packets.

### Response

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>TEXT_TOO_LONG<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| INVALID\_KEY\_LENGTH | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| NOT\_UNIQUE | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| NEGATIVE\_STATUS **(MS5)** | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| PROPERTY\_READ\_ONLY **(MS5)** | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

  
  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| SubSystem Code  | ALERT\_SUB\_SYSTEM | INTEGER | Code in case of NEGATIVE\_STATUS |
| Error Code | ALERT\_SUB\_SYSTEM | INTEGER | in case of NEGATIVE\_STATUS  |

  
All other errors like unknown PROPERTY\_OWNER or PROPERTY\_TYPE or PROPERTY\_FLAGS will be rejected with an ALERT.  
In case NEGATIVE\_STATUS, SSMS will send also the TLVs ALERT\_SUB\_SYSTEM together with ALERT\_ERROR\_CODE. (**MS5**)

## PROXY\_SERVER

Together with PROXY\_DEVICE this command is used to send confidential commands form the Client to SSMS and vice versa using the device encryption features. The transfer of the encrypted data between Client and Device is done via the command PROXY\_DEVICE.   
The EMBEDDED\_COMMAND and the EMBEDDED\_RESPONSE, respectively, is a complete AST command including headers. Whether it is encrypted or not depends on the direction.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | EMBEDDED\_COMMAND | OCTETSTRING  | The encoded AST request to be sent confidentially |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→SSMS<br><br>SSMS->Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
EMBEDDED\_COMMAND is encrypted. If sent by the Device, the SSMS will decrypt it to get the payload command. If sent by the SSMS, the SSMS is the original source of the transfer and the Device shall decrypt it and send it on via PROXY\_DEVICE.Request.

### Response:

**Status: OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | EMBEDDED\_RESPONSE | OCTETSTRING  | The encoded AST response to be sent confidentially |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Device  <br>Device->SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  

## GET\_PROPERTY (MS4)

With this command the APP can retrieve a device property from SSMS.  
When client sends this command it must use DEVICE\_PROXY in order to send this command encrypted.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PROPERTY\_OWNER | ENUM:  OWNER\_DEVICE, OWNER\_USER, OWNER\_GROUP  | see [ENUM PROPERTY\_OWNER](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_ENUM_PROPERTY_OWNER) |
|     | PROPERTY\_KEY    | IA5STRING |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS,<br><br>Device→ SSMS,   <br>SSMS→ Client,<br><br>SSMS→ Device (to be implemented later) | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) |

### Response:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PROPERTY\_VALUE  | OCTETSTRING |     |
|     | PROPERTY\_TYPE | INTEGER | see [ENUM PROPERTY\_TYPES](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_ENUM_PROPERTY_TYPES) |
|     | PROPERTY\_TIME\_TO\_LIVE  | INTEGER | (to be implemented later) |
|     | PROPERTY\_FLAGS      | INTEGER | see [PROPERTY\_FLAGS  BITS](file:///C:/Users/samira.costea/Downloads/mAST_Protocol_draft_238_MS8_reformat.docx#_PROPERTY_FLAGS__BITS) |

  

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_KEY_LENGTH<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| TEXT\_TOO\_LONG | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| PROPERTY\_NOT\_EXISTS | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} | If PROPERTY\_OWNER is unknown SSMS will reject the command with an ALERT. |

### Max property value length in a AST-packet

The max AST-packet length is 2048 when using hardware and 64 Kbyte when using software. Due that GET\_PROPERTY is wrapped in PROXY\_SERVER command we have to deduct the headers lengths.  
Server may not exceed these values on GET\_PROPERTY response.  
Hardware: max value length: 1980 bytes  
Virtual-Device: max value length: 64 KBytes

## PROPERTIES\_MODIFIED (MS7)

With this command the SSMS informs the SDK that one or more properties have been modified, either by the portal or by the SSMS itself, since the last PROPERTIES\_MODIFIED\_ACKNOWLEDGEMENT for the respective property. The SSMS sends this command only for modified properties with CACHE\_POLICY == SYNCHRONIZE\_FROM\_SSMS.  
After retrieving the properties, clients should send "MODIFIED\_PROPERTIES\_ACKNOWLEDGEMENT" to SSMS to inform SSMS which methods where retrieved.  
There is no "Response" for this command. After this command the client has direction and may send "getProperty" command or any other command.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PROPERTY\_KEY\_LIST | OCTETSTRING |     |
|     | PROPERTY\_FLAGS\_LIST | OCTETSTRING |     |
|     | PROPERTY\_OWNER\_LIST | OCTETSTRING |     |
|     |     |     |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Client  | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(SSMS must send this command with PROXY\_SERVER.Req/PROXY\_DEVICE.Req) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(SSMS must send this command with PROXY\_SERVER.Req/PROXY\_DEVICE.Req) |

  
The order of property keys in PROPERTY\_KEY\_LIST, property flags in PROPERTY\_FLAGS\_LIST and property owners in PROPERTY\_OWNER\_LIST must be the same.  
The SSMS may send this command any time, a logical sequence is finished (e.g., it received a ClientIdle, DisplayMessage or TransacktionAcknowledgement command).   
If the maximum message size does not allow putting the property keys and property flags of all modified properties into a single message, only a single PROPERTIES\_MODIFIED message is sent with as many as possible properties. The modification of the remaining properties will be send to the SDK in the next log in. This does prevent the SSMS to contain complicate code for this special case, which will likely never happen.  
The list of property flags and onwers is needed by the SDK to deduce in all cases, whether the property needs to updated or not.

### Reponse

n/a

## PROPERTIES\_MODIFIED\_ACKNOWLEDGEMENT (MS7)

With this command the client informs the SSMS, which Properties the client already retrieved from SSMS. On receiving the command, the SSMS will reset the "Modified" Bit of the respective properties in the list.  
The SSMS should log each case, where a property acknowledgment was refused. Reason is likely an inconsistency between commands at Soap- and SDK-interface  
After this message the communication between SSMS and SDK is in the IDLE state.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PROPERTY\_KEY\_LIST | OCTETSTRING |     |
|     | PROPERTY\_OWNER\_LIST | OCTETSTRING |     |
|     | PROPERTY\_ACKNOWLEDGEMENT\_LIST | OCTETSTRING |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS  | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_SERVER.Req/PROXY\_DEVICE.Req) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_SERVER.Req/PROXY\_DEVICE.Req) |

  
PROPERTY\_STATUS is a byte response sequence for every PROPERTY\_KEY.  
O= OK, 1 = Key already exist in local-cache.

### Response

n/a

## CERTIFICATE\_SIGN\_REQUEST (ONLY FOR SDP SMM)

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>PKCS10 certificate to sign<br>``` | ```<br>CERTIFICATE<br>``` | ```<br>BYTE[]<br>``` |     |
| ```<br>Request certificate chain<br>``` | [REQUEST\_CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383) | BOOLEAN | Allows Device to ask for the intermediate CA certificates, required for building the trust chain. If the parameter is set to TRUE, SSMS **must** send [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383). |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(Client must send this command with PROXY\_DEVICE) |

### Response

**Status: OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>signed certificate<br>``` | ```<br>CERTIFICATE<br>``` | ```<br>BYTE[]<br>``` |     |
| ```<br>certificate chain<br>``` | [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383) | ```<br>BYTE[]<br>``` | Contains the intermediate CA certificates that are required for building the trust-chain to verify the certificates issued by ASM-CA for the device (device certificate as well as SIG, ENC, AUT for SCP). Certificates are wrapped into a [CERTIFICATE\_CHAIN\_ENTRY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383).  |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→ Client | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(SSMS must send this command with PROXY\_SERVER) | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1<br><br>(SSMS must send this command with PROXY\_SERVER) |

#### Explanation for certificate chain:

The certificate chain parameter contains the intermediate CA certificates that are required to build the trust-chain for the certificates issued to the device.

The content of the parameter (V of [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383)) contains of one or more entries of type [CERTIFICATE\_CHAIN\_ENTRY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694383). 

Example with 3 certificates: 

```
0xDF52	0x820AAA{
	0xDF53	0x820348	certificate-bytes (840 bytes long) of intermediate CA 1 
	0xDF53  0x820366	certificate-bytes (870 bytes long) of intermediate CA 2
	0xDF53	0x82038D	certificate-bytes (909 bytes long) of ASM-CA
}
```

## REQUEST\_TOKENS\_SERVER

Together with REQUEST\_TOKENS\_DEVICE this command is used to request one or more JWT token from the SSMS. 

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | REQUEST\_TOKENS | OCTETSTRING  | List of audience strings separated with ';'. Audiences can be URLs |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→SSMS | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

### Response:

There is no dedicated Response. After processing the command the SSMS will send a JWT\_TOKENS\_SERVER to the device.

  

## JWT\_TOKENS\_SERVER

Together with JWT\_TOKENS\_DEVICE this command is used by the SSMS to retrieve created JWT token to the client. 

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | TOKENS | OCTETSTRING  | List of issued JWT tokens (encoded / packed form) of the form <base64>.<base64>.<base64> separated by ';' |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | SSMS→Device | Encrypted: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 | MAC: | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

### Response:

na.