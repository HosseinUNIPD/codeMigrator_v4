package com.kobil.ssms.kernel.logic.tenant;

import com.kobil.ssms.kernel.logic.exception.LogicLayerInternalErrorException;
import com.kobil.ssms.kernel.logic.tenant.exception.KernelTenantCertificateException;

public interface TenantExecutor {
    public interface ExecFunc<TResult> {
        public TResult execute() throws LogicLayerInternalErrorException, KernelTenantCertificateException;
    }

    public interface ExecVoid {
        public void execute() throws LogicLayerInternalErrorException, KernelTenantCertificateException;
    }
}
