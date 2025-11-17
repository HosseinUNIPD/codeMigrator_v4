# P1.7: Backend data+services migration plan for Migros Bank

This specification draft shows how Migros Bank can migrate to the new mPower platform. 

# Current situation

## Customer side and aspects of use cases

Migros Bank currently employs an old version of mPower to run the easy activation process. In this process, mPower messaging capabilities are used for anonymously activated users and devices to activate an mAST-device for the real userId. Therfore, only anonymous users are considered. 

The data model of the ABS used in this environment requires User and EncCertificate to be present. 

## SSMS side

SSMS, starting with version 2.8.6 (and related module updates), supports synchronization with ABS v.1 (currently used at Migros Bank) and ABS v.3 (target system for migration) that is contained in current mPower platform.

Assumption 1: Both synchronizations can be used in parallel. From point of view of the design and the source code, this is justified, but needs to be tested. 

> [!WARNING]
> Please note that EcoId is omitted for brevity in the following; it will be put, where required, based on static configuration.

### Synchronization ABS v.1

Data that is synchronized with ABS v.1:

*    X.509 certificate profile ENC (incl. userId and certificate); triggered when Enc-Cert is created in the course of signCertificateRequest(AST)
*   Remove User; triggered in wasDeleted() handler of UserVetoPattern. Constraint for users that have an encCertificate)

### Synchronization ABS v.3

Data that is synchronized with ABS v.3:

