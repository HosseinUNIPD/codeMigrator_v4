# Development Guidelines

**Error rendering macro 'toc'**

null

Change History

  

|     |     |     |     |
| --- | --- | --- | --- |
| Date | Version | Author | Remarks |
| 22.03.2013 | 1   | EG  | First version |
| 30.07.2013 | 2   | SK  | Added chapter about Module changes |
| 21.07.2014 | 3   | EG  | Add tech documentation chapter |
| 16.01.2015 | 4   | EG  | [Modal Dialogs](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900112)  <br>[Extension Name for CDP and SDP](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900112)  <br>[Logging](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900112) |
| 17.02.2015 | 5   | EG  | Add Chapter "Modification and Testing" and move chapter JUnit to this chapter.  <br>Add "Variable Names" to Java Code Guidelines  <br>Add "Bean names" to Java Code guidelines. |
| 16.10.2015 | 6   | DM  | Add SQL Code Guideline for lowercase database labels |
| 07.10.2016 | 7   | SK  | Add chapter 2.1.8, 2.1.9 |
| 08.05.2018 | 8   | ML  | Corrected some spelling mistakes; changed some formatting for better results when importing to confluence.  <br>Rephrased passage about Boolean expressions (== true or not; == false or "!")  <br>Corrected usage of "transient" in session or conversation scoped beans.  <br>Added a few points to Java Code Guidelines. |
| 24.10.2018 | 9   | ML  | Reformatted Confluence article |

GUI Guidelines

One of the most important features of software is the GUI. Software with a GUI which is not nice and not user intuitive is definitely bad software. We have to try out utmost to deliver nice an intuitive GUI. The GUI is the key for success. This guideline will help to develop a good GUI and to have a corporate-identity in our GUI.

## Issues

### Cursor Focus

On displaying dialogs set the focus on the default fields. The default field is usually the first field.

### Passwords

Passwords/Passphrase must always be declared as input-secret if not otherwise stated by the project manager.

### Styles

Whenever possible put all styles in the css file.

### Resources and I18N in JSP and HTML

If not stated otherwise all JSP/XHTML pages have to be I18N. The "Advance-Settings" in SSMS shall not be I18N. Icons paths should not use resource bundles, but should directly be written in the jsp/xhtml page.

### Button Attraction

Certain important buttons must have more eye attraction to the user than others, especially when the text is short, like "OK". These important buttons should wider be using padding. The Style-Sheet "css" file has several a classes for these buttons look at the classes, which start with ks\_button. See the difference in the example below.

**Good:**  
![](./attachments/worddav4e7b5ba133194ca7054d14120b4a43b9.png)

  

**Better:**  
![](./attachments/worddava7bbeccc246d89f2121f4d46d1cdf778.png)

If the button length is more or less the same in all languages then use a fixed length button.

### Capitalization

We will use the English Capitalization defined by SAP. Please follow the Chapter [English Capitalization](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900112).

### JSF Component IDs

Input components in all JSF JSP components must have a given ID. This will make automated tests with Selenium much easier.

### Javascript on Clientside

*   Never change the client side components by the use of client side javascript. These changes will not be reflected to the server side component tree. This is a security feature of JSF.
*   Please make sure that all checks and validations, you do on the client side, are also part of the server-side model. 

### Headers

Each standalone xhtml page shall contain a header. The header will be used to include css and/or javeascript. These includes may happen automatically and if there is no header in the page, certain things will not work.

## English Capitalization 

### Introduction

Various studies of internet scenarios and usability have determined that the interface of Web applications must also support users in their work. Consistency in the texts on the user interface is an important part of how users perceive our software. This applies not only to terminology, but also to writing style, to ensure that SAP's software has a professional appearance and a consistent look and feel. Users should not notice whether the texts they see are the original language of the interface or a translation, and should see no difference in style regardless of whether the texts were written in Germany, the United States, India, or wherever.  
While **capitalization** is not something that end users pay much attention to, consistency of capitalization not only improves the look and feel of the software but also can help to save costs considerably. English, for example, is the source language for 10 other languages at SAP. If the same text is written in two different ways, even if the difference is only in capitalization or punctuation, it becomes two distinct texts for the languages that translate from English. This slows down translation and increases the risk of inconsistent terminology in those languages, which can confuse the end users.  
If you write system texts in English - regardless of whether you are a developer, technical author, or translator - you can help to ensure a consistent interface and keep costs down by adhering to the capitalization guidelines below. 

### Capitalization of English Screen Elements

The English language generally distinguishes between two styles of capitalization - **title case** and **sentence style**. (Title case is also often referred to as "initial caps", "init caps", or "headline style".)

#### Title Case

**Title case** means that the first letter of each word is capitalized, except for certain small words, such as articles and short prepositions. For more detailed information about what is meant by title case, see the Quick Guide to Capitalization in English below.  
Use **title case** for the following screen elements:

*   Menu options and pushbuttons
*   Field, checkbox, and radio button labels
*   Frame, screen, and dialog box titles
*   Tab descriptions
*   All hierarchy nodes and folder names (IMG, roles, and so on)
*   Possible entries, options in drop-down lists
*   Column and row headers
*   Titles of reports and lists
*   All technical short descriptions (names of programs, function groups, transactions, CUA statuses, and so on)

#### Sentence Style

In **sentence style**, only the first letter of the sentence or phrase is capitalized. All words after that are written in lower case, except for proper nouns.  
Use **sentence style** for the following texts:

