package atalass.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Основа всех окон клиента: появление с масштабом, свечение, рамка, переключатели, кнопки, поля. */
abstract class StyledScreen extends Screen {
    protected final int pw;
    protected final int ph;
    protected final String heading;
    protected final String sub;

    protected long openAt;
    protected long lastFrame;
    protected long nowNs;
    protected float k = 0.2f;
    protected float e;
    protected final Map<String, Float> hov = new HashMap<>();

    protected record Hit(int x, int y, int w, int h, Runnable action) {
    }

    protected final List<Hit> hits = new ArrayList<>();

    protected StyledScreen(String title, String sub, int pw, int ph) {
        super(Component.literal(title));
        this.heading = title;
        this.sub = sub;
        this.pw = pw;
        this.ph = ph;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    protected int px() {
        return (width - pw) / 2;
    }

    protected int py() {
        return (height - ph) / 2;
    }

    /** Содержимое окна. x, y: левый верхний угол панели. */
    protected abstract void content(GuiGraphics g, int mx, int my, int x, int y);

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        nowNs = System.nanoTime();
        if (openAt == 0) openAt = nowNs;
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (nowNs - lastFrame) / 1e9f);
        lastFrame = nowNs;
        k = 1f - (float) Math.exp(-dt * 16f);
        e = Ui.ease((nowNs - openAt) / Ui.openNs());
        hits.clear();

        Ui.backdrop(g, width, height, e, nowNs);

        var pose = g.pose();
        pose.pushMatrix();
        float cxm = width / 2f;
        float cym = height / 2f;
        float s = 0.90f + 0.10f * Ui.back((nowNs - openAt) / Ui.openNs());
        pose.translate(cxm, cym + (1f - e) * 10f);
        pose.scale(s, s);
        pose.translate(-cxm, -cym);

        int x = px();
        int y = py();
        float p = 0.7f + 0.3f * Ui.pulse(nowNs, 3.5f);
        Ui.glow(g, x, y, pw, ph, 8, Ui.ACCENT, e * p);
        Ui.frame(g, x, y, pw, ph, 8, Ui.ca(Ui.PANEL, e), Ui.ca(Ui.PANEL_EDGE, e));
        Ui.shimmer(g, x + 10, y + 1, pw - 20, nowNs, e);

        Ui.title(g, font, heading, x + 14, y + 11, 1.5f, Ui.ACCENT_LIGHT, e);
        if (sub != null) {
            Ui.text(g, font, sub, x + 14, y + 29, Ui.ca(Ui.DIM, e));
        }

        content(g, mx, my, x, y);
        pose.popMatrix();
    }

    // ---------- элементы ----------

    protected float hv(String key, boolean on) {
        float v = hov.getOrDefault(key, 0f);
        v += ((on ? 1f : 0f) - v) * k;
        hov.put(key, v);
        return v;
    }

    protected void label(GuiGraphics g, String s, int x, int y) {
        Ui.text(g, font, s, x, y, Ui.ca(Ui.DIM, e));
    }

    /** Строка с переключателем-ползунком. */
    protected void switchRow(GuiGraphics g, String label, int x, int y, int w, boolean on, int mx, int my,
                             Runnable action) {
        float v = hv("r:" + label, Ui.inside(mx, my, x, y, w, 20));
        float st = hv("sw:" + label, on);
        Ui.rr(g, x, y, w, 20, 6, Ui.ca(Ui.mix(Ui.ROW, Ui.ROW_HOVER, v), e));
        Ui.text(g, font, label, x + 9, y + 6, Ui.ca(Ui.mix(Ui.DIM, Ui.TEXT, Math.max(v, st)), e));
        int tx = x + w - 34;
        Ui.rr(g, tx, y + 4, 26, 12, 6, Ui.ca(Ui.mix(Ui.TRACK, Ui.ACCENT, st), e));
        int knobX = tx + 2 + (int) (st * 14f);
        Ui.rr(g, knobX, y + 6, 8, 8, 4, Ui.ca(Ui.mix(0xFF9189B0, Ui.ON_ACCENT, st), e));
        hits.add(new Hit(x, y, w, 20, action));
    }

    /** Строка с квадратной галочкой справа, как в панелях на фото: плоская, без карточки. */
    protected void checkRow(GuiGraphics g, String label, int x, int y, int w, boolean on, int mx, int my,
                            Runnable action) {
        float v = hv("cr:" + label, Ui.inside(mx, my, x, y, w, 24));
        float st = hv("crs:" + label, on);
        Ui.text(g, font, label, x, y + 8, Ui.ca(Ui.mix(Ui.DIM, Ui.TEXT, Math.max(v, st)), e));
        Ui.checkbox(g, x + w - 18, y + 3, 18, st, e);
        hits.add(new Hit(x, y, w, 24, action));
    }

    protected void button(GuiGraphics g, String label, int x, int y, int w, int h, boolean filled, int mx, int my,
                          Runnable action) {
        float v = hv("b:" + label + x + ":" + y, Ui.inside(mx, my, x, y, w, h));
        if (filled) {
            Ui.glow(g, x, y, w, h, 5, Ui.ACCENT, e * v * 0.9f);
        }
        int fill = filled ? Ui.mix(Ui.ACCENT, Ui.ACCENT_LIGHT, v) : Ui.mix(Ui.ROW, Ui.SELECTED, v);
        Ui.rr(g, x, y, w, h, 5, Ui.ca(fill, e));
        int tw = filled ? Ui.boldWidth(font, label) : Ui.width(font, label);
        int tx = x + (w - tw) / 2;
        int ty = y + (h - 8) / 2;
        if (filled) {
            Ui.bold(g, font, label, tx, ty, Ui.ca(Ui.ON_ACCENT, e));
        } else {
            Ui.text(g, font, label, tx, ty, Ui.ca(Ui.ACCENT_LIGHT, e));
        }
        hits.add(new Hit(x, y, w, h, action));
    }

    /** Подложка под EditBox: тёмное поле с фиолетовой рамкой, когда в нём курсор. */
    protected void fieldBack(GuiGraphics g, EditBox box, int x, int y, int w) {
        float f = hv("f:" + x + ":" + y, box.isFocused());
        if (f > 0.02f) {
            Ui.glow(g, x, y, w, 18, 5, Ui.ACCENT, e * f * 0.7f);
            Ui.rr(g, x - 1, y - 1, w + 2, 20, 6, Ui.ca(Ui.ACCENT, e * f));
        }
        Ui.rr(g, x, y, w, 18, 5, Ui.ca(Ui.FIELD, e));
    }

    protected EditBox field(int x, int y, int w, int max, String value) {
        EditBox b = new EditBox(font, x + 6, y + 4, w - 12, 12, Component.literal(""));
        b.setBordered(false);
        b.setMaxLength(max);
        b.setValue(value);
        addWidget(b);
        return b;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int mx = (int) event.x();
            int my = (int) event.y();
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (Ui.inside(mx, my, h.x, h.y, h.w, h.h)) {
                    h.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    static void show(Screen s) {
        Minecraft.getInstance().setScreen(s);
    }
}
