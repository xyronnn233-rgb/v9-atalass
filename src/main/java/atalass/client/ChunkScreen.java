package atalass.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Новый экран ChunkHelper в стиле клиента. Настройки живут в самом моде, экран только их меняет. */
public class ChunkScreen extends Screen {
    private static final int PW = 320;
    private static final int PH = 240;

    private EditBox nameBox;
    private EditBox numBox;
    private EditBox teamBox;
    private EditBox ownerBox;

    private long openAt;
    private long lastFrame;
    private float k = 0.2f;
    private final Map<String, Float> hov = new HashMap<>();

    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    private final List<Hit> hits = new ArrayList<>();

    public ChunkScreen() {
        super(Component.literal("ChunkHelper"));
    }

    public static void open() {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ChunkScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int px() {
        return (width - PW) / 2;
    }

    private int py() {
        return (height - PH) / 2;
    }

    @Override
    protected void init() {
        int x = px() + 14;
        int inner = PW - 28;
        int numW = 56;
        int nameW = inner - numW - 6;
        int y = py();

        nameBox = field(x, y + 90, nameW, 32, ChunkBridge.str("prefix"));
        numBox = field(x + nameW + 6, y + 90, numW, 6, String.valueOf(ChunkBridge.num("counter")));
        teamBox = field(x, y + 124, inner, 256, ChunkBridge.str("teammates"));
        ownerBox = field(x, y + 158, inner, 256, ChunkBridge.str("owners"));
    }

    private EditBox field(int x, int y, int w, int max, String value) {
        EditBox b = new EditBox(font, x + 6, y + 4, w - 12, 12, Component.literal(""));
        b.setBordered(false);
        b.setMaxLength(max);
        b.setValue(value);
        addWidget(b);
        return b;
    }

    // ---------- отрисовка ----------

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        long now = System.nanoTime();
        if (openAt == 0) openAt = now;
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        k = 1f - (float) Math.exp(-dt * 16f);
        float e = Ui.ease((now - openAt) / Ui.openNs());
        hits.clear();

        Ui.backdrop(g, width, height, e, now);

        var pose = g.pose();
        pose.pushMatrix();
        float mxc = width / 2f;
        float myc = height / 2f;
        float s = 0.90f + 0.10f * Ui.back((now - openAt) / Ui.openNs());
        pose.translate(mxc, myc);
        pose.scale(s, s);
        pose.translate(-mxc, -myc);

        int x = px();
        int y = py();
        int inner = PW - 28;
        int fx = x + 14;

        float pulse = 0.7f + 0.3f * Ui.pulse(now, 3.5f);
        Ui.glow(g, x, y, PW, PH, 8, Ui.ACCENT, e * pulse);
        Ui.frame(g, x, y, PW, PH, 8, Ui.ca(Ui.PANEL, e), Ui.ca(Ui.PANEL_EDGE, e));
        Ui.shimmer(g, x + 10, y + 1, PW - 20, now, e);

        Ui.title(g, font, "ChunkHelper", fx, y + 11, 1.5f, Ui.ACCENT_LIGHT, e);
        Ui.text(g, font, "автоприват чанков для клиента Atalass", fx, y + 30, Ui.ca(Ui.DIM, e));

        // переключатели
        int half = (inner - 6) / 2;
        boolean on = ChunkBridge.bool("enabled");
        boolean coords = ChunkBridge.bool("useCoords");
        toggle(g, "Автоприват: " + (on ? "Да" : "Нет"), fx, y + 48, half, on, mx, my, e, () -> {
            ChunkBridge.setBool("enabled", !ChunkBridge.bool("enabled"));
            ChunkBridge.call("save");
        });
        toggle(g, "Точки: " + (coords ? "координаты" : "от игрока"), fx + half + 6, y + 48, half, coords, mx, my, e, () -> {
            ChunkBridge.setBool("useCoords", !ChunkBridge.bool("useCoords"));
            ChunkBridge.call("save");
        });

        // подписи и поля
        int numW = 56;
        int nameW = inner - numW - 6;
        label(g, "Название", fx, y + 78, e);
        label(g, "Номер", fx + nameW + 6, y + 78, e);
        label(g, "Мемберы", fx, y + 112, e);
        label(g, "Овнеры", fx, y + 146, e);

        // номер обновляется сам после успешного привата
        if (!numBox.isFocused()) {
            String cur = String.valueOf(ChunkBridge.num("counter"));
            if (!cur.equals(numBox.getValue())) numBox.setValue(cur);
        }
        back(g, nameBox, fx, y + 90, nameW, e);
        back(g, numBox, fx + nameW + 6, y + 90, numW, e);
        back(g, teamBox, fx, y + 124, inner, e);
        back(g, ownerBox, fx, y + 158, inner, e);
        if (e > 0.5f) {
            nameBox.render(g, mx, my, delta);
            numBox.render(g, mx, my, delta);
            teamBox.render(g, mx, my, delta);
            ownerBox.render(g, mx, my, delta);
        }

        // кнопки
        button(g, "Заприватить чанк", fx, y + 184, inner, 20, true, mx, my, e, () -> {
            apply();
            ChunkBridge.claim();
        });
        button(g, "Сбросить память", fx, y + 208, half, 18, false, mx, my, e,
                () -> ChunkBridge.call("resetServerMemory"));
        button(g, "Готово", fx + half + 6, y + 208, half, 18, false, mx, my, e, () -> {
            apply();
            onClose();
        });

        // статус текущего чанка
        String st = ChunkBridge.status();
        if (!st.isEmpty()) {
            int col = st.contains("запривачен") ? Ui.OK : Ui.WARN;
            String shown = Ui.trim(font, st, inner);
            Ui.text(g, font, shown, fx, y + PH - 10, Ui.ca(col, e));
        }

        pose.popMatrix();
    }

