package net.nathanthecraziest.spawnersplus.test;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.nathanthecraziest.spawnersplus.items.ModItems;
import net.nathanthecraziest.spawnersplus.blocks.ModBlocks;
public class SpawnersClientTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext context) {
        try (var sp = context.worldBuilder().create()) {
            sp.getServer().runOnServer(server -> {
                var level = server.overworld();var player=server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(GameType.CREATIVE);
                player.teleportTo(0.5,101,4.5);
                FeatureChecks.recipes(level);
                FeatureChecks.loot(level,player);
                FeatureChecks.spawning(level,player,new BlockPos(0,100,0));
                Item[] items={ModItems.ZOMBIE_SOUL,ModItems.SPAWNER_FRAGMENT,ModItems.SPAWNER_SILENCER,
                    ModBlocks.INACTIVE_SPAWNER.asItem(),ModItems.BLAZE_SOUL,ModItems.SKELETON_SOUL,
                    ModItems.CREEPER_SOUL,ModItems.DROWNED_SOUL,ModItems.SPIDER_SOUL};
                for(int i=0;i<items.length;i++) player.getInventory().setItem(i,new ItemStack(items[i]));
                player.teleportTo(0.5,101,4.5);player.setYRot(180);player.setXRot(15);
            });
            sp.getConnection().waitForChunksRender();context.waitTicks(40);
            context.runOnClient(client->{client.player.setYRot(180);client.player.setXRot(15);});
            context.waitTicks(10);System.out.println("SCREENSHOT " + context.takeScreenshot("working-spawner"));
            context.setScreen(()->new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
            context.waitTicks(5);System.out.println("SCREENSHOT " + context.takeScreenshot("soul-items"));
        }
    }
}
