# Multi-tenancy support in KOBIL SSMS

This document describes purpose and usage of the feature "multi-tenancy" in the KOBIL Smart Security Management Server. It addresses the System Administrator, who operates the SSMS cluster and the Tenant Administrator, who manages service configuration in the scope of a specific tenant. Additionally, it shows how to use the new feature "OneAppForAll", which allows for managing AST-enabled App Versions that are available to all users of all tenants in the system.

# Introduction

Smart Security Management Server, version 3.0, introduces the feature Multi-Tenancy as one of its main features. The document at hand describes relevant changes compared to previous versions of the SSMS. 

The Multi-tenancy feature allows the an SSMS cluster to function as a container for multiple, distinct SSMS instances (tenants). Each such SSMS instance in principle acts as if it was a separately installed SSMS. 

Each multi-tenant SSMS contains one special tenant, the so-called master tenant. The master tenant is installed automatically when installing SSMS. Each subsequently added tenant is referred to as sub-tenant. Besides offering all the capabilities of a sub-tenant, the master tenant also provides access to system-wide configuration. 

Multi-tenancy is realized following the "shared schema" approach: The data of all tenants is organized in one database schema, whereby each piece of information is associated to the respective tenant by means of a unique identifier. 

The document addresses three types of actors and the use cases, they are involved in: 

*   The System Administrator operates the entire system, comprised of an SSMS cluster that hosts one or more tenants. This includes selecting and updating SSMS modules, and configuring the system-wide aspects of the module.   
    The System Administrator has the role SUPER\_ADMIN of the master tenant.
*   The Tenant Administrator manages relevant aspects of one tenant. This involves configuring the modules as required by the Application Developer.  
    The Tenant Administrator has the role SUPER\_ADMIN of the respective tenant.
*   The Application Developer integrates applications using the APIs provided by the SSMS. The Application Developer acts in the scope of one tenant.   
    The Application Developer is not necessarily assigned to a role in SSMS, but might be assigned to any (custom defined) role, when it needs to access SSMS-MGT APIs. 

System Administrator also acts as the Tenant Administrator of the so-called master tenant. 

## Affected Use Cases

![](./attachments/image2019-12-27_14-20-21.png)

  

The System Administrator deploys the SSMS system and manages it. Managing the SSMS system also includes the functions to enroll new tenants as well as to close down existing ones. 

The Tenant Administrator receives initial credentials from the System Administrator for a newly enrolled tenant. Likewise, the Tenant Administrator has to give approval, when the tenant shall be closed down. The Tenant Administrator can now basically manage the tenant, as if he is using a single-tenant installation, like creating new users and managing App Versions. However, system specific settings, like URLs or ports, are maintained by the System Administrator and not available per tenant. 

## Database Layer

The core of the feature is basically to provide all functionality of the previous SSMS versions in the scope of different tenants, so that services can be provided to different customers based on one SSMS cluster. Data separation is achieved by discriminating data with an tenantId with each relation in the database (shared-schema approach). Likewise, accesses to the SSMS's APIs are discriminated based on the provided credentials. 

