package mh.mixin;
import mh.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.network.ClientPlayerInteractionManager.class)
public class InteractMixin {
    @Inject(method = "getReachDistance", at = @At("HEAD"), cancellable = true)
    private void reach(CallbackInfoReturnable<Float> ci) {
        if (Mod.Reach.on) ci.setReturnValue((float) Mod.Reach.value);
    }
}
