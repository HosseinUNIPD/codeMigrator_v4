# Definitions

## Tags

| **Name** | **Code** | **Type** | **Optionally TLVs** | **Max** **Length** (**bytes)** |
| --- | --- | --- | --- | --- |
| CARDHOLDER\_CERTIFICATE | 0x7F21 | OCTETSTRING |     |     |
| USER\_ID | 0x9F58 | UTF8STRING |     |     |
| CERT\_SERIAL\_NUMBER | 0x9F59 | OCTETSTRING |  byte array containing the encoded serial number (originally an integer) |     |
| CERT\_ISSUER | 0x9F5A | UTF8STRING |  Distinguished Name of the certificate's issuer. The tuple (CERT\_SERIAL\_NUMBER, CERT\_ISSUER) uniquely identifies a certificate. |     |
| DEVICE\_KEY | 0x9F5B | OCTETSTRING |     |     |
| ACTIVATION\_CODE | 0x9F5C | IA5STRING |     |     |
| HASH\_PIN | 0x9F5D | OCTETSTRING |     |     |
| DISPLAY\_MESSAGE | 0x9F5E | UTF8STRING |     |     |
| RESERVED\_DO\_NOT\_USE2 | 0x9F5F |     |     |     |
| CERTIFICATE | 0x9F60 | OCTETSTRING |     |     |
| ALERT\_ERROR\_CODE | 0x9F61 | INTEGER | For Comamnd ALERT und if STATUS=NEGATIVE |     |
| RETRY\_COUNTER | 0x9F62 | INTEGER |     |     |
| TIMEOUT\_VALUE | 0x9F63 | INTEGER |     |     |
| PKCS7\_DATA | 0x9F64 | OCTETSTRING |     |     |
| MESSAGE\_TYPE | 0x9F65 | INTEGER |     |     |
| REQUIRES\_USER\_CONFIRMATION | 0x9F66 | BOOLEAN |     |     |
| REQUIRES\_PIN\_ENTR | 0x9F67 | BOOLEAN |     |     |
| LOGIN\_OTP | 0x9F68 | OCTETSTRING |     |     |
| LOCALE | 0x9F69 | IA5STRING |     |     |
| PIN\_DIALOG\_REASON | 0x9F6A | INTEGER |     |     |
| SERVER\_VERSION | 0x9F6B | OCTETSTRING |     |     |
| NEW\_PIN | 0x9F6E | UTF8STRING |     |     |
| ALERT\_SUB\_SYSTEM | 0x9F6F | INTEGER | For Comamnd ALERT und if STATUS=NEGATIVE |     |
| HASH\_UDID | 0x9F70 | OCTETSTRING |     |     |
| SHORT\_OTP deprecated | 0x9F73 | BOOLEAN |     |     |
| DISPLAY\_HEIGHT (deprecated) | 0x9F74 |     |     |     |
| DISPLAY\_WIDTH (deprecated) | 0x9F75 |     |     |     |
| DEVICE\_TYPE | 0x9F76 | INTEGER | VirtualDevice=3, mIDentity Air=1, mIDentity Air+=2, mIDentity mini=0 |     |
| CLIENT\_TYPE | 0x9F77 | INTEGER | (5) ANDROID\_x86  <br>(6) iOS\_ARMv7s  <br>(7) iOS\_ARM64  <br>(8) WindowsPhone\_ARMV7  <br>(9) WindowsPhone\_Emu  <br>(10) Android\_ARMv7a  <br>(11) Android\_ARMv8a  <br>(12) signPod (deprecated)  <br>(13) signDot (deprecated)  <br>(14) MAC\_OS\_M1\_ARM<br><br>(15) ANDROID\_x86\_64 |     |
| CLIENT\_VERSION | 0x9F78 | OCTETSTRING |     |     |
| CLIENT\_CHECKSUM | 0x9F79 | OCTETSTRING |     |     |
| DEVICE\_VERSION | 0x9F7A | OCTETSTRING | For virtual devices this flag is optional and will be ignored by SSMS. |     |
| SIGNATURE\_PKCS\_1\_5 | 0x9F7B | OCTETSTRING |     |     |
| CONFIRMATION\_TYPE | 0x9F7E | INTEGER |     |     |
| RESERVED\_DO\_NOT\_USE2 | 0x9F7F |     |     |     |
| PUK | 0x9F80 | UTF8STRING |     |     |
| CERT\_COMMON\_NAME | 0x9F81 | UTF8STRING |     |     |
| RESERVED\_DO\_NOT\_USE3 | 0x9F83 |     |     |     |
| RESERVED\_DO\_NOT\_USE4 | 0x9F84 |     |     |     |
| RESERVED\_DO\_NOT\_USE5 | 0x9F85 |     |     |     |
| CAPABILITIES | 0x9F86 | OCTETSTRING |     |     |
| PIN\_STATE | 0x9F87 | INTEGER |     |     |
| PIN\_MIN\_LENGTH | 0x9F88 | INTEGER |     |     |
| PIN\_MAX\_LENGTH | 0x9F89 | INTEGER |     |     |
| PUK\_MIN\_LENGTH | 0x9F8A | INTEGER |     |     |
| PUK\_MAX\_LENGTH | 0x9F8B | INTEGER |     |     |
| ACTIVATION\_DIALOG\_REASON | 0x9F8C | INTEGER |     |     |
|     | 0x9F8D |     |     |     |
| PROPERTY\_TIME\_TO\_LIVE | 0x9F8E |     |     |     |
|     | 0x9F8F |     |     |     |
|     | 0x9F90 |     |     |     |
| EMBEDDED\_COMMAND | 0x9F91 | OCTETSTRING |     |     |
| EMBEDDED\_RESPONSE | 0x9F92 | OCTETSTRING |     |     |
|     | 0x9F93 | OCTETSTRING |     |     |
| PIN | 0xDF08 | UTF8STRING |     |     |
| CLIENT\_OS\_VERSION | 0xDF27 | UTF8STRING |     |     |
| CLIENT\_DEVICE | 0xDF28 | UTF8STRING |     |     |
| CLIENT\_RISKS | 0xDF29 | OCTETSTRING |     |     |
| AES2 | 0xDF2A | OCTETSTRING |     |     |
| APP\_NAME (case sensitive) | 0xDF2B | UTF8STRING |  Introduced with MS4. The app name is **case sensitive** |     |
| PROPERTY\_OWNER | 0xDF2C | INTEGER |     |     |
| PROPERTY\_KEY | 0xDF2D | IA5STRING |     |     |
| PROPERTY\_VALUE | 0xDF2E | OCTETSTRING |     |     |
| PROPERTY\_TYPE | 0xDF2F | INTEGER |     |     |
| PROPERTY\_FLAGS | 0xDF30 | INTEGER |     |     |
| DOWNLOAD\_URL | 0xDF31 | UTF8STRING | When status UPDATE\_AVAILABLE, UPDATE\_NECESSARY | 256 |
| UPDATE\_TYPE | 0xDF32 | INTEGER | When status  <br>UPDATE\_AVAILABLE, UPDATE\_NECESSARY |     |
| DIGEST | 0xDF33 | OCTETSTRING | When status  <br>UPDATE\_AVAILABLE, UPDATE\_NECESSARY | 32  |
| EXPIRED\_IN\_SECONDS | 0xDF34 | INTEGER | When status  <br>UPDATE\_AVAILABLE |     |
| INFO\_URL | 0xDF35 | UTF8STRING | When status  <br>UPDATE\_AVAILABLE, UPDATE\_NECESSARY | 256 |
| HW\_SERIAL\_NO | 0xDF36 | IA5STRING | Introduced with MS5. For virtual devices this flag is optional and will be ignored by SSMS. |     |
| PERSONALIZED\_CERTIFICATE | 0xDF37 | OCTETSTRING | Only returned on ACTIVATION Response if SSMS is configured to do Hardware certificate personalization. |     |
| RETRY\_AGAIN\_DELAY | 0xDF38 | INTEGER | When status  <br>WRONG\_CREDENTIALS TEMPORARY\_LOCKED |     |
| ATC | 0xDF39 | INTEGER | Only the 2 least significant bytes are used; the 2 most significant bytes shall be 0 while writing and shall be ignored while reading |     |
| OTP\_CONFIG | 0xDF3A | OCTETSTRING | Bits 0-3 of Byte 0 – length of OTP in number of digits  <br>Bits 4-7 of Byte 0: 0 (Reserved for Future Use)  <br>Bits 0 – 5 of Byte 1– time stamp precision in minutes: only 0 (time stamp no used) and whole numerical divisors of 60 are allowed, i.e. 0, 1, 2, 3, 4, 5, 6, 10, 12, 15, 20, 30, 60  <br>Bits 6 – 7 of Byte 1: 0 (RFU) |     |
| AST\_OFFLINE\_KEY | 0xDF3B | OCTETSTRING | 16 byte offline key | 16  |
| DEVICE\_ID | 0xDF3C | INTEGER | Introduced with MS7. SSMS Device ID |     |
| PROPERTY\_KEY\_LIST | 0xDF3D | IA5STRING | List of property keys consisting of (1 byte length of property key 1), (n bytes property key 1), (1 byte length of property key 2), (m bytes property key 2) and so on |     |
| PROPERTY\_FLAGS\_LIST | 0xDF3E | OCTETSTRING | List of property flags (each is an Integer) |     |
| PROPERTY\_OWNER\_LIST | 0xDF3F | OCTETSTRING | List of property flags (each is an Integer) |     |
| RESERVED by FIRMWARE | 0xDF40 | n/a | n/a |     |
| PROPERTY\_ACKNOWLEDGEMENT\_LIST | 0xDF41 | OCTETSTRING | List of acknowledgement status (each is an Byte). Possible values for each status: 0x00 = COMPLETED; 0x01 = REFUSED (e.g. property with same property key, but different cache policy is already present); 0x02-0xFF = RFU |     |
| MESSAGE\_BODY | 0xDF42 | OCTETSTRING | Body for P2S\_MESSAGE |     |
| AST\_MESSAGE\_PROPERTIES | 0xDF43 | UTF8STRING |     |     |
| APP\_MESSAGE\_PROPERTIES | 0xDF44 | OCTETSTRING |     |     |
| LOGIN\_MAXIMUM\_RETRIES | 0xDF45 | INTEGER | Same as in advanced settings in SSMS ASM-module |     |
| LOGIN\_MAXMIMUM\_RETRIES\_ WITHOUT\_DELAY | 0xDF46 | INTEGER | Same as in advanced settings in SSMS ASM-module |     |
| LOGIN\_RETRY\_FIRST\_DELAY | 0xDF47 | INTEGER | Same as in advanced settings in SSMS ASM-module |     |
| TIMESTAMP | 0xDF48 | OCTETSTRING |     |     |
| TIMEDIFFERENCE | 0xDF49 | INTEGER |     |     |
| BACKGROUND\_TIMEOUT (not yet implemented) | 0xDF4A | INTEGER |     |     |
| SUSPEND\_REASON (not yet implemented) | 0xDF4B | INTEGER |     |     |
| LOGIN\_OTP\_VALID\_TIME (not yet implemented) | 0xDF4C | INTEGER |     |     |
| SDK\_VERSION (MS8) | 0xDF4D | OCTETSTRING |  Version of the SDK embedded in the client. The version is annotated to an AppVersion during Registration. |     |
| DEVICE\_UUID | 0xDF4E | OCTETSTRING | UUID denoting the device. This value replaces the DEVICE\_ID, that has been used before. The value contains the 16 Byte binary encoded value of the UUID in big-endian order. The DEVICE\_UUID has been introduced with SSMS 3.0; both SSMS and SDKs are required to be backwards compatible, when receiving the old DEVICE\_ID.<br><br>SSMS will implement backwards compatibility by ignoring DEVICE\_ID and using CERT\_ISSUER and CERT\_SERIAL\_NUMBER for referencing the device.<br><br>SDK will implement backwards compatibility by using a String type that can take the old integer format as well as the new UUID format. |     |
| REQUEST\_TOKENS | 0xDF4F | OCTETSTRING | List of audience strings separated with ';'. Audiences can be URLs |     |
| TOKENS | 0xDF50 | OCTETSTRING | List of issued JWT tokens (encoded / packed form) of the form <base64>.<base64>.<base64> separated by ';' |     |
| REQUEST\_CERTIFICATE\_CHAIN | 0xDF51 | BOOLEAN | Introduced with Capability Version 2 of Capability Id 1 (SCP): SDK can request that the SSMS shall provide certificate chain with reponse of [CERTIFICATE\_SIGN\_REQUEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413). |     |
| CERTIFICATE\_CHAIN | 0xDF52 | OCTETSTRING | Contains the certificate chain requested by the client in the course of [CERTIFICATE\_SIGN\_REQUEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) processing. Content is nested TLV built from entries of type [CERTIFICATE\_CHAIN\_ENTRY](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) |     |
| CERTIFICATE\_CHAIN\_ENTRY | 0xDF53 | OCTETSTRING | This tag wraps the binary DER encoding of an X.509 certificate. The Tag can be used multiple times within the [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) block. |     |

