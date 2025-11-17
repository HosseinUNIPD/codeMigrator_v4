# Migrating SSMS-2 based UI tests from testlink to SSMS-3

Idea is captured here: [Ideas on SSMS development](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=50268956)

Ticket for processing is here:  [![]($iconUrl)

MUL-1449](https://documentation.kobil.com/jira/browse/MUL-1449?src=confmacro) - ( ![]($statusIcon)

 )

For SSMS 3 UI testing we have migrated SSMS 2 based UI tests in Testlink project "**SSMS-3.4/SSMS34UI-migrated**". Because of introducing new features and updating some existing  features we need to adjust lots of UI test plans as well as need to add new test plans for SSMS 3 UI testing.To minimize a lot of manual effort (writing test plans + executing all these steps after every release) we have planned to follow some different approach:

 Here we are finding out the functional and the user interfaces design scope of the existing test cases. The main purpose is if we can find the existing functionalities are already covered by Integration Tests then we need to change the test plans only for  UI (look and feel design) changes.

 I have a checked the testcases for core modules. Here I have logged in as a master tenant.

I am specifying UI and functional test  for all testcase as following:

**please have a look into the notes section for failed and blocked testcase in Testlink :**

Module: **KERNEL**

**Information:**

   ssms34-2613 → UI only

   ssms34-2614 -> UI testcase need to be updated + logically tested (DiagonisticUtilsTest)

