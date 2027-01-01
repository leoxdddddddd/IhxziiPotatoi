package mh.mixin;
import mh.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.MinecraftClient.class)
public class ClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void esp(net.minecraft.entity.Entity e, CallbackInfoReturnable<Boolean> ci) {
        if (Mod.PlayerESP.on && e instanceof net.minecraft.entity.player.PlayerEntity) ci.setReturnValue(true);
    }
}