#### IA5STRING

IA5String is 7 BIT ASCII String.

## Commands

| **Name** | **Code** |
| --- | --- |
| LOAD\_CERTIFICATE\_CHAIN\_LINK | 0x69 |
| DEVICE\_HELLO | 0x101 |
| SERVER\_HELLO | 0x102 |
| ACTIVATION | 0x103 |
| [TRANSACTION](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) | 0x104 |
| DEVICE\_SIGNATURE | 0x105 |
| DISPLAY\_MESSAGE | 0x106 |
| APP\_BINDING | 0x110 |
| APP\_STARTUP | 0x111 |
| START\_DEVICE\_HELLO | 0x112 |
| START\_DEVICE\_SESSION | 0x113 |
| GET\_LOGIN\_OTP | 0x114 |
| ALERT | 0x115 |
| DISCONNECT | 0x116 |
| ACTIVATIONCODE\_DIALOG | 0x117 |
| PIN\_DIALOG | 0x118 |
| DISPLAY\_TRANSACTION\_DIALOG | 0x119 |
| CLIENT\_BID | 0x11A |
| [CLIENT\_IDLE](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) | 0x11B |
| GIVE\_DIRECTION | 0x11C |
| POLL | 0x11D |
| REGISTER\_PIN | 0x11E |
| CHANGE\_PIN | 0x11F |
| APP\_REACTIVATION | 0x120 |
| DISPLAY\_MESSAGE\_DIALOG | 0x121 |
| GET\_CERTIFICATE | 0x122 |
| EXCHANGE\_CAPABILITIES | 0x123 |
| EXCHANGE\_PROPERTIES | 0x124 |
| VERIFY\_PIN | 0x125 |
| TRANSACTION\_ACKNOWLEDGEMENT | 0x126 |
| CHECK\_PIN | 0x127 |
| HANDLE\_TRANSPORT\_PIN | 0x128 |
| RESET | 0x129 |
| DEVICE\_RESET | 0x12A |
| PROXY\_DEVICE | 0x12B |
| PROXY\_SERVER | 0x12C |
| SET\_PROPERTY | 0x12D |
| GET\_PROPERTY | 0x12E |
| DISPLAY\_MESSAGE\_ACKNOWLEDGEMENT | 0x12F |
| PROPERTIES\_MODIFIED | 0x130 |
| PROPERTIES\_MODIFIED\_ACKNOWLEDGEMENT | 0x131 |
| GET\_LOGIN\_OTP (not implemented) | 0x132 |
| SUSPEND (not implemented) | 0x133 |
| KEEP\_ALIVE | 0x134 |
| CERTIFICATE\_SIGN\_REQUEST (ONLY in SDP ASM-SMM) | 0x135 |
| CREATE\_ACTIVATIONCODE | 0x136 |
| REQUEST\_TOKEN\_SERVER | 0x137 |
| REQUEST\_TOKEN\_DEVICE | 0x138 |
| JWT\_TOKENS\_SERVER | 0x139 |
| JWT\_TOKENS\_DEVICE | 0x13A |
| REVERSE\_BUFFER | 0x200 |

