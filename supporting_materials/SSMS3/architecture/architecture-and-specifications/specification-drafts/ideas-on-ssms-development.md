# Ideas on SSMS development

# Requirements

*   Scale to 100k login / minute → Vakif, IBB?
*   Fail-over for AST sessions
*   Update without discontinuing service (rolling update)
*   Upgrade without discontinuing service (rolling update)

  

Mark the following things:

*   Quick-wins
    *   (could be done now, even in SSMS-2)
    *   (could be done now, but only in SSMS-3)
*   Long-term changes
    *   Requires significant rework / re-structuing (e.g. microservices approach, new 3rd-party components like kafka, larger database changes that take significant time)

# Criteria for minor version changes / quick wins

*   Weak: Does not require database migrations that take significant time (Reporting, KernelAuditing, (Kernel)User, AsmDevice, AsmVirtualDevice, SvmUsercertificate)  
    Technically, we are allowed to do such changes in minor version updates, but larger customers would probably not go for such updates unless we can do zero-downtime updates.  
    ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Reporting and KernelAuditing: We could start SSMS with empty tables and migrated old data, while SSMS is running again (this mechanism had been implemented in SSMS-partitioning)
*   Does not require API break

# Observations

*   SSMS with 16 cores show ~60% utilization when having 6k login/min → Adding 8 cores leads to better results (and show ~40 % CPU utilization)
    *   See "blocking" part
*   SSMS is very much bound to DB performance
    *   log file sync contention → We have high commits / second
        *   updates to device
        *   WaitingList
    *   We have a lot joins that include svm\_usercertificate just to relate the user to a device  
          
        
*   Handling of "little" entities (→ Reduce DB load)
    *   PoC and checks
    *   "Little" was introduced to have more control over "eager" fetches, yet making it possible to do improvements without much side effects (2017 Vakif changes, we were in a hurry)
        *   This is a dead-end ![_smile_](./attachments/_smile_.svg){:height="16px" width="16px"}
        *   Issues with cache management
        *   How to remove?
    *    [![]($iconUrl)
        
        MUL-1248](https://documentation.kobil.com/jira/browse/MUL-1248?src=confmacro) - ( ![]($statusIcon)
        
         ) : In some places, svm\_usercertificate needs to be fetched additionally, when AsmLittleDevice is used. This is done to check discarded state
        *   Could be addressed individually, but might also be resolvable in the course of restructurings like: Remove "little" in favor for better database design. Delete instead of marking discarded, ...
    *    [![]($iconUrl)
        
        MUL-710](https://documentation.kobil.com/jira/browse/MUL-710?src=confmacro) - ( ![]($statusIcon)
        
         ) : Query on AsmLittleDevice is fired a lot to check for temporarily locked. 2LC caching does not help here.
        *   Issue is how we store information about temporarily locked and that we have to check too often (3x in regular AST login)
    *    [![]($iconUrl)
        
        MUL-713](https://documentation.kobil.com/jira/browse/MUL-713?src=confmacro) - ( ![]($statusIcon)
        
         ) : Single Tenant Performance Test: multiple query to fetch asm user data  
          
        
