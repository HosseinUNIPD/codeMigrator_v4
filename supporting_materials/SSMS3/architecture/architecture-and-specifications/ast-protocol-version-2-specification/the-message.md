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