## Statuses

| **Name** | **Code** | **Description** |
| --- | --- | --- |
| OK  | 0x00 |     |
| UPDATE\_AVAILABLE | 0x04 | A newer version for this app is available |
| ACTIVATE\_CERTIFICATE | 0x05 |     |
| NEED\_REGISTRATION | 0x06 |     |
| BUSY | 0x0C | Deprecated |
| APP\_REGISTERED | 0x12 |     |
| NO\_PENDING\_TRANSACTIONS | 0x14 |     |
| ACTIVATION\_SUCCESSFUL | 0x15 |     |
| TAKE\_CONTROL | 0x16 | Will be sent from SSMS to client in the response to a CLIENT\_BID, when the server does not have the control. |
| GLOBAL\_PIN\_SET | 0x17 | A user defined a global PIN during activation. (Since capability 8) |
| GLOBAL\_PIN\_SET\_AND\_UPDATE\_AVAILABLE | 0x18 | A user defined a global PIN during activation and an update is available. (Since capability 8) |
| NEGATIVE\_STATUS | 0xFF |     |
| USER\_CANCEL | 0xFE |     |
| USER\_CONFIRMATION\_TIMEOUT | 0xFD |     |
| INVALID\_PIN | 0XFC |     |
| MAXIMUM\_RETRY\_COUNTER\_REACHED | 0xFB | Deprecated |
| INVALID\_NEW\_PIN\_FORMAT | 0xFA |     |
| REGISTER\_PIN\_ERROR | 0xF9 | Deprecated |
| INVALID\_ACTIVATION\_CODE | 0xF8 |     |
| UNKNOWN\_VERSION | 0xF7 |     |
| UNKNOWN\_CLIENT\_TYPE | 0xF6 |     |
| UPDATE\_NECESSARY | 0xF5 |     |
| WRONG\_CREDENTIALS | 0xF4 |     |
| INVALID\_USER | 0xF3 |     |
| INVALID\_CERTIFICATE | 0xF2 |     |
| UNKNOWN\_CERTIFICATE | 0xF1 | Deprecated |
| INTERNAL\_ERROR | 0xF0 |     |
| ACTIVATION\_CODE\_EXPIRED | 0xEF |     |
| UNKNOWN\_DEVICETYPE | 0xEE |     |
| LOCKED\_CERTIFICATE | 0xED | Deprecated |
| LOCKED\_USER | 0xEC | Deprecated |
| UNMAPPED\_CERTIFICATE | 0xEB |     |
| UNSUPPORTED\_COMMAND | 0xEA |     |
| NO\_ISSUER\_FOUND | 0xE9 |     |
| CERTIFICATE\_EXPIRED | 0xE8 |     |
| NO\_CERTIFICATE\_FOUND | 0xE7 |     |
| RETRIES\_EXCEEDED | 0xE6 | Deprecated |
| TEXT\_TOO\_LONG | 0xE5 |     |
| NOT\_UNIQUE | 0xE4 |     |
| INVALID\_KEY\_LENGTH | 0xE3 |     |
| PROPERTY\_NOT\_EXISTS | 0xE2 |     |
| TEMPORARY\_LOCKED | 0xE1 |     |
| ACTIVATION\_UNMATCH\_USER | 0xE0 |     |
| PROPERTY\_READ\_ONLY | 0xDF |     |
| ~INVALID\_RESUME\_TICKET~ | ~0xDE~ | (not yet implemented) |
| WRONG\_UDID | 0xDD | Will be sent from SSMS to client in the response to APP\_STARTUP, when the UDID is wrong and mass reactivation is allowed for this device. |

