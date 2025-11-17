/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 */
package org.example.presentation;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.LocalBean;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.application.AsmSession;
import org.example.application.KernelUserLogic;
import org.example.application.TenantContext;
import org.example.entities.KernelUser;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Named
@ApplicationScoped
@LocalBean
class UsersBean implements Serializable {

    @Serial
    private static final long serialVersionUID = -1086985313032212891L;

    @Inject
    KernelUserLogic kernelUserLogic;

    @Inject
    TenantContext tenantContext;

    @Inject
    AsmSession asmSession;

    private List<KernelUser> usersAvailable;


    private KernelUser fakeUser;
    @PostConstruct
    public void loadUsers() {
        kernelUserLogic.addUser(kernelUserLogic.builder().userLoginId("Fake User").build());
        kernelUserLogic.addUser(kernelUserLogic.builder().userLoginId("New Fake User").build());
        kernelUserLogic.addUser(kernelUserLogic.builder().userLoginId("Marcus Lippert").build());
        kernelUserLogic.addUser(kernelUserLogic.builder().userLoginId("Some User").build());
        fetchUsers();
    }


    public String fetchUsers() {
        usersAvailable = kernelUserLogic.getUsers();
        return "success";
    }

    public String getNode() {
        return System.getProperty("myNodeName");
    }

    public List<KernelUser> getUsers() {
        return usersAvailable;
    }

    public String getFakeUser() {
        return fakeUser.getUserLoginId();
    }

    public int getInvocations() {
//        int next = asmSession.getInvocations() + 1;
//        asmSession.setInvocations(next);
//        return next;
        return 0;
    }
}
