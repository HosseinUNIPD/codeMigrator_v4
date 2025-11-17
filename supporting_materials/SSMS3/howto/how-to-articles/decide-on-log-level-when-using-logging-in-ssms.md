# Decide on log level when using logging in SSMS

This Section gives an overview about the existing log levels and describes when to use which log level.

Generally, this refers to the definition of the technical logs that are written by active components to allow for detecting issues and malfunctioning. This will normally happen in the course of support activities. Also, customers will interface with the logs to setup system monitoring and, if required, alarming.

Such logs do not focus directly on providing information on the outcome of actions on the business logic level, especially, when the action already provides respective information about the outcome directly.  

E.g., an integrated back-end calls a function to read a property. There should be no `Error`  or `Warn` log, if this property does not exist. Result of the action would anyway tell the caller that the property does not exist. Moreover, it is not clear at this point, if the non-existence of the property really is an issue: The caller may create it still.  

# Choosing Log Levels

*   **Trace** - Only when I would be "tracing" the code and trying to find one **part** of a function specifically.
*   **Debug** - Information that is diagnostically helpful to people more than just developers (IT, sysadmins, etc.).
*   **Info** - Generally useful information to log (service start/stop, configuration assumptions, etc). Info I want to always have available but usually don't care about under normal circumstances. This is my out-of-the-box config level.
*   **Warn** - Anything that can potentially cause application oddities, but for which I am automatically recovering. (Such as switching from a primary to backup server, retrying an operation, missing secondary data, etc.)
*   **Error** - Any error which is fatal to the **operation**, but not the service or application (can't open a required file, missing data, etc.). These errors will force user (administrator, or direct user) intervention. These are usually reserved (in my apps) for incorrect connection strings, missing services, etc.
*   **Fatal** - Any error that is forcing a shutdown of the service or application to prevent data loss (or further data loss). I reserve these only for the most heinous errors and situations where there is guaranteed to have been data corruption or loss.

# Log Message 

Log message shall clearly tell, what has happend specifically. They should be as self-contained as possible, but only reflect the technical aspect that actually led to the log line. Because of this, it will most likely not be directly aligned with concrete use cases of the over all system and can also be independent of the business logic.  

# Stack Traces

Stack traces are a tool to provide technical information about where something happened that was logged. It can be required in the course of a support case and would usually be interpreted by support people. Stack traces must not be logged in `Info` level. Besides this, strack traces should only be logged, if the log message itself cannot provide sufficient information already. 

# Third-party libraries and frameworks

In some cases, log lines are emitted from 3rd-party libraries and frameworks. It cannot be generally ensured that such log lines meet above definition. 

# SSMS Examples

*   **Trace**
    *   Operations which are called with high frequency (e.g. SOAP method pollAllDeviceEvents)
*   **Debug**
    *   SOAP SVC method calls and according parameters
*   **Info**
    *   SSMS start
    *   JGROUPS start
    *   API-Operation fails with precise error code being returned to the caller.   
        *   Operation failed intended because of missing permission (e.g. SOAP)
        *   Operation (e.g. login) failed intended because user is locked
        *   Operation (e.g. login) succeeded
        *   getProperty fails because property does not exist
    *   SOAP method failed because of invalid / missing parameters
    *   SOAP MGT method calls and according parameters
    *   GUI operation failed because of invalid / missing parameters
    *   GUI actions and according parameters
*   **Warn**
    *   JGROUPS - Node goes offline
*   **Error**
    *   ABS not reachable
    *   Failed to access database
    *   SOAP method failed because of an internal error (e.g. RuntimeException)
    *   GUI operation failed because of an internal error (e.g. RuntimeException)
*   **Fatal**  
    *   SSMS cannot be started
    *   A module cannot be started