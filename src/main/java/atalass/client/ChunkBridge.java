package atalass.client;


/** Доступ к ChunkHelper через рефлексию: его поля и методы публичные и статические. */
final class ChunkBridge {
    private static final String CLASS = "com.chunkhelper.ChunkHelperClient";
    private static Class<?> cls;

    private static Class<?> cls() throws ClassNotFoundException {
        if (cls == null) {
            cls = Class.forName(CLASS, true, ChunkBridge.class.getClassLoader());
        }
        return cls;
    }

    static boolean available() {
        try {
            cls();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static String str(String field) {
        try {
            Object o = cls().getField(field).get(null);
            return o == null ? "" : o.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static int num(String field) {
        try {
            return cls().getField(field).getInt(null);
        } catch (Throwable t) {
            return 0;
        }
    }

    static boolean bool(String field) {
        try {
            return cls().getField(field).getBoolean(null);
        } catch (Throwable t) {
            return false;
        }
    }

    static void setStr(String field, String value) {
        try {
            cls().getField(field).set(null, value);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("ChunkHelper field {}", field, t);
        }
    }

    static void setNum(String field, int value) {
        try {
            cls().getField(field).setInt(null, value);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("ChunkHelper field {}", field, t);
        }
    }

    static void setBool(String field, boolean value) {
        try {
            cls().getField(field).setBoolean(null, value);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("ChunkHelper field {}", field, t);
        }
    }

    static void call(String method) {
        try {
            cls().getMethod(method).invoke(null);
        } catch (Throwable t) {
            AtalassClient.LOG.warn("ChunkHelper method {}", method, t);
        }
    }

    static String status() {
        try {
            Object o = cls().getMethod("statusCurrent").invoke(null);
            return o == null ? "" : o.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    /** Заприватить чанк под игроком: имя = префикс + номер, номер растёт сам после успеха. */
    static void claim() {
        call("claimNow");
    }

    private ChunkBridge() {
    }
}
