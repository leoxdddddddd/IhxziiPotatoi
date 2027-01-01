package mh;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import org.joml.Matrix4f;

public class Cheats {
    private static OtherClientPlayerEntity cam;
    private static boolean xray, jumpWas, attackWas, stepping;
    private static float spin;

    static void tick() {
        var mc = Main.mc;
        var p = mc.player;
        freecam();
        if (xray != Mod.Xray.on) { xray = Mod.Xray.on; mc.worldRenderer.reload(); }
        if (Mod.AutoRespawn.on && p.isDead()) p.requestRespawn();
        if (Mod.AutoTotem.on && p.currentScreenHandler == p.playerScreenHandler && !p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            for (int i = 0; i < 36; i++) if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, i < 9 ? i + 36 : i, 40, SlotActionType.SWAP, p);
                break;
            }
        }
        boolean jump = mc.options.jumpKey.isPressed(), attack = mc.options.attackKey.isPressed();
        if (mc.currentScreen == null && cam == null) {
            var v = p.getVelocity();
            boolean moving = p.input.movementForward != 0 || p.input.movementSideways != 0;
            if (Mod.Sprint.on && p.input.movementForward > 0) p.setSprinting(true);
            if (Mod.Speed.on && moving) {
                float yaw = (float) (Math.toRadians(p.getYaw()) - Math.atan2(p.input.movementSideways, p.input.movementForward));
                p.setVelocity(-Math.sin(yaw) * Mod.Speed.value, v.y, Math.cos(yaw) * Mod.Speed.value);
            }
            if (Mod.Spider.on && p.horizontalCollision) setY(0.2);
            if (Mod.Jesus.on && p.isTouchingWater()) setY(0.1);
            if (Mod.Glide.on && p.getVelocity().y < -0.1) setY(-0.1);
            if (jump && !jumpWas) {
                if (Mod.HighJump.on && p.isOnGround()) setY(Mod.HighJump.value);
                else if (Mod.AirJump.on && !p.isOnGround()) setY(0.42);
            }
            if (Mod.FastPlace.on) ((mh.mixin.UseAccessor) mc).setUseCooldown(0);
            if (Mod.Scaffold.on && p.getMainHandStack().getItem() instanceof BlockItem) {
                BlockPos below = p.getBlockPos().down();
                if (mc.world.getBlockState(below).isReplaceable()) for (Direction d : Direction.values()) {
                    BlockPos n = below.offset(d);
                    if (mc.world.getBlockState(n).isReplaceable()) continue;
                    mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(n), d.getOpposite(), n, false));
                    p.swingHand(Hand.MAIN_HAND);
                    break;
                }
            }
            if (Mod.Reach.on && attack && !attackWas) {
                Vec3d from = p.getEyePos(), ray = p.getRotationVec(1).multiply(Mod.Reach.value);
                var hit = ProjectileUtil.raycast(p, from, from.add(ray), p.getBoundingBox().stretch(ray).expand(3),
                        e -> e instanceof LivingEntity && e.isAlive(), Mod.Reach.value * Mod.Reach.value);
                if (hit != null && p.canSee(hit.getEntity())) Main.attack(hit.getEntity());
            }
            if (Mod.SpinAura.on) {
                spin = MathHelper.wrapDegrees(spin + 45);
                p.bodyYaw = p.headYaw = spin;
                p.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(spin, p.getPitch(), p.isOnGround()));
                var t = Main.target(Mod.SpinAura.value);
                if (t != null && p.getAttackCooldownProgress(0) >= 1) Main.attack(t);
            }
        }
        if (Mod.Step.on) { p.setStepHeight((float) Mod.Step.value); stepping = true; }
        else if (stepping) { p.setStepHeight(0.6f); stepping = false; }
        jumpWas = jump;
        attackWas = attack;
    }

    private static void setY(double y) {
        var v = Main.mc.player.getVelocity();
        Main.mc.player.setVelocity(v.x, y, v.z);
    }

    private static void freecam() {
        var mc = Main.mc;
        var p = mc.player;
        if (cam != null && cam.getWorld() != mc.world) { cam = null; Mod.Freecam.on = false; }
        if (!Mod.Freecam.on) {
            if (cam != null) { mc.setCameraEntity(p); p.input = new KeyboardInput(mc.options); cam = null; }
            return;
        }
        if (cam == null) {
            cam = new OtherClientPlayerEntity(mc.world, mc.getSession().getProfile());
            cam.copyPositionAndRotation(p);
            p.input = new Input();
            mc.setCameraEntity(cam);
        }
        cam.prevX = cam.lastRenderX = cam.getX();
        cam.prevY = cam.lastRenderY = cam.getY();
        cam.prevZ = cam.lastRenderZ = cam.getZ();
        cam.prevYaw = cam.prevHeadYaw = cam.headYaw;
        cam.prevPitch = cam.getPitch();
        cam.setYaw(p.getYaw());
        cam.headYaw = p.getYaw();
        cam.setPitch(p.getPitch());
        if (mc.currentScreen != null) return;
        var o = mc.options;
        double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        double u = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        double r = Math.toRadians(p.getYaw()), k = Mod.Freecam.value;
        cam.setPosition(cam.getX() + (-Math.sin(r) * f + Math.cos(r) * s) * k, cam.getY() + u * k,
                cam.getZ() + (Math.cos(r) * f + Math.sin(r) * s) * k);
    }

    static void init() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            var mc = Main.mc;
            if (!Mod.Tracers.on && !Mod.HitboxView.on && !Mod.Hitbox.on) return;
            Vec3d c = ctx.camera().getPos();
            Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            Tessellator t = Tessellator.getInstance();
            BufferBuilder b = t.getBuffer();
            b.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Vec3d start = Vec3d.fromPolar(ctx.camera().getPitch(), ctx.camera().getYaw());
            for (Entity e : mc.world.getEntities()) {
                if (e == mc.player || !(e instanceof LivingEntity)) continue;
                if (Mod.Hitbox.on || Mod.HitboxView.on) {
                    Box x = e.getBoundingBox().expand(Mod.Hitbox.on ? Mod.Hitbox.value : 0).offset(-c.x, -c.y, -c.z);
                    double[] X = {x.minX, x.maxX}, Y = {x.minY, x.maxY}, Z = {x.minZ, x.maxZ};
                    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
                        line(b, m, X[0], Y[i], Z[j], X[1], Y[i], Z[j]);
                        line(b, m, X[i], Y[0], Z[j], X[i], Y[1], Z[j]);
                        line(b, m, X[i], Y[j], Z[0], X[i], Y[j], Z[1]);
                    }
                }
                if (Mod.Tracers.on && e instanceof PlayerEntity && e != cam) {
                    Vec3d to = e.getPos().add(0, 1, 0).subtract(c);
                    line(b, m, start.x, start.y, start.z, to.x, to.y, to.z);
                }
            }
            t.draw();
            RenderSystem.enableDepthTest();
        });
    }

    private static void line(BufferBuilder b, Matrix4f m, double x, double y, double z, double X, double Y, double Z) {
        b.vertex(m, (float) x, (float) y, (float) z).color(255, 0, 51, 255).next();
        b.vertex(m, (float) X, (float) Y, (float) Z).color(255, 0, 51, 255).next();
    }
}
