package org.example.presentation.rs;


import io.vertx.core.eventbus.EventBus;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.AsyncResponse;
import jakarta.ws.rs.container.Suspended;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.application.LongPollCoordinator;
import org.example.application.TmsEvent;

import java.util.concurrent.TimeUnit;

@Path("/asm/rest/device")
public class AsmRestDevice {

    @Inject
    Logger logger;

    @Inject
    LongPollCoordinator coordinator;

    @GET
    @Consumes("application/text")
    @Produces("application/text")
    public String message() {
        return ":-)";
    }

    @POST
    @Consumes("application/text")
    @Produces("application/text")
    public void post(@QueryParam("message") final String message, @Suspended final AsyncResponse asyncResponse) {
        asyncResponse.setTimeout(25, TimeUnit.SECONDS);
        if (message == null) {
            asyncResponse.resume("Error");
            return;
        }

        if (message.startsWith("POLL")) {
            logger.info("Received POLL: {}", message);
            String deviceId = message.substring(4).trim();
            coordinator.registerAsyncContext(deviceId, asyncResponse);

        } else {
            logger.info("Received {}", message);
            asyncResponse.resume("Got it, answered it directly");
        }
    }


    @Inject
    EventBus bus;
    /**
     * Simulated endpoint to send message to an async response from REST API
     *
     * @param deviceId device ID to send message to
     * @param message  to be sent
     * @return response message
     */
    @PUT
    public String put(@QueryParam("deviceId") String deviceId, @QueryParam("message") String message)  {
        logger.info("Received PUT");

        bus.publish("tms", TmsEvent.as(deviceId, message));

        return "put to message queue; check logs!";
    }
}