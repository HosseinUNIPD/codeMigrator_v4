# Graceful Shutdown of SSMS nodes

|     |     |
| --- | --- |
| Audience | SSMS, Client-Backend  |
| Reporter | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Status | **INFO** |
| Summary | It shall be possible to take down SSMS cluster nodes without disruption of the service for any customer  |

A very important feature for customers is to be able to update SSMS with disruption of the service. One aspect of this is that nodes in a cluster can be taken down without affecting existing user session while making sure that new sessions are created on other nodes. The basic idea behind is to put an SSMS node in maintenance mode before shutting it down completely  [![]($iconUrl)

MUL-115](https://documentation.kobil.com/jira/browse/MUL-115?src=confmacro) - ( ![]($statusIcon)

 ) . In maintenance mode, SSMS would not accept new session creations. In AST this refers to any command that would start an ASM Session; most probably it is already sufficient to look at the cases which would lead to a new http session being created. Those AST-commands would not be answered by the SSMS with a proper AST message. A http state 503 "Service Temporarily Not Available" would be answered instead. 

One aspect of the approach is that AST-SDK would retry creating a connection, assuming that it would be routed to an SSMS node that is not in maintenance mode. In terms of AST-Commands this would basically apply to 

*   EXCHANGE\_CAPABILITIES
*   APP\_STARTUP
*   APP\_BINDING
*   APP\_REACTIVATION
*   DEVICE\_HELLO

Regarding implementation in the SSMS, the approach is to offer a possibility to put a node in maintenance mode (UI + API). This action will take a timeout. All active sessions that would still be active, when the timeout elapsed, would be actively discarded. If possible, a DISCONNECT message is sent (depending on current state). In any case, it would be good that users can just continue the APP. This might require a different DISCONNECT message that would lead to 

Open questions on SSMS side are:

*   Do SOAP calls also require this property or can SOAP endpoints be taken down immediately?   
    SOAP calls can be issued to any node, if possible to handle on SOAP-client-side, the same command can simply be sent to a different node. Cluster communication would make sure that sessions on a node that is going into maintenance mode, but has not reached it yet, would still be controllable. 
*   How does this approach integrate with load balancers / reverse proxies?
*   Is it possible to continue the business processes in the App, when a DISCONNECT is received in the course of a node going into maintenance mode?