# SSMS maven structure

*   [Modules](#modules)
*   [Build variables and common places](#build-variables-and-common-places)
*   [Assemblies and Artifacts](#assemblies-and-artifacts)
    *   [Mgt-, svc- and logic sub-modules](#mgt-svc-and-logic-sub-modules)
    *   [Special "-module" sub-module](#special-module-sub-module)
    *   [Open Issues](#open-issues)

# Modules

Modules are laid out as maven multi-modules. 

*   A "-logic" module contains code that is required for both mgt- and svc-nodes. This includes common functionality ("logic") as well as the database layers. 
*   The "-mgt" and "-svc" modules contain the code that is required for mgt- and svc-nodes exclusively. They contain the b2b layer (like SOAP API, UI, ...) as well as logic that is only to be used in either node type. 
*   The "-module" module contains no code but the maven configuration that builds an SSMS module ".mif"-file from the other modules and possible dependencies. Main aspect here is the usage of the assembly plugin to control, what comes into the "mif". 
    

Example

kernel  
→ kernel-logic  
→ kernel-mgt  
→ kernel-svc  
→ kernel-module

(There might be other sub-modules for demo portals, command line tools, etc. However, the four above are the main modules). 

All Modules have the special "ssms" module as parent. The ssms module has the following purpose:

*   It defines the build life-cycle for each module including the dependency management for all mvn plugins. 
*   It manages the library and framework dependencies for all modules (with few exceptions maybe) ensuring that all modules use the same version of a dependency. 
*   It defines the module structure (like source code folders, test data folders, ...)

> [!INFO]
> Versions of plugins shall always be defined in the plugin-management section of ssms/pom.xml, so that all dependent builds use the same versions.

> [!INFO]
> **Versions of dependencies:**
> *   Versions of *external* libraries shall always be defined in the ssms/pom.xml dependency-management section. If you need to make an exception, thoroughly describe the reason as a comment in the pom that defines a new or overrides the version of the ssms parent-pom. Reasons could be:
>     *   You needed to add a dependency in a module, but ssms-pom will not be released (i.e. module update only). In this case you can define the dependency in the module's pom, and you might have to change the assembly so that the new dependency is also wrapped into the module's mif file. **You must make sure that the dependency (in the same or a different version) is not drawn in by any other SSMS module, otherwise Configuration Utility would deploy the same dependency twice (if of different version) or even fail (if both modules bring the same version).**
>     *   You need to supply a different version than being used at other places because of requirements of other third-party libraries. **This should generally be avoided as it is hard to control and test. As you cannot deploy both versions to the same SSMS, productive code must run with either one and you need to test this!**
> *   Versions of SSMS modules or libraries (i.e. anything that could be build in SSMS release process *and* depends on ssms parent-pom) **must not** be defined in the dependency management section nor the dependency section of ssms parent-pom. Otherwise, we would end up with a circular dependency, when doing a release. Reason:
>     *   When doing a release, we would have to set the dependency version to a fix version (not SNAPSHOT), but the dependency has not been built yet and so this version does not (yet) exist.
>     *   But we cannot release the dependency first, because it would require a non-snapshot version of ssms parent-pom. This is a deadlock.

# Build variables and common places

| Name | Usual content | Defined in | Comment |
| --- | --- | --- | --- |
| ${project.parent.name} |     | project structure | Refers to the name of the parent artifact, which is of packaging POM. |
| ${project.build.directory} | target | maven-default |     |
| ${project.build.directory}/apidocs.extern | target/apidocs.extern | (maven-default) | Refers to the place, where the maven-javadoc-plugin puts the sub-set of the full javadoc. |
| ${ssms.mif.company.name} | KOBIL Systems GmbH | ssms/pom.xml |     |
| ${ssms.mif.company.url} | https://www.kobil.com | ssms/pom.xml |     |
| ${ssms.mif.dir\_svc} | svc | ssms/pom.xml | defines the sub-directory, where "-svc" results are put, when composing the module's "mif" file.<br><br>Also used as sub-string identifying SVC module related things, for example, to define the name of the SVC api-doc. |
| ${ssms.mif.dir\_mgt} | mgt | ssms/pom.xml | Sub-string identifying MGT module related things. It is used, for example, to define the name of the MGT api-doc. |
| ${ssms.mif.dir\_doc} | doc | ssms/pom.xml | defines the sub-directory, where documentation is put in the module's "mif" file. |
| ${ssms.mif.dir\_doc\_soap} | soap\_api | ssms/pom.xml | Sub-string identifying SOAP api-doc related things. It is used, for example, to define the name of the SOAP api-doc. |
| ${ssms.mif.dir\_doc\_rest} | rest\_api | ssms/pom.xml | Sub-string identifying REST api-doc related things. It is used to define the sub-directory, where REST-API documentation is put. |
| ${ssms.mif.dir\_endorsed} | endorsed | ssms/pom.xml | [#31823](https://kred01.kobil.com/issues/31823): Used to "override" jaxb\*.jar and jaxws.jar |
|     |     |     |     |

  

# Assemblies and Artifacts

## Mgt-, svc- and logic sub-modules

An SSMS module assembles the following artifacts in maven package:

| Sub-Module | Artifact | ID / Classifier | Definition in | Comment |
| --- | --- | --- | --- | --- |
| "-logic" | <module>-<type>-<version>-installres.zip | installres | <module>-<type>/assembly.pom | contains resources that are required, when installing the module. Examples are the database installation scripts or text resources. |
| "-mgt",  <br>"-svc", | <module>-<type>-<version>-release.zip | release | <module>-<type>/assembly.pom | It contains third party libraries provided with this module. **But this should only be the case for the kernel-mgt or kernel-svc and this must not be in any "-logic" sub-module.** It also contains the WSDL of the SOAP interface. |
| "-mgt",  <br>"-svc", | <module>-<type>\-<version>-apidoc.zip | apidoc | <module>-<type>/assembly\_apidoc.pom | contains the api documentation (subset of the full javadoc) and optionally swagger documentation for REST APIs. |
| "-mgt",  <br>"-svc",  <br>"-logic" | <module>-<type>\-<version>-javadoc.jar | javadoc | ssms/pom.xml → maven-javadoc-plugin | contains the javadoc created over the whole source tree (test classes are excluded here). |
| "-mgt",  <br>"-svc",  <br>"-logic" | <module>-<type>\-<version>-sources.jar | sources | ssms/pom.xml → maven-source-plugin | contains the source code tree of the production classes of the module. |
| "-mgt",  <br>"-svc",  <br>"-logic" | <module>-<type>\-<version>\-tests.jar | tests | <module>-<type>/pom.xml → maven-jar-plugin | contains the source code tree of the test classes of the module. |
| "-mgt",  <br>"-svc",  <br>"-logic" | <module>-<type>\-<version>.jar | <none> | ssms/pom.xml → maven-jar-plugin | contains the compiled production classes of the module |

  

## Special "-module" sub-module

The special "-module" sub-module's purpose is to assemble the module-mif file that represents an SSMS-module. It mainly runs the assembly\_mif.xml for this purpose. Please note that the <module>-module/assembly.mif is not used anymore. 

  

## Open Issues

*   Can we configure wrapping the test-jar already in ssms/pom.xml, i.e. put it separate execution here?
*   Check and remove <module>-module/assembly.mif