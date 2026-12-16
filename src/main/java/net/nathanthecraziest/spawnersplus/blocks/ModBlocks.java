package net.nathanthecraziest.spawnersplus.blocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.nathanthecraziest.spawnersplus.SpawnersPlus;

public class ModBlocks {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(SpawnersPlus.MOD_ID, "inactive_spawner");
    public static final Block INACTIVE_SPAWNER = Registry.register(BuiltInRegistries.BLOCK, ID,
            new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ID))
                    .requiresCorrectToolForDrops().strength(5.0f).sound(BlockSoundSets.METAL).noOcclusion()));
    public static void registerModBlocks() {
        Registry.register(BuiltInRegistries.ITEM, ID, new BlockItem(INACTIVE_SPAWNER,
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ID)).useBlockDescriptionPrefix()));
    }
}
