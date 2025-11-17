# Supporting Migros Bank VDI-Clients / enabling Multi-UDID in SSMS

|     |     |
| --- | --- |
| Target release | SSMS 3.x & 2.12 |
| Epic |     |
| Document status | **FINAL** |
| Document owner | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) |
| Designer | [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) [Markus Tak](https://documentation.kobil.com/confluence/display/~tak)  |
| Developers | SSMS team |
| QA  |     |

**VDI Requirement has been dropped by Migros Bank on August 26th 2022! All activities should be stopped immediately. **  

# Motivation & Problem Description

We are currently facing the following situation: 

*   Migros Bank plans to introduce so called VDI-Clients for their employees replacing physical laptops / desktop PCs. A VDI-Client basically offers a Windows based machine to the user based on virtualization technologies. This is not supported by our AST-Clients:
    *   Device Binding parameter may very depending on which virtualized machine is provisioned to a user on login. 
    *   Device Binding parameter will be the same for different users, when they receive the same machine.
*   AST-Clients already report with RISK bits that a client runs on a virtualized environment, e.g. the "Emulator" Risk Bit. In this specific case, we observed the "Emulator (71) (2)" risk on a Migros Bank VDI work place   
    See [KOBIL - Smart Security Management Server](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=23561890) for details on Risk Bits
*   We have implemented first steps for a new feature called "Multi-UDID". In this approach, AST clients provide a set of differently acquired device binding parameters instead of only one (which is still there in first place of that set). SSMS would store the whole set to the database, but validation has not changed: Only the first parameter is verified resulting in the same behavior as before. However, this mechanism could help us with solving the issue, as the 2nd device binding parameter is fully under control of KOBIL *and* not affected by virtualization issues mentioned before.   
    **However, tests on TSE01 showed that neither of the SDKs (MS8b and MC-SDK) already sends more than one UDID parameter!** See refrence file from TSE01: [SVC\_LOG\_HashUDID.txt](https://documentation.kobil.com/confluence/download/attachments/101420781/SVC_LOG_HashUDID.txt?version=1&modificationDate=1656335816000&api=v2)
*   For this specific Migros Bank case, we need Windows-MS8b (TWV Client) and Windows Approval App (MC-SDK based)
*   clarified with [Özgür Koyun](https://documentation.kobil.com/confluence/display/~oezguer.koyun) : it shall be a feature specifically for MB but not affecting the standard product (e.g. hidden switch or similar).
*   We need it for SSMS 2.12 and 3.x since it affects lifetime of both old and new (ngAuth) landscape. Therefore we can scratch out "Approach 2" below. However we have to think about "forward compatibility" of that custom feature once MB moves to towards Maverick. Ideally they should then use the normal MultiUDID feature

# Approach 1: Use 2nd device binding parameter *only* for VDI-Clients

The idea here is to not use full possibilities of Multi-UDID feature (which could then be brought with Maverick instead. I.e. the idea is to only go for 2nd device binding parameter, when we face such a VDI client, but go for 1st parameter in all other cases. 

We shall detect the VDI client by the following means:

*   Presence of Risk Bit "Emulator (71) (2)"
*   Platform ("CLIENT\_TYPE ") \= Windows
*   Client IP address matches a specific IP range ~~  
    ~~We might use the "X-Forwarded-For" header to identify it, see [https://stackoverflow.com/questions/48103673/how-to-log-client-ip-and-x-forwarded-for-ip-in-tomcat-access-log](https://stackoverflow.com/questions/48103673/how-to-log-client-ip-and-x-forwarded-for-ip-in-tomcat-access-log)  
    unclear if such "private" IP ranges are specific enough

Input from Pascal Westermann (MB) per Mail 1.7.2022:

```
In unserem Test hat sich gezeigt, dass der SSMS nach dem Kontaktieren im Header unter (ASM  x-forwarded-for=) die externe Adresse unserer Proxyserver eingetragen hat. Nach unserer Einschätzung wäre dies aus Security-Sicht eine geeignete Metrik zur Bestimmung, woher der Traffic stammt. Natürlich könnten wir diese Metrik mit einer weiteren Abfrage in der VDI (WMI oder Registry) kombinieren, sehen allerdings keine Erhöhung der Sicherheit.

Bei einem Spoofing der externen Proxyadresse könnte zwar der SMSS kontaktiert werden, die Antwort würde dann allerdings auf unseren Proxy erfolgen, was für einen Angriff nicht zielführend wäre.

Wäre es daher denkbar, den Security Check gegen diese externen IP Adressen prüfen zu lassen?
```

\=> so we might focus on the IP Address fully without Risk Bits (Registry/WMI)

## Change to SSMS

See SSMS Tickets:  [![]($iconUrl)

SSMSMAINT-2029](https://documentation.kobil.com/jira/browse/SSMSMAINT-2029?src=confmacro) - ( ![]($statusIcon)

 ) &  [![]($iconUrl)

SSMSCDP-424](https://documentation.kobil.com/jira/browse/SSMSCDP-424?src=confmacro) - ( ![]($statusIcon)

 )

Outline of changes:

*   Required changes on Core modules (ASM):
    *   Core changes shall ensure that custom specific modules (like FCM) can take over device binding validation of virtualized clients (which are not generally supported)
    *   On AppStartup (Login) and AppReactivate (change password based on activation codes), ASM will now check RISK bits to see, if a virtualized clients tries to access. 
    *   In case of a virtualized Windows client, a special handler is invoked that can either take over validation of device binding (resulting in OK / NOK) or give back control, so that regular device binding validation is applied
    *   Core module will provide a default implementation for the special handler that will give back control in all cases
    *   Main focus is on automated tests that shall ensure that currently provided core functionality does not change. This is especially important to justify delivery as patch update (there are no minor updates planned for SSMS-2). 
    *   Additional tests ensure that (mocked) responses of the default handler are properly interpreted.
    *   Ensure that special handling is tracible in logs
*   Required changed in FCM module:
    *   Implementation of introduced special handler that overrides the default handler. It validates device binding in a different way, if certain conditions apply (currently checks of range check of provided IP-address; potentially, additional RISK bits can be evaluated as well)
    *   Overall construction will be tested end-to-end with non-virtualized and virtualized Windows clients

Efforts: ~**12 PT**~ [Marcus Lippert](https://documentation.kobil.com/confluence/display/~marcus.lippert) 

*   2 PT Analyse + Planung (bereits erfolgt)
    
*   9 PT Implementierung auf Basis SSMS-2.12 (inkl. FCM) Custom Development FCM Module
    
*   1 PT Migration auf SSMS-3 (inkl. FCM)
    

## Change to SDKs

Fix MS8b and MC-SDK to send MultiUDID.

SDK tickets:  [![]($iconUrl)

CB-1019](https://documentation.kobil.com/jira/browse/CB-1019?src=confmacro) - ( ![]($statusIcon)

 ) (MC) und  [![]($iconUrl)

MCSDK-746](https://documentation.kobil.com/jira/browse/MCSDK-746?src=confmacro) - ( ![]($statusIcon)

 ) (MS8b)

Efforts:

*   SEC Team/CB Team: Testing im MC Feature Branch und Release MC mit Wrapper: ~**18 PT**~ (inkl. UDID Migration für Verschlüsselung des Private Key) [Oliver Büttler](https://documentation.kobil.com/confluence/display/~oliver.buettler) 
*   SDK Team:    
    *   MS8b SDK  ~**15 PT**~ (new Release, separater Code für Umschlüsselung → 10-15 PT [Emre Binisik](https://documentation.kobil.com/confluence/display/~binisik)  + [Paolo Pucci](https://documentation.kobil.com/confluence/display/~paolo.pucci)  (Schätzung bis Windows MS8b SDK Release das Grootan verarbeiten kann und getestet ist)
*   MB Apps releasen → [Thorsten Gummer](https://documentation.kobil.com/confluence/display/~thorsten.gummer) 
    *   TWV Desktop MS8b QT inkl. QA auf Basis Windows MS8b SDK (Standard+VDI)
        *   2 delivery objects (ngAuth => with VA++, PROD=scpv) **3 PT**
        *   white screen issue → out of scope, must be checked separately (after having VDI access)
    *   Approval App Flutter inkl. QA (Standard + VDI) auf Basis MC + Wrapper ~**´2 PT**~