> [!NOTE]
> *   [Introduction](#introduction)
>     *   [Affected Use Cases](#affected-use-cases)
>     *   [Database Layer](#database-layer)
> *   [Overview](#overview)
> *   [Deploying the SSMS](#deploying-the-ssms)
>     *   [Configuration Utility](#configuration-utility)
> *   [Accessing the SSMS](#accessing-the-ssms)
>     *   [User Interface](#user-interface)
> *   [Managing Tenants](#managing-tenants)
>     *   [Information and Life-cycle of Tenants](#information-and-life-cycle-of-tenants)
>     *   [Adding a tenant](#adding-a-tenant)
>     *   [Removing a Tenant](#removing-a-tenant)
>     *   [Editing a Tenant](#editing-a-tenant)
>     *   [System Settings](#system-settings)
> *   [Shared Tenants](#shared-tenants)
> *   [Accessing SSMS APIs](#accessing-ssms-apis)
>     *   [Management SOAP and REST APIs](#management-soap-and-rest-apis)
>     *   [Services SOAP and REST APIs](#services-soap-and-rest-apis)
>     *   [Special APIs](#special-apis)
>         *   [AST protocol](#ast-protocol)
>         *   [Anonymous Activation](#anonymous-activation)
>         *   [ABS-Sync API](#abs-sync-api)
> *   [Feature OneAppForAll](#feature-oneappforall)
>     *   [Creating OneAppForAll versions](#creating-oneappforall-versions)
>     *   [Assigning Version Updates](#assigning-version-updates)

# Overview

# Deploying the SSMS 

Creating a fresh SSMS installation works the same way as before and will lead to an SSMS cluster with one specific tenant, the so called master tenant. The "SuperAdmin" credentials created during installation yield permissions for the System Administrator as well as for the Tenant Administrator of the master tenant. When upgrading from an existent (single-tenant) SSMS, all existing users, devices and configurations will be allocated in the master tenant as well. 

The SSMS cluster will service requests for all tenants in the system (shared resources). Please make sure that the system is sufficiently sized, so that it can handle the combined load of all tenants that it will service. 

## Configuration Utility

![](./attachments/image2019-12-27_15-2-29.png)

Almost all settings that you make in SSMS Configuration Utility are system settings and will affect all tenants. These are

*   The database configuration due to the shared-schema approach (View "Database") 
*   License and SSMS-CA certificate (View "Certificates")
*   Node, Connection Pool and connector settings (View "Connections")
*   Installed Module versions (View "Modules")
*   SSL key stores and Registration Node settings (View "Deploy") 

There are two exceptions: 

*   The "SSMS Administrator SSL Client Certificate" (View "Database") provides access credentials for the master tenant in the role SUPER\_ADMIN that allows one to act as the System Administrator.
*   The "Advanced settings" that can be configured in view "Deploy" consist of system settings as well as tenant-specific settings for master. Please refer to Section [Multi-tenancy support in KOBIL SSMS#System Settings](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25783073) for a list of all settings belonging to this category.  
      
    

> [!CAUTION]
> Please note that deploying, starting and stopping an SSMS node will always affect all tenants in the system.

# Accessing the SSMS

## User Interface

When you log on to the SSMS user interface (https://your.ssms.server:8443/ssms-gui using certificate-based TLS-Client-Authentication, the system will automatically resolve your certificate to the correct tenant. 

![](./attachments/image2020-4-20_16-34-48.png)

> [!INFO]
> The tenant's name, 'ssmsmttest' in the example, appears in the upper right corner as well as in the text area of the starting screen (1). "(MASTER)" signals that this tenant is the Master Tenant.
> The new button 'Login As' (2) allows for switching between tenants in certain circumstances. Refer to explanation of shared tenants.
> The two new buttons (3) allow for suspending and resuming a tenant. A suspended tenant will not answer any API requests on services nodes, but can access Management GUI & SOAP APIs. Here, Management REST/ABSSync cannot be accessible with Suspended and passive Tenant.

When you log on to the SSMS user interface using username and password, you additionally need to provide the tenant name in the dialog.

![Login Dialog SSMS UI](./attachments/image2019-12-27_15-41-16.png)

# Managing Tenants

![](./attachments/image2020-4-20_16-45-57.png)

Log-on in the scope of the master tenant and navigate to the new view 'Tenants' (1). The view will show you all available tenants in the system. You can use the Search field to filter the table for tenant-Ids. The Advanced Search additionally offers you the possibility  to filter for the internal Tenant-ID (UUID-format).  

Additionally, you can add new tenants (3) as well as delete selected tenants (4).

You can acquire statistic information over all tenants (5).   

For each tenant there are special actions (6) that allow you to get statistic information about the tenant, edit tenant information and download the access credentials for the tenant.

## Information and Life-cycle of Tenants

Each tenant in SSMS as an internally used unique Tenant-ID in UUID format. This ID is created, when the tenant is added, and cannot be changed afterwards. The (external) Tenant Id provides the unique name of the tenant, as it is used in all external access (e.g. when providing the tenant Id in the SSMS Login dialog). The Tenant Id can be changed, except for MASTER, as long as it is unique throughout the system. 

'Status' refers to the life-cycle status of a tenant:

| Status | Description |
| --- | --- |
| ACTIVE | Tenants in this state are active and provide services. <br><br>System Administrator can start the deletion process by selecting a tenant and clicking on 'Delete Tenant' (4). |
| DELETE\_REQUEST | System Administrator started deletion process of a tenant. The tenant is still providing services, until the Tenant Operator accepts deletion. <br><br>If Tenant Administrator accepts deletion, state will transition to DELETED. If he declines, state transitions to DELETE\_REQUEST\_DECLINE.  <br><br>The System Administrator can cancel the deletion process, by selecting the tenant and clicking on 'Activate Tenant' (4). This brings the tenant back into state ACTIVE. |
| INACTIVE | Tenants in this state appear to extern, as if they were deleted. However, no data has been deleted in this state and the tenant to not loose data. |

![](./attachments/image2020-4-20_16-51-18.png)

## Adding a tenant

When adding a tenant, a dialog appears where you need specify required information. 

![](./attachments/image2020-1-6_15-32-31.png)

The items of (1) relate to the actual tenant that shall be created. 

*   The Tenant Id must names the tenant and must be unique within the SSMS installation. The Tenant Id will be used on any external access to the SSMS to discriminate the tenant. One example has been shown in the login dialog. As users may have to enter the Tenant Id, it is recommended to use names that are easy to remember and spell. 
*   The "shared tenant" regulates access from the master tenant. Any operator role in the master tenant (System administrator) is able to switch to each tenant in UI, that has the "shared tenant" option activated, i.e. can manage the sub-tenant as well. 
    
*   The "default tenant" option can only be active for one tenant at the same time. When accessing SSMS APIs without providing a tenantId during login (except for UI), access will be routed to the designated default tenant. This reduces integration effort, when updating from an existing single-tenant installation. Existing apps and backend integrations can be routed to the correct tenant without having to change them.  
    
    > [!INFO]
    > Please note that the option is not available, when another tenant is already selected as default tenant.
    

When creating a tenant, an internal UUID for that tenant is created as well, as can be seen in the tenant view. This UUID is for internal purposes only and cannot be changed.  The items of (2), except for the phone number, at first have the same the same meaning as in the respective dialog for creating an operator: They are used to create the operator certificate and provide additional information (e-mail address) to be stored with the credentials. However, the e-mail address and also the phone number are stored with for tenant as contact information as well.  

## Removing a Tenant

Removing a tenant involves the Tenant Operator as well as shown in the tenant life-cycle definition. Firstly, the System Administrator needs to mark a tenant as to-be-deleted.

The tenant administrator will then see a deletion request, which he needs to approve. Until approval, the tenant will remain active. 

![](./attachments/image2020-4-20_17-21-49.png)

  

> [!WARNING]
> The tenant will only be marked as inactive and no data is deleted from the database. The tenant can be activated again any time.

## Editing a Tenant

In the edit dialog, you can change the Tenant ID, the "shared tenant" property as well as the contact information for the tenant (e-mail and phone number). If no other tenant is configured as default tenant, you can now also configure this tenant to become default tenant.

> [!INFO]
> While the e-mail address in the "add tenant" dialog was also used for the SUPER\_ADMIN operator of the created tenant, the "edit tenant" dialog will only change the e-mail address defined for the tenant itself and will not change the SUPER\_ADMIN's e-mail address. Please use the function "edit operator", if you want to change an operator's e-mail address.

> [!WARNING]
> Please note that external access from clients to the SSMS will use the Tenant ID to reference the tenant. When you rename a tenant, this needs to be changed in the clients as well. This would especially require to update existing AST-Apps.

## System Settings

System settings affect all tenants of an SSMS cluster. System settings can exist for all modules and will be part of the respective Advanced Settings. They will only be visible and editable for the system administrator when being in the scope of the master tenant.

Current system settings are, these can be changed in upcoming version, consider this as an exmple:

**Module KERNEL: ** 

*   Log Level
    
*   Additional Loggers
    
*   Cluster Registration Port
    
*   Cluster Communication Port
    
*   Active MQ Server Port
    
*   Cluster Name
    
*   Cluster Response Timeout
    
*   Cluster Startup Retry Delay
    
*   Http Proxy Host
    
*   Http Proxy Port
    
*   Http Non Proxy Hosts
*   Monitoring Statistc Interval
*   Monitoring History
*   Diagnostics Max File Size

*   Special Variables
*   Trace Exporter
*   Trace Sampler
*   Trace Exporter Url
*   Probability
*   Urls Address Book Server
*   Address Book Certificate Ignore
*   Address Book Task Handlers
*   Address Book Task Accept Count
    
*   Address Book Idle Connection Timeout
*   Address Book User Name
*   Address Book Password
*   Address Book Timeout Connect
*   Address Book Timeout Read

*   Riak Bucket Type
*   Riak Connection Timeout
*   Riak Idle Connection Timeout
*   Riak User Name
*   Riak Password

**Module ASM** 

*   Report To File
*   Report Buffer Size
*   Maximum Reports To Store At Once
*   Report Storage Time
*   Report Inster Statement Maximum Length
*   Trace Reporting
*   Identity Access Management Connection Timeout
*   Identity Access Management Read Timeout
*   Identity Access Management Max Connections Per Route
*   Identity Access Management Max Total Connections
*   Retrieve IAM Token for AST Timeout

Managing a Sub-tenant

Managing a sub-tenant is almost the same as managing an exclusively installed SSMS with the following additions and changes:

*   The new view "Tenant Delete Request" shows pending deletion requests and gives the possibility to approve or reject such requests. 
*   The Advanced Settings views of Sub Tenant will **not** show configuration parameters belonging to System Settings(Master Tenant Settings); It will only show settings related to sub-Tenant and it can only be changed by the System Administrator.

# Shared Tenants

The System Administrator can mark a tenant as shared in the "Add Tenant" or the "Edit Tenant" dialog. An Operator of the Master Tenant can switch to any shared tenant using the link "Login As" on the right side of the navigation bar. This allows the operator to act in his role on the data of the selected tenant. 

> [!INFO]
> Please note that this feature is not available for roles that are restricted to a subset of the users. Operators having this role will not be allowed to switch tenants.

# Accessing SSMS APIs

Application Developers integrate applications with the SSMS through SSMS APIs. The APIs are mainly provided as SOAP services. Besides this some SSMS modules offers REST APIs for special types of integration. Main distinction comes from the node type that offers: APIs of Management-Nodes generally require an Operator to authenticate the request. Services-Nodes require authentication with the credentials defined in the "Portal Services" view. 

## Management SOAP and REST APIs

Authentication to Management SOAP and REST APIs can either be done by using certificate based TLS Client Authentication or by employing BasicAuth. 

*   When using TLS Client Authentication, SSMS will automatically map the certificate to the corresponding operator and tenant. The API function is executed with the permissions of this operator and within the scope of the tenant. 
*   When using BasicAuth, the user needs to be specified in the shape `userId@tenantId`.  
    The operator "SuperAdmin" in the tenant Master using the password '123456' would therefore provide the base64 encoded value of `SuperAdmin@MASTER:123456` as authorization header, i.e.

```
Authorization: Basic U3VwZXJBZG1pbkBNQVNURVI6MTIzNDU2
```

  

> [!INFO]
> Any API access, where the `@tenantId` is omitted, will be directed to the designated default tenant. This provides backwards compatibility for SSMS integrations that had been implemented with Single-Tenant SSMS.   
> However, it is recommended to use `userId@tenantId`  for any newly developed or updated integration.

## Services SOAP and REST APIs

Access to Services SOAP and REST APIs is always authenticated using BasicAuth. The user needs to be specified in the shape `userId@tenantId`.  The portal "portal" in the tenant "sub" using the password '654321' would therefore provide the base64 encoded value of  `portal@sub:654321`  as authorization header, i.e.

```
Authorization: Basic cG9ydGFsQHN1Yjo2NTQzMjE=
```

## Special APIs

### AST protocol

The module ASM provide endpoints for the AST-Protocol. For these endpoints, the `tenantId`  is discriminated by providing the URL parameter "{{?ksTenantId=yourTenantId}}". The `tenantId`  is added by the AST-SDK as required.

*   If the SSMS cannot resolve the discriminator, it will answer with http status code `FORBIDDEN (403)` .
*   If the `tenantId`  discriminator is not present, SSMS will handover the request to the default tenant. If no default tenant is defined, SSMS responds with http status code `FORBIDDEN (403).`

### Anonymous Activation

SSMS module ASM provides a REST interface for activating apps to anonymous users:

```
https://your.ssms.server/ssms-services/rest/asm/_createAnonymousActivation
https://your.ssms.server/ssms-services/rest/asm/_deleteAnonymousActivation
```

In contrast to other REST functions provided on a services node, this REST API is available on port 443 so that apps can integrate with it. Authentication credentials can be individually defined for each tenant in Administration → Advanced Settings with the properties "Username For RESTServices" and "Password For RESTServices". 

Access to this API is always authenticated using BasicAuth. The user needs to be specified in the shape `usernameForRESTServices@``tenantId`.  The rest user "rest" in the tenant "sub" using the password 'rest' would therefore provide the base64 encoded value of  `rest@sub:rest`  as authorization header, i.e.

```
Authorization: Basic cmVzdEBzdWI6cmVzdA==
```

### ABS-Sync API

Kernel module offers an API to synchronize users, lists and affiliations with the mPower system. The endpoints are:

```
https://your.ssms.server/ssms-services/rest/kernel/absSync/users/{tenantId}/{userId}
https://your.ssms.server/ssms-services/rest/kernel/absSync/lists/{tenantId}/{listId}
```

Access to this API is always authenticated using BasicAuth. Although the tenantId is also provided as a Path variable of the URL, it is still necessary specify the user in the shape `usernameForRESTServices@``tenantId`.  The rest user "rest" in the tenant "sub" using the password 'rest' would therefore provide the base64 encoded value of  `rest@sub:rest`  as authorization header, i.e.

```
Authorization: Basic cmVzdEBzdWI6cmVzdA==
```

# Feature OneAppForAll

Managing the life-cycle of App versions is an important task, when using DIGITANIUM or mPower products. This includes provisioning of the apps via the respective app stores (mobile platforms) or download (desktop platforms) and keeping them up to date with respect to security or bug fixes and possibly new features.  

The feature OneAppForAll allows for delegating this task to the master tenant, while the apps can be used by any other tenant in the system.

## Creating OneAppForAll versions

The Operator of the master tenant, who has the permission `ASM_APP_VERSIONS_MANAGE`, can mark a version as "One App For All" in the Add Version dialog (1). 

![](./attachments/image2020-1-14_11-9-34.png)

This version will then be also be available to users of the other tenants. 

> [!WARNING]
> Please note that "One App For All" version will always be available to *all* tenants.

Registration needs to be done using an App Registration User in the master tenant, as this task belongs to the life-cycle management of the app. All properties of the version including "Disable Integrity Check" affect usage in all tenants. 

"OneAppForAll" versions are shown in the App Versions view and are marked as such in the column "One App For All". 

> [!WARNING]
> Please note that it is not possible to change the "OneAppForAll" property of an existing app version. The respective field will be greyed out in the Edit Version Dialog.
> However, it is possible to add a new version as an update that changes the behavior. In the example (1) version 0.0.3 introduces the "OneAppForAll" property and version 0.0.4 reverts it again.
> ![](./attachments/image2020-1-14_12-2-43.png)
> As such an update would also be provided to users of sub-tenants via the app stores, *reverting* the "OneAppForAll" property should be handled with care!

"OneAppForAll" versions are also shown in the App Versions view in the scope of a sub-tenant, but as read-only. Operators of the sub-tenant cannot modify or delete such versions. 

## Assigning Version Updates

Version update management allows control over when an available app update is shown to all or a group of users and when the update becomes mandatory. This can be managed individually per tenant in the view Version Update Assignment. 

> [!WARNING]
> While it is the responsibility of each tenant to plan version updates for their users, master tenant can chose to *lock* a version. This would immediately lock out any user of any tenant using this app version and enforce a mandatory update to a newer version, if defined.

Activating an app with a OneAppForAll version

Respective apps can be activated by any user of any client. 

A user of a sub-tenant can activate such an app by providing the  `tenantId`    and a valid activation code  in the app activation dialog. All user related data, including the device certificate, is kept in the scope of the sub-tenant.  

  

* * *