package org.example.presentation.ws;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService
@XmlSeeAlso({AsmServices.class})
public interface AsmServicesWs {
    @WebMethod(operationName = "sendMessage")
    void sendMessage(@WebParam(name = "deviceId") String deviceId, @WebParam(name = "message") String message);

}
