package com.kobil.ssms.kernel.presentation.jsf.settings;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import javax.el.ExpressionFactory;
import javax.faces.component.UIInput;
import javax.faces.component.UISelectItems;
import javax.faces.component.html.HtmlInputSecret;
import javax.faces.component.html.HtmlInputText;
import javax.faces.component.html.HtmlOutputText;
import javax.faces.component.html.HtmlPanelGrid;
import javax.faces.component.html.HtmlSelectBooleanCheckbox;
import javax.faces.component.html.HtmlSelectOneMenu;
import javax.faces.context.FacesContext;
import javax.faces.convert.DoubleConverter;
import javax.faces.convert.IntegerConverter;
import javax.faces.model.SelectItem;

import org.apache.log4j.Logger;

import com.kobil.ssms.NeedsToBeReviewed;
import com.kobil.ssms.kernel.logic.settings.Kgui;
import com.kobil.ssms.kernel.logic.util.StringUtils;
import com.kobil.utils.ValidationUtils;

/**
 * @author Emanuel Galea
 */
@NeedsToBeReviewed
public class SettingsUtil {

	private static Logger logger = Logger.getLogger(SettingsUtil.class);

	private SettingsUtil() {
	}

	/**
	 * This method is used to update advanced settings by values taken from SSMS Advanced Settings page
	 * @param values - values retrieved from UI
	 * @param moduleSettings - current advanced settings before save.
	 * @throws IllegalAccessException
	 */
	public static void deserializeClass(List<SettingField> values, Object moduleSettings)
			throws IllegalAccessException {
		ValidationUtils.validateNotNull(values, "values must not be null");
		ValidationUtils.validateNotNull(moduleSettings, "obj must not be null");

		List<Field> fields = new ArrayList<>();

		Class clazz = moduleSettings.getClass();
		while (clazz != Object.class) {
			fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
			clazz = clazz.getSuperclass();
		}

		for (SettingField dynValue : values) {
			for (Field field : fields) {
				field.setAccessible(true);
				if (field.getName().equals(dynValue.getName())) {
					field.set(moduleSettings, dynValue.getValue());
					break;
				}
			}
		}
	}

	/**
	 * @param cls
	 * @param obj
	 * @return
	 */
	public static List<SettingField> serializeClass(Object obj) {

		// FIXME: add validations of input parameter
		List<SettingField> values = new ArrayList<>();

		Class<?> clazz = obj.getClass();
		do {
			if (clazz.isAnnotation() || clazz.isInterface()) {
				continue;
			}

			processObject(obj, clazz, values);
			clazz = clazz.getSuperclass();
		} while (clazz != null && !Object.class.equals(clazz));
			
		return values;
	}

