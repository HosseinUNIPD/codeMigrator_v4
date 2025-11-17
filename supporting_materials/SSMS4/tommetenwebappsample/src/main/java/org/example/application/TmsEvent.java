package org.example.application;


import lombok.Getter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

@Getter
@ToString
public class TmsEvent implements Serializable {
    @Serial
    private static final long serialVersionUID = -8311034644136024505L;

    private final String deviceId;
    private final String message;

    private TmsEvent(String deviceId, String message) {
        this.deviceId = deviceId;
        this.message = message;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getMessage() {
        return message;
    }

    public static TmsEvent as(String deviceId, String message) {
       return new TmsEvent(deviceId, message);
    }

}
