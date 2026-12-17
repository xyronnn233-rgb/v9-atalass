package atalass.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** Панель p5glow в стиле клиента. Данные живут в самом моде (xyz.execute.Friends), экран только их меняет. */
public class P5Screen extends StyledScreen {
    private static final String FR = "xyz.execute.Friends";
    private static final int ROWS = 6;

    private EditBox input;
    private int scroll;
    private String error = "";

    public P5Screen() {
        super("p5glow", "белая броня друзьям · by Atalass", 300, 300);
    }

    public static void open() {
        show(new P5Screen());
    }

    @SuppressWarnings("unchecked")
    private static List<String> names() {
        Object o = Refl.getStatic(FR, "NAMES");
        if (o instanceof List) {
            return (List<String>) o;
        }
        return new ArrayList<>();
    }

    private static void save() {
        Refl.callStatic(FR, "save", new Class<?>[0]);
    }

    @Override
    protected void init() {
        input = field(px() + 14, py() + 112, pw - 28 - 30, 17, "");
    }

    @Override
    protected void content(GuiGraphics g, int mx, int my, int x, int y) {
        int fx = x + 14;
        int inner = pw - 28;

        boolean fw = Refl.getStaticBool(FR, "friendsWhite");
        boolean sw = Refl.getStaticBool(FR, "selfWhite");
        checkRow(g, "Белая броня у друзей", fx, y + 46, inner, fw, mx, my, () -> {
            Refl.setStaticBool(FR, "friendsWhite", !Refl.getStaticBool(FR, "friendsWhite"));
            save();
        });
        checkRow(g, "Белая броня на мне", fx, y + 72, inner, sw, mx, my, () -> {
            Refl.setStaticBool(FR, "selfWhite", !Refl.getStaticBool(FR, "selfWhite"));
            save();
        });

        label(g, "Добавить друга", fx, y + 98);
        fieldBack(g, input, fx, y + 110, inner - 30);
        if (input.getValue().isEmpty() && !input.isFocused()) {
            Ui.text(g, font, "Ник друга...", fx + 6, y + 115, Ui.ca(0xFF5E5780, e));
        }
        if (e > 0.5f) {
            input.render(g, mx, my, 0f);
        }
        button(g, "+", fx + inner - 24, y + 110, 24, 18, true, mx, my, this::addFriend);

        List<String> list = names();
        if (error.isEmpty()) {
            label(g, "Друзья: " + list.size(), fx, y + 136);
        } else {
            Ui.text(g, font, error, fx, y + 136, Ui.ca(Ui.BAD, e));
        }

        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size() - ROWS)));
        for (int i = 0; i < ROWS && i + scroll < list.size(); i++) {
            int ry = y + 150 + i * 22;
            int idx = i + scroll;
            boolean over = Ui.inside(mx, my, fx, ry, inner, 20);
            float v = hv("fr:" + i, over);
            Ui.rr(g, fx, ry, inner, 20, 5, Ui.ca(Ui.mix(Ui.ROW, Ui.ROW_HOVER, v), e));
            Ui.rr(g, fx + 1, ry + 5, 2, 10, 1, Ui.ca(Ui.mix(Ui.ACCENT_DEEP, Ui.ACCENT, v), e));
            Ui.text(g, font, list.get(idx), fx + 10, ry + 6, Ui.ca(Ui.TEXT, e));
            boolean overX = Ui.inside(mx, my, fx + inner - 24, ry, 24, 20);
            float vx = hv("x:" + i, overX);
            Ui.text(g, font, "×", fx + inner - 15, ry + 6, Ui.ca(Ui.mix(Ui.DIM, Ui.BAD, vx), e));
            hits.add(new Hit(fx + inner - 24, ry, 24, 20, () -> {
                List<String> l = names();
                if (idx < l.size()) {
                    l.remove(idx);
                    save();
                }
            }));
        }
        if (list.size() > ROWS) {
            int total = list.size() - ROWS;
            int trackH = ROWS * 22 - 2;
            int thumb = Math.max(14, trackH * ROWS / list.size());
            int ty = y + 150 + (int) ((trackH - thumb) * (scroll / (float) total));
            Ui.rr(g, fx + inner + 5, ty, 3, thumb, 1, Ui.ca(Ui.ACCENT, e * 0.85f));
        }

        Ui.text(g, font, "Колесо: листать   Esc: закрыть", fx, y + ph - 14, Ui.ca(Ui.DIM, e));
    }

    private void addFriend() {
        String n = input.getValue().trim();
        if (n.isEmpty()) return;
        Object valid = Refl.callStatic(FR, "isValid", new Class<?>[]{String.class}, n);
        if (!Boolean.TRUE.equals(valid)) {
            error = "Только англ. буквы, цифры и _";
            return;
        }
        Object ok = Refl.callStatic(FR, "add", new Class<?>[]{String.class, boolean.class}, n, true);
        if (Boolean.TRUE.equals(ok)) {
            error = "";
            input.setValue("");
            scroll = Integer.MAX_VALUE / 2;
        } else {
            error = "Этот ник уже в списке";
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if ((key == 257 || key == 335) && input.isFocused()) {
            addFriend();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY));
        return true;
    }
}
