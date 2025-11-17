# Distributed Tracing: Short feature description

*   [Basic tracing for all SSMS API functions](#basic-tracing-for-all-ssms-api-functions)
    *   [Incoming REST requests](#incoming-rest-requests)
        *   [ABS Synchronization](#abs-synchronization)
    *   [Servlet based](#servlet-based)
        *   [Overview](#overview)
        *   [Traced logic](#traced-logic)
    *   [Outgoing requests](#outgoing-requests)
        *   [ABS client](#abs-client)
        *   [Ssms Riak Client](#ssms-riak-client)
        *   [PushNotification requests](#pushnotification-requests)
    *   [Incoming SOAP requetst (SOAP WS)](#incoming-soap-requetst-soap-ws)
    *   [JGroups communication](#jgroups-communication)
        *   [Overview](#overview)
        *   [Tracing type](#tracing-type)
        *   [Used spans](#used-spans)
        *   [Used annotations](#used-annotations)
        *   [Tracing attributes details](#tracing-attributes-details)
    *   [Background tasks](#background-tasks)
    *   [GUI interaction](#gui-interaction)
*   [Database access](#database-access)
    *   [Overview](#overview)
    *   [Tracing type](#tracing-type)
    *   [Used spans](#used-spans)
    *   [Used annotations](#used-annotations)
    *   [Storing entity related data into the span](#storing-entity-related-data-into-the-span)
*   [Basic Trace Configuration](#basic-trace-configuration)
*   [AST flows](#ast-flows)
*   [Augmented SSMS logs](#augmented-ssms-logs)
*   [Tracing log appender](#tracing-log-appender)
*   [ASM reporting](#asm-reporting)
*   [ASM reporting with Multitenancy](#asm-reporting-with-multitenancy)
*   [Kernel Auditing](#kernel-auditing)
*   [Kernel Auditing with Multitenancy](#kernel-auditing-with-multitenancy)
*   [Performance impact](#performance-impact)
    *   [Reference Test LP1](#reference-test-lp1)
        *   [SNAPSHOT-release from feature branch](#snapshot-release-from-feature-branch)
        *   [SNAPSHOT-release from trunk](#snapshot-release-from-trunk)
*   [Integration of tracing into dynatrace](#integration-of-tracing-into-dynatrace)
*   [List of searchable service names, span names, and attributes (aka tags)](#list-of-searchable-service-names-span-names-and-attributes-aka-tags)
    *   [Service names](#service-names)
    *   [Span names](#span-names)
    *   [Attribute names](#attribute-names)
    *   [SDK specific data](#sdk-specific-data)

# Basic tracing for all SSMS API functions

 [SSMSDT-26](https://documentation.kobil.com/jira/browse/SSMSDT-26) - Getting issue details... STATUS

## Incoming REST requests

### ABS Synchronization

 [SSMSDT-29](https://documentation.kobil.com/jira/browse/SSMSDT-29) - Getting issue details... STATUS

  

All ABS synchronization requests handled by OcHttpServletFilter in SsmsLoginFilter.java. OcHttpServletFilter created root scoped span with name like "/ssms-gui/rest/absSync/<\*>" and standard http tags:

![](./attachments/2019-09-03%2010.42.16%20localhost%20cb701efc5bcb.png)

 

After that in classes KernelUserRestServices.java and KernelListRestServices.java traceManager added annotation with input data attributes with name "REST-Service request".  
The following attributes will be added depending on the request.

Tracing attributes for ABS incoming requests:

| Method name | Java method | ```<br>REST-Service request attributes<br>``` |
| --- | --- | --- |
| PUT User | ```<br>KernelUserRestServices.addOrOverwriteUser<br>``` | tenantId  <br>userId  <br>userData.userType  <br>staticAttributes.<key>  <br>user.ecoId  <br>user.userId |
| GET User | KernelUserRestServices.getUser | tenantId  <br>userId |
| DELETE User | KernelUserRestServices.deleteUser | tenantId  <br>userId |
| PUT User Attributes | KernelUserRestServices.addOrOverwriteUserAttributes | tenantId  <br>userId  <br>attributeType  <br>attributes.<key> |
| POST User Attributes | KernelUserRestServices.addRemoveOrUpdateUserAttributes | tenantId  <br>userId  <br>attributeType  <br>attributes.<key>  <br>operation |
| DELETE User Attributes | KernelUserRestServices.deleteUserAttributes | tenantId  <br>userId  <br>attributeType |
| GET User Attributes | KernelUserRestServices.getUserAttributes | tenantId  <br>userId  <br>attributeType |
| PUT User Affiliations list | KernelUserRestServices.addOrOverwriteUserAffiliations | tenantId  <br>userId  <br>userAffiliations.contactListsMember<num>.ecoId  <br>userAffiliations.contactListsMember<num>.listId  <br>userAffiliations.contactListsAccessor<num>.ecoId  <br>userAffiliations.contactListsAccessor<num>.listId  <br>userAffiliations.chatGroupsMember<num>.ecoId  <br>userAffiliations.chatGroupsMember<num>.listId  <br>userAffiliations.broadcastListsMember<num>.ecoId  <br>userAffiliations.broadcastListsMember<num>.listId  <br>userAffiliations.broadcastListsSender<num>.ecoId  <br>userAffiliations.broadcastListsSender<num>.listId |
| POST User Affiliations list | KernelUserRestServices.addRemoveOrUpdateUserAffiliations | tenantId  <br>userId  <br>operation  <br>userAffiliations.contactListsMember<num>.ecoId  <br>userAffiliations.contactListsMember<num>.listId  <br>userAffiliations.contactListsAccessor<num>.ecoId  <br>userAffiliations.contactListsAccessor<num>.listId  <br>userAffiliations.chatGroupsMember<num>.ecoId  <br>userAffiliations.chatGroupsMember<num>.listId  <br>userAffiliations.broadcastListsMember<num>.ecoId  <br>userAffiliations.broadcastListsMember<num>.listId  <br>userAffiliations.broadcastListsSender<num>.ecoId |
| GET User Affiliations list | KernelUserRestServices.getUserAffiliations | tenantId  <br>userId |
| DELETE User Affiliations list | KernelUserRestServices.deleteUserAffiliations | tenantId  <br>userId |
| GET User Lists | KernelUserRestServices.getUserLists | tenantId  <br>userId |
| PUT List | KernelListRestServices.addOrOverwriteList | tenantId  <br>listId  <br>listData.type  <br>listData.category  <br>listData.list.ecoId  <br>listData.list.listId  <br>listData.attributes.<key> |
| DELETE List | KernelListRestServices.deleteList | tenantId  <br>listId |
| PUT Members to List | KernelListRestServices.addOrOverwriteMembersToList | tenantId  <br>listId  <br>members<num>.userId  <br>members<num>.ecoId |
| POST Members to List | KernelListRestServices.addRemoveOrUpdateMembersToList | tenantId  <br>listId  <br>operation  <br>members<num>.userId  <br>members<num>.ecoId |
| DELETE Members of List | KernelListRestServices.deleteMembersFromList | tenantId  <br>listId |
| PUT Senders to List | KernelListRestServices.addOrOverwriteSendersForList | tenantId  <br>listId  <br>senders<num>.ecoId  <br>senders<num>.userId |
| POST Senders to List | KernelListRestServices.addRemoveOrUpdateSendersForList | tenantId  <br>listId  <br>operation  <br>senders<num>.ecoId  <br>senders<num>.userId |
| DELETE Senders from list | KernelListRestServices.deleteSendersFromList | tenantId  <br>listId |
| PUT Accessors to List | KernelListRestServices.addOrOverwriteAccessorsForList | tenantId  <br>listId  <br>accessors<num>.ecoId  <br>accessors<num>.userId |
| POST Accessors to List | KernelListRestServices.addRemoveOrUpdateAccessorsForList | tenantId  <br>listId  <br>operation  <br>accessors<num>.ecoId  <br>senders<num>.userId |
| DELETE Accessors from List | KernelListRestServices.deleteAccessorsFromList | tenantId  <br>listId |
| GET List | KernelListRestServices.getList | tenantId  <br>listId |
| GET List of Members | KernelListRestServices.getMembers | tenantId  <br>listId |
| GET List of Accessors | KernelListRestServices.getAccessors | tenantId  <br>listId |
| GET List of Senders | KernelListRestServices.getSenders | tenantId  <br>listId |

If the value of any parameter is empty or null, then the corresponding attribute will be added with value "n\\a".

Example of tracing for ABS PUT user:

![](./attachments/2019-09-02%2011.20.15%20localhost%201a8cb546fad7.png)

If an error occurs during the execution of the request, information about it will be added as an annotation and the corresponding status will be set for the span:

![](./attachments/2019-09-03%2011.01.45%20localhost%20284d1332e7bd.png)

  

Also, child spans are created for individual stages of synchronization, so that it is easier to evaluate the time spent on these stages. Names of child spans are:"Execute task synchronization", " Execute at SSMS", "Execute At Riak", "Execute At ABS":

![](./attachments/2019-09-03%2011.10.04%20localhost%20379339464cf6.png)

Anonymous Activation

All Anonymous Activation requests handled by OcHttpServletFilter in RestLoginFilter.java. OcHttpServletFilter created root scoped span with name like "/ssms-services/rest/asm/<\*>" and standard http tags:

![](./attachments/2019-09-03%2012.23.14%20localhost%20d6070d95a098.png)

After that in class AsmRestServices.java traceManager added attribute with some input data and annotation with name "REST-Service response" with response attributes.  
The following attributes will be added depending on the request:

| Method name | Java method | Additional request tags | REST-Service response attributes |
| --- | --- | --- | --- |
| POST create Anonymous Activation | AsmRestServices.createAnonymousActivation |     | userId  <br>activationCode  <br>message  <br>resultCode |
| POST delete Anonymous Activation | AsmRestServices.deleteAnonymousActivation | userId | message  <br>resultCode |

Example of tracing for create Anonymous Activation:

![](./attachments/2019-09-03%2012.59.15%20localhost%20def9bb561a00.png)

Example of tracing for delete Anonymous Activation:

![](./attachments/2019-09-03%2013.01.18%20localhost%2068b4460d9f6b.png)

If an error occurs during the execution of the request, information about it will be added in "REST-Service response" annotation and the corresponding status will be set for the span:

![](./attachments/2019-09-03%2013.04.05%20localhost%2041e3dd6d495e.png)

## Servlet based

 [SSMSDT-28](https://documentation.kobil.com/jira/browse/SSMSDT-28) - Getting issue details... STATUS

### Overview

The current implementation is as follows: tracing at the ASMMessageHandler.java process(request, response) method as timed events (attributes).

![](./attachments/Screen%20Shot%202019-08-21%20at%2016.29.30.png)

### Traced logic

Annotations added for Cookie validation result, processing of the ASM command (unsupported, duplicate, supported)

[](https://documentation.kobil.com/jira/browse/SSMSDT-30) [SSMSDT-30](https://documentation.kobil.com/jira/browse/SSMSDT-30) - Getting issue details... STATUS

## Outgoing requests

 [SSMSDT-30](https://documentation.kobil.com/jira/browse/SSMSDT-30) - Getting issue details... STATUS

### ABS client

Tracing logic for outgoing requests is located in the kernel-logic module in the class AddressBookClient. Each outgoing request to the ABS server creates a child span with a name containing the target url. For example: "[https://scp1.tse02.dev.kobil.com/addressbook/users/kobil/testUser]".

Attributes that describe it are added to this span. If the value of a parameter is empty or null, then the corresponding attribute will be added with value "n\\a".

Attribute List:

*   method
*   server
*   path
*   nameSpace
*   header.<name>
*   query
*   messageBody - If messageBody cannot be parsed into a json object, then an error about this will be placed in the same attribute

Server response will be added as an annotation with the name "Address Book Client Response" and the following parameters:

*   responseCode
*   responseMessage

If any exception throws during the execution of the request, the status of the span will become INTERNAL and an annotation will be added with the corresponding error.

Also, when executing any request, tracing propagation information will be added to the header to further continue the span on the server.

Example of executing ABS outgoing request:

![](./attachments/2019-09-04%2011.07.55%20localhost%202c75686ff42b.png)

### Ssms Riak Client

Tracing logic for outgoing requests is located in the class SsmsRiakClient. Each outgoing request to the Riak server creates a child span named "Riak Client:" <action> "for" <bucketName> "". For example: "Riak Client: "PUT" for "users"".

Attributes that describe it are added to this span. If the value of any parameter is empty or null, then the corresponding attribute will be added with value "n\\a".

Attribute List:

*   method
*   tenantId
*   bucketName
*   key
*   innerMapKey
*   data - If data cannot be parsed into a json object, then an error about this will be placed in the same attribute

If any error is received during the execution of the request, then the status of the span will become a corresponding error and an annotation with a detailed message will be added.

Riak outgoing request execution example:

![](./attachments/2019-09-04%2011.11.54%20localhost%20d016273d4d15.png)

### PushNotification requests

Tracing logic for outgoing requests for PushNotification is located in the library lib-ssms-pushnotification in classes SsmsPushNotification and AndroidPushNotificationSender.

Each outgoing request to the Android or IOS server creates a child span called "PushNotification processing".

Attributes that describe it are added to this span. If the value of some parameter is null, then the corresponding attribute will not be added.

For android and ios devices, the list of attributes is slightly different.

The general list of attributes (the same for both servers):

*   serverHostName
*   serverPort
*   proxyHostName
*   proxyPort
*   message
*   sound
*   badge
*   payload - it is json value. If data cannot be parsed into a json object, then an error about this will be placed in the same attribute.
*   device.deviceId
*   device.sendStatus
*   device.userLoginId
*   device.tokenId
*   device.sendStatusDetails
*   device.pnServerError
*   device.individualPayload - it is json value. If data cannot be parsed into a json object, then an error about this will be placed in the same attribute.
*   system - for android devices is "Android", for ios devices is "IOS"

List of additional attributes for ios devices:

*   keyManagerFactory.algorithm

List of additional attributes for android devices:

*   timeToLive
*   highPriority
*   androidApiKey

The result of the execution request will be placed in the annotation named "PushNotification response" with the attributes:

*   sendState
*   errorDetails

If any error is received during the execution of the request, the status of the span will be set to INTERNAL.

## Incoming SOAP requetst (SOAP WS)

[](https://documentation.kobil.com/jira/browse/SSMSDT-31) [SSMSDT-31](https://documentation.kobil.com/jira/browse/SSMSDT-31) - Getting issue details... STATUS

Currently TraceWsHandler.java class has been implemented to trace all SOAP incoming requests and outgoing responses. This class implements SOAPHandler<SOAPMessageContext> Interface and overrides its method named handleMessage(..) and handleFault().

handleMessage(..) method has been called for all SOAP incoming requests and outgoing response. This method has SOAPMessageContext as an input, with this, it traces all necessary information about SOAP Requests like SOAP service name, namespace, URL, SOAP method/operation name, method input parameters, etc.

handleFault() has been invoked, whenever there is a fault/exception in executing SOAP method. This method has SOAPMessageContext as an input, with this, it traces all necessary information about SOAP error like errorCode and errorMessage, etc.

Currently Tracing has been supported for management and services SOAP in Kernel, SVM, ASM modules. 

**How-to:**

If you want to introduce tracing in some other module or new SOAP service class, you just need to provide following annotation at your Soap service class, like this:

```
@HandlerChain(file = "handler-chain.xml")
public class AsmServicesWs {
..
}
```

For new SOAP method tracing, you don't need to do any thing, if the corresponsing SOAP class is already annotated with @HandleChain.

## JGroups communication

[](https://documentation.kobil.com/jira/browse/SSMSDT-32) [SSMSDT-32](https://documentation.kobil.com/jira/browse/SSMSDT-32) - Getting issue details... STATUS

### Overview

Distributed tracing of Jgroups communication is based on *RpcDispatcher* (according to task description). The current implementation is as follows: in order to avoid a significant

changes in the existing *Communicator* logic, tracing of outgoing jgroups messages is carried out in a separate handler class. We not use interceptor for this purpose because most

of Communicator methods have generic - typed signatures and this not supported by EJB interceptors. *RpcDispatcher* calls moved from *Communicator* into tracing handler class.

Instantiating of a handler is carried out at the time of initialization of the *Communicator*. For tracing of incoming Jgroups messages we use Interceptor on level of ServerLogic class

RPC method. Benefits of this approach are:

*   avoid not relevant *Communicator or ServerLogic* changes (creating attributes, spans)
*   the ability to quickly change the logic of Jgroups calls distributed tracing

### Tracing **type**

Current implementation suppose scoped span - based tracing.  There are two spans. Span of incoming Jgroup message is nested into outgoing message span. This approach looks

user - friendly and shows which SSMS node sent message and which nodes receive it.

### Used spans

*   "Jgroups outgoing message"
    
*   "Jgroups incoming message"

### Used annotations

| **Name** | Span | Description |
| --- | --- | --- |
| Jgroups message was sent | Jgroups outgoing message | shows that remote method call was sent without exceptions |
| Jgroups message received | Jgroups incoming message | shows that remote method was called |
| Jgroups call result : | Jgroups outgoing message / Jgroups incoming message | returns "success"  or error details from catched exception |

  

![](./attachments/Screen%20Shot%202019-08-21%20at%2016.02.39.png)

### Tracing attributes details

For now the following attributes are passed:

| Name | Description | Possible values |
| --- | --- | --- |
| Invoked method name | remote method name | "n/a" (void method), name of remote method |
| Invoked method parameters | List of classes of input parameters | comma-separated list of classes names |
| Response  mode | RPC response mode, present in attributes of outgoing Jgroups call span. | GET\_ALL, GET\_FIRST, GET\_NONE |
| Call type | type of Jgroups request, present in attributes of outgoing Jgroups call span. | UNICAST, MULTICAST / WithMe, MULTICAST / WithoutMe,  |
| Number of receivers / receiving method | Only for multicast requests, shows number of receivers and receivint mode,<br><br>present in attributes of outgoing Jgroups call span. | <number> / Any,<br><br><number> / All |
| Node type of receiver | receiver's node type, present in attributes of outgoing Jgroups call span. | \[SVC\], \[MGT\] |
| Module info | module name |     |
| Receiver | Only for unicast requests, present in attributes of outgoing Jgroups call span. | <receiver> |
| <node\_name> | Shows if Jgroups call was received, present in attributes of outgoing Jgroups call span. | Received, Not received |
| Rpc scope | Ssms RPC scope, present in attributes of incoming Jgroups call span. | MGT, SVC, LOGIC |

  

![](./attachments/Screen%20Shot%202019-08-21%20at%2016.05.19.png)

## Background tasks

[](https://documentation.kobil.com/jira/browse/SSMSDT-33) [SSMSDT-33](https://documentation.kobil.com/jira/browse/SSMSDT-33) - Getting issue details... STATUS

Currently, In SsmsTask.java was implemented method to start the main trace(getAndStartMainTraceScopedSpan).  The Span contains information about Task Name, Group Name, Context Node type, Role, Common Name and Information about the execution of the traced task. The root span is shown the task name(groupName  + COLON + name).   A Spans are created for each task executions which was inherited from SsmsTask. The same if a task is created tasks is started once, but execute their logic in a loop.    

Currently, Tracing has been supported for tasks in Kernel, SVM, ASM modules. 

Here is an example of a traced Background task about Asm Reporting Storage Task. 

![Background task tracing sample](./attachments/image2019-8-23_11-5-31.png)

## GUI interaction

[](https://documentation.kobil.com/jira/browse/SSMSDT-34) [SSMSDT-34](https://documentation.kobil.com/jira/browse/SSMSDT-34) - Getting issue details... STATUS

Currently, ActionRequestPhaseListener.java class has been implemented to trace all requests coming from a client. javax.faces.event.PhaseListener was registred to trace all requests.  A span is created in beforePhase and closed in afterPhase method to demonstrate execution time. All POST, GET and PUT method from Ajax request are traced. 

Here is an example of traced UI action from Manage Policy Dialog. 

![GUI tracing sample](./attachments/image2019-8-23_10-46-19.png)

# Database access

[](https://documentation.kobil.com/jira/browse/SSMSDT-25) [SSMSDT-35](https://documentation.kobil.com/jira/browse/SSMSDT-35) - Getting issue details... STATUS

## Overview

There was added the base KernelBaseEntity class for all Hibernate entities. Additionally, there were implemented entities’ events trace timing for committing to database like these once:

@PrePersist

@PostPersist,

@PreUpdate

@PostUpdate

@PreRemove

@PostRemove

## Tracing type

The current implementation contains several spans/operations.

## Used spans

*   DB access tracing handler - Persist
    
*   DB access tracing handler - Update
    
*   DB access tracing handler - Remove

## Used annotations

|     |     |     |
| --- | --- | --- |
| #   | Span Name | Description |
|  1  |  DB access tracing handler - Persist | This type of trace event executes for each "Insert" operation into the database. |
| 2   |  DB access tracing handler - Update | This type of trace event executes for each "Update" operation into the database. |
| 3   |  DB access tracing handler - Remove | This type of trace event executes for each "Remove" operation into the database. |

## Storing entity related data into the span

For tracing entity related data it is used Entity.toString().

*   all entity in kernel, svm & asm should implement toString() method
*   toString() method implementation should not return string with some sensitive data like password, pin, etc.
*   toString() method should not return string with very big data in KBs or so (limitation for this is implemented in KernelBaseEntity class)

![DB access tracing sample](./attachments/image2019-8-23_11-31-36.png)

![DB access tracing sample](./attachments/image2019-8-23_11-32-29.png)

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# Basic Trace Configuration

 [SSMSDT-25](https://documentation.kobil.com/jira/browse/SSMSDT-25) - Getting issue details... STATUS

As a part of this story, it is possible to configure Trace Exporter and Sampler via SSMS GUI → Administration → Advanced Settings.

![](./attachments/image2019-8-21_12-27-18.png)

Currently SSMS supports:

Exporters : Jaeger, Zipkin & Opencensus service

Sampling: Never, Always & Probabilistic. See this for more info : [https://opencensus.io/tracing/sampling/](https://opencensus.io/tracing/sampling/)

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# AST flows

 [SSMSDT-24](https://documentation.kobil.com/jira/browse/SSMSDT-24) - Getting issue details... STATUS

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)  

# Augmented SSMS logs

 [SSMSDT-36](https://documentation.kobil.com/jira/browse/SSMSDT-36) - Getting issue details... STATUS

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# Tracing log appender

 [SSMSDT-5](https://documentation.kobil.com/jira/browse/SSMSDT-5) - Getting issue details... STATUS

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# ASM reporting

 [SSMSDT-6](https://documentation.kobil.com/jira/browse/SSMSDT-6) - Getting issue details... STATUS

SSMS provides relevant information for operating the system and supporting helpdesk via ASM-reporting. This information is exported as Time Events. For this was implemented ASMReportingTraceHandler.java

The system administrator able to configure the possibility to enable/disable asm reporting tracing, whether reporting information is exported or not, as it contains privacy-related information.

In AsmSettings.java was added new param. 

@Kgui(help = "If set, reporting information will be put to the trace. Default: unchecked")  
boolean asmReportingTracing = false;

As a part of this story, it is possible to configure Asm Reporting Tracing SSMS GUI → App Security Management → Advanced Settings.

![](./attachments/image2019-8-23_18-50-9.png)

In AsmReporting was overridden postPersist method to create Annotation.

# ASM reporting with Multitenancy

In Multitenant SSMS, each tenant can decide to trace reporting entries in distributed tracing or not. Now there is a new settings with name "Trace Reporting" in ASM → Advanced Setting for each tenant.   

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# Kernel Auditing

 [SSMSDT-7](https://documentation.kobil.com/jira/browse/SSMSDT-7) - Getting issue details... STATUS

By requirements, KernelMgtAuditingLogic.java is a generic log for any actions that are conducted by SSMS operators. Such information is exported as Time Events. KernelMgtAuditingTraceHandler.java is created as attributes for time events.  

The following fields were added to trace as trace events: "Audit Operator Name",  "Audit Details",  "Audit Module ID",  "Audit Action",  "Audit Subject ID",  "Audit Subject" ,"Audit Date",  "Ip Address",  "Audit Operator Role ID";

Here is an example of a traced Kernel Auditing event: 

![Kernel auditing tracing sample](./attachments/image2019-8-23_14-19-54.png)

  

# Kernel Auditing with Multitenancy

In Multitenant SSMS, each tenant can decide to trace audit entries to distributed trace or not. Now there is a new settings with name "Trace Auditing" in Administration → Advanced Setting for each tenant.

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# Performance impact

 [SSMSDT-11](https://documentation.kobil.com/jira/browse/SSMSDT-11) - Getting issue details... STATUS

## Reference Test LP1

### SNAPSHOT-release from feature branch

Session: SSMSDT\_Feature\_Snapshot-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/14.10.2019/12.16.07` on KMT
*   Reports (full, main part): [TracingSnapshot_Ref100.pdf](./attachments/TracingSnapshot_Ref100.pdf)
    [TracingSnapshot_LP1_mainPart.pdf](./attachments/TracingSnapshot_LP1_mainPart.pdf)
    [](https://documentation.kobil.com/confluence/pages/resumedraft.action?draftId=25765582&draftShareId=a8071eec-c833-4e64-b5a7-4793d4ef1975&)

### SNAPSHOT-release from trunk

Session: SSMSDT\_Trunk\_Snapshot-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/17.10.2019/11.21.21` on KMT
*   Reports (full, main part, api breakdown): [SSMSDT_Trunk_Snapshot_Ref100.pdf](./attachments/SSMSDT_Trunk_Snapshot_Ref100.pdf)
    [SSMSDT_Trunk_Snapshot_Ref100_mainPart.pdf](./attachments/SSMSDT_Trunk_Snapshot_Ref100_mainPart.pdf)
    [SSMSDT_Trunk_Snapshot_Ref100_ApiBreakdown.pdf](./attachments/SSMSDT_Trunk_Snapshot_Ref100_ApiBreakdown.pdf)
    

  

Session: SSMSDT\_Trunk\_Snapshot\_50Astdelay-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/17.10.2019/12.24.40` on KMT
*   Reports (full, main part, api breakdown of main part): [SSMSDT_Trunk_Snapshot_50Astdleay-Ref100.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay-Ref100.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay-Ref100_mainPart.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay-Ref100_mainPart.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay-Ref100_ApiBreakdown.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay-Ref100_ApiBreakdown.pdf)
    

  

Session: SSMSDT\_Trunk\_Snapshot\_50Astdelay\_NoOcForJGroups-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/23.10.2019/11.28.01` on KMT
*   Reports (full, main part, api breakdown of main part): [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100_mainPart.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100_mainPart.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100_mainPart_ApiBreakdown.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups-Ref100_mainPart_ApiBreakdown.pdf)
    

  

Session: SSMSDT\_Trunk\_Snapshot\_50Astdelay\_NoOcForJGroups\_WithOcBackend-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/23.10.2019/15.07.28` on KMT
*   Reports (full, main part, api breakdown of main part): [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100_mainPart.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100_mainPart.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100_mainPart_ApiBreakdown.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100_mainPart_ApiBreakdown.pdf)
    [SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100.pdf](./attachments/SSMSDT_Trunk_Snapshot_50Astdleay_NoOcForJGroups_WithOcBackend-Ref100.pdf)
    

  

Reference Session: SSMS-2.8.8-Ref100

*   Logs under `/home/marian.hornschuch/to_NAS/logs/env.3/16.10.2019/16.21.49` on KMT

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# Integration of tracing into dynatrace

 [SSMSDT-15](https://documentation.kobil.com/jira/browse/SSMSDT-15) - Getting issue details... STATUS

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)

# List of searchable service names, span names, and attributes (aka tags)

## Service names

This denotes the service where traces were created and from where the data was received. SSMS follows the following naming pattern:

`SSMS_<nodeId>_<nodeType>`, e.g. "SSMS\_node1\_SVC"

## Span names

This is the name given during span creation. It is advised to use descriptive names denoting the underlying API or use case (technical or business wise).

Examples: "AppStartupV2", "/ssms-services/asm/rest/device", "Jgroups outgoing message", "ABS sync: enqueueRemoveUserSyncTask".

## Attribute names

There are two types of attributes which are both searchable (depends on the backed):

1.  Span attributes
2.  Annotation attributes

Searchable attribute names should follow the pattern `ssms[.<module>][.<intermediate layer(s) to describe the use case>].<descriptive name>`

1.  List of major span attributes
    *   OpenCensus internals
        *   http.status\_code
        *   status.code
    *   General (including KERNEL)
        *   ssms.userId
        *   ssms.ksUid
        *   ssms.backgroundTask.taskName
        *   ssms.backgroundTask.groupName
    *   ASM related
        
        *   ssms.asm.deviceId
            
        *   ssms.asm.certSerialNumber
            
        *   ssms.asm.sessionId
            
        *   ssms.asm.action
            
        *   ssms.asm.errorCode
            
        *   ssms.asm.subSystem
            
        *   ssms.asm.commandSent
            
2.  List of major annotation attributes
    *   OpenCensus internals
        *   message (a description of the event, e.g. "ASM report entry buffered")
    *   General (including KERNEL)
        *   ssms.soap.operation
        *   ssms.soap.service
        *   ssms.soap.input.param.certHandle
        *   Auditing
            *   ssms.auditing.action
            *   ssms.auditing.details
            *   ssms.auditing.ipAddress
            *   ssms.auditing.logDate
            *   ssms.auditing.moduleId
            *   ssms.auditing.operatorName
            *   ssms.auditing.operatorRoleId
            *   ssms.auditing.subject
            *   ssms.auditing.subjecdtId
        *   ABS sync
            *   ssms.syncService.input.tenantId
            *   ssms.syncService.input.userId
            *   ssms.syncService.input.userLoginId
    *   ASM related
        *   Reporting
            *   ssms.asm.reporting.action
            *   ssms.asm.reporting.certSerialNumber
            *   ssms.asm.reporting.details
            *   ssms.asm.reporting.deviceId
            *   ssms.asm.reporting.errorCode
            *   ssms.asm.reporting.logDate
            *   ssms.asm.reporting.operatorSubjectDN
            *   ssms.asm.reporting.status
            *   ssms.asm.reporting.subSystem
            *   ssms.asm.reporting.userId

## SDK specific data

From Janina Mahler's mail of Dec 18th:

> Die Span Names entsprechen den Namen der aufgerufenen Methode (z. B. onActivationBegin**)**
> 
> Der Service Name entspricht jetzt den bei uns üblichen Modulnamen, die wir auch in den Logs verwenden (z. B. MiMoSe oder VirtualDevice, etc.). Das ist vor allem wichtig, weil wir in mPower außerhalb von AST viele weitere Komponenten haben.
> 
> Attribute verwenden wir aktuell nicht viele:
> 
> *   ast.commandReceived ist das Kommando, das uns der SSMS schickt (z. B. AppBinding)
> *   ast.commandSent ist das Kommando, das wir an den SSMS geschickt haben (z. B. AppBinding)
> *   ast.deviceId
> *   ast.informationKey gibt den PropertyKey als int an
> 
>   
> 
> OpenCensus für C++ unterstützt allgemein nur zwei Backends. Das sind Zipkin und Stackdriver. Stackdriver arbeitet allerdings mit grpc für den Export, das wir gar nicht in unseren Komponenten haben.

[Back to top](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25765581)