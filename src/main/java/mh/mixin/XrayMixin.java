package mh.mixin;
import mh.Mod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Block.class)
public class XrayMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void xray(BlockState s, BlockView w, BlockPos pos, Direction d, BlockPos other, CallbackInfoReturnable<Boolean> ci) {
        if (!Mod.Xray.on) return;
        String id = Registries.BLOCK.getId(s.getBlock()).getPath();
        ci.setReturnValue(id.endsWith("_ore") || id.equals("ancient_debris") || id.contains("chest") || id.contains("shulker") || id.equals("spawner"));
    }
}
