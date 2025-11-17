# Fix PKCS#12 issue "Keystore contains too many certificates"

SSMS sometimes rejects to import a PKCS#12 key store file to push notification configuration. Instead it shows the error message "Keystore contains too many certificates". 

  

![](./attachments/image2021-1-7_9-9-23.png)

IAIK crypto provider implementation is used to manage PKCS#12 key stores. It requires that the private key and the corresponding public key certificate are annotated with the same *friendly name*. But this is not the case. As it finds two names on import, it concludes that there are two different certificates. You can check that as follows: 

```
$ openssl pkcs12 -in some.p12 -info
Enter Import Password:
MAC: sha1, Iteration 1
MAC length: 20, salt length: 8
PKCS7 Encrypted data: pbeWithSHA1And40BitRC2-CBC, Iteration 2048
Certificate bag
Bag Attributes
friendlyName: Apple Push Services: com.ybd.mt.ssms
localKeyID: 1E A5 92 9E 47 10 89 29 16 C2 97 E6 C3 D8 D7 FE 46 03 D0 B9
subject=UID = com.ybd.mt.ssms, CN = Apple Push Services: com.ybd.mt.ssms, OU = 7BQ7NB3X77, O = Flexsecure GmbH, C = DE

issuer=C = US, O = Apple Inc., OU = Apple Worldwide Developer Relations, CN = Apple Worldwide Developer Relations Certification Authority

-----BEGIN CERTIFICATE-----
...
-----END CERTIFICATE-----

PKCS7 Data
Shrouded Keybag: pbeWithSHA1And3-KeyTripleDES-CBC, Iteration 2048
Bag Attributes
friendlyName: DEMO ALPHA
localKeyID: 1E A5 92 9E 47 10 89 29 16 C2 97 E6 C3 D8 D7 FE 46 03 D0 B9
Key Attributes: <No Attributes>
```

You see that 

*   Certificate bag has `friendlyName: Apple Push Services: com.ybd.mt.ssms` 
*   Keybag has `DEMO ALPHA` 

## Step-by-step guide

1.  Export key to PEM format: 
    
    ```
    $ openssl pkcs12 -in candidate.p12 -out key.pem -nocerts
    Enter Import Password:
    Enter PEM pass phrase:
    Verifying - Enter PEM pass phrase:
    ```
    
2.  Export certificate to PEM format:
    
    ```
    $ openssl pkcs12 -in candidate.p12 -out cert.pem -nokeys
    Enter Import Password:
    ```
    
3.  Import key and certificate to a new PKCS#12 file
    
    ```
    $ openssl pkcs12 -export -out fixed.p12 -in cert.pem -inkey key.pem -name "DEMO ALPHA"
    Enter pass phrase for key.pem:
    Enter Export Password:
    Verifying - Enter Export Password:
    ```
    
4.  Both bags now have the same friendly name as expected.

  

## Related articles

*   Page:
    
    [Release Notes SSMS 3.9.250808](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250808)
    
*   Page:
    
    [Release Notes SSMS 3.7.250731](/confluence/display/SSMS/Release+Notes+SSMS+3.7.250731)
    
*   Page:
    
    [Release Notes SSMS 3.7.250708](/confluence/display/SSMS/Release+Notes+SSMS+3.7.250708)
    
*   Page:
    
    [Release Notes SSMS 3.9.250514](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250514)
    
*   Page:
    
    [Release Notes SSMS 3.9.250221](/confluence/display/SSMS/Release+Notes+SSMS+3.9.250221)