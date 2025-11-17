package org.example.presentation.ws;

import io.vertx.core.eventbus.EventBus;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jws.WebService;
import org.example.application.TmsEvent;


@Stateless
@WebService(
        endpointInterface = "org.example.presentation.ws.AsmServicesWs",
        name = "AsmServices",
        targetNamespace = "http://com.kobil.ssms/services/AsmServicesWs/wsdl"
)
public class AsmServices implements AsmServicesWs {

    @Inject
    EventBus bus;

    @Override
    public void sendMessage(String deviceId, String message) {
        bus.publish("tms", TmsEvent.as(deviceId, message));
    }
}
