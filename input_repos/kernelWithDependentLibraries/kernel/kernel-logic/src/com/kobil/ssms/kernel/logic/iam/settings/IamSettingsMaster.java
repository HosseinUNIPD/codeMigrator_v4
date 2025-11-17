package com.kobil.ssms.kernel.logic.iam.settings;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlType
@XmlRootElement(name = "iamSettings")
public class IamSettingsMaster extends IamSettingsTenant implements IamSettings {

    private static final long serialVersionUID = 1L;

    @Override
    public IamSettingsMaster unwrap() {
        return this;
    }

}