	private static void processObject(Object obj, Class<?> clazz, List<SettingField> values) {
		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			Kgui kgui = field.getAnnotation(Kgui.class);
			// Ignore fileds without @KGUI and with ignore marker
			if (kgui == null || kgui.ignore()) {
				continue;
			}
			int mod = field.getModifiers();

			if (!(Modifier.isStatic(mod) || Modifier.isTransient(mod) || Modifier.isFinal(mod))) {
				values.add(new SettingField(field, obj));
			}
		}
	}

	public static HtmlPanelGrid populateTable(Locale locale, List<SettingField> dynValues, HtmlPanelGrid htmlPanelGrid,
			Object object, String bindObject) throws IllegalAccessException {

		// FIXME: add validations of input parameter

		htmlPanelGrid.getChildren().clear();
		Field field;
		SettingField dynValue;
		if (dynValues == null) {
			return htmlPanelGrid;
		}

		// FIXME: this has nothing to do with kernel, so it should not be here
		ResourceBundle res = null;

		try {
			res = ResourceBundle.getBundle("com.kobil.ssms.asm.resource.Dyn", locale);
		} catch (MissingResourceException e) {
			logger.trace("Can not be found: ", e);
		}

		String className = object.getClass().getSimpleName();
		ExpressionFactory eFactory = FacesContext.getCurrentInstance().getApplication().getExpressionFactory();
		Kgui kgui;
		String fieldLabel;
		for (int i = 0; i < dynValues.size(); i++) {
			dynValue = dynValues.get(i);
			field = dynValue.getField();
			kgui = field.getAnnotation(Kgui.class);

			/**
			 * If there is Password in Advanced-Setting, we also put username
			 * and password as hidden fields, so the Firefox does not auto-fill
			 * the username and password. It then fills the hidden fields
			 * because if Firefox identifies a password type input field it
			 * enters the auto saved password and assumes the field before to be
			 * the field for user name. autocomplete = "off" is not working in
			 * Firefox after version 30.0
			 */
			if (kgui != null && kgui.password()) {
				HtmlPanelGrid pg = new HtmlPanelGrid();
				pg.setColumns(3);
				pg.setStyleClass("autosettingsnobord");
				HtmlOutputText out = new HtmlOutputText();
				fieldLabel = getFieldNameResource(res, className, field.getName());
				if (((i+1) % 2) == 0) {
					out.setStyleClass("autosettingsevenbgcolor");
				} else {
					out.setStyleClass("autosettingsoddbgcolor");
				}
				out.setValue(fieldLabel);

				pg.getChildren().add(out);

				HtmlInputText hiddenInput = new HtmlInputText();
				hiddenInput.setStyle("display:none;width:1px !important; height:8px !important;");
				pg.getChildren().add(hiddenInput);

				HtmlInputSecret hiddenInputPass = new HtmlInputSecret();
				hiddenInputPass.setStyle("display:none;width:1px !important; height:8px !important;");
				pg.getChildren().add(hiddenInputPass);

				htmlPanelGrid.getChildren().add(pg);
			} else {

				// 1. cell - label
				HtmlOutputText out = new HtmlOutputText();
				fieldLabel = getFieldNameResource(res, className, field.getName());
				out.setValue(fieldLabel);
				htmlPanelGrid.getChildren().add(out);
			}
			// 2. cell - input cell
			UIInput input = getHtmlInput(eFactory, "#{" + bindObject + "[" + i + "].value}", dynValue, object,
					fieldLabel);
			input.setId(dynValue.getName());
			htmlPanelGrid.getChildren().add(input);

			// 3. cell . help description cell
			HtmlOutputText out = new HtmlOutputText();
			if (kgui != null && kgui.help() != null && kgui.help().length() > 0) {
				out.setValue(kgui.help());
			} else {
				out.setValue(" ");
			}
			htmlPanelGrid.getChildren().add(out);
			
			// 4. cell error message cell - is it really used ??
			out = new HtmlOutputText();
			out.setValue(dynValue.getErrorMessage());
			htmlPanelGrid.getChildren().add(out);
			
			UIInput inputHiddenBackup = getHtmlInput(eFactory, "#{" + bindObject + "[" + i + "].valueBackup}", dynValue, object,
					fieldLabel);
			inputHiddenBackup.setId("valueBackup_" + dynValue.getName());
			htmlPanelGrid.getChildren().add(inputHiddenBackup);

		}
		return htmlPanelGrid;
	}

	static UIInput getHtmlInput(ExpressionFactory eFactory, String binding, SettingField dynValue, Object object,
			String fieldLabel) throws IllegalArgumentException, IllegalAccessException {

		// FIXME: add validations of input parameter

		FacesContext fc = FacesContext.getCurrentInstance();
		Field field = dynValue.getField();
		field.setAccessible(true);
		Class<?> cls = field.getType();
		Kgui kgui = field.getAnnotation(Kgui.class);
		if ((cls.equals(Integer.class)) || (cls.equals(int.class))) {

			HtmlInputText input = new HtmlInputText();
			input.setValueExpression("value",
					eFactory.createValueExpression(fc.getELContext(), binding, Integer.class));
			input.setValue(field.get(object));
			input.setMaxlength(8);
			input.setConverter(new IntegerConverter());
			input.setLabel(fieldLabel);
			input.setAutocomplete("off");

			if (kgui != null && (kgui.style() != null) && kgui.style().length() > 0) {
				input.setStyle(kgui.style());
			} else {
				input.setStyle("width: 70px");
			}
			// if (kgui != null && kgui.help() != null && kgui.help().length() >
			// 0) {
			// input.setTitle(kgui.help());
			// }

			return input;
		} else if ((cls.equals(Double.class)) || (cls.equals(double.class))) {

				HtmlInputText input = new HtmlInputText();
				input.setValueExpression("value",
						eFactory.createValueExpression(fc.getELContext(), binding, Double.class));
				input.setValue(field.get(object));
				input.setMaxlength(8);
				input.setConverter(new DoubleConverter());
				input.setLabel(fieldLabel);
				input.setAutocomplete("off");

				if (kgui != null && (kgui.style() != null) && kgui.style().length() > 0) {
					input.setStyle(kgui.style());
				} else {
					input.setStyle("width: 70px");
				}

				return input;			
		} else if (cls.equals(String.class)) {

			if (kgui != null && kgui.choose().length > 0) {
				HtmlSelectOneMenu select = new HtmlSelectOneMenu();
				select.setLabel(fieldLabel);
				select.setValueExpression("value",
						eFactory.createValueExpression(fc.getELContext(), binding, String.class));
				// populate the drop down list
				UISelectItems items = new UISelectItems();
				ArrayList<SelectItem> arr = new ArrayList<SelectItem>(kgui.choose().length);
				for (int i = 0; i < kgui.choose().length; i++) {
					arr.add(new SelectItem((String) kgui.choose()[i], kgui.choose()[i]));
				}
				items.setValue(arr);
				select.getChildren().add(items);
				select.setValue(dynValue.getValue());

				return select;
			}

			UIInput input;
			if (kgui != null && kgui.password()) {
				input = new HtmlInputSecret();
				((HtmlInputSecret) input).setLabel(fieldLabel);
				if (kgui.style().isEmpty() == false) {
					((HtmlInputSecret) input).setStyle(kgui.style());
				}
				((HtmlInputSecret) input).setRedisplay(true);
				((HtmlInputSecret) input).setAutocomplete("off");
			} else {
				input = new HtmlInputText();
				((HtmlInputText) input).setLabel(fieldLabel);
				if (kgui != null && (kgui.style().isEmpty() == false)) {
					((HtmlInputText) input).setStyle(kgui.style());
				}
				((HtmlInputText) input).setAutocomplete("off");
			}
			input.setValueExpression("value", eFactory.createValueExpression(fc.getELContext(), binding, String.class));
			input.setRendered(true);
			if (dynValue.getValue() == null) {
				/**
				 * EG: At VAKIF Bank we did get a null. We don't know the reason
				 * why. Seems that old JAXB did return null for empty strings.
				 * so we set now empty String for a null string.
				 */
				input.setValue("");
			} else {
				input.setValue(dynValue.getValue());
			}
			return input;

		} else if (cls.equals(boolean.class)) {
			HtmlSelectBooleanCheckbox input = new HtmlSelectBooleanCheckbox();
			input.setValueExpression("value",
					eFactory.createValueExpression(fc.getELContext(), binding, Boolean.class));
			input.setValue(field.get(object));
			input.setLabel(fieldLabel);

			return input;
		} else {
			HtmlInputText input = new HtmlInputText();
			input.setValue("??? Unknown Class Type ???" + cls);
			return input;
		}

	}

	public static String getFieldNameResource(ResourceBundle res, String className, String key) {

		// FIXME: add validations of input parameter

		if (res == null) {
			return StringUtils.convertKeyToName(key);
		}

		String value = null;
		try {
			value = res.getString(className + "." + key);
		} catch (MissingResourceException exp) {
			value = StringUtils.convertKeyToName(key);
		}

		return value;
	}

	/**
	 * @param cls
	 * @param obj
	 * @return
	 */
	public static Field getFieldFromObject(Object obj, String variableName) {
		Class<?> clazz = obj.getClass();
		while (clazz != Object.class) {
			Field[] fields = clazz.getDeclaredFields();
			for (Field field : fields) {
				Kgui kgui = field.getAnnotation(Kgui.class);
				if (kgui != null && kgui.ignore() == true) {
					continue;
				}
				int mod = field.getModifiers();
				// we need not check the PUBLIC modifier as we list only public
				// fields
				if (!(Modifier.isStatic(mod) || Modifier.isTransient(mod) || Modifier.isFinal(mod))
						&& StringUtils.equalIgnoreCaseAndDelimiters(field.getName(), variableName)) {
					try {
						field.setAccessible(true);
						return field;
					} catch (IllegalArgumentException e) {
						logger.warn(e);
					}
				}

			}
			clazz = clazz.getSuperclass();
		}

		return null;
	}

}
