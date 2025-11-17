package org.example.presentation.ws.model;

import jakarta.xml.ws.WebFault;

import java.io.Serial;
import java.io.Serializable;

@WebFault(name="BookNotFound")
public class BookNotFoundException extends Exception implements Serializable {
    @Serial
    private static final long serialVersionUID = -4716030947834811054L;

    public BookNotFoundException(String name) {
        super("A book with title '"+ name + "' does not exist.");
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
