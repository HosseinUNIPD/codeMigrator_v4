# How http session timeout is handled in AST

This article shows how http session timeout is controlled in SSMS regarding AST-devices. 

http session timeout is defined by two parameters in SSMS → ASM → Advanced Settings: 

1.  Client Idle Timeout
2.  Client Reconnection Lag

SSMS configures the http session timeout to the sum of both values.  

## Client Idle Timeout

The value regulates, how often an AST-device would re-establish the current session by running a keep-alive. Keep-alive will keep the TCP connection open, that is used to run the long-poll, or will reopen it in case of unexpected disconnects (TAKE\_CONTROL handling). This ensures that SSMS can SSMS can push transaction and display messages (Server-Push). The value should be lower than TCP-backend timeouts of any intermediate TCP-aware components. The value should not be too small, to avoid unnecessary load due to keep-alive procedures. Typical values would range from 50 to 110 Seconds.  

## Client Reconnection Lag

This value had been originally introduced to make session resistant against network delays while running keep-alive process: The AST-device would start keep-alive process after "Client Idle Timeout" has elapsed. SSMS would not close the http session before "Client Reconnection Lag" Seconds have additionally elapsed. A typical value for this purpose is 10 Seconds. 

When using Suspend-Resume behavior in the AST-Device, you might require a sufficiently long http session duration. Otherwise the session might timeout, while the AST-Device is in background and unable to run keep-alive. After having defined proper "Client Idle Timeout", you should configure "Client Reconnection Lag" so that the http session timeout is larger than the to be expected suspension times of the AST-Devices. 

## Example

*   You require "Client Idle Timeout" value of 110 Seconds, to avoid TCP channel being disconnected by intermediate components. 
*   You want to tolerate suspension times of 10 Minutes
*   You should configure "Client Reconnection Lag" to 500 Seconds (490 Seconds to fill up to 10 Minutes and 10 Seconds to compensate for delays in keep-alive). 

  

> [!INFO]
> Please note that Tomcat will not guarantee that sessions are immediately destroyed, when the session times out. Respective checks seem to happen, when Tomcat processes requests. This means that there can be a significant delay from timeout of the http session to cleanup of the http session, if there is not much activity. You would then see that an AST-Device is still marked as being online, although the session has already timed out.
>   
> ![email_joel.png](https://documentation.kobil.com/jira/secure/attachment/11353/email_joel.png)

  

## Step-by-step guide

You can configure http session timeout as follows:

1.  Define values for "Client Idle Timeout" and "Client Reconnection Lag" as discussed above. 
2.  Login to SSMS UI with sufficient privileges; you need "SSMS\_ADVANCED\_SETTINGS\_VIEW" and "SSMS\_ADVANCED\_SETTINGS\_MANAGE"
3.  Navigate to "App Security Management" → "Advanced Settings" → "Settings"
4.  Configure the two fields "Client Idle Timeout" and "Client Reconnection Lag"  as required
5.  Press "Save"

  

> [!INFO]
> Configuration change does not require restarting the SSMS. However, it will not affect existing sessions.

  

## Related articles

*   Page:
    
    [AST Protocol Version 2 Specification](/confluence/display/SSMS/AST+Protocol+Version+2+Specification)
    
*   Page:
    
    [How to release SSMS](/confluence/display/SSMS/How+to+release+SSMS)
    
*   Page:
    
    [Timeouts on AST Protocol](/confluence/display/SSMS/Timeouts+on+AST+Protocol)
    
*   Page:
    
    [Update SSMS Roadmap](/confluence/display/SSMS/Update+SSMS+Roadmap)
    
*   Page:
    
    [Running SSMS Project with Eclipse IDE](/confluence/display/SSMS/Running+SSMS+Project+with+Eclipse+IDE)