# Extending SSMS API for extended "Forgot PIN" process

|     |     |
| --- | --- |
| Target release | [ASM 2.1.10](https://kred01.kobil.com/versions/2808) |
| Epic | [Redmine #64068](https://kred01.kobil.com/issues/64068) |
| Document status | **DONE** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [Erik Dahmen](https://documentation.kobil.com/confluence/display/~erik.dahmen) [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Developers |     |
| QA  |     |

## Goals

*   SSMS shall be able to trigger a process in the Business Logic Execution Engine
*   See also [#64068](https://kred01.kobil.com/issues/64068) for the overall context and work tickets

## Background and strategic fit

Processes may be disrupted into parts, because of external events. One such process is the extended "Forgot PIN" process of Migros Bank. In the first stage of this process, an activation code is created. Depending on security consideration, the activation code is sent via letter or other means, disrupting the overall process. When the user obtains the activation code, she can start the second stage of the process (technically, the first two stages are handled by the same process in the Business Logic Execution Engine). The first two stages are done based on an anonymous user in SSMS. When the user completes AST-reactivation, she should be offered to reset the PIN on all (other) devices in the same way. (Please note that this mechanism cannot be applied to hardware mAST evices, so "all devices" in this respect means all virtual mAST devices.) This is done in the third stage of the process (this is technically a different process in the Business Logic Execution Engine).  Given the user's consent, the newly defined PIN shall be copied to all other devices of the user in this third stage. The *event* that actually triggers the third stage (the new process) needs to come from the SSMS.

SSMS shall be able to trigger processes in the Business Logic Execution Engine based on events, i.e. based on stage changes of the objects (like activation codes, users or devices) that SSMS maintains. This capability will initially be planned based on the concrete example given above. Wherever suitable, the flow should be generalized. In the concrete example, the stage change would be the activation of an mAST device with an activation code that was defined in the first stage of the "Forgot PIN" process. 

## Assumptions

*   An external component (in this case the process in stage 1) will provision additional meta data that can be associated with the object of interest (in this case the activation code). 
*   The SOAP interface can be extended to provide the meta data, when defining the activation code. If free of Migros Bank related logic, this can be done in ASM Management SOAP interface, otherwise in FCM Management SOAP interface. 

## Requirements

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   | Activation Code Meta Data | As a *process integrator*, I want to provide additional meta data, when defining an activation code. | *Must Have* | *   More concretely, the business logic shall be able to define additional meta data, when defining an activation code in the course of a process.<br>*   Required meta data consists of<br>    *   The device ID, which a new PIN is set for in the first place.<br>    *   The userLoginId of the user, for whom the process is conducted.<br>    *   A process ID which either references a concrete process of a certain type (process was created beforehand) or which references the process type to be newly instantiated.<br>    *   The language in which the process flow shall be localized (if the process was not created beforehand).<br>    *   [Erik Dahmen](https://documentation.kobil.com/confluence/display/~erik.dahmen) others? |
| 2   | Legacy Activation Code Meta Data | As a *process integrator*, I want to annotate additional meta data to an existing activation code | *Must Have* | *   This allows for setting the same data as described in the previous requirement later in the process, where the activation code already exists. |
| 3   | Only Re-activation Code | As a *process integrator*, I want to restrict an activation code to be used with re-activations only | *Should Have* | When defining an activation code, I can also mark the activation code so that it is only usable for AppReactivation or Reactivation. |
| 4   | Activation Code binding | As a *process integrator*, I want to restrict an activation code to be used for a specific deviceId only | *Should Have* | When defining an activation code, I can also put a device Id. The activation code is only verified successfully, if the to be re-activated device has the specified activation code. Please note that this always implies re-activations. |
| 5   | Activation Event | As a *process integrator*, I want to receive events containing defined meta data. | *Must Have*  | Generally, SSMS shall allow for providing additional (json or xml formatted) meta data, when firing the event. For activation codes, this process is already clear end-to-end, for other events it is not clear yet, when and how meta data is defined.<br><br>An APP\_REACTIVATION event currently comes with the following data:<br><br>*   DEVICE\_ACTIVATION (EventType)<br>*   current timestamp<br>*   deviceId<br>*   userId<br>*   the activation code (eventInformation)<br><br>It needs to be clarified, if we have to introduce the EventType DEVICE\_REACTIVATION instead (API breaking).<br><br>It needs to be clarified, if the activation code already suffices. Alternatively, we can put an XML or json in the eventInformation field that contains the activation code plus arbitrary additional data, or we can add another field which contains additional information as json. |
| 6   | Poll events filtered on type | As a *process integrator*, I want to filter the events provided by pollAllDeviceEvents based on their type | *Must Have* | SSMS currently provides device events via global poll function. This function shall be extended to provide a filter. It needs to be decided, how events, that do not match the filter criteria, are handled: Currently, global poll delivers all new device events and discards them from internal storage. |
| 7   | Poll events filtered on meta data exists | As a *process integrator*, I want to filter the events provided by pollAllDeviceEvents based on whether meta data was defined or not | *Must Have* | As a *process integrator*, I want to filter the events provided by pollAllDeviceEvents based on whether meta data was defined or not |
| 8   | Poll events filtered on meta data selector | As a *process integrator*, I want to filter the events based on a selector that operates on the additional payload | *Should Have* | In addition to an event type selector, another selector can be provided during global poll that filters on the outcome of applying the selector to the event's additional data (existence plus content).<br><br>Technically, this could be done by providing an xpath or jpath selector that operates on the (xml or json) encoded additional data and evaluates to true. |
| 9   | Re-activation event | As a *process integrator*, I want to distinguish between activation and re-activation events | *Must Have* | SSMS emits an event of type activation in both cases, the initial AppBinding or Activate, as well as the AppReactivate or Reactivate. This shall be changed so that activation event type is provided in the first and re-activate event type in the latter case |
| 10  | Event Callback | As a *process integrator*, I want to be actively notified, when an event meets the provided selectors | *Could Have* | In contrast to using poll all device events, callbacks could be triggered instead (as done in QR code login micro service). |

## User interaction and design (v 1.09\_MT) from [#64068](https://kred01.kobil.com/issues/64068)

*   1st technical process, split into two processes from the customer's perspective. First is to trigger activation code creation, which may be sent by letter. 

![](./attachments/image2019-1-15_10-27-46.png)

*   Second half of 1st technical process, which is continuing the first stage when the user receives the activation code.

![](./attachments/image2019-1-15_10-28-42.png)

*   2nd technical process, which is the third process from the customer's perspective. It is started by the event that the customer successfully consumed the activation code (provided in 2nd step) to re-activate the AST-device in question.

![](./attachments/image2019-1-15_10-29-6.png)

The new functionality would kick in at two places mainly: 

*   In second stage of first process, "Install SSMS callbacks":   
    → Process would annotate meta-data to the activation code that defines, which process needs to be started later on, when the activation code was used. Optionally, the activation code is bound to the device in question and to the "re-activation" process (for a new activation, you wouldn't have a device Id anyway). 
*   In the last process, SSMS would trigger a process at the Business Logic Execution Engine with "Init Message" step  
    → This would be done by emitting an event, which the Engine would listen to using global poll. To make this more efficient, business logic should be able to filter for events, it likes to see.   
    → That means the event needs to carry the meta data annotated in the previous stage.  
    → It is not yet decided by Business Logic Execution Engine developers, whether the process would already be *started* in the "Install SSMS callbacks" step and *resumed* in the "Init Message" step, or "Init Message" step actually starts a new process. From SSMS perspective, the only difference is, which meta data needs to be provided with the Init Message. I.e. either an existing process is referenced or the process 

  

## Additional implications for planned FCM interface:

*   activationCodeExists can be extended to verify that the activation code was created by Forgot PIN process by means of the meta data attached. Best way here would be that the caller delivers required jpath selector that is then executed on the meta data.
*   createACLetter *could* also set the meta data now:
    *   Either meta data is set within the call or the process logic sets it with a separate SOAP call to ASM Services WS
    *   In the latter case, the createACLetter must return the ID of the activation code (which actually is the activation code itself.
    *   create includes same check as activationCodeExists with the same recommendation on how to achieve best. 
*   validateActivationCode *could * now also verify that the AC was created for this process. If this behavior shall be implemented as an option, best way would be to go for jpath selector (could have requirement). 
*   setPassword is not required anymore, as the process does not know the password to set. 

  

## Implications for ASM Services WS:

*   Changed create / set activation code (all functions that lead to a new activation code which are not deprecated): Optional field to set meta data (a string from SSMS perspective, formatted as a json)
*   Changed create / set activation code (all functions that lead to a new activation code which are not deprecated): optional field to bind AC to a re-activation of a provided deviceId. (See also third question below.)
*   DB migration for activation code (most likely) required, so that additional meta data can be stored. 
*   DB migration for activation code (most likely) required, so that it can be bound to a device ID / an re-activation process. 
*   DeviceEvent gets an additional field to transport meta-data to the caller of SSMS SOAP interface. The field is filled in respective command handler(s) after AC was successfully verified and before event is fired. Meta data is provided for re-activation *and * activation events. 
*   New poll-method to poll events with filter. 
*   Create new SOAP function to copy password from one virtual device to a list of (other) virtual devices. There should be a "short cut" for "all other" virtual devices. 
*   It needs to be defined, whether or not deviceId binding, re-activation binding and meta data is accessible from UI (read and / or write access). 

## Questions

Below is a list of questions to be addressed as a result of this requirements document:

| Question | Outcome |
| --- | --- |
| How shall we handle events that do not meet the selectors when using global poll? Shall they be discarded or kept? | They shall be kept until their natural timeout occurs. |
| How much API compatibility shall we achieve, when providing the API? | They API shall be kept compatible; existing API functions will either be extended with optional parameters, or a new function will be added. |
| Shall we allow to constraint an AC to be only used with re-activate but potentially for all the user's devices? | No, this is not required at the moment. |
| ## Here is the feedback from Migros Bank call with Peter Widmer on 19.10.2018 about our proposal: |     |
| Can we put "getCredits" / "createACLetter" / "decrementCredits" in one atomic call? In SCPv1, there are some cases where letters are sent but credits are not decreased. Would affect both activation and forgot Password | This is not related to the product requirements specification at hand. However, this seems to be a feature request for FCM (in ASM / core, I would generally reject any functions that are so complex and involve components / information that is specific for one customer. |
| validateAC should handle wrong ACs correctly, e.g. decrease "wrong AC retry counter" like SSMS does for activation/reactivation | This would be something to be done in FCM. However, validation of AC serves a different goal here than in AST activation process. If there should be some protection on how often you can repeat a certain step in a business process, I'd model it in the business process engine. |
| Does FCM function "createACLetter" really know about "Inland/Ausland"? Might need some clarification with MB before implementing | Should be clarified already. |
| Does FCM know the detailed calculation rule for "activationCodeExists"-result: "IN\_TRANSIT" vs. "TRUE". Might need some clarification with MB before implementing | Should be clarified already. |

## Not Doing

*   We are not providing any changes to the SSMS core modules that would not be meaningful in DIGITANIUM product line. To be more precise here, changes to Activation Codes, their storage or the device event interface must also be usable in DIGITANIUM.