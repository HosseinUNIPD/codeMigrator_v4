package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Collectors;

import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.kobil.ssms.kernel.logic.logic.settings.Kgui;

import jakarta.persistence.Entity;

/**
 * 
 * @author Emanuel Galea
 * 
 */
public class ObjectUtils {
	/**
	 * Returns a copy of the object, or null if the object cannot be serialized.
	 */
	@SuppressWarnings("unchecked")
	public static <T> T copy(T orig) {
		T obj = null;
		try {
			// Write the object out to a byte array
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			ObjectOutputStream out = new ObjectOutputStream(bos);
			out.writeObject(orig);
			out.flush();
			out.close();

			// Make an input stream from the byte array and read
			// a copy of the object back in.
			ObjectInputStream in = new ObjectInputStream(
					new ByteArrayInputStream(bos.toByteArray()));
			obj = (T) in.readObject();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException cnfe) {
			cnfe.printStackTrace();
		}
		return obj;
	}
	
	/**
	 * @param from Object
	 * @param to Object
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 * @throws SecurityException
	 */
	public static void copyObjects(final Object from, final Object to) throws IllegalArgumentException,
			IllegalAccessException, SecurityException {
		
		List<Field> sourceFields = new ArrayList<>();
		Class<?> srcClazz = from.getClass();
		while (srcClazz != Object.class) {
			sourceFields.addAll(Arrays.asList(srcClazz.getDeclaredFields()));
			srcClazz = srcClazz.getSuperclass();
		}
		
		Map<String, Field> destFields = new HashMap<>();
		Class<?> destClazz = from.getClass();
		while (destClazz != Object.class) {
			destFields.putAll(Arrays.stream(destClazz.getDeclaredFields()).collect(
	                Collectors.toMap(Field::getName, field -> field)));
			destClazz = destClazz.getSuperclass();
		}
		
		Field destField;
		int modifiers;
		for (Field sourceField : sourceFields) {
			modifiers = sourceField.getModifiers();
			if (Modifier.isStatic(modifiers) || (Modifier.isFinal(modifiers))
					|| (Modifier.isTransient(modifiers))) {
				continue;
			}
			destField = destFields.get(sourceField.getName());
			destField.setAccessible(true);
			sourceField.setAccessible(true);
			destField.set(to, sourceField.get(from));

		}
	}
	
	/**
	 * @param oldObject Object
	 * @param newObject Object
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 * @throws SecurityException
	 * @throws NoSuchFieldException
	 */
	public static String compareObjects(final Object oldObject, final Object newObject)
			throws IllegalArgumentException, IllegalAccessException, SecurityException, NoSuchFieldException {
		String oldVal = ", old=";
		String newVal = ": new=";
		String fin = ";  ";
		StringBuilder stringBuilder = new StringBuilder();
		Field newField;
		int modifiers;
		List<Field> oldFields = getFieldsWithInheritFields(oldObject);
		List<Field> newFields = getFieldsWithInheritFields(newObject);
		Map<String, Field> newFieldMap = newFields.stream().collect(Collectors.toMap(Field::getName, field -> field, (oldValue, newValue) -> newValue));

		for (Field oldField : oldFields) {
			modifiers = oldField.getModifiers();
			if (Modifier.isStatic(modifiers) || (Modifier.isFinal(modifiers)) || (Modifier.isTransient(modifiers))) {
				continue;
			}
			newField = newFieldMap.get(oldField.getName());
			newField.setAccessible(true);
			oldField.setAccessible(true);
			Class<?> cls = oldField.getType();
			if (cls.equals(String.class)) {
				String oldString = (oldField.get(oldObject) != null) ? (String) oldField.get(oldObject) : "null";
				String newString = (newField.get(newObject) != null) ? (String) newField.get(newObject) : "null";
				if (oldString.equals(newString) == false) {
					stringBuilder.append(oldField.getName());
					Kgui kgui = oldField.getAnnotation(Kgui.class);
					if (kgui != null && kgui.password()) {
						stringBuilder.append(newVal);
						stringBuilder.append(newString.equals("null")?newString:":PASSWORD-PLACEHOLDER:");
					} else if (oldField.getName().toLowerCase().equals("stp")){
						stringBuilder.append(newVal);
						stringBuilder.append(newString.equals("null")?newString:":STP-PLACEHOLDER:");
					}	else {
						stringBuilder.append(newVal);
						stringBuilder.append(newString);
						stringBuilder.append(oldVal);
						stringBuilder.append(oldString);
					}
					stringBuilder.append(fin);
				}
			} else if ((cls.equals(Integer.class)) || (cls.equals(int.class))) {
				Integer oldInteger = (Integer) oldField.get(oldObject);
				Integer newInteger = (Integer) newField.get(newObject);
				if ((oldInteger == null && newInteger != null) ||
					(oldInteger != null && newInteger == null) ||
					(oldInteger != null && newInteger !=null && oldInteger.intValue() != newInteger.intValue())) {
					stringBuilder.append(oldField.getName());
					stringBuilder.append(newVal);
					stringBuilder.append((newInteger!=null?newInteger:"null"));
					stringBuilder.append(oldVal);
					stringBuilder.append((oldInteger!=null?oldInteger:"null"));
					stringBuilder.append(fin);
				}
			} else if ((cls.equals(Long.class)) || (cls.equals(long.class))) {
				if (!oldField.getName().equals("jpaVersion")){
					Long oldInteger = (Long) oldField.get(oldObject);
					Long newInteger = (Long) newField.get(newObject);
					if ((oldInteger == null && newInteger != null) ||
						(oldInteger != null && newInteger == null) ||
						(oldInteger != null && newInteger !=null && oldInteger.longValue() != newInteger.longValue())) {
						stringBuilder.append(oldField.getName());
						stringBuilder.append(newVal);
						stringBuilder.append((newInteger!=null?newInteger:"null"));
						stringBuilder.append(oldVal);
						stringBuilder.append((oldInteger!=null?oldInteger:"null"));
						stringBuilder.append(fin);
					}
				}
			} else if ((cls.equals(Byte.class)) || (cls.equals(byte.class))) {
				Byte oldByte = (Byte) oldField.get(oldObject);
				Byte newByte = (Byte) newField.get(newObject);
				if ((oldByte == null && newByte != null) ||
					(oldByte != null && newByte == null) ||
					(oldByte != null && newByte !=null && oldByte.byteValue() != newByte.byteValue())) {
					stringBuilder.append(oldField.getName());
					stringBuilder.append(newVal);
					stringBuilder.append((newByte!=null?newByte:"null"));
					stringBuilder.append(oldVal);
					stringBuilder.append((oldByte!=null?oldByte:"null"));
					stringBuilder.append(fin);
				}
			} else if (cls.equals(boolean.class)) {
				Boolean oldBoolean = (Boolean) oldField.get(oldObject);
				Boolean newBoolean = (Boolean) newField.get(newObject);
				if ((oldBoolean == null && newBoolean != null) ||
					(oldBoolean != null && newBoolean == null) ||
					(oldBoolean != null && newBoolean !=null && oldBoolean.booleanValue() != newBoolean.booleanValue())) {
					stringBuilder.append(oldField.getName());
					stringBuilder.append(newVal);
					stringBuilder.append((newBoolean!=null?newBoolean:"null"));
					stringBuilder.append(oldVal);
					stringBuilder.append((oldBoolean!=null?oldBoolean:"null"));
					stringBuilder.append(fin);
				}
			} else if (cls.equals(Date.class)) {
				Date oldDate = (Date) oldField.get(oldObject);
				Date newDate = (Date) oldField.get(newObject);
				if ((oldDate == null && newDate != null) 
					|| (oldDate != null && newDate == null) 
					|| (oldDate != null && newDate != null && oldDate.compareTo(newDate) != 0)) {
					stringBuilder.append(oldField.getName());
					stringBuilder.append(newVal);
					stringBuilder.append((newDate!=null?DateUtils.formatDateTime(newDate):"null"));
					stringBuilder.append(oldVal);
					stringBuilder.append((oldDate!=null?DateUtils.formatDateTime(oldDate):"null"));
					stringBuilder.append(fin);
				}
			}

		}
		return stringBuilder.toString();
	}

