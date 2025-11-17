# Technical architecture of tenant scopes in SSMS multi-tenancy

# Motivation

The general approach to implement multi tenancy in SSMS is that of shared-schema. While data separation on database level is achieved by means of tenant discriminators, the burden to make sure that *processing* that data is always done in the context of the correct tenant is on the application developer: Potentially, the application has access to all data of all tenants. 

This document evolved from the concrete implementation that was chosen for the initial implementation of SSMS multi-tenancy, from the refactoring in the course of   [![]($iconUrl)

MUL-407](https://documentation.kobil.com/jira/browse/MUL-407?src=confmacro) - ( ![]($statusIcon)

 )  and from the follow-up discussion we had on 02-20-2020. 

This document *defines*  how the technical architecture and implementation shall be done and provides guidance on how to use it. 

# Definitions of terms

"Tenant information" refers to the data that belongs to a tenant and is technically required for processing data in the context of a tenant. At the moment, this is `UUID ksTenantId`  and `String tenantId` .

"Current tenant" defines the tenant in which scope application logic shall be executed. The current tenant is determined on inbound access to the SSMS and transparently provided to the application logic. 

# Classes and managed beans

## TenantContext (request scope)

`TenantContext`  is a managed, request-scoped bean and represents the tenant information of the tenant that is in the current scope, the application shall be executed in. Whenever you write multi-tenant aware application logic (this is the 99%-case), you must inject `TenantContext` to get the currently valid tenant information. 

This code is then also independent from whether there is a session scope or not: The `TenantContext`  will either already contain the tenant information or delegate to the respective session scope (→ `TenantSessionContext)`. 

> [!WARNING]
> All application code that requires current tenant information must use `TenantContext` to acquire it. This application scope is multi-tenant aware.

## TenantSessionContext (session scope)

`TenantSessionContext`  is a manged, session-scoped bean and represents the tenant information that is attached to a session. This bean will only be available, when there is a session scope and the tenant information cannot be determined on a per request basis. This bean must not be injected in application scope unless for the following two situations: 

1.  Inside the `TenantContext` : Here it is used, in case the tenantId has not been determined on a per request basis, so acquiring tenant information is delegated to the session context, if there is a session context. 
2.  For session based access to the SSMS, where the tenant context can only be determined in the course of session initialization (i.e. it is not available on subsequent requests in the same session). This is currently only the case for SSMS UI. In this case tenant information is stored in this session-scoped bean.

> [!WARNING]
> There must be a real reason falling into one of the two above-mentioned reasons for injecting `TenantSessionContext.` Unless we find good means in CDI / WELD / Java to protect this class from wrong usage, injections of this class must be carefully reviewed.

  

## MasterTenant (application scope)

`MasterTenant`  is a managed, application-scoped bean and represents the master tenant. Whenever application developer writes code that will always be executed in the scope of the master tenant, `MasterTenant` can be injected to get respective tenant information. I.e. the logic, you are writing, is exclusively dedicated to the master tenant. Please note the section about "switching tenants", when you want to use multi-tenant aware logic.

## TenantManager (application scope)

`TenantManager`  is a manged, application-scoped bean that is supposed to represent (business) logic functions that are consumed by the two representation layers SSMS-UI (`KernelTenantBean`) and SOAP (`KernelManagementWs`). Database access that is also relevant for SVC-nodes, shall be consumed from `KernelTenantLogic` .

Database access that is exclusive for MGT-nodes (e.g. for adding a tenant) can either be put in this bean (for simplicity) or in a separate "db-layer" bean in kernel-mgt (for layering purposes). Please refer to Section [Layers And Communication](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=36284249) for a complete discussion of the matter. However, implementation shall be consistent with the decision that is taken here. If there is a separate "db-layer" bean in kernel-mgt, all relevant, mgt-only database access functions must be implemented there. I.e. do not mix both approaches. 

## KernelTenantLogic (application scope)

`KernelTenantLogic` is a managed, application-scoped bean that is mainly encapsulating database access to `kernel_tenant` relation as well as respective logic. It provides functionality to SVC- and MGT\_nodes and is located in kernel-logic sub-module. Because of this, it shall not contain database accesses that require the database permissions, only mgt-database-user would have. 

## KernelTenantMgtLogic (application scope; optional)

`KernelTenantMgtLogic` is an optional, managed, application-scoped bean. As discussed in Section [MasterTenant](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=36284249): If there shall be a separate class for encapsulating mgt-only database access, this is the bean to go for. 

# Layers and communication

In current design of SSMS, only two layers are distinguished: Presentation-Layer and Logic-Layer. However, at some places logic layer is de-facto sub-divided to separate database-access layer from the logic functions, at others not. Another relevant aspect is that of "mgt", "svc" and "logic" sub modules: SVC nodes usually have less permissions when accessing the database. So database access, that would generally not work with "svc" permissions, should be located in "-mgt" sub-module. Logic that shall be consumed by "mgt" and "svc" functions, shall be located in "-logic" sub-modules. 

In the concrete case, the question is whether to have a separate database-access bean encapsulating mgt-only database access to kernel\_tenant (i.e. `KernelTenantMgtLogic`) or not. Approach can be pragmatic here: If it makes sense / pays out to have that separation: Go for it. But there no need to do this separation "just to have it". I.e. the separation should not lead to that more or less all functional aspects of `KernelManager` are moved to `KernelTenantMgtLogic,`making `KernelManager` something like an empty stub.

![](./attachments/image2020-2-20_14-29-4.png)