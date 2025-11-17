# Headless SSMS Scope

> [!WARNING]
> This page is not up-to-date!   
> While general information and flows stay the same, at least the following has changed in recent versions:
> *   ETCD is not used anymore; meta-config is stored in ConfigMaps / secrets instead

  

```
  
This page is created to clarify the scope of Headless SSMS and shows the current status of project. Headless SSMS based on project ([Reproducible and automated deployment of SSMS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25756065)) and still continue to develop. MultiTenancy and migration  
from existing SSMS to SSMS running on kubernates environment just added. There is short summary related with [Reproducible and automated deployment of SSMS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25756065) on below: 
```

#### **[Reproducible and automated deployment of SSMS](https://documentation.kobil.com/confluence/display/SSMS/Reproducible+and+automated+deployment+of+SSMS)**

 - All configurations that are taken from Configuration Utility are written to a json file.

  - This Json file is stored at ETCD ( a database already exist on k8s enviroment )

 - Flag mechanism is used to guarantee master installation. Other pods will continue as a slave. Also Flag status is stored at ETCD.

 - There is only one Headless Image and two different yaml file. ( management and service are two different pods now. )

 - Migration from existing SSMS to kubernetes environment and external loadbalancer topics are not solved.

 - Planned to use for automated Tests, it is not focused directly to customers.

We should changed some points and find solutions to make it usable for customers. Therefore; Headless SSMS is required seperately from  ([Reproducible and automated deployment of SSMS](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=25756065)) and clarify all scopes. Still unclear points exist and we need to clarify them. There is a potential customer who want to use it but their requests are different. Also we need a roadmap for customers.  Below part explain Headless SSMS and open points should be discussed.

  

**Headless SSMS**

 \- All configurations that are taken from Configuration Utility are written to a json file.

  - This Json file is stored at ETCD ( a database already exist on k8s enviroment )

  - Flag mechanism is used to guarantee master installation. Other pods will continue as a slave. Also Flag status is stored at ETCD.

 - Config.xml and external keystore belong to existing SSMS is stored at ETCD for migration.

 - There is only one Headless Image and two different yaml file. ( management and service are two different pods now. )

 -  Loadbalancer are not solved and kubernates ports should be managed. 

 - It is focused directly to customers.

  

**Current Status of Headless SSMS**

Headless SSMS is working with fresh installation and migration. There is a problem that is solved quickly to continue project. We can't managed ports on kubernates as a java team. Especially; Devices belong to SSMS that is non-migrated will have problem. Because they use 443 and 80 ports but

kubernates use ports range: 30000-32767. Maybe SCP team can solve this issue. These question should be clarify : "*how to make kuberentes cluster available to the outside (reverse proxy / balancer)* ? ".  There is short description explains how to run SSMS on k8s enviroment:  
  
*Step-1: Put configuration files to ETCD with external tool.*  
![](./attachments/image2020-2-28_16-8-6.png)

  

*Step-2: Change yaml files according to your enviroment and run below command:*

*"kubectl -n ssms create -f ssms-mgt-statefulset.yaml -f ssms-svc-statefulset.yaml"*

*![](./attachments/image2020-2-28_16-20-22.png)

*

*Step-3: Check new ports to access SSMS with below command:  
"kubectl -n ssms get services"*

![](./attachments/image2020-2-28_16-37-25.png)

*Step-4: Check SSMS is working correctly from GUI  
*"[https://192.168.3.28:30213/ssms-gui/faces/helpdesk/index.jsp](https://192.168.3.28:30213/ssms-gui/faces/helpdesk/index.jsp)"   
![](./attachments/picturemessage_suejj0ce.0iy.png)

**Unsolved Problems**

A skype call  and and co-operation among teams would be beneficial to solve this issues:  

 - We can't managed ports currently. Ports in the range: 30000-32767. We should made a port-forwarding somehow to use 443 and 80 ports. Maybe, SCP team can solve this issue.

 - How to make kubernates cluster available to the outside (reverse proxy / balancer). Current approach is to use the partition router for this purpose. 

  

**Customer Requirements**

Product Owners and developers who knows kubernates and openshift enviroments better should decide these requirements and prepare a roadmap :  

\-  Kobil suggest that using ETCD as a separate pod but customer doesn't want to deal with ETCD separately and want to manage everything from Openshift environment.

\-  Customer suggest to mount an NFS in the pod, resulting in all members of cluster having access to any configuration that’s stored there. Also they explained how to solve lock mechanism by using environment variable. They suggest to add a new environment variable such as:  

```
  

```
```
oc set env dc/your-app-name \
```
```
ETCD_FLAG=true
```

While pod is running, it will check flag from enviroment.

\-  Customer's main request is using Openshift Features instead of ETCD.