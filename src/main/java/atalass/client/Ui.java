package atalass.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Общие цвета и рисование: чёрно-фиолетовый стиль, скруглённые панели, свечение, частицы, плавные переходы. */
final class Ui {
    static final int ACCENT = 0xFF8B5CF6;
    static final int ACCENT_LIGHT = 0xFFC4B5FD;
    static final int ACCENT_DEEP = 0xFF5B21B6;
    static final int TEXT = 0xFFF4F0FF;
    static final int DIM = 0xFF9189B0;
    static final int PANEL = 0xF2060410;
    static final int PANEL_EDGE = 0x808B5CF6;
    static final int ROW = 0xFF0F0B1A;
    static final int ROW_HOVER = 0xFF1A1230;
    static final int SELECTED = 0xFF2B1A55;
    static final int FIELD = 0xFF09060F;
    static final int OK = 0xFF58E0A5;
    static final int WARN = 0xFFFFD66B;
    static final int BAD = 0xFFFF6B7A;
    /** Белый текст на фиолетовых кнопках. */
    static final int ON_ACCENT = 0xFFFFFFFF;

    static final long OPEN_MS = 300;
    static final long CLOSE_MS = 170;
    /** Цвет «дорожки» ползунка и пустой галочки, а также сплошной фон панели. */
    static final int TRACK = 0xFF221836;
    static final int PANEL_SOLID = 0xFF060410;

    static float openNs() {
        return OPEN_MS * 1e6f / Settings.speed();
    }

    static float closeNs() {
        return CLOSE_MS * 1e6f / Settings.speed();
    }

    static int ca(int color, float a) {
        float k = Math.max(0f, Math.min(1f, a));
        int al = (int) ((color >>> 24) * k);
        return (al << 24) | (color & 0xFFFFFF);
    }

