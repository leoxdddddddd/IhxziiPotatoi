package mh;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawTextWithShadow(Main.mc.textRenderer, s, x, y, color);
    }

    static void render(DrawContext c) {
        var mc = Main.mc;
        if (mc.player == null || mc.options.hudHidden) return;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight(), y = 4;
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == 1;
        long now = System.currentTimeMillis();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        if (Mod.FPS.on) { text(c, "FPS: " + mc.getCurrentFps(), 4, y, -1); y += 10; }
        if (Mod.CPS.on) { text(c, "CPS: " + clicks.size(), 4, y, -1); y += 10; }
        if (Mod.PotionHUD.on) for (var e : mc.player.getStatusEffects()) {
            text(c, e.getEffectType().getName().getString() + " " + e.getDuration() / 20 + "s", 4, y, 0x55FFFF); y += 10;
        }
        if (Mod.ArrayList.on) {
            int ay = 4;
            for (Mod m : Mod.values()) if (m.on && !m.cat.equals("HUD")) {
                text(c, m.name(), sw - mc.textRenderer.getWidth(m.name()) - 4, ay, 0xFF2244); ay += 10;
            }
        }
        if (Mod.Keystrokes.on) {
            var o = mc.options;
            text(c, "W", 20, sh - 44, o.forwardKey.isPressed() ? 0x55FF55 : -1);
            text(c, "A", 8, sh - 32, o.leftKey.isPressed() ? 0x55FF55 : -1);
            text(c, "S", 20, sh - 32, o.backKey.isPressed() ? 0x55FF55 : -1);
            text(c, "D", 32, sh - 32, o.rightKey.isPressed() ? 0x55FF55 : -1);
            text(c, "ESPACIO", 6, sh - 20, o.jumpKey.isPressed() ? 0x55FF55 : -1);
        }
        if (Mod.ArmorHUD.on) {
            int x = sw / 2 + 10;
            for (ItemStack s : mc.player.getArmorItems()) {
                c.drawItem(s, x, sh - 56);
                c.drawItemInSlot(mc.textRenderer, s, x, sh - 56);
                x += 18;
            }
        }
        if (Mod.TargetHUD.on) {
            LivingEntity t = Main.target(6);
            if (t != null) text(c, t.getName().getString() + "  " + Math.round(t.getHealth()) + " HP", sw / 2 + 12, sh / 2 + 12, 0xFF5555);
        }
    }
}
