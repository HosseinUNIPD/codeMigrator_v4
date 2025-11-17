# Improvements to the Mass Test Tool

## Current Situation

The current situation of the Mass Test Tool is that it works and can be successfully used up to, at the time of writing, 400% Vakif Reference Load, but there are several pain points that should be addressed whether in the course this effort or not.

  

| Problem | Manifestation | Risk |
| --- | --- | --- |
| SDK State Machine modeled as runnable tasks #1 | Internal MTT state transitions are modeled as Tasks that perform some functionality and then add new tasks at the end of their `run()` method. This leads to code that is somewhat difficult to follow and it's difficult to tell what the runtime state of a simulated device is. |     |
| SDK State Machine modeled as runnable tasks #2 | Having several threads perform the different life-cycle phases of a single device not only doesn't model devices very well, it also leads to a large number of active threads. This is an artifact of the thread handling semantics of MTT, not of the underlying model and should therefore be improved because it incurs a significant amount of context switching overhead. An asynchronous model maps nicely onto the underlying semantics of simulating devices and can improve performance and readability of MTT. |     |
| SOAP client not thread-safe | Currently, setting heads for SOAP actions is not thread-safe and leads to incorrect `X-KS-PartitionKey`  headers on SOAP calls. This is circumvented by synchronizing the access to SOAP handlers while maintaining a pool of handlers to aid with the parallel nature of MTT. |     |
| Configuration File format with unused and undocumented features | The configuration file has settings that are unused or poorly named. It's a flat file structure despite using a structured format (XML). |     |
| Code Quality | MTT was not intended to be a "production grade" project initially but it grew to be an important part of the SSMS testing infrastructure. Due to it's roots, and the way it was "organically" grown over time, the project sufffers from low code-quality and would benefit from a larger refactoring or a partial rewrite. There are no tests present, except for the Cassandra storage, which was added recently. SOAP is inherently difficult to test but that is no excuse for poor test practices. |     |