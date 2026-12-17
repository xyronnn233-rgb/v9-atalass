package atalass.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Доступ к вложенным модам через рефлексию (компилировать их вместе не нужно). */
final class Mods {

    static Object entrypoint(String modId) {
        try {
            for (EntrypointContainer<ClientModInitializer> c :
                    FabricLoader.getInstance().getEntrypointContainers("client", ClientModInitializer.class)) {
                if (c.getProvider().getMetadata().getId().equals(modId)) {
                    return c.getEntrypoint();
                }
            }
        } catch (Throwable t) {
            AtalassClient.LOG.warn("entrypoint {} not found", modId, t);
        }
        return null;
    }

    /** Открыть экран мода с публичным конструктором без аргументов. */
    static void openScreen(String className) {
        try {
            Class<?> c = Class.forName(className, true, Mods.class.getClassLoader());
            Constructor<?> k = c.getDeclaredConstructor();
            k.setAccessible(true);
            Minecraft.getInstance().setScreen((Screen) k.newInstance());
        } catch (Throwable t) {
            AtalassClient.LOG.warn("cannot open {}", className, t);
        }
    }

    // ---- Myst Homes: хом ставится и при пролёте сквозь метку ----

    private static double prevX, prevZ;
    private static boolean hasPrev;
    private static int prevStep = -1;

    /**
     * Мод сам ставит хом, когда ты стоишь на земле в радиусе 3 блоков от метки. Здесь то же самое в воздухе:
     * если за тик ты пролетел через этот круг, хом ставится, пока ты ещё летишь.
     */
    @SuppressWarnings("unchecked")
    static void mystAirHome(Minecraft mc) {
        if (mc.player == null) {
            hasPrev = false;
            return;
        }
        Object my = entrypoint("mystmod");
        if (my == null) return;
        try {
            Field planF = my.getClass().getDeclaredField("plan");
            Field stepF = my.getClass().getDeclaredField("step");
            planF.setAccessible(true);
            stepF.setAccessible(true);
            java.util.List<int[]> plan = (java.util.List<int[]>) planF.get(my);
            int step = stepF.getInt(my);
            double x = mc.player.getX();
            double z = mc.player.getZ();
            boolean had = hasPrev && prevStep == step;
            double px = had ? prevX : x;
            double pz = had ? prevZ : z;
            if (Math.hypot(x - px, z - pz) > 10) {
                // слишком большой скачок за тик: это телепорт, а не полёт
                px = x;
                pz = z;
            }
            prevX = x;
            prevZ = z;
            hasPrev = true;
            prevStep = step;
            if (plan == null || step >= plan.size() || onGround(mc.player)) return;

            int[] t = plan.get(step);
            double tx = t[0] + 0.5;
            double tz = t[1] + 0.5;
            if (distToSegment(tx, tz, px, pz, x, z) <= 3.0) {
                Method set = my.getClass().getDeclaredMethod("setHome", Minecraft.class);
                set.setAccessible(true);
                set.invoke(my, mc);
            }
        } catch (Throwable t) {
            AtalassClient.LOG.warn("myst air home", t);
        }
    }

    private static boolean onGround(Object player) {
        for (String name : new String[]{"onGround", "isOnGround"}) {
            try {
                Method m = player.getClass().getMethod(name);
                return (boolean) m.invoke(player);
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    /** Расстояние от точки (tx,tz) до отрезка из прошлой позиции в текущую. */
    private static double distToSegment(double tx, double tz, double ax, double az, double bx, double bz) {
        double dx = bx - ax;
        double dz = bz - az;
        double len2 = dx * dx + dz * dz;
        double u = len2 < 1e-9 ? 0 : ((tx - ax) * dx + (tz - az) * dz) / len2;
        u = Math.max(0, Math.min(1, u));
        return Math.hypot(tx - (ax + u * dx), tz - (az + u * dz));
    }

    private Mods() {
    }
}
