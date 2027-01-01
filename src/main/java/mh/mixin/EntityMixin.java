package mh.mixin;
import mh.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.entity.Entity.class)
public class EntityMixin {
    @Inject(method = "getTargetingMargin", at = @At("HEAD"), cancellable = true)
    private void hitbox(CallbackInfoReturnable<Float> ci) {
        var self = (net.minecraft.entity.Entity) (Object) this;
        if (Mod.Hitbox.on && self.getWorld().isClient && self != net.minecraft.client.MinecraftClient.getInstance().player)
            ci.setReturnValue((float) Mod.Hitbox.value);
    }
}