## Risks

| **Name** | **Code** | **Description** |
| --- | --- | --- |
| RISK\_JAILBREAK\_DETECTION | 0x01 |     |
| RISK\_CODE\_MANIPULATION | 0x02 |     |
| RISK\_UNRECOVERABLE\_ERROR | 0x03 | Deprecated |
| RISK\_UID\_DETECTION | 0x05 |     |

#### RISK\_JAILBREAK\_DETECTION:

Information Bytes

1.  Byte: reserved for future definitions
2.  Byte: reserved for future definitions
3.  Byte:

bit 0:1 super user permissions  
0 if an exectuable "su" was found but it has no user-accessible permissions  
1 if an executable "su" was found  
2 if no "su" was found at all and we don't know what to expect  
3 if the path names could not be processed properly  
bit 2:3 key name in ro.build.fingerprint property did not contain "release-keys"  
1 if the string could not be found  
0 if the settings look ok  
3 if the settings could not be read  
bit 4:5 ro.secure property is set to 0  
1 if ro.secure is set to 0, adb has root-privileges  
0 of the settings are ok  
3 if ro.secure could not be read correctly

#### RISK\_CODE\_MANIPULATION

information bytes:

1.  Byte: reserved for future definitions
2.  Byte: reserved for future definitions

3\. Byte:  
\-1: No Odex-Process running  
\-2: wait for dexopt failed  
\-3: odex-verifier terminated by unhandled signal!  
1: invalid arguments for odex\_verifier  
10...19 on error in doStuffWithoutFork()  
20...29 on error in extractAndProcessZip()  
30...39 on error in loadFuncsFromLibDvm()  
40...49 error in verifyOdex()

