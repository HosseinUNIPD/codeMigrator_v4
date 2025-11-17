# Handling of database migration and custom modules

# Motivation

SSMS provides tooling for running database migration based on the current SSMS version and the target SSMS version. More specifically, DB-Migration is handled separately per module / component. I.e. there is separate migration scripts for each module and component that is tracked in `kernel_versions` table. This separation does not exist for Java code that needs to be executed during migration. Respective classes need to be centrally implemented in the `ssms-app-dbmigration`. Additionally, the `migration.xml` file, that controls migration steps, as well as the migration scripts of affected modules and component needs to be bundled in `ssms-app-dbmigration` as well.

Database migration needs to be manually triggered in SSMS-2. Database migration is automatically executed in SSMS-3. 

The current approach leads to the following issues:

*   When a custom module requires database migration, a new installer with a changed `ssms-app-dbmigration` needs to be provided. Due to current [Platform Release Strategy](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17990298), this must not be done with a hotfix release. On the contrary, this limits speed in Custom Development. 
*   However, a change in a custom module that requires database migration shall not be announced to customers that do not use the custom module. I.e. from this perspective, database migrations should not be included in the generic setup that is provided to customers. This would also be true, if a minor release contained only migration for custom modules. 

  

# Proposed Solution

*   Database migration scripts shall be contained in the modules and not be part of `ssms-app-dbmigration`. 
*   Database migration code shall be contained in the modules and not be part of `ssms-app-dbmigration`. 
*   Each module comes with a migration.xml file that defines the update path from one version to another for each relevant update step: Which script to execute, if and which java function to execute. 
*   When CU is executed, it checks database-version requirements of the modules that have change. In case migration needs to be executed, `ssms-app-dbmigration` is run. 
*   The order of module-based migration is determined by module's dependencies.   
      
    
*   We should probably also switch to <major>.<minor>.<hotfix> version scheme for database versions

## Outline

### Startup check

When SSMS starts up, it should check that 

*   For all modules, all module dependencies are met.
*   For all modules, all database dependencies are met.

### Deployment check

*   Create dependency graph of target modules (some stay, some are added / updated, some are removed)
*   Check module version requirements for each module
*   ![](/confluence/plugins/servlet/confluence/placeholder/unknown-macro?name=todo&locale=en_US&version=2)
    
     Check module incompatibility for each module
*   Check database version requirements for each module → List of module DB migrations ordered according to module dependencies (partial order, so "flattened" graph)

### Database migration

*   Process module DB migration list in order
*   For each module:
    *   Determine list of migration steps v1, ... vn with  being the current database version for the module and  being the required database version for the module AND there is a migration step vx → vx+1 with x in (1...n).