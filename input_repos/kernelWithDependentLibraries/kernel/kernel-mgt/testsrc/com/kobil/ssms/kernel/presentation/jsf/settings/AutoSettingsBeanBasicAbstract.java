package com.kobil.ssms.kernel.presentation.jsf.settings;

import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.invokeMethod;

import java.util.List;

import javax.el.ExpressionFactory;
import javax.faces.application.Application;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.kobil.ssms.kernel.logic.permission.UserSession;

public class AutoSettingsBeanBasicAbstract {

	@Inject
	protected AutoSettingsBean autoSettingsBean;
	
	@Inject
	protected UserSession userSession;
	
	@Mock
	protected FacesContext facesContext;
	
	@Mock
	protected Application application;
	
	@Mock
	protected ExpressionFactory expressionFactory;
	
	@Captor
	protected ArgumentCaptor<FacesMessage> facesMsgCaptor;
	
	protected void prepareMocks() throws Exception {
		MockitoAnnotations.initMocks(this);
		
		invokeMethod(FacesContext.class, "setCurrentInstance", facesContext);
		when(facesContext.getApplication()).thenReturn(application);
		when(application.getExpressionFactory()).thenReturn(expressionFactory);
		
		userSession.setCommonName("qwerty");
	}

	protected void simulateValuesUpdateOnView(String settingsName, Object newValue) {
		List<SettingField> values = autoSettingsBean.getValues();
		values.forEach(v -> {
			if (v.getName().equals(settingsName)) {
				v.setValue(newValue);
			}
		});
	}

}