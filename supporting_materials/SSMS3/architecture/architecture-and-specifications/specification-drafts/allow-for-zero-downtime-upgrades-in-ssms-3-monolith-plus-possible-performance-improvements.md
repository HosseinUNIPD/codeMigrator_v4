# Allow for zero-downtime upgrades in SSMS-3 monolith plus possible performance improvements

# Motivation

Customers ask for the possibility to update SSMS without any downtime visible to the customer. This is especially required in large installations like Vakifbank, where there is always significant traffic and a server downtime would always affect users. Our current focus on providing the mPower platform will increase the need for it. In this context, SSMS is more and more compared to keycloak, which is also a monolith and supports zero-downtime migrations to some extend. Because of customer requests, we already started to test for SSMS 2 hotfix releases that they can be deployed to SSMS nodes one by one, so that services are not completely stopped. 

Important areas affected are:

*   Database migrations (DDL changes)
*   Jgroups communication (including gossiprouter / the way the cluster is formed)

Common solution proposals, one can find in the internet, are based on two major tools (e.g. [https://thorben-janssen.com/update-database-schema-without-downtime/](https://thorben-janssen.com/update-database-schema-without-downtime/)): 

*   Redundancy: I.e. you have redundant instances of each relevant component. So you can basically stop one component, upgrade it, make it available again and then go for the next
*   Backwards-compatibility: Using backwards-compatible operations to change DDL of the database / API used in jgroups. 

JPA / Hibernate provides Object Relational Mapping (ORM). This probably adds more restrictions to what backwards-compatible DDL changes mean, as it always needs to make sure that it can consistently create objects. Additionally, JPA / hibernate may disallow us to use DBMS type specific features that could help. However, we currently use JPA / hibernate more like a compatibility layer for different dbms types than a true ORM. 

One other important thing is that probably not all functions need to be available during migration process. With respect to AST solution, most important function, that shall always be there, is allowing users to log in with their apps. Most likely, it should also be possible to use TMS feature. But it might be ok, to disallow app activations during migration process. So we could think of having something like read-only replicas of data that would alow for certain tasks. 

Please note that there is also other technical topics to address like:

*   How can we ensure during development that internal APIs (like jgroups) stay compatible? This could even require full cluster restart, when there was no DDL change to the database. This shall be separately addressed. 
*   Just stopping one node already breaks existing AST device sessions of that node, even when there is no change at all (see [Enable session failover in AST-Protocol (without complete protocol rework)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498013)) for respective ideas. 
*   Remaining backwards-compatible with respect to internal structures (APIs, DDL, ...) comes with a price: You only add but more or less cannot remove code, although this would actually be possible with respect to platform release strategy. Being able to delete "old" code requires thoroughly tracking of changes. Removing "old" stuff might lead to multi-step upgrade scenarios. This would have to be 

# Solution ideas / aspects

The key point to providing solutions can be redundancy, especially when we extend this concept to how we keep data. This may even help us to avoid constraints of JPA / hibernate. This may also provide better performance, and this may yield to structures, where we can "plug in" services.

## Database

### Versioning

Database versioning must be improved. It shall show current version of the modules DML. It shall also show minimal version of the modules DML that are compatible. In the course of this change, database versioning shall be changed to semantic versioning. 

When SSMS / single modules shall be updated, it needs to be tested (by CU), if they comply to the currently installed database version. SSMS (nodes) shall log on startup, if database version is suitable (i.e. exactly supported) or is higher than expected (but compatible). 

Automated SSMS tests shall cover backwards compatibility. 

### Always compatible changes

Some database changes may always be considered compatible. E.g. creating or changing indexes, putting additional values (like ClientTypes). Such changes can be signaled by increasing third part of version (hotfix version, better term would be patch version). It doesn't play a role for any feature / functionality of the SSMS, whether those changes are applied or not. However, they may affect non-functional requirements like performance (indexes!) or maintainability (like proper index names). 

### Backward compatible changes

Some DDL changes can be considered backwards compatible. I.e. they do not impact existing functionality at all. Please note that some changes may require additional steps. It is also important to test this with the different database types and check for side-effects with JPA/hibernate. 

Such changes include:

*   Adding new tables / views.
*   Extending (but not changing!) database types (e.g. allow for larger strings)
*   Adding columns to a table. 
    *   Columns without (not-null) constraints are straight forward. 
    *   Columns that require not-null can be done in multiple steps (add the column, fill the values, enforce constraints). However, it is important to check compatibility with old instances. If they add rows, the new field will not be set. This can be compensated with "default" statement. 
*   Removing columns that are used by neither supported version. 
*   Removing constraints. It needs to be checked that the new version does not generate entries (that would have violated removed constraints) and lead to errors in old implementation (which relied on constraints being in place)

### Backwards incompatible changes

Some DDL changes are backwards incompatible as such. They need to be broken down into backwards compatible steps. 

They include:

*   Renaming a table or a column.  
    Create new table or row, so that old version can access by old name and new version by new name. ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} There must be synchronization in place, to make sure that no data is lost (triggers) or almost no data is lost (application, unless there is support for Read-Only mode). 
*   Changing column types (breakdown similar to previous point)
*   Removing constraints that the old application relies on.
*   Adding constraints that the old application does not comply to. 
*   Changing storage structure of data (e.g. introducing table partitioning) that affects existing data. 

  

If multiple steps migration steps are needed, the following needs to be considered: 

*   If data synchronization is required, remaining in backwards compatible mode may affect performance. I.e. steps to remove backwards compatible mode should be executed as soon as possible. 
*   It needs to be tracked at which step the database migration currently is. I.e. it must be ensured that step 2 of a multi-step migration is not executed before step 1 succeeded. 

In some situations, there are short-cuts depending on how the application uses data. 

*   In case of ASM Reporting or KERNEL Auditing, it is possible to start with a new table for the new version and have synchronization only from old to new (not both ways).  
    This makes it easier to make sure that no data is lost. During migration, data that got added from a new version, won't be visible in the old version. 
*   Additionally, old data can be migrated in a final step in the background after all nodes have been updated. 

  

## JGroups

### Versioning of JGroups API

We should be able to track API changes to JGroups API. This shall make sure that we can test backwards compatibility. Version does probably not need to be visible or checked in a running SSMS. If API changes, we need to test backwards compatibility. We should track which version ranges can be considered backwards compatible. We should define a process to remove support of old versions, when possible, to reduce code complexity. 

## General

We need to track changes that can affect compatibility. 

*   Hotfix releases must always support rolling updates. If a hotfix requires database and / or jgroups changes that cannot be done in a backwards compatible way, we may define an exception. **But this must be clear already, when implementing the fix, so that it can be communicated properly.**
*   Minor release should always support rolling updates, when update is done from the previous version. If possible, we can extend the version range that allows for backwards compatible updates (aspect of management effort).   
      
    If new features, that are provided with a minor release, require (database) changes that cannot be done without downtime (e.g. support of Oracle RAC / introduction of database partitioning)
    *   This must be clearly communicated
    *   Downtime must be minimal

  

Old ...

## Focus AST

Most of the database tables that are highly loaded are located in ASM context. These are asm\_device, asm\_virtual\_device, asm\_reporting. Changing them is complex and time consuming (except for asm\_reporting, where there is always the possibility to start with a freshly created table and migrate the old entries in the background).  At the same time, using those tables is sometimes complicated and time consuming as well. We usually have many join operations and load a lot of data that is not used at a specific place (e.g. discussion around "little" entities).

Pieces of data, that we do not need most of the time, are:

*   AST certificates: For the whole protocol flow, we don't need the certificates but only the public key. The only exception are, when we create certificates during device activation and when we provide TMS result (already asynchronously) so that we can include the device's certificate in the CMS structure ("signature"). 
*   Last usage timestamp of AST device: We do not care about in most steps of the protocol. One exception: We use it to determine "changed" (group, user, device) properties that have "sync" flag (this is partly covered by ASM\_WAITINGLIST and partly based on this timestamp). 
*   Information like operating systems or RISK bits of devices. We only use it to to provide information to the back-end (or showing them in UI). But even if we had to process such data, we would rather go for the "current" information, we received from the app, than on the data, that we stored in the database. 

So the basic idea would be to replicate required data to a separate table and "flatten" the content. The table should be laid out to the needs of AST protocol usage with respect to the commands that we want to support during database migration. The new table would be synchronized in the backend with the existing tables.

*   If we are required to change other tables than this one, we could simply put SSMS in a mode, where it only accesses this special table, so that AST protocol can still be used to some extend. We can then migrate the other tables and update SSMS node-by-node. When all nodes are updated, we can go to normal operation (or we can provide normal operation for nodes that have already been upgraded). 
*   If we are required to change the new table, we can have a separate table for the new implementation (at least if using backwards compatible tables is not possible). We can add it, synchronize it and then one-by-one upgrade nodes. When all nodes are upgraded, we can remove the "old" version of that table. Moreover, this might even put us in a position to revert the upgrade process.