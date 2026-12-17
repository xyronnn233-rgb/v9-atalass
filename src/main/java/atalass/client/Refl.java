package atalass.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Мелкие помощники для доступа к вложенным модам через рефлексию. */
final class Refl {
    static Class<?> cls(String name) throws ClassNotFoundException {
        return Class.forName(name, true, Refl.class.getClassLoader());
    }

    static Object getStatic(String cls, String field) {
        try {
            Field f = cls(cls).getDeclaredField(field);
            f.setAccessible(true);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean getStaticBool(String cls, String field) {
        Object o = getStatic(cls, field);
        return Boolean.TRUE.equals(o);
    }

    static void setStaticBool(String cls, String field, boolean v) {
        try {
            Field f = cls(cls).getDeclaredField(field);
            f.setAccessible(true);
            f.setBoolean(null, v);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("field {}.{}", cls, field, t);
        }
    }

    static Object callStatic(String cls, String method, Class<?>[] types, Object... args) {
        try {
            Method m = cls(cls).getDeclaredMethod(method, types);
            m.setAccessible(true);
            return m.invoke(null, args);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("method {}.{}", cls, method, t);
            return null;
        }
    }

    static boolean getBool(Object obj, String field) {
        try {
            Field f = obj.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.getBoolean(obj);
        } catch (Throwable t) {
            return false;
        }
    }

    static int getInt(Object obj, String field) {
        try {
            Field f = obj.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.getInt(obj);
        } catch (Throwable t) {
            return 0;
        }
    }

    static void call(Object obj, String method, Class<?>[] types, Object... args) {
        try {
            Method m = obj.getClass().getDeclaredMethod(method, types);
            m.setAccessible(true);
            m.invoke(obj, args);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("method {}", method, t);
        }
    }

    private Refl() {
    }
}
