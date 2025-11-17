package org.example.application;

import io.quarkus.vertx.ConsumeEvent;
import jakarta.ejb.Stateless;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.AsyncResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class LongPollCoordinator {
    Map<String, AsyncResponse> asyncResponses = new ConcurrentHashMap<>();

    @Inject
    Logger logger;

    @ConsumeEvent("tms")
    public void consume(TmsEvent event) {
        logger.info("Received event {}", event);
        processOnContext(event.getDeviceId(), event.getMessage());
    }

    public void registerAsyncContext(String deviceId, AsyncResponse asyncResponse) {
        logger.info("Registered {}", deviceId);
        asyncResponses.put(deviceId, asyncResponse);
    }

    public boolean processOnContext(String deviceId, String message) {
        AsyncResponse resp = asyncResponses.remove(deviceId);
        if (resp != null) {
            logger.info("Resuming");
            try {
                resp.resume(message);
                logger.info("Resumed sending on cached async response.");
            } catch (Exception e) {
                e.printStackTrace();
            }
            return true;
        } else {
            logger.info("Nothing to resume");
            return false;
        }
    }
}