#### RISK\_UID\_DETECTION (0x05)

1.  Byte: reserved for future definitions
2.  Byte: reserved for future definitions

3\. Byte:

*   Bit 1:0 check TracerPid of our process
*   0 if everything is OK
*   1 if it is not
*   3 if a processing error occured
*   Bit 5:2 Check process parents
*   0 if everything is ok
*   1 if parent is not named "zygote"
*   2 if parent uid/gid is not 0
*   3 if zygote's parent has not pid 1
*   4 if zygote's parent is not named "init"
*   5 if init's uid/gid is not 0
*   6 if init's parent is not pid 0
*   7 if we cannot parse /proc/$pid/status
*   8 if we cannot parse /proc/$zygote/status
*   9 if we cannot parse /proc/$init/status
*   Bit 7:6 check other processes UIDs
*   0 if everything is OK
*   1 if our process has strange looking uid/gid
*   2 if found another process with our uid / gid
*   3 if a processing error occurred

#### CODE\_INJECTION (0x06)

Information Bytes  
0x00 0x00 0x01: for LD\_PRELOAD is not null.

## Capabilities

Capabilities model feature sets that might or might not be supported by participants of AST protocol (Device, Client and SSMS). Each feature set is represented by a unique capability Id. A version identifier denotes the extend to which a feature set is implemented by a participant. Versions form a total order for a capability Id. Versions are not required to be backwards compatible as such. 

> [!WARNING]
> Please note that any adjustments to the protocol that can be expressed with additional optional data to which meaningful defaults or fallback implementations exist, must not be expressed by a new version for a certain capability Id. The introduction of the DeviceId in the protocol is a good example for this: The fallback to using DeviceId is using issuer and serial number. Therefore, deviceId can be modeled as an optional parameter. SSMS and client would use it, if it is there, and otherwise fall back to use issuer and serial number. Consequently, the change from integer to UUID formatted DeviceId does also not require a new capability version, as the fallback strategy stays the same.

