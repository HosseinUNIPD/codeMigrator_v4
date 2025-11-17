# Modernize Database Migration

*   [Goals](#goals)
*   [Background and strategic fit](#background-and-strategic-fit)
*   [Assumptions](#assumptions)
*   [Requirements](#requirements)
*   [Non-Technical Requirements](#non-technical-requirements)
*   [Variants](#variants)
*   [User interaction and design](#user-interaction-and-design)
    *   [General](#general)
    *   [Variant 1](#variant-1)
    *   [Variant 2](#variant-2)
    *   [Variant 3 → Marcus Lippertcreate separate feature ticket (probably Epic)](#variant-3-marcus-lippertcreate-separate-feature-ticket-probably-epic)
*   [Technical Considerations](#technical-considerations)
    *   [Variant 1](#variant-1)
    *   [Variant 2](#variant-2)
    *   [Variant 3](#variant-3)
*   [Questions](#questions)
*   [Some notes on SSMS-3 / k8s requirements and other existing enhancements](#some-notes-on-ssms-3-k8s-requirements-and-other-existing-enhancements)
*   [Not Doing](#not-doing)

|     |     |
| --- | --- |
| Target release | SSMS 2.12; SSMS 3.5 |
| Epic  | [SSMSMAINT-1047](https://documentation.kobil.com/jira/browse/SSMSMAINT-1047) - Getting issue details... STATUS<br><br> [SSMSCDP-111](https://documentation.kobil.com/jira/browse/SSMSCDP-111) - Getting issue details... STATUS<br><br> [SSMSMAINT-1026](https://documentation.kobil.com/jira/browse/SSMSMAINT-1026) - Getting issue details... STATUS |
| Document status | **DONE** |
| Document owner | [Roman Trenda](https://documentation.kobil.com/confluence/display/~roman.trenda) |
| Designer | [Roman Trenda](https://documentation.kobil.com/confluence/display/~roman.trenda); [Dirk Michel](https://documentation.kobil.com/confluence/display/~dirk.michel) |
| Developers |     |
| Stakeholders | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert)<br><br>[Markus Alberstadt](https://documentation.kobil.com/confluence/display/~markus.alberstadt)<br><br>[Joachim Frank](https://documentation.kobil.com/confluence/display/~joachim.frank) |
| QA  |     |

## Goals

The goals are meant to be different goals and be independently of each other. They differ in the terms of the resource time for specification and implementation. The basic requirement is to describe solutions which shall be realized for SSMS 2.12 and can be realized for later SSMS versions.

*   Goal 1:  
    database migration for CDP modules shall be separated from SSMS core modules. Instead, the rules for updating database shall be separate and replaceable for core product and CDP.
*   Goal 2:  
    long term solution: database migration for any module shall not be part of core SSMS database migration tool.

## Background and strategic fit

Based on the requirements by CDP module database changes in reference to the SSMS product release strategy it has been shown, that integrating module database changes into already released product releases is not any longer possible, because only hotfixes are any longer allowed by the product strategy. Integrating database migration steps for CDP modules requires a new installer. Any customer must update the installed SSMS because by rules of product strategy. Any customer is requested to update to the latest hotfix version of the product in terms of support. So any customer must run the installer and run a database migration by requirement of the product, independently whether the customer installation requires it or not.

CDP modules are developed on direct request of customers. This implies different life-cycles compared to core products. There it is necessary to decouple database migration, so that CDP modules can develop independently.

In addition, since years it has been shown, that the db migration tool of SSMS is not feasible any longer for the requirements of modern SSMS architecture. I.e, and by the way the currently most important issue is, the necessity of providing a complete SSMS installer in case of database changes of any module is required.  

Because of urgency it might be reasonable to refactor it in steps or evolutionary. So it might be possible, to decide to go for small changes in many steps. So the architecture shall be flexible enough to change it with perspective for easy modernization in future.

## Assumptions

*   in general it is assumed that there is no difference in db setup and db migration between SSMS 2.x and 3.x. If there are any impediments by changes in db structure or db migration between 2.x and 3.x version this is currently not considered by this paper.
*   goal 1 shall be implemented independently of goal 2
*   We assume that CDP modules will always be delivered as compatibilty updates, when customer migrates to a higher minor version of SSMS.  
*   We assume that this new mechanism is *only * relevant for independent CDP modules (e.g. we exclude customer specific modifications of core modules - no SecOVID-ZDF...).

## Requirements

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   | upgrade CDP modules including required database migrations on basis of the currently installed core SSMS | As an *Administrator*, I want to be able to update CDP modules including required database migrations on base of the currently installed core SSMS | mandatory | I.e. separate the configuration and database migration resources of CDP and of core modules for database migration of SSMS modules |
| 2   | Do not overwrite provided CDP migration | As an *Administrator*, I want, that during an update of SSMS with a SSMS installer the provided CDP migration must not be overwritten | mandatory | Scenario: Install SSMS, install FCM with db-migration part. Then install SSMS hotfix: FCM + db-migration part must not be lost. |
| 3   | compatibility of existing db migration steps has to be ensured | As an *Administrator, * I want that the new architecture must ensure that database migration of older SSMS versions like 2.8 or 2.7 can be done without any side effects | mandatory |     |
| 4   | independent CDP development | As a *Developer*, I want to be able to develop, test, ship and deploy database changes of CDP modules independently of core SSMS. | mandatory | While a CDP module, and specifically its database migration, will likely have to target a certain core SSMS minor version, it shall still be possible to develop it independently. (So actually not only installation but also development shall be separated.) |
| ~5~ | ~support of different migration paths~ | ~As a *Developer*, I want to be able to support all different migration paths that may be required~ | ~mandatory~ |  ~![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Not 100% sure here → double-check.~<br><br>~Example: You have SSMS (minor) versions `s.x`  and `s.y` , you have FCM module versions `f.a`  and `f.b`. Both, `f.a`  and `f.b`  were originally provided for `s.x` but also support `s.y` ~ <br><br>~`s.x`  → `s.y`  requires db-migration~<br><br>~`f.a` → `f.b` requires db-migration ~ <br><br>~I want to be able to support the following update paths: ~ <br><br>~`(s.x, f.a)`  →  `(s.y,f.a)`  → (`s.y,f.b)` ~ <br><br>~`(s.x, f.a)`  →  `(s.x,f.b)`  → (`s.y,f.b)` ~ <br><br>~I.e. I want to be independent of whether SSMS or FCM is updated first.~ |
| 6   | versioning of CDP module db-migrations | As a *Developer, * I want to have dedicated versioning for database migration artifacts of CDP modules. | mandatory | ![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} When db-migration is bundled with the modules, versioning is implicitly given.  |
| 7   | version compatibility | As an *Administrator*, I want to get notified, if db-migration steps of CDP modules are required and that they are compatible to the currently deployed database structure. | mandatory  | I.e. it shall not be possible to apply database migration that is incompatible. I must be required to do required db-migration during an module upgrade.  |

## Non-Technical Requirements

  

## Variants

In general it is necessary to separate core and CDP specific database migration configuration and resources.

1.  **[Variant 1](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498561)**: Short term 1 - enable CU to upload CDP database migration configuration and resources and deploy them to database migration tool
2.  **[Variant 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498561)**: Short term 2 - the db migration tool detects CDP modules and required database migration upgrade steps and reads the required resources from the CDP module only
3.  **[Variant 3](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498561)**: Long term 1 - CU performs the database migration  - introduce new DB-Migration strategy where CU can execute database migration when deploying the modules (core & CDP) - long term

## User interaction and design

### General

The DB-Migration tool consists of four parts:

*   **Configuration**
    *   **Rules** - define which database module version shall be migrated to which later database module version,  
        Those rules are currently defined in XML, dbmigration.xml
    *   **SQL scripts** for each module, that define the update steps running by a SQL runner defined in the core db migration tool
    *   **Java code,** that executes more difficult update steps like value transformations or aggregation of a new table property by using existing values of one or more property of the same or other tables, This mostly can't be done with SQL scripts,
*   **Executable**
    *   the **core db migration tool** itself, that interacts with the user by a console, configures and establish the database connections, the SQL runner and the java execution environment and additional update steps like updating the module db versions table of SSMS

The tool contains all the database migration steps of all modules, the SSMS core modules as well as those of the CDP modules. PAY, FCM or MBPS. The ssms-app-dbmigration tool is part of the SSMS installer. The tool is located in the tools folder of the SSMS installation. It exists a runnable execution file to manually start the db migration process. The CU informs usually during a module update about necessary db migration execution but does not perform any steps for this process.

### Variant 1

In this variant we have separate rules, SQL scripts and Java code for core SSMS modules and CDP modules. CU provides a functionality to upload CDP specific resource and deploy them to the db migration tool installation.

As core DB-Migration shall contain only parts, that are needed for core modules, we need to have CDP rules, SQL scripts and Java code separate. SQL scripts and Java code are already split and module specific. So we have to separate CDP rules from core rules and provide them as a CDP rules XML file.

For CDP customers we need to add CDP rules, scripts and code to the core DB-Migration tool and the tool has to execute both, the rules for the core modules, and also the rules for the CDP modules.

To do so, the CU tool has to be enhanced and

*   must offer the possibility to upload the CDP rules file as well as the scripts and java classes,
*   put the rules and the SQL scripts into the DB-Migration configuration directory of the existing installation
*   as well as adding the java classes into the ssms-app-dbmigration.jar.

The DB-Migration tool needs to be enhanced, so that it reads the default rules and additionally the CDP rules. The execution of the DB-Migration tool stays the same, as now.

We will keep files separate from those brough with SSMS installer (to not falsely overwrite them). 

 **![_thumbs_up_](./attachments/_thumbs_up_.svg){:height="16px" width="16px"} Pros:**

*   easy to implement
*   low costs

 **![_thumbs_down_](./attachments/_thumbs_down_.svg){:height="16px" width="16px"} Cons:**

*   CU and db migration must be changed as well
*   new process of handling db migration separates the configuration and upgrade process in steps using different SSMS tools. First step must be the upload and integration into the db migration installation by the CU and afterwards the manual execution of db migration as usual. Step 1 therefore must be ensured by the customer and clearly communicated by the CU. (May be by adding a CU GUI information about necessary db upgrade and therefore required upload in the CU)
*   Existing (and versioned) db-migration tool is "patched" with additional files. I.e. version of the tool is not valid anymore. This might be avoided, by loading CDP stuff into separate (sub-)folder structure. This would also make it easier, to either upgrade core db-migration or CDP migration package (or both). 

See also section [Questions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498561) below.

  

### Variant 2

Variant 2 is an enhanced variant 1:

The CDP rules, scripts and classes are part of the CDP modules itself. No integration of any CDP db migration resource in the core SSMS or core SSMS database migration.  
The CU verfies that a db migration is required.

The db migration tool has to keep the core SSMS module migration steps as it is, only.

When DB migration tool reads the module configuration like it currently does, it may detect, that a CDP module is installed. In that case it reads the required database information by analysing the version information of the CDP module contained in the CDP module. The CDP module keeps a CDP specific variant of the database migration configuration file, i.e. fcm\_dbmigration.xml. If the core ssms db migration tool detects a db migration to be done, it adds the CDP database migration configuration to its run configuration.  During execution it reads the required database migration resource file(s) directly from the CDP module installation path and executes them.

The CDP modules have to be enhanced to keep and provide the required information and resources. It should keep the complete database migration resources starting with the first database migration of this CDP module. So the old resources as part of existing database migration have to be moved to the CDP module.

Considering that we already keep files separate in Variant 1, this is probably just a matter of where we put those additional files (e.g. in the mif (ZIP) file).

 **![_thumbs_up_](./attachments/_thumbs_up_.svg){:height="16px" width="16px"} Pros:**

*   only 2 changes, one in db migration and one in the CDP module. 
*   even cheaper than Variant 1
*   CDP modules are self-contained and bring all that is needed. 
*   We do not need explicit versioning of CDP migration artifacts nor new UI elements in CU.
*   This mechanism might later be extended to core modules (as would be required to meet goal 2)

 **![_thumbs_down_](./attachments/_thumbs_down_.svg){:height="16px" width="16px"} Cons**

See also section [Questions](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=52498561) below.

  

### Variant 3 → [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert)create separate feature ticket (probably Epic)

This variant changes the DB-Migration tool completely.

*   The DB-Migration tool itself shall be part of the CU,
*   the rules, SQL scripts and Java code are included in each module (core as well as CDP).

  

The functionality for executing SQL scripts is included in the CU already. It is used when creating new database tables. The same functionality could be used for executing SQL upgrade scripts when modules are deployed. The CU needs to be enhanced to be able to execute the Java migration code from the DB-Migration tool too, as well understanding the XML rules.

When deploying a new module version, the CU has to check, which database version the module version needs. When it is higher than the current, a database migration has to be executed. The rules, SQL scripts and Java code for doing this, is part of each module. When deploying (an older) version of a module, that needs a database version that is smaller than the current, this must be forbidden, no downgrade to be allowed.

  

Note: It has to be discussed, whether the migration shall be done directly after uploading a new module version, or before the module is deployed, after clicking the deploy button. In the first case it would not be possible to revert the database changes, id a wrong module version was uploaded by mistake. Of course, a dialog could be added here, where the user has to confirm the migration, so accidentelly uploads and migration can be avoid.

 **![_thumbs_up_](./attachments/_thumbs_up_.svg){:height="16px" width="16px"} Pros:**

*   the database versioning and migration steps are completely separated from database migration core module and kept inside the modules.
*   in case of database migration only the belonging module has to be changed, no installer nor database migration tools needs to be changed
*   less database version management. The version management is only inside the module, no other file needs to be changed
*   The migration resources can be changed independently from an installer for all modules
*   the migration resources and configuration is under control of the module itself

 **![_thumbs_down_](./attachments/_thumbs_down_.svg){:height="16px" width="16px"} Cons:**

*   much work to do
    *   possibly not ready for SSMS 2.12
*   every module must be updated including the database migration tool

## Technical Considerations

### Variant 1

### Variant 2

### Variant 3

## Questions

Below is a list of questions to be addressed as a result of this requirements document:

| Question | Outcome |
| --- | --- |
| **Variant 1** |     |
| 1\. can CU manipulate the tools folder in the required way |     |
| 2\. will it be possible to manipulate the ssms-app-dbmigration.jar in the installation folder to add/overwrite migration classes? |     |
| 3\. will it be possible to add a clear information to the CU GUI that an upload of db migration files for the new module must be done ? |     |
| **Variant 2** |     |
| 1\. Is it possible to move complete historic database migration resources into the new concept or is it only possible to for cetain historic steps to be exected by using the existing concept (i.e the downgrad of 2.7 to 2.8 or other specific solutions which are currently not cleared) | We do not see any issue or risk here. |

## Some notes on SSMS-3 / k8s requirements and other existing enhancements

SSMS-3 uses basically the same ssms-app-dbmigration approach that SSMS-2 does. SSMS-3 installer based installation can principally be treated the same as SSMS-2 installations. I.e. any improvements done for SSMS-2 can be directly adopted to SSMS-3, as far as installer-based approach is concerned. There are some things to consider, when it comes to k8s based installations:  

*   k8s-based SSMS installations do not use installer. They are shipped as a set of docker images and helm charts. There are docker images for SSMS-MGT, SSMS-SVC, gossip-router (will be removed in a later step) to create the main containers, as well as one image with CU and DB-Migration to act as a so-called init-container. When an SSMS node is deployed (in k8s this is called a pod), it is based on two containers: One init-container that prepares SSMS (runs CU and probably db-migration) and either SSMS-MGT or SSMS-SVC image.
*   Docker images are chroot-like environment. I.e. from within a docker container, it looks as if there was a complete (linux) OS with all relevant folders. However, the folders are mapped to the image and in a way "read-only". Any file-changes are kept in memory. I.e. manipulating files "on disk" leads to higher memory usage. Therefore, it is discourage to change things like jar files (or war files), if it can be done otherwise. 
*   Because of this approach, SSMS is shipped as a complete image ...

## Not Doing