package mh.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(net.minecraft.client.MinecraftClient.class)
public interface UseAccessor {
    @Accessor("itemUseCooldown") void setUseCooldown(int value);
}