*   ListDataSyncTask (type, category, attributes(String→String);
    *   REST: Add or overwrite list with attributes
    *   REST: deleteList for given listId
*   ListAccessorsSyncTask
    *   REST: Add or overwrite accessors of list (listId, List<User>)
    *   REST: Delete all accessors from list (listId)
*   ListMembersSyncTask
    *   REST: Add or overwrite members of list (listId, List<User>)
    *   REST: Delete all members from list (listId)
*   ListSendersSyncTask
    *   REST: Add or overwrite senders of list (listId, List<User>)
    *   REST: Delete all senders from list (listId)
*   UserAffiliationsSyncTask
    *   SSMS: In the course of adding ENC-Cert for an anonymous user, MemberOf and AccessorOf is set to the lists configured in ASM Advanced Settings. This is done on the TaskConsumer side.
    *   REST: Add or overwrite user's affiliations (userId, contactListMembers, contactListAccessors, chatGroupsMembers, broadcastListsMember, broadcastListSenders)
*   UserAttributesSyncTask
    *   REST: add or overwrite user attributes (type=static, attributes(String→String)
    *   REST: delete user attributes (userId, type=static) 
*   UserDataSyncLogicTask
    *   SSMS: On deletion of SsmsUser (all users) --> DELETE userId
*   UserDataSyncTask
    *   SSMS: In the course of syncing Device of a user, user is put, if not already there (done on consumer side); UserDataSyncTask is only created when writing to the log.  
        \--> Assumption: ABS transparently creates user, if required
    *   SSMS: In the course of syncing a certificate, user is put if not already there (done on consumer side); UserDataSyncTask is only created when writing to the log.  
        \--> Assumption: ABS transparently creates user, if required
    *   REST: Add or overwrite user (userId, type, staticAttributes(String→String)
    *   REST: Remove user
*    UserDeviceSyncTask
    *   SSMS: On creation event of AstDevice --> PUT (userId, deviceId, platformName, appName)
    *   SSMS: On deletion event of AstDevice --> DELETE (userId, deviceId)
    *   SSMS: On creation event of deviceAuthCert --> POST\_ADD\_UPDATE device with auth certificate
    *   SSMS: On deletion event of deviceAuthCert --> POST\_REMOVE\_UPDATE device with auth certificate
    *   SSMS: On creation event of PushTokenInfo --> POST\_ADD\_UPDATE device with pushToken
    *   SSMS: On deletion event of PushTokenInfo --> POST\_REMOVE\_UPDATE device with pushToken
*    UserEncryptionCertSyncTask
    *   SSMS: On creation event of UserEncryptionCertificate --> PUT
    *   SSMS: On deletion event of UserEncryptionCertificate --> DELETE

**Additionally, there is synchronization functionality in the Finnova connector module**

*   Each time a user is looked up in FCM contract view, synchronization of the user and respective static attributes is triggered. The enrollment process of new contracts of Migros Bank ensures that this is done for each new user. Static attributes are derived from Finnova Core module by explicitly calling. 
*   Experimental: FCM manages the affiliations of a user by means of default settings and in terms of persistent storage. Each time a user is looked up in FCM contract view and affiliations are changed (from respective view), changes are synchronized to ABS v.3. This mechanism is marked as being experimental, because it depends on the way, Migros Bank wants to work with lists and affiliations. **Migration plans can be finalized on this topic, if and only if this has been clarified by Migros Bank. ** 
*   Experimental: FCM manages the lists in local storage. On the lists view, Migros Bank administrators can define new lists or remove existing lists. These changes are synchronized to the ABS v.3. This mechanism is marked as being experimental, because it depends on the way, Migros Bank wants to work with lists and affiliations. **Migration plans can be finalized on this topic, if and only if this has been clarified by Migros Bank. ** 

→ Assumption 2: Migros Bank clarified that lists and affiliations are handled in the way, it is currently estimated. (If they changed mind, we would have to adapt respective part of migration process). 

## Summary of current data situation

*   ABS v.1 does not contain enough data, so that synchronization to ABS v.3 can be done directly → Migration has to be triggered and maintained in SSMS.
*   Static attributes of users (=contracts) that have been enrolled in FCM contract view (to be expected case) requires data from Finnova Core to determine the static attributes → Migration of contracts need to be triggered from FCM and requires fetching information from Finnova Core. 
*   ENC-certificates, mAST-Devices, AUTH-Certificates and Push Tokens are maintained in SSMS ASM module. All required data is stored in SSMS database.
*   Because of Assumption 1, all users, static attributes of users, affiliations of users (*see [Assumption 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17989885)*), lists (*see *[Assumption 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17989885)**), enc certificates, mAST devices, auth certitificates, push tokens, that change *after * the initial setup and configuration of ABS v.3 are automatically available in the new mPower platform.

# Migration of services

1.  SSMS needs to be updated to the latest available SSMS version (including module updates)
2.  FCM needs to be updated to a to-be-developed version that includes the features from FCM-absSync feature branch regarding lists and affiliations (*see [Assumption 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17989885)*)
3.  new mPower platform needs to be installed to the respective target version according to the platform installation manual and in parallel to the existing mPower platform. 
4.  ABS synchronization has to be configured in the updated SSMS according to the manual. 

From this point on, all new items are automatically synchronized to both mPower version that are operated in parallel. 

1.  Configure mPower processes (Business Logic).
2.  Configure lists and affiliations in FCM (*see *[Assumption 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17989885)**)
3.  Start migration as defined in [Section Migration](/confluence/pages/createpage.action?spaceKey=SSMS&title=SEC_MIGRATION&linkCreation=true&fromPageId=17989885) . 
4.  Enroll the new Apps that include support for the new mPower platform and the targeted processes.

SSMS configuration for the old mPower platform (ABS v.1) can be removed, when there are no Apps in the field anymore, which are require respective functionality. 

# Migration of data

## Preconditions

*   SSMS is properly configured and integrated with mPower (ABS v.3)
*   FCM is properly configured, specifically with respect to lists and affiliations  (*see *[Assumption 2](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=17989885)**)

## Integrating migration process

Migration process requires access to Finnova Core via eDBS interface. Hence, functionality required for the migration process needs to be included into Finnova Conntector module. (Migration can be laid out to either run from FCM UI or from a separated tool that utilizes. This needs to be defined together with the customer.) However, design goal would be to put most of the synchronization process into ASM (or even KERNEL) so that it can be reused in other scenarios as well (product feature).

The migration process will basically loop over all Asm-Users that currently exist in the SSMS database. The process will be implemented such that it does not matter, if users are already represented in ABS, because they had been created *after* configuring ABS v.3 synchronization or because they had been accessed via FCM contract view in the meantime , or not. The main concept would be to "touch" the to-be-migrated items, so that the regular synchronization mechanisms (as already implemented) are triggered. This ensures minimal testing of the algorithm.

The migration process should be resilient to interruptions of the migration process. The migration process might either be interrupted, because there are peak times with respect to overall system usage and additional load should be prevented or because of system failures leading to interruptions. In such cases, the process should continue from the last known userId that has been successfully processed. This also requires that the processes uses idempotent calls, wherever possible (to compensate for missing "read-my-writes" property). 

The following pseudo code describes the migration process from ASM perspective. 

  

```
// Main loop
Function synchronizeUsers() :: {
	userId ::= Loop over all users in SSMS-DB {
		synchronizeUser(userId)
		if successful {
			mark userId as being synchronized
		}
	}
}


Function synchronizeUser(userId) :: {
	for all registered user_callbacks {
		callback.checkUser()
		staticAttributes += callback.retrieveAttributes(userId)
	}
	Trigger PUT UserSyncTask(userId, type, staticAttributes) --> ABS v.3

	checkAndSynchronizeEncCertificate(userId);
	checkAndSynchronizeDevices(userId);
	checkAndSynchronizeAffiliations(userId);
}


Function checkAndSynchronizeEncCertificate(userId) :: {
	If ENC-certificate for userId in SSMS-DB (svm_userCertificate) exists {
		Trigger PUT UserEncryptionCertSyncTask(userId, certificate)
	}
}


Function checkAndSynchronizeDevices(userId) :: {
	deviceId ::= Loop over all devices of user with userId {
		checkAndSynchronizeDevice(userId, deviceId)
	}
}


Function checkAndSynchronizeDevice(userId, deviceId) :: {
		syncTask ::= UserDeviceSyncTask(userId, deviceId, platformName, appName)

		If AuthCertificate exists for deviceId in SSMS-DB (svm_user_certificate) {
			add AuthCertificate to syncTask
		}

		If PushToken exists for deviceId in SSMS-DB (asm_device_properties) {
			add pushToken to syncTask
		}
}


Function checkAndSynchronizeAffiliations(userId) :: {
	for all registered user_callbacks {
		affiliations += callback.retrieveAffiliations(userId)
	}
	
	Trigger PUT UserAffiliationsSyncTask(userId, affiliations.contactListMembers, affiliations.contactListAccessors, 
					affiliations.chatGroupsMembers, affiliations.broadcastListsMember, affiliations.broadcastListSenders)
			
}


```

The following code block describes the migration process from FCM perspective. 

```
// Callback for checking user
Function fcm_user_callback.checkUser(userId) :: {
	check user against eDBS-Interface
}


// Callback for retrieving user attributes
Function fcm_user_callback.retrieveAttributes(userId) :: {
	fetch and convert attributes from eDBS interface
}


// Callback for retrieving affiliations
Function fcm_user_callback.retrieveAffiliations(userId) :: {
	fetch and convert affiliations from SSMS FCM database
}
```

> [!WARNING]
> Please note that the callback implementation allows for separation of concern. I.e. FCM can contribute the data and validity checks, it is responsible for, while the main process is run in ASM.
> The callback mechanism could also be used, for example, to fully synchronize with an LDAP as authoritative source for the user data. The callbacks would then be backed by calls to retrieve required data from an LDAP server. In addition to current "full synchronization" from the LDAPc, this process would also include ENC-certificates and mAST-devices with their associated data (push tokens, auth\_certificate, ...)

  

> [!WARNING]
> The functions that loop over items (users and devices) are intentionally split into single calls. This allows to partially force synchronization of an individual user, device or a user's affiliations. This functionality can then also be included in SSMS UI (Kernel, ASM, FCM).