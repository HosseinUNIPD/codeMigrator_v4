package com.kobil.ssms.kernel.presentation.jsf.dbtextresources;

import static com.kobil.utils.ReflectionUtils.setPrivateStaticFinalField;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.getInternalState;
import static org.powermock.reflect.Whitebox.setInternalState;

import java.util.List;

import javax.faces.application.FacesMessage;

import org.apache.myfaces.trinidad.component.UIXTable;
import org.apache.myfaces.trinidad.context.RequestContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import com.kobil.ssms.kernel.logic.dbresources.TextResourceValue;
import com.kobil.ssms.kernel.logic.generic.TableSelectionProcessingInterface;
import com.kobil.ssms.kernel.presentation.jsf.common.ConfirmationBean;
import com.kobil.ssms.kernel.presentation.jsf.util.JSFKernelBean;
import com.kobil.ssms.kernel.resources.TextResourceMessages;

@RunWith(MockitoJUnitRunner.class)
public class DbDeletionBeanTest {

	private DbDeletionBean testedBean;

	@Mock
	private JSFKernelBean jsfKernelBean;

	@Mock
	private DbTextResourceBean dbTextResourceBean;

	@Mock
	private List<TextResourceValue> textResourceValues;

	@Mock
	private ThreadLocal<RequestContext> currentContext;

	@Mock
	private RequestContext requestContext;

	@Before
	public void setUp() throws Exception {
		testedBean = new DbDeletionBean();
		setInternalState(testedBean, jsfKernelBean);
		setInternalState(testedBean, dbTextResourceBean);
		setPrivateStaticFinalField(RequestContext.class, "_CURRENT_CONTEXT", currentContext);
		when(currentContext.get()).thenReturn(requestContext);
		when(dbTextResourceBean.getDataTable()).thenReturn(mock(UIXTable.class));
	}

	@Test
	public void action_removeKey() {
		testedBean.action_removeKey();
		verify(jsfKernelBean, times(1)).processSelection(any(UIXTable.class),
				any(TableSelectionProcessingInterface.class), eq("view.dbTextResources.warning.selectOne.text"),
				eq(TextResourceMessages.class));
		assertEquals("KEY", getInternalState(testedBean, "deletionType").toString());
	}

	@Test
	public void action_removeLanguage() {
		when(dbTextResourceBean.getSelectedLanguage()).thenReturn("SelectedLanguage");
		String result = testedBean.action_removeLanguage();
		assertEquals("LANGUAGE", getInternalState(testedBean, "deletionType").toString());
		assertEquals("dialog:dbTextDeleteLanguageDialog", result);
		assertEquals(1, testedBean.getSelection().size());
		assertEquals("SelectedLanguage", testedBean.getSelection().get(0));
	}

	@SuppressWarnings({ "unchecked" })
	@Test
	public void action_continueAction_key() {
		doAnswer(invocation -> {
			TableSelectionProcessingInterface<TextResourceValue> processor = (TableSelectionProcessingInterface<TextResourceValue>) invocation
					.getArguments()[1];
			processor.process(new TextResourceValue("key", "value"));
			return null;
		}).when(jsfKernelBean).processSelection(any(UIXTable.class), any(TableSelectionProcessingInterface.class),
				eq("view.dbTextResources.warning.selectOne.text"), eq(TextResourceMessages.class));
		testedBean.action_removeKey();
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_INFO, TextResourceMessages.class,
				"dialog.deletionConfirmation.info.key.markedForDeletion", "key");
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.OK, null);
	}

	@Test
	public void action_continueAction_language() {
		when(dbTextResourceBean.getSelectedLanguage()).thenReturn("SelectedLanguage");
		testedBean.action_removeLanguage();
		testedBean.action_continueAction();
		verify(jsfKernelBean, times(1)).addFacesMessage(FacesMessage.SEVERITY_INFO, TextResourceMessages.class,
				"dialog.deletionConfirmation.info.language.deleted", "SelectedLanguage");
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.OK, null);
	}

	@Test
	public void action_cancelDialog() {
		testedBean.action_cancelDialog();
		verify(requestContext, times(1)).returnFromDialog(ConfirmationBean.CANCEL, null);
	}

}
