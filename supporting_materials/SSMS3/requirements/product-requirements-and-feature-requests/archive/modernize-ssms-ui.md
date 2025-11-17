# Modernize SSMS UI

|     |     |
| --- | --- |
| Target release |     |
| Epic |     |
| Document status | **PENDING** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer |     |
| Developers |     |
| QA  |     |

## Goals

*   Improve User Experience
*   Replace outdated UI frameworks
*   Separate UI part from SSMS core 
*   Prepare for supporting multi-tenancy ([SSMS Multi-Tenancy (discriminator approach based on SSMS 2.8)](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=11371202)) and partitioning. 

## Background and strategic fit

Current UI implementation of SSMS is based on JSF and Apache Trinidad. The latter one is out of support for years already. Hence the JSF version could not be updated as well. SSMS UI shall be moved to modern and supported frameworks to become future-proof. The situation yields the following two main aspects:

*   Customers complain about the poor UI. 
*   Major parts of the employed 3rd-party frameworks are not supported anymore. Because of incompatibilities, other components can also not be updated (JRE 11+, tomcat, ...)

**So basic goal of this project is to serve customer needs *and* make sure that SSMS is still maintainable. ** 

Current UI design feels old-fashioned and slow and has errors: 

*   Table-Views require to reload data from the database with almost each (partial) reload of the view. 
*   Modal dialogues for configuration (like adding a role) do not close when the user is done, so that any information about the conducted action can be displayed in the dialogue itself. It would be more intuitive to close the dialogue and show information in the main view. 
*   It is not possible to directly navigate to the required views / It is not possible to bookmark URLs. 
*   Tabbed browsing is not supported: If you one view in one browser tab and then another view in another browser tab, reloading the first tab would show the view of the second. 
*   Concurrent access is buggy, especially when things are deleted. E.g. Select a list of users (table view shows 25 users). Delete the first user of the list but from a *different session*  (e.g. login with different browser). Now delete the first (same) user from the first browser / view. This will in fact delete the second user in the list. (The problem is that you would delete the first user in the list by means of an auto-generated row number in the view. When you click delete, SSMS would fetch the user list from the database again. As you've deleted the first user already, you would now delete the first user from the new list.)
*   UI design is not prepared for working with millions of users / devices / entities. Currently, the UI concept is based on using "table views" with the following restrictions:
    *   It would show 25 items from the query result per page and allows for paging.  This might be quite meaningless, if there were 10 million users in the database. 
    *   Each paging triggers execution of the database query.
    *   The maximum number of items fetched from the database is restricted to 4000 entries max (default config), because of possible performance issues. 
    *   The "advanced search" allows for specifying bad performing queries that would be executed concurrently with any other access on the database (like ASM device sessions). 
    *   Searches cannot be bookmarked / saved
    *   We had to (partially) implement artificial restrictions for the default search filters to not trigger too expensive queries just by opening a view (e.g. search for all users).

Current UI design supports one SSMS cluster at the moment. With the introduction of SSMS-partitioning, where user data is spread over several partitions, this does not work out anymore. Here it would be better to have a central UI that can interact transparently with the different partitions. 

## On Architecture aspects

### API

Separating UI components from the SSMS core will require a suitable API. Originally, the Management-SOAP API had been developed so that customers / partners could implement an own UI component based on it or integrate functionality into their own UIs. However, the SOAP-UI is most likely not suitable for UI integration because of the following issues: 

*   No pagination support: The SOAP UI will not limit the result set like it is done in the UI. Yet, it does not allow for pagination. This might lead to too expensive database queries. 
*   It is not feature-complete: Not all functions of the current UI are available over SOAP-API. 
*   One would expect that REST-APIs are better for integrating UIs nowadays. 

This basically means, that also the API has to be revisited and maybe rewritten from scratch. **We need to find good balance here between rewriting API and timeline of the project.** It might be an option to only replace most important parts first and use a hybrid approach. This needs to be discussed!

### Modules

SSMS is composted of modules (core modules like KERNEL, SVM, ASM, SecOVID, ... as well as custom specific modules like FCM or VIK. Modules may also enrich entities of other modules along their dependency relation ships. E.g. SecOVID will add OTP-Tokens that belong to users, which are entities in the scope of the KERNEL module. ASM will add AST-devices, which are entities in the scope of the KERNEL module. The concept needs to support this fact. 

### CQRS

It seems beneficial to more clearly separate read and write access, especially when it comes expensive database queries in the course of searches. It should be checked, whether going for the pattern "Command Query Responsibility Segregation" would be helpful. 

E.g. instead of executing queries on the relational database, it could be an option that SSMS core creates events that are delivered into a document database with full-text search capabilities. In this case, SSMS would handle Command responsibility and emit events for changed data. The view representation (UI) as well as searches could then be based on a replica of the (required) data. This would even allow for one search field, where you could enter a string and would see different types of entities matching that string (users, devices, tokens, ...). Executing changes would again be done via the API of the SSMS, which remains master of the data. 

### Cloud

Architecture needs to be cloud ready. At the moment, KOBIL has still some "small" installations (10-100 users in the database). Strategy is to move all those small customers over to cloud-based Security as a Service concept. 

## Assumptions

*   The current SSMS UI defines the available functions in the UI. It is assumed that the re-design offers the same functionality at least. Any deviations from this assumption need to be explicitly put to the requirements   
    (e.g. you are currently able to define inefficient SQL queries using advanced search. It might be required to reduce the possibilities in advanced search to avoid this.)
*   SSMS modularization is supported. 

## Requirements

| #   | Title | User Story | Importance | Notes |
| --- | --- | --- | --- | --- |
| 1   |     |     |     |     |
| 2   |     |     |     |     |

## **User interaction and design**

## Questions

Below is a list of questions to be addressed as a result of this requirements document:

| Question | Outcome |
| --- | --- |
| What are the mostly used views? |     |
| How should navigation be like, especially if you open a new view to show details / offer detailed functions on the selected item? |     |
| What is the most required fields per view, what could be hidden in detailed views? |     |
| Should we add a search by functionality? |     |

## Next Steps

*   R&A prepares UI vision (navigation, search, ...)
*   [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Start survey with our customers on how they currently use SSMS UI at the moment and where they see pain points. (Please try to find relations between screens, something like: to get the possibility to lock/unlock devices on users screen)
*   [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) Create slim project for tracking progress and worklogs. 

## Not Doing

*   We are not "just" beautifying SSMS,we really want to come to a good architecture that provides excellent access to the functionality for our customers. 
*   Design is not meant to be used from mobile devices (small form factors). 

### Propositions for new Architecture 

  

#### new Architecture: 

![](./attachments/SSMS-Main_v2.png)

  

## **UI screens and mockups**

## **Dashboard** 

Useful links:

[https://ourcodeworld.com/articles/read/678/top-7-best-free-angular-2-admin-templates](https://ourcodeworld.com/articles/read/678/top-7-best-free-angular-2-admin-templates)

### Presentation of Modern UI in PDF with the possibility to use links there to demonstrate functionality and screens.

Version: 3

[ModernUI-Mockups-v3.pdf](./attachments/ModernUI-Mockups-v3.pdf)

Version: 2

[ModernUI-Mockups-v2.pdf](./attachments/ModernUI-Mockups-v2.pdf)

### Mockups

![](./attachments/users-v2@2x.png)

![](./attachments/user-details@2x.png)

  

## **Useful information: ** 

[Analysis and preparation of architecture for new concept of UI](https://documentation.kobil.com/jira/browse/SSMSUIC-4)