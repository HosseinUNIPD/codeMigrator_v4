# Licensing Procedure for Kubernetes/OpenShift for SSMS 3.4++

> Main Page will be here now: [New production install](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=82184291)

## SSMS 3.4++ and later

1.  Adjust helm values.
    1.  Set helm chart parameter **testInstallation** to **false.** Note - when using "testInstallation: true", this install could NOT become registered/licensed lateron. The production-install is triggered by key/value testInstallation: false (default is true).  
          
        
    2.  Set the helm chart parameter caKeyStorePassphrase to your desired CA passphrase. Also ensure to configure parameter countryCode, organization and email under section ssms:certificate for the used "values.yaml"  
        
        When doing a fresh new installation for mPower covering SSMS 3.4++ configure the loaded "values.yaml" to cover as follow. Note - these values are fixed once the CSR and Licensing is completed/done - and should be set as appropriate.    
            `    Section:  global:ssms`
        
                      `              caKeyStorePassphrase:  <your_phrase>`
        
          
            `    Section:  ssms:certificate:`
        
                      `              **testInstallation: false**`  
                      `              superAdmin:`
        
                        `                countryCode: EN`  
                        `                organization: "DEMO INC"`  
                        `                email: [admin@example.com](mailto:admin@example.com)`
        
          
        
    3.  In case of "Migration install" - using the existing SSMS-database for new deployed services hosted on Kubernetes the license procedure is not required. Create the "ssms-local-config" secret and adopt the "caKeyStorePassphrase" as appropriate as this allows the SSMS-service accessing the SSMS-DB-data covering the existing license (more info here [Migration install](https://documentation.kobil.com/confluence/pages/viewpage.action?pageId=82184281) )  
          
        
2.  Helm install KOBIL SSMS (as part of the mPower deployment)  
    1.  Monitor the job pod named "<release>-ssms-master-config". The logs will indicate that the Certificate Sign Request (CSR) has been generated. It is normal for the job to fail after this step. The helm deployment can be uninstalled at this stage to avoid a restart loop, but this is not necessary.  
          
        
3.  Acquire the CSR from the secret called "ssms-certificate-sign-request" from the namespace where KOBIL SSMS was installed (obsolete for 1.c "Migration install") and provide the "ssms-csr.p10" to Kobil Support or Project Team.  
    1.  An example command for kubernetes is:
        
        ```
        kubectl get secret -n <namespace> ssms-certificate-sign-request \
                -o jsonpath='{.data.ssms-csr\.p10}' | base64 --decode > ssms-csr.p10
        ```
        
4.  Acquire an SSMS license from KOBIL with the CSR as per above command  
      
    
5.  Import the license into a secret named "ssms-license" in the namespace where SSMS should be installed  
    1.  An example command for kubernetes is (note that the filename **must** be licen**s**e.zip):
        
        ```
        kubectl create secret generic -n <namespace> \
                ssms-license --from-file=license.zip
        ```
        
6.  Run again helm install or a helm upgrade.   
    Monitor the new "ssms-master-config" pod. It should log that the license was applied. Due to delay for getting the "license.zip" file the initial "helm install" processing might terminated leaving the "RELEASE" deployment in status "failed". This may cause "helm upgrade" to fail as there is no valid RELEASE deployment. In this case run a "helm uninstall" and re-running the "helm install" using the very same Cluster and Namespace which was used to creating the CSR secret. The "helm uninstall" will remove the "ssms-certificate-sign-request", but having the created "ssms-license" secret still valid. At this time the "helm install" will run fine and completes the registered SSMS-setup.  
      
    Verification for successful load of "ssms-license" k8s secret is by logged line in the "ssms-master-config" pod log covering:  
         "Trying to get the certificate and license zip from k8s secret."    and    "Certificate and license zip file was processed. New license installed."