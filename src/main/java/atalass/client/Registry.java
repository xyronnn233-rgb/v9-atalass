package atalass.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Список модов клиента, их описания, команды и бинды. */
final class Registry {
    static final String[] CATEGORIES = {"Бой", "Визуал", "Игрок", "Мир"};
    static final List<Module> MODULES = new ArrayList<>();
    /** Привязки к обычным KeyMapping других модов: имя -> id бинда. */
    private static final List<String[]> KEYMAPS = new ArrayList<>();

    static void init() {
        // ---- Бой ----
        Module crystal = new Module("crystal", "Sodium", "Бой",
                "Оптимизирует клиент и снижает задержки. Работает сам.",
                "Работает автоматически, без клавиш и команд: оптимизирует работу клиента и снижает задержки. "
                        + "Настройки можно открыть через Mod Menu, если он у тебя стоит.");
        MODULES.add(crystal);

        // ---- Визуал ----
        Module p5 = new Module("p5glow", "p5glow", "Визуал",
                "Белая броня друзьям, красная всем остальным.",
                "Добавь ники друзей в панели. У друзей броня становится белой, у остальных красной. "
                        + "Отдельно можно включить белую броню на себе.");
        p5.openLabel = "Открыть панель друзей";
        p5.open = P5Screen::open;
        p5.binds.add(polled("p5glow.open", "p5glow: открыть панель", p5.open));
        MODULES.add(p5);

        // ---- Игрок ----

        Module heads = new Module("chatheads", "Chat Heads", "Игрок",
                "Быстрая смена предметов: проклятие и левитация по названию.",
                "Несмотря на название, мод про смену предметов в инвентаре. Клавиша «Включить» включает и выключает мод "
                        + "(в чат придёт сообщение), клавиша «Смена» меняет предметы, пока мод включён. "
                        + "По умолчанию клавиши не назначены, назначь их в разделе «Бинды».");
        heads.binds.add(keyMapping("chatheads.enable", "Chat Heads: включить мод", "key.chatheads.enable"));
        heads.binds.add(keyMapping("chatheads.toggle", "Chat Heads: смена предметов", "key.chatheads.toggle"));
        MODULES.add(heads);

        // ---- Мир ----
        Module chunk = new Module("chunkhelper", "ChunkHelper", "Мир",
                "Автоприват чанков через WorldEdit и WorldGuard.",
                "Открой панель, задай название, овнеров и мемберов. Назначь бинд «заприватить чанк» в разделе «Бинды»: "
                        + "каждое нажатие приватит чанк, в котором ты стоишь. Номер растёт сам: первый чанк получит 1, "
                        + "следующий 2, потом 3, 4 и так далее. Если имя занято, мод возьмёт следующий свободный номер.");
        chunk.openLabel = "Открыть панель ChunkHelper";
        chunk.open = ChunkScreen::open;
        chunk.binds.add(polled("chunkhelper.claim", "ChunkHelper: заприватить чанк", ChunkBridge::claim));
        chunk.binds.add(polled("chunkhelper.open", "ChunkHelper: открыть панель", chunk.open));
        MODULES.add(chunk);

        Module myst = new Module("myst", "Myst Homes", "Мир",
                "Телепорт к мисту по плану, маркер на экране.",
                "Составь план командой /mm plan <число>, дальше телепорт идёт по клавише «Тп к мисту». "
                        + "Хом ставится, когда ты приземлился на метке, а также если пролетел сквозь неё в воздухе. "
                        + "Клавиша по умолчанию не назначена, назначь её в разделе «Бинды».");
        myst.commands.add("/mm plan <1-900>: составить план");
        myst.commands.add("/mm skip: пропустить текущую точку");
        myst.commands.add("/mm stop: остановить");
        myst.commands.add("/mm list: показать план");
        myst.binds.add(keyMapping("myst.go", "Myst: тп к мисту", "\u0422\u043f \u043a \u043c\u0438\u0441\u0442\u0443"));
        MODULES.add(myst);
    }

    static List<Bind> allBinds() {
        List<Bind> out = new ArrayList<>();
        for (Module m : MODULES) out.addAll(m.binds);
        return out;
    }

    /** Клавиша, за которой следит сам клиент и вызывает действие. */
    private static Bind polled(String id, String label, Runnable action) {
        return new Bind(id, label, () -> Config.getInt(id), c -> Config.setInt(id, c), action);
    }

    /** Клавиша мода, зарегистрированная как обычный KeyMapping. */
    private static Bind keyMapping(String id, String label, String keyMappingName) {
        KEYMAPS.add(new String[]{id, keyMappingName});
        return new Bind(id, label, () -> Config.getInt(id), c -> {
            Config.setInt(id, c);
            apply(keyMappingName, c);
        }, null);
    }

    /** Один раз после запуска: снять родные клавиши модов и поставить те, что выбраны в клиенте. */
    static void applyKeyMappings() {
        for (String[] e : KEYMAPS) {
            apply(e[1], Config.getInt(e[0]));
        }
    }

    private static void apply(String keyMappingName, int code) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        for (KeyMapping km : mc.options.keyMappings) {
            if (km.getName().equals(keyMappingName)) {
                km.setKey(code > 0 ? InputConstants.Type.KEYSYM.getOrCreate(code) : InputConstants.UNKNOWN);
            }
        }
        KeyMapping.resetMapping();
    }

    private Registry() {
    }
}
