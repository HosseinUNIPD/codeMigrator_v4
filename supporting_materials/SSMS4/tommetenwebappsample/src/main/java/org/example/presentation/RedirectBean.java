package org.example.presentation;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import jakarta.faces.context.FacesContext;
import java.io.IOException;

@Named("redirectBean")
@RequestScoped
public class RedirectBean {

    public void redirectToBook() throws IOException {
        FacesContext.getCurrentInstance().getExternalContext().redirect("book.xhtml");
    }
}