*   Error messages
*   Status messages
*   Complete sentences and questions on the user interface (such as *Do you want to save?* or *All unsaved data will be lost.*)

#### Quick Guide to Capitalization in English

These standards apply to **all** cases, in **all** documentation, where "initial caps" are to be used ("headline style") as opposed to sentence style (first word of sentence or phrase capitalized only), regardless of the specific type of title, heading, header, or interface text.  
**Capitalize**

*   Nouns
*   Verbs (including *is* and other forms of *be*)
*   Participles
*   Adverbs (including *than* and *when*)
*   Adjectives (including *this*, *that*, and *each*)
*   Pronouns (including *its*)
*   Subordinating conjunctions (*if*, *because*, *as*, *that*)
*   Prepositions and conjunctions with five or more letters (*between*, *without*, *during, about*, *because, through*)1
*   First and last words, no matter what part of speech they are
*   Prepositions that are part of a verb phrase (*Logging On*, *Setting Up*)
*   Both elements of hyphenated words (*How-To,* *Country-Specific*)2
*   Words and phrases in parentheses as you would capitalize them if they did not appear in parentheses
*   Any words, phrases, fragments, or sentences after a colon or semicolon

**Do Not Capitalize**

*   Coordinating conjunctions (*and*, *but*, *or*, *nor*, *for*)
*   Prepositions of four or fewer letters (*with*, *to*, *for*, *at*, and so on)
*   Articles (*a*, *an*, *the, some*) unless the article is the first or last word in the title
*   The word *to* in an infinitive phrase
*   Case-specific product names, words, or phrases (*mySAP.com*, *README* file, *e-Business*, and so on)

**Examples**

|     |     |
| --- | --- |
| Languages Using the Latin Alphabet | Considerations When Hiring Contractors |
| What Is the ABAP Dictionary? | Using the Drilldown Function |
| How to Set Up Your Computer | Setting Up Accounts |
| How to Use the SAP System | Logging On to TRADOS |
| mySAP.com: The Future Is Now | Where Do You Want to Go Today? |
| Showing/Hiding Text (Columns or Rows) | Cross-Client Capability |
| Automatic Distribution Can Only Use One Style | Small- to Medium-Sized Companies |
| Deleting from the Cross-Reference Library | Client-Specific Settings |
| Item in Follow-On Document | Templates and Add-Ins |
| Save As... or Save All | Include Only Terms a Reader Is Likely to Look Up |
| Log Off | Searching For Online Guides |
| Maintaining Substance Data: An Example | Phrases: Where-Used List |
| How to Format Titles with Microsoft Word | Formatting Titles Without Using the Menu |

## Richfaces Tipps

### **Setting dedicated Messages**

If you want to set a dedicated rich:messages do as follows. In the xhtml file add these lines:

```
<h:inputHidden id="passwordMsg" />  
<rich:messages for="passwordMsg" />
```

In the backup Bean call:

```
jsfHelperBean.addFacesMessage("setupForm:passwordMsg", FacesMessage.*SEVERITY_ERROR*, getMessageClass(), BUNDLE_ID);
```

