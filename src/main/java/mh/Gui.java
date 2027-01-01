package mh;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Gui extends Screen {
    private static final String[] CATS = {"Combat", "Move", "Player", "Render", "HUD"};
    private Mod binding;

    public Gui() { super(Text.literal("MiHack")); }

    private void neon(DrawContext c, int x1, int y1, int x2, int y2) {
        for (int i = 3; i >= 1; i--) c.drawBorder(x1 - i, y1 - i, x2 - x1 + i * 2, y2 - y1 + i * 2, ((70 - i * 18) << 24) | 0xFF0033);
        c.drawBorder(x1, y1, x2 - x1, y2 - y1, 0xFFFF0033);
    }

    private final long opened = System.currentTimeMillis();
    private static final String[] INFO = {"Pega solo al más cercano", "Pega al apuntar", "Ayuda a apuntar", "Clics automáticos",
        "Golpes críticos", "Corta y retoma el sprint", "Sin empuje", "Agranda la hitbox", "Más alcance", "Volar", "Sin daño de caída",
        "Come con la mano secundaria", "Rompe sin pausa", "Resalta jugadores", "Visión nocturna", "Lista de módulos activos",
        "Vida del objetivo", "Muestra los FPS", "Clics por segundo", "Teclas en pantalla", "Tu armadura", "Tus efectos", "Avisos al activar",
        "Gira y pega", "Tótem en la otra mano", "Correr más rápido", "Sprint automático", "Subir bloques sin saltar", "Trepar paredes", "Saltar más alto", "Saltar en el aire", "Flotar en agua", "Caer lento",
        "Pone bloques bajo tus pies", "Colocar rápido", "Revivir solo", "Cámara libre", "Ver minerales", "Líneas a jugadores", "Dibuja las hitboxes"};
    private static int tab;

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        ctx.fillGradient(0, 0, width, height, 0xD8050000, 0xE8300008);
        for (int i = 0; i < 45; i++) {
            int px = (i * 97 + (int) (now / 90)) % width;
            int py = height - (int) ((now / (25 + i % 5 * 8) + i * 53) % height);
            ctx.fill(px, py, px + 1 + i % 2, py + 1 + i % 2, 0x66FF0033);
        }
        int slide = (int) (Math.max(0, 1 - (now - opened) / 250.0) * -30);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, 6 + slide, 0);
        ctx.getMatrices().scale(2, 2, 1);
        ctx.drawCenteredTextWithShadow(textRenderer, "§lPotatoCh3at §c§lClient", 0, 0, -1);
        ctx.getMatrices().pop();
        int line = 60 + (int) (25 * Math.sin(now / 400.0));
        ctx.fill(width / 2 - line - 20, 25 + slide, width / 2 + line + 20, 26 + slide, 0xFFFF0033);

        Mod hover = at(mx, my);
        int x = width / 2 - 150, tw = 300 / CATS.length;
        ctx.fill(x - 6, 32, x + 306, 160, 0xF0090909);
        ctx.drawBorder(x - 6, 32, 312, 128, 0xFFFF0033);
        ctx.drawBorder(x - 7, 31, 314, 130, 0x55FF0033);
        for (int c = 0; c < CATS.length; c++) {
            ctx.fill(x + c * tw + 1, 36, x + (c + 1) * tw - 1, 50, c == tab ? 0xFFD0002A : 0xFF240008);
            ctx.drawCenteredTextWithShadow(textRenderer, CATS[c], x + c * tw + tw / 2, 39, -1);
        }
        int i = 0;
        for (Mod m : Mod.values()) {
            if (!m.cat.equals(CATS[tab])) continue;
            int bx = x + i % 2 * 151, by = 56 + i / 2 * 17;
            ctx.fill(bx, by, bx + 149, by + 15, m.on ? 0xFF7A0019 : m == hover ? 0xFF2B0A10 : 0xFF151518);
            if (m.on) ctx.fill(bx, by, bx + 2, by + 15, 0xFFFF0033);
            String s = binding == m ? "tecla..." : m.name() + (m.step > 0 ? "  §c" + m.value : "");
            ctx.drawTextWithShadow(textRenderer, s, bx + 6, by + 4, m.on ? -1 : 0xFFAAAAAA);
            i++;
        }
        String help = hover != null ? INFO[hover.ordinal()] : "Clic: activar | Rueda: ajustar | Clic derecho: tecla";
        ctx.drawCenteredTextWithShadow(textRenderer, help, width / 2, height - 12, 0xFFDDDDDD);
    }

    private Mod at(double mx, double my) {
        int x = width / 2 - 150, i = 0;
        for (Mod m : Mod.values()) {
            if (!m.cat.equals(CATS[tab])) continue;
            int bx = x + i % 2 * 151, by = 56 + i / 2 * 17;
            if (mx >= bx && mx < bx + 149 && my >= by && my < by + 15) return m;
            i++;
        }
        return null;
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x = width / 2 - 150;
        if (my >= 36 && my < 50 && mx >= x && mx < x + 300) { tab = (int) (mx - x) / (300 / CATS.length); return true; }
        Mod m = at(mx, my);
        if (m == null) return false;
        if (button == 0) Main.toggle(m); else binding = m;
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double amount) {
        Mod m = at(mx, my);
        if (m != null && m.step > 0) { m.change((int) Math.signum(amount)); Main.save(); }
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (binding != null) {
            binding.key = (key == 261 || key == 256) ? -1 : key;
            binding = null;
            Main.save();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean shouldPause() { return false; }
}
