package net.nathanthecraziest.spawnersplus.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.nathanthecraziest.spawnersplus.items.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BaseSpawner.class)
public class SpawnerProofTotem {
    @Shadow private int requiredPlayerRange;
    @Inject(method = "isNearPlayer", at = @At("HEAD"), cancellable = true)
    private void disableSpawnerWithTotem(Level world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        for (var player : world.players()) {
            if (player.isAlive() && !player.isSpectator()
                    && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                       < (double) requiredPlayerRange * requiredPlayerRange
                    && player.isHolding(ModItems.SPAWNER_SILENCER)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
