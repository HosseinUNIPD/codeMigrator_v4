package com.kobil.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class ReflectionUtils {

	private ReflectionUtils() {
	}

	public static Method makeMethodVisible(Class<?> clazz, String methodName) throws NoSuchMethodException {
		return makeMethodVisible(clazz, methodName, null);
	}

	public static Method makeMethodVisible(Class<?> clazz, String methodName, Class<?>[] parameterTypes) throws NoSuchMethodException {
		Method method;
		if (parameterTypes == null) {
			method = clazz.getDeclaredMethod(methodName);
		} else {
			method = clazz.getDeclaredMethod(methodName, parameterTypes);
		}
		method.setAccessible(true);
		return method;
	}
	
	public static void setPrivateStaticField(Class<?> clazz, String name, Object value) {

		Field field;
		try {
			field = clazz.getDeclaredField(name);
			field.setAccessible(true);
			field.set(clazz, value);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to set private static field", e);
		}
	}

	public static void setPrivateStaticFinalField(Class<?> clazz, String name, Object value) {
		try {
			Field field = clazz.getDeclaredField(name);
			field.setAccessible(true);
			Field modifiersField = Field.class.getDeclaredField("modifiers");
			modifiersField.setAccessible(true);
			modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
			field.set(null, value);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to set private static field", e);
		}
	}

	public static <E> E getPrivateField(Object object, String name) {

		Field field;
		try {
			field = object.getClass().getDeclaredField(name);
			field.setAccessible(true);
			return (E) field.get(object);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to get private field value", e);
		} 
	}

	public static <E> E getPrivateField(Class clazz, Object object, String name) {
		try {
			Field field = clazz.getDeclaredField(name);
			field.setAccessible(true);
			return (E) field.get(object);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to get private field value", e);
		}
	}

	public static <E> E getPrivateStaticField(Class clazz, String name) {

		Field field;
		try {
			field = clazz.getDeclaredField(name);
			field.setAccessible(true);
			return (E) field.get(clazz);
		} catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to get private field value", e);
		} 
	}

	private static Field getField(Object destinationObject, String fieldName, boolean isParentClassField) throws NoSuchFieldException {
		Field field;
		if (isParentClassField) {
			field = destinationObject.getClass().getSuperclass().getDeclaredField(fieldName);
		} else {
			field = destinationObject.getClass().getDeclaredField(fieldName);
		}
		field.setAccessible(true);
		return field;
	}
	
	public static void setPrivateField(Object destinationObject, String fieldName, Object value) {
		Field field;
		try {
			field = getField(destinationObject, fieldName, false);
		} catch (NoSuchFieldException e) {
			try {
				field = getField(destinationObject, fieldName, true);
			} catch (NoSuchFieldException ex) {
				throw new RuntimeException("Failed to set private field: " + destinationObject.getClass(), e);
			}
		}

		try {
			field.set(destinationObject, value);
		} catch (SecurityException  | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to set private field", e);
		}
	}

	public static void setPrivateField(Object destinationObject, String fieldName, Object value, boolean isParentClassField) {
		try {
			getField(destinationObject, fieldName, isParentClassField).set(destinationObject, value);
		} catch (NoSuchFieldException e) {
			throw new RuntimeException("Failed to set private field: " + destinationObject.getClass(), e);
		} catch (SecurityException  | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to set private field", e);
		}
	}

	public static void setSuperclassPrivateField(Class clazz, Object object, String name, Object value) {
		Class clz = object.getClass();
		while (clz != clazz) {
			if (clz == null) {
				throw new IllegalArgumentException("Superclass not found");
			}
			clz = clz.getSuperclass();
		}
		
		Field field;
		try {
			field = clz.getDeclaredField(name);
			field.setAccessible(true);
			field.set(object, value);
		} catch (NoSuchFieldException e) {
			throw new RuntimeException("Failed to set private field: " + object.getClass(), e);
		} catch (SecurityException  | IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Failed to set private field", e);
		}
	}

	public static Object invokeMethod(Object object, String name, Object[] args, @SuppressWarnings("rawtypes") Class[] types) {
		return invokeMethod( object,  name,  args, types, false) ;
	}
	
	public static Object invokeMethod(Object object, String name, Object[] args, @SuppressWarnings("rawtypes") Class[] types, boolean isParentClassField) {
		Object result;
		try {
			Method method;
			if (isParentClassField) {
				method = object.getClass().getSuperclass().getDeclaredMethod(name, types);
			} else {
				method = object.getClass().getDeclaredMethod(name, types);
			}
			method.setAccessible(true);
			result = method.invoke(object, args);
		} catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
			throw new RuntimeException(e);
		}
		return result;
	}
	public static Object invokeMethod(Object object, String name, Object... args) {
		@SuppressWarnings("rawtypes")
		List<Class> paramClasses = new ArrayList<>();
		for (Object arg : args) {
			paramClasses.add(arg.getClass());
		}
		@SuppressWarnings("rawtypes")
		Class[] types = paramClasses.toArray(new Class[args.length]);		
		return invokeMethod(object, name, args, types);
	}
	public static Object invokeStaticMethod(Class p_class, String name, Object[] args, Class[] types) {
		Object result;
		try {
			Method method = p_class.getDeclaredMethod(name, types);
			method.setAccessible(true);
			result = method.invoke(p_class, args);
		} catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
			throw new RuntimeException(e);
		}
		return result;
	}
	public static Object invokeStaticMethod(Class p_class, String name, Object... args) {
		List<Class> paramClasses = new ArrayList<>();
		for (Object arg : args) {
			paramClasses.add(arg.getClass());
		}
		Class[] types = paramClasses.toArray(new Class[args.length]);		
		return invokeStaticMethod(p_class, name, args, types);
	}

	public static List<Method> getNotStaticPublicMethods(final Class type) {

		final List<Method> allPublicMethods = new ArrayList<Method>();
		Class<?> klass = type;
		while (klass != Object.class) {
			for (final Method method : klass.getDeclaredMethods()) {
				if (Modifier.isPublic(method.getModifiers()) && !Modifier.isStatic(method.getModifiers())) {
					allPublicMethods.add(method);
				}
			}
			// move to the upper class in the hierarchy in search for more methods
			klass = klass.getSuperclass();
		}
		return allPublicMethods;
	}

	public static List<Method> getNotStaticPublicMethodsAnnotated(final Class<?> type, final Class<? extends Annotation> annotation) {
	    final List<Method> methods = new ArrayList<Method>();
	    Class<?> klass = type;
	    while (klass != Object.class) { // need to iterated thought hierarchy in order to retrieve methods from above the current instance
	        // iterate though the list of methods declared in the class represented by klass variable, and add those annotated with the specified annotation
	        for (final Method method : klass.getDeclaredMethods()) {
	            if (method.isAnnotationPresent(annotation)  && !Modifier.isStatic(method.getModifiers())) {
	                Annotation annotInstance = method.getAnnotation(annotation);
	                // TODO process annotInstance
	                methods.add(method);
	            }
	        }
	        // move to the upper class in the hierarchy in search for more methods
	        klass = klass.getSuperclass();
	    }
	    return methods;
	}
}