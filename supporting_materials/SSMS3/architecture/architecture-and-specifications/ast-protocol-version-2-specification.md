# AST Protocol Version 2 Specification

This communication protocol specifies the transport protocol between the SSMS-AST Module, AST client and AST device.

# Table of Contents

*   1 [Introduction](#introduction)
    *   1.1 [Official Names](#official-names)
*   2 [HTTP Layer](#http-layer)
    *   2.1 [Pending Http request](#pending-http-request)
    *   2.2 [Request a Bid](#request-a-bid)
    *   2.3 [Keep Alive Mechanism](#keep-alive-mechanism)
    *   2.4 [HTTP Response Code](#http-response-code)
    *   2.5 [HTTP GET Request](#http-get-request)
*   3 [Message control flow](#message-control-flow)
    *   3.1 [Session Keys (version-2)](#session-keys-version-2)
    *   3.2 [Send/Receive Counters (version-2)](#sendreceive-counters-version-2)
*   4 [Encryption / AES256](#encryption-aes256)
    *   4.1 [Counter mode](#counter-mode)
    *   4.2 [Message Authentication](#message-authentication)
    *   4.3 [Counter Example (version-2)](#counter-example-version-2)
*   5 [The Message](#the-message)
    *   5.1 [The header](#the-header)
    *   5.2 [The Session-Key part (optional)](#the-session-key-part-optional)
    *   5.3 [The Data Part](#the-data-part)
    *   5.4 [The MAC](#the-mac)
    *   5.5 [Message Segmentation (postponed for future Milestone)](#message-segmentation-postponed-for-future-milestone)
    *   5.6 [Participants Version Numbers](#participants-version-numbers)
    *   5.7 [BID\_REQUESTER Participant Counters](#bid_requester-participant-counters)
    *   5.8 [Maximum packet length](#maximum-packet-length)
*   6 [Commands between SSMS and Client/Device](#commands-between-ssms-and-clientdevice)
    *   6.1 [DEVICE\_HELLO](#device_hello)
    *   6.2 [SERVER\_HELLO](#server_hello)
    *   6.3 [DEVICE\_SIGNATURE](#device_signature)
    *   6.4 [ACTIVATION](#activation)
    *   6.5 [TRANSACTION](#transaction)
    *   6.6 [DISPLAY\_MESSAGE](#display_message)
    *   6.7 [CLIENT\_IDLE](#client_idle)
    *   6.8 [GIVE\_DIRECTION](#give_direction)
    *   6.9 [DISCONNECT](#disconnect)
    *   6.10 [ALERT](#alert)
    *   6.11 [REGISTER\_PIN (DEPRECATED in MS5)](#register_pin-deprecated-in-ms5)
    *   6.12 [CLIENT\_BID](#client_bid)
    *   6.13 [VERIFY\_PIN (version-2)](#verify_pin-version-2)
    *   6.14 [EXCHANGE\_CAPABILITIES (Optional) (version-2)](#exchange_capabilities-optional-version-2)
    *   6.15 [TRANSACTION\_ACKNOWLEDGEMENT](#transaction_acknowledgement)
    *   6.16 [RESET (version 2)](#reset-version-2)
    *   6.17 [SET\_PROPERTY (MS4)](#set_property-ms4)
    *   6.18 [PROXY\_SERVER](#proxy_server)
    *   6.19 [GET\_PROPERTY (MS4)](#get_property-ms4)
    *   6.20 [PROPERTIES\_MODIFIED (MS7)](#properties_modified-ms7)
    *   6.21 [PROPERTIES\_MODIFIED\_ACKNOWLEDGEMENT (MS7)](#properties_modified_acknowledgement-ms7)
    *   6.22 [CERTIFICATE\_SIGN\_REQUEST (ONLY FOR SDP SMM)](#certificate_sign_request-only-for-sdp-smm)
    *   6.23 [REQUEST\_TOKENS\_SERVER](#request_tokens_server)
    *   6.24 [JWT\_TOKENS\_SERVER](#jwt_tokens_server)
*   7 [Commands between AppSDK and Server](#commands-between-appsdk-and-server)
    *   7.1 [APP\_BINDING](#app_binding)
    *   7.2 [APP\_STARTUP](#app_startup)
    *   7.3 [APP\_REACTIVATION](#app_reactivation)
    *   7.4 [EXCHANGE\_CAPABILITY](#exchange_capability)
    *   7.5 [CREATE\_ACTIVATIONCODE](#create_activationcode)
    *   7.6 [DELETE\_DEVICE](#delete_device)
*   8 [Commands between Device and Client](#commands-between-device-and-client)
    *   8.1 [Low Level Behavior](#low-level-behavior)
    *   8.2 [Secure Communication between Client and Device](#secure-communication-between-client-and-device)
    *   8.3 [ACTIVATIONCODE\_DIALOG](#activationcode_dialog)
    *   8.4 [PIN\_DIALOG](#pin_dialog)
    *   8.5 [DISPLAY\_TRANSACTION\_DIALOG](#display_transaction_dialog)
    *   8.6 [DISPLAY\_MESSAGE\_DIALOG](#display_message_dialog)
    *   8.7 [GET\_LOGIN\_OTP](#get_login_otp)
    *   8.8 [CHANGE\_PIN](#change_pin)
    *   8.9 [LOAD\_CERTIFICATE\_CHAIN\_LINK](#load_certificate_chain_link)
    *   8.10 [POLL](#poll)
    *   8.11 [REVERSE\_BUFFER](#reverse_buffer)
    *   8.12 [GET\_CERTIFICATE](#get_certificate)
    *   8.13 [EXCHANGE\_PROPERTIES (version-2)](#exchange_properties-version-2)
    *   8.14 [CHECK\_PIN (version 2)](#check_pin-version-2)
    *   8.15 [HANDLE\_TRANSPORT\_PIN (version 2)](#handle_transport_pin-version-2)
    *   8.16 [DEVICE\_RESET (MS4)](#device_reset-ms4)
    *   8.17 [PROXY\_DEVICE (MS4)](#proxy_device-ms4)
    *   8.18 [DISPLAY\_MESSAGE\_ACKNOWLEDGEMENT](#display_message_acknowledgement)
    *   8.19 [REQUEST\_TOKEN\_DEVICE](#request_token_device)
    *   8.20 [JWT\_TOKEN\_DEVICE](#jwt_token_device)
*   9 [Error handling](#error-handling)
    *   9.1 [Transport-Layer Errors](#transport-layer-errors)
    *   9.2 [Alert Codes](#alert-codes)
    *   9.3 [Locked User and Locked Certificate](#locked-user-and-locked-certificate)
*   10 [Definitions](#definitions)
    *   10.1 [Tags](#tags)
    *   10.2 [Commands](#commands)
    *   10.3 [Statuses](#statuses)
    *   10.4 [Risks](#risks)
    *   10.5 [Capabilities](#capabilities)
    *   10.6 [Checklist for introducing new capabilities](#checklist-for-introducing-new-capabilities)
    *   10.7 [Lengths of parameters](#lengths-of-parameters)
    *   10.8 [ENUM PROPERTY\_TYPES](#enum-property_types)
    *   10.9 [ENUM PROPERTY\_OWNER](#enum-property_owner)
    *   10.10 [ENUM UPDATE\_TYPE](#enum-update_type)
*   11 [Display Data Format](#display-data-format)
    *   11.1 [Display Characters](#display-characters)
    *   11.2 [Character Format](#character-format)

# Change history

Click here to expand...

|     |     |     |     |     |
| --- | --- | --- | --- | --- |
| **Date** | **Version** | **Status** | **Author** | **Remarks** |
| 11.04.2012 | 201 | C   | Emanuel Galea | Version 2  <br>Http response specifications.  <br>Improve TLV rules no 5. |
| 24.04.2012 | 202 | D   | Ralf Laue | Added remarks from meeting of TMs |
| 03.05.2012 | 203 | D   | Emanuel Galea | 1.  Includes remarks from TMs meeting<br>2.  Add status "RETRIES\_EXCEEDED" to app\_binding and activation<br>3.  AES2 is part of the header of SERVER\_HELLO instead of a parameter.<br>4.  GET\_CERTIFICATE returns device type as well. (see comments) |
| 11.05.2012 | 205 | D   | Emanuel Galea | 1.  GET\_CAPABILITES from Server command<br>2.  USE-CAPABILITIES command to server<br>3.  EXCHANGE\_CAPABILITIES command between client and device.<br>4.  Add definitions of tags, commands and statuses |
| 11.5.2012 | 206 | D   | Ralf Laue | Minor change in description of Capability-Commands, some clean-up |
|     | 207 |     | Emanuel Galea | 1.  Risks defined<br>2.  CLIENT\_BID returns a Response<br>3.  Capabilities definition moved to chapter 9 |
|     | 208 |     | Emanuel Galea | 1.  Define Risk information byte<br>2.  If client sends Get\_Capability, client must proceed with use\_capability<br>3.  Status codes definitions are in hex format<br>4.  New changes in version 2 are marked with "(version-2)" |
|     | 209 |     | Emanuel galea | 1.  Replace GET\_CAPABILITY and SET\_CAPABILITY<br>2.  Introduce again the command EXCHANGE\_CAPABILITY as an optional command<br>3.  Rename EXCHANGE\_CAPABILITIES between client and device to EXCHANGE\_PROPERTIES. |
|     | 210 |     | Emanuel Galea | Client does not send Alert on exchange-capabilities if the server doesn't support the requested capabilities. |
|     | 211 |     | Emanuel Galea | Add missing Tags definitions |
|     | 212 |     | Emanuel Galea | CAPABILITY TAG has a new number  <br>Add CAPABILITY\_PROPERTIES and VERIF\_PIN definitions |
|     | 213 |     | Emanuel Galea | 1.  New command "TRANSACTION\_ACKNOLEDGEMENT"<br>2.  Add Note to "verify PIN" in transaction command<br>3.  In PIN\_DAILOG, change the value name "TRY\_AGAIN" to PREVIOUS\_PIN\_WRONG and a note is added. |
|     | 214 |     | Emanuel Galea | Remove UNSUPPORTED\_COMMAND Status |
|     | 215 |     | Emanuel Galea | Add Tags for TRANSACTION\_ACKNOWLEDGEMENT and AES2 |
|     | 216 |     | Emanuel | 1.  DEVICE\_HELLO and SERVER\_HELLO use also different keys for encryption and mac.<br>2.  The AES-counter is never resetted.<br>3.  Improve text in verify pin. |
|     | 217 |     | Emanuel GaleaFelix Madlena | 1.  Session Keys derivation changed<br>2.  Verify\_PIN returns more status. |
|     | 218X |     | Emanuel Galea | 1.  Add locked User and locked Certificate Alerts<br>2.  AST Transport Layer (MTL) added |
|     | 219X |     | Manuel Hartl | Removed MTL / added alternative solution |
|     | 220 |     | Emanuel Galea | 1.  Define TEXT\_TOO\_LONG Status<br>2.  Disconnect returns a response<br>3.  Define NEGATIVE\_STATUS<br>4.  RISKS are defined in 4 bytes instead of 2 bytes<br>5.  DISPLAY\_MESSAGE\_DIALOG request will be replied with a response.<br>6.  RISK\_UID\_DETECTION added.<br>7.  Device Transport PIN handling commands |
|     | 221 |     | Emanuel Galea | Remove RETRIES\_EXCEEDED status. This is replaced with Alert 500-33 |
|     | 222 |     | Emanuel Galea  <br>Felix Madlena | 1.  Add chapter "Secure Communication between Client and Device"<br>2.  Replace Tag CERTIFICATE\_REQUEST to CERTIFICATE<br>3.  Add Risk CODE\_INJECTION<br>4.  Remove TEXT\_TOO\_LONG from DISPLAY\_MESSAGE\_DIALOG<br>5.  Change "CHECK\_TRANSPORT\_PIN" to "CHECK\_PIN"<br>6.  Add new response 0x10 for CHECK\_PIN<br>7.  Add notice about "pinRegistrationPending" flag.<br>8.  Add PIN min/max length and puk min/max to CHECK\_PIN<br>9.  FM improved the text in chapter "Send/Receive Counters<br>10.  PIN\_REGISTER response description improved to mention the pinRegistrationPending flag condition |
|     | 223 |     | Emanuel Galea | 1.  Add ACTIVE\_CERTIFICATE status for SERVER\_HELLO instead of UN\_MAPPED\_CERTIFICATE<br>2.  FM change chapter Secure Communication between Client and Device<br>3.  Added a new Participant "BID\_REQUESTER |
|     | 224 |     | Galea | 1.  On APP\_SDK Session, the disconnect must also have APP\_SDK participant.<br>2.  Not about BID\_REQUESTER resetting counters<br>3.  Add RESET\_COMMAND with zero counters<br>4.  Add APP\_NAME TLV |
|     | 225 |     | Galea | 1.  Define RESET COMMAND to 0x129<br>2.  APP\_NAME is now a UTFSSTRING and case sensitive<br>3.  DISPLAY\_MESSAGE can only be sent to device<br>4.  If RetryCouner is decremented to zero, an ALERT is fired.<br>5.  Add "reason" to ACTIVATION\_DIALOG<br>6.  Add HTTP GET Request description<br>7.  START\_DEVICE\_HELLO returns more statuses.<br>8.  Add comment to "parameter lengths restriction" |
|     | 226 |     | Galea | 1.  In Chapter 8, Change "GetChallenge(1)" to "GetChallenge(3)" as FM instructed<br>2.  Added failed definitions<br>3.  Remove WRONG\_CREDENTIALS from START\_DEVICE\_HELLO<br>4.  LoginOTP is 48 bytes<br>5.  Hardware-devices send APP\_NAME in DEVICE\_HELLO.<br>6.  Add status "NEED\_REGISTRATION" for SERVER\_HELLO<br>7.  Add "CLIENT\_CHECKSUM" as optional TLV in "DEVICE\_SIGNITURE"<br>8.  Hardware-Clients will call "START\_DEVICE\_HELLO" with two additional TLVs "CLIENT\_CHECKSUM" and "APP\_NAME"<br>9.  TLV rules, TLV may be optional.<br>10.  Add DEVICE\_RESET command |
|     | 227 |     | Ralf Laue  <br>Emanuel Galea | Milestone 4<br><br>1.  Change encryption/Mac for device to client communication (RL)<br>2.  Device\_Digest: add CHECKSUM to ACTIVATION request<br>3.  Add SET\_PROPERTY<br>4.  Add PROXY\_DEVICE and PROXY\_SERVER<br>5.  Change text to "CHECKSUM" for DEVICE\_SIGNATURE request<br>6.  Client should wait for CLIENT\_BID response.<br>7.  Set capabilities for MS4<br>8.  Improve Display Formatting Commands<br>9.  App\_name in Device\_Hello is not optional<br>10.  Define the SET\_PROPERTY TYPES and formats.<br>11.  Add GET\_PROPERTIES<br>12.  Add DisplayedOnHardware<br>13.  Remove "USER\_CANCEL" from ACTIVATIONCODE\_DIALOG<br>14.  Locale as 3 character ISO-639-3 format. |
|     | 228 |     | Emanuel Galea  <br>Joachim Frank | **Milestone 4**<br><br>1.  Locale is ISO-639-1 Format. 2 Letter code<br>2.  Changes to AppBinding/AppStartup/DeviceHello/ServerHello for processing updates<br>3.  Add comments to "deleting a property"<br>4.  SET\_PROPERTY, may return new status "NEGATIVE\_STATUS" |
|     | 229X3 |     | Emanuel Galea | 1.  Add **"Maximum packet length"** paragraph<br>2.  Add changes for the MS5- "updates pc" |
|     | 229X4 |     | Joachim Frank  <br>Emanuel Galea | 1.  Tag numbers for CD-Image (0xDF31) and higher were increased by 1, because 0xDF31 is already in use<br>2.  REGISTER\_PIN is now deprecated. There is no need to register the hardware pin anymore |
|     | 229X5 |     |     | 1.  Add InfoURL<br>2.  Add optional TLV column in TAGs definition. |
|     | 229X6 |     | Emanuel Galea | 1.  Add HW\_SERIAL\_NO to DEVICE\_HELLO request<br>2.  Add Personalized\_certificate to ACTIVATION Response |
|     | 229X7 |     | Emanuel Galea | 1.  Add parameter RETRY\_AGAIN\_DELAY to APP-STARTUP<br>2.  Add Status TEMPORARY\_LOCKED to APP-STARTUP<br>3.  TLC Rules added: The Server will accept any Tag order (MS5) |
|     | 229x8 |     | Emanuel Galea | 1.  Client will not send Disconnect-Ack to server<br>2.  Add status ACTIVATION\_UNMATCH\_USER to ACTIVATION-Response |
|     | 230 |     | Emanuel Galea | 1.  Add Status PROPERTY\_READ\_ONLY to Set\_Property\_Response<br>2.  Official Version fro MS5 |
|     | 231 |     | Marco Strohner,  <br>Emanuel Galea | 1.  Remove OFFSET TLV from GET\_PROPERIES<br>2.  In SET\_PROPERTY, the TLV Sub-System and alert-Code are mandatory if the status is "NEGATIVE-RESPONSE".<br>3.  Add new reason for ACTIVATION\_CODE\_DIALOG<br>4.  Clarify behavior for status ACTIVATION\_UNMATCH\_USER |
|     | 232 |     | Emanuel Galea/ Felix Madlena/  <br>Marco Strohner | **Milestone 5 / 6**<br><br>1.  Command CHECK\_PIN: change MAC to yes<br>2.  DisplayedOnHardware changed to 3<br>3.  Add TLV parameter timeout to PIN\_DIALOG<br>4.  TLV parameter retryDelay is only available for status TEMPORARY\_LOCKED<br>5.  DISPLAY\_MESSAGE\_ACKNOWLEDGEMENT<br>6.  Add Keep-Alive enhancement<br>7.  New status APP\_REGISTERED added to START\_DEVICE\_HELLO |
|     | 233 |     | Emanuel Galea | **Milestone 7**<br><br>1.  Add OTP\_CONFIG, ATC, ASM\_OFFLINE\_KEY to DEVICE\_SIGNATURE Command.<br>2.  Add new command "MODIFIED\_PROPERTIES" |
|     | 233x2 |     |     | 1.  Add MODIFIED\_PROPERTIES\_ACKNOWLEDGEMENT |
|     | 233x3 |     | Emanuel Galea | 1.  Change the name from MODIFIED\_PROPERTIES to PROPERTIES\_MODIFIED<br>2.  Refactor "UserID" parameter from SERVER\_HELLO to DEVICE\_SIGNATURE-Response. ONLY for MS7 |
|     | 233x6 |     | Emanuel Galea | 1.  Replace the name "IA5STRING" to "LATIN1\_STRING"<br>2.  add DEVICE\_ID in commands |
|     | 233x8 |     | Emanuel Galea | 1.  add P2S\_Message<br>2.  add PROPERT\_STATUS\_LIST to PROPERT\_MODIFIED\_ACKNOLEDGEMENT<br>3.  define IA5STRING to a 7Bit ASCII String |
|     | 233x10 |     | Emanuel Galea | 1.  add COMMAND SIGN |
|     | 233x11 |     | Ralf Laue | Moved all Commands from Offline-Spec |
|     | 233x12 |     | Emanuel Galea | Add "SUSPEND" and "RESUME" COMMANDS |
|     | 233x13 |     | Emanuel Galea | Add TIMEOUT\_VALUE for SUSPEND Response |
|     | 233x14 |     | Emanuel Galea | 1.  Refactor the SUSPEND AND APP\_RESUME commands<br>2.  Marked: (OFFLINE) |
|     | 233x15 |     | Marco Strohner | Add new values for suspend/resume |
|     | 233x16 |     | Emanuel Galea | 1.  Remove P2S\_Message<br>2.  Remove Resume Message<br>3.  Add GET\_LOGIN\_OTP command<br>4.  Add KEEP\_ALIVE (client-device)<br>5.  Add some missing parameters to APP-Startup |
|     | 233x17 |     | Emanuel Galea, Ralf Laue | 1.  Removed SIGN COMMAND. This was only required for P2S\_Message<br>2.  Ralf removed most of the comments. |
|     | 233\_x18 |     | Emanuel Galea, | 1.  Rename the "GET\_LOGIN\_OTP" between Client and SSMS with REQUEST\_NEW\_LOGIN\_OTP<br>2.  Add DEVICE\_ID to START\_DEVICE\_HELLO response<br>3.  Add "OWNER\_GLOBAL" for getProperty command.<br>4.  Device can set\_Properties only to OWNER\_DEVICE and OWNER\_USER<br>5.  Mark new Features with "MSX". |
|     | 235 |     | Emanuel | Add command CERTIFICATE\_SIGN\_REQUEST (ONLY FOR SDP SMM) |
|     | 236 |     | EG  | Add SDK\_VERSION to EXCHANGE\_CAPABILITIES |
|     | 237 |     | EG  | Move SDK\_VERSION to APP\_BINDING and ACTIVATION |
| 17.08.2016 | 238 |     | Joachim Frank, Simon Kulessa | 1.  Status TAKE\_CONTROL added<br>2.  Tags.TIMESTAMP replaced unused Tags.RESUME\_TICKET<br>3.  Tags.TIMEDIFFERENCE replaced unused Tags.SUSPEND\_KEY<br>4.  Clarified that both Tags (TIMESTAMP and TIMEDIFFERENCE) are optional regardless of the state. |
| 28.05.2018 | 239 |     | Markus Alberstadt | 1.  Add status code WRONG\_UDID to command APP\_STARTUP<br>2.  Add optional parameter old DEVICE\_ID to command APP\_BINDING<br>3.  Add optional parameter old certificate Issuer to command APP\_BINDING<br>4.  Add optional parameter old certificate Serial Number to command APP\_BINDING<br>5.  Add command CREATE\_ACTIVATIONCODE |
| 09.04.2019 | 240 |     | Markus Alberstadt | 1.  Add status codes GLOBAL\_PIN\_SET and GLOBAL\_PIN\_SET\_AND\_UPDATE\_AVAILABLE to command APP\_BINDING<br>2.  Add new capability (8) |
| 11.12.2018 | 300 |     | Marcus Lippert | Added new DEVICE\_UUID TLV that is introduced with SSMS 3.0<br><br>Partial reformatting; cleaned up remainders of unused RESUME\_TICKET |
| 24.03.2019 | 301 |     | Joachim Frank | Description of capabilityID=3 added |
| 11.12.2019 | 302 |     | Marcus Lippert | Added new parameter to [CERTIFICATE\_SIGN\_REQUEST](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) that allows SDK to ask for intermediate certificates. Feature requires  <br>respective capabilities to be present on SDK and on SSMS side. |
| 20.02.2025 | 303 |     | Markus Alberstadt  <br>Joachim Frank | Since SSMS 3.9.0 the command Activation is no longer supported by SSMS. |

  

# Introduction

The AST client can be the PC software or the App-SDK. The AST-client will act as a proxy between SSMS-module and the device. Certain non-encrypted packets are destined for the AST-client itself.  
A single Http message (request or response) has one unique command and can be encrypted and can be signed with a MAC. AST-client will forward all encrypted messages to device for encryption. Devices can either be hardware devices or virtual devices (i.e. the device role is provided by software as part of the app). 

## Official Names

SSMS Module "App Security Management". As menu title we can use "App Security". As packages and URL we can use "asm"  
Smart Phone and PC-Client "mIDentity app" As short form "mID App"  
The name for the module handling the message format (checking message integrity and generation of messages) is KOSEP (KOBIL Security Protocol) in firmware.

# HTTP Layer

The data will be transported on http layer Data from client and will always be http-post encoded as "application/octet-stream". The Http layer is done in the client and not in the device. I.e. the device will send binary raw data to the client and the client will create the http headers and encoding.  
Data packets from server to client are http OK packets with content-type "application/octet-stream". Other Http errors codes are considered as Fatal Errors and die Client has to display an error message accordingly. We will not support chunked packets.

## Pending Http request

HTTP is a half-duplex protocol, where the client starts a transaction with an http request (POST, GET, ...) and the server replies with http status-code 200 (OK). In AST's normal mode of operation the server needs to be able to *start the transaction* with the client. This is done by using long poll: The client takes care that the Server has a pending http request (POST). The server will leave the pending http request unanswered, until it requires to start a transaction (for example when receiving a command from soap).

Effectively, the client gives the control to start a transaction to the server.

In certain circumstances, e.g. when the user wants to change the device PIN and therefore has to initiate the communication with the server, he needs to get control over the half-duplex http channel back. He sends a new request ("bid") in parallel to the already pending "idle"-request (see below).

## Request a Bid

In normal operation mode, the client hands the right to initiate communication over to the server. If last command was server initiated then the client should issue a Client-idle command. Based on user interaction (e.g. PIN change), the client may require the server to give the control back, so that the client in turn can initiate a respective communication.  
It has to be ensured that the TCP/IP connection is not closed by either side while giving back control to the client.  
Until now no way was found to have the client send a new (second) request, before the server responded to the pending request without closing the TCP/IP connection. Therefore, this is achieved by means of the BID-command. Essentially the client does this by initiating a second connection in parallel to the pending one. This additional connection must have the same session identifier (presumably the same cookie), so that the server can identify the pending request that belongs to the bid.  
The server will release the pending Post command (ClientIdle) on the previous session by sending a "GiveDirection" packet. On the second connection the server will send a Bid response and close the connection.

## Keep Alive Mechanism

SSMS ASM allocates resources for connected clients (e.g. session information, open TCP/IP connections …). So SSMS has to cleanup disconnected sessions. In normal operation, the client has to disconnect from the server to allow SSMS to release respective resources. Client sends a "disconnect" command to server before disconnecting the SSMS connection.  
However, the server will maintain a timeout mechanism for each session to be able to clean up stale resources.  
When a client is disconnected from SSMS due to other reasons, the SSMS will not notice that the client is not available anymore. For this reason, the SSMS has a timer called client idle timeout which has a default of 10 minutes (configurable). This value is sent to client in the ServerHello command.  
Every communication from the client to the server resets the timeout.

If the session times out on the server side, the session is cleaned up to free unused resources.  
The client can refresh the connection by sending a new client idle command. According to 'Request a BID', this may require the client to obtain control by sending a Client-bid command over a separate channel.  
Client will send BID (used as a Keep-Alvive) every "clientIdleTimeout" independently if client has direction or not.  
In case Server has HTTP-Direction, the client send BID on a new TCP/IP Connection using the same cookie as on the primary connection. Server response with BID-Resposne and sends a "GIVE\_DIRECTION" on primary connection.  
In case Client has HTTP-Direction, the client sends the BID on the primary connection and must first wait for "BID-Response" before client can send to server again.

## HTTP Response Code

All response codes other than 200 (OK) will result in an Alert and the payload is ignored. Every Client has explicit sub-system defined for this purpose. The error codes for this this sub-system are identical to the http response. All client alerts are send to SSMS with one exception. The http-response 503 means server is busy and hence the client will not send this alert to SSMS instead it will display a message such as "Server is Busy, try later" to the user. SSMS will always send the AST packets payloads (even Alerts) with http-response 200.

## HTTP GET Request

AST protocol employs "post" requests only. SSMS will not process any get-requests and will answer all get-requests with HTTP-OK response. Get-requests may be used to test the SSMS connection.

# Message control flow

## Session Keys (version-2)

We will use two Session-Keys, one for encryption and one for the Message Authentication (MAC). The session key is not renegotiated during the duration of a session.

1.  Device generates a random 256 bit AES key AES1 and RSA-encrypts it using the SSMS ASM module public encryption key
2.  Device derives AES1mac and AES1enc by calculating AES1mac = KDF(AES1, "AES1-MAC" || 0x00 || "DEVICE-SSMS" ||"100000000") and AES1enc = KDF(AES1, "AES1-Encrypt" || 0x00 || "DEVICE-SSMS" ||"100000000")
3.  Device sends the encrypted AES1 with the DEVICE\_HELLO to SSMS. The TLV payload is protected with AES1enc and AES1mac.
4.  SSMS decrypts AES1 with his ASM module private encryption key. If RSA decryption fails, SSMS shall report a MAC verification Alert.
5.  SSMS derives AES1mac and AES1enc as described in Step 2
6.  SSMS generates a random 256 bit AES key AES2
7.  SSMS sends AES2 as a TLV to the device with SERVER\_HELLO. The TLV payload is protected with AES1enc and AES1mac.
8.  Both sides derive AESmac and AESenc by calculating AESmac = KDF(SHA256(AES1||AES2), "MAC" || 0x00 || "DEVICE-SSMS" ||"100000000") and AESenc = KDF(SHA256(AES1||AES2), "Encrypt" || 0x00 || "DEVICE-SSMS" ||"100000000")

  
Now, both sides use AESmac for MAC-integrity and AESenc for the packet encryption during this session.

```
KDF(byte[] Key, String usage) {
  K(1) = CMAC(Key, ‘1’ || usage)
  K(2) = CMAC(Key, ‘2’ || usage)
  Return K(1)||K(2)
}

```

*   KDF is implemented similar to [http://csrc.nist.gov/publications/nistpubs/800-108/sp800-108.pdf](http://csrc.nist.gov/publications/nistpubs/800-108/sp800-108.pdf) (CMAC-Countermode)
*   RSA encryption is performed with OAEP padding as defined in PKCS#1v2 (Mode OAEPWithSHA256AndMGF1Padding)
*   CMAC is performed as defined in NIST SP 800-38B

## Send/Receive Counters (version-2)

A counter is used for uniquely distinguish all sent messages. Additionally the same counter is used as parameter for encrypting messages using the Counter Mode (see below).

*   Every two communication parties have their own send and receive counters.
*   The sending party includes the sending counter (for a specific destination) in the message.
*   Both counters are zero at startup – the first message contains zero as counter. The counters are incremented by the message size
*   The receiving-party compares its receive-counter is equal to the received message counter before starting the decryption.

*   *   If the receive counters are equal, then the message will be processed normally. The locally stored receive-counter is incremented by every byte received.
    *   If the message receive counter is less than the stored counter (the difference between message receive counter and stored receive counter equals to the message size), the server assumes that a message loss occurred and the client resent its last message. At this point the server has to decide which party sent the last message ("has direction") before the message loss. If the server sent the last message, the last (cached) response will be sent to the client. If the server had control ("had direction"), than it does nothing.
    *   The receiving parties CLIENT, APP\_SDK, BID\_REQUESTER and DEVICE should never receive resent messages. If they do, the protocol must be terminated by sending an alert.
    *   If the message receive counter is higher than the stored value, or it is less than the stored counter and the difference between the message receive counter and the stored received counter does not equal the message size, then the protocol must be terminated by sending an alert.
*   If a party decides to resend a message, the party has to make sure that the same channel type (secure vs. insecure) is used.
*   If the counter reaches the maximum value, the connection must be closed.
*   About BID see [\_BID\_REQUESTER\_Participant\_Counters](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381)

# Encryption / AES256

## Counter mode

A flag in the message header indicates if the message is encrypted or not.  
Encryption of (parts of) the messages is done with a symmetric session key (AES256) using it in Counter Mode (CTR) without padding. I.e. the cipher text has the same size as the plain text.  
According to the block size of AES, the counter consists of 16 bytes. The initial value is zero (i.e. all 16 bytes are zero).  
The AES 16 byte counter is defined as follows:

|     |     |
| --- | --- |
| MSB |     |
| Byte 16 to 6 | these bytes are always zero |
| Byte 5 | (See Message Byte 3,4 / Bit 2,3,4)  <br>When Client sends this byte is set to 0  <br>When Device sends this byte is set to 1<br><br>When Server sends this byte is set to 3 |
| Byte 4 to 1 | the current message counter |

General note for CounterMode: The counter must never be reused for the same session key.

## Message Authentication

Messages may be authenticated using a C-MAC based on the session key (i.e. AESmac). A flag in the header signals whether a message contains a MAC or not. Every incoming message with a MAC must be verified before being processed (including messages that trigger resending already sent messages).  
The MAC, if present, covers the whole message including the header, the optional session-key, and the data-part. The MAC is appending to the message in the following format:

|     |     |
| --- | --- |
| MAC | The MAC covers always the whole message including the header, session-key (if present) and encrypted (if data encryption is set) data-part.  <br>Certain commands must have a MAC. |

## Counter Example (version-2)

### Receiving of message with non-encrypted payload

One party received a message with 72 bytes (16 bytes header, 40 bytes Payload,16 bytes MAC) containing the counter value 2000. The party compares this to the last received counter value from the same sender (the old value must be 2000-72=1928).

### Sending of message with non-encrypted payload

The current sender counter is 2000. The party sends a message with 72 bytes. The send message contains 2000 as sender counter. The next message this sender sends will contain 2072 as sender counter.

### Sending of message with encrypted payload

The current sender counter is 2000. The party sends a message with 72 bytes. The message contains 2000 as sender counter. The next message this sender sends will contain 2072 as sender counter.  
The payload will be encrypted with AES counterMode. The counterMode counter used is based 2000 (based on means: the last 4 bytes contain 2000) on 2000. After each AES block the counterMode counter is increased by one. So in case of AES256, the first 16 bytes will be encrypted with counterMode counter 2000, the seond 16 bytes will be encrypted with 2001, etc.

* * *

# The Message

Every message represents a unique command with parameters. The message format consists of the header part, optionally an encrypted session key, the data part and optionally a MAC. Reserved bytes shall be set to zero by the sender and the receiver shall ignore them.  
If stated differently, multi-byte numbers are transmitted in big endian format. (i.e. most significant byte will be transmitted first).

## The header

The header format is as follows:

|     |     |     |
| --- | --- | --- |
| **Byte** | **Name** | **Description** |
| 1   | Version | The current version is **2**. *(version-2)*  <br>This Version number is intended for the Message Frame, which includes this header and the cryptography schems (encryption, MAC).  <br>Can be increased, if we change the format in the future.  <br>It will not change, if we include a new command or a new parameter. |
| 2   | reserved |     |
| 3,4 | Flags | Bit 0 is LSB  <br>Bit 0 encryption: 0 = not encrypted, 1 = data Part is encrypted with session-key  <br>Bit 1 SessionKey: 1 = session key (encrypted with server public key) follows this header part.  <br>Bit 2,3,4: Destination (0 = Client, 1 =Device, 2 = AppSDK, 3 = SSMS, 4 = BID\_REQUESTER)  <br>Bit 5,6,7: Source (see above)  <br>Bit 8: 0 = no signature, 1 = MAC  <br>Bit 9: 0 = Request, 1 = Response  <br>Bit 10 0 = Message complete  <br>1 = Message consists of at least one more segment  <br>Bit 11 to 15 reserved |
| 5,6 | Command | Command from SSMS to Client/Device and vise-versa  <br>If command is not supported, then a response with status "UNSUPPORTED\_COMMAND" is send to participant. (version-1)  <br>If command is not supported, then an Alert ist sent. (version-2) |
| 7   | Status | 0 = OK  <br>\> 0 = OK with warning  <br>< 0 = Negative (i.e. 128 till 256 for unsigned Char) |
| 8   | reserved |     |
| 9,10,11,12 | Counter | Bytes 4 to 1 of counter for AES counter mode (see above) |
| 13,14 | length | Length of TLV blob in data-part. This field can be zero. |
| 15,16 | reserved |     |

## The Session-Key part (optional)

The Header is followed by the Session Key, if flag SessionKey is set.

|     |     |     |
| --- | --- | --- |
| **Byte** | **Name** | **Description** |
| 256 bytes | Session-key | The session key is an AES 256 key. It is encrypted with RSA-2048 using the server's public key.By SSMS ASM Module the Server's public key is the public key of the ASM-CA certificate. |

## The Data Part

The TLV is a Tag, Length and Value format. Every value must have a unique tag.  
The date written in the data part must be written in the order of the Tag number. Least significant numbers first.

|     |     |     |
| --- | --- | --- |
| **Byte** | **Name** | **Description** |
| 17 (+256) | TLV | The Tag is two bytes  <br>The length is 7 bits long and extends with another byte if Bit 8 (msb) is set.  <br>For the moment see information in Source documentation.  <br>The TVL encoding is KOBIL specific. This was being used by KOBIL in previous firmware. |

### TLV, Parameters rules

*   Every parameter is represented as a TLV
*   The length of the data part may be zero.
*   If data part length is not zero, all parameters defined for a command must be present in sequential order sorted by the TAG in ascending order. The Server will accept any Tag order (MS5), but will send the TLV in ascending order.
*   If a parameter is not needed / available, its length may be zero.
*   **MS4 not needed TLV may be omitted. TLV may be optional**
*   Additional Parameters in a TLV not specified to a command will be ignored. Irrelevant if the TLV is at the end of within the other TLVs.
*   Tags may be present several times. In this case only the first occurrence is evaluated. All following occurrences are ignored.
*   The TLV-handling operates according to the following guidelines

*   *   They conform at large to the BER encoding from X.690 (see chapter 8.1)
    *   The Tags are chosen from the context-specific and private class
    *   In difference to normal BER a 1-byte Tag and a 2-byte Tag with the same with Tag number refer to different objects. This stems from ISO 7816 (smart cards), for which the original firmware-implementation was done.
    *   Because of a "bug/omission" in the firmware code, Tags where the second byte has the 5 lowest bits set (is an Escape-Tag, e.g. 0x9F1F) may not be used. If needed, this may be fixed.

### Unsupported Commands (verion-1)

*   Unknown Commands-Requests will be rejected with a status "UNSUPPORTED\_COMMAND".
*   The response will have TLV length set to 0
*   If the Request had a MAC, then the Response must have a MAC as well.
*   If the request of an unsupported command has a MAC and the MAC is wrong then fire an ALERT. Unsupported commands with MAC must have a correct MAC.
*   The response for an unsupported command must have the response Bit.
*   The response for an unsupported command will exchange the SRC and DEST Participants form request.
*   The participant has to decide what to do when it receives an UNSUPPORTED-COMMAND Response. It can send an Alert or ignores the COMMAND, but it should never send the same unsupported command again.

### Unsupported Commands (verion-2)

An unsupported command will be rejected with an Alert. Modules will specify a specific error code for this.

## The MAC

16 Bytes MAC using the session-key AESmac

|     |     |
| --- | --- |
| MAC |     | Covers the whole message including header, session-key part (if present) and encrypted data-part.  <br>MAC is only present, if the corresponding flag is set. |

## Message Segmentation (postponed for future Milestone)

A message cannot be bigger than 2048 bytes due to firmware restrictions. If a message is larger than 2048 we have to use segmenting mechanism. The message will be segmented the first message will set the segment flag (Bit 10 of flags) to 1 and will set this bit to 0 on last of segment. SSMS-Server has to do segmenting before sending.

## Participants Version Numbers

All participants (client, device, server) must have a Version number of the same Format. The version numbers have a major, a minor and a build (patch) number. The Version Tag is a byte array of 6 bytes. Here is the definition of these 6 bytes:

|     |     |
| --- | --- |
| Byte 0 | Major Number |
| Byte 1 | Minor Number |
| Byte 2 to 5 | Build number |

The build number is NOT the SVN Version. This number will be incremented with every build and will be reset to '1' when the Major or the Minor changes.  
When converting to string, the preceding '0's shall not be displayed.

## BID\_REQUESTER Participant Counters

The BID\_REQUESTER participant is used when client establish a new parallel connection and sends CLIENT\_BID to retrieve the "Direction" on the normal client connection. This participant has also its own header counters. The counters for this participant will be resetted when the normal client connection ends.   
Max property value length in an AST-packet  
The max AST-packet length is 2048 when using hardware and 8096 when using software. Due that GET\_PROPERTY is wrapped in PROXY\_SERVER command we have to deduct the headers lengths.

## Maximum packet length

The maximum packet length including the header should not exceed 2048 bytes when using hardware and 64 KBytes when using virtual-devices .

* * *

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

  

* * *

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

  

* * *

# Commands between Device and Client

*   The client forwards all encrypted commands from SSMS to the device without change
*   The overall length of a single command may not exceed 2KB (including header, session key and MAC)

## Low Level Behavior

For the communication via USB or Bluetooth each transfer to and from the device starts with an additional header (named HID-header in the following, see below), whose length does not count against the 2 KB limit. The format of the header is different for each direction.

*   The HID-header for the direction to device has the following format
    
    |     |     |
    | --- | --- |
    | **Byte** | **Description** |
    | 0, 1 | HID command HIDCMD\_AST\_MESSAGE (= 000B) |
    | 2 to 5 | Length of the following message |
    | 6 to 9 | reserved |
    
*   The HID-header for the direction from device has the following format
    
    |     |     |
    | --- | --- |
    | **Byte** | **Description** |
    | 0, 1 | HID command HIDCMD\_AST\_MESSAGE (= 000B) |
    | 2, 3 | reserved |
    | 4, 5 | Length of the following message (may be 0) |
    | 6   | response status |
    | 7   | waiting time extension value (in seconds) |
    | 8, 9 | reserved |
    
*   The following response status codes are possible
    *   *   0 = success
        *   1 = encryption error
        *   2 = buffer overrun (host has sent more than 2048 byte)
        *   3 = no message (host has send no data)
        *   4 = WTE (device asks for waiting time extension)
*   If the status code is "WaitingTimeExtension", the length is always 0, as no command packet is present

The device will send a response to each request. The response may consist only of the HID-header, if no message is send. This is the case for all statuses not equal to 0 and may be the case for status 0, if there is no answer to an AST command (e.g., DeviceSignature-Response).

## Secure Communication between Client and Device

Communication between Client and hardware Device is encrypted using symmetric encryption and a pre-shared secret that is compiled into both parts. This encryption is done on the HID-layer, not as part of the Kosep-messages, thus the flag for encryption is not set. We plan to move the encryption out of the HID-layer into the Kosep-message at later time. The details of the encryption scheme are as follows

1.  Initially AST messages are not processed by firmware. If the firmware receives a AST message it will reply with an empty HID packet.
2.  Client sends Vendor Request GET\_CHALLENGE(3) over HID (or HID-over-Bluetooth respectively)
3.  Firmware answers with 16 byte random data generated by the Smartcard. The firmware may also reply with an error if not Smartcard is available. From now on the firmware will accept AST messages. The payload of all AST HID messages (excluding HID headers) is encrypted using AES-CTR mode with the exchanged random data as initial counter and the hardcoded key.
    1.  The counter is shared for receiving and sending messages
    2.  The counter works in wrap-around mode
    3.  The client can resynchronize the counter by sending a new GET\_CHALLENGE(3) at all times.

The AST commands between Client and hardware device are also usually MACed with a different symmetric key, which is also compiled in. For details, which commands are MACed and which are not, see the command description.  
The communication between Client and virtual Device is neither encrypted nor MACed. This is for security reasons, as we assume that debugging software only is easier. Thus, no information on the protection of the communication between Client and hardware Device may be gained from analyzing the communication between Client and virtual Device.

## ACTIVATIONCODE\_DIALOG

### Request

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Reason | ACTIVATION\_DIALOG\_REASON OK | INTEGER | (first try is always OK) (Value 0) |
|     | PREVIOUS\_CREDENTIALS\_ WRONG |     | ( Value 1) |
|     | REGISTER\_APP |     | ( Value 2) |
|     | UNMATCH\_USER |     | ( Value 3)  |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The device sends this command, if it needs the activation code. Client requests the userid and activation code from user.   
The Reason could be:  
0 = first   
1 = Previous credentials were wrong.   
2 = App registration required  
3 = unmatch user

### Response

**Status:OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| userId | USER\_ID | STRING |     |
| activation code | ACTIVATION\_CODE | STRING |     |
|     | SDK\_VERSION   | STRING | (Since MS8) |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

If user cancels the dialog, the client will send a DISCONNECT to device.

## PIN\_DIALOG

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| reason | PIN\_DIALOG\_REASON  | INTEGER | (TRANSACTION=1, PREVIOUS\_PIN\_WRONG=2) |
| RetryCounter | RETRY\_COUNTER | INTEGER |     |
| timeout in seconds | TIMEOUT\_VALUE | INTEGER |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client  | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The device sends this command, if it needs the PIN for some operation.

> [!INFO]
> Note: the parameter "RetryCounter" will be ignored if the parameter "reason" is not set to "PREVIOS\_PIN\_WRONG". If reason is "PREVIOS\_PIN\_WRONG, the RetryCounter is never set to zero. Die device will generate an Alert if the retryCounter is decremented to zero.

  

> [!INFO]
> Note: the parameter timeout will be ignored if the parameter "reason" is not set to ""TRANSACTION".  
> The reason "TRANSPORT\_PIN" is deprecated.

###   
Response:

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PIN | STRINGPIN |     |

  
  

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| USER\_CANCEL | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | ```<br>Cancel Button<br>``` |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The client provides the PIN with this command. This command will be used to send the pin to Device. Device will cache the PIN till it is switched off or it receives the command disconnect.

## DISPLAY\_TRANSACTION\_DIALOG

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Text to display | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |
| confirmation type | CONFIRMATION\_TYPE | INTEGER |     |
| timeout in seconds | TIMEOUT\_VALUE | INTEGER |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client  | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
Confirmation type:

|     |     |     |
| --- | --- | --- |
| 0   |     | No need of confirmation. Dialog has only a close button << deprecated |
| 1   |     | needs confirmation with OK or Cancel |
| 2   | Split-Confirmation | Confirmation is done on mIDentity Air. The dialog displays a "cancel" button. The dialog is automatically removed when device sends Transaction-response or when a fatal error occurs. |
| 3   | Hardware-Confirmation | Confirmation and Cancelation is done on mIDentity Air+. The dialog displays no buttons. The dialog is automatically removed when the device sends a Transaction-response or when a fatal error occurs |

### Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>USER_CANCEL<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | Cancel Button pressed |
| USER\_CONFIRMATION | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | TIMEOUT Timeout |

  

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| Text which was displayed | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The client sends this message after the device requests to display the transaction text with DisplayTransactionDialog. The displayed text is also part of the command allowing the device to confirm that the displayed text is correct

## DISPLAY\_MESSAGE\_DIALOG

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| type | MESSAGE\_TYPE | INTEGER | 0 = Information,  <br>1= Warning,  <br>2 = Error,  <br>3 = DisplayedOnHardware |
| Text to display | DISPLAY\_MESSAGE | ```<br>UTF8STRING<br>``` |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The Device sends this command when it receives the SSMS command "DISPLAY\_MESSAGE".  
The client will respond immediately and will not wait until the user clicks on the "OK" button.

  
***DisplayedOnHardware***:  
The MESSAGE\_TYPE is set to -1, when device receives a DISPLAY\_MESSAGE and it has a display. In this case the "Text to Display" has a length of zero. The client has to display the user a localized notification message so that the user will look at the hardware device.

### Response

**Status:OK ** 

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

###   
START\_DEVICE\_HELLO

OTP\_CONFIG, ATC, AST\_OFFLINE\_KEY, LOGIN\_... are needed to get those values from the Client to the VirtualDevice.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | ```<br>PIN<br>``` | ```<br>STRINGPIN<br>``` |     |
| ```<br>Bluetooth_awake time in minutes<br>``` | ```<br>TIMEOUT_VALUE<br>``` | INTEGER |     |
| ```<br>Client's locale (Language)<br>``` | LOCALE | STRING |     |
| ```<br>Client type <br>``` | ```<br>CLIENT_TYPE<br>``` | INTEGER |     |
| ```<br>Client Version<br>``` | ```<br>CLIENT_VERSION<br>``` | BYTE\[\\\] |     |
| ```<br>Client_OS Version<br>``` | ```<br>Client_OS_VERSION<br>``` | STRING |     |
| ```<br>Client Device<br>``` | ```<br>CLIENT_DEVICE<br>``` | STRING |     |
| ```<br>Client Risk<br>``` | ```<br>CLIENT_RISKS<br>``` | BYTE\[\\\] |     |
| ```<br>Client Digest SHA256<br>``` | ```<br>CLIENT_CHECKSUM<br>``` | BYTE\[\\\] | ```<br><span style="color: #ff0000">MS4</span><br>``` |
| ```<br>App Name<br>``` | ```<br>APP_NAME<br>``` | STRING | ```<br>(<span style="color:#ff0000">MS4</span>)<br>``` |
| ```<br>OTP_CONFIG <br>``` | ```<br>(OFFLINE) (MS7)<br>``` | ```<br>INTEGER<br>``` |     |
| ```<br>ATC<br>``` | ```<br>(OFFLINE) (MS7)<br>``` | ```<br>INTEGER<br>``` |     |

**LOCALE:**  
The Locale is an ISO 639-1 format. i.e. for German "de", for English "en" etc..  
With this command the client can request the DeviceHello packet from the device. An USB device does ignore the amount of minutes to stay awake. A BT-device sets its timeout to turn off to "minutes to stay awake".  
The generate DeviceHello message is always the same except for the session key. The session key is generated during each power up and not changed until power down.  
If device has its own display then it will ignore the display height and display width parameters and will set its own display size and type.

**For Version 1:** For VirtualDevices, the PIN has already been validated by App\_Binding and App\_Startup and will be stored in volatile RAM as Device Pin until the VirtualDevice is disconnected.

**For Version 2:** For VirtualDevices the PIN will be ignored. The PIN should never be cached. 

**Client Digest SHA256 (**<span style="color: #ff0000"><strong>MS4</strong></span>**)**

This TLV is only used by hardware devices and is definitely required for hardware devices.  
For virtual devices this filed is optionally.   
The device will send this CLIENT\_CHECKSUM on command "DEVICE\_SIGNATURE"

**App Name (**<span style="color: #ff0000"><strong>MS4</strong></span>**)**  
The App Name is not optional.

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

### Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>UPDATE_AVAILABLE<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>ACTIVATION_SUCCESSFUL<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>APP_REGISTERED<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | ```<br>(<span style="color: #ff0000">MS6</span>)<br>``` |
| ```<br>UPDATE_NECESSARY<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_PIN<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |
| ```<br>ACTIVATION_CODE_EXPIRED<br>``` | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |     |

```
  
  

```

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>retryCounter<br>``` | ```<br>RETRY_COUNTER<br>``` | ```<br>INTEGER<br>``` | ```<br>optional MS5<br>``` |
| ```<br>UpdateType <br>``` | ```<br>UPDATE_TYPE<br>``` | INTEGER | ```<br>MS5<br>``` |
| ```<br>DownloadUrl<br>``` | ```<br>DOWNLOAD _URL<br>``` | STRING | ```<br>MS5<br>``` |
| ```<br>InfoUrl<br>``` | ```<br>INFO_URL<br>``` | STRING | ```<br>MS5<br>``` |
| ```<br>ExpiredInSeconds<br>``` | ```<br>EXPIRED_IN_SECONDS<br>``` | INTEGER | ```<br>MS5<br>``` |
| ```<br>DigestDownloadFile<br>``` | ```<br>DIGEST<br>``` | ```<br>Byte\[\]<br>``` | ```<br>MS5<br>``` |
| ```<br>OTP_CONFIG<br>``` | ```<br>OFFLINE<br>``` | INTEGER | ```<br>MS7<br>``` |
| ```<br>AST_OFFLINE_KEY<br>``` | ```<br>OFFLINE<br>``` | INTEGER | ```<br>MS7<br>``` |
| ```<br>LOGIN_MAXIMUM_RETRIES<br>``` | ```<br>OFFLINE<br>``` | INTEGER | ```<br>MS7<br>``` |
| ```<br>LOGIN_MAXIMUM_RETRIES_WITHOUT_DELAY<br>``` | ```<br>OFFLINE<br>``` | INTEGER | ```<br>MS7<br>``` |
| ```<br>LOGIN_RETRY_FIRST_DELAY<br>``` | ```<br>OFFLINE<br>``` | INTEGER | ```<br>MS7<br>``` |
|     | ```<br>DEVICE_ID<br>``` | INTEGER | ```<br>MS7<br>``` |

#### DEVICE\_ID (MS7)

SSMS sends DEVICE\_ID here for migration purposes. Clients which were registered before MS7 doesn't have a DEVICE\_ID. So here they become the DEVICE\_ID.

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
This command will either be sent after START\_DEVICE\_HELLO request failed, or after the connection between device and SSMS was established when receiving DEVICE\_SIGNATURE response in the device. Then it signals the update status for hardware devices.  
TLV parameters UpdateType, DownloadUrl, ExpiredInSeconds, and DigestDownloadFile will be set for UPDATE\_AVAILABLE and UPDATE\_NECESSARY. They have to be ignored for other statuses and for VirtualDevices (there, the update information was transmitted in APP\_STARTUP). See ServerHello for more details on these parameters.   
The TLV parameter RETRY\_COUNTER will be set for Statuses ACTIVATION\_SUCCESSFUL, INVALID\_PIN and ACTIVATION\_CODE\_EXPIRED. It has to be ignored for other statuses.  
If the PIN is invalid and it was the last try the device will send an alert.   
See [Locked User and Locked Certificate](#)

> [!INFO]
> **Note:**  
> For Status OK and UPDATE\_AVAILABLE the client must then send a "ClientIdle" command to SSMS Server, so that SSMS would have the right to start a transaction.

> [!INFO]
> **Please Note:**  
> If EXCHANGE\_PROPERTIES resulted in maximal properties <= 3, an empty USB message is sent instead of START\_DEVICE\_HELLO response for backwards comp ability reasons.

##   
GET\_LOGIN\_OTP

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

**Parameters: none**  
This command will be issued by client after noticing that the Device did sent **"deviceSignature"** with positive response to SSMS.

### Response:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>login-otp<br>``` | ```<br>LOGIN_OTP<br>``` | ```<br>Byte[]<br>``` | ```<br>  <br><br>``` |
| ```<br>userId <br>``` | ```<br>USER_ID<br>``` | STRING | ```<br>  <br><br>``` |
| ```<br>idleTimeout(seconds)<br>``` | ```<br>TIMEOUT_VALUE<br>``` | INTEGER | ```<br>  <br><br>``` |

The login-otp and idleTimeout are the same parameters received from the command "ServerHello".  
After this response the device will delete the parameters form its memory.  
See [5.1.2 LongOTP](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694381) for parameter information.

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

## CHANGE\_PIN

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| current PIN | PIN | STRING |     |
| PUK | PUK | STRING |     |
| new PIN | NEW\_PIN | STRING |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
The client sends this command to device when the user requested a change of the PIN. Client must first be connected to SSMS and have direction to send. It will request the direction to send by sending the "ClientBid" command.   
The client can send either the "current PIN" or the "PUK". Note both tags must be present, but one of them must have the length zero.

### Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_PIN Wrong Pin<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>INVALID_NEW_PIN_FORMAT<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | New PIN is Wrong |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| retryCounter | RETRY\_COUNTER | INTEGER |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
  
If the command is called while an SSMS session exits then the hardware device sends first **"REGISTER\_PIN**" to SSMS. On **"REGISTER\_PIN"** response. It will change the PIN in the smart-card. The SSMS register Pin is only used so that the user can log into the App (virtual PIN) with same pin as the hardware.   
If the command is called and no active session exits with SSMS the "**pinRegistrationPending**" flag will be set. On next successful login the "REGISTER\_PIN" will be send to SSMS and on response the "**pinRegistrationPending**" will be reset.   
The Retry Counter can be for the PIN or for the PUK, in case if PUK is used!  
If the PIN is invalid and it was the last try the device will send an alert.   
See [Locked User and Locked Certificate](#)

## LOAD\_CERTIFICATE\_CHAIN\_LINK

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>CVCertificate<br>``` | ```<br>CARDHOLDER_invalid_cert<br>``` | ```<br>BYTE []<br>``` |     |

  
This command is used to load a link of a certificate chain link. The certificates are provided as CV-certificates (card verifiable). The certificates have to be loaded in the correct order starting with the certificate just below the Root. The current certificate is substituted by the new one, if the check (name and signature) was successful.  
This is used for example for StartDeviceHello, where both the CA- and the ASM-certificate have to be loaded beforehand.

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

### Response:

**Status: OK**

NEGATIVE\_STATUS

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|  SubSystem Code | ALERT\_SUB\_SYSTEM | ```<br>INTEGER<br>``` |     |
| Error Code | ALERT\_ERROR\_CODE | ```<br>INTEGER<br>``` |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
Response should be OK if command could be executed successfully. Then Parameters will be ignored. When response status is NEGATIVE\_STATUS parameters will be evaluated.

## POLL

### Request:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
This command is sent by client every 500 milliseconds when both client and device can initiate an action.  
An example is when device sends "displayTextDialog" with type 2. In this case the user can click on the cancel button or press the OK button on the device. The device is always a slave, so it cannot initiate an action. When the device receives a Poll command and has nothing to send, it will respond with Poll response, otherwise with the command which was pending. Another example is when the device sends a "displayTextDialog" with type 3. Even though, the user has not the possibility to click the cancel button in that case, he still can cancel the transaction while performing a logout. The device also acts like a slave as described in the previous example.

### Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br>NO_PENDING_TRANSACTIONS<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

##   
REVERSE\_BUFFER

### Request:

**Parameters: none ** 

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

This command reverses the order of the buffer given as data part and sends it back as response. It is used for integration tests of the channel used for communication. This may be removed from the release version.

### Response:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

##   
GET\_CERTIFICATE

### Request:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

###   
Response:

| Status Code | Positive  <br>status | Comment |
| --- | --- | --- |
| ```<br>OK<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} |     |
| ```<br> NO_CERTIFICATE_ FOUND<br>``` | ![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} | ```<br>negative value<br>``` |

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|  Public Certificate | ```<br>Tag CERTIFICATE<br>``` | ```<br>BYTE[]<br>``` |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

##   
EXCHANGE\_PROPERTIES (version-2)

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
| ```<br>capability<br>``` | ```<br>CAPABILITIES<br>``` | ```<br>BYTE[]<br>``` |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

###   
Response:

**Status: OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|  capabilities | ```<br>CAPABILITIES<br>``` | ```<br>BYTE[]<br>``` |     |
| ```<br>Device type<br>``` | ```<br>Tag DEVICE_TYPE<br>``` | INTEGER |     |

  
With this command the client informs the device which capabilities and versions it supports. On response the device will send the capabilities and versions it will use for this session. Device selects the highest version which both client and device supports. The device must send only one version per capability ID.  
If the Device doesn't support the Client Capability ID's or doesn't support its version it will not return the capabilities in the response.  
If device doesn't response the capabilities which are mandatory for the client, the client will fire an alert.  
For more information see [Capabilities Definitions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=19694387).

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

##   
CHECK\_PIN (version 2)

### Request:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Hardware-Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

This command allows the client to check, whether the card is in transport PIN state or whether it has already its real PIN set.

### Response:

**Status:OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PIN\_STATE   | INTEGER | PIN\_STATE possible values: see below |
|     | PIN\_MIN\_LENGTH   | INTEGER | optional: may have length 0 |
|     | PIN\_MAX\_LENGHT | INTEGER | optional: may have length 0 |
|     | PUK\_MIN\_LENGTH | INTEGER | optional: may have length 0 |
|     | PUK\_MAX\_LENGTH | INTEGER | optional: may have length 0 |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Hardware-Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
There are the following possibilities values for the pin state:

*   *   SC\_INVALID (0x0) This should never happen and means that this card was not initialized correctly by 4smart space.
    *   SC\_NEED\_PUK\_PIN (0x1) Both PIN and PUK are still in transport state. To unblock the card both PIN and PUK have to be set by the user.
    *   SC\_NEED\_PIN (0x2) Only the PIN is still in transport state, the PUK was already set be 4smart space. To unblock the card the user has to set a PIN. (The difference between pin state 2 and 3 depends on how the PUK was initialized by 4smart space and is not of relevance in this context).
    *   SC\_OK (0x0F) The card is unblocked and may be used normally.
    *   SC\_BLOCKED (0x10):TransportPin OK, but blocked. Need PUK to release PIN again.

## HANDLE\_TRANSPORT\_PIN (version 2)

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | PIN | STRINGPIN |     |
|     | PUK | STRINGPUK |     |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

  
This command allows to put the card out of its transport state by setting real PIN and PUK (latter only if necessary). After successful execution of this command the card is unblocked and may be used normally. The parameter PUK must be empty, if pin state (queried before by CHECK\_ PIN) is SC\_NEED\_PIN (see above), i.e. the PUK is already set.  
This command generates an Alert, if the card is not in transport state anymore or if a PUK is present also not needed (i.e. already set). Both cases may only occur if there is something wrong programmatically.  
If the card communication fails, the command also generates an appropriate Alert. In this case the card is likely unusable and has to be reinitialized.  
On successful the device will set the "pinRegistrationPending" Flag. On next successful login the "REGISTER\_PIN" will be send to SSMS and on response the "pinRegistrationPending" will be reset.

### Response:

**Status:OK**

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

As all failure cases result in an Alert, the only valid response is success.

## DEVICE\_RESET (MS4)

### Request:

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

This command is send to device when client starts up. The header counters for this command are always zero. Device will reset all counters and is set in initialization state. This is similar as a device hardware reset.

### Response:

**Status:OK**

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} |

##   
PROXY\_DEVICE (MS4)

Together with PROXY\_SERVER this command is used to send confidential commands from the Client to SSMS and vice versa using the device encryption features. The transfer of the encrypted data between Device and SSMS is done via the command PROXY\_SERVER  
The EMBEDDED\_COMMAND and the EMBEDDED\_RESPONSE, respectively, is a complete AST command including headers. Whether it is encrypted or not depends on the direction.

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | EMBEDDED\_COMMAND | OCTET\_STRING |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client → Device<br><br>Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device:![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

If send by the Client, EMBEDDED\_COMMAND is in the clear, the device encrypts it and sends it on with PROXY\_SERVER.Request If send by the Device (as an answer to PROXY\_SERVER.Request), EMBEDDED\_COMMAND is the decrypted payload from PROXY\_SERVER.Request.

### Response

**Status:OK**

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | EMBEDDED\_RESPONSE | OCTET\_STRING |     |

  

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device → Client<br><br>Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

## DISPLAY\_MESSAGE\_ACKNOWLEDGEMENT

This message will be sent by an Air+ if the user has confirmed a message on the device. The client should immediately send a DisplayMessageAcknowledement response.

### Request:

**Parameters: none**

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→ Client | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

###   
Response:

**Status:OK**  
**Parameters: none ** 

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→ Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} (only on HID-layer) | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: yes![_tick_](./attachments/_tick_.svg){:height="16px" width="16px"} AES1 |

> [!INFO]
> **Note:** In DisplayMessageDialog MESSAGE\_TYPE will be set to 3.

\]

## REQUEST\_TOKEN\_DEVICE

Together with REQUEST\_TOKEN\_SERVER this command is used to request one or more JWT token from the SSMS. 

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | REQUEST\_TOKENS | OCTETSTRING  | List of audience strings separated with ';'. Audiences can be URLs |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Client→Device | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: not supported | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: not supported |

### Response:

There is no dedicated Response. After processing the command the Device will send a JWT\_TOKEN\_DEVICE to the client.

  

## JWT\_TOKEN\_DEVICE

Together with JWT\_TOKEN\_SERVER this command is used by the SSMS to retrieve created JWT token to the client. 

### Request:

| Parameter | Tag Name | Type | Explanations |
| --- | --- | --- | --- |
|     | TOKENS | OCTETSTRING  | List of issued JWT tokens (encoded / packed form) of the form <base64>.<base64>.<base64> separated by ';' |

|     |     |     |     |     |     |
| --- | --- | --- | --- | --- | --- |
| Direction: | Device→SSMS | Encrypted: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: not supported | MAC: | virtual device: ![_error_](./attachments/_error_.svg){:height="16px" width="16px"} /<br><br>hardware device: not supported |

  

**Response:**

na.

  

* * *

# Error handling

There are different types of Errors.

## Transport-Layer Errors

Transport-Layer errors are always fatal errors. The response is always a command "Alert" with an alert-code and the communication will be disconnected. If client receives an Alert from device it will forward the alert to SSMS and immediately afterwards it will disconnect the connection to SSMS and display an error message.  
Reason for a Transport-Layer Error:

*   unknown version
*   invalid length (missing MAC will also result in this error
*   invalid destination
*   signature invalid
*   command expects encrypted payload
*   counter invalid
*   device blocked (a device can be blocked after it did log in)
*   Encoding error
*   Encryption error
*   Command received in wrong state.

## Alert Codes

The alert codes have to be unique for the whole systems. I.e. it applies for server, devices and apps.  
The Alert has two integer parameters:

*   Sub-System (four bytes)
*   Error-Code (four bytes

For more information, please refer to Specifications\_AST\_xx.doc.

## Locked User and Locked Certificate

If client sends any command to Server and the Server noticed that either the user is locked or the device is locked then the SSMS will fire an Alert.  
Here are the error codes:

*   the user is locked by help desk:Subsystem=500, ErrorCode=31
*   the user is temporarily locked (RTC exceeded): Subsystem=500, ErrorCode=33
*   the certificate is locked:Subsystem=500, ErrorCode=29;
*   the certificate is expired: Subsystem=500, ErrorCode=34;
*   the certificate is not yet valid: Subsystem=500, ErrorCode=35;
*   The Smart-Card PIN is blocked (this is thrown after a START\_DEVICE\_HELLO)Subsystem=401, Error=Code17

  
If the Session is already closed. This comes with the RESET\_COMMANDSubSystem=500; ErrorCode=38  
**For all the above Alerts the client must display a meaningful message to the user.**

* * *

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

  

* * *

# Display Data Format

## Display Characters

*   Display Characters are:
    *   **Latin-1** Central Europe 0 to 0ff
    *   **Latin-2**East Europe (Bosnian, Polish, Croatian, Czech, Slovak, Slovene, Serbian, and Hungarian)
    *   **Latin-3**Turkish, Maltese, and Esperanto
    *   **Latin-4 Postponed -** Estonian, Latvian, Lithuanian, Greenlandic, and Sami.
    *   **Latin-5** **Postponed** - Belarusian, Bulgarian, Macedonian, Russian, Serbian, and Ukrainian
*   Euro '€' sign 0x20AC.
*   New line (0x0A) is also possible.
*   The display is always cleared before displaying a new message.
*   The default background color is defined by the customer or KOBIL.

## Character Format

The Text format is UTF8. If we receive a character which we cannot display the command will be response with a status error "Invalid Character".