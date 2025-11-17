# SSMS permission dependencies

This page has been prepared for the following task ( MUL-1467).  
  
  

| Permission\_Name | Dependencies  | Description |
| --- | --- | --- |
| SSMS\_VIEW | all permissions depens on this permission. | Authentication for SSMS |
| KERNEL\_VIEW | SSMS\_VIEW | Display Administration view |
| SVM\_VIEW | SSMS\_VIEW | Display SVM view |
| ASM\_VIEW | SSMS\_VIEW | Display ASM view |
| SSMS\_SYSTEMINFO | SSMS\_VIEW, KERNEL\_VIEW | Display system information view |
| SSMS\_ACCESS\_MANAGEMENT\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display access management view |
| SSMS\_OPERATOR\_VIEW | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW | Display operator and certificates view |
| SSMS\_SERVER\_SSL\_CERT\_CREATE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW,SSMS\_OPERATOR\_VIEW | Create Server SSL Certificate |
| SSMS\_OPERATOR\_CERT\_DOWNLOAD | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW,SSMS\_OPERATOR\_VIEW | Download certificates |
| SSMS\_OPERATOR\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW,SSMS\_OPERATOR\_VIEW | edit operator |
| SSMS\_ROLEPERMISSION\_VIEW | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW | Display role permissions view |
| SSMS\_ROLEPERMISSION\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW,SSMS\_ROLEPERMISSION\_VIEW | edit role permissions |
| SSMS\_ROLE\_VIEW | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW | Display roles view |
| SSMS\_ROLE\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_ACCESS\_MANAGEMENT\_VIEW,SSMS\_ROLE\_VIEW | edit roles |
| SSMS\_TENANT\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display tenant view |
| SSMS\_TENANT\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_TENANT\_VIEW | edit tenant |
| KERNEL\_USER\_VIEW  | SSMS\_VIEW, KERNEL\_VIEW | Display administration users view |
| SSMS\_USER\_MANAGE  | SSMS\_VIEW, KERNEL\_VIEW,KERNEL\_USER\_VIEW  | ```<br>Edit users<br>``` |
| SSMS\_PORTAL\_SERVICES\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display portals view |
| SSMS\_PORTAL\_SERVICES\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_PORTAL\_SERVICES\_VIEW | edit portals |
| SSMS\_LICENCE\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display licences view |
| SSMS\_LICENCE\_UPLOAD | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_LICENCE\_VIEW | Upload licences |
| SSMS\_CA\_VIEW | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_LICENCE\_VIEW | Display CA-Settings and tools |
| SSMS\_CA\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_LICENCE\_VIEW,SSMS\_CA\_VIEW | Edit CA-Password and download CA-Certificate |
| KERNEL\_AUDITING\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display audit view |
| KERNEL\_MONITORING\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display monitoring view |
| KERNEL\_IAM\_SETTINGS\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display IAM settings view |
| KERNEL\_IAM\_SETTINGS\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,KERNEL\_IAM\_SETTINGS\_VIEW | Edit IAM settings   |
| KERNEL\_ADVANCED\_SETTINGS\_VIEW  | SSMS\_VIEW, KERNEL\_VIEW | Display administration Advanced-Settings view |
| SSMS\_ADVANCED\_SETTINGS\_MANAGE  | SSMS\_VIEW, KERNEL\_VIEW,KERNEL\_ADVANCED\_SETTINGS\_VIEW  | ```<br>Edit Advanced-Settings<br>``` |
| SSMS\_EVENT\_REQUEST\_VIEW | SSMS\_VIEW, KERNEL\_VIEW | Display event requests view |
| SSMS\_EVENT\_REQUEST\_MANAGE | SSMS\_VIEW, KERNEL\_VIEW,SSMS\_EVENT\_REQUEST\_MANAGE | Processing event requests |
| SVM\_USER\_VIEW | SSMS\_VIEW, SVM\_VIEW | Display SVM users view |
| SSMS\_USER\_MANAGE  | SSMS\_VIEW, SVM\_VIEW,SVM\_USER\_VIEW | ```<br>Edit users<br>``` |
| SVM\_USER\_CERTIFICATE\_VIEW | SSMS\_VIEW, SVM\_VIEW | Display SVM user certificates view |
| SVM\_USER\_CERTIFICATE\_MODIFY | SSMS\_VIEW, SVM\_VIEW,SVM\_USER\_CERTIFICATE\_VIEW | Modify SVM user certificates |
| SVM\_USER\_CERTIFICATE\_MANAGE | SSMS\_VIEW, SVM\_VIEW,SVM\_USER\_CERTIFICATE\_VIEW | Import and Delete SVM user certificates |
| SVM\_ISSUER\_CERTIFICATE\_VIEW | SSMS\_VIEW, SVM\_VIEW | Display SVM issuer certificates view |
| SVM\_ISSUER\_CERTIFICATE\_MODIFY | SSMS\_VIEW, SVM\_VIEW,SVM\_ISSUER\_CERTIFICATE\_VIEW | Modify SVM issuer certificates |
| SVM\_ISSUER\_CERTIFICATE\_MANAGE | SSMS\_VIEW, SVM\_VIEW,SVM\_ISSUER\_CERTIFICATE\_VIEW | Import and Delete SVM issuer certificates |
| ASM\_DEVICE\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display device view |
| ASM\_DEVICE\_MODIFY | SSMS\_VIEW, ASM\_VIEW,ASM\_DEVICE\_VIEW | Lock & Unlock devices |
| ASM\_DEVICE\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_DEVICE\_VIEW | Delete devices |
| ASM\_DEVICE\_PROPERTIES\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display device properties view |
| ASM\_USER\_PROPERTIES\_VIEW | SSMS\_VIEW, ASM\_VIEW,ASM\_DEVICE\_PROPERTIES\_VIEW | Display user properties view |
| ASM\_GROUP\_PROPERTIES\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display group properties view |
| SSMS\_GROUP\_VIEW  | SSMS\_VIEW, ASM\_VIEW | Display groups view |
| SSMS\_GROUP\_MANAGE  | SSMS\_VIEW, ASM\_VIEW,SSMS\_GROUP\_VIEW | Edit groups |
| SSMS\_AUTO\_GROUPING  | SSMS\_VIEW, ASM\_VIEW,SSMS\_GROUP\_VIEW | Executing auto grouping functionality |
| ASM\_USER\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display users view |
| ASM\_USER\_CERT\_CREATE | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW | Create user certificate |
| ASM\_USER\_ACTIVATION\_CODE\_VIEW | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW | Display activation code view |
| ASM\_USER\_ACTIVATION\_CODE\_MODIFY | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW,ASM\_USER\_ACTIVATION\_CODE\_VIEW | Edit activation number |
| SSMS\_GROUP\_MANAGE  | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW | Edit groups |
| SSMS\_USER\_MANAGE  | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW | Edit users |
| ASM\_USER\_MODIFY | SSMS\_VIEW, ASM\_VIEW,ASM\_USER\_VIEW | Lock & Unlock users |
| ASM\_APP\_VERSIONS\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display App-version view |
| ASM\_APP\_VERSIONS\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_APP\_VERSIONS\_VIEW | Edit versions |
| ASM\_APP\_BUNDLE | SSMS\_VIEW, ASM\_VIEW,ASM\_APP\_VERSIONS\_VIEW,ASM\_APP\_VERSIONS\_MANAGE | Create App-Bundle |
| ASM\_VERSION\_UPDATE\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display Version-Update view |
| ASM\_VERSION\_UPDATE\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_VERSION\_UPDATE\_VIEW | Edit Version-Update |
| ASM\_PUSH\_NOTIFICATION\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display push notification configuration view |
| ASM\_PUSH\_NOTIFICATION\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_PUSH\_NOTIFICATION\_VIEW | Edit push notification configurations |
| ASM\_MASS\_REACTIVATION\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display mass reactivation configuration view |
| ASM\_MASS\_REACTIVATION\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_MASS\_REACTIVATION\_VIEW | Edit mass reactivation configurations |
| ASM\_STATISTICS\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display statistics view |
| ASM\_STATISTICS\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_STATISTICS\_VIEW | Export statistics |
| ASM\_TOKEN\_SIGNERS\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display token signers view |
| ASM\_TOKEN\_SIGNERS\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_TOKEN\_SIGNERS\_VIEW | Edit token signers |
| ASM\_TOKEN\_POLICIES\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display token policies view |
| ASM\_TOKEN\_POLICIES\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_TOKEN\_POLICIES\_VIEW | Edit token policies |
| ASM\_IAM\_MANAGE | SSMS\_VIEW, ASM\_VIEW | Add/Remove IAM cached keys |
| ASM\_REPORTING\_VIEW | SSMS\_VIEW, ASM\_VIEW | Display ASM reporting view |
| ASM\_REPORTING\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_REPORTING\_VIEW | Create usage report |
| ASM\_ADVANCED\_SETTINGS\_VIEW  | SSMS\_VIEW, ASM\_VIEW | ```<br>Display ASMAdvanced-Settings view<br>``` |
| DB\_TEXT\_RESOURCE\_VIEW | SSMS\_VIEW, ASM\_VIEW,ASM\_ADVANCED\_SETTINGS\_VIEW  | Display text resources view |
| DB\_TEXT\_RESOURCE\_MANAGE | SSMS\_VIEW, ASM\_VIEW,ASM\_ADVANCED\_SETTINGS\_VIEW ,DB\_TEXT\_RESOURCE\_VIEW | Edit text resources |
| ASM\_CA\_CREATE | There is no dependency for this permission. | Permission to create CA certificate |
| PAM\_VIEW | SSMS\_VIEW | Display password authentication module |
| PAM\_USER\_VIEW | SSMS\_VIEW,PAM\_VIEW | Display users view |
| PAM\_USER\_PASSWORD\_MANAGE | SSMS\_VIEW,PAM\_VIEW,PAM\_USER\_VIEW | Modify user password |
| PAM\_USER\_MODIFY | SSMS\_VIEW,PAM\_VIEW,PAM\_USER\_VIEW | Modify users |
| PAM\_REPORTING\_VIEW | SSMS\_VIEW,PAM\_VIEW | Display reporting view |
| PAM\_ADVANCED\_SETTINGS\_VIEW  | SSMS\_VIEW,PAM\_VIEW | ```<br>Display PAM Advanced-Settings view<br>``` |
| SECOVID\_VIEW | SSMS\_VIEW | Display SecOVID module |
| SECOVID\_TOKEN\_VIEW | SSMS\_VIEW,SECOVID\_VIEW | Display SecOVID token view |
| SECOVID\_TOKEN\_MODIFY | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_TOKEN\_VIEW | Lock & Unlock SecOVID token |
| SECOVID\_TOKEN\_MANAGE | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_TOKEN\_VIEW | Delete SecOVID token,  <br>Assign & Unassign users,  <br>Activate and De-activate OTP password,  <br>Create SoftToken |
| SECOVID\_IMPORT\_TOKENS | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_TOKEN\_VIEW | Import and Export SecOVID Tokens |
| SECOVID\_USERS\_VIEW | SSMS\_VIEW,SECOVID\_VIEW | Display SecOVID users view |
| SECOVID\_USERS\_MODIFY | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_USERS\_VIEW | Lock & Unlock SecOVID user |
| SSMS\_USER\_MANAGE  | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_USERS\_VIEW | Edit users |
| SSMS\_GROUP\_MANAGE  | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_USERS\_VIEW | Edit groups |
| SECOVID\_STP\_VIEW | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_USERS\_VIEW | View permitted Static-Time-Password information |
| SECOVID\_STP\_MANAGE | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_USERS\_VIEW,SECOVID\_STP\_VIEW | Create & Delete Static-Time-Password (STP) |
| SECOVID\_GROUPS\_VIEW | SSMS\_VIEW,SECOVID\_VIEW | Display SecOVID groups view |
| SSMS\_GROUP\_MANAGE  | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_GROUPS\_VIEW | Edit groups |
| SSMS\_AUTO\_GROUPING | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_GROUPS\_VIEW | Executing auto grouping functionality |
| SECOVID\_GROUPS\_MODIFY | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_GROUPS\_VIEW | Create soft-token,Lock ,Unlock and Delete STP for all SecOVID users of this group |
| SECOVID\_REPORTING\_VIEW | SSMS\_VIEW,SECOVID\_VIEW | Display SecOVID reporting view |
| SECOVID\_ADVANCED\_SETTINGS\_VIEW  | SSMS\_VIEW,SECOVID\_VIEW | ```<br>Display SECOVID Advanced-Settings<br>``` |
| DB\_TEXT\_RESOURCE\_VIEW  | SSMS\_VIEW,SECOVID\_VIEW,SECOVID\_ADVANCED\_SETTINGS\_VIEW  | Display text resources view --under Secovid module |
| SOM\_VIEW | SSMS\_VIEW | Show SecOPTIC module |
| SOM\_TOKEN\_VIEW | SSMS\_VIEW,SOM\_VIEW | Display SecOPTIC token view |
| SOM\_TOKEN\_MODIFY | SSMS\_VIEW,SOM\_VIEW,SOM\_TOKEN\_VIEW | Lock and unlock of SecOPTIC tokens |
| SOM\_TOKEN\_MANAGE | SSMS\_VIEW,SOM\_VIEW,SOM\_TOKEN\_VIEW | Remove SecOPTIC token |
| SOM\_USERS\_VIEW | SSMS\_VIEW,SOM\_VIEW | Display SecOPTIC users view |
| SOM\_USERS\_MODIFY | SSMS\_VIEW,SOM\_VIEW,SOM\_USERS\_VIEW | Create and delete activation codes |
| SSMS\_USER\_MANAGE  | SSMS\_VIEW,SOM\_VIEW,SOM\_USERS\_VIEW | Edit users |
| SOM\_TOKEN\_VIEW | SSMS\_VIEW,SOM\_VIEW,SOM\_USERS\_VIEW | Show display button on SecOPTIC user tab |
| SOM\_REPORTING\_VIEW | SSMS\_VIEW,SOM\_VIEW | Display SecOPTIC reporting view |
| SOM\_ADVANCED\_SETTINGS\_VIEW  | SSMS\_VIEW,SOM\_VIEW | ```<br>Display SecOPTIC Advanced-Settings<br>``` |