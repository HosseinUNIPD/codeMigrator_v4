# Considerations on the role of  ABS-Sync

 ABS-Sync is currently laid out as a stateless component that prolongs the ABS-Sync API (only ecoId is added). As a result the API towards LDAPc is pretty similar to that of ABS. The current structure leads to several issues:

*   The current API allows for easily overwriting objects. While this helps with idempotency (i.e. I can easily re-play a call, as I would just overwrite with the same state, if the first call already succeeded), but it does not solve concurrent access. One example would be two different Connectors that are creating the same list (in terms of the listId) but with different attributes: This can lead to inconsistencies (e.g. the type of defined affiliations does not comply to the type of the list). Of course, noncomplying affiliations could (and should) be deleted in ABS, when this happens. But then list state could start to swing between two representations depending on which Connector updated last. 
*   The current API cannot distinguish between "deleted and created anew" and "renamed" (in terms of the actions that are modeled). More precisely: For a list you could implement a "rename" by patching the list's display name, but current implementation set listId and display name of the list to the same value. For users there is no means to express "rename". 
*   As simply "prolonging" the API of ABS, it puts some more weight to the "eventual" and does not help with "consistency".  And as such it does not support re-synchronization / repairing inconsistencies at all. 
*   Sequences of creating a user, then define static attributes and then define affiliations of the user may fail, if ABS fail-over happens, because the fall-back node might not yet be consistent with respect to the data that was sent to the failing node. To minimize effects here, ABS is not addressed as a balanced, but as a master / hot-standby system. This effect can only happen in the concrete failure case and only for those users that are to be created at this point in time.

Generally, there should be a component that guarantees consistency of the respective objects. So all dependent components always have consistent information (in the chosen consistency model) but maybe not yet in the most recent version (=eventual consistency). All changes to these objects *must * *be * done via this component (it can, of course, be a clustered, sharded and partitioned component). Components that are * the source* of changes to these objects should be connected as directly as possible: This reduces the average delay of changes (targeting the quality of "eventual") and also the response times to the source component (currently ABS-sync sends ACK to LDAPc *after * it received ACK from ABS). 

There is several options: 

*   LDAPc could directly access ABS which would then take the role of maintaining (and modelling) consistency. 
    *   Consequently, SSMS would listen to the event stream produced by ABS to update the own user database. 
    *   To avoid circular updates and inconsistencies, SSMS must then treat these data as read-only. I.e. if it allows for changing users, it would trigger deletion via ABS and the SSMS's own data-model would be updated, when the respective events from ABS are consumed. 
    *   To avoid that ABS must always be there in all SSMS installations (→ Digitanium), it could be tried to apply above model only to users (objects) that are created via ABS. But this would lead to having multiple name-spaces (i.e. that of users that live inside SSMS only and that of users that are manged by ABS), because SSMS *must * accept a user, if receives respective event from ABS, independently of whether such a user has already been created inside SSMS or not (otherwise system would become inconsistent). 
    *   SSMS would act as a source component for changes to AST-devices and certificates. 
    *   ABS should then also support the usage of an idempotency ID to distinguish concurrent PUTs from re-plays. 
*   ABS-Sync would take the role of the component that maintains consistency of such objects:
    *   ABS would then store "read-only" copies of these objects (→ CQRS)
    *   SSMS would then store "read-only" copies of these objects (→ CQRS)
    *   ABS-sync would require an own storage (event store)
    *   ABS-sync would then care for idempotency ID. 

## SSMS ABS Sync because of authentication scheme

  

The decision seems to evolve into SSMS ABS Sync not being involved in guaranteeing consistency of data communicated between connectors and ABS. So the remaining arguments for SSMS providing ABS Sync interface (as a proxy) is to tap on changes that are also relevant for the SSMS itself. These are the creation and deletion of users. All other API calls are simply proxied to the ABS with the only benefit to the connectors being that the authentication scheme is different to the one provided by ABS itself. 

  

ABS Sync shall be removed from SSMS for the following reasons: 

*   It puts additional and superfluous traffic to the SSMS itself (Lists, affiliations, contact pictures, ...; All POST requests, all GET requests). 
*   It is too expensive compared to the gain to implement and maintain all those additional functions in SSMS. 
*   It has no meaning in SSMS deployments without mPower / ABS

The suggested architecture would that of providing an API gateway (e.g. based on spring-cloud-gateways) that allows for 

*   Selecting the authentication style (basic auth, OpenID connect, SAML, ...) 
*   Mediates communication to the (micro) services involved in the backend; this can explicitly also include any SOAP API functions provided by SSMS. 

As an additional benefit, changes to the deployment (like dividing SSMS into micro services, re-arranging existing services and responsibilities can be done without affecting connector integration. 

![](./attachments/image2019-4-1_12-18-0.png)