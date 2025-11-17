# How to call SOAP-interface setProperty with SOAP-UI

SoapUI is often used for testing SOAP interfaces of SSMS. To call the SVC-method setProperty (modules kernel and ASM) special knowledge is required to build the parameter 'binaryValue'.

The property can have 5 different types:  
**OCTETSTRING(type=0)**  
 Under 'binaryValue' you have to set the Base64-encoding of your byte array.  
 You can calculate the Base64-string:  
  byte\[\] myArray = {0x0A, (byte) 0xF1, 0x00, 0x37, (byte) 0x9c};  
  byte\[\] b = Base64.getEncoder().encode(myArray);  
  String s = new String(b, StandardCharsets.US\_ASCII);

  
 <soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)" xmlns:ws="[http://ws.asm.ssms.kobil.com/](http://ws.asm.ssms.kobil.com/)">  
 <soapenv:Header/>  
    <soapenv:Body>  
    <ws:setProperty>  
    <property>  
<!--    CvEAN5w=  0x0A 0xF1 0x00 0x37 0x9c-->  
    <binaryValue>CvEAN5w=</binaryValue>  
    <flags>0</flags>  
    <id>Benutzer123</id>  
    <key>octet1</key>  
    <owner>OWNER\_USER</owner>  
    <type>0</type>  
    </property>  
    </ws:setProperty>  
    </soapenv:Body>  
 </soapenv:Envelope>   
   
**INTEGER(type=1)**  
 Under 'binaryValue' you have to set Base64-encoding of your int-value (as 4byte big endian) according to RFC-1521 (chapter 5.2).  
 Example 87: myArray is {0x00, 0x00, 0x00, 0x57} --> RFC-1521 will give you AAAAVw==  
 You can calculate the Base64-string:  
  byte\[\] myArray = {0x00, 0x00, 0x00, 0x57};  
  String base64String = com.kobil.ssms.kernel.logic.codec.Base64.encode(myArray);  
  or  
  String base64String = new String(java.util.Base64.getEncoder().encode(myArray), StandardCharsets.US\_ASCII);  
    
 <soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)" xmlns:ws="[http://ws.asm.ssms.kobil.com/](http://ws.asm.ssms.kobil.com/)">  
 <soapenv:Header/>  
    <soapenv:Body>  
    <ws:setProperty>  
    <property>  
<!--    AAAAVw==  0x00000057-->  
    <binaryValue>AAAAVw==</binaryValue>  
    <flags>0</flags>  
    <id>testUser</id>  
    <key>number1</key>  
    <owner>OWNER\_USER</owner>  
    <type>1</type>  
    </property>  
    </ws:setProperty>  
    </soapenv:Body>  
 </soapenv:Envelope>  
   
**BOOLEAN(type=2)**  
   Under 'binaryValue' you have to set AA== for false or AQ== for true (note: that is the Base64-encoding of 0 or 1)  
   <soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)" xmlns:ws="[http://ws.asm.ssms.kobil.com/](http://ws.asm.ssms.kobil.com/)">  
   <soapenv:Header/>  
    <soapenv:Body>  
    <ws:setProperty>  
<!--    AA==  false 0x00-->  
<!--    AQ==  true  0x01-->  
    <binaryValue>AQ==</binaryValue>  
    <flags>0</flags>  
    <id>Benutzer123</id>  
    <key>boolean1</key>  
    <owner>OWNER\_USER</owner>  
    <type>2</type>  
    </property>  
    </ws:setProperty>  
    </soapenv:Body>  
 </soapenv:Envelope>

**UTF8STRING(type=3)**  
 Under 'binaryValue' you have to set the Base64-encoding of your UTF8-String.  
 You can calculate the Base64-string:  
  String in = "Überschrift: Hello World";  
  byte\[\] b = Base64.getEncoder().encode(in.getBytes(StandardCharsets.UTF\_8));  
  String s = new String(b, StandardCharsets.UTF\_8);  
   
 <soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)" xmlns:ws="[http://ws.asm.ssms.kobil.com/](http://ws.asm.ssms.kobil.com/)">  
 <soapenv:Header/>  
    <soapenv:Body>  
    <ws:setProperty>  
    <property>  
<!--    w5xiZXJzY2hyaWZ0OiBIZWxsbyBXb3JsZA==  Überschrift: Hello World-->  
    <binaryValue>w5xiZXJzY2hyaWZ0OiBIZWxsbyBXb3JsZA==</binaryValue>  
    <flags>0</flags>  
    <id>Benutzer123</id>  
    <key>utf8-1</key>  
    <owner>OWNER\_USER</owner>  
    <type>3</type>  
    </property>  
    </ws:setProperty>  
    </soapenv:Body>  
 </soapenv:Envelope>  
   
**DATE(type=4)**  
 Under 'binaryValue' you have to set the Base64-encoding of String-represantation of the your date (format: YYYY-MM-DD HH:MM:SS).  
 You can calculate the Base64-string:  
  String myDate = "2019-07-04 12:08:56";  
  byte\[\] b = Base64.getEncoder().encode(myDate.getBytes(StandardCharsets.UTF\_8));  
  String s = new String(b, StandardCharsets.UTF\_8);

  
 <soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)" xmlns:ws="[http://ws.asm.ssms.kobil.com/](http://ws.asm.ssms.kobil.com/)">  
    <soapenv:Header/>  
    <soapenv:Body>  
    <ws:setProperty>  
    <property>  
<!--    MjAxOS0wNy0wNCAxMjowODo1Ng==  2019-07-04 12:08:56-->  
    <binaryValue>MjAxOS0wNy0wNCAxMjowODo1Ng==</binaryValue>  
    <flags>0</flags>  
    <id>Benutzer123</id>  
    <key>date1</key>  
    <owner>OWNER\_USER</owner>  
    <type>4</type>  
    </property>  
    </ws:setProperty>  
    </soapenv:Body>  
 </soapenv:Envelope>

  

  

## Verwandte Artikel

*   Page:
    
    [How to call SOAP-interface setProperty with SOAP-UI](/confluence/display/SSMS/How+to+call+SOAP-interface+setProperty+with+SOAP-UI)