# Jaeger Docker Configuration(Secure)

  
**1\.** **Adding Auth to a Jaeger Collector** **and token**

In this quick tutorial, you will learn how to add an authentication proxy to your Jaeger collector using Keycloak. Read on to get started!

[https://dzone.com/articles/protecting-the-collection-of-spans](https://dzone.com/articles/protecting-the-collection-of-spans)

  
  

1\. Preparing Keycloak

For this install we’ll use Keycloak on Docker, but the instructions are quite similar to Red Hat SSO. If you already have a Keycloak or Red Hat SSO instance running, you can skip this first step:

  

**docker-compose up -d**

After a few seconds, an instance of Keycloak should be up and running. Login using admin and password in , replacing YOUR\_IP with your a local IP that can be accessed from outside of the Docker internal network.

[http://10.11.0.25:8080/auth/admin/master/console/#/realms/jaeger/clients](http://10.11.0.25:8080/auth/admin/master/console/#/realms/jaeger/clients)

  
  

2\. Configure Keycloak on Docker

3\. [http://10.11.0.25:8080/auth/realms/master/protocol/openid-connect/auth?client\_id=security-admin-console&redirect\_uri=http://10.11.0.25:8080/auth/admin/master/console/&state=288adcb3-af47-483d-bb14-09d18b04ecc5&response\_mode=fragment&response\_type=code&scope=openid&nonce=22ce1a4a-871f-4ee2-8699-f3b207895cba](http://10.11.0.25:8080/auth/realms/master/protocol/openid-connect/auth?client_id=security-admin-console&redirect_uri=http%3A%2F%2F10.11.0.25%3A8080%2Fauth%2Fadmin%2Fmaster%2Fconsole%2F&state=288adcb3-af47-483d-bb14-09d18b04ecc5&response_mode=fragment&response_type=code&scope=openid&nonce=22ce1a4a-871f-4ee2-8699-f3b207895cba)

  
  

USER=admin

PASSWORD=password

Let’s create a new realm, called jaeger, one role and two clients.

To create the realm, simply place the mouse pointer over the “Master” realm name on the top-left part of the screen and a blue “Add realm” button will show up. Click on it and enter “jaeger” as the name.

The role we will create should be named application and will represent applications (not users) across our realm. The idea is that each one of our microservices would be a client, all having a role,application. We could use this distinction to allow only applications to talk to our Jaeger Collector, while blocking applications from, say, accessing the Jaeger Query UI. To create this role, click on the Roles option located at the menu on the left-hand side, under “Configure,” then click “Add Role” and enter “application” as the “Role Name.”

We then create our OAuth Clients: the first should be named proxy-jaegerand should look like this:

![](./attachments/image2019-9-17_17-13-14.png)

  
Once it’s created, open the Installation tab, select Keycloak OIDC JSON and copy its contents into /tmp/conf/keycloak.json. Note that this JSON contains a secret field: we’ll need this later!

  
  

Then, we’ll create another client that will represent our instrumented application (microservice). We’ll name it instrumented-application, but you should probably name it after your service’s name. It’s very similar to the first one, except that we’ll turn on the option. “Service Accounts Enabled.” In the end, this is how it looks like:

  

![](./attachments/image2019-9-17_17-13-54.png)

  

Open the “Service Account Roles” tab and assign the role “application” to this client, by selecting it on the “Available Roles” box and clicking on “Add selected,” so that it gets added into the “Assigned Roles” box.

  
  

Finally, open the “Credentials” tab and copy the “Secret.” We’ll need this later as well.

Preparing the Proxy

  
  

At this point, you should have a configuration file located at /tmp/conf/keycloak.json,

keycloak.json

{

"realm": "jaeger",

"auth-server-url": "[http://10.11.0.25:8080/auth](http://10.11.0.25:8080/auth)",

"ssl-required": "external",

"resource": "proxy-jaeger",

"credentials": {

"secret": "73fdc039-eccb-48e7-a0c3-6d5d505bf01c"

},

"confidential-port": 0

}

which is the Keycloak Open ID Connect (OIDC) JSON file for the proxy-jaeger client. Let’s create a proxy configuration as well, placed in the same directory:

proxy.json:

{

"target-url": "[http://10.11.0.25:14268](http://10.11.0.25:14268/)",

"bind-address": "0.0.0.0",

"http-port": "8080",

"applications": \[

{

"base-path": "/",

"adapter-config": {

"realm": "jaeger",

"auth-server-url": "[http://10.11.0.25:8080/auth](http://10.11.0.25:8080/auth)",

"ssl-required": "external",

"resource": "proxy-jaeger",

"credentials": {

"secret": "73fdc039-eccb-48e7-a0c3-6d5d505bf01c"

}

}

,

"constraints": \[

{

"pattern": "/\*",

"roles-allowed": \[

"application"

\]

}

\]

}

\]

}

  
  

Note that both the auth-server-url and the credentials.secret values should match the ones from the keycloak.json. The target-url represents our Jaeger Collector, which we’ll start in the next steps. The port 14268 is the Collector’s HTTP port for receiving spans in Jaeger’s format.

  
  

  
  

After a few seconds, all Jaeger components should be up and running.

Configuring the Client

To configure the client, all we need is to export some environment variables, like this:

export JAEGER\_ENDPOINT=

export JAEGER\_AUTH\_TOKEN=THE\_TOKEN

With this configuration, the Jaeger Java Client will use the HttpSender and set THE\_TOKEN as a Bearer token within the Authorization HTTP header on requests sent to the endpoint, which is set to the port of our proxy (8180). Non-authenticated requests will be blocked, while requests with valid tokens should reach the collector.

We’ll obtain a valid token by running the following command:

curl \\

\-X POST \\

\-u instrumented-application:THE\_SECRET \\

\\

\-d 'grant\_type=client\_credentials'

In a production environment, you might have a long-lived OAuth token obtained by a bootstrap script or supplied by a tool like Ansible, perhaps destroying “old” pods from time to time, getting a new token each time.

Make sure to replace THE\_SECRET by the value we copied from the “Credentials” tab for the instrumented-application client and to replace YOUR\_IP with your IP.

The curl command should return a JSON including a property named access\_token (the very first one in the JSON). This is the token we need for our JAEGER\_AUTH\_TOKEN.

With the appropriate environment variables in place, you should now start your application! In the boot log, there should be an entry like this when the tracer is initialized:

15:30:07,677 INFO \[com.uber.jaeger.Configuration\] (ServerService Thread Pool -- 64) Initialized tracer=Tracer(version=Java-0.21.0-SNAPSHOT, serviceName=opentracing-cdi-example, reporter=CompositeReporter(reporters=\[RemoteReporter(queueProcessor=RemoteReporter.QueueProcessor(open=true), sender=HttpSender(), maxQueueSize=100, closeEnqueueTimeout=1000), LoggingReporter(logger=org.slf4j.impl.Slf4jLogger(com.uber.jaeger.reporters.LoggingReporter))\]), sampler=ConstSampler(decision=true, tags={sampler.type=const, sampler.param=true}), ipv4=-1062686188, tags={hostname=carambola, jaeger.version=Java-0.21.0-SNAPSHOT, ip=192.168.178.20}, zipkinSharedRpcSpan=false, baggageSetter=com.uber.jaeger.baggage.BaggageSetter@7fbb331c)

  
  

Note that the sender property is set to HttpSender, indicating that the endpoint environment variable was recognized and an appropriate sender was selected. Try calling your endpoints and you should see traces on Jaeger, as usual. Then, try stopping your application. Unset the JAEGER\_AUTH\_TOKENenvironment variable and try again. No traces should arrive at the server now, indicating that the Jaeger Auth Proxy blocked the request.

**curl \\**

**\-X POST \\**

**\-u instrumented-application:3376bae7-9c87-46e8-8383-b073563be85b \\**

[**http://10.11.0.25:8080/auth/realms/jaeger/protocol/openid-connect/token**](http://10.11.0.25:8080/auth/realms/jaeger/protocol/openid-connect/token) **\\**

**\-d 'grant\_type=client\_credentials'**

  
  

curl \\

\> -X POST \\

\> -u instrumented-application:3376bae7-9c87-46e8-8383-b073563be85b \\

\> [http://10.11.0.25:8080/auth/realms/jaeger/protocol/openid-connect/token](http://10.11.0.25:8080/auth/realms/jaeger/protocol/openid-connect/token) \\

\> -d 'grant\_type=client\_credentials'

{"access\_token":"eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICIwaF9SMkJfX2ZkVER6M0VmNTlQUjdfMUJhZkJpLXVYbkVLUzI0dHRTM1E4In0.eyJqdGkiOiJlM2EzZDBlNS1lYmNiLTQ0ODMtYTU1Yi1lOWQzYThiYmZlZjAiLCJleHAiOjE1Njc3NzE2MTEsIm5iZiI6MCwiaWF0IjoxNTY3NzcxMzExLCJpc3MiOiJodHRwOi8vMTAuMTEuMC4yNTo4MDgwL2F1dGgvcmVhbG1zL2phZWdlciIsImF1ZCI6ImFjY291bnQiLCJzdWIiOiJhMmFkMzZhOC01NWI2LTQyZWQtOTg1Yi02ODhiN2M1ZWUyZTMiLCJ0eXAiOiJCZWFyZXIiLCJhenAiOiJpbnN0cnVtZW50ZWQtYXBwbGljYXRpb24iLCJhdXRoX3RpbWUiOjAsInNlc3Npb25fc3RhdGUiOiIyOWI4ZmQxOS1mNjlmLTRjMmUtYjRkYi00YWM3Njc0NDc1OTYiLCJhY3IiOiIxIiwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19LCJzY29wZSI6ImVtYWlsIHByb2ZpbGUiLCJjbGllbnRIb3N0IjoiMTAuMTEuMC4yNSIsImNsaWVudElkIjoiaW5zdHJ1bWVudGVkLWFwcGxpY2F0aW9uIiwiZW1haWxfdmVyaWZpZWQiOmZhbHNlLCJwcmVmZXJyZWRfdXNlcm5hbWUiOiJzZXJ2aWNlLWFjY291bnQtaW5zdHJ1bWVudGVkLWFwcGxpY2F0aW9uIiwiY2xpZW50QWRkcmVzcyI6IjEwLjExLjAuMjUiLCJlbWFpbCI6InNlcnZpY2UtYWNjb3VudC1pbnN0cnVtZW50ZWQtYXBwbGljYXRpb25AcGxhY2Vob2xkZXIub3JnIn0.LVfnywSkKdU3qamrInVUl06FVBbv\_gl3awsLzNqDpfPVy3wAyYsNWLZBQiosrWfjyUFk6eLLw2uYfllhzv5qNmqf1GDd96izAjOLc7z3Aeec5bOp8QveFlzul-tm0UojGk6C0A\_4md--WQARFT0dcsiXEAvJ7hlHnRgMsVV86-ADPplwfafHLhKO\_pICUXMin0D7PsG1YR7xFZQj\_ZLPEMubN3V\_za3vr752gPPJPHhOfVEOkWq3ABBfVjrqX0XAik\_V\_7Zl2R3UzD5HLjDh6Z3NoXjKLVXwiYDtc8Kxzz\_5kA3CJpDf0DtoOJkZML9ZydGjNLeUYdIUNi6aGvHmUg","expires\_in":300,"refresh\_expires\_in":1800,"refresh\_token":"eyJhbGciOiJIUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJmMThjNmQ1YS01OTQ5LTRhZmUtYjg2OS05NjM3MDkxNTcyOWMifQ.eyJqdGkiOiI0Y2M5YzUzMC1iMjYwLTQ3Y2UtOWU5YS0zMTdiMjlhNGJlOWQiLCJleHAiOjE1Njc3NzMxMTEsIm5iZiI6MCwiaWF0IjoxNTY3NzcxMzExLCJpc3MiOiJodHRwOi8vMTAuMTEuMC4yNTo4MDgwL2F1dGgvcmVhbG1zL2phZWdlciIsImF1ZCI6Imh0dHA6Ly8xMC4xMS4wLjI1OjgwODAvYXV0aC9yZWFsbXMvamFlZ2VyIiwic3ViIjoiYTJhZDM2YTgtNTViNi00MmVkLTk4NWItNjg4YjdjNWVlMmUzIiwidHlwIjoiUmVmcmVzaCIsImF6cCI6Imluc3RydW1lbnRlZC1hcHBsaWNhdGlvbiIsImF1dGhfdGltZSI6MCwic2Vzc2lvbl9zdGF0ZSI6IjI5YjhmZDE5LWY2OWYtNGMyZS1iNGRiLTRhYzc2NzQ0NzU5NiIsInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJvZmZsaW5lX2FjY2VzcyIsInVtYV9hdXRob3JpemF0aW9uIl19LCJyZXNvdXJjZV9hY2Nlc3MiOnsiYWNjb3VudCI6eyJyb2xlcyI6WyJtYW5hZ2UtYWNjb3VudCIsIm1hbmFnZS1hY2NvdW50LWxpbmtzIiwidmlldy1wcm9maWxlIl19fSwic2NvcGUiOiJlbWFpbCBwcm9maWxlIn0.PxoNw7Gxe13rsqFZIIy\_dk9MPJFF1WrHvHPMPDbdstA","token\_type":"bearer","not-before-policy":0,"session\_state":"29b8fd19-f69f-4c2e-b4db-4ac767447596","scope":"email profile"}

  
  

4\. To configure the client, all we need is to export some environment variables, like this:

export JAEGER\_ENDPOINT=

export JAEGER\_ENDPOINT=[http://10.11.0.25:8180/api/traces](http://10.11.0.25:8180/api/traces)

  
  

export JAEGER\_AUTH\_TOKEN=THE\_TOKEN

With this configuration, the Jaeger Java Client will use the HttpSender and set THE\_TOKEN as a Bearer token within the Authorization HTTP header on requests sent to the endpoint, which is set to the port of our proxy (8180). Non-authenticated requests will be blocked, while requests with valid tokens should reach the collector.

  
  

2\. HTTPS JAEGER

  
  

2.1 Install Nginx

yum install nginx

2.2 Copy file ./nginx /etc/nginx

2.3. Copy SSL certificat your company /etc/nginx/ssl

2.3 Test nginx -t

2.4 systemctl enable nginx

2.5. systemctl start nginx

2.6. systemctl status nginx

2.7 RUN [https://10.11.0.25](https://10.11.0.25/)

  
![](./attachments/image2019-9-17_17-14-25.png)

## Cassandra via SSL

1 . Generation key [https://docs.datastax.com/en/archived/cassandra/3.0/cassandra/configuration/secureSSLCertificates.html](https://docs.datastax.com/en/archived/cassandra/3.0/cassandra/configuration/secureSSLCertificates.html)

Generate a private and public key pair on each node of the cluster. Use an alias that identifies the node. Prompts for the keystore password, dname (first and last name, organizational unit, organization, city, state, country), and key password. The dname should be generated with the CN value as the IP address or FQDN for the node.

The generation command can also include all prompted-for information in the command line. This example uses an alias of node0, a keystore name of keystore.node0, uses the same password of **cassandra** for both the keystore and the key, and a dname that identifies the IP address of node0 as **10.11.0.25****.**

**IP and password must be changed**

**keytool -genkey -keyalg RSA -alias node0 -keystore keystore.node0 -storepass cassandra -keypass** **cassandra -dname "CN=****10.11.0.25****, OU=None, O=None, L=None, C=None"**

  
  

2\. Generation certificate

Export the public part of the certificate to a separate file.

**keytool -import -v -trustcacerts -alias node0 -file node0.cer -keystore truststore.node0**

  
  

cqlsh does not work with the certificate in the format generated. openssl is used to generate a PEM file of the certificate with no keys, node0.cer.pem, and a PEM file of the key with no certificate, node0.key.pem. First, the keystore is imported in PKCS12 format to a destination keystore, node0.p12, in the example. This is followed by the two commands that extract the two PEM files.

3. Generation key

**keytool -importkeystore -srckeystore keystore.node0 -destkeystore node0.p12 -deststoretype PKCS12 -srcstorepass cassandra -deststorepass cassandra**

**openssl pkcs12 -in node0.p12 -nokeys -out node0.cer.pem -passin pass:cassandra**

**openssl pkcs12 -in node0.p12 -nodes -nocerts -out node0.key.pem -passin pass:cassandra**

  
  

TEST:

**keytool -list -keystore keystore.node0**

Enter keystore password:

Keystore type: jks

Keystore provider: SUN

  
  

Your keystore contains 1 entry

  
  

node0, Sep 5, 2019, PrivateKeyEntry,

Certificate fingerprint (SHA1): F0:D6:68:A0:21:55:26:AF:B0:8E:F2:E3:6E:92:92:B7:A7:28:AE:54

  
  

4. Generation truststore

For client-to-remote-node encryption or node-to-node encryption, use a copying tool such as scp to copy the node0.cer file to each node. Import the file into the truststore after copying to each node. The example imports the certificate for node0 into the truststore for node1.

  
  

**keytool -import -v -trustcacerts -alias node0 -file node0.cer.pem -keystore truststore.node0**

  
  

**keytool -import -v -trustcacerts -alias node0 -file node0.cer.pem -keystore truststore.node1**

  
  

Test

**keytool -list -keystore truststore.node1**

Enter keystore password:

Keystore type: jks

Keystore provider: SUN

  
Your keystore contains 1 entry

  
node0, Sep 5, 2019, trustedCertEntry,

Certificate fingerprint (SHA1): F0:D6:68:A0:21:55:26:AF:B0:8E:F2:E3:6E:92:92:B7:A7:28:AE:54

5\. Import the user's certificate into every node's truststore using keytool:

  
  

**keytool -import -v -trustcacerts -alias <username> -file <certificate file> -keystore .truststore**

  
  

6\. Doc setyp ssl cqlsh

[https://docs.datastax.com/en/archived/cassandra/3.0/cassandra/configuration/secureCqlshSSL.html](https://docs.datastax.com/en/archived/cassandra/3.0/cassandra/configuration/secureCqlshSSL.html)

  
  

7\. Key and certificat in folder cassandra:

keystore.node0 node0.cer.pem node0.key.pem node0.p12 truststore.node0 truststore.node1

8\. Configure cqlsh in in folder cassandra: cqlsh\_history cqlshrc

9\. Key and config cassandra in folder etc

10\. Build and run Docker-compose:

**docker-compose up -d**

11\. Test

\[root\]# **docker ps -a**

CONTAINER ID IMAGE COMMAND CREATED STATUS PORTS NAMES

87781ce976ae jaegertracing/jaeger-query "/go/bin/query-lin..." 42 minutes ago Up 42 minutes 0.0.0.0:16686->16686/tcp, 0.0.0.0:33415->16687/tcp cassandra\_jaeger-query\_1

dcc44e24ae2f jaegertracing/jaeger-agent "/go/bin/agent-lin..." 47 minutes ago Up 41 minutes 0.0.0.0:5775->5775/udp, 0.0.0.0:6831-6832->6831-6832/udp, 0.0.0.0:5778->5778/tcp dcc44e24ae2f\_cassandra\_jaeger-agent\_1

25523a053114 jaegertracing/jaeger-collector "/go/bin/collector..." 47 minutes ago Up 47 minutes 0.0.0.0:9411->9411/tcp, 0.0.0.0:14268->14268/tcp, 0.0.0.0:33414->14250/tcp, 0.0.0.0:33413->14267/tcp, 0.0.0.0:33412->14269/tcp cassandra\_jaeger-collector\_1

2d3feff9e87f jaegertracing/jaeger-cassandra-schema "/cassandra-schema..." 3 hours ago Exited (0) 41 minutes ago cassandra\_cassandra-schema\_1

e059950725b1 cassandra:3.9 "/docker-entrypoin..." 12 hours ago Up 12 hours 7000-7001/tcp, 7199/tcp, 9160/tcp, 0.0.0.0:9042->9042/tcp cassandradocker ps -a

CONTAINER ID IMAGE COMMAND CREATED STATUS PORTS NAMES

87781ce976ae jaegertracing/jaeger-query "/go/bin/query-lin..." 42 minutes ago Up 42 minutes 0.0.0.0:16686->16686/tcp, 0.0.0.0:33415->16687/tcp cassandra\_jaeger-query\_1

dcc44e24ae2f jaegertracing/jaeger-agent "/go/bin/agent-lin..." 47 minutes ago Up 41 minutes 0.0.0.0:5775->5775/udp, 0.0.0.0:6831-6832->6831-6832/udp, 0.0.0.0:5778->5778/tcp dcc44e24ae2f\_cassandra\_jaeger-agent\_1

25523a053114 jaegertracing/jaeger-collector "/go/bin/collector..." 47 minutes ago Up 47 minutes 0.0.0.0:9411->9411/tcp, 0.0.0.0:14268->14268/tcp, 0.0.0.0:33414->14250/tcp, 0.0.0.0:33413->14267/tcp, 0.0.0.0:33412->14269/tcp cassandra\_jaeger-collector\_1

2d3feff9e87f jaegertracing/jaeger-cassandra-schema "/cassandra-schema..." 3 hours ago Exited (0) 41 minutes ago cassandra\_cassandra-schema\_1

e059950725b1 cassandra:3.9 "/docker-entrypoin..." 12 hours ago Up 12 hours 7000-7001/tcp, 7199/tcp, 9160/tcp, 0.0.0.0:9042->9042/tcp cassandra

12\. test ssl cassandra :

  
  

**\# docker exec -it** **e059950725b1** **/bin/sh**

**\# cqlsh --ssl**

  
  

**\# cqlsh --ssl --debug**

Using CQL driver: <module 'cassandra' from '/usr/share/cassandra/lib/cassandra-driver-internal-only-3.5.0.post0-d8d0456.zip/cassandra-driver-3.5.0.post0-d8d0456/cassandra/\_\_init\_\_.py'>

Using connect timeout: 5 seconds

Using 'utf-8' encoding

Using ssl: True

Connected to Test Cluster at 127.0.0.1:9042.

\[cqlsh 5.0.1 | Cassandra 3.9 | CQL spec 3.4.2 | Native protocol v4\]

Use HELP for help.

cqlsh>

  
  

**cqlsh 10.11.0.25** **9042 -u cassandra -p cassandra** **\--ssl --cqlshrc=/****root****/****.cassandra/****cqlshrc**

Connected to Test Cluster at 10.11.0.25:9042.

\[cqlsh 5.0.1 | Cassandra 3.9 | CQL spec 3.4.2 | Native protocol v4\]

Use HELP for help.

  

#### Docker Image of Cassandra 

[cassandra0909.tar](/confluence/pages/viewpage.action?pageId=25768240&preview=%2F25768240%2F25768241%2Fcassandra0909.tar)