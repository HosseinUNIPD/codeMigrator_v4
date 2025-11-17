# Use QR codes to approve business transactions

This article shows how to use AST QR Code Login functionality to approve business transactions. This targets scenarios where business transactions are submitted on a separate device (e.g. on a PC browser) and shall be approved using an App on a mobile device that implements KOBIL MasterController SDK (or AST-SDK).

> [!WARNING]
> The described solution ***does not provide as strong security properties*** as AST TMS flow would because of the following aspects:
> *   The content of the business transaction is shown to the user in a potentially unsecure environment (e.g. the browser).
> *   User approval of the business transaction is weakly linked to the to-be-signed content. I.e. it is not possible for the user to clearly link the scanned QR-code to the content of the business transaction.
> *   The quality of the transaction reference depends on application design and can range from a user session identifier (e.g. of the browser session) to a hashing over the transaction data.

  

## Flow

The following sequence is based on the idea that the `portalSessionId` parameter can be prefixed according to the use case (e.g. "trx:" for business transaction), when creating the `nonce` in SSMS. This allows for easy separation of the use cases when processing `DeviceEvents` , as subsequently depicted with the "Event Handler". Please note that the "Event Handler" can easily be split with respect to the use cases. I.e. as "Login Event Handler" and a "Transaction Event Handler" could register separately as portals to SSMS to ensure that they have their own event queues and then discard all events they are not responsible for.

  
![](./attachments/plantuml5932499754905416105.png)

  

> [!INFO]
> Please refer to SSMS User Manuals regarding standard QR-Code login flows.

## Related articles

*   Page:
    
    [Use QR codes to approve business transactions](/confluence/display/SSMS/Use+QR+codes+to+approve+business+transactions)