package pl.twojnick.bombamod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Stan efektu - wszystko lokalne, tylko wizualne. */
public final class FakeBomb {
    public static final long LAG_MS = 10_000;

    private record Bomb(String nick, long start) {}

    private static final Map<String, Bomb> RUNNING = new ConcurrentHashMap<>();
    private static final Set<String> KICKED = ConcurrentHashMap.newKeySet();

    private FakeBomb() {}

    private static String key(String nick) { return nick.toLowerCase(Locale.ROOT); }

    public static void start(String nick) {
        String k = key(nick);
        if (RUNNING.containsKey(k) || KICKED.contains(k)) return;
        RUNNING.put(k, new Bomb(nick, System.currentTimeMillis()));
    }

    public static void restore(String nick) {
        String k = key(nick);
        RUNNING.remove(k);
        KICKED.remove(k);
    }

    /** -1 = nie wystartowano, 0..1 = w trakcie, 2 = gracz wyrzucony */
    public static float progress(String nick) {
        String k = key(nick);
        if (KICKED.contains(k)) return 2f;
        Bomb b = RUNNING.get(k);
        if (b == null) return -1f;
        return Math.min(1f, (System.currentTimeMillis() - b.start) / (float) LAG_MS);
    }

    /** Wolane co klatke z mixina - czy gracz ma byc ukryty. */
    public static boolean shouldHide(String nick) {
        if (RUNNING.isEmpty() && KICKED.isEmpty()) return false;
        String k = key(nick);
        if (KICKED.contains(k)) return true;
        Bomb b = RUNNING.get(k);
        if (b == null) return false;
        long el = System.currentTimeMillis() - b.start;
        long slot = el / 180;
        double chance = 0.12 + 0.65 * Math.min(1.0, el / (double) LAG_MS);
        return rand(slot, k.hashCode()) < chance;
    }

    private static double rand(long slot, int salt) {
        long h = slot * 0x9E3779B97F4A7C15L ^ salt;
        h ^= h >>> 33; h *= 0xff51afd7ed558ccdL; h ^= h >>> 33;
        return (h >>> 11) * 0x1.0p-53;
    }

    public static void tick(MinecraftClient mc) {
        if (RUNNING.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Bomb> e : RUNNING.entrySet()) {
            if (now - e.getValue().start >= LAG_MS) {
                RUNNING.remove(e.getKey());
                KICKED.add(e.getKey());
                if (mc.inGameHud != null) {
                    mc.inGameHud.getChatHud().addMessage(
                        Text.literal(e.getValue().nick + " left the game").formatted(Formatting.YELLOW));
                }
            }
        }
    }
}
