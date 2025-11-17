import javax.inject.Inject;

import com.kobil.ssms.kernel.logic.jgroups.server.core.ModuleManager;
import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.logic.modules.ModuleControl;
import com.kobil.ssms.kernel.resources.SSMSMessages;


public class ResourceTest {
	
	@Inject
	ModuleManager moduleManager;
	
	@Inject
	LocaleBean localeBean;
	
	 final static String namePrefix = "audit.subject.";
	
	
	String convertResource (String moduleId, String name) {
		
		ModuleControl moduleControl = moduleManager.getModuleControl(moduleId);
		if (moduleControl == null) {
			return name;
		}
		String value =  SSMSMessages.getMessage(moduleControl.getResourceClassName(), namePrefix + name , localeBean.getLocale());
		if (value.startsWith(namePrefix)) {
			return name;
		}
		return value;
	}

}
