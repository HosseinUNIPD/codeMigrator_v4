# SSMS with TLS1.3

TLS1.3 requires Java 8 (8u261) that is already included in SSMS 2.8.10.

1.  Shutdown SSMS
2.  enable TLS1.3 SSMS.lax (in SSMS folder) + server.xml.template under /opt/KOBIL/SSMS/home/configutil/server.xml.template

server.xml.template

extend always this entry to TLS1.3

sslEnabledProtocols="TLSv1.3+TLSv1.2+TLSv1.1+TLSv1"

  

SSMS.lax

\-Djdk.tls.client.protocols=TLSv1.3,TLSv1.2,TLSv1.1,TLSv1 

  

1.  setup Cipher-Suites that supports TLS1.3
2.  SSMS Deploy
3.  SSMS start