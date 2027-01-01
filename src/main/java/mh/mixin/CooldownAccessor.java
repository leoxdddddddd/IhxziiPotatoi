package mh.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(net.minecraft.client.network.ClientPlayerInteractionManager.class)
public interface CooldownAccessor {
    @Accessor("blockBreakingCooldown") void setCooldown(int value);
    @Accessor("currentBreakingProgress") float getProgress();
    @Accessor("currentBreakingProgress") void setProgress(float value);
}
