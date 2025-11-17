# Using SSMS-3 PushNotification Sending for huge number of messages / potential adjustments

SSMS 3.7 provides SOAP API for sending Push Notifications independently of Trusted Message Sign (TMS) or Display Message (DM) use cases. 

This API allows for sending Push Notifications to a dedicated user. SSMS would then send the Push Notification to all AST-Devices belonging to the user and that support Push Notification. The list of targeted AST-Devices can be further reduced by specifying filter. 

In current architecture, *preparation* of the Push Notification is handled synchronously per call and returns error codes, if required. The actual sending part is delegated to an *Executor* and carried out asynchronously in separate Threads. 

Currently, this Executor also carries out other "one-shot" tasks, like sending Push Notifications that accompany TMS or DM messages as well as sending TMS and DM messages as such. Those tasks get executed as parallel Threads and therefore are unordered. 

The initial capacity of the Executor (i.e., number of Threads) depends on local config and the scalability factor that is applied. The Executor buffers additional tasks in a FIFO structure. 

## Use Case

BEKB wants to send individual Push Notifications to many users in short time. Sending of those Push Notifications have lower priority than the other use cases. It shall especially be prevented that such push notifications due to their numbers significantly delay or even block Push Notifications that are sent in the course TMS use case. Also, the frequency of initiating Push Notification sending (i.e., calling respective SOAP API) shall not slow down or overload SSMS.

![](./attachments/image2023-12-5_14-32-43.png)

The use case can already be implemented by BEKB based on existing API even without being able to prioritize externally triggered Push Notifications lower than those that are generated in the course of TMS flows. Nevertheless, the Push Service from BEKB that would call SOAP API of SSMS must not just flood the system but allow for tuning the frequency which Push Notification sending is requested with. E.g., by using a fixed-size connection pool to control concurrency. This would also implement back pressure to some degree: If preparation of Push Notifications in SSMS (before actual sending) takes longer due to current system utilization, it would also slow down producer of the SOAP calls due to synchronous processing.

While this would not include the actual sending part to Google Firebase or Apple APNS, KOBIL does not believe that this is a problem in itself in normal operations, as this part is usually relatively fast. Of course, delays in the course of failures on the side Google Firebase or Apple APNS, or in the network connection towards them, would not be perceptible on the sender side ("Push Service"), until the Executor's capacity is maxed out and no further tasks can be put.  

KOBIL is not aware of any issues with this approach also with respect to lacking of explicit separation or prioritization. 

BEKB wants to provide an additional parameter to the SOAP call that would contain a customer chosen `Message-ID` . This ID shall *not* be contained in the Push Notification Message itself, but routed through the processing steps of SSMS, so that it is added to logs, tracing and ASM-Reporting entries.  

The following adjustments could be implemented on SSMS side, if they turn out to be relevant.

### Separation of Executors

An additional Executor can be added to process Push Notifications that were triggered externally. While it would not allow for prioritizing internal tasks over external push notification tasks, it would prevent that a huge number of externally triggered Push Notifications could be scheduled before any internal task. 

This change would not require any visible API changes. 

### Explicit Prioritization of Push Notifications

This change requires an additional Executor as well, similar to the previously described change. 

However, this new Executor would be used to process internally as well as externally triggered Push Notifications. It would additionally be configured with a maximum of Threads to constraint the number of parallel executions, and be backed by a *bounded* PriorityQueue to hold tasks that have not been assigned to a thread yet. The upper bound would ensure that no more Push Notifications would be accepted, when the queue is filled up to its maximum. This would also lead to an API change with respect to an additional error condition.

All internally created Push Notifications (i.e., in the course of TMS or DM use cases) would automatically be assigned a medium priority. The SOAP API to send Push Notifications would receive an *optional* parameter that allows for sending with lower, higher or the same priority. Default would be to send with the same priority to maintain backwards compatibility. 

### Load-testing of Push Notification Sending

KOBIL would set up a reference system and simulate different loads of external Push Notifications in combination with different regular system loads (i.e., apps log in, do TMS, ...). In the course of this simulation, Google Firebase and / or Apple APN would be substituted with a Mock that allows for measuring number of sent Push Notifications. 

### Adding Report Entries of Successfully Sent Push Notifications

KOBIL does intentionally not add entries to ASM-Reporting regarding *successfully* sent, as it would lead to too many uninteresting ASM-Reporting entries together with respective load on the table. 

However, KOBIL *could* add such events to ASM-Reporting as well. To compensate for that, a filter would be applied by default that those entries will not be reported. However, this default-configuration cannot be applied automatically in the course of an update, so we consider it a *breaking* change. While this would usually require a major version update (or a CDP-variant of the affected component(s)), it could be handled with update documentation, if supported by KOBIL Professional Services Team. 

### Adding a Customer-defined PushNotification-ID 

This would require an additional, optional, String-valued parameter `custom-message-ID` . If set, this `custom-message-ID` would be included as String-Value in each ASM-Reporting-Entry as (part of) Details as well as as part of the formatted log message of corresponding logs. It would also be put to at least one Span in Distributed Tracing as an attribute.   
  
KOBIL prefers to implement a new SOAP function over extending the existing one, as an optional IDs in itself is not easily explainable to customers in general: The idea behind would be to transport something like a message-*batch*\-ID, but batching is entirely transparent to the processing in SSMS.   
This fact is almost neutral for efforts.