    private void label(GuiGraphics g, String s, int x, int y, float e) {
        Ui.text(g, font, s, x, y, Ui.ca(Ui.DIM, e));
    }

    private void back(GuiGraphics g, EditBox box, int x, int y, int w, float e) {
        if (box.isFocused()) {
            Ui.rr(g, x - 1, y - 1, w + 2, 20, 6, Ui.ca(Ui.ACCENT, e));
        }
        Ui.rr(g, x, y, w, 18, 5, Ui.ca(Ui.FIELD, e));
    }

    private void toggle(GuiGraphics g, String label, int x, int y, int w, boolean active, int mx, int my,
                        float e, Runnable action) {
        float v = hv("t:" + x, Ui.inside(mx, my, x, y, w, 18));
        int fill = active ? Ui.mix(Ui.SELECTED, Ui.ACCENT_DEEP, v) : Ui.mix(Ui.ROW, Ui.ROW_HOVER, v);
        Ui.rr(g, x, y, w, 18, 5, Ui.ca(fill, e));
        int dot = active ? Ui.OK : Ui.DIM;
        Ui.rr(g, x + 7, y + 7, 4, 4, 2, Ui.ca(dot, e));
        Ui.text(g, font, label, x + 16, y + 5, Ui.ca(active ? Ui.TEXT : Ui.DIM, e));
        hits.add(new Hit(x, y, w, 18, action));
    }

    private void button(GuiGraphics g, String label, int x, int y, int w, int h, boolean filled, int mx, int my,
                        float e, Runnable action) {
        float v = hv("b:" + label, Ui.inside(mx, my, x, y, w, h));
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

    private float hv(String key, boolean on) {
        float v = hov.getOrDefault(key, 0f);
        v += ((on ? 1f : 0f) - v) * k;
        hov.put(key, v);
        return v;
    }

    // ---------- логика ----------

    private void apply() {
        if (!ChunkBridge.available()) return;
        ChunkBridge.setStr("prefix", nameBox.getValue().trim());
        String n = numBox.getValue().trim();
        if (!n.isEmpty()) {
            try {
                ChunkBridge.setNum("counter", Integer.parseInt(n));
            } catch (NumberFormatException ignored) {
            }
        }
        ChunkBridge.setStr("teammates", teamBox.getValue().trim());
        ChunkBridge.setStr("owners", ownerBox.getValue().trim());
        ChunkBridge.call("save");
    }

    @Override
    public void removed() {
        apply();
        super.removed();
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
}
