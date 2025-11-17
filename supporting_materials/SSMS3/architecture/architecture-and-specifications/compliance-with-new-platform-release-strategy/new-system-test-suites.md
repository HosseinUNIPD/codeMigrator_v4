# New System Test Suites

In the scope of the new automated testing framework is a suite of projects that support writing expressive, high-level system tests to verify the functionality of the SSMS system. It was decided to use [Gherkin](http://docs.behat.org/en/v2.5/guides/1.gherkin.html) as a language to express system tests in plain English that can be translated into actual system tests (following BDD idioms, therefore, most importantly, describing how the system is intended to behave, not the details about how to verify it). The overall components for this currently are:

| Component | Description |
| --- | --- |
| [System Testing Framework](https://gitlab.kobil.com/SSMS/system-testing/framework) | Framework that offers the functionality writing, running and reporting on tests. |
| [Cucumber Boot](https://gitlab.kobil.com/SSMS/system-testing/cucumber-boot) | Integration of the Cucumber BDD Framework with Spring Boot |
| [Cucumber Boot Annotations](https://gitlab.kobil.com/SSMS/system-testing/cucumber-boot-annotations) | Common Annotations useful for writing tests using the Cucumber Boot Library/System Testing Framework |
| [SSMS API Facades](https://gitlab.kobil.com/SSMS/system-testing/ssms-facades) | Facades that the testing framework uses for communication with SSMS |
| [Test Suite Starters](https://gitlab.kobil.com/SSMS/system-testing/test-suite-starters) |  A comprehensive set of dependency aggregator POMs to make creating new Test Suites straightforward and rapid |
| [Test Suite Demo](https://gitlab.kobil.com/SSMS/system-testing/test-suite-demo) | Proof-of-Concept examples of system tests authored using the new testing framework |
| [System Testing Deployments](https://gitlab.kobil.com/SSMS/system-testing/lib-deployment) | Component that uses various APIs (like Kubernetes) to deploy and provide deployment details to the testing framework |
| [ngSDK gRPC Wrapper](https://gitlab.kobil.com/SSMS/system-testing/sdk-wrapper-grpc) | Proof-of-Concept Wrapper around SDK, avoids JNI bindings. |
| [lib-devicesimulator Integration](https://gitlab.kobil.com/SSMS/system-testing/device-lib-devicesimulator-impl) | Integration of lib-devicesimulator for AST abstraction |
| [lib-soapclient Integration](https://gitlab.kobil.com/SSMS/system-testing/soap-impl-lib-soapclient) | Integration of lib-soapclient for SOAP MGT/SVC abstraction |

## Existing KTU Tests

There currently exists a body of system tests that is obsolete. KTU tests shall be re-written in the new System Testing Framework.

## Using the new System Testing Framework for SSMS System Tests

The new system testing framework will enable expressive tests written in the BDD style feature files, like this:

```
Feature: Secure login using 2-factor authentication
  In order to realize 2-factor authentication using QR codes
  As a user with a client application
  I want to be able to log in securely using 2FA

  Scenario: User scans 2FA QR code before timeout
    Given A user has an activated device 
      And the portal issued a QR login code 
     When the user logs in with the device
      And scans the QR code
     Then the client sets the login nonce as a property in SSMS
      And a callback is sent to the portal
```

Using this description and BDD testing tools, i.e. [cucumber-jvm](https://github.com/cucumber/cucumber-jvm), the testing framework would parse all relevant tokens and realize all the needed actions for this:

1.  A user needs to be created (or reused)
2.  A device needs to be activated (or reused)
3.  A portal as a test harness needs to be instantiated (or reused)
4.  The portal harness requests a QR Code login nonce from SSMS
5.  The device needs to scan the QR code

it would then verify:

1.  SSMS received the property
2.  The portal harness received the appropriate callback

These are in addition to the obvious requirements to have functioning SSMS and related Microservices in the targeted deployment configuration (i.e. the sum of endpoints that the deployment tool provides to the testing framework).

## Deployment Tool

The not-short-term goal for the system testing framework is to also manage deployments of all configured services, i.e. deployments of SSMS, databases and microservices. This will be done using kubernetes eventually, but the development tool supports a "provided" mode where it will bypass deployments and just return the endpoints that are accessible on the provided infrastructure.

## gRPC SDK Wrapper

(POC Stage)

There have been efforts to build MasterController and MasterControllerWrapper for Linux, with the goal of enabling Java Applications on Linux to interact with the MC via JNI.