package com.kobil.ssms.kernel.logic.logic.iam.settings;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "iamSettings")
public class IamSettingsMaster extends IamSettingsTenant implements IamSettings {

    private static final long serialVersionUID = 1L;

    @Override
    public IamSettingsMaster unwrap() {
        return this;
    }

}
