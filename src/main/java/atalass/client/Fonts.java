package atalass.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * Шрифты клиента (Manrope, лежат в assets/atalass_client/font).
 * Если на сборке ругается именно на этот файл, его можно удалить целиком:
 * в Ui.java тогда нужно заменить вызовы Fonts.regular(s) и Fonts.bold(s) на Component.literal(s).
 */
final class Fonts {
    private static final Style REGULAR = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("atalass_client", "ui")));
    private static final Style BOLD = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("atalass_client", "ui_bold")));

    private static final Style LOGO = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("atalass_client", "logo")));

    /** Наклонный шрифт только для названия клиента (Kanit Bold Italic). */
    static Component logo(String s) {
        return Component.literal(s).withStyle(LOGO);
    }

    static Component regular(String s) {
        return Component.literal(s).withStyle(REGULAR);
    }

    static Component bold(String s) {
        return Component.literal(s).withStyle(BOLD);
    }

    private Fonts() {
    }
}
