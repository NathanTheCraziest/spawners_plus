package net.nathanthecraziest.spawnersplus.blockentities.mobspawner;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ModMobSpawnerLogic extends BaseSpawner {


    @Override
    public void broadcastEvent(Level world, BlockPos pos, int status) {

    }

    @Override
    public void setNextSpawnData(@Nullable Level world, BlockPos pos, SpawnData spawnEntry) {
        super.setNextSpawnData(world, pos, spawnEntry);
    }
}
