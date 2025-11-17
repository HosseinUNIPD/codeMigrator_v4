# Configuration of Push Notification Endpoints (APNS / FCM)

Introduction

The document describes, how to configure Push Notification Endpoints (APNS / FCM) in SSMS-MT. 

  

> [!NOTE]
> *   [General](#general)
>     *   [Configuring Google FCM (API-Key)](#configuring-google-fcm-api-key)
>     *   [Configuring Apple APNS (Certificate)](#configuring-apple-apns-certificate)
>     *   [Configuring Apple APNS (Token)](#configuring-apple-apns-token)
>     *   [Configuring Both Google FCM (API-Key) and Apple APNS (Certificate)](#configuring-both-google-fcm-api-key-and-apple-apns-certificate)
>     *   [Configuring Both Google FCM (API-Key) and Apple APNS (TOKEN)](#configuring-both-google-fcm-api-key-and-apple-apns-token)

# General

Push Notification Configurations allow to link SSMS to Google's Firebase Cloud Messaging (FCM) service for Apps based on Android and to Apple Push Notification Service (APNS), respectively. Configurations need to be provided for each App that shall receive Push Notifications based on the App's App-Name.

Push Notifications can either be sent directly or are used in the course of processing DisplayMessages or Transactions in the course of Transaction Message Security (TMS) applications. Respective functions can be invoked using ASM Services SOAP API.Configuration is done in the view "App Security Management" → "Versions" → "Push Notification". 

![](./attachments/image2020-4-21_15-11-43.png)

The view shows all currently configured push configurations of the selected tenant. 

You get to the edit dialog either by adding a new Push Notification Configuration or by editing an existing one. If the selected App (by means of the App-Name) is available for iOS and Android platform, you need to configure two Push Notification Configurations, respectively.

## Configuring Google FCM (API-Key)

SSMS supports authenticating to Google's Firebase Cloud Messaging (FCM) service using API-Keys. 

![](./attachments/01.png)

1.  Select the App by means of the App-Name
2.  Paste the API-Key
3.  Chose "Android" as Push Type

## Configuring Apple APNS (Certificate)

Authentication to APNS by means of certificates can be configured in the following way.

![](./attachments/image2020-4-21_15-43-4.png)

1.  Select the App my means of the App-Name
2.  Chose "Certificate" as Push Type
3.  Select the transport key store (PKCS#12 format)
4.  Provide the transport passphrase of the key store.

## Configuring Apple APNS (Token)

Alternatively to certificates you an use Tokens to authenticate to APNS.

![](./attachments/image2020-4-21_15-52-27.png)

1.  Selecct the App my means of the App-Name
2.  Chose "Token" as Push Type
3.  Select the token signing key
4.  Enter the APNS Team ID
5.  Enter the APNS Key ID
6.  Enter the iOS App Bundle ID  
      
      
    

## Configuring Both Google FCM (API-Key) and Apple APNS (Certificate)

Authentication to both  Google's Firebase Cloud Messaging (FCM) service and  APNS by means of certificates can be configured in the following way.

![](./attachments/02.png)

1.  Select the App my means of the App-Name
2.  Paste the API-Key
3.  Chose "Android\_IOS\_Cert" as Push Type
4.  Select the transport key store (PKCS#12 format)
5.  Provide the transport passphrase of the key store.  
      
      
    

## Configuring Both Google FCM (API-Key) and Apple APNS (TOKEN)

Authentication to both  Google's Firebase Cloud Messaging (FCM) service and  APNS by means of token can be configured in the following way.

![](./attachments/Android_push.png)

1.  Select the App my means of the App-Name
2.  Paste the API-Key
3.  Chose "Android\_IOS\_Token" as Push Type
4.  Select the token signing key
5.  Enter the APNS Team ID
6.  Enter the APNS Key ID
7.  Enter the iOS App Bundle ID

  

* * *