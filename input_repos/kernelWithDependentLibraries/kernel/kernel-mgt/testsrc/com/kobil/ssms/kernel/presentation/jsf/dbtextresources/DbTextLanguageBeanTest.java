package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import static com.kobil.utils.ReflectionUtils.setPrivateStaticFinalField;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.argThat;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.setInternalState;

import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.event.ValueChangeEvent;

import org.apache.myfaces.trinidad.context.RequestContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.logic.locale.LocaleBean;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;

@RunWith(MockitoJUnitRunner.class)
public class DbTextLanguageBeanTest {

	private DbTextLanguageBean testedBean;

	@Mock
	private JSFKernelBean jsfKernelBean;

	@Mock
	private DbTextResourceBean dbTextResourceBean;

	@Mock
	private ThreadLocal<RequestContext> currentContext;

	@Mock
	private RequestContext requestContext;

	@Before
	public void setUp() throws Exception {
		testedBean = new DbTextLanguageBean();
		setInternalState(testedBean, jsfKernelBean);
		setInternalState(testedBean, dbTextResourceBean);
		setInternalState(testedBean, new LocaleBean());
		setPrivateStaticFinalField(RequestContext.class, "_CURRENT_CONTEXT", currentContext);
		when(currentContext.get()).thenReturn(requestContext);
		testedBean.init();
		// load Languages, imho: it should be into init()
		List<String> langs = testedBean.getAvailableLanguages();
		assertTrue(langs.size() > 0);
		assertTrue(testedBean.getAvailableLanguageCodes().size() > 0);
	}

	@Test
	public void selectedLanguage_is_null() {
		testedBean.setSelectedLanguage(null);
		assertEquals(testedBean.getDefaultSelectedConstant(), testedBean.getSelectedLanguage());
		assertEquals(" ", testedBean.getSelectedLanguageCode());
	}

	@Test
	public void selectedLanguage_existent_lang_code() {
		testedBean.setSelectedLanguage("Afar");
		assertEquals("Afar", testedBean.getSelectedLanguage());
		assertEquals("aa", testedBean.getSelectedLanguageCode());
	}

	@Test
	public void selectedLanguage_nonexistent_lang_code() {
		testedBean.setSelectedLanguage("nonexistent");
		assertEquals("nonexistent", testedBean.getSelectedLanguage());
		assertEquals(" ", testedBean.getSelectedLanguageCode());
	}

	@Test
	public void valueChangeListener_selectedLanguage() {
		testedBean.valueChangeListener_selectedLanguage(new ValueChangeEvent(mock(UIComponent.class), "old", "new"));
		assertEquals("new", testedBean.getSelectedLanguage());
		assertEquals(" ", testedBean.getSelectedLanguageCode());
	}

	@Test
	public void action_addLanguage_selected_lang_is_null_or_empty() {
		testedBean.setSelectedLanguage(" ");
		testedBean.action_addLanguage();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addLanguage.error.language.isempty", " ");
	}

	@Test
	public void action_addLanguage_selected_lang_code_is_null_or_empty() {
		testedBean.setSelectedLanguage("nonexistent");
		testedBean.action_addLanguage();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addLanguage.error.language.isempty", "nonexistent");
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	public void action_addLanguage_selected_sucess() {
		testedBean.setSelectedLanguage("Afar");
		testedBean.action_addLanguage();
		verify(requestContext, times(1)).returnFromDialog(eq(ConfirmationBean.OK), argThat(new ArgumentMatcher<Map>() {

			@Override
			public boolean matches(Object argument) {
				Map map = (Map) argument;
				return map.get("newLanguage").equals("aa");
			}
		}));
		assertEquals(testedBean.getDefaultSelectedConstant(), testedBean.getSelectedLanguage());
		assertEquals(" ", testedBean.getSelectedLanguageCode());
	}

	@Test
	public void action_cancelDialog() {
		testedBean.setSelectedLanguage("Afar");
		assertEquals("Afar", testedBean.getSelectedLanguage());
		assertEquals("aa", testedBean.getSelectedLanguageCode());
		testedBean.action_cancelDialog();
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.CANCEL, null);
		assertEquals(testedBean.getDefaultSelectedConstant(), testedBean.getSelectedLanguage());
		assertEquals(" ", testedBean.getSelectedLanguageCode());
	}
}
