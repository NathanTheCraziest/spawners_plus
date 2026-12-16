package net.nathanthecraziest.spawnersplus.test;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
public class SpawnersServerTest {
    @GameTest public void recipes(GameTestHelper h) { FeatureChecks.recipes(h.getLevel());h.succeed(); }
    @GameTest public void loot(GameTestHelper h) {
        var player=h.makeMockServerPlayerInLevel();
        try { FeatureChecks.loot(h.getLevel(),player);h.succeed(); }
        finally { h.getLevel().getServer().getPlayerList().remove(player); }
    }
    @GameTest public void spawner(GameTestHelper h) {
        var player=h.makeMockServerPlayerInLevel();var pos=h.absolutePos(new BlockPos(1,2,1));
        player.snapTo(pos.getX()+2,pos.getY(),pos.getZ()+2,0,0);
        try { FeatureChecks.spawning(h.getLevel(),player,pos);h.succeed(); }
        finally { h.getLevel().getServer().getPlayerList().remove(player); }
    }
}
