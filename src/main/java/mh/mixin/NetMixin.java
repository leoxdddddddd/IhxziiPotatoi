package mh.mixin;
import mh.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
public class NetMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void noKb(net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket p, CallbackInfo ci) {
        var player = net.minecraft.client.MinecraftClient.getInstance().player;
        if (Mod.NoKnockback.on && player != null && p.getId() == player.getId()) ci.cancel();
    }
}