	private static List<Field> getFieldsWithInheritFields(Object object) {
		Class<? extends Object> clazz = object.getClass();
		List<Field> fields = new ArrayList<>();
		while (clazz != Object.class) {
			fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
			clazz = clazz.getSuperclass();
		}
		return fields;
	}

	public static String compareObjectsContainsList(final Object oldObject, final Object newObject)
			throws IllegalArgumentException, IllegalAccessException, SecurityException, NoSuchFieldException {
		String oldVal = ", old=";
		String newVal = ": new=";
		String fin = ";  ";
		StringBuilder stringBuilder = new StringBuilder();
		Class<? extends Object> oldObjectClass = oldObject.getClass();
		Class<? extends Object> newObjectClass = newObject.getClass();
		Field newField;
		int modifiers;
		for (Field oldField : oldObjectClass.getDeclaredFields()) {
			modifiers = oldField.getModifiers();
			if (Modifier.isStatic(modifiers) || (Modifier.isFinal(modifiers)) || (Modifier.isTransient(modifiers))) {
				continue;
			}
			newField = newObjectClass.getDeclaredField(oldField.getName());
			newField.setAccessible(true);
			oldField.setAccessible(true);
			Class<? > cls = oldField.getType();
			if (cls.equals(List.class) && oldObjectClass.getAnnotation(Entity.class) == null ) {

				List<Object> oldList = new ArrayList<>(Arrays.asList(oldField.get(oldObject)));
				if (oldField.get(oldObject) == null) {
					oldList = new ArrayList<>();
				}
				List<Object> newList = new ArrayList<>(Arrays.asList(oldField.get(newObject)));

				String oldString = Joiner.on("").join(oldList);
				String newString = Joiner.on("").join(newList);
				if (oldString.equals(newString) == false) {
					stringBuilder.append(oldField.getName());
					Kgui kgui = oldField.getAnnotation(Kgui.class);
					if (kgui != null && kgui.password()) {
						stringBuilder.append(newVal);
						stringBuilder.append(newString.equals("null") ? newString : ":PASSWORD-PLACEHOLDER:");
					} else if (oldField.getName().toLowerCase().equals("stp")) {
						stringBuilder.append(newVal);
						stringBuilder.append(newString.equals("null") ? newString : ":STP-PLACEHOLDER:");
					} else {
						stringBuilder.append(newVal);
						stringBuilder.append(newString);
						stringBuilder.append(oldVal);
						stringBuilder.append(oldString);
					}
					stringBuilder.append(fin);
				}
			}
		}
		return stringBuilder.toString();
	}

	public static UUID convertToUUID(Object value) {
		try {
			Preconditions.checkNotNull(value);

			if (value instanceof String) {
				return UUID.fromString((String) value);
			}
		} catch (Exception ignored) {}

		return null;
	}
}
