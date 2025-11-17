package com.kobil.ssms.kernel.presentation.jsf.storagePeriod;

import com.kobil.ssms.kernel.logic.storage.period.StoragePeriodStatistic;

public class NewestStatistic {
    public NewestStatistic(String module, StoragePeriodStatistic data) {
        this.module = module;
        this.data = data;
    }

    private String module;
    private StoragePeriodStatistic data;

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public StoragePeriodStatistic getData() {
        return data;
    }

    public void setData(StoragePeriodStatistic data) {
        this.data = data;
    }
}
