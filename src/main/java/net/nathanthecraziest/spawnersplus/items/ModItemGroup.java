package net.nathanthecraziest.spawnersplus.items;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.nathanthecraziest.spawnersplus.SpawnersPlus;
import net.nathanthecraziest.spawnersplus.blocks.ModBlocks;


public class ModItemGroup {

    private static final CreativeModeTab ITEM_GROUP = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModItems.SPAWNER_FRAGMENT))
            .title(Component.translatable("itemGroup.spawnersplus.itemGroupName"))
            .displayItems((context, entries) -> {
                entries.accept(ModBlocks.INACTIVE_SPAWNER);
                entries.accept(ModItems.SPAWNER_FRAGMENT);
                entries.accept(ModItems.SPAWNER_SILENCER);
                entries.accept(ModItems.ZOMBIE_SOUL);
                entries.accept(ModItems.SKELETON_SOUL);
                entries.accept(ModItems.SPIDER_SOUL);
                entries.accept(ModItems.CAVE_SPIDER_SOUL);
                entries.accept(ModItems.BLAZE_SOUL);
                entries.accept(ModItems.MAGMA_CUBE_SOUL);
                entries.accept(ModItems.STRAY_SOUL);
                entries.accept(ModItems.WITHER_SKELETON_SOUL);
                entries.accept(ModItems.HUSK_SOUL);
                entries.accept(ModItems.CREEPER_SOUL);
                var book = new ItemStack(net.minecraft.world.item.Items.ENCHANTED_BOOK);
                book.enchant(context.holders().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(ModEnchantments.SOUL_STEALING), 1);
                entries.accept(book);
            })
            .build();


    public static void registerModItemGroups(){
        SpawnersPlus.LOGGER.debug("Registering Item Groups for " + SpawnersPlus.MOD_ID);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(SpawnersPlus.MOD_ID, "spawnersplus"), ITEM_GROUP);
    }
}
