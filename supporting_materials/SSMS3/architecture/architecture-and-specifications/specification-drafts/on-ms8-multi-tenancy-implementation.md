# On MS8 Multi-Tenancy Implementation

AST Protocol

*   In doPost of ASMServlet retrieves the tenantId from the request as a query parameter with Constants.TENANT\_ID ("ksTenantId")
    *   Single-Tenant apps, the "?ksTenantId=<tenantName>" is already part of sdk\_config.xml (I.e. SSMS provides respective URLs already)
    *   In OneAppForAll apps, the app (or SDK) appends this parameter (needs to be checked from client team)  
          
        
*   DeviceHello contains thesessionkey part 1 (created from SDK) encrypted with the ASM-CA privatekey. In OneAppForAll, this is the master's ASM-CA pub key. The protocol implementation would then try to decrypt with the tenant's ASM CA pub key. If this fails, it would try the master's ASM-CA pub key, assuming that a OneAppForAll-App tries to connect. 
    *   Case: User A of Subtenant SUB comes in (DeviceHello)
        *   App encrypts sessionKey with the AsmCa-PublicKey of the **Master-Tenant**
        *   SSMS will try decrypt with **sub** tenant's AsmCa-PublicKey and **fail**
        *   SSMS 2.7: If this fails, try out AsmCa-PublicKey of **MasterTenant**
        *   If this succeeds, App communication is established + SSMS knows that it is a OneAppForAllApp.
*   Certificate hiearchie (→ **Nothing to change in SSMS-MultiTenancy**)
    *   There had been an TenantSSMSCA certificate, which was only used for issuing SSL client certificates for operators and not for the AST protocol
    *   Each tenant's ASM-CA is derived from SSMS-CA directly and stored in the tenant's schema (aka with the tenant's ID)
    *   The sdk\_config.xml contains SSMS-CA and ASM-CA of that tenant (in OneAppForAll-case this is the ASM-CA of the master)  
          
          
        
*   Versions and Versionupdates for OneAppForAll
    *   Versions and Version-Updates are defined in Master and marked as "inheritable". Version-Updates must not be bound to groups, because master does not see all groups of a tenant.
    *   Inheritable Versions and Versionupdates are copied into each sub-tenant's schema. 
    *   From the sub-tenants perspective, version and version update checks are performed as usual, as they see the copies of the required versions. 

OneAppForAll App Version could not be edited as Not OneAppForAll.

Non OneAppForAll App Version can be edited as OneAppForAll.

  

[Redimine #52782](https://kred01.kobil.com/issues/52782) contains details and issues of inheritable version

MS8 Source-code can be found here: 

ASM [http://svn.flexsecure.local/svn/ssms/branches/asm-2.0](http://svn.flexsecure.local/svn/ssms/branches/asm-2.0)

KERNEL [http://svn.flexsecure.local/svn/ssms/branches/kernel-2.0](http://svn.flexsecure.local/svn/ssms/branches/kernel-2.0)

...