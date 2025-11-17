package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import static com.kobil.utils.ReflectionUtils.setPrivateStaticFinalField;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.setInternalState;

import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;

import org.apache.commons.lang.mutable.MutableBoolean;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;

@RunWith(MockitoJUnitRunner.class)
public class DbAddKeyBeanTest {

	private DbAddKeyBean testedBean;

	@Mock
	private JSFKernelBean jsfKernelBean;

	@InjectMocks
	private DbTextResourceBean dbTextResourceBean;

	@Mock
	private List<TextResourceValue> textResourceValues;

	@Mock
	private ThreadLocal<RequestContext> currentContext;

	@Mock
	private RequestContext requestContext;

	@Before
	public void setUp() throws Exception {
		testedBean = new DbAddKeyBean();
		testedBean.setNewValue("newValue");
		assertEquals("newValue", testedBean.getNewValue());
		setInternalState(testedBean, jsfKernelBean);
		setInternalState(testedBean, dbTextResourceBean);
		setPrivateStaticFinalField(RequestContext.class, "_CURRENT_CONTEXT", currentContext);
		when(currentContext.get()).thenReturn(requestContext);
	}

	@Test
	public void action_continueAction_keyIsNull() {
		testedBean.setNewKey(null);
		assertEquals(null, testedBean.getNewKey());
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addKey.error.key.isempty", "newValue");
	}

	@Test
	public void action_continueAction_keyIsEmpty() {
		testedBean.setNewKey("");
		assertEquals("", testedBean.getNewKey());
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addKey.error.key.isempty", "newValue");
	}

	@Test
	public void action_continueAction_keyIsContainsSpace() {
		testedBean.setNewKey("test test");
		assertEquals("test test", testedBean.getNewKey());
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addKey.error.key.containsblanks", "newValue");
	}

	@Test
	public void action_continueAction_keyExists() {
		testedBean.setNewKey("newKey");
		assertEquals("newKey", testedBean.getNewKey());
		when(textResourceValues.contains(anyObject())).thenReturn(true);
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_ERROR, TextResourceMessages.class,
				"dialog.addKey.error.key.existsalready", "newValue");
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	public void action_continueAction_success() {
		testedBean.setNewKey("newKey");
		assertEquals("newKey", testedBean.getNewKey());
		when(textResourceValues.contains(anyObject())).thenReturn(false);
		MutableBoolean passed = new MutableBoolean(false);
		doAnswer(invocation -> {
			Map returnParameters = (Map) invocation.getArguments()[1];

			assertEquals("newKey", returnParameters.get("newKey"));
			assertEquals("newValue", returnParameters.get("newValue"));
			passed.setValue(true);
			return null;
		}).when(requestContext).returnFromDialog(eq("ok"), any(Map.class));
		testedBean.action_continueAction();
		assertEquals(true, passed.getValue());
	}

	@Test
	public void action_cancelDialog() {
		testedBean.action_cancelDialog();
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.CANCEL, null);
	}

}
