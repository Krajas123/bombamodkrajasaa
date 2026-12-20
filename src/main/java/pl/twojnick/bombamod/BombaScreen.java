package pl.twojnick.bombamod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Random;

public class BombaScreen extends Screen {
    private static final String[] RANGES = {"192.0.2.", "198.51.100.", "203.0.113."};
    private static final String[] ISPS = {"NETWAVE SP. Z O.O.", "TELKOMET S.A.", "LUMINET POLSKA SP. Z O.O.", "ORBITCOM S.A."};

    private static final int W = 420, H = 250;

    private final String nick;
    private final String[] ips = new String[2];
    private final String[] isps = new String[2];
    private final int[] hits = new int[2];
    private final boolean[] online = {true, false};
    private int activeCard = -1;

    public BombaScreen(String nick) {
        super(Text.literal("Bomba"));
        this.nick = nick;
        Random r = new Random(nick.toLowerCase().hashCode());
        for (int i = 0; i < 2; i++) {
            ips[i] = RANGES[r.nextInt(RANGES.length)] + (1 + r.nextInt(253));
            isps[i] = ISPS[r.nextInt(ISPS.length)];
            hits[i] = 5 + r.nextInt(30);
        }
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    private int px() { return width / 2 - W / 2; }
    private int py() { return height / 2 - H / 2; }
    private int cardX(int i) { return px() + 16 + i * 202; }
    private int cardY() { return py() + 62; }
    private int btnX(int i) { return cardX(i) + 188 - 72; }
    private int btnY() { return cardY() + 110 - 28; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            if (in(mx, my, px() + W - 70, py() + 14, 56, 18)) { close(); return true; }
            for (int i = 0; i < 2; i++) {
                if (in(mx, my, btnX(i), btnY(), 64, 18)) {
                    if (FakeBomb.progress(nick) == -1f) {
                        activeCard = i;
                        FakeBomb.start(nick);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = px(), y = py();
        float prog = FakeBomb.progress(nick);

        ctx.fill(0, 0, width, height, 0x66000000);

        // panel + ramka
        ctx.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0xFF2B1622);
        ctx.fillGradient(x, y, x + W, y + H, 0xF2121626, 0xF2090B14);
        ctx.fill(x, y, x + W, y + 2, 0xFFE0264D);

        // avatar + nick
        ctx.fillGradient(x + 16, y + 14, x + 44, y + 42, 0xFFE0264D, 0xFF8A1030);
        String initial = nick.isEmpty() ? "?" : nick.substring(0, 1).toUpperCase();
        ctx.drawCenteredTextWithShadow(textRenderer, initial, x + 30, y + 24, 0xFFFFFFFF);
        ctx.drawText(textRenderer, Text.literal(nick).formatted(Formatting.BOLD), x + 54, y + 16, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Skanowanie hostów • Wyszukiwanie połączeń", x + 54, y + 29, 0xFFB03050, false);

        // zamknij
        boolean hc = in(mx, my, x + W - 70, y + 14, 56, 18);
        ctx.fill(x + W - 70, y + 14, x + W - 14, y + 32, hc ? 0xFF2A2F45 : 0xFF1A1E2E);
        ctx.drawCenteredTextWithShadow(textRenderer, "ZAMKNIJ", x + W - 42, y + 19, 0xFFCCCCCC);

        // karty
        for (int i = 0; i < 2; i++) {
            int cx = cardX(i), cy = cardY();
            boolean active = activeCard == i && prog != -1f;
            ctx.fill(cx - 1, cy - 1, cx + 189, cy + 111, active ? 0xFFE0264D : 0xFF2A2F45);
            ctx.fillGradient(cx, cy, cx + 188, cy + 110, 0xFF141827, 0xFF0F121D);

            ctx.drawText(textRenderer, hits[i] + " wystąpień", cx + 10, cy + 10, 0xFF8A8FA3, false);
            String st = online[i] ? "● ONLINE" : "● OFFLINE";
            ctx.drawText(textRenderer, st, cx + 188 - 10 - textRenderer.getWidth(st), cy + 10,
                online[i] ? 0xFF3DDC84 : 0xFFE5484D, false);

            ctx.getMatrices().push();
            ctx.getMatrices().scale(1.3f, 1.3f, 1f);
            ctx.drawText(textRenderer, ips[i], (int) ((cx + 10) / 1.3f), (int) ((cy + 30) / 1.3f), 0xFFFFFFFF, true);
            ctx.getMatrices().pop();

            ctx.drawText(textRenderer, isps[i], cx + 10, cy + 52, 0xFF6C7186, false);

            boolean hb = in(mx, my, btnX(i), btnY(), 64, 18) && prog == -1f;
            int c1 = hb ? 0xFFFF3B61 : 0xFFE0264D;
            int c2 = hb ? 0xFFB8153A : 0xFF9C1236;
            if (prog != -1f) { c1 = 0xFF3A2430; c2 = 0xFF2A1A24; }
            ctx.fillGradient(btnX(i), btnY(), btnX(i) + 64, btnY() + 18, c1, c2);
            ctx.drawCenteredTextWithShadow(textRenderer, "BOMBA", btnX(i) + 32, btnY() + 5, 0xFFFFFFFF);
        }

        // pasek postępu
        int bx = x + 16, by = y + 188, bw = W - 32;
        ctx.fill(bx, by, bx + bw, by + 8, 0xFF1A1E2E);
        float shown = prog < 0 ? 0f : Math.min(1f, prog);
        if (shown > 0) {
            ctx.fillGradient(bx, by, bx + (int) (bw * shown), by + 8, 0xFFFF3B61, 0xFFB8153A);
        }
        String status;
        int sc = 0xFFCCCCCC;
        if (prog == -1f) status = "Gotowy do ataku";
        else if (prog < 1f) status = "Lagowanie gracza... " + (int) Math.ceil((1f - prog) * 10) + "s";
        else { status = "Gracz rozłączony • /odbomb " + nick + " aby przywrócić"; sc = 0xFF3DDC84; }
        ctx.drawText(textRenderer, status, bx, by + 14, sc, true);

        // dyskretna adnotacja
        ctx.drawText(textRenderer, "symulacja • dane losowe", x + 16, y + H - 14, 0xFF3A3F55, false);
    }
}
