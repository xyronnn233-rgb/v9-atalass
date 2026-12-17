package atalass.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AtalassClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("atalass_client");

    /** Сочетание открытия меню: - и = одновременно (на клавиатуре + это Shift и =). Нигде не настраивается. */
    private static final int OPEN_KEY_1 = GLFW.GLFW_KEY_MINUS;
    private static final int OPEN_KEY_2 = GLFW.GLFW_KEY_EQUAL;

    /** Родной экран ChunkHelper. Клиент открывает свой, поэтому старый сразу закрываем. */
    private static final String OLD_CHUNK_SCREEN = "com.chunkhelper.ChunkHelperScreen";

    private boolean comboWas;
    private boolean applied;

    @Override
    public void onInitializeClient() {
        Config.load();
        Registry.init();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        if (!applied) {
            applied = true;
            Registry.applyKeyMappings();
        }
        if (mc.screen != null && mc.screen.getClass().getName().equals(OLD_CHUNK_SCREEN)) {
            mc.setScreen(null);
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        Mods.mystAirHome(mc);
        long window = GLFW.glfwGetCurrentContext();

        boolean combo = down(window, OPEN_KEY_1) && down(window, OPEN_KEY_2);
        if (combo && !comboWas && mc.screen == null) {
            mc.setScreen(new ClickGui());
        }
        comboWas = combo;

        for (Bind b : Registry.allBinds()) {
            if (b.action == null) continue;
            int code = b.get.getAsInt();
            boolean d = code > 0 && down(window, code);
            if (d && !b.held && mc.screen == null) {
                b.action.run();
            }
            b.held = d;
        }
    }

    static boolean down(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }
}