A capability (feature set) is expressed as a tuple of 4 bytes: 

| Item | format |
| --- | --- |
| Capability Id | 2 bytes |
| Capability Version | 2 bytes |

The process of exchanging capabilities means for two participants to negotiate

*   the set of capability Ids that both understand, and
*   the highest version for each capability Id that both understand. 

The participant initiating a capability exchange is called initiator and the participant responding to the capability exchange is called responder. The following constraints must be met: 

*   The initiator sends only tuples for a capability Id, which it supports at least one version for. 
*   The initiator may send more than one tuples denoting that it understands more than one version. This is required, as versions as such do not guarantee backward-compatibility.
*   The versions of all tuples, that the initiator sends for the same capability Id, must be unique. 
*   The responder must not send more than one tuple for the same capability Id. 
*   The version of a tuple, that the responder sends, must be the highest version match that both the responder supports *and* the sender advertised.   
    If there is no version match, the responder must not send the capability Id at all.

> [!WARNING]
> Current interpretation is that when one participant announces a capability version x for Id i

  

## Checklist for introducing new capabilities

When changing implementation aspects in at least one of the participants of the AST-protocol that **affects** AST-protocol communication (changed order of commands, different content, new or changed attributes, new or change data types, new or changed status codes, ...), this is a potential candidate for exchange capabilities. In this case the following questions require clarification: 

| Question | Yes | No  | Remark |
| --- | --- | --- | --- |
| Can all participants receiving any command, that is affected by the changes, reasonably process each command *without any code changes*? | No capabilities required. | Capabilities may be required. | If answering with 'yes', you basically say that the changes are neutral (backwards-compatible) for any receiving participant. The recipient will not benefit from the change, but basically ignore it. All possible use cases from before the changes are still possible and work fine.  |
| Can all participants determine from the communication flow, whether they are allowed to send a message affected by the changes? | No capabilities required. | Capabilities are required. | This case basically says, that no message affected by the changes is sent, when it did not already become clear from the communication flow that the opposing participant can process the message.   <br>E.g.: The AST-SDK would not require specific capabilities to decide about sending "OldDeviceId" with APP\_BINDING: It would never come to that point, if it does not react to the WRONG\_UDID state in the preceding APP\_STARTUP. From perspective of this command you would answer with "yes". However, it is unclear to the SSMS whether it can safely sent the new WRONG\_UDID state to the SDK. So if this is not guaranteed, because SSMS disallows turning on mass-reactivation for versions that contain too old SDKs, then you must answer with "No", as there is at least one problematic communication. |

### Feature Set AST protocol extensions (SSMS ↔ Device)

|     |     |     |     |
| --- | --- | --- | --- |
| Capability Id: | **1** | Participants: | SSMS ↔ Device |

This capability Id encompasses additional features to the AST protocol as denoted in the following table.

| **Version** | **Description** |
| --- | --- |
| 2   | This the spec communication between Client/Device and SSMS as defined in this document |
| 3   | All features in **MS4** which includes:<br><br>*   SET\_PROPERTY<br>*   GET\_PROPERTY<br>*   PROXY\_SERVER<br>*   Device\_Digest: for CHECKSUM to ACTIVATION request |
| 4   | All features in **MS5**:<br><br>*   Update Handling (see AppBinding, AppStartup, DeviceHello) |
| 5   | All features in MS6  <br>Support for temporary locked |
| 6   | All features in MS7Offline Clients |
| 7   | SdkVersion can be provided during AppBinding. |
| 8   | Global Pin can be set during AppBinding. |

### Feature Set AST protocol extensions (Client↔ Device)

|     |     |     |     |
| --- | --- | --- | --- |
| Capability Id: | **2** | Participants: | Client ↔ Device |

  

| **Version** | **Description** |
| --- | --- |
| 2   | This is the spec communication between Client and AST device as defined in this document |
| 3   | All features in **MS4** which includes:  <br>PROXY\_DEVICE, |
| 4   | All features in MS5 which includes Updates PC |

### Feature set Secure Communication Platform (SCP integration)

|     |     |     |     |
| --- | --- | --- | --- |
| Capability Id: | **3** | Participants: | SSMS ↔ Device |

  