**Access management → Operator Management :  
**

                                           ssms34-2617 --> UI only,   ssms34-2618--> UI only,  ssms34-2629 -> UI + Logic tested (KernelManagementWsTest : addOperatorTest())

                                           ssms34-2656 -> UI + IT test  (in Kubernetes installation certificate log in is not possible) ( KernelManagementWsAbstract : addRole\_success())

                                           ssms34-2657 -> UI is needed , existing tests can not cover all validation (1d)  (KernelManagementWsTest : addOperatorTest())

                                           **ssms34-2631** -> UI  (when selecting the cert of the removed operator the login page appears after putting the credentials of removed operator,

                                           one  error message is displayed  "the login failed. The operator name or the password is not correct" .) + IT  ( RoleCertificateManagerAbstract : 

                                            removeCertificate\_with\_extension())         

                                           ssms34-2632 -> UI + No test (4h)

                                            ssms34-2633 (in Kubernetes installation)--> Logic tested (KernelManagementWsTest: lockOperator\_success()  -> UI step 5 (Note section)

                                            ssms34-2659 -->UI not done (ASM portal)

                                            ssms34-2630 -> ssms bug --> fixed ( .5d)

                                           ssms34-2658 -> ssms bug --> fixed (1d)

                                           ssms34-2635 -> UI only

                                           ssms34-2634(in Kubernetes installation certificate log in is not possible -> step 3 failed (IT exists )

                                           ssms34-4181-> UI +IT ( RoleCertificateManagerAbstract : verifyManagementLoginWithUserCert\_successful\_LastUsedUpdated())

                                          ssms34-4034-> UI + Tests

                                      **Role Management :**

                                         ssms34-2619 →UI only,   ssms34-2620 -> UI only

                                         ssms34-2636 -> UI + IT ( kernelRoleLogicAbstract)

                                         ssms34-2660 -> IT

                                         **ssms34-2638** → UI (  (when selecting the cert of the operator who has zero permission role, login page comes after putting

                                            the credentials it shows error "Operator credential authentication is not allowed." If password is incorrect "error 500" coming up ..for 1st time"

                                            IT tests exists for SSMS\_VIEW, For ASM, SecOVID modules need to add. (3day)

                                           ssms34-2638 -> IT

                                           ssms34-2640 ->IT exist -> UI failed (Summary-> Note should be considered)

                                           ssms34-2641 -> IT test

                                           ssms34-2639 ->Logic Tested + IT

                                           ssms34-2643 -> UI + IT

                                          ssms34-2642 -> UI +logic test for basic search

                                          ssms34-2661 -> UI + logic test for Adv search

                                          ssms34-2662 -> UI only

                                   **Role Permissions :**

                                         ssms34-2621 --> UI   

                                         ssms34-2645 → step 6 (in Kubernetes installation certificate login is not possible)

                                         ssms34-2645 --> UI + Tests, ssms34-2646 -> UI only    

                                         **ssms34-4290** \--> UI, no test    

                                         ssms34-4291 → UI (blocked)

                                         ssms34-4292 ->  UI (blocked)

                                         ssms34-4429 → UI ( blocked), no test (2day)

                                         ssms34-4550 → UI only

**Tenants :**

For this new view, we need to add testcases for testing UI display. Maximum Functionality are covered by IT tests.

**Requests :**

For this new view, we need to add testcases for testing UI display. Maximum Functionality are covered by IT tests. 

**Users:**

        ssms34-2622 -> UI,  ssms34-2623 -> UI, ssms34-2623 -> UI + IT

        ssms34-2650 -> UI (Not sure about step7-> 2)  + IT

        ssms34-2651 → UI + IT, ssms34-2652 -> UI + IT 

        ssms34-4263 -> UI + logic Tests,  ssms34-4264 -> UI + logically test 

        ssms34-4391 -> UI

**PORTAL Service** :

        ssms34-2624 -> UI, ssms34-2664 -> UI + IT tests, ssms34-2665 -> UI + IT tests

        ssms34-2666 ->  testcase not needed

**License Management** :

        ssms34-2625 -> UI ( blocked), ssms34-2667 -> UI + Logic Tested

        ssms4-2668 -> UI (step 3 need 2 be updated) + logic tested

        ssms34-3928 -> UI + IT

**Audit:**  
       ssms34-2626 → only UI (must add ssms mt action),  ssms34-2669 -> UI + IT  
       ssms34-2670 -->UI + all search criteria are not covered  
       ssms34-2671 -> UI + IT

**Monitoring :**  
       ssms34-2627 -> UI,  ssms34-2672 -> UI  
       ssms34-2673 -> UI + IT, ssms34-2674 -> UI + logic tested

  
**IAM setting :**

ssms34-4615 -> only UI 

ssms34-4599 -> UI (IAM URL label should be in UPPER case not Proper  case?)

ssms34-4600 -> UI (testcase need 2 b updated) + validation tests are there

ssms34-4601 -> UI  (testcase need 2 b updated) + validation tests are there

ssms34-4602 -> UI failed + existing test doesn't check failed part .

ssms34-4603 -> UI failed + existing test doesn't check failed part .

ssms34-4603 -> UI failed + testcase need to specify preconditions

ssms34-4605 -> UI passed, No  functional  test exist

ssms34-4806 -> UI passed, No functional  test exist

ssms34-4617 -> UI passed, No fun test exist

ssms34-4618 -> wrong testcases

ssms34-4619 -> wrong testcases

  

**Advanced Settings :**

ssms34-2628 -> UI only, ssms34-2677->UI + IT, ssms34-2685 -> UI +IT

ssms34-2675 -> UI +IT, ssms34-2701 -> IT, ssms34-2680 → UI,

ssms34-2681 -> IT, ssms34-2689 -> IT, ssms34-1841 -> IT

ssms34-2492 -> IT, ssms34-4021 -> IT, ssms34-4022 -> IT

ssms34-4551 - > IT, ssms34-4552 -> IT, ssms34-1843-> remove the testcase

all other tests here don't have test coverage.

  

**Functional Tests :**

**License Tests → License Uploads                        License limit**

ssms34-2602 →  IT                                                  ssms34-1961 → IT

ssms34-1957 →                                                    ssms34-1962 → IT

ssms34-1958 →                                                    ssms34-1963 →

ssms34-1959 →                                                    ssms34-1964 →

ssms34-1960 →                                                    ssms34-1967 → IT

ssms34-1965 →                                                    ssms34-2004 → IT

ssms34-1966 →

**General :**

ssms34-4039 : (blocked) + IT tests for less users

**Permission :**

ssms34-4335 → (blocked)

ssms34-4511 → execution OK + Test ( 4h)

**REST-API:**

**Users :**

ssms34-4411 :  IT, ssms34-4413 : IT, ssms34-4414: IT

ssms34-4412: IT, ssms34-4415: IT

**Lists :**

ssms34-4416: IT, ssms34-4417: IT,  ssms34-4418 : IT,

 ssms34-4419 : IT, ssms34-4420 : IT, ssms34-4421 :IT

ssms34-4422 :IT, ssms34-4423:IT

  

**MODULE : ASM**

**Devices :                                                                                                  **                                                                                                  

ssms34-254 -> only UI, ssms34-256 -> only UI

ssms34-258 -> UI + IT, ssms34-259 -> UI + IT 

ssms34-260 -> UI + IT, ssms34-261 -> UI + IT    

ssms34-262 -> UI + IT, ssms34-263 -> UI + IT

ssms34-264 -> UI + IT, ssms34-265 -> UI + IT

ssms34-266 -> only UI, ssms34-334 -> only UI

  

**Properties :**

**Device properties :**

ssms34-229 -> only UI, ssms34-231 -> UI + IT, ssms34-230 -> UI + IT,

ssms34-235 -> UI + IT, ssms34-236 -> only UI

**User properties :**

ssms34-956 -> UI only, ssms34-958 -> kernel IT tests

ssms34-960 -> kernel IT tests, ssms34-962 -> kernel IT tests

**Group properties :**

No data available in test env. IT tests exist in  kernel module.

**Groups:**

ssms34-177 -> only UI , ssms34-178 -> only UI

ssms34-179 →UI (blocked) + IT

ssms34-180 -> UI + IT, ssms34-181 -> UI + IT

ssms34-182 -> UI + IT, ssms34-211 -> UI + IT

ssms34-252 -> UI + IT, ssms34-213 ->UI + IT

ssms34-214 -> only UI (bug), ssms34-4400 -> no test (2d)

  

**User :  
**

ssms34-216 -> only UI, ssms34-219 -> only UI, ssms34-220 -> UI + IT

ssms34-221 -> UI + IT ( AsmManagementWsUserAbstract : addUser\_success())

ssms34-222 -> UI + IT, ssms34-223 -> UI + IT

ssms34-224 -> UI + IT, ssms34-225 -> UI + IT, ssms34-226 -> UI + IT

ssms34-227 -> UI + IT, ssms34-228 -> UI (Lock Reasons test case need to be added)

ssms34-243 -> UI + IT, ssms34-208 -> UI + IT, ssms34-210 -> UI + IT

ssms34-247 -> UI (bug)+ IT, ssms34-248 -> UI + IT, ssms34-246 -> only UI

ssms34-249 -> UI + IT, ssms34-244 -> UI + IT, ssms34-245 -> UI + IT

ssms34-251 -> only UI, ssms34-4512 -> not done  

**Versions : **  **Versions ->**

ssms34-237 -> Only UI (blocked), ssms34-239 -> UI

ssms34-240 -> UI (blocked) + IT (eventRequest), ssms34-241 -> UI + IT

sssm34-242 -> Only UI (blocked), ssms34-253 -> UI (blocked) + IT

ssms34-276 -> UI + IT, ssms34-255 -> UI + IT

ssms34-275 -> UI +  No Test (2h)

ssms34-283 -> UI (blocked) +IT, ssms34-287 -> UI + IT

ssms34-288 -> Locked version test exist

ssms34-290 -> UI + IT, ssms34-250 -> UI + IT

ssms34-4537 -> UI (blocked) + Functional test exist for less users

ssms 34-4588 -> only UI 

  

**Version-Updates ->**

ssms34-967 -> only UI (blocked), ssms34-203 -> UI (blocked) + IT

ssms34-204 -> UI (bug) + IT, ssms34-209 -> UI + IT

ssms34-3927 ->

ssms34-998 ->

ssms34-207 -> UI+ IT, ssms34-232 -> UI + IT, ssms34-205 -> UI + IT

ssms34-206 -> only UI, ssms34-212 -> UI+ logic test, ssms34-2957 -> UI + 1d

  

**Push Notification ->**

ssms34-189 -> only UI, ssms34-190 -> UI (blocked) + IT

ssms34-191 ->  IT + **\\\\QA-SERVER\\netdrive\\SSMS - Test data\\ASM\\PushNotification\\Apple\\Apple PushServer certificate\\ZertifikatePROD\_PW\_test121.p12**

ssms34-192 -> UI + IT, ssms34-193 -> UI (blocked) +IT, ssms34-194 -> UI + IT

ssms34-197 -> only UI , ssms34-233 -> UI + No Test (same as other filter test)

ssms34-199 ->UI + No Test (same as other filter test)

ssms34-200 -> only UI, ssms34-217 -> UI + IT

  

Note: **No testcases found for newly added feature ISO Token based push configuration.**

  

**Mass-Reactivation ->**

ssms34-4324 -> only UI, ssms34-4325 -> UI (the bug occurs sometimes) +IT

ssms34-4326 -> UI + IT, ssms34-4327 -> UI + IT, ssms34-4328 -> UI + IT

ssms34-4329 -> UI + IT

  

**Token:**

**Policies :**

ssms34-4514 -> only UI, ssms34-4515 -> UI + IT, ssms34-4516 -> UI + IT

ssms34-4517 -> UI + IT, ssms34-4518 -> UI + IT, ssms34-4519 -> UI + IT

ssms34-4520 -> UI + IT (2h), ssms34-4521 -> UI + IT

**Signers :**

ssms34-4524 -> only UI, ssms34-4522 -> UI + IT, ssms34-4523 -> UI + IT

ssms34-4525 -> UI(bug) + IT, ssms34-4526 -> UI + IT, ssms34-4527 -> UI + IT

ssms34-4528 -> UI + IT, ssms34-4529 -> UI + IT

  

**Reporting :**

ssms34-169 -> only UI, ssms34-171 -> UI + IT

ssms34-172 -> UI + IT, ssms34-173 -> UI + IT (need 2 check)

ssms34-234 -> UI + IT, ssms34-170 -> UI + IT

ssms34-218 -> UI + IT

  

**Advance Settings :**

ssms34-2493 -> UI (bug) + IT, ssms34-1864 -> UI (blocked) + test

ssms34-2523 -> UI + test, ssms34-3959 -> UI + IT

ssms34-4032 -> UI + test

  

**SVM :**

**Issuer certificates :**

ssms34-314 -> only UI, ssms34-315 -> only UI, ssms34-319 -> UI + IT

ssms34-320 -> UI + IT, ssms34-321 -> UI + IT, ssms34-322 -> UI + IT

ssms34-323 -> UI (bug) + IT, ssms34-4266 -> UI + IT, ssms34-4366 -> UI + IT

ssms34-325 -> UI + IT, ssms34-324 -> UI + IT, ssms34-329 -> UI + IT

ssms34-327 -> UI + IT, ssms34-328 -> UI + IT, ssms34-326 -> UI + IT

ssms34-330 -> UI + IT, ssms34-4268 -> UI + IT, ssms34-929 -> only UI

  

**User Certificates →  
**

ssms34-280 -> only UI ,ssms34-281 -> UI (blocked - need to be updated) 

ssms34-282 -> UI (blocked) + IT, ssms34-284 -> UI + IT, ssms34-296 -> UI (blocked) + IT

ssms34-285 -> UI + IT, ssms34-286 -> UI + IT, ssms34-297 -> UI + IT

ssms34-298 -> UI (blocked) + IT, ssms34-299 -> only UI, ssms34-302 -> only UI

ssms34-4267 -> UI + IT, ssms34-4367 -> only UI, ssms34-303 -> only UI

ssms34-305 -> UI+IT, ssms34-306 -> UI+IT, ssms34-308 -> UI + Test

ssms34-309 -> UI+IT, ssms34-310 -> UI+IT, ssms34-311 -> UI+IT

ssms34-312 -> UI+IT, ssms34-4269 -> UI+ Logic test, ssms34-927 -> only UI

  

**Users ->**

ssms34-267 -> only UI, ssms34-269 -> only UI, ssms34-268 -> UI + IT

ssms34-270 -> UI + IT, ssms34-271 -> UI + IT, ssms34-277 -> UI + logic test

ssms34-278 ->only UI, ssms34-279 -> UI + IT, ssms34-273 ->UI + IT

ssms34-4368 -> UI + IT, ssms34-272 -> UI + IT, ssms34-928 -> only UI

ssms34-836 -> only UI, ssms34-2389 -> only UI

**Module : SOM :**

**Functional Tests:**

**License Test →** ssms34-933 → execution (blocked) + IT (kernel module)

**Portal Demo :**

Cannot execute the tests as I don't have any physical device for OTP generation.

**Advanced Settings :**

ssms34-948 → UI( blocked) + IT , ssms34-946 → execution OK + IT

(need a device to execute the following tests)

ssms34-947 -> IT, ssms34-943 -> Test, ssms34-944 -> IT, ssms34-945 -> IT

**Utilities :**

ssms34-4300 ->  execution OK + IT, ssms34-4301 →  execution OK + IT, ssms34-4302 → execution OK + IT

**Various :** ssms34-4462 : execution OK

  

**GUI Tests:**

**Advance settings :**

ssms34-2383 → only UI, ssms34-30 -> UI (bug) +, ssms34-31 ->

ssms34-32 → UI +, ssms34-33 ->

ssms34-34 → UI (bug)  +

ssms34-35 → UI (bug) +

ssms34-950 → UI + Test

  

**Reporting -> ** 

ssms34-27 → Only UI, ssms34-25 -> UI + Logic Test, ssms34-26 -> UI + Logic Test

**SecOPTIC Token**

ssms34-22 → only UI , ssms34-23 → only UI  
    **  Functional**  
    ssms34-784  → No device  
    ssms34-785 →  No device  
ssms34-15 :  UI + IT, ssms34-16 : UI + IT,  ssms34-114 : UI + IT  
ssms34-17 :  UI + IT , ssms34-18 : UI + IT , ssms34-783 :  UI  
ssms34-19 : UI + IT, ssms34-20 : UI + Test, ssms34-21 : UI + Test  
ssms34-931 : only UI

**User -->**  
ssms34-12 :only UI, ssms34-13 : only UI, ssms34-1: UI + IT  
ssms34-83: UI + 2h , ssms34-2: UI + IT, ssms34-3: UI + IT  
ssms34-4: UI + IT, ssms34-5 : UI + IT, ssms34-82 : UI + 4h

ssms34-6: UI + 4h, ssms34-7 : UI +4h

  

  

  

  

### **Questions about  test cases**

Kernel :

ssms34-2631 : need to change??

ssms34-2638  : need to be sure about "error 500" case..

ssms34-1843: for ssms 3.5 still this field exists ..OK?

ssms34-4290 : Note /descriptions part how to take care?

ASM :

User → ssms34-228 -> UI (Lock Reasons test case need to be added)

  

# Subsequent tasks

We categorize tasks as follows

## Rewrite testcases in Testlink because verification steps need to be executed differently depending on platform

### Operator Login

**Reason:** Certificate-based operator login is not supported on k8s installations (reverse proxy terminates TLS and so SSMS would not see the client certificate that was verified. 

**TODOs: ** 

*   New test cases: (![_warning_](./attachments/_warning_.svg){:height="16px" width="16px"} Check existence)
    *   T1: One test verifies that operators can log in using certificate and get the assigned role. Platforms: All but k8s
    *   T2: One test verifies that operators can log in using username and password. Platform: All (should specifically be executed on k8s, as the other login method does not work here)
    *   (Later: T3:One test verifies that operators can log in using IAM integration)
*   Rewrite all tests that *describe* certificate based login to *verify* that test was correct: Instead of describing how to do certificate based login, it should simply say that tester shall log in as the required operator and reference the above mentioned test cases for reference.  
    E.g. "Try to login as this operator. (see T1, T2, T3 for instructions)"

**Applies to:** Not categorized up to now. Check for tests with "Import certificate" in the test (step) description.

## Remove or shorten testcases, because they are already (partially) covered by automated IT tests

### Remove tests

**Reason: ** UI-aspect is covered by other tests already. Functional aspects are entirely covered by IT-test.

**TODOs: ** 

*   Remove those test cases.

**Applies to: ** Tests marked above with "UI + IT"

### Reduce with respect to platforms / databases

**Reason:** Test is actually independent of (database) platform, *because* the different databases are already covered by automated IT-Tests.

**TODOs:**

*   Markt affected tests so that they would only be executed on one of the platforms (how to formulate in Testlink?). Platform shall probably chosen randomly.   
    Goal is to execute such tests on only one, randomly chosen platform.

**Applies to:** All tests except for those with note "No Test (<effort estimation>). Effort estimation refers to the expected effort to add those IT tests. 

### Remove Advanced Settings UI tests

**Reason: ** Some Advanced Settings UI tests only check validation. It is sufficient to test same type of validation only once. 

**TODOs:**

*   Some of those tests are currently marked failed because of a validation bug in SSMS. They need to be re-checked, when the bug is fixed. 
*   Merge all tests that target same type of validation into one test case (probably per module) that check UI aspects of validation.
*   The resulting test case must name all advanced settings have the same validation type. Tester shall select one of those advanced settings to conduct the test. 

**Applies to:** All Advanced Settings tests which are marked "UI + IT". If a test is marked with UI (bug), bug needs to be fixed first. Please also check test execution notes in testlink. 

## Remove test cases because functionality of SSMS has changed

**Example:** Kernel Advanced Setting Authentication Required does not exist anymore (authentication is always required). Hence respective test can be removed. 

## Test cases which need to be updated because of extended or changed SSMS functionality

**Example:** Push Notification now also supports Huawei Push Tokens. IOS Push Credentials support Certificate and API key based authentication.

**Reason:** Functionality has changed. UI-aspects needs to be covered. Therefore, test description needs to be updated.

**TODOs:**

*   Check functionality and extend tests accordingly. 
*   Make sure tests are minimal with respect to the other categories, described here.  
    (E.g. manual tests should not contain functional aspects that are covered by IT-tests already. If IT-test coverage allows to, test should only be executed on one (database) platform). 

**Applies to:** Test marked as "UI (blocked)"; details can be found in test execution notes in testlink.

## Add missing tests

*   "Switch tenant" functionality → DONE
*   Add test that are executed on TSE and go for huge amount of data (devices, user, ...)
*   IAM-based login → DONE
*   Request to Master functionality (→ Especially Request View in Master / sub-tenant) → IN PROGRESS
*   Pagination
*   One-App-For All (UI aspects: View versions in sub-tenant, assign updates)
*   Tenant view → DONE
*   SSMS-CA handling (→ see respective blocked tests!)

## Resolve blocked tests

Reasons have been: 

*   They could not be executed on target environment as changing settings to be able to conduct those tests would break installation (especially on TSE). 
*   Some tests require hardware to be executed. 
*   No data available for testing in  TSE04 ( ASM → ssms34-959, ssms34-961, ssms34-963).
*   For some failed cases SSMS displays errors but in test plans mention  about warning not error message (ASM→ ssms34-179).
*   Some newly introduced small features (action button, lock reasons) need to be updated in the existing testcases. (ASM → ssms34-216, ssms34-228, ssms34-283, ssms34-967)
*   In advance setting there are no tool tips for text fields. Do we need to adjust all testcases related to Advance settings because of that? Mainly for ASM, Kernel, SOM.

→ Review all blocked tests.

## Check not yet executed tests 

*   Not sure, how to execute... (ASM → ssms34-4512
*   Some testcases need an activated app. ( ASM → versions → ssms34-288, versions update→  ssms34-3927)