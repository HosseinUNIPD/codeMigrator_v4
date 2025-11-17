# Timeouts on AST Protocol

!!!!!!!!!!!!!!!!!!!!  This article is under construction !!!!!!!!!!!!!!!!!!!!

  

This article is not a real HowTo, but it describes how SSMS works with timeouts.

SSMS contains several timeouts, which ensure that AST-sessions with clients will be terminated, when communication with these clients is unexpectedly stopped (e.g. internet connection is lost).

  

**Session Timeout**

When an AST-session is started, the timeout is set in method LocalASMSessionManagement.resetSessionTimeoutSeconds(ASMSession) to the sum of AsmSettings.clientIdleTimeout and AsmSettings.clientReconnectionLag. The timeout is set by calling HttpSession.setMaxInactiveInterval(). Tomcat will observe this timeout, but this observation is not accurate. SSMS might be informed about a timeout dozens of seconds after it elapsed. When this timeout elapses, Tomcat will invalidate the HttpSession and call ASMSessionListener.sessionDestroyed(HttpSessionEvent). SSMS then cleans up the according AsmSession. Tomcat will send a http-500 to the client (see Note-1).

  

**Timeout for Transaction**

When a transaction is started via SOAP a timeout can be given as TransactionParam.timeoutSeconds. This is the time in seconds, how long the message will be displayed to the user. This value plus a tolerance of 10 seconds are set as the session timeout in SendMessageLogic.sendTransaction(ASMSession, AsmLittleDevice, TransactionEntry).  
When this timeout elapses, Tomcat will invalidate the HttpSession and call ASMSessionListener.sessionDestroyed(HttpSessionEvent). SSMS then cleans up the according AsmSession and reports AsmLogicException.SESSION\_CLOSED\_DURING\_TRANSACTION. Tomcat will send a http-500 to the client (see Note-1).  
When the client's answer arrives in time the timeout is reset to the usual session timeout (sum of AsmSettings.clientIdleTimeout and AsmSettings.clientReconnectionLag) and a new AsyncContext is started.

  

**Timeout on AsyncContext**

When SSMS receives a ClientIdle (or TransactionAcknowledgement or PropertiesModifiedAcknowledgement) and there is no transaction out-standing to be sent to client, SSMS will not respond to the according http-request (this behaviour is called LongPoll). SSMS creates in ASMMessageHandler.startAsyncContext(HttpServletRequest) an AsyncContext (containing the HttpRequest and HttpResponse of the http-request) and attaches LocalASMSessionManagement as a listener. The AsyncContext is stored in AsmSession and used in 2 ways:  
a) When a transaction is started via SOAP, the according data are sent on the HttpResponse of this AsyncContext.  
b) When a heart beat (ClientBid) is received from client (see Note-2), a GiveDirection is sent on the HttpResponse of this AsyncContext.  
After data are sent to client, the AsyncContext is closed with AsyncContext.complete().

  

Note-1:  
In this scenario SSMS (better said: Tomcat) sends a http-500 to the client with body=  
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "[http://www.w3.org/TR/html4/loose.dtd](http://www.w3.org/TR/html4/loose.dtd)">  
<html>  
  <head>  
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">  
    <title>500 error</title>  
  </head>  
  <body>  
    500 error  
  </body>  
</html>

Note-2:  
For a heart beat the client opens a second TCP-connection to SSMS and sends on it a http-request with the same session cookie. The AST-command ClientBid is sent on this second connection.

## Verwandte Artikel

 [![]($iconUrl)

DS-6822](https://documentation.kobil.com/jira/browse/DS-6822?src=confmacro) - ( ![]($statusIcon)

 )