| **Version** | **Description** |
| --- | --- |
| 1   | Support of additional AST commands for creating certificates upon request (see Redmine #46871: SSMS shall sign certificate requests) |
| 2   | Supports that device can request that SSMS provides [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) with the response to [CERTIFICATE\_SIGN\_REQUEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) by putting [REQUEST\_CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) boolean to true in the request.<br><br>Device will process [CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) independently of whether it asked for or not. <br><br>[CERTIFICATE\_CHAIN](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) contains the trusted intermediate CA certificates required to verify the certificates issued for the client.  |

### Feature set Request Tokens

|     |     |     |     |
| --- | --- | --- | --- |
| Capability Id: | **4** | Participants: | SSMS ↔ Device |

  

| **Version** | **Description** |
| --- | --- |
| 1   | Support of the commands [REQUEST\_TOKEN\_SERVER](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694413) and respective response.<br><br>> [!WARNING]<br>> The SSMS will always answer to REQUEST\_TOKEN\_SERVER command, independently of exchanged capabilities: If the Device asks, it will also be able to handle the response. |

### Feature set Multi UDUD

|     |     |     |     |
| --- | --- | --- | --- |
| Capability Id: | **5** | Participants: | SSMS ↔ Device |

  

| **Version** | **Description** |
| --- | --- |
| 1   | The transmitted UDID will be a collection of multiple UDIDs. The size of all combined UDIDs will not exceed 256 bytes |

## Lengths of parameters

The parameter lengths restriction does only apply for the firmware. Clients and SSMS should check this lengths restriction before sending the parameters to firmware.  
Please Note: Strings are not bytes.  
The UTF8Strings can result in more bytes than the length of the characters. So to check the length you have first to convert from UTF-8 to byte array, then you know the byte-length.

| Parameter | Type | Length variable/fixed | BytesLength |
| --- | --- | --- | --- |
| USER\_ID | String | variable | 64  |
| CERT\_ISSUER | String | variable | 1024 |
| *   ACTIVATION\_CODE,<br>*   CLIENT\_OS\_VERSION,<br>*   CLIENT\_DEVICE,<br>*   APP\_NAME (case sensitive) | String | variable | 32  |
| LOCALE | String | fixed | 2   |
| *   CERT\_SERIAL\_NUMBER<br>*   COMMAND\_BUNDLES | Byte\[\] | variable | 32  |
| CLIENT\_RISKS | Byte\[\] | variable | 128 (SSMS will only accept 124 bytes) |
| LOGIN\_OTP | Byte\[\] | variable | 48  |
| *   DEVICE\_KEY<br>*   HASH\_PIN<br>*   HASH\_UDID<br>*   CLIENT\_CHECKSUM<br>*   SIGNATURE\_PKCS\_1\_5<br>*   DIGEST | Byte\[\] | fixed | 32  |
| DISPLAY\_MESSAGE (UTF-8 Format) | String | variable | 256 |
| URL (ASCII) | String | variable | 128 |
| *   CERTIFICATE<br>*   PKCS7\_DATA<br>*   PERSONALIZED\_CERTIFICATE | Byte\[\] | variable | 1024 |
| *   ALERT\_ERROR\_CODE<br>*   RETRY\_COUNTER<br>*   TAG\_TIMEOUT\_VALUE<br>*   MESSAGE\_TYPE<br>*   ALERT\_SUBSYSTEM<br>*   PIN\_DIALOG\_REASON<br>*   DISPLAY\_HEIGHT<br>*   DISPLAY\_WIDTH<br>*   DEVICE\_TYPE<br>*   CLIENT\_TYPE<br>*   CONFIRMATION\_TYPE<br>*   ATC<br>*   DEVICE\_ID<br>*   LOGIN\_MAXIMUM\_RETRIES<br>*   LOGIN\_MAXIMUM\_RETRIES\_WITHOUT\_DELAY<br>*   LOGIN\_RETRY\_FIRST\_DELAY | Integer | fixed | 4   |
| *   REQUIRES\_USER\_CONFIRMATION<br>*   REQUIRES\_PIN\_ENTRY<br>*   SHORT\_OTP | Boolean | fixed | 1   |
| *   SERVER\_VERSION<br>*   CLIENT\_VERSION<br>*   DEVICE\_VERSION | Byte\[\] | fixed | 6   |
| NEW\_PINPUKPIN | String | variable | 32  |
| OTP\_CONFIG | Byte\[\] | fixed | 2   |
| AST\_OFFLINE\_KEY | Byte\[\] | fixed | 16  |
| *   PROPERTY\_KEY\_LIST<br>*   PROPERTY\_FLAGS\_LIST<br>*   PROPERTY\_OWNER\_LIST<br>*   PROPERTY\_ACKNOWLEDGEMENT\_LIST | Byte\[\] | variable | Max Message size (not used in FW) |
| SDK\_VERSION | String | fixed | 32  |

  

PROPERTY\_FLAGS BITS

| BITs | Name | Description |
| --- | --- | --- |
| 0x0001 | Reserved |     |
| 0x0002 | VALUE\_ENCRYPTED | 0=save in DB in clear text, 1=encrypted with DB-Key and save in DB  <br>When saved in database, the value will be saved encrypted . |
| 0x0004 | CONFIDENTIAL | Do never display this entry SSMS GUI |
| 0x0008 | UNIQUE\_TO\_USER | The value of this property must be unique to all devices belonging to same user. |
| 0x0010 | Reserved |     |
| 0x0020 | READ\_ONLY | This property is for SOAP and Clients Read-Only. Only SSMS is allowed to write values. |
|     |     |     |
| 0x00C0 | APP\_PORTAL\_ACCESS | 0x0000 = ALL – SSMS/SDK enforces access at their respective interface to portal and App. Portal, SSMS, SDK and App may access this property. |
|     |     | 0x0040 = NO\_PORTAL – Only SSMS, SDK and App may access this property. |
|     |     | 0x0080 = NO\_APP – Only portal, SSMS and SDK may access this property. |
|     |     | 0x00C0 = SDK\_SSMS\_ONLY – Only SSMS and SDK may access this property. |
| 0x0300 | CACHE\_POLICY  <br>Note: Concerning the handling of the CACHE\_POLICY, the SDK will take the active role. The SSMS only informs about changes on its side, but the actual data transfer is done by using SET-/GET\_PROPERTY initiated by the SDK. | 0x0000 = NO\_CACHING – SDK does not keep a local cache copy, i.e. behavior as before. |
|     |     | 0x0100 = SDK\_CACHE\_ONLY – The SDK stores this property locally only, i.e. it never synchronizes the property with the SSMS. This setting may only be used between SDK and App. |
|     |     | 0x0200 = SYNCHRONIZE\_FROM\_SDK – The SDK keeps a local cache copy for this property. Modifications will be propagated to the SSMS, when SDK is logged into SSMS. The SDK will never overwrite its local copy with modifications from the SSMS, when the PROPERTY\_ONWER is DEVICE. This flag may not be used by the portal while writing a property.  <br>Note: If the App sets this flag in combination with property owner USER or GROUP, the modification will be synchronized to all devices of the user or group, respectively. |
|     |     | 0x0300 = SYNCHRONIZE\_FROM\_SSMS – The SDK keeps a local cache copy for this property. Modifications from the SSMS will automatically overwrite the local cache copy, when SDK is logged into SSMS. The SDK will never propagate modifications to the SSMS. This flag may not be used by the App while setting a property.  <br>  <br>Note: If the portal uses this flag in combination with property owner USER or GROUP, the modification will be synchronized to all devices of the user or group, respectively. |
| 0x0400 | IN\_KEYSTORAGE | The SDK allows access only, if the keystorage is opened. May only be set, when CACHE\_POLICY != NO\_CACHING. |
| 0x0800 | SYNCHRONIZATION\_PENDING | This flag will only be set during read accesses. It informs the App or the portal that a property was modified, but that this modification was not yet successfully propagated to the SSMS or SDK, respectively, because the client did not yet transfer it via SET\_PROPERTY or GET\_RPOPERTY, respectively. It will only be set, if the synchronization direction of CACHE\_POLICY is appropriate:<br><br>*   Read access from portal and CACHE\_POLICY == SYNCHRONIZE\_FROM\_SSMS or CACHE\_POLICY == NO\_CACHING; note: if PROPERTY\_OWNER == USER/GROUP this flag will be set until all devices have executed a GET\_RPOPERTY<br>*   Read access from App and CACHE\_POLICY == SYNCHRONIZE\_FROM\_SDK.  <br>    This flag may not be set during write accesses |

## ENUM PROPERTY\_TYPES

| Value | Name | Description |
| --- | --- | --- |
| 0x00 | OCTETSTRING | Binary value |
| 0x01 | INTEGER | This is 4 bytes.  <br>The Format is in big endian. For example if the value is 0x0138A4 then:  <br>Byte 0 = 0, byte 1 = 01, byte 2 = 38 and byte 4 = A4. |
| 0x02 | BOOLEAN | First byte = 0 means false First byte = 1 means true |
| 0x03 | UTF8STRING | UTF Unicode encoding |
| 0x04 | DATE | The date has the following format:  <br>*YYYY-MM-DD HH:MM:SS (2001-07-04 12:08:56)*  <br>The Date and Time are always in Time-Zone: GTMThe time is optional. |

## ENUM PROPERTY\_OWNER

| Value | Name | Description |
| --- | --- | --- |
| 0x00 | OWNER\_DEVICE |     |
| 0x01 | OWNER\_USER |     |
| 0x02 | OWNER\_GROUP |     |
| 0x3 | OWNER\_GLOBAL | MSX |

## ENUM UPDATE\_TYPE

| Value | Name | Description |
| --- | --- | --- |
| 0x00 | Client | Update for clientTypes Android, iOS, Windows, Mac, Linux |
| 0x01 | Firmware |     |

EMBEDDED\_RESPONSE