Where the first parameter must be the (formID + colon + messageID"

### Components without permission

If user has no permission to use a GUI components, the components should not be rendered, unless required explicitly (for example by a customer). Do not just disable these components.

## Modal Dialogs

### Close button

![](./attachments/worddav16131da75cc880522fc4c6c9a469b95c.png)

All popup dialogs must have a close button and a close "X" at the upper right corner.

Do not use the word "Cancel". The close button function is a cancel with close dialog (see the example).

On close, there shall not be any input verification. In JSF, use '"immediately=true".

### Closing the Dialog

On a successful action on the dialog and if the user does not require this dialog anymore, the dialog should close automatically and the successful message will be displayed in the View.  
On error or warning messages the dialog remain in foreground and user may again use the OK or Close button.

# Filters

## Add filter to GUI

*   Adjust class <moduleName>JSFModule.java
*   Add filter constant:  
    **public** **static** **final** FilterColumnInfo *ASM\_DEVICE\_FILTER\_ACTIVE* = **new** JPAFilterColumnInfo(AsmDevice\_.*active*, FilterType.*BOOLEAN*);
*   Add filter to the matching method:  
    filterDefinitions.add(ASM\_DEVICE\_FILTER\_ACTIVE);
*   Define filter name in resources files:  
    com.kobil.ssms.asm.entity.AsmDevice.active.BOOLEAN = Status  
    The resource key must consist of the following three parts:
    *   First part: Fully qualified class name
    *   Second part: Name of the attribute
    *   Third part: filter type
*   If the filter attribute is an entity, the logic function to retrieve the data must be adjusted.  
    Add a join to get the additional information.

## Using "SearchFilters" outside GUI

*   SearchFilters lead to generically created database queries that are hard to optimize. They must not be used in internal logics!
*   Always create (or reuse) a dedicated Criteria or JPQL query instead. 
*   Set a hint for the caching region as required, and make sure that existing indexes are optimally used. 
*   Define required indexes, if needed.

SearchFilters can be used to resemble GUI functionality in MGT-SOAP interface. You can, for example, search ASM devices in UI providing advanced filters. Respective functionality can be (actually must be) provided by MGT SOAP and shall take search filter as a parameter. If search filters are allowed for a SOAP method, the available filters and their usage must be described in the javadoc of the SOAP call: Either by directly describing the filter in respective javadoc or by linking to the parameter class that is used with {@link ParamaterClass#memeber} semantic.

# SOAP Guidelines

## Documentation

The SOAP Documentation is created using JavaDoc utility. Documentation language is English (en\_US). Be careful not to mention company's private matters.  
Please make sure to properly describe usage of the function, relations to other function, if required, and possible positive and negative outcome. Documentation should be such that developers, who do not understand Java programming language, can understand how to use the SOAP calls.

## Packaging

All SOAP classes shall be placed in:  
**com.kobil.ssms.{module}.presentation/b2b** and underneath  
It is not allowed to transfer internal classes to a SOAP interface. This classes must be copied and placed in the "b2b" package. This shall make sure that the external representation of the interface is independent of the internal representation of the data and the logic. See above.

## General Rules

1.  No operation overloading: Do not use an operation name, for a web method, more than once in a webservice.
2.  Create only one web service per java package: The jax-ws runtime does not like having two services having the same operations in two web services in the same package, as it generates implementation classes in runtime with the same name.
3.  Do not use generics (as parameter), because they are not supported
4.  Do not use interfaces (as parameter), because they are not supported
5.  Extending the interface: Adding new call parameters It is possible to add new optional variables to an existing parameter class that was already delivered to a customer, if additional parameters are required. The old client stubs will work proper with the new implementation of the server. As old clients will not provide new parameters, suitable (according to business logic) default values must be provided and described in the method's documentation. **If no suitable default value exists, it is not allowed to extend the interface like this.**
6.  Extending the interface: Adding new response parametersIt is possible to add new response parameters without causing incompatibilities to exiting clients. This basically works by sub-classing the response parameter class. This approach is only allowed, when the added response parameters are not necessary to interpret from the business logic implemented. I.e. it must not lead to wrong usage, when a client is not aware of this new parameter. Typical usage would be additional attributes of an object (like token, device or user).
7.  @Since SSMS *VERIONS*When adding a new Method to SOAP add the annotation "@since Version"
8.  @deprecated since *VERSION* Whenever a method is deprecated, the SSMS version must be specified. It must also be specified, whether which functions shall be called instead.

# Version Migration

If not stated otherwise from Project Management, all bugs solved in the **branch** have to be immediately solved in **trunk** as well. Features and small bugs solved in trunk should not be automatically being transferred to the branch.  
Do inform project management if you solve a big bug (show stopper Bug) which is solved in trunk. The PM will decide if the bug will be improved in branch as well.

# Version Management

*   All dependencies to an SSMS module in trunk must be set to the current SNAPSHOT version in TRUNK.
*   All dependencies to an SSMS module, in branch, must be initially set to a fixed version. If a bug in a dependent SSMS module is fixed, it is allowed and required to set the dependent SSMS module to the current SNAPSHOT version. In this case replace all existing dependencies of that SSMS module to the current SNAPSHOT version.

## Version Distribution

1.  All Software components like setup.bin, setup.exe, mif files and other artefacts which development delivers to QA, product-management, customers, partners, support etc. must have a unique version identifier, even if it is a snapshot version.
2.  The files must be placed in shared\_development directories poc or prerelease, respectively. Please note that only project-management can write in release directory.
3.  Do not send software components with E-Mails by downloading from Nexus. Nexus repository is only for Dev. internal usage.
4.  For every Software component we distribute, there must be a release-notes or readme with information required for the user or administrator, like new features, knowIssues etc.
5.  When putting components to shared-development, make sure to inform the users respectively and project manager.

## Extension Name for CDP and SDP

CDP=Customer Dev. Project  
SDP=Strategic Dev. Project

1.  For CDP and SDP projects, it is often required to put these features into an extra SVN-Branch.
2.  These special branches should get additionally an extension name. The extension name should be part of the SVN-Branch name.
3.  The extension-name shall be saved into the modules manifest.xml file as tag 'extensionName'.
4.  Modules may be dependent on Module extensions. I.e: the extension name can be included in the "Dependency" element of the module manifest file.

# Database

## SQL Code Guideline

*   **Always use lowercase ASCII printable labels**
*   **Precede Database Keywords with "ks\_"  
    **Certain table and column words are protected by the database used, so called database keyword (for example "key", "value", "user", "select" etc.). If such words are used in DDL, they shall be prefixed with "ks\_" like "ks\_user".
*   **Avoid using long database column names  
    **The column names should have a meaning full name but should be kept as short as possible. This will increase performance. You can use long variable names and set the column name to a short name as follows:
    
    > [!NOTE]
    > ```
    > @Column(name="serialno") String certificateSerialNumber;
    > ```
    
*   **Use primitive types for primary keys, if possible  
    **Whenever reasonably possible avoid using compound primary keys. Instead, try to use integer, long or UUID as primary keys. These have higher performance and take much less space in database. Please note that "generated" database keys tend to introduce other problems. E.g. the id column of asm\_reporting causes performance problems, because the key is generated from a sequence, if a certificate is created for an ASM device, a dummy certificate is written to the database to obtain the primary key before the real certificate can be created and written.
*   **Use named constraints  
    **Whenever creating new tables containing constraint definitions give them always a name / label. Unnamed constraints are difficult to be found in case of database migration. Therefore it needs much more effort to identify those constraints in database definitions in case of any manipulation to be done by a database migration. And if possible, whenever a database migration on unnamed constraints have to be done, try to change those unnamed constraints into named constraints. For details about label prefixes for constraint names see section [Database Table Description](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=3900112) - Label prefixes in the document here.  
      
    
    ### PRIMARY KEY CONSTRAINT
    
    A primary key uniquely identifies each record in a table. The naming convention for a primary key is as in the following:
    
    A Primary Key name should use the syntax "PK\_<Tablename>".  
    Each Primary Key name should have a "PK\_" prefix.  
    The first letter of a table name should be capitalized.
    
    If a table name contains more than one word then the first letter of each word should be capitalized.
    
    ### FOREIGN KEY CONSTRAINT
    
    A Foreign Key is a field in the database table that is the primary key in another table. The purpose of the foreign key is to ensure referential integrity of the data.
    
    Naming convention for Foreign Key
    
    A Foreign Key name should use the syntax "FK\_<TargetTable>\_<SourceTable>".
    
    Here: TargetTable is a table name that holds the Foreign Key and the Source Table is table name that hold the Primary Key.  
    Each Foreign Key Name should have a “FK\_” prefix.
    
    The first letter of both table names should be capitalized.
    
    ### CHECK CONSTRAINT
    
    The check constraints provides a condition for a column that must be followed by each row.  
    The naming convention for a check constraint is:
    
    The check constraint should use the syntax "CHK\_<TableName>\_<ColumnName>".  
    Each Check Constraint name should have a "CHK\_" prefix.  
    The first letter of both TableName and ColumnName should be capitalized.
    
    ### DEFAULT CONSTRAINT
    
    In the default constraint a column has a default value when any value is not provided. The naming convention for the default constraint is:  
    Default constraint should use the syntax "DF\_<TableName>\_<ColumnName>".  
    Each Default Constraint name should have a "DF\_" prefix.  
    The first letter of both TableName and ColumnName should be a capital.
    
    ### UNIQUE CONSTRAINT
    
    A Unique Constraint uniquely identifies each record in a database table. The unique constraint prevents two records from having identical values in a specific column. The naming convention for a unique constraint is:
    
    The unique constraint should use the syntax "UQ\_<TableName>\_<ColumnName">.  
    Each Unique Constraint name should have a "UQ\_" prefix.  
    The first letter of both TableName and ColumnName should be capitalized.  
    If the unique key contains more than one column then each column name is separated with an underscore (\_).
    
    ### INDEXES
    
    Indexes are special lookup tables that the database search engine can use to speed up data retrieval. The naming convention for indexes is:  
    Each index name should be use the syntax "IX\_<TableName>\_<Column">.  
    Each index name should have a prefix "IX\_".  
    Each table name and column name should start with a capital letter.  
    If the index name contains more than one word then the first character of each word should be a capital and separated with an underscore (\_).
    
    ORACLE 11 has limit of the name constraint. The length of the name has to be less than 30 characters.
    
    ### SQL Code Style  [MUL-1029](https://documentation.kobil.com/jira/browse/MUL-1029) - Getting issue details... STATUS
    
    All SQL files should have the same code style based on the target database bast code convention.  
    It might be done via IDE features or any online tool as well ([http://www.dpriver.com/pp/sqlformat.htm](http://www.dpriver.com/pp/sqlformat.htm))
    
    ORACLE instance:
    
    This is the original source code.
    
    ![](./attachments/image2020-5-14_12-51-0.png)
    
      
    This is the final code after applying code style.
    
    ![](./attachments/image2020-5-14_12-52-38.png)
    

  

## JPA and Entity definitions

**Do use entity inheritance only, where it makes sense (extends)**  
When inheritance is used with separate tables, data is always fetched from a join.  
Please note that it is not easily possible to "promote" one entity type to a sub-class type later on (for AsmUser this is solved using native queries).  
When an entity extends another entity, JPA will always read both entities automatically and will not make use of the 2nd Layer Cache. Use "extends" ONLY if the extended class is not an entity.I doubt his. Reference?

## JPA with Hibernate and CriteriaAPI

When CriteriaAPI has a number (byte, short, integer, long, float, double) or list of numbers or Enums in WhereClause, use ParameterExpression from JPA. For More detail about how to use, please read this document: [http://svn.flexsecure.local/svn/ssms/trunk/ssms-documents/development/howtos/howto-JPA-CriteriaAPI-Number-In-WhereClause.txt](http://svn.flexsecure.local/svn/ssms/trunk/ssms-documents/development/howtos/howto-JPA-CriteriaAPI-Number-In-WhereClause.txt)

## 2nd Layer Caching

**Use 2nd Layer Cache**  
Hibernate supports 2nd Layer cache. Entities which are often read and seldom written should be cacheable. Add this annotation.  
@Cache (usage = CacheConcurrencyStrategy.NONSTRICT\_READ\_WRITE)  
Please make sure that the entity (or query) region is added to respective persistence.xml files with suitable parameters.  
Please make sure that query cache entries always timeout earlier than referenced entity cache item.

# Module changes

In case somebody changes something on a module that is important for the installation of the module, the SSMS module has to be updated accordingly so that the CU can find these changes.  
The changed files have to be copied to their designated place in the SSMS\_INSTALL structure.  
For example:

*   In case of database changes:  
    The adjusted scripts need to be copied into SSMS\_INSTALL/modules/<MODULE NAME>/db. Make sure to replace the version number expression with the real version number and check that the manifest of the module is matching.  
    The manifest can be found under SSMS\_INSTALL/modules/<MODULE NAME>/  
    Only those scripts which are packed into the MIF should be copied there (HSQL should not be there, since they are not part of an installation).  
    In case of the CU the path is SSMS\_INSTALL/configutil/etc/config/configuration/db for the database scripts and SSMS\_INSTALL/configutil/etc/config/ for the manifest.

*   In case of changes to the testinstallation data (certificates or licence), the files in SSMS\_INSTALL/configutil/etc/testdata need to be updated as well.

> [!INFO]
> In case this is done in a branch workspace, it has to be checked, that the SSMS version was properly tagged and branched before changing it.

# Java Code Guidelines

1.  Use interfaces as method parameters.
    1.  Good: **public** **void** myMethod(List<Integer> myList)
    2.  Bad: **public** **void** myMethod(ArrayList<Integer> myList)
2.  Methods that receive user input must check all incoming parameters. Private methods and methods that receive no user input can check parameters. Avoid repeated checks within private methods, if the parameter was already validated in the calling method. NullPointerExceptions are not bad, if used at the right place.
3.  Methods that receive user input must throw a checked exception.
4.  A method that return a collection must return an empty collection instead off null.
5.  Never catch **Exception** and runtime exceptions you cannot handle, but do catch all Exceptions, if you can handle them better.
6.  Never catch a **RuntimeException** just to wrap it into a checked exception. Make sure that RuntimeExceptions are handled correctly on the upper levels of the call stack instead.
7.  Use unary operator for conditions.
    1.  Good: **if**(condition)
    2.  Also good (but longer): **if**(condition == **true**)
    3.  Not so good: if(!condition) (the „!" is often overlooked)
    4.  Better: **if** (condition == **false**)
    5.  Please always prefer avoiding negations over writing "== false".
    6.  Please note that "!" type of negation can be suitable in complex expressions.
8.  If you are working with files, use java File objects (java.io.File) instead of working with filenames (String). Also, think about using non-blocking NIO interfaces, if appropriate.
9.  A sessionScoped or conversationScoped bean must implement Serializable interaface. All attributes, that are not serializable, must be transient.  
    If you use **transient, ** you must ensure that the field is correctly filled, when the object gets de-serialized!
    
    > [!INFO]
    > **Injected fields must never be transient! Making them transient is a bug, even though tools like findbugs may complain, otherwise.**
    > ApplicationScoped beans *must not* be serializable, as defined in the CDI spec. Still you may need to inject an ApplicationScoped bean in classes that are *required* to be serializable (like request or session scoped beans). This is no problem!
    > When a Bean is injected, a proxy object is put to the reference as a place holder. This proxy object *is* serializable. Even more, the place holder ensures that you get a valid bean after deserialization. Tools like findbugs complain about such places, because they do not "see" the proxy object.
    
10.  Annotations:
    
    |     |     |
    | --- | --- |
    | UsedOutsideOfrequestScope | This is a marker for places, where we do not have a request scope and need to use an unmanaged entity manager, if we want to write or read something form the database.<br><br>Please note that usage of this construct should happen only during context initialization, if at all. |
    | UsedOutsideOfCDIContext | This marker should mark code places, where we do not have any CDI context right now and need to implement workarounds (like an unmanaged entity manager).<br><br>Please note that usage of this construct should happen only during context initialization, if at all. |
    | NeedsToBeReviewed | This should mark code places, where a review is missing. |
    | MoveTo | This should mark code places, which should be moved to a different place |
    
11.  UnmanagedEntityManager  
    1.  **Avoid using UnmanagedEntityManager!** Using UnmanagedEntityManager should be the exception and there must be a good reason for this.
    2.  If you are using an UnmanagedEntityManager, you must take care of commiting or rolling back transactions as well as closing of the entity manager. The helper class com.kobil.ssms.kernel.logic.jpa.EntityManagerHelper provides respective functions.
12.  Passwords must not be stored to a String, use char array instead.  
    Strings are immutable objects and passwords would stay in server memory for too long time, if String was used.
13.  Do not commit commented-out code: We have version management for this purpose. Just remove it!
14.  Always write CamelCase. Avoid using two consecutive capital letters in variable, method and class names.  
    For example:
    
    Bad:  
    SSMSDBTest  
    ASMMobileis 
    
    Good:  
    SsmsDbTest  
    AsmMobile
    
15.  Add the author name to each class that was created by you or where you did major changes.
16.  New source code must be checked with find bugs.
17.  A log4j.properties / log4j2.xml always belongs to the application and never to libraries jars. This means a SSMS library must not contain a log4j.properties file.
18.  New String Encoding:  
    When creating a String from a byte always use an encoding. Our default encoding is "UTF-8".
    
    **Wrong:**
    
    new String (byte xxxx);
    
    **Correct:**
    
    new String (byte xxxx, "UTF-8");
    
19.  Variable Names: Always use meaningful variables names. If the variable name is a class, try to stick to the class name:  
    For Example:
    
    **Bad:**
    
    ```
    WailtingListEntity transaction;
    ```
    ```
    Integer i; // Even more, because it's not primitive!
    ```
    
    **Good:**
    
    ```
    WailtingListEntity waitingListEntity;
    ```
    ```
    Integer transactionCounter;  
    
    ```
    
20.  Certain well known words may be abbreviated. For Example:
    
    1.  transactionCount trxCount or trxCnt.
        
    2.  WaitingListEntity waitingListEn
        
    3.  EntityManager em
        
    4.  EntityManagerProducer emp
        
21.  Bean name have to be the same as Class name.  
    Example Wrong:  
    @Named("**kAssignment**")  
    @ApplicationScoped  
    public class KernelAuditingAssignment {  
      
    Example Correct:  
    @Named("kernelAuditingAssignment") // Bean Name always Class Name!  
    @ApplicationScoped  
    public class KernelAuditingAssignment {  
      
    
22.  Do not use "Exceptions" and "Catch" as return values Java Catch is an resource expensive statement. Omit uses Exceptions as return values. The example below tries first to store in DB and then tries to update. A better solution would have been to check first if the property exists and then store or update without using exceptions a catch  
    `**public** **void** storeOrUpdateProperty(**final** Y uk1, **final** Z key, **final** Date expiresOn, **final** **int** flags, **final** **short** type, **final** **byte** binaryValue, **final** String strValue) **throws** PropertyLogicException {`    `    **try** {`       `       storeProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);`    `    } **catch** (PropertyLogicException e) {`       `       **if** (e.getErrorCode() == ErrorCode.*PROPERTY_ALREADY_EXIST*) {`          `          updateProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);`       `       } **else** {`          `          **throw** e;`       `       }`    `    } **catch** (PersistenceException e) {`       `       **if** (e.getCause().getMessage().contains("Duplicate entry")) {`         `         updateProperty(uk1, key, expiresOn, flags, type, binaryValue, strValue);`       `       } **else** {`         `         **throw** **new** PropertyLogicException(ErrorCode.*GENERAL_ERROR*, "Storing", e);`       `       }`    `    }``    }       `
23.  Avoid wrapping unchecked exceptions into checked exceptions.Central places in the application shall make sure that unchecked exceptions are caught and suitably handled: Usually this means that a request fails, but it could also be that SSMS cannot start or needs to stop. It is allowed to (catch-and-throw) wrap an unchecked into a checked exception, if the caller needs to specifically react on this checked exception type. E.g. wrapping a NoSuchElement exception from a JPA query with getSingleResult may make sense, if the caller needs to react on this. Wrapping a NullPointerException into a checked exception usually does not make sense at all places (It would be good, if you were able to implement a plan B for this case that is meaningful from perspective of the business logic): Such errors should usually pop up the calling stack and be handled at a central place.  
      
    
24.  Avoid using too many method / constructor parametersIf you need more than three parameters use a builder pattern for constructors and parameter classes for methods, if required. **Avoid using signature with many "primitive" parameters like (String a, String b, int c, String d, int e, int f).** This is basically unusable.

# Checking for License

The license check should not be done in every method. It is enough to check the license for a strategic method, such as login.  
For maxDevice check the license only when adding new devices.

# SVN Rules

1.  Add a commit comment naming the ticket(s) that are relevant
2.  Do not check in code that does not compile.
3.  If your commit will cause the application to malfunctioning, inform the Project/Technical leader before. Because this might interrupt other colleagues.
4.  Take care that the server could start after the commit.
5.  Broken JUnit tests on Jenkins must be fixed as soon as possible.
6.  Please be aware of that you are responsible that the Jenkins IT tests run successfully.

# Modifications and Testing

1.  Every source modification has to be 100% tested
2.  All the code must be developed in a way that allows for automated testing (test-driven development). If a feature shall be added or behavior shall be changed, it is good practice to first implement the tests (that fail) and then implement the feature so that no tests fail.
3.  Whenever feasible write JUnit. JUnits runs fully automatically.
4.  Tests that are independent of the environment shall be implemented as unit tests. (E.g. a test that asserts proper handling of null parameters in a SOAP call does not require the database to be present).
5.  If JUnit will require too much work to develop due to much mocking and there is an Integrity-Test which can cover this, then you may do without JUnit.
6.  Some aspects cannot be covered by IT or Unit tests and therefore need to be covered with KTU or other types of tests. These are:
    1.  Really invoking SOAP over the network stack. However, the functionality can still be tested in IT tests as well as all / most of the error handling can already be tested in Unit tests (and shall be tested there!) We would assume that JAX-WS framework does work as intended.
    2.  Simulating a real virtual device (we need KTU to use XML-RPC-clients, if they work).
    3.  Using cluster communication (this is also not supported by KTU at the moment).
    4.  Using communication to address book server or RIAK.

In such cases, use automated frameworks where possible (e.g. KTU).

## Modification Information (What's New ….)

Sources modifications which are not part of the Project-Charter and which has impact on documentation and QA has to be well documented at [https://kred01.kobil.com/projects/ssms/wiki/SSMS\_Releases](https://kred01.kobil.com/projects/ssms/wiki/SSMS_Releases).  
Here are several wiki pages to keep track of all changes and known Issues for all SSMS Versions. Changes done in SSMS during development stage that need QA and Documentation department attention, have to be documented in the wiki pages "New to X.X.X". Whenever closing a ticket, please estimate if your changes will change the GUI or the functionality of SSMS and if yes write a comment in "New to X.X.X". Write the technical expertise name and the matching ticket number for this change, so that QA and Documentation department can contact the expertise direct.  
Regarding Bugs, process is described in the next Section.  
Features are modelled as feature tickets in Redmine. Either the Feature ticket or the respective Story shall be linked to the release version. Feature description is the body of the Feature ticket, optionally, description can be put to the release note field. If a feature is merged to other branches, "Ref." tickets need to be created and assigned to the target version (i.e. copy the original Feature or Story ticket and prepend the title with "Ref."; assign the copy to the target version.)

## Delta Releases

Delta release is a version that was derived from an already fully QA tested version.  
In this case QA will only do tests for all changes (delta) done since last full tested Version.  
So, here we have to be more careful and have to document exactly all changes and document this in the "What's New". Change which are not in the wiki pages won't be tested by QA and will be very prone to K.O. bugs at customers.

## Bugs found on a Released-Version

For any bug, a bug ticket needs to be created and assigned to the version that would next be released in respective branch (e.g. ASM 2.1.7, if 2.1.7 would be release next in MS9 branch). **Immediately fill out the "release notes" field in the sense of a known issue**. Please phrase the text so that a customer can read and understand (proper English, same terms that are also used in SSMS manuals, easy-to-understand kind of explanation). The known issue shall point out, which effects a bug can have for a customer. If, while working on the bug, a work around is determined, add this as a work-around description to the release notes field. Finally, if the bug is solved, have the ticket point to the version, the bug was solved with, and rephrase it as a bug fix (e.g. "This bug has been fixed").  
If the bug applies to other branches (including TRUNK), create a Ref-Ticket accordingly. Ref.-Tickets to not necessarily have an own Release-Notes field. If the same description applies as in the original ticket, refer to this.  
Special case is a bug that is solved with a "work-around" in branch (? Release Notes for this version should state this as a known issue claiming that the bug was solved with a work-around). Here a "real" bug fix ticket shall be done in TRUNK (and optionally in other branches) to cover the "real" fix of the problem. Still this ticket should reference the original bug ticket and shall be prepended with "Ref.", but now it has different content and an own ReleaseNotes field.

# Writing Technical Documentation

## Describe the technical concepts

Describe the technical concepts, such as data flow, sequences and items which need special attention. Add technical requirements which are not included in the Project-Charter or other documents.

## Avoid long sentences.

Try to avoid long sentences and long text passages. Use short sentences and use todo-lists.

## Repetition Requirements

Do not repeat or translate text which does already exist in other documentation like Project-Charters etc.

## Repetition of Protocol specifications

Do not repeat protocol specifications which are already specified in an extra document. Do only references.

## UML Diagrams

Use UML diagrams (Sequention, Flow chart) when possible instead of writing long text passages. In most cases even Word-Table would be also enough to use as sequential diagrams. Free open source software is [http://www.umlet.com/](http://www.umlet.com/). Umlet can also be installed as an eclipse plugin.

# Logging

SSMS use Log4j for logging. From SSMS 2.7 (MS8) we will use the new version Log4j version 2.  
The SSMS Log files are not only read by KOBIL developers but also from customers and 2nd Level Support. Customers may have tools which read and evaluate the SSMS Log files automatically.  
Here is a description about the log levels and how to use them

1.  Never write confidential data to Logfiles, such as passwords etc..
2.  Do ONLY write the Java Stack-Trace when it is really necessary. The Java-Stack trace makes the log files bigger and complex.
3.  For Log-Level: FATAL, ERROR, WARNING and INFO, use message text that customer and 2nd Level Support really understand what you mean. Avoid using framework names or deep technical words.

| Log-Level | Description |
| --- | --- |
| Fatal | *   This will only be used if SSMS cannot start its operation.<br>*   The Message should be very meaningful for the SSMS operator and informs him why this happens and what to do.<br>*   For Example: No connection to Database<br>    *   Wrong message: JPA Exception at… OR Hibernate or JDBC Exception etc..  <br>        *This is wrong because customer administrator has no knowledge of the frameworks we are using. * <br>    *   Correct Message: SSMS cannot establish a connection to database with URL "jdbc:……".  <br>        *Please verify that the Database is up and running and verify the DB user credentials.* |
| Error | When SSMS loggs an error entry, this means that the customer or 2ndLevel support must take actions.   <br>For Example:<br><br>*   License Expired, or will expire soon. <br>*   Got wrong data from DB. <br><br>The "Error" log level and the level "Warning", described in the following chapter, should also be used to log internal exceptions. Though it might be difficult to distinguish between both, the rule should be that:<br><br>*   Error is used, if "something serious" happened with SSMS with usually will lead into an important malfunction of SSMS. It should be used very seldomly. Example: The new user could not be added because of a "PersistenceException" of the database.<br>*   Warning is used, if an internal exception occurs, but the SSMS will normally continue to run without further problems. Nevertheless those exceptions should be checked by the support or developer what can be done to avoid the exception. It should be used in most cases.Example: The new user could not be added because of an "internal logic exception" like: "user already exists". |
| Warning | Customer and 2ndLevel support shall check this issue. <br><br>*   For Example: SSMS receives wrong packets, this *could* be an intrusion. |
| Info | This level can inform the customer.   <br>For example:  <br><br>*   Operator fail to login due to wrong credentials.<br>*   Push-Notification was sent successful |
| Debug | *   This is a KOBIL internal issue.<br>*   This Level is not intended for productions. In production this level should only be set if instructed by development to do so.<br>*   Never write confidential data to log files, such as passwords etc..<br>*   Even in this level, try to keep the Log-file as small as possible. For example to log entries on every background task is called. |
| Trace | *   This is a KOBIL internal issue.<br>*   This Level is not intended for productions. In production this level should only be set if instructed by development to do so.<br>*   Never write confidential data to log files, such as passwords etc..<br>*   Here we can put entries which have more data in it. |

# API Description

The API description will be done directly in the source using Java doc. In Tech-Spec make only a reference to the JAVA DOC. An overview list of all methods may be included in the document.  
For design create the classes as stubs and write the method signatures only.  
/\*\*  
\* Locks a user by a given userID String.  
\*  
\* **@param** uidThe user id.  
\* **@param** reasonKeyThe resource bundle key of the reason for the locking.  
\*  
\* **@return**True if the user could be locked, else false.  
\*  
\* **@throws** PamLogicException  
\* PamLogicException.NOT\_PAM\_USERif the user does not have an assigned password.  
\*/  
**private** **boolean** lockUser(**final** String uid, **final** String reasonKey) **throws** PamLogicException {  
**//TODO**  
**Throw new Exception ("Method not implemented");**  
}

### Avoid useless comments

Avoid useless comments such as: Bad: /\*  
\* @param List<Items> this is the list of the items  
\* @param uidthe user id  
\*/  
Good  
/\*

*   @param List<Items> if null an exception is thrown. If empty the items will be ignored. \* Invalid itmes will be ignored.

@param userIdThis must be set to a valid existing userid.  
\*/

## Write Enum and Classes in Source

Do not describe every ENUM and class variables. Write the Enums direct in JAVA Doc and make a good description in the Java source.  
Example:  
Not so good:  
Work has to be done twice. After code implementation and changes the document is not synchronized with the implementation.

### Class SecovidAuditingSubjects

This section defines all audited subjects of module SecOVID. **To be done**

|     |     |
| --- | --- |
| **SubjectKey** | **Description** |
| **ADVANCEDSETTINGS** |     |
| **OTP** |     |
| **STP** |     |
| **TOKEN** |     |
| **TOKENIMPORT** | ?   |
| **USER** |     |

It has to be placed in the module specific logic package for auditing.  
**Good:**  
In Doc just only mention the name of the class. The code is written only once Java including the comments. Here there is no need to write first in Word and then copy and paste again in Java.  
After modification the document is still valid.  
/\*\*  
\* **@author** XXXXX  
\*  
\* This Enumarate the 'Audition subjects for SecOVID Modeul  
\*  
\*/  
**public** **enum** SecovidAuditingSubjects {  
/\*  
\* Actions: modify  
\*/  
*ADVANCEDSETTINGS*,  
/\*  
\* Software OneTime Password, actions enable, disable  
\*/  
*OTP*,  
/\*  
\* Static Token Password. Actions: edit, add  
\*/  
*STP*,  
/\*  
\* Token subject can have action such as delete, import, assign  
\*/  
*TOKEN*,  
/\*  
\* Actions: token improt  
\*/  
*TOKENIMPORT*,  
/\*  
\* User View, may have actions Delete, add.  
\*/  
*USER*;  
}

  

## Database Table Description

The database table description can also be directly written in SQL Script. SQL Script is understandable for all developers. Therefore, instead of writing word tables, you may immediately write the SQL Scripts and make a reference or copy past the SQL Script into the document.  
For Example:  
**CREATE** **TABLE** smm\_message\_body (  
   messageId BIGINT **NOT** **NULL**,  
   message LONGBLOB **NOT** **NULL**,  
   signature VARBINARY(256),  
   templateVariables MEDIUMTEXT,  
   **CONSTRAINT** PK\_smm\_message\_body\_msgid **PRIMARY** **KEY** (messageId),  
   **CONSTRAINT** FK\_smm\_message\_body\_msgid **FOREIGN** **KEY** (messageId) **REFERENCES** smm\_message(messageId) **ON** **DELETE** **CASCADE**  
)

**Please note:** constraints are always to be defined with a name / label. Do not use unnamed constraints because in case of a database migration unnamed constraints are expensive to be found.  
In old installation scripts there are very often unnamed constraints to be found. Whenever writing new table definitions you are advised to use named constraints. In case an existing table needs to be updated or transformed some how, refactor unnamed constraints into named constraints.

**Label Prefixes for constraints**

Use following prefixes for different constraint types:

| constraint type | label |
| --- | --- |
| Primary Key | PK\_ |
| Foreign Key | FK\_ |
| Unique (Key) | UK\_ |
| Index | IX\_ |
| Check Constraint | CONS\_ |
| *Oracle specific* |     |
| Sequence | inc\_ |

  

# CDI-Context and EntityManager Injection

All SSMS beans have to run in a CDI-Request-Context. A SessionContext is created as required.  
So the EntityManager can always be injected and there will not be the need to use unmanagedEntityMager.  
Wherever we do not have a request-context like in jgroup-Callbacks, servlet-init, filter init method etc, we create a request context.  
Here is the example to create a request context:  
\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_  
 WeldRequestContext requestContext = **null**;  
 **try** {  
      requestContext = WeldContextUtils.*activateRequestContext*();  
      connectionConfig = kernelConfigLogic.retrieveConnectionConfig(nodeId)  
                   ...  
...     
      } **finally** {  
             WeldContextUtils.*deactivateRequestContext*(requestContext);  
      }  
**Please always use try and finally to be 100% sure that you are closing the context!**

Integer transactionCounter;