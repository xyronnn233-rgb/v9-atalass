package atalass.client;

/** Настройки внешнего вида клиента (раздел «Внешний вид»). Хранятся в config/atalass-client.properties. */
final class Settings {
    static boolean glow() {
        return Config.getInt("ui.glow", 1) == 1;
    }

    static void setGlow(boolean on) {
        Config.setInt("ui.glow", on ? 1 : 0);
    }

    static boolean anim() {
        return Config.getInt("ui.anim", 1) == 1;
    }

    static void setAnim(boolean on) {
        Config.setInt("ui.anim", on ? 1 : 0);
    }

    /** 0..100, по умолчанию 70. */
    static int glowPct() {
        return Config.getInt("ui.glowPct", 70);
    }

    static void setGlowPct(int v) {
        Config.setInt("ui.glowPct", v);
    }

    /** 0..100, по умолчанию 33 (это скорость 1,0x). */
    static int speedPct() {
        return Config.getInt("ui.speedPct", 33);
    }

    static void setSpeedPct(int v) {
        Config.setInt("ui.speedPct", v);
    }

    static float glowMul() {
        return glow() ? glowPct() / 70f : 0f;
    }

    /** Множитель скорости анимаций: 0,5x ... 2,0x. Если анимации выключены, окна появляются сразу. */
    static float speed() {
        return anim() ? 0.5f + 1.5f * speedPct() / 100f : 60f;
    }

    static String speedText() {
        return String.format(java.util.Locale.ROOT, "%.1f", 0.5f + 1.5f * speedPct() / 100f).replace('.', ',') + "x";
    }

    private Settings() {
    }
}
