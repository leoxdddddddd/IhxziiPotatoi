package mh;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main implements ClientModInitializer {
    static final MinecraftClient mc = MinecraftClient.getInstance();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mihack.properties");
    private final Set<Mod> held = EnumSet.noneOf(Mod.class);
    private boolean eating, resprint, flying, bright;
    private int clickTimer;

    @Override public void onInitializeClient() {
        load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Abrir menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "PotatoCh3at Client"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (open.wasPressed()) c.setScreen(new Gui());
            if (c.player != null && c.world != null) tick();
        });
        AttackEntityCallback.EVENT.register((p, w, hand, e, hit) -> {
            if (w.isClient && p == mc.player) {
                if (Mod.Criticals.on && p.isOnGround() && !p.isTouchingWater()) {
                    send(p.getY() + 0.0625); send(p.getY());
                }
                if (Mod.WTap.on && p.isSprinting()) { p.setSprinting(false); resprint = true; }
            }
            return ActionResult.PASS;
        });
        Cheats.init();
        HudRenderCallback.EVENT.register((ctx, delta) -> Hud.render(ctx));
    }

    private void send(double y) {
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX(), y, mc.player.getZ(), false));
    }

    static void toggle(Mod m) {
        m.on = !m.on;
        if (Mod.Notifications.on && mc.player != null)
            mc.player.sendMessage(Text.literal(m.name() + (m.on ? " §aON" : " §cOFF")), true);
        save();
    }

    static LivingEntity target(double range) {
        LivingEntity best = null;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity l && l != mc.player && l.isAlive() && !(l instanceof ArmorStandEntity)
                    && mc.player.distanceTo(l) <= range && mc.player.canSee(l)) {
                if (best == null || mc.player.distanceTo(l) < mc.player.distanceTo(best)) best = l;
            }
        }
        return best;
    }

    static void attack(Entity e) {
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void tick() {
        var p = mc.player;
        for (Mod m : Mod.values()) {
            boolean down = m.key >= 0 && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key);
            if (!down) held.remove(m);
            else if (held.add(m)) toggle(m);
        }
        if (resprint) { p.setSprinting(true); resprint = false; }

        if (Mod.Fly.on) {
            p.getAbilities().flying = true;
            p.getAbilities().setFlySpeed((float) Mod.Fly.value);
            flying = true;
        } else if (flying) {
            p.getAbilities().flying = p.isSpectator();
            p.getAbilities().setFlySpeed(0.05f);
            flying = false;
        }
        if (Mod.NoFall.on && p.fallDistance > 2)
            p.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
        if (Mod.FullBright.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            bright = true;
        } else if (bright) { p.removeStatusEffect(StatusEffects.NIGHT_VISION); bright = false; }
        if (Mod.FastBreak.on) {
            var breaker = (mh.mixin.CooldownAccessor) mc.interactionManager;
            breaker.setCooldown(0);
            if (breaker.getProgress() >= 0.7f) breaker.setProgress(1);
        }

        Cheats.tick();
        if (mc.currentScreen != null || Mod.Freecam.on) { stopEating(); return; }

        // comer con la mano secundaria: el aura sigue pegando mientras tanto
        if (Mod.AutoEat.on && p.getOffHandStack().isFood() && p.getHungerManager().getFoodLevel() <= Mod.AutoEat.value) {
            mc.options.useKey.setPressed(true);
            if (!p.isUsingItem()) mc.interactionManager.interactItem(p, Hand.OFF_HAND);
            eating = true;
        } else stopEating();

        boolean ready = p.getAttackCooldownProgress(0) >= 1;
        if (Mod.AimAssist.on && mc.options.attackKey.isPressed()) {
            LivingEntity t = target(5);
            if (t != null) {
                float yaw = (float) Math.toDegrees(Math.atan2(t.getZ() - p.getZ(), t.getX() - p.getX())) - 90;
                float max = (float) Mod.AimAssist.value;
                p.setYaw(p.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - p.getYaw()), -max, max));
            }
        }
        if (Mod.KillAura.on) {
            LivingEntity t = target(Mod.KillAura.value);
            if (t != null && ready) attack(t);
        } else if (Mod.Triggerbot.on && ready && mc.crosshairTarget instanceof EntityHitResult h
                && h.getEntity() instanceof LivingEntity) {
            attack(h.getEntity());
        }
        if (Mod.AutoClicker.on && mc.options.attackKey.isPressed() && mc.crosshairTarget instanceof EntityHitResult h) {
            clickTimer += (int) Mod.AutoClicker.value;
            if (clickTimer >= 20) { clickTimer -= 20; attack(h.getEntity()); }
        }
    }

    private void stopEating() {
        if (eating) { mc.options.useKey.setPressed(false); eating = false; }
    }

    static void save() {
        Properties pr = new Properties();
        for (Mod m : Mod.values()) pr.setProperty(m.name(), m.on + "," + m.value + "," + m.key);
        try (Writer w = Files.newBufferedWriter(FILE)) { pr.store(w, "MiHack"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    static void load() {
        Mod.ArrayList.on = Mod.Notifications.on = true;
        if (!Files.exists(FILE)) return;
        Properties pr = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            pr.load(r);
            for (Mod m : Mod.values()) {
                String s = pr.getProperty(m.name());
                if (s == null) continue;
                String[] a = s.split(",");
                m.on = Boolean.parseBoolean(a[0]); m.value = Double.parseDouble(a[1]); m.key = Integer.parseInt(a[2]);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
