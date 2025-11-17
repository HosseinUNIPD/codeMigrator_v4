# Migrate to sub-tenant of SSMS-3

|     |     |
| --- | --- |
| Target release | SSMS-3 |
| Epic |     |
| Document status | **DRAFT** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer |     |
| Developers |     |
| QA  |     |

## Goals

  

  

## Background and strategic fit

SSMS supports DB-migration using ssms-app-dbmigration tool, which is required to run in installer based installations and does automatically run in dockerized installations (SSMS-3). The SSMS-3 version of the DB-migration tool supports migrations from selected SSMS-2 versions. However, it would basically move all data of the SSMS-2 installation into the newly created Master tenant. 

KOBIL IDP relies on a setup with at least two tenants: Master tenant is used for system related setup + "OneAppForAll"-Feature. At least one sub-tenant needs to be present that contains all user objects. This sub-tenant's tenantId needs to exactly match KOBIL IDP's realm name. 

To be able to upgrade existing SSMS-2 customers to SSMS-3 **plus** KOBIL IDP (mPower, shift, ...), user objects need to be moved to a sub-tenant already during migration.

# Considerations on Architecture

## Current migration approach

In SSMS, each module is responsible for the database objects (tables, indexes, constraints, ...) it requires. DB-Migration is done per module as well. The DDL of a module's database objects is versioned for this purpose (cf. [SSMS Database Versions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498599)). Each time a module update requires database changes as well, a migration script (SQL) is written that leads from the module's previous schema version to the new one. Additionally, special Migration Java classes can be provided and linked to each update step that would carry out migration tasks that cannot (easily) be implemented in SQL.

When DB-Migration is run, it determines the currently installed schema versions and tries to find a chain of migration scripts that would transition it to the required target version. This chain of scripts gets executed. This approach ensures that customers can leave out updates, but still are able to migrate in one go. 

## Outline of db-migration flow

The following flow outlines the update flow. 

It basically adds additional, interactive steps that would 

*   Ask if user objects shall be moved to master or sub-tenant
*   Ask sub-tenant name, if required

![](https://documents.lucid.app/documents/608a7de3-dcae-4190-9355-fc2fe3e51d75/pages/0_0?a=2501&x=148&y=-103&w=1793&h=3136&store=1&accept=image%2F*&auth=LCA%20310174bd22c3d24e33a9ec18c2bed0256b1465d8-ts%3D1643884292)

  

The following points need to be clarified:

*   When creating two tenants out of one, configuration needs to be properly migrated as well. 
    *   All system related configurations of SSMS-2 need to be configured in the newly created master tenant. This mainly affects Advanced Settings, but may also affect other settings. 
    *   All non-system related configuration of SSMS-2 needs to be configured in the newly created sub-tenant, as it mostly affects how user objects are processed, and they have been moved to the sub-tenant.
    *   Shall all non-system related configuration of SSMS-2 *additionally* be set to the master tenant or shall respective configurations be set to their installation defaults?
*   Shall the existing ASM-CA be migrated to the sub-tenant and an new ASM-CA for Master be created? This probably implies that no "OneAppForAll"-Scenarios are targeted as an *update*  to the existing app. 

## Assumptions

## Requirements

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   |     |     |     |     |
| 2   |     |     |     |     |

## User interaction and design

## Questions

Below is a list of questions to be addressed as a result of this requirements document:

| Question | Outcome |
| --- | --- |
|     |     |

## Not Doing