    static int mix(int c1, int c2, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) * (1 - k) + ((c2 >>> 24) & 255) * k);
        int r = (int) (((c1 >>> 16) & 255) * (1 - k) + ((c2 >>> 16) & 255) * k);
        int g = (int) (((c1 >>> 8) & 255) * (1 - k) + ((c2 >>> 8) & 255) * k);
        int b = (int) ((c1 & 255) * (1 - k) + ((c2 & 255) * k));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** 0..1 -> плавное замедление в конце. */
    static float ease(float t) {
        float k = Math.max(0f, Math.min(1f, t));
        float inv = 1f - k;
        return 1f - inv * inv * inv;
    }

    /** 0..1 -> лёгкий «пружинный» выезд (чуть перелетает и возвращается). */
    static float back(float t) {
        float k = Math.max(0f, Math.min(1f, t));
        float c1 = 1.4f;
        float c3 = c1 + 1f;
        float u = k - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }

    /** Медленная пульсация 0..1 для свечения. */
    static float pulse(long nowNs, float seconds) {
        double t = (nowNs / 1e9) / seconds;
        return (float) (0.5 + 0.5 * Math.sin(t * Math.PI * 2));
    }

    /** Закрашенный прямоугольник со скруглёнными углами. */
    static void rr(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if ((color >>> 24) == 0) return;
        int rad = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < rad; i++) {
            double d = rad - i - 0.5;
            int dx = rad - (int) Math.round(Math.sqrt((double) rad * rad - d * d));
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, color);
            g.fill(x + dx, y + h - 1 - i, x + w - dx, y + h - i, color);
        }
        g.fill(x, y + rad, x + w, y + h - rad, color);
    }

    /** Панель с тонкой рамкой. */
    static void frame(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int edge) {
        rr(g, x, y, w, h, r, edge);
        rr(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    /** Мягкое свечение вокруг панели: несколько прозрачных рамок, от большой к маленькой. */
    static void glow(GuiGraphics g, int x, int y, int w, int h, int r, int color, float strength) {
        strength *= Settings.glowMul();
        if (strength <= 0.001f) return;
        for (int i = 8; i >= 1; i--) {
            float a = strength * 0.022f * (9 - i) / 4f;
            rr(g, x - i, y - i, w + i * 2, h + i * 2, r + i, ca(color, a));
        }
    }

    /** Фон за окном: сильное затемнение, фиолетовая дымка снизу и плывущие вверх частицы. */
    static void backdrop(GuiGraphics g, int w, int h, float e, long nowNs) {
        g.fill(0, 0, w, h, ca(0xA6000000, e));
        float p = 0.75f + 0.25f * pulse(nowNs, 5f);
        float gm = Math.min(1f, Settings.glowMul());
        g.fillGradient(0, h / 3, w, h, ca(0x008B5CF6, e), ca(0x508B5CF6, e * p * 0.6f * gm));
        g.fillGradient(0, 0, w, h / 3, ca(0x40000000, e), 0x00000000);
        particles(g, w, h, e, nowNs);
    }

    /** Мелкие светящиеся точки: медленно плывут вверх, покачиваются и мерцают. */
    static void particles(GuiGraphics g, int w, int h, float e, long nowNs) {
        float mul = Math.min(1f, Settings.glowMul());
        if (mul <= 0.01f || e <= 0.01f) return;
        double t = Settings.anim() ? nowNs / 1e9 : 0.0;
        int n = Math.max(12, Math.min(40, w * h / 25000));
        float span = h + 24f;
        for (int i = 0; i < n; i++) {
            double fx = (i * 0.6180339887) % 1.0;
            double fy = (i * 0.7548776662) % 1.0;
            float speed = 6f + (i % 5) * 4f;
            float y = h + 8f - (float) ((t * speed + fy * span) % span);
            int x = (int) (fx * w + Math.sin(t * 0.5 + i) * 6.0);
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 1.3 + i * 1.7);
            float edge = Math.max(0f, Math.min(1f, Math.min(y / (h * 0.3f), (h - y) / 30f)));
            float a = e * mul * edge * (0.15f + 0.45f * tw);
            int size = (i % 4 == 0) ? 2 : 1;
            int col = ca(i % 3 == 0 ? ACCENT_LIGHT : ACCENT, a);
            g.fill(x, (int) y, x + size, (int) y + size, col);
        }
    }

    /** Тонкая линия, по которой бежит светлое пятно. */
    static void shimmer(GuiGraphics g, int x, int y, int w, long nowNs, float a) {
        double t = (nowNs / 1e9) / 3.2;
        float head = (float) (t - Math.floor(t));
        for (int i = 0; i < w; i += 2) {
            float pos = i / (float) w;
            float d = Math.abs(pos - head);
            d = Math.min(d, 1f - d);
            float k = Math.max(0f, 1f - d * 5f);
            int col = mix(ca(ACCENT, 0.25f), ca(ACCENT_LIGHT, 1f), k);
            g.fill(x + i, y, x + Math.min(w, i + 2), y + 1, ca(col, a));
        }
    }

    static void text(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, Fonts.regular(s), x, y, color, false);
    }

    static void bold(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, Fonts.bold(s), x, y, color, false);
    }

    static int width(Font f, String s) {
        return f.width(Fonts.regular(s));
    }

    static int boldWidth(Font f, String s) {
        return f.width(Fonts.bold(s));
    }

    /** Обрезает строку многоточием, чтобы она влезла в maxWidth. */
    static String trim(Font f, String s, int maxWidth) {
        if (width(f, s) <= maxWidth) return s;
        int dots = width(f, "...");
        int end = s.length();
        while (end > 0 && width(f, s.substring(0, end)) + dots > maxWidth) {
            end--;
        }
        return s.substring(0, end) + "...";
    }

    /** Крупный жирный заголовок со свечением. */
    static void title(GuiGraphics g, Font f, String s, int x, int y, float scale, int color, float a) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x, (float) y);
        pose.scale(scale, scale);
        int shown = Math.max(0, Math.min(s.length(), Math.round(s.length() * Math.min(1f, a * 1.5f))));
        var c = Fonts.bold(s.substring(0, shown));
        int glow = ca(ACCENT, 0.30f * a);
        g.drawString(f, c, 1, 0, glow, false);
        g.drawString(f, c, -1, 0, glow, false);
        g.drawString(f, c, 0, 1, glow, false);
        g.drawString(f, c, 0, -1, glow, false);
        g.drawString(f, c, 0, 0, ca(color, a), false);
        pose.popMatrix();
    }

    /** Название клиента: наклонный шрифт, буквы по очереди выезжают снизу, цвет плавно уходит в фиолетовый, мягкая тень. */
    static void logo(GuiGraphics g, Font f, String s, int x, int y, float scale, int color, float a) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x, (float) y);
        pose.scale(scale, scale);
        int cx = 0;
        for (int i = 0; i < s.length(); i++) {
            var c = Fonts.logo(s.substring(i, i + 1));
            float la = Math.max(0f, Math.min(1f, (a * 1.5f - i * 0.12f) * 3f));
            float k = s.length() <= 1 ? 0f : i / (float) (s.length() - 1);
            int col = mix(color, ACCENT, k);
            int dy = (int) ((1f - la) * 4f);
            g.drawString(f, c, cx + 1, 1 + dy, ca(ACCENT_DEEP, 0.9f * la), false);
            g.drawString(f, c, cx, dy, ca(col, la), false);
            cx += f.width(c);
        }
        pose.popMatrix();
    }

    /** Квадратная скруглённая галочка как в панелях p5glow: on 0..1 для плавного включения. */
    static void checkbox(GuiGraphics g, int x, int y, int size, float on, float alpha) {
        rr(g, x, y, size, size, 5, ca(TRACK, alpha));
        if (on > 0.02f) {
            int sz = Math.max(2, Math.round(size * on));
            int off = (size - sz) / 2;
            rr(g, x + off, y + off, sz, sz, 5, ca(ACCENT, alpha));
            if (on > 0.6f) {
                int sh = (size - 14) / 2;
                int[][] pts = {{3, 6}, {4, 7}, {5, 8}, {6, 7}, {7, 6}, {8, 5}, {9, 4}};
                for (int[] q : pts) {
                    g.fill(x + sh + q[0], y + sh + q[1], x + sh + q[0] + 2, y + sh + q[1] + 2, ca(0xFFFFFFFF, alpha * on));
                }
            }
        }
    }

    static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private Ui() {
    }
}
