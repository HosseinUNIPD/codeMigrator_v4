package org.example.presentation;

import jakarta.faces.FacesException;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.Flash;
import jakarta.faces.event.ExceptionQueuedEvent;
import jakarta.faces.event.ExceptionQueuedEventContext;
import jakarta.persistence.EntityExistsException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Map.entry;

public class UiExceptionHandler extends ExceptionHandlerWrapper{

    private Logger logger = LogManager.getLogger(UiExceptionHandler.class);

    public UiExceptionHandler(ExceptionHandler wrapped) {
        super(wrapped);
    }

    List<Map.Entry<Class<? extends Exception>, String>> exceptionsList =
            Arrays.asList(
                    // OpenJPA case
                    entry(EntityExistsException.class, "Entity does already exist."),
                    // Hibernate case; does not seem to be very precise (general constraint exception)
                    entry(SQLIntegrityConstraintViolationException.class, "Entity does already exist."));

    @Override
    public void handle() throws FacesException {
        Flash flash = FacesContext.getCurrentInstance().getExternalContext().getFlash();
        flash.clear();
        for (ExceptionQueuedEvent event : getUnhandledExceptionQueuedEvents()) {
            ExceptionQueuedEventContext context = event.getContext();
            Throwable currentException = context.getException();
            Optional<String> result = Optional.empty();
            do {
                for (Map.Entry<Class<? extends Exception>, String> entry : exceptionsList) {
                    if (entry.getKey().isAssignableFrom(currentException.getClass())) {
                        result = Optional.of(entry.getValue());
                        break;
                    }
                }
                currentException = currentException.getCause();
            } while (currentException != null);

            if (result.isEmpty()) {
                flash.put("errorMessage", "Internal error");
                logger.error("Internal error", context.getException());
            } else {
                flash.put("errorMessage", result.get());
            }
        }
    }
}