*   Get rid of different entities for user.
    *   Go for ad-hoc joins and jpql in newer hibernate
    *   Abandon modules structure? (We have an entity type for user for each module to express module-related relation and are able to join  
          
        
*   WaitingList  
    *   Concurrent updates (especially when calling "cancelTransaction" a lot; we see that a lot of customers cancel all transactions of a user, before they start a transaction: There seems to be an issue with using API and keeping track of current state. 
    *   Single Tenant Performance Test: multiple query to fetch asm user data
    *   Could be removed from DB at all?
    *   WaitingList is also used for "generating" transaction "events". Instead of emitting an event that is generated, when a transaction result is ready, SSMS will generate an event for each finished transaction result that has not been fetched by the client.   
        This approach would anyway only work with "poll" approach to fetch events. 
    *   Check for partitioning the table (Oracle)
    *   ![_info_](./attachments/_info_.svg){:height="16px" width="16px"} Resources:
        *   [https://kred01.kobil.com/projects/ssms/wiki/Technical\_Documentation#Asm](https://kred01.kobil.com/projects/ssms/wiki/Technical_Documentation#Asm) (Word document written by Joachim)
        *   [https://kred01.kobil.com/issues/50536](https://kred01.kobil.com/issues/50536)  
              
            
    *   Ticket: Should we cache ASM\_WAITING\_LIST table in memory? How much memory would this require for Vakif scenario? What would happen, if there was not sufficient memory?  
          
        
*   Ticket: Implement pagination for bulk data access  [![]($iconUrl)
    
    MUL-1534](https://documentation.kobil.com/jira/browse/MUL-1534?src=confmacro) - ( ![]($statusIcon)
    
     )
    *   UI (re-check PoC results of Simon, show-stopper back then was at least that MS SQL did not support. )
    *   Management-SOAP  
          
        
*   Make TMS / DisplayMesssage handling asynchronous  
    *   When starting a TMS or a DisplayMessage on SOAP API with DeviceGoOnlineTimeout=0, implementation checks synchronously, whether the device is online or not. This should be done asynchronously and response should be provided as an event instead.   
        (requires events for DisplayMessage)
    *   Error-handling for DisplayMessage can generally be made asynchronously using events. 
    *   Sending of PushNotifications in the course of a TMS or a DisplayMessage should be done asynchronously via a queue. This could lead to better connection handling towards push server (i.e. sending multiple push messages in one go).  
        This would also reduce the number of threads, as currently one thread per push message is generated (split streams according to push server (APNS, FCM, HPK), have dedicated pools for sending with respect to connections in the pool)  
        → Could even be done as microservice.  
          
        
*   We use 3 AST commands for AST login. As there is no Hardware support anymore, we could reduce to 2 at least? We would also not have to measure time between AppStartup and DeviceHello anymore (anyway, as new SDKs come over SSL and hit the same node always)  
      
    
*   Remove session stickiness
    *   http sessions (AST) are linked to ASM sessions (map from sessionId to asmSession object, map from deviceId to asmSession, we have an otp-Map) 
    *   AsmSession object must be accessible during SOAP calls (probably via jgroups)
    *   Problematic calls:
        *   startTransaction → Check if device is online. If online and idle, you sent TMS data to respective node (jgroups), you fetch AsmSession from deviceId map and start sending TMS on contained AsyncContext
    *   Find out what we can do in current protocol, most likely we have to change protocol to come to a better implementation
    *   Would Tomcat session storage help us? 
    *   We will not be able to replicate AsnycContext (as it is bound to open TCP channel), but we might be able to replicate all other session-related information.   
        When a node died, SSMS would not be able to send TMS to devices that were idle. But devices could re-establish idle state with another SSMS node with next ClientIdle call.   
        We could even check, if the ingress (or router) is able to fail-over / reconnect an idle long-poll connection?
    *   Consider basing AST protocol over other protocols (websockets, http/2, mqtt, ...)  
          
        
*   Reconsider: Split ASM Device (had been done in a feature branch of SSMS2, but then merged to Partitioning. Feature branch is probably already deleted)
    *   ASM Device contains information that is only written during startup but never read 
    *   Online state of devices should be maintained in memory only
    *   Increase cache hit rate
    *   ![_info_](./attachments/_info_.svg){:height="16px" width="16px"} Removing "little" entities, as described above, means to have better control over that not more is loaded from DB than actually needed. Splitting ASM device table may help here.   
          
        
*   Remove usage of checked exceptions
    *   SSMS relies a lot on checked exceptions. Exception creation is quite costly (CPU and memory), as it requires to create a stack trace. 
    *   Checked Exception classes are introduced on a per-module basis. This leads to the problem that exceptions that are thrown at the API of one module needs to be encapsulated in exception of another, depending module.
    *   Exceptions are used a lot (especially in ASM module) to transport error information of functions which are not exceptional. In those cases, stack trace is not important at all. So it would be better to return error information as a result object rather than using exceptions.   
        (Ideas to change this could be Either\[A,B\] type in Scala or Failable class in SSMS)
    *   Some places in AST protocol handling: 
        *   TLV parses uses checked exceptions too much (e.g. if an optional TLV element is not there). Whether a entry is actually to be considered optional or not, is even not a concern of the TLV parser.
        *   AST protocol implementation uses checked exceptions too much (sometimes even to transport positive results)
        *   ASM module uses checked exceptions too much
    *   Checked exceptions are often used to encapsulate unchecked exceptions (especially in ASM). This comes with several problems:
        *   Caller(s) need to handle the exception, but most of the time are not able to deal with it (e.g. wrapped PersistenceExceptions). This leads to a lot of catch & rethrow or even catch & rethrow wrapped exceptions (especially at APIs of other modules). 
        *   Wrapping exceptions requires to create another stack trace + evaluating log files require to deal with another "caused by" block.   
              
            
*   New strategy for database migration to achieve zero-downtime SSMS upgrades
    *   Functionality might be reduced during update (read-only access?)
    *   Mechanisms of hibernate? (E.g. could we add a new column and have old nodes be happy with using the columns it knows, while new columns would be used by updated nodes)  
          
        
*   Reduce blocking IO:
    *   Threads are currently blocking on IO most of the time. If we can reduce such IO waits, we get more control over CPU utilization (i.e. threads would mainly be used for calculation then)
    *   Log4j2 supports this already. While log IO is not the most significant part, it's easy to solve. It would probably also help with running SSMS in debug mode. 
        *   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Side note: We may check, if we could control debug log output more fine-grained. I.e. enable debug only for certain packages of SSMS. This would require rework of "Additional Logger" feature. 
    *   JRoups supports async API based on futures. We need to check if that would lead to blocked threads. Some calls can be probably triggered early than the actual result would be needed. For calls that don't wait for result, this would probably help even more (you don't need to wait for future to complete).
        *   In non-OOB: One thread must handle all messages from same sender (to maintain order). We use the same thread to carry out the action (call to xxxRemoteLogic): Go for async jgroups API  [![]($iconUrl)
            
            MUL-1729](https://documentation.kobil.com/jira/browse/MUL-1729?src=confmacro) - ( ![]($statusIcon)
            
             )
        *   ![_info_](./attachments/_info_.svg){:height="16px" width="16px"} I did a small PoC and async can actually be implemented quite easily by subclassing `RpcDispatcher` and overwriting handle(...) methods.   
            (method handle(request, response) would call original handle(request) via an executor and send the result with `response.send` . Open issue is how to handle `Exception` s  that can be thrown by `handle(request)` . 
    *   We don't know of any async API for JPA / hibernate when it comes to database IO. Still we can think of putting parts of the IO to dedicated executors, if we can live with eventual consistency. This would also allow for batched updates / inserts and thus reduce commit rate. 
    *   jgroups is supporting to delegate message handling from RpcDispatcher to explicit message handlers. This way we may be able to get rid of using reflection two times (one for finding the "rpc" method in ServerLogic class, and one for finding the actual target method in the module's RemoteLogic class).  [![]($iconUrl)
        
        MUL-1729](https://documentation.kobil.com/jira/browse/MUL-1729?src=confmacro) - ( ![]($statusIcon)
        
         )
    *   Reconsider after changing to async API usage: Do a PoC regarding jgroups is supporting to delegate marshalling / unmarshalling to separate classes. We could try to find a more performant implementation. (preferable over genericly changing serialization / deserialization?)  
          
        
*   Reduce / change handling of synchroniz(ed) blocks
    *   Searching "synchronize" in my workspace (ssms-mt) leads to ~300 hits. We should check, if those places can be handled in a better way.   [![]($iconUrl)
        
        MUL-1658](https://documentation.kobil.com/jira/browse/MUL-1658?src=confmacro) - ( ![]($statusIcon)
        
         )  
          
        
*   Reducing duration of transaction and acquired db connections
    *   SSMS does not maintain clear separation between logic layer and db layer (which would also come with some logic). Hence, it is not always clear, what is inside a transaction. (I.e. it is not always clear, if @Transactional annotation sits at the right methods. 
    *   SSMS uses request scoped entity managers most of the time. While this is actually easy to use, returning connections to the pool will likely be done with delay (i.e. when request scope is closed). We might be able to return connections faster, if we had a better structure for managing connections. This may become more important the more we move away from using SQL database (i.e. the more we move structures to in memory, e.g. waiting list).   
          
        
*   Improving data (-base) model
    *   While not being directly related to performance, it can help to go for such changes:
        *   Refactor user locking to be module independent. At the moment, users can be locked on a per module basis (i.e. user can be locked for SecOVID usage).   
            This is handled in module specifica derivates of kernel\_user (and related tables)
        *   ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} For such changes, it needs to be checked, if this was required as a feature! 
        *   However, even if this was required as a feature, it would be better to handle user locking as a generic concept (probably annotating the scope for which a user is locked)
    *   Temporary locked (ASM) should not be handled in database anymore. It is acceptable that restarting full cluster (probably Redis cluster) led to resetting temporarily locked state.
    *   AST-devices should have a certificate (and not are a certificate). This would also open up the possiblillity to change a device certificate (also adding respective functionality to AST protocol). 
        *   In the course of AST protocol, the certificate itself is not required, but only the public key and expiry date (chain is checked when adding the certificate; expiration of CA certificates should rather be handled as background job, if required)
        *   One exception: Signed TMS results are augmented with the certificate chain. This could be done asynchronously in the background in the course of creating transaction events (see also above regarding changed handling of transaction events).  
              
            
*   Changing runlevel components
    *   Move to JRE11+ (i.e. we should try to stay with LTS java releases, but JRE13 could provide significant improvements for jgroups.  
        *   Fibers 
        *   General performance improvements
        *   Require UI rewrite
        *   Require rewrite of SOAP handling? (XML-processing)
    *   Move to higher tomcat (or other servlet runner), also trying out to use native connector implementation)  
          
        
*   Implement Queue to handle events
    *   Remove polling interface (or probably provide a service that provides current API)
    *   Handle Transaction result as real events (see above), i.e. currently we generate "new" events from ready-to-fetch transactions each time, pollAllDeviceEvents is called. 
    *   Implement callback service  
          
        
*   Implement queue based write back for kernel auditing (same as ASM\_REPORTING)  [![]($iconUrl)
    
    MUL-1636](https://documentation.kobil.com/jira/browse/MUL-1636?src=confmacro) - ( ![]($statusIcon)
    
     )
    *   Reduce commit rate to DB
    *   We need to think about audit trail requirements, when queue is not reachable. Possibly, we need to go for something like store-and-forward.   
          
        
*   Move towards being "cloud-ready" (configuration, deployment units, ...) → Requirement for each new microservice
    *   Check, what we can achieve with respect to [https://12factor.net/](https://12factor.net/)  
          
        
*   Re-implement UI:  
    *   Create a good API that allows for building UI on. 
    *   Create a working PoC implementation of the UI. 
    *   Clarify, who's responsible for UI (dev teams for components? Is it cross-cutting?) Composability is important.  
          
        
*   Improvements on Oracle-JDBC (SSMS-3 first)  
    *   Ticket:    
        *   understand what it means to switch to Oracle OCI client (native client)  [![]($iconUrl)
            
            MUL-1519](https://documentation.kobil.com/jira/browse/MUL-1519?src=confmacro) - ( ![]($statusIcon)
            
             )
        *   We need to check license conditions! (When we plan to put native part to all images...)
        *   Can we configure oracle destination using "advanced jdbc URL"?
        *   Investigate additional parameters (e.g. we should set timeout value, probably in alignment of connection timeout in c3p0 pool)
        *   This shall include to connect by means of services instead of SID
    *   Ticket:
        *   Small thing, probably separate bug ticket: I've seen a lot of "SsmsDrivers" being registered. Bug?  
              
            
    *   LATER: We should later on consider to adapt the way, how CU handles Oracle connect strings.   
          
        
*   Improvements with oracle sequences in SSMS-2  [![]($iconUrl)
    
    MUL-1517](https://documentation.kobil.com/jira/browse/MUL-1517?src=confmacro) - ( ![]($statusIcon)
    
     )
    *   Waiting list relys on "ordered" property of sequences. I.e. next transaction is fetched from DB (asm\_waitinglist) with giving the last processed id of that table as lower bound.   
        This fails in Oracle RAC.

  

# Performance testing

*   Current approach is to setup-up (DIGITIANIUM) integration system and simulate AST-devices (including corresponding portal communication.   
    While this approach shows how a quite complex and integrated system would perform, it is hard to find out about performance issues at the same time. 
*   Can we find a better approach to measure performance for parts of the over-all problem already? 
*   Can we also find a better approach to measure impact of parallelism / concurrency in smaller setups already?

# Testing and QA

The following discussion is based on feature and version discussion with Erik Dahmen, Özgür Koyun and Jan Wunderlich. Current state of this can be found here: [SSMS Future Roadmap Discussion](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=56203535)

The results of that discussion will have impact on how we test and QA SSMS in the different major versions. 

## SSMS-2

*   We plan to declare SSMS-2.12 as LTS. I.e. we need to support and maintain this version for two years at least. Given the statement of Jan, that migrating all customers to SSMS-3 will take 2 years at least, we might even have to deal with longer periods here.
*   We try to avoid having new features on SSMS-2 basis. I.e. we try to implement all new features on SSMS-3 and convince customers to migrate there, if new features are required. ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} **I'm not very optimistic we can avoid this in all cases!** So we should stay prepared to implement new features also on basis of SSMS-2.12 (2.13, 2.14, ...). 

Because of these two points, we should consider the following changes:

*   We should review complete SSMS-2 QA testplan (testlink) and see, which tests we can omit or reduce in scope (with proper reasons):
    *   A manual test does not need to be executed on all OS platforms, because functionality is independent of OS platform. 
    *   A manual test does not need to be executed on all Database platform, because the database related parts are already covered with automated IT-tests and the test just needs to show that UI works as expected (and we cannot automate UI tests).   
        (e.g. test ssms34-3997:Banner Text (Functional): This shall test that when you change banner text in advanced settings, this text is properly displayed. If IT-tests ensure that storage of advanced settings is correct for all databases, this test can be executed on one DB platform only.)
    *   A manual test can be reduced in scope, when variants are already (or can be) covered in automated IT-tests.  
        (e.g. ssms34-2637 : Add Role - W/O permissions: In this test, additional permissions are granted to a role and each time it is checked that an operator with that role actually has more permissions. It could be possible to automatically check that permissions are correctly implemented. The manual test can then be reduced to check edge cases plus a few smokte tests with some (random) permission patterns.  I.e. manual tests should fokus on UI representation. Functional tests shall be automated as much as possible.
*   Make sure that execution of IT tests is recorded for the release candidate and output is added to QA documentation
*   We should consider to move automated migration tests to SSMS-2 as well. Test results should be documented with QA. 

## SSMS-3

*   We need to support Installer-based installation (Windows and Linux) as well as kubernetes, OpenShift and Docker-compose
*   As we will also use SSMS-3 in pure digitanium use cases, we should cover UI in QA as well (in mPower, most parts are done during deployment and via keycloak dashboard).   
    We need reduced and transferred testplans (testlink) for this (following the idea to reduce tests as described above).
*   I.e. QA statement will be based on the following things:
    *   IT tests that are (successfully) executed for RC
    *   Client-side (SDK, App?) Integration tests that are executed on tse environment (mPower environment, mIDprovider environment).
        *   We should consider having a tse for Digitanium integration with client tests!
        *   We should have the different tse integration environments be based on different database types (Oracle, MS SQL Server, MySql)
        *   We should have different installation types be used in different tse environments (k8s, OpenShift, Windows-Installer, Linux-Installer, docker-compose): This would greatly reduce risk, if we're not executing manual tests on all platform combinations.
    *   Manual UI tests based on reduced test plan
*   We should check, how we can automatically build installers (similar to docker images). This shall already be possible for SNAPSHOT builds.   
    (UI tool of InstallAnywhere is only required, if changes to the installation process are required (dialogs, flow, java runtime changes, tomcat changes, ...). It should be possible to check in the outcome of this. The actual installer can then be built from what is checked in automatically. 

## General improvements for automated tests

*   Tests are currently executed by maven surefire plugin. IT tests are also handled by this plugin in a separate execution. We should use maven failsafe plugin instead, which is actually the it-test version of surefire. 
*   We should have separate config switches in maven for executing IT tests on the different DB-platforms.
*   We should consider running IT tests for different platforms in parallel (as they do not depend on the same database engine).
    *   This could be achieved by using jenkins pipelines instead of "just" executing maven. Jenkins pipelines would allow to run maven until unit tests, then clone the workspace and run IT tests for different platforms in parallel on different test agents (requires additional test agents).
    *   We could even think of having a Windows and a Linux test agent.
    *   We should make sure that tests are executed on test agents with supported OS versions (RHEL (CentOS) 6+7, Windows-Server xyz,...)
*   We should consider running IT tests for different SSMS versions in parallel, which requires that they run on different databases (or DB schemata)
*   We should check how we can inject database config to IT tests. This way we could execute IT tests on all versions of the database without having to specifically implement sub-classes of IT-test abstract classes (what we currently do for different database types). 

![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} depending on effort, we might want to implement parts only for SSMS-3 (depending on how many features we will need to implement on SSMS-2, the additional effort may not pay out. 

# Meta Observations:

*   There will be different solutions to the different issues: An issue could be fixed directly, probably in SSMS-2 code base already, but it would also resolve in the course of bigger changes when re-designing SSMS.   
    → We need to track the different options (so we know them). We might decide to go for the big change first (tracking that the concrete issues are resolved) and keep