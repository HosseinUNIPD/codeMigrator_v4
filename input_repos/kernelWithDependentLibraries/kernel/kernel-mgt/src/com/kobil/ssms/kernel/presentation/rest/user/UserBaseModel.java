package com.kobil.ssms.kernel.presentation.rest.user;

public class UserBaseModel {
    private String ecoId;
    private String userId;

    public UserBaseModel() {
    }

    public UserBaseModel(String tenantLoginId, String userId) {
        this.ecoId = tenantLoginId;
        this.userId = userId;
    }

    public String getEcoId() {
        return ecoId;
    }

    public String getUserId() {
        return userId;
    }

    public void setEcoId(String ecoId) {
        this.ecoId = ecoId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}