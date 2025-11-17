package org.example.application;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Singleton
@Startup
public class StartupLogger {
    @Inject
    Logger logger;

    @PostConstruct
    public void init() {
        logEnvironment();
        logSystem();
    }

    private void logEnvironment() {
        System.getenv().forEach((k, v) -> {
            logger.debug("Env: '{}' -> '{}'", k, v);
        });
    }

    private void logSystem() {
        System.getProperties().forEach((k, v) -> {
            logger.debug("Sys: '{}' -> '{}'", k, v);
        });
    }

}
