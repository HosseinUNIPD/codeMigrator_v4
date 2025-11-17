package org.example.application;

import jakarta.enterprise.context.SessionScoped;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@SessionScoped
public class AsmSession implements Serializable {
    @Serial
    private static final long serialVersionUID = -8441761165688667637L;

    private String state;

    private String deviceId;

    private int